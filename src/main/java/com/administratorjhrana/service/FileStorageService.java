package com.administratorjhrana.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class FileStorageService {

    @Value("${file.upload-dir:uploads/photos}")
    private String uploadDir;

    public String savePhoto(byte[] data, String originalFileName) {
        try {
            // Используем оригинальное имя файла
            String fileName = originalFileName;

            // Если имя содержит путь, извлекаем только имя файла
            if (fileName.contains("/") || fileName.contains("\\")) {
                fileName = fileName.substring(fileName.lastIndexOf("/") + 1);
                if (fileName.contains("\\")) {
                    fileName = fileName.substring(fileName.lastIndexOf("\\") + 1);
                }
            }

            // Проверяем, не существует ли уже файл с таким именем
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(fileName);

            // Если файл с таким именем уже существует, добавляем суффикс
            int counter = 1;
            String baseName = fileName;
            String extension = "";
            int dotIndex = fileName.lastIndexOf(".");
            if (dotIndex > 0) {
                baseName = fileName.substring(0, dotIndex);
                extension = fileName.substring(dotIndex);
            }

            while (Files.exists(filePath)) {
                fileName = baseName + "_" + counter + extension;
                filePath = uploadPath.resolve(fileName);
                counter++;
            }

            Files.write(filePath, data);
            log.info("Saved photo to: {}", filePath.toAbsolutePath());
            return filePath.toString();
        } catch (IOException e) {
            log.error("Failed to save photo", e);
            return null;
        }
    }
}
