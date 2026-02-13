package com.hyperativa.authservice.dto;

import java.util.UUID;

public record TokenResponse(
        String token,
        UUID userId
) {}