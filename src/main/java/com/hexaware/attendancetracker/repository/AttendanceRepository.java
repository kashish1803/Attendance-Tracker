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

	Optional<Attendance> findByUserIdAndStartDate(Long userId, LocalDate startDate);

    List<Attendance> findByUserId(Long userId);

    List<Attendance> findByUserIdAndStatus(Long userId, AttendanceStatus status);

    boolean existsByUserIdAndStartDateAndIsWithdrawnFalse(
            Long userId,
            LocalDate startDate
    );
    
    Optional<Attendance> findByUserEmployeeIdAndStartDateAndIsWithdrawnFalse(
            String employeeId,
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

	List<Attendance> findByUserIdAndStatusInAndIsWithdrawnFalse(
            Long userId,
            List<AttendanceStatus> statuses
    );
	
	List<Attendance> findByUserInOrderByAppliedDateDesc(List<User> users);
	
	List<Attendance> findByUserInAndStatusInAndIsWithdrawnFalseOrderByStartDateDesc(
	        List<User> users,
	        List<AttendanceStatus> statuses
	);

	
    // New methods for ReportService
	
	List<Attendance> findByUserIdInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
	        List<Long> userIds,
	        LocalDate end,
	        LocalDate start
	);

}
