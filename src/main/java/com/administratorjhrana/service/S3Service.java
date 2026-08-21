package com.administratorjhrana.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class S3Service {

    @Autowired
    private S3Client s3Client;

    @Value("${s3.bucket-name}")
    private String bucketName;

    private static final String DEVICE_ROOT = "settings/"; // корневая папка для всех устройств

    /**
     * Возвращает список идентификаторов устройств (папок внутри settings/).
     */
    public List<String> listDevices() {
        ListObjectsV2Request request = ListObjectsV2Request.builder()
                .bucket(bucketName)
                .prefix(DEVICE_ROOT)
                .delimiter("/")
                .build();
        ListObjectsV2Response response = s3Client.listObjectsV2(request);
        return response.commonPrefixes().stream()
                .map(CommonPrefix::prefix)
                .map(p -> p.replace(DEVICE_ROOT, "").replace("/", "")) // убираем "settings/" и слеш
                .collect(Collectors.toList());
    }

    /**
     * Находит файл настроек внутри папки устройства.
     * Ищет файл с префиксом "settings_" в папке settings/{deviceId}/
     */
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
        // Берём самый свежий (по дате изменения)
        S3Object latest = objects.stream()
                .max(Comparator.comparing(S3Object::lastModified))
                .orElseThrow(() -> new RuntimeException("No config file"));
        return latest.key();
    }

    /**
     * Читает содержимое файла по полному ключу.
     */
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

    /**
     * Сохраняет содержимое в файл по ключу.
     */
    public void saveFileContent(String key, String content) {
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
        s3Client.putObject(request, RequestBody.fromBytes(content.getBytes(StandardCharsets.UTF_8)));
    }
}