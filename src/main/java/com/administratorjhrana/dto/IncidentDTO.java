package com.administratorjhrana.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class IncidentDTO {
    @JsonProperty("timestamp")
    private String timestamp;

    @JsonProperty("shift_id")
    private String shiftId;

    @JsonProperty("round_id")
    private Long roundId;

    @JsonProperty("employee_name")
    private String employeeName;

    @JsonProperty("incident_type")
    private String incidentType;

    @JsonProperty("description")
    private String description;

    @JsonProperty("photo_path")
    private String photoPath;

    // Геттеры и сеттеры (без аннотаций)
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getShiftId() { return shiftId; }
    public void setShiftId(String shiftId) { this.shiftId = shiftId; }

    public Long getRoundId() { return roundId; }
    public void setRoundId(Long roundId) { this.roundId = roundId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getIncidentType() { return incidentType; }
    public void setIncidentType(String incidentType) { this.incidentType = incidentType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
}