package com.fooddelivery.service;

import com.fooddelivery.config.AppProperties;
import com.fooddelivery.dto.AuthResponseDto;
import com.fooddelivery.dto.LoginRequestDto;
import com.fooddelivery.dto.RegisterRequestDto;
import com.fooddelivery.entity.UserEntity;
import com.fooddelivery.exception.BadRequestException;
import com.fooddelivery.mapper.UserMapper;
import com.fooddelivery.repository.UserRepository;
import com.fooddelivery.util.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final EmailNotificationService emailNotificationService;
    private final AppProperties appProperties;

    @Transactional
    public AuthResponseDto register(RegisterRequestDto request) {
        if (userRepository.existsByEmailAndDeletedFalse(request.email())) {
            throw new BadRequestException("Email is already registered");
        }

        UserEntity user = userMapper.toEntity(request);
        user.setEmail(request.email().toLowerCase().trim());
        user.setPassword(passwordEncoder.encode(request.password()));

        UserEntity saved = userRepository.save(user);
        emailNotificationService.sendWelcomeEmail(saved.getEmail(), saved.getFirstName());

        log.info("Registered new user with id={} and email={}", saved.getId(), saved.getEmail());

        String accessToken = jwtTokenUtil.generateAccessToken(saved.getEmail(), saved.getRole());
        return new AuthResponseDto(
                accessToken,
                "Bearer",
                appProperties.getJwt().getAccessTokenExpirationMs() / 1000,
                userMapper.toResponse(saved)
        );
    }

    public AuthResponseDto login(LoginRequestDto request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        UserEntity user = userRepository.findByEmailAndDeletedFalse(request.email())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        String accessToken = jwtTokenUtil.generateAccessToken(user.getEmail(), user.getRole());
        log.info("User logged in: {}", user.getEmail());

        return new AuthResponseDto(
                accessToken,
                "Bearer",
                appProperties.getJwt().getAccessTokenExpirationMs() / 1000,
                userMapper.toResponse(user)
        );
    }
}
