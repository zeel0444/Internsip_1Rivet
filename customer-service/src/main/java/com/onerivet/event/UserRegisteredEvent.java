package com.onerivet.event;


import java.util.UUID;

public record UserRegisteredEvent(
        UUID userId,
        String email,
        String firstName,
        String lastName,
        String phone,
        String role
) {}
