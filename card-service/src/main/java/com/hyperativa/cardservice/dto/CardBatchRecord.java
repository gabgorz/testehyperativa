package com.hyperativa.cardservice.dto;

public record CardBatchRecord(

        String lineIdentifier, // C1, C2, ...
        String cardNumber,     // número do cartão
        String batchNumber,    // número do lote
        String name,           // [01-29] NOME
        java.time.LocalDate date,           // [30-37] DATA
        int quantity           // [46-51] QTD DE REGISTROS
) {}
