package com.administratorjhrana.service;

import com.administratorjhrana.dto.ReportDTO;
import com.administratorjhrana.model.CheckpointLog;
import com.administratorjhrana.model.Report;
import com.administratorjhrana.model.Round;
import com.administratorjhrana.model.Violation;
import com.administratorjhrana.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import com.administratorjhrana.dto.*;
import lombok.RequiredArgsConstructor;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.administratorjhrana.dto.AttendanceRecord;
import java.time.LocalDate;
import com.administratorjhrana.repository.CheckpointLogRepository;



@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final StorageService storageService;
    @Autowired
    private CheckpointLogRepository checkpointLogRepository;

    @Autowired
    public ReportService(ReportRepository reportRepository, StorageService storageService) {
        this.reportRepository = reportRepository;
        this.storageService = storageService;
    }

    @Transactional
    public Report saveReport(ReportDTO dto, MultipartFile file) {
        Report report = new Report();
        updateReportFromDTO(report, dto);
        if (file != null && !file.isEmpty()) {
            String filename = storageService.saveFile(file);
            report.setFilePath(filename);
            report.setSize(file.getSize());
            String lowerName = filename.toLowerCase();
            if (lowerName.endsWith(".pdf")) {
                report.setPdfUrl(filename);
            } else if (lowerName.endsWith(".html") || lowerName.endsWith(".htm")) {
                report.setHtmlUrl(filename);
                try {
                    report.setHtmlContent(readFileContent(filename));
                } catch (IOException e) {
                    // ignore
                }
            }
        }
        report.setDate(dto.getDate() != null ? dto.getDate() : LocalDateTime.now());
        report.setTitle(dto.getTitle() != null ? dto.getTitle() : "Отчёт от " + LocalDateTime.now().toLocalDate());
        report.setGuardName(dto.getGuardName());
        report.setEmployeeName(dto.getGuardName()); // ← ДОБАВЛЕНО
        report.setNotes(dto.getNotes());
        return reportRepository.save(report);
    }
    private LocalDateTime parseDateTime(String dateStr) {
        if (dateStr == null) return null;
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
            return LocalDateTime.parse(dateStr, formatter);
        } catch (Exception e) {
            return null;
        }
    }
    @Transactional
    public Report saveReportFromDto(ReportSubmissionDTO dto) {
        Report report = new Report();
        report.setTitle("Отчет: " + dto.getShiftId());
        report.setGuardName(dto.getEmployeeName());
        report.setEmployeeName(dto.getEmployeeName()); // ← добавлено
        report.setDate(parseDateTime(dto.getStartTime()));
        report.setNotes("Strict sequence: " + dto.getStrictSequenceEnabled());

        // Создание раундов
        List<Round> rounds = new ArrayList<>();
        if (dto.getRounds() != null) {
            for (RoundDTO roundDto : dto.getRounds()) {
                Round round = new Round();
                round.setRoundId(roundDto.getRoundId());
                round.setRouteName(roundDto.getRouteName());
                if (roundDto.getSequenceViolations() != null && !roundDto.getSequenceViolations().isEmpty()) {
                    Violation violation = new Violation();
                    violation.setType("SEQUENCE_BREACH");
                    violation.setDescription("Нарушение: " + roundDto.getSequenceViolations());
                    violation.setSeverity("HIGH");
                    round.getViolations().add(violation);
                }
                rounds.add(round);
                report.addRound(round);
            }
        }

        // Создание логов
        if (dto.getLogs() != null) {
            for (LogDTO logDto : dto.getLogs()) {
                CheckpointLog log = new CheckpointLog();
                log.setCheckpointId(logDto.getCheckpointId());
                log.setCheckpointName(logDto.getCheckpointName());
                log.setTimestamp(logDto.getTimestamp().toString());
                log.setRouteName(logDto.getRouteName());
                log.setSequenceIndex(logDto.getSequenceIndex());
                log.setIsSequenceCorrect(logDto.getIsSequenceCorrect());
                log.setScanType(logDto.getScanType());
                log.setActionType(logDto.getActionType());
                log.setSequenceErrorType(logDto.getSequenceErrorType());
                log.setInputValue(logDto.getInputValue());
                log.setPhotoPath(logDto.getPhotoPath());
                log.setAnswer(logDto.getAnswer());

                if (logDto.getRoundId() != null && rounds != null) {
                    Round matchedRound = rounds.stream()
                            .filter(r -> String.valueOf(r.getRoundNumber()).equals(logDto.getRoundId()))
                            .findFirst().orElse(null);
                    if (matchedRound != null) {
                        log.setRound(matchedRound);
                        matchedRound.getLogs().add(log);
                    }
                }
            }
        }

        return reportRepository.save(report);
    }
    @Transactional
    public Report saveReportFromUrl(ReportDTO dto, String fileUrl) {
        Report report = new Report();
        updateReportFromDTO(report, dto);

        try {
            String extension = "";
            if (fileUrl.contains(".")) {
                extension = fileUrl.substring(fileUrl.lastIndexOf("."));
            }
            String filename = UUID.randomUUID() + extension;
            Path targetPath = storageService.getFile(filename);
            try (InputStream in = new URL(fileUrl).openStream()) {
                Files.copy(in, targetPath);
            }
            report.setFilePath(filename);
            report.setSize(Files.size(targetPath));
            String lowerName = filename.toLowerCase();
            if (lowerName.endsWith(".pdf")) {
                report.setPdfUrl(filename);
            } else if (lowerName.endsWith(".html") || lowerName.endsWith(".htm")) {
                report.setHtmlUrl(filename);
                report.setHtmlContent(readFileContentFromUrl(fileUrl));
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not download file from URL: " + fileUrl, e);
        }

        report.setDate(dto.getDate() != null ? dto.getDate() : LocalDateTime.now());
        report.setTitle(dto.getTitle() != null ? dto.getTitle() : "Отчёт от " + LocalDateTime.now().toLocalDate());
        report.setGuardName(dto.getGuardName());
        report.setNotes(dto.getNotes());
        return reportRepository.save(report);
    }

    private String readFileContent(String filename) throws IOException {
        Path path = storageService.getFile(filename);
        String content = Files.readString(path, StandardCharsets.UTF_8);
        if (content.length() > 50000) {
            content = content.substring(0, 50000);
        }
        return content;
    }

    private String readFileContentFromUrl(String fileUrl) throws IOException {
        String content = new String(new URL(fileUrl).openStream().readAllBytes(), StandardCharsets.UTF_8);
        if (content.length() > 50000) {
            content = content.substring(0, 50000);
        }
        return content;
    }

    private void updateReportFromDTO(Report report, ReportDTO dto) {
        if (dto.getTitle() != null) {
            report.setTitle(dto.getTitle());
        }
        if (dto.getGuardName() != null) {
            report.setGuardName(dto.getGuardName());
            report.setEmployeeName(dto.getGuardName()); // ← ДОБАВЛЕНО
        }
        if (dto.getNotes() != null) {
            report.setNotes(dto.getNotes());
        }
    }

    @Transactional(readOnly = true)
    public Page<Report> getReports(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("DESC")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return reportRepository.findAllByOrderByUploadedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Report> getReports(int page, int size, String sortBy, String direction,
                                   String guardName, String title, LocalDateTime dateFrom, LocalDateTime dateTo) {
        Pageable pageable = PageRequest.of(page, size,
                direction.equalsIgnoreCase("DESC")
                        ? Sort.by(sortBy).descending()
                        : Sort.by(sortBy).ascending());

        if (dateFrom != null && dateTo != null) {
            return reportRepository.findByDateBetween(dateFrom, dateTo, pageable);
        }
        if (guardName != null && !guardName.isEmpty()) {
            return reportRepository.findByGuardNameContainingIgnoreCase(guardName, pageable);
        }
        if (title != null && !title.isEmpty()) {
            return reportRepository.findByTitleContainingIgnoreCase(title, pageable);
        }
        return reportRepository.findAllByOrderByUploadedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Report getReportById(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found with id: " + id));
    }

    @Transactional
    public Report updateReport(Long id, ReportDTO dto) {
        Report report = getReportById(id);
        if (dto.getTitle() != null) {
            report.setTitle(dto.getTitle());
        }
        if (dto.getGuardName() != null) {
            report.setGuardName(dto.getGuardName());
        }
        if (dto.getDate() != null) {
            report.setDate(dto.getDate());
        }
        if (dto.getNotes() != null) {
            report.setNotes(dto.getNotes());
        }
        return reportRepository.save(report);
    }

    @Transactional
    public Report saveReportFromFile(ReportDTO dto, String filePath) {
        Report report = new Report();
        report.setTitle(dto.getTitle() != null ? dto.getTitle() : "Отчёт от " + LocalDateTime.now().toLocalDate());
        report.setGuardName(dto.getGuardName());
        report.setEmployeeName(dto.getGuardName());
        report.setDate(dto.getDate() != null ? dto.getDate() : LocalDateTime.now());
        report.setNotes(dto.getNotes());
        report.setFilePath(filePath);
        
        String lowerFilename = filePath.toLowerCase();
        if (lowerFilename.endsWith(".pdf")) {
            report.setPdfUrl(filePath);
        } else if (lowerFilename.endsWith(".html") || lowerFilename.endsWith(".htm")) {
            report.setHtmlUrl(filePath);
            try {
                report.setHtmlContent(Files.readString(storageService.getFile(filePath), StandardCharsets.UTF_8));
                if (report.getHtmlContent().length() > 50000) {
                    report.setHtmlContent(report.getHtmlContent().substring(0, 50000));
                }
            } catch (IOException e) {
                // ignore
            }
        }
        
        try {
            report.setSize(Files.size(storageService.getFile(filePath)));
        } catch (IOException e) {
            // ignore
        }
        
        return reportRepository.save(report);
    }

    @Transactional
    public void deleteReport(Long id) {
        Report report = getReportById(id);
        if (report.getFilePath() != null) {
            storageService.deleteFile(report.getFilePath());
        }
        reportRepository.delete(report);
    }

    @Transactional(readOnly = true)
    public List<String> getDistinctGuardNames() {
        return reportRepository.findDistinctGuardNames();
    }

    public List<String> getDistinctEmployeeNames() {
        return reportRepository.findDistinctEmployeeNames();
    }
    @Transactional(readOnly = true)
    public List<String> getDistinctTitles() {
        return reportRepository.findDistinctTitles();
    }

    public StorageService getStorageService() {
        return storageService;
    }
    public List<AttendanceRecord> getEmployeeAttendance(String employeeName, LocalDate dateFrom, LocalDate dateTo) {
        // Получаем все логи по имени сотрудника
        List<CheckpointLog> allLogs = checkpointLogRepository.findAllByEmployeeName(employeeName);
        if (allLogs.isEmpty()) {
            return new ArrayList<>();
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        LocalDateTime start = dateFrom.atStartOfDay();
        LocalDateTime end = dateTo.atTime(23, 59, 59);

        // Фильтруем по дате
        List<CheckpointLog> logs = allLogs.stream()
                .filter(log -> {
                    try {
                        LocalDateTime logTime = LocalDateTime.parse(log.getTimestamp(), formatter);
                        return !logTime.isBefore(start) && !logTime.isAfter(end);
                    } catch (Exception e) {
                        return false; // игнорируем некорректные даты
                    }
                })
                .collect(Collectors.toList());

        if (logs.isEmpty()) {
            return new ArrayList<>();
        }

        // Группировка по дням
        Map<LocalDate, List<CheckpointLog>> logsByDay = logs.stream()
                .collect(Collectors.groupingBy(log ->
                        LocalDateTime.parse(log.getTimestamp(), formatter).toLocalDate()
                ));

        List<AttendanceRecord> records = new ArrayList<>();
        for (Map.Entry<LocalDate, List<CheckpointLog>> entry : logsByDay.entrySet()) {
            LocalDate day = entry.getKey();
            List<CheckpointLog> dayLogs = entry.getValue();
            dayLogs.sort(Comparator.comparing(log -> LocalDateTime.parse(log.getTimestamp(), formatter)));

            AttendanceRecord record = new AttendanceRecord();
            record.setDate(day);
            record.setEmployeeName(employeeName);
            record.setFirstEntry(LocalDateTime.parse(dayLogs.get(0).getTimestamp(), formatter).toLocalTime().toString());
            record.setLastExit(LocalDateTime.parse(dayLogs.get(dayLogs.size() - 1).getTimestamp(), formatter).toLocalTime().toString());
            record.setTotalCheckpoints(dayLogs.size());
            record.setCheckpointNames(dayLogs.stream()
                    .map(CheckpointLog::getCheckpointName)
                    .collect(Collectors.toList()));
            records.add(record);
        }
        return records;
    }}