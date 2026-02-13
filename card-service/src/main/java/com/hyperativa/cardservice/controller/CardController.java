package com.hyperativa.cardservice.controller;

import com.hyperativa.cardservice.dto.CardDTO;
import com.hyperativa.cardservice.dto.CardResponse;
import com.hyperativa.cardservice.dto.UploadResponse;
import com.hyperativa.cardservice.service.CardService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @PostMapping
    public ResponseEntity<CardResponse> insert(@RequestBody CardDTO dto) throws BadRequestException {
        return ResponseEntity.ok(cardService.saveSingle(dto));
    }

    @PostMapping("/upload")
    public ResponseEntity<UploadResponse> upload(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(cardService.processBatchFile(file));
    }

    @GetMapping("/{cardNumber}")
    public ResponseEntity<CardResponse> check(@PathVariable String cardNumber) {
        return ResponseEntity.ok(cardService.checkCard(cardNumber));
    }
}
