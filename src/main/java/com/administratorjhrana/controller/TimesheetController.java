package com.administratorjhrana.controller;

import com.administratorjhrana.dto.AttendanceRecord;
import com.administratorjhrana.dto.ShiftIncidentReportDTO;
import com.administratorjhrana.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/timesheets")
public class TimesheetController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/reports")
    public ResponseEntity<List<Map<String, Object>>> getAvailableReports() {
        return ResponseEntity.ok(List.of(
                Map.of(
                        "id", "attendance",
                        "name", "Посещаемость сотрудника",
                        "description", "Выводит список явок сотрудника за период",
                        "fields", List.of(
                                Map.of("name", "employeeName", "label", "Фамилия сотрудника", "type", "select", "required", true),
                                Map.of("name", "dateFrom", "label", "Дата с", "type", "date", "required", true),
                                Map.of("name", "dateTo", "label", "Дата по", "type", "date", "required", true)
                        )
                ),
                // Добавьте новый отчёт сюда ↓
                Map.of(
                        "id", "shift-incidents",
                        "name", "Инциденты по сменам",
                        "description", "Список смен с инцидентами за период",
                        "fields", List.of(
                                Map.of("name", "employeeName", "label", "Охранник (оставьте пустым для всех)", "type", "select", "required", false),
                                Map.of("name", "dateFrom", "label", "Дата с", "type", "date", "required", true),
                                Map.of("name", "dateTo", "label", "Дата по", "type", "date", "required", true)
                        )
                )
        ));
    }

    @PostMapping("/shift-incidents")
    public ResponseEntity<List<ShiftIncidentReportDTO>> getShiftIncidentReport(@RequestBody Map<String, String> params) {
        String employeeName = params.get("employeeName");
        LocalDate dateFrom = LocalDate.parse(params.get("dateFrom"));
        LocalDate dateTo = LocalDate.parse(params.get("dateTo"));

        if ("все".equalsIgnoreCase(employeeName) || employeeName == null || employeeName.isEmpty()) {
            employeeName = null;
        }

        List<ShiftIncidentReportDTO> result = reportService.getShiftIncidentReport(employeeName, dateFrom, dateTo);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/attendance")
    public ResponseEntity<List<AttendanceRecord>> getAttendance(@RequestBody Map<String, String> params) {
        String employeeName = params.get("employeeName");
        LocalDate dateFrom = LocalDate.parse(params.get("dateFrom"));
        LocalDate dateTo = LocalDate.parse(params.get("dateTo"));
        List<AttendanceRecord> records = reportService.getEmployeeAttendance(employeeName, dateFrom, dateTo);
        return ResponseEntity.ok(records);
    }
}