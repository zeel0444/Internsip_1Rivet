package com.onerivet.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.onerivet.dto.ApiResponse;
import com.onerivet.dto.CustomerRequestDto;
import com.onerivet.dto.CustomerResponseDto;
import com.onerivet.service.CustomerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CustomerResponseDto>> getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        UUID customerId = resolveCustomerId(jwt);
        CustomerResponseDto profile = customerService.getMyProfile(customerId);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Profile retrieved successfully", profile));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<CustomerResponseDto>> updateMyProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CustomerRequestDto requestDto) {
        UUID customerId = resolveCustomerId(jwt);
        CustomerResponseDto updated = customerService.updateCustomer(customerId, requestDto);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Profile updated successfully", updated));
    }

    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> deleteMyProfile(@AuthenticationPrincipal Jwt jwt) {
        UUID customerId = resolveCustomerId(jwt);
        customerService.deleteCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Profile deleted successfully", null));
    }

    private UUID resolveCustomerId(Jwt jwt) {
        String rawId = jwt.getClaimAsString("userId");
        if (rawId == null) {
            rawId = jwt.getSubject();
        }
        return UUID.fromString(rawId);
    }
}
