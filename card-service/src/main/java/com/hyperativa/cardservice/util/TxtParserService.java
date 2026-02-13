package com.hyperativa.cardservice.util;

import com.hyperativa.cardservice.dto.CardBatchRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class TxtParserService {

    public List<CardBatchRecord> parseBatch(MultipartFile file) {
        List<String> lines = readLinesFromFile(file);

        String headerLine = lines.stream()
                .filter(l -> l.length() >= 52)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cabeçalho do batch não encontrado"));

        String name = headerLine.substring(0, 29).trim();
        String dateStr = headerLine.substring(29, 37).trim();
        String batchNumber = headerLine.substring(37, 45).trim();
        int quantity;
        try {
            quantity = Integer.parseInt(headerLine.substring(45, 51).trim());
        } catch (NumberFormatException e) {
            log.warn("Quantidade inválida no cabeçalho, usando 0");
            quantity = 0;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateStr, java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
        } catch (Exception e) {
            log.warn("Data inválida no cabeçalho, usando null");
            date = null;
        }

        List<CardBatchRecord> records = new ArrayList<>();

        for (String line : lines) {
            line = line.trim();

            if (line.startsWith("C")) {
                // Divide por um ou mais espaços/tabs
                String[] parts = line.split("\\s+");

                if (parts.length < 2) {
                    log.warn("Linha ignorada por formato inválido: {}", line);
                    continue;
                }

                String identifier = parts[0];        // ex: "C3"
                String cardNumber = parts[1].replaceAll("\\s+", ""); // remove espaços extras

                // Validação: somente dígitos, entre 13 e 19 caracteres
                if (!cardNumber.matches("\\d{13,19}")) {
                    log.warn("Cartão inválido ignorado: {}", cardNumber);
                    continue;
                }

                // Cria o record com os dados do batch
                CardBatchRecord record = new CardBatchRecord(
                        identifier,
                        cardNumber,
                        batchNumber,
                        name,
                        date,
                        quantity
                );

                records.add(record);
            }
        }


        return records;
    }

    private List<String> readLinesFromFile(MultipartFile file) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            return reader.lines().toList();
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler arquivo", e);
        }
    }
}
