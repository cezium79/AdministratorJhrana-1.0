package com.administratorjhrana.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class S3Service {

    @Autowired
    private S3Client s3Client;

    @Value("${s3.bucket-name}")
    private String bucketName;

    private static final String CONFIG_FILE_PREFIX = "settings_";
    private static final String CONFIG_FILE_SUFFIX = ".json";

    /**
     * Находит последний файл конфигурации в бакете с префиксом settings_
     * и возвращает его содержимое.
     */
    public String getConfig(String fileName) {
        System.out.println("S3Service.getConfig: looking for key: '" + fileName + "' in bucket: " + bucketName);
        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .build();
        try (ResponseInputStream<GetObjectResponse> is = s3Client.getObject(request)) {
            byte[] bytes = is.readAllBytes();
            System.out.println("File found, size: " + bytes.length + " bytes");
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (NoSuchKeyException e) {
            System.err.println("File not found: " + fileName);
            throw new RuntimeException("File not found: " + fileName, e);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read config", e);
        }
    }

    public String findLatestConfigFile() {
        List<String> files = listConfigFiles();
        if (files.isEmpty()) {
            throw new RuntimeException("No config files found");
        }
        // сортируем по имени (предполагаем, что имя содержит дату в формате ..._YYYYMMDD_HHMMSS)
        files.sort(Collections.reverseOrder());
        return files.get(0);
    }
    public List<String> listConfigFiles() {
        ListObjectsV2Request request = ListObjectsV2Request.builder()
                .bucket(bucketName)
                .prefix("settings_")
                .build();
        ListObjectsV2Response response = s3Client.listObjectsV2(request);
        return response.contents().stream()
                .map(S3Object::key)
                .collect(Collectors.toList());
    }

    /**
     * Сохраняет конфигурацию в новый файл с уникальным именем.
     * Имя формируется как settings_<device-id>_<timestamp>.json
     */
    public void saveConfig(String fileName, String jsonContent) {
        try {
            byte[] bytes = jsonContent.getBytes(StandardCharsets.UTF_8);
            System.out.println("Saving config, size: " + bytes.length + " bytes");
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileName)
                    .build();
            s3Client.putObject(request, RequestBody.fromBytes(bytes));
        } catch (Exception e) {
            throw new RuntimeException("Failed to save config to S3", e);
        }
    }
}