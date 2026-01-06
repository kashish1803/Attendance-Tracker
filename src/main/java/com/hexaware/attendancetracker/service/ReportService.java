package com.hexaware.attendancetracker.service;

import com.hexaware.attendancetracker.entity.User;


public interface ReportService {

    byte[] downloadMonthlyProjectReportForAdmin(
            String projectId,
            int month,
            int year,
            User requester
    );

    byte[] downloadMonthlyProjectReportForManager(
            int month,
            int year,
            User requester
    );
}

