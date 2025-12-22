package com.hexaware.attendancetracker.dto;

import com.hexaware.attendancetracker.entity.enums.AttendanceStatus;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceEditRequestDTO {

    private String employeeId;
    private LocalDate date;
    private AttendanceStatus status;
    private String reason;
}
