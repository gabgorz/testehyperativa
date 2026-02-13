package com.hyperativa.cardservice.dto;

import java.util.UUID;

public record CardResponse(UUID id, boolean exists) {}

