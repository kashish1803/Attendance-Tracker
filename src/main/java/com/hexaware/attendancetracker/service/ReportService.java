package com.hexaware.attendancetracker.service;

import com.hexaware.attendancetracker.entity.User;


public interface ReportService {

	byte[] downloadMonthlyProjectReport(
	        String projectId,
	        int month,
	        int year,
	        User requester
	);

}
