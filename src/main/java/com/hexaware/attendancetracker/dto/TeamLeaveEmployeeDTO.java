package com.hexaware.attendancetracker.dto;
import com.hexaware.attendancetracker.entity.enums.AttendanceStatus;

import lombok.*;

@Data
@Builder
public class TeamLeaveEmployeeDTO {
    private String employeeId;
    private String employeeName;
    private String projectId;
    private AttendanceStatus status;
    private String reason;
}
