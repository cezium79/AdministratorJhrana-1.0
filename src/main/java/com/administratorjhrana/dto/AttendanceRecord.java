package com.administratorjhrana.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class AttendanceRecord {
    private LocalDate date;
    private String employeeName;
    private String firstEntry;   // Время первого входа (строка)
    private String lastExit;     // Время последнего выхода (строка)
    private int totalCheckpoints;
    private List<String> checkpointNames;
}