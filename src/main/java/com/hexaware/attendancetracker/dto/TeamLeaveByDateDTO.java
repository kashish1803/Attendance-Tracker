package com.hexaware.attendancetracker.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.*;

@Data
@Builder
public class TeamLeaveByDateDTO {
    private LocalDate date;
    private List<TeamLeaveEmployeeDTO> employees;
}
