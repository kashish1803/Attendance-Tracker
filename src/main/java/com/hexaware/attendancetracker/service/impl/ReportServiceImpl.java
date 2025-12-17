package com.hexaware.attendancetracker.service.impl;

import com.hexaware.attendancetracker.entity.Attendance;
import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.entity.enums.Role;
import com.hexaware.attendancetracker.exception.BadRequestException;
import com.hexaware.attendancetracker.exception.ResourceNotFoundException;
import com.hexaware.attendancetracker.repository.AttendanceRepository;
import com.hexaware.attendancetracker.repository.UserRepository;
import com.hexaware.attendancetracker.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;

    @Override
    public List<Attendance> getMonthlyReport(Long requesterId, Long userId, int month, int year) {
        User requester = getUser(requesterId);
        User targetUser = getUser(userId);

        // Check permission
        if (!canAccessUser(requester, targetUser)) {
            throw new BadRequestException("You do not have permission to access this user's report.");
        }

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        return attendanceRepository.findByUserIdAndAppliedDateBetween(userId, start, end);
    }

    @Override
    public List<Attendance> getDateRangeReport(Long requesterId, Long userId, LocalDate startDate, LocalDate endDate) {
        User requester = getUser(requesterId);
        User targetUser = getUser(userId);

        // Check permission
        if (!canAccessUser(requester, targetUser)) {
            throw new BadRequestException("You do not have permission to access this user's report.");
        }

        return attendanceRepository.findByUserIdAndAppliedDateBetween(userId, startDate, endDate);
    }

    @Override
    public List<Attendance> getProjectMonthlyReport(Long requesterId, String projectId, int month, int year) {
        User requester = getUser(requesterId);

        // Only MANAGER or ADMIN can access project reports
        if (requester.getRole() != Role.MANAGER && requester.getRole() != Role.ADMIN) {
            throw new BadRequestException("Only manager or admin can access project reports.");
        }

        if (requester.getRole() == Role.MANAGER && !requester.getProjectId().equals(projectId)) {
            throw new BadRequestException("Managers can only access reports of their own project.");
        }

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<User> users = userRepository.findByProjectId(projectId);
        List<Long> userIds = users.stream().map(User::getId).collect(Collectors.toList());

        return attendanceRepository.findByUserIdInAndAppliedDateBetween(userIds, start, end);
    }

    @Override
    public List<Attendance> getAllEmployeesMonthlyReport(Long requesterId, int month, int year) {
        User requester = getUser(requesterId);

        // Only ADMIN can access all employees
        if (requester.getRole() != Role.ADMIN) {
            throw new BadRequestException("Only admin can access global reports.");
        }

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        return attendanceRepository.findByAppliedDateBetween(start, end);
    }

    // -----------------------------
    // Helper methods
    // -----------------------------
    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }

    private boolean canAccessUser(User requester, User target) {
        if (requester.getRole() == Role.ADMIN) return true;
        if (requester.getRole() == Role.MANAGER && requester.getProjectId().equals(target.getProjectId()))
            return true;
        return requester.getId().equals(target.getId());
    }
}
