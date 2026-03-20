package com.fooddelivery.controller;

import com.fooddelivery.dto.ApiResponseDto;
import com.fooddelivery.dto.UserResponseDto;
import com.fooddelivery.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Users", description = "User management APIs")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "Get currently authenticated user")
    @GetMapping("/me")
    public UserResponseDto myProfile(Authentication authentication) {
        return userService.getCurrentUserProfile(authentication.getName());
    }

    @Operation(summary = "List all users (ADMIN only)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public Page<UserResponseDto> getAllUsers(@PageableDefault(size = 20) Pageable pageable) {
        return userService.getAllUsers(pageable);
    }

    @Operation(summary = "Soft delete user (ADMIN only)")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{userId}")
    public ApiResponseDto deleteUser(@PathVariable Long userId) {
        userService.softDeleteUser(userId);
        return new ApiResponseDto("User deleted successfully");
    }
}
