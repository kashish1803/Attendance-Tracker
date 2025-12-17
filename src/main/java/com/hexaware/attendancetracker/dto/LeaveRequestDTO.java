package com.hexaware.attendancetracker.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveRequestDTO {

    private Long userId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
}
