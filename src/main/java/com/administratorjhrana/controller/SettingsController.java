package com.administratorjhrana.controller;

import com.administratorjhrana.service.S3Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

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
            e.printStackTrace();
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
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Configuration file not found for device: " + deviceId);
        }
    }

    // Исправленный метод сохранения (принимает deviceId и fileName)

    @PostMapping(value = "/config", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> saveConfig(@RequestParam String deviceId,
                                             @RequestParam String fileName,
                                             @RequestBody String jsonConfig) {
        try {
            JsonNode root = objectMapper.readTree(jsonConfig);
            JsonNode routesNode = root.path("routes");
            JsonNode alarmsNode = root.path("alarms");

            // Строим карту маршрутов: routeId -> количество чекпоинтов
            Map<String, Integer> routeCheckpointsMap = new HashMap<>();
            if (routesNode.isArray()) {
                for (JsonNode route : routesNode) {
                    String routeId = route.path("id").asText();
                    JsonNode checkpointIdsNode = route.path("checkpointIds");
                    int count = checkpointIdsNode.isArray() ? checkpointIdsNode.size() : 0;
                    routeCheckpointsMap.put(routeId, count);
                }
            }

            // Суммируем чекпоинты по каждому обходу (даже если маршруты повторяются)
            int total = 0;
            if (alarmsNode.isArray()) {
                for (JsonNode alarm : alarmsNode) {
                    String routeId = alarm.path("routeId").asText();
                    if (routeId != null && !routeId.isEmpty()) {
                        Integer count = routeCheckpointsMap.get(routeId);
                        if (count != null) {
                            total += count;
                        }
                    }
                }
            }

            // Обновляем поле
            ((ObjectNode) root).put("total_scheduled_checkpoints", total);

            String updatedJson = objectMapper.writeValueAsString(root);
            System.out.println("Total scheduled checkpoints: " + total);

            String key = "settings/" + deviceId + "/" + fileName;
            s3Service.saveFileContent(key, updatedJson);
            return ResponseEntity.ok("Saved");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving: " + e.getMessage());
        }
    }

    // Исправлено: GET вместо POST
    @GetMapping("/device-names")
    public ResponseEntity<Map<String, String>> getDeviceNames() {
        try {
            return ResponseEntity.ok(s3Service.getDeviceNamesMap());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/device-names")
    public ResponseEntity<String> saveDeviceNames(@RequestBody Map<String, String> namesMap) {
        try {
            s3Service.saveDeviceNamesMap(namesMap);
            return ResponseEntity.ok("Saved");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving: " + e.getMessage());
        }
    }
}