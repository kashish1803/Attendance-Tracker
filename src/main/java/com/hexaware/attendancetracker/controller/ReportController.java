package com.hexaware.attendancetracker.controller;

import com.hexaware.attendancetracker.entity.Attendance;
import com.hexaware.attendancetracker.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    // MONTHLY REPORT FOR A USER
    @GetMapping("/monthly/{requesterId}/user/{userId}")
    public ResponseEntity<List<Attendance>> getMonthlyReport(
            @PathVariable Long requesterId,
            @PathVariable Long userId,
            @RequestParam int month,
            @RequestParam int year
    ) {
        return ResponseEntity.ok(
                reportService.getMonthlyReport(requesterId, userId, month, year)
        );
    }

    // DATE RANGE REPORT
    @GetMapping("/range/{requesterId}/user/{userId}")
    public ResponseEntity<List<Attendance>> getDateRangeReport(
            @PathVariable Long requesterId,
            @PathVariable Long userId,
            @RequestParam LocalDate start,
            @RequestParam LocalDate end
    ) {
        return ResponseEntity.ok(
                reportService.getDateRangeReport(requesterId, userId, start, end)
        );
    }

    // PROJECT MONTHLY REPORT
    @GetMapping("/project/{requesterId}/{projectId}")
    public ResponseEntity<List<Attendance>> getProjectMonthlyReport(
            @PathVariable Long requesterId,
            @PathVariable String projectId,
            @RequestParam int month,
            @RequestParam int year
    ) {
        return ResponseEntity.ok(
                reportService.getProjectMonthlyReport(requesterId, projectId, month, year)
        );
    }

    // ALL EMPLOYEES MONTHLY REPORT
    @GetMapping("/global/{requesterId}")
    public ResponseEntity<List<Attendance>> getAllEmployeesReport(
            @PathVariable Long requesterId,
            @RequestParam int month,
            @RequestParam int year
    ) {
        return ResponseEntity.ok(
                reportService.getAllEmployeesMonthlyReport(requesterId, month, year)
        );
    }
}
