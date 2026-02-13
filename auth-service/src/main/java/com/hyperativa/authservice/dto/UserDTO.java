package com.hyperativa.authservice.dto;

import java.util.UUID;

public record UserDTO(
        String username,
        String password
) {}

