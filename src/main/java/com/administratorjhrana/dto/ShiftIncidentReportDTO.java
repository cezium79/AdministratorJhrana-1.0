package com.administratorjhrana.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ShiftIncidentReportDTO {
    private String shiftId;
    private String employeeName;
    private LocalDateTime shiftStart;
    private LocalDateTime shiftEnd;
    private List<IncidentReportDTO> incidents;  // ← замените IncidentDTO на IncidentReportDTO
    private int incidentCount;

    // Геттеры и сеттеры
    public String getShiftId() { return shiftId; }
    public void setShiftId(String shiftId) { this.shiftId = shiftId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public LocalDateTime getShiftStart() { return shiftStart; }
    public void setShiftStart(LocalDateTime shiftStart) { this.shiftStart = shiftStart; }

    public LocalDateTime getShiftEnd() { return shiftEnd; }
    public void setShiftEnd(LocalDateTime shiftEnd) { this.shiftEnd = shiftEnd; }

    public List<IncidentReportDTO> getIncidents() { return incidents; }
    public void setIncidents(List<IncidentReportDTO> incidents) {
        this.incidents = incidents;
    }
    public int getIncidentCount() { return incidentCount; }
    public void setIncidentCount(int incidentCount) { this.incidentCount = incidentCount; }
}