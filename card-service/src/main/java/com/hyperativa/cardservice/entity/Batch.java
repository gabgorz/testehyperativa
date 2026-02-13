package com.hyperativa.cardservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "batch")
public class Batch {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;              // Nome do arquivo ("DESAFIO-HYPERATIVA")
    private LocalDate date;           // Data do header (ex: 20180524)
    private String batchNumber;       // Ex: "LOTE0001000010"
    private Integer recordCount;      // Total de registros informado no arquivo
    private LocalDateTime createdAt;  // Momento da importação

    @OneToMany(mappedBy = "batch", cascade = CascadeType.ALL)
    private List<Card> cards = new ArrayList<>();

    // getters/setters
}
