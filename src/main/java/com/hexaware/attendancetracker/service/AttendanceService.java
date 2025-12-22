package com.hexaware.attendancetracker.service;

import com.hexaware.attendancetracker.dto.AttendanceDTO;
import com.hexaware.attendancetracker.dto.EmployeeLeaveHistoryDTO;
import com.hexaware.attendancetracker.dto.TeamLeaveByDateDTO;
import com.hexaware.attendancetracker.entity.Attendance;
import com.hexaware.attendancetracker.entity.enums.AttendanceStatus;

import java.time.LocalDate;
// import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {

    Attendance applyLeave(Long userId, Attendance request);

    Attendance withdrawLeaveByContext(
            String employeeId,
            LocalDate startDate,
            Long requesterId
    );

    List<Attendance> getUserLeaves(Long userId);
    
    List<EmployeeLeaveHistoryDTO> getLeavesOfEmployeesUnderManager(Long managerUserId);
    
    List<AttendanceDTO> getMyAttendanceTillDate(Long userId);
    
    Attendance editEmployeeAttendance(
            Long managerUserId,
            String employeeId,
            LocalDate date,
            AttendanceStatus status,
            String reason
    );

    List<TeamLeaveByDateDTO> getMyTeamDailyLeaves(Long managerUserId);

}