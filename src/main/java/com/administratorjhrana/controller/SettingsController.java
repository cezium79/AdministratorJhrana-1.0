package com.administratorjhrana.controller;

import com.administratorjhrana.service.S3Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    @Autowired
    private S3Service s3Service;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/devices")
    public ResponseEntity<List<Map<String, String>>> listDevices() {
        try {
            return ResponseEntity.ok(s3Service.listDevicesWithNames());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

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

    @GetMapping("/device-names")
    public ResponseEntity<Map<String, String>> getDeviceNames() {
        try {
            return ResponseEntity.ok(s3Service.getDeviceNamesMap());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/device-names")
    public ResponseEntity<String> saveDeviceNames(@RequestBody Map<String, String> namesMap) {
        try {
            s3Service.saveDeviceNamesMap(namesMap);
            return ResponseEntity.ok("Saved");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving: " + e.getMessage());
        }
    }
}