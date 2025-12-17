package com.hexaware.attendancetracker.repository;

import com.hexaware.attendancetracker.entity.Attendance;
import com.hexaware.attendancetracker.entity.enums.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

	Optional<Attendance> findByUserIdAndStartDate(Long userId, LocalDate startDate);

    List<Attendance> findByUserId(Long userId);

    List<Attendance> findByUserIdAndStatus(Long userId, AttendanceStatus status);

    boolean existsByUserIdAndStartDateAndIsWithdrawnFalse(
            Long userId,
            LocalDate startDate
    );
    
	boolean existsByUserIdAndStartDate(Long userId, LocalDate startDate);
	
	boolean existsByUserIdAndStartDateAndIsWithdrawnFalseAndIdNot(
	        Long userId,
	        LocalDate startDate,
	        Long id
	);

	
	boolean existsByUserIdAndStartDateAndIdNot(
	        Long userId,
	        LocalDate startDate,
	        Long id
	);

	
    // New methods for ReportService

    // Get all attendance of a user in a date range
    List<Attendance> findByUserIdAndAppliedDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

    // Get attendance for multiple users in a date range (for project reports)
    List<Attendance> findByUserIdInAndAppliedDateBetween(List<Long> userIds, LocalDate startDate, LocalDate endDate);

    // Get all attendance records in a date range (for admin global report)
    List<Attendance> findByAppliedDateBetween(LocalDate startDate, LocalDate endDate);
}
