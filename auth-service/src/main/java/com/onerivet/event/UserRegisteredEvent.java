package com.onerivet.event;

import java.io.Serializable;
import java.util.UUID;

public record UserRegisteredEvent(
    UUID userId,
    String email,
    String firstName,
    String lastName,
    String phone,
    String role
) implements Serializable {}
