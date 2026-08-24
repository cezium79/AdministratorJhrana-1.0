package com.administratorjhrana.repository;

import com.administratorjhrana.model.CheckpointLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CheckpointLogRepository extends JpaRepository<CheckpointLog, Long> {

    @Query(value = "SELECT * FROM checkpoint_log l " +
            "JOIN rounds r ON l.round_id = r.id " +
            "JOIN reports rep ON r.report_id = rep.id " +
            "WHERE rep.employee_name = :employeeName " +
            "AND TO_TIMESTAMP(l.timestamp, 'DD.MM.YYYY HH24:MI:SS') BETWEEN :start AND :end",
            nativeQuery = true)
    List<CheckpointLog> findByEmployeeAndDateRange(@Param("employeeName") String employeeName,
                                                   @Param("start") LocalDateTime start,
                                                   @Param("end") LocalDateTime end);

    @Query("SELECT l FROM CheckpointLog l JOIN l.round r JOIN r.report rep WHERE rep.employeeName = :employeeName")
    List<CheckpointLog> findAllByEmployeeName(@Param("employeeName") String employeeName);
}