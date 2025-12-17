package com.hexaware.attendancetracker.dto;

import com.hexaware.attendancetracker.entity.enums.AttendanceStatus;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportDTO {

    private LocalDate date;
    private AttendanceStatus status;
    private Boolean isWithdrawn;
}
