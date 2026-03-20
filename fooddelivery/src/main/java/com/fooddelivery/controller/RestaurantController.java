package com.fooddelivery.controller;

import com.fooddelivery.dto.MenuItemCreateRequestDto;
import com.fooddelivery.dto.MenuItemResponseDto;
import com.fooddelivery.dto.RestaurantCreateRequestDto;
import com.fooddelivery.dto.RestaurantResponseDto;
import com.fooddelivery.service.RestaurantService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<RestaurantResponseDto> createRestaurant(@Valid @RequestBody RestaurantCreateRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurantService.createRestaurant(request));
    }

    @GetMapping
    public Page<RestaurantResponseDto> getRestaurants(@PageableDefault(size = 20) Pageable pageable) {
        return restaurantService.getRestaurants(pageable);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{restaurantId}/menu-items")
    public ResponseEntity<MenuItemResponseDto> addMenuItem(@PathVariable Long restaurantId,
                                                            @Valid @RequestBody MenuItemCreateRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurantService.addMenuItem(restaurantId, request));
    }

    @GetMapping("/{restaurantId}/menu-items")
    public List<MenuItemResponseDto> getMenuItems(@PathVariable Long restaurantId) {
        return restaurantService.getMenuItems(restaurantId);
    }
}
