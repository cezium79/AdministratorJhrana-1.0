package com.administratorjhrana.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Data
@EqualsAndHashCode(callSuper = false)
public class CheckpointLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String checkpointId;
    private String checkpointName;
    private String timestamp;
    private String routeName;
    private Integer sequenceIndex;
    private Boolean isSequenceCorrect;
    private String scanType;
    private String actionType;
    private String sequenceErrorType;
    private String inputValue;
    private String photoPath;
    private String answer;

    @ManyToOne
    @JoinColumn(name = "round_id")
    @JsonIgnore
    private Round round;

    public void setRound(Round round) {
        this.round = round;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }
}