package com.hexaware.attendancetracker.controller;

import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;


@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    // ADMIN → projectId required
    @GetMapping("/admin/monthly")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> downloadAdminMonthlyReport(
            @RequestParam String projectId,
            @RequestParam int month,
            @RequestParam int year,
            Authentication authentication
    ) {
        User requester = (User) authentication.getPrincipal();

        byte[] data =
                reportService.downloadMonthlyProjectReportForAdmin(
                        projectId, month, year, requester
                );

        String filename = projectId + "_" + month + "_" + year + ".csv";

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=" + filename)
                .header("Content-Type", "text/csv")
                .body(data);
    }

    // MANAGER → projectId inferred
    @GetMapping("/manager/monthly")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<byte[]> downloadManagerMonthlyReport(
            @RequestParam int month,
            @RequestParam int year,
            Authentication authentication
    ) {
        User requester = (User) authentication.getPrincipal();

        byte[] data =
                reportService.downloadMonthlyProjectReportForManager(
                        month, year, requester
                );

        String filename =
                requester.getProjectId() + "_" + month + "_" + year + ".csv";

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=" + filename)
                .header("Content-Type", "text/csv")
                .body(data);
    }
}
