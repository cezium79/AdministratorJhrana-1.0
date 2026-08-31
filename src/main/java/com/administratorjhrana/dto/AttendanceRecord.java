package com.administratorjhrana.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class AttendanceRecord {
    private LocalDate date;
    private String employeeName;
    private String shiftId;
    private String firstEntry;   // Время первого входа (строка)
    private String lastExit;     // Время последнего выхода (строка)
    private int totalCheckpoints;
    // геттеры и сеттеры (включая plannedCheckpoints)
    private int plannedCheckpoints;
    private List<String> checkpointNames;
    // геттеры и сеттеры (включая shiftId)
    public String getShiftId() { return shiftId; }
    public void setShiftId(String shiftId) { this.shiftId = shiftId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getFirstEntry() { return firstEntry; }
    public void setFirstEntry(String firstEntry) { this.firstEntry = firstEntry; }

    public String getLastExit() { return lastExit; }
    public void setLastExit(String lastExit) { this.lastExit = lastExit; }

    public int getTotalCheckpoints() { return totalCheckpoints; }
    public void setTotalCheckpoints(int totalCheckpoints) { this.totalCheckpoints = totalCheckpoints; }

    public int getPlannedCheckpoints() { return plannedCheckpoints; }
    public void setPlannedCheckpoints(int plannedCheckpoints) { this.plannedCheckpoints = plannedCheckpoints; }

    public List<String> getCheckpointNames() { return checkpointNames; }
    public void setCheckpointNames(List<String> checkpointNames) { this.checkpointNames = checkpointNames; }

}