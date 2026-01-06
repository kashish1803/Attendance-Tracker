package com.hexaware.attendancetracker.repository;

import com.hexaware.attendancetracker.entity.Holiday;
// import com.hexaware.attendancetracker.entity.enums.HolidayType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    Optional<Holiday> findByDate(LocalDate date);

    // List<Holiday> findByTypeAndYear(HolidayType type, Integer year);

    List<Holiday> findByDateBetween(LocalDate from, LocalDate to);

    // List<Holiday> findByType(HolidayType type);
}
