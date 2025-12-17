package com.hexaware.attendancetracker.service;

import com.hexaware.attendancetracker.entity.Attendance;
// import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {

    Attendance applyLeave(Long userId, Attendance request);

    Attendance editLeave(Long leaveId, Long userId, Attendance updated);

    Attendance withdrawLeave(Long leaveId, Long requesterId);

    List<Attendance> getUserLeaves(Long userId);

    List<Attendance> getActiveLeaves(Long userId);
}