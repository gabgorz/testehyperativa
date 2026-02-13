package com.hyperativa.cardservice.dto;

import java.util.List;
import java.util.UUID;

public record UploadResponse(
        UUID id,
        String batchNumber,
        int totalCards,
        int successfulCards,
        int failedCards,
        List<String> failedCardIdentifiers
) {
}
