package com.administratorjhrana.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/timesheets")
public class TimesheetController {

    @GetMapping("/reports")
    public List<Map<String, Object>> getAvailableReports() {
        return List.of(
                Map.of(
                        "id", "attendance",
                        "name", "Посещаемость сотрудника",
                        "description", "Выводит список явок сотрудника за период",
                        "fields", List.of(
                                Map.of("name", "employeeName", "label", "Фамилия сотрудника", "type", "text", "required", true),
                                Map.of("name", "dateFrom", "label", "Дата с", "type", "date", "required", true),
                                Map.of("name", "dateTo", "label", "Дата по", "type", "date", "required", true)
                        )
                ),
                Map.of(
                        "id", "routes",
                        "name", "Отчёт по маршрутам",
                        "description", "Статистика прохождения маршрутов за период",
                        "fields", List.of(
                                Map.of("name", "routeName", "label", "Маршрут (или все)", "type", "text", "required", false),
                                Map.of("name", "dateFrom", "label", "Дата с", "type", "date", "required", true),
                                Map.of("name", "dateTo", "label", "Дата по", "type", "date", "required", true)
                        )
                )
        );
    }
}