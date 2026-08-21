package com.administratorjhrana.controller;

import com.administratorjhrana.service.S3Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    @Autowired
    private S3Service s3Service;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Получить список устройств (папок внутри settings/)
    @GetMapping("/devices")
    public ResponseEntity<List<String>> listDevices() {
        try {
            return ResponseEntity.ok(s3Service.listDevices());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Загрузить конфиг для указанного устройства
    @GetMapping(value = "/config", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getConfig(@RequestParam String deviceId) {
        try {
            String key = s3Service.findConfigFileKey(deviceId);
            String content = s3Service.getFileContent(key);
            return ResponseEntity.ok()
                    .header("X-File-Key", key)
                    .body(content);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Configuration file not found for device: " + deviceId);
        }
    }

    // Сохранить конфиг для устройства (с указанием имени файла)
    @PostMapping(value = "/config", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> saveConfig(@RequestParam String deviceId,
                                             @RequestParam String fileName,
                                             @RequestBody String jsonConfig) {
        try {
            String key = "settings/" + deviceId + "/" + fileName;
            s3Service.saveFileContent(key, jsonConfig);
            return ResponseEntity.ok("Saved");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving: " + e.getMessage());
        }
    }
}