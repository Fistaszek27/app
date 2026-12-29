package com.example.buffet;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface StopRepository extends JpaRepository<Stop, Integer> {

    @Query("SELECT DISTINCT js.stop.id, j.line FROM JourneyStop js JOIN js.journey j ORDER BY j.line.number ASC")
    List<Object[]> findAllStopLines();
}
