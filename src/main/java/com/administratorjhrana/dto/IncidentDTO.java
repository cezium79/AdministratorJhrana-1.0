package com.administratorjhrana.dto;

import lombok.Data;

@Data
public class IncidentDTO {
    private String timestamp;
    private String incidentType;
    private String description;
    private String photoPath;
    private String roundId;
}