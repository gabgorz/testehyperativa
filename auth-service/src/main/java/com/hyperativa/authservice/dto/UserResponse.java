package com.hyperativa.authservice.dto;

import java.util.UUID;

public record UserResponse(
        String username,
        UUID id
) {
}
