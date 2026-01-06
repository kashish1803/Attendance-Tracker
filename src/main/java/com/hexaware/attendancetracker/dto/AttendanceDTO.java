package com.hexaware.attendancetracker.dto;

import com.hexaware.attendancetracker.entity.enums.AttendanceStatus;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceDTO {

    private Long id;
    private Long userId;
    private LocalDate attendanceDate;
    private LocalDate appliedDate;
    private AttendanceStatus status;
    private String reason;
    private Boolean isWithdrawn;
}

