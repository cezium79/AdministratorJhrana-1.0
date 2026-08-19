package com.administratorjhrana.controller;

import com.administratorjhrana.service.S3Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;


import java.util.List;



@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    @Autowired
    private S3Service s3Service;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping(value = "/config", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> getConfig(@RequestParam String file) {
        try {
            System.out.println("=== GET CONFIG ===");
            System.out.println("Requested file: '" + file + "'");
            String json = s3Service.getConfig(file);
            Object jsonObject = objectMapper.readValue(json, Object.class);
            return ResponseEntity.ok(jsonObject);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Configuration file not found: " + file);
        }
    }

    @PostMapping(value = "/config", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> saveConfig(@RequestParam String file, @RequestBody String jsonConfig) {
        try {
            s3Service.saveConfig(file, jsonConfig);
            return ResponseEntity.ok("Saved");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    public ResponseEntity<List<String>> listConfigFiles() {
        try {
            List<String> files = s3Service.listConfigFiles();
            System.out.println("Files in bucket with prefix settings_: " + files);
            return ResponseEntity.ok(files);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}