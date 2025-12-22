package com.hexaware.attendancetracker.dto;

import java.time.LocalDate;

import com.hexaware.attendancetracker.entity.enums.AttendanceStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeLeaveHistoryDTO {

    private String employeeId;
    private String employeeName;
    private String projectId;

    private LocalDate startDate;
    private LocalDate endDate;

    private AttendanceStatus status;
    private String reason;
}
