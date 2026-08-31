package com.administratorjhrana.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class S3Service {

    @Autowired
    private S3Client s3Client;

    @Value("${s3.bucket-name}")
    private String bucketName;

    private static final String DEVICE_ROOT = "settings/";
    private static final String DEVICE_NAMES_FILE = "device-names.json";
    private final ObjectMapper objectMapper = new ObjectMapper();

    // --- Работа с устройствами ---

    public List<String> listDeviceIds() {
        ListObjectsV2Request request = ListObjectsV2Request.builder()
                .bucket(bucketName)
                .prefix(DEVICE_ROOT)
                .delimiter("/")
                .build();
        ListObjectsV2Response response = s3Client.listObjectsV2(request);
        return response.commonPrefixes().stream()
                .map(CommonPrefix::prefix)
                .map(p -> p.replace(DEVICE_ROOT, "").replace("/", ""))
                .collect(Collectors.toList());
    }

    private Map<String, String> loadDeviceNames() {
        try {
            String content = getFileContent(DEVICE_NAMES_FILE);
            TypeReference<Map<String, String>> typeRef = new TypeReference<>() {};
            return objectMapper.readValue(content, typeRef);
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    public List<Map<String, String>> listDevicesWithNames() {
        List<String> ids = listDeviceIds();
        Map<String, String> names = loadDeviceNames();
        return ids.stream().map(id -> {
            Map<String, String> entry = new LinkedHashMap<>();
            entry.put("id", id);
            entry.put("name", names.getOrDefault(id, id));
            return entry;
        }).collect(Collectors.toList());
    }

    public Map<String, String> getDeviceNamesMap() {
        return loadDeviceNames();
    }

    public void saveDeviceNamesMap(Map<String, String> namesMap) {
        try {
            String json = objectMapper.writeValueAsString(namesMap);
            saveFileContent(DEVICE_NAMES_FILE, json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save device names", e);
        }
    }

    public String findConfigFileKey(String deviceId) {
        String prefix = DEVICE_ROOT + deviceId + "/settings_";
        ListObjectsV2Request request = ListObjectsV2Request.builder()
                .bucket(bucketName)
                .prefix(prefix)
                .build();
        ListObjectsV2Response response = s3Client.listObjectsV2(request);
        List<S3Object> objects = response.contents();
        if (objects.isEmpty()) {
            throw new RuntimeException("No config file found for device: " + deviceId);
        }
        S3Object latest = objects.stream()
                .max(Comparator.comparing(S3Object::lastModified))
                .orElseThrow(() -> new RuntimeException("No config file"));
        return latest.key();
    }


    public String getFileContent(String key) {
        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
        try (ResponseInputStream<GetObjectResponse> is = s3Client.getObject(request)) {
            byte[] bytes = is.readAllBytes();
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file: " + key, e);
        }
    }

    public void saveFileContent(String key, String content) {
        System.out.println("=== S3 SAVE ===");
        System.out.println("Bucket: " + bucketName);
        System.out.println("Key: " + key);
        System.out.println("Content length: " + content.length());

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
        s3Client.putObject(request, RequestBody.fromBytes(content.getBytes(StandardCharsets.UTF_8)));
        System.out.println("Saved successfully");
    }
}