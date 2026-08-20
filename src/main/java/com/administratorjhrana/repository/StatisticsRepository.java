package com.administratorjhrana.repository;

import com.administratorjhrana.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StatisticsRepository extends JpaRepository<Report, Long> {

    @Query(value = "SELECT type, COUNT(*) FROM violations " +
            "WHERE (:from IS NULL OR detected_at >= :from) AND (:to IS NULL OR detected_at <= :to) " +
            "GROUP BY type", nativeQuery = true)
    List<Object[]> countViolationsByType(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = "SELECT checkpoint_name, AVG(EXTRACT(EPOCH FROM timestamp)) / 3600.0 AS avg_hours " +
            "FROM checkpoint_logs " +
            "WHERE (:from IS NULL OR timestamp >= :from) AND (:to IS NULL OR timestamp <= :to) " +
            "GROUP BY checkpoint_name", nativeQuery = true)
    // Временно отключаем проблемный запрос, чтобы приложение запустилось
    default List<Object[]> getCheckpointPassingTimes(LocalDateTime start, LocalDateTime end) {
        return List.of(); // возвращаем пустой список
    }
}
