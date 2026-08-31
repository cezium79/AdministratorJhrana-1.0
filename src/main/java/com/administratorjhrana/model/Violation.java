package com.administratorjhrana.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Data
@EqualsAndHashCode(callSuper = false)
public class Violation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;
    private String description;
    private String severity;
    private String imageUrls; // можно хранить как строку JSON или отдельную таблицу
    private String detectedAt;

    @ManyToOne
    @JoinColumn(name = "round_id")
    @JsonIgnore
    private Round round;

    public void setRound(Round round) {
        this.round = round;
    }
}