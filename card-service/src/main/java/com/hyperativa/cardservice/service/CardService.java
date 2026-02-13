package com.hyperativa.cardservice.service;

import com.hyperativa.cardservice.dto.CardBatchRecord;
import com.hyperativa.cardservice.dto.UploadResponse;
import com.hyperativa.cardservice.entity.Batch;
import com.hyperativa.cardservice.util.AesEncryptor;
import com.hyperativa.cardservice.dto.CardDTO;
import com.hyperativa.cardservice.dto.CardResponse;
import com.hyperativa.cardservice.entity.Card;
import com.hyperativa.cardservice.repository.BatchRepository;
import com.hyperativa.cardservice.repository.CardRepository;
import com.hyperativa.cardservice.util.CardHashUtil;
import com.hyperativa.cardservice.util.TxtParserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardService {

    private final CardRepository repository;
    private final BatchRepository batchRepository;
    private final AesEncryptor encryptor;
    private final TxtParserService parser;
    private final CardHashUtil cardHashUtil;

    public CardResponse saveSingle(CardDTO dto) throws BadRequestException {
        if (!dto.cardNumber().matches("\\d{13,19}")) {
            throw new BadRequestException("Card number format error");
        }
        String hash = cardHashUtil.hash(dto.cardNumber());
        String encrypted = encryptor.encrypt(dto.cardNumber());


        Optional<Card> existing = repository.findCardByCardHash(hash);
        if (existing.isPresent())
            throw new BadRequestException("Card already exists");

        Card newCard = Card.builder()
                .cardHash(hash)
                .cardEncrypted(encrypted)
                .createdAt(LocalDateTime.now())
                .build();

        repository.save(newCard);

        return new CardResponse(newCard.getId(), false);
    }

    public UploadResponse processBatchFile(MultipartFile file) {
        List<CardBatchRecord> records = parser.parseBatch(file);
        if (records.isEmpty()) return new UploadResponse(null, "UNKNOWN", 0, 0, 0, List.of());;

        CardBatchRecord header = records.get(0);

        // Cria o batch
        Batch batch = new Batch();
        batch.setName(header.name());
        batch.setDate(header.date());
        batch.setBatchNumber(header.batchNumber());
        batch.setRecordCount(header.quantity());

        List<String> failedCards = new ArrayList<>();
        int successCount = 0;

        for (CardBatchRecord record : records) {
            try {
                String hash = cardHashUtil.hash(record.cardNumber());

                Optional<Card> cardByCardHash = repository.findCardByCardHash(hash);


                if (cardByCardHash.isPresent()) {
                    failedCards.add(record.lineIdentifier() + " - Cartão já cadastrado");
                    continue;
                }

                Optional<Card> first = batch.getCards().stream()
                        .filter(card -> card.getCardHash().equals(hash)).findFirst();

                if (first.isPresent()) {
                    failedCards.add(record.lineIdentifier() +
                            " - Cartão já esta presente na posicao " +
                            first.get().getLineIdentifier());
                    continue;
                }

                if (!record.cardNumber().matches("\\d{13,19}")) {
                    failedCards.add(record.lineIdentifier() + " - Cartão inválido");
                    continue;
                }

                Card card = new Card();
                card.setCardEncrypted(encryptor.encrypt(record.cardNumber()));
                card.setLineIdentifier(record.lineIdentifier());
                card.setBatch(batch);
                card.setCardHash(hash);
                batch.getCards().add(card);

                successCount++;
            } catch (Exception e) {
                failedCards.add(record.lineIdentifier() + " - Erro: " + e.getMessage());
            }
        }

        UUID id = batchRepository.save(batch).getId();

        return new UploadResponse(
                id,
                batch.getBatchNumber(),
                records.size(),
                successCount,
                failedCards.size(),
                failedCards
        );
    }

    public CardResponse checkCard(String cardNumber) {
        String hash = cardHashUtil.hash(cardNumber);

        Optional<Card> card = repository.findCardByCardHash(hash);

        return card.map(value -> new CardResponse(value.getId(), true))
                .orElseGet(() -> new CardResponse(null, false));

    }
}
