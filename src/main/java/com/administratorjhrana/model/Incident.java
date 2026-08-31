package com.administratorjhrana.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Data
@EqualsAndHashCode(callSuper = false)
public class Incident {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String timestamp;
    private String incidentType;
    private String description;
    private String photoPath;
    private String status;

    @ManyToOne
    @JoinColumn(name = "round_id")
    @JsonIgnore
    private Round round;

    @ManyToOne
    @JoinColumn(name = "violation_id")
    private Violation violation;

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setRound(Round round) {
        this.round = round;
    }

    public void setViolation(Violation violation) {
        this.violation = violation;
    }

    @Column(name = "shift_id")
    private String shiftId;

    public String getShiftId() { return shiftId; }
    public void setShiftId(String shiftId) { this.shiftId = shiftId; }
}