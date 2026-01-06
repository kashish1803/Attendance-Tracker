package com.hexaware.attendancetracker.repository;

import com.hexaware.attendancetracker.entity.Attendance;
import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.entity.enums.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

	Optional<Attendance> findByUserIdAndAttendanceDate(
            Long userId,
            LocalDate attendanceDate
    );

    boolean existsByUserIdAndAttendanceDate(
            Long userId,
            LocalDate attendanceDate
    );

    List<Attendance> findByUserIdAndStatusIn(
            Long userId,
            List<AttendanceStatus> statuses
    );

    List<Attendance> findByUserId(Long userId);

    List<Attendance> findByUserInOrderByAttendanceDateDesc(List<User> users);
    
    List<Attendance> findByUserInAndStatusInAndIsWithdrawnFalseOrderByAttendanceDateDesc(
            List<User> users,
            List<AttendanceStatus> statuses
    );

    void deleteByUserIdAndAttendanceDate(
            Long userId,
            LocalDate attendanceDate
    );

	
    // New methods for ReportService
    // For monthly report
    List<Attendance> findByUserIdInAndAttendanceDateBetween(
            List<Long> userIds,
            LocalDate start,
            LocalDate end
    );


}
