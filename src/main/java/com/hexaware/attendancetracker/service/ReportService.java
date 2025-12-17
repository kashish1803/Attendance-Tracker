package com.hexaware.attendancetracker.service;

import com.hexaware.attendancetracker.entity.Attendance;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {

    /**
     * Generate report for a single user for a given month.
     */
    List<Attendance> getMonthlyReport(Long requesterId, Long userId, int month, int year);

    /**
     * Generate report for a single user for a custom date range.
     */
    List<Attendance> getDateRangeReport(Long requesterId, Long userId, LocalDate startDate, LocalDate endDate);

    /**
     * Generate report for all users under a project for a given month.
     * Only accessible by manager/admin.
     */
    List<Attendance> getProjectMonthlyReport(Long requesterId, String projectId, int month, int year);

    /**
     * Generate report for all employees across projects for a given month.
     * Only accessible by admin.
     */
    List<Attendance> getAllEmployeesMonthlyReport(Long requesterId, int month, int year);
}
