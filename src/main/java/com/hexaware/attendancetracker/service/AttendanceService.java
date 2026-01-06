package com.hexaware.attendancetracker.service;

import com.hexaware.attendancetracker.dto.AttendanceDTO;
import com.hexaware.attendancetracker.dto.EmployeeLeaveHistoryDTO;
import com.hexaware.attendancetracker.dto.TeamLeaveByDateDTO;
import com.hexaware.attendancetracker.entity.Attendance;
import com.hexaware.attendancetracker.entity.enums.AttendanceStatus;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {

	Attendance applyAttendance(
            Long userId,
            LocalDate date,
            AttendanceStatus status
    );

    List<Attendance> getUserLeaves(Long userId);

    List<AttendanceDTO> getMyAttendanceTillDate(Long userId);

    List<EmployeeLeaveHistoryDTO> getLeavesOfEmployeesUnderManager(
            Long managerUserId
    );
    
    Attendance editMyAttendance(
            Long userId,
            LocalDate date,
            AttendanceStatus status
    );

    List<TeamLeaveByDateDTO> getMyTeamDailyLeaves(Long managerUserId);

    /*
    Attendance withdrawLeaveByContext(
            String employeeId,
            LocalDate startDate,
            Long requesterId
    );
    */

    /*
    Attendance editEmployeeAttendance(
            Long managerUserId,
            String employeeId,
            LocalDate date,
            AttendanceStatus status,
            String reason
    );
    */

}