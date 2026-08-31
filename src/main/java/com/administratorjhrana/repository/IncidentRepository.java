package com.administratorjhrana.repository;

import com.administratorjhrana.model.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    @Query("SELECT i FROM Incident i " +
            "LEFT JOIN i.round r " +
            "LEFT JOIN r.report rep " +
            "WHERE rep.shiftId = :shiftId")
    List<Incident> findByShiftId(@Param("shiftId") String shiftId);
}