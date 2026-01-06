package com.hexaware.attendancetracker.service.impl;

import com.hexaware.attendancetracker.entity.Attendance;
import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.entity.enums.AttendanceStatus;
import com.hexaware.attendancetracker.entity.enums.Role;
import com.hexaware.attendancetracker.exception.BadRequestException;
import com.hexaware.attendancetracker.repository.AttendanceRepository;
import com.hexaware.attendancetracker.repository.UserRepository;
import com.hexaware.attendancetracker.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;

    // ================= ADMIN =================
    @Override
    public byte[] downloadMonthlyProjectReportForAdmin(
            String projectId,
            int month,
            int year,
            User requester
    ) {

        if (requester.getRole() != Role.ADMIN) {
            throw new BadRequestException("Only admin can download this report");
        }

        List<User> users = userRepository.findByProjectId(projectId);

        return generateMonthlyCsv(users, projectId, month, year);
    }

    // ================= MANAGER =================
    @Override
    public byte[] downloadMonthlyProjectReportForManager(
            int month,
            int year,
            User requester
    ) {

        if (requester.getRole() != Role.MANAGER) {
            throw new BadRequestException("Only manager can download this report");
        }

        String projectId = requester.getProjectId();

        List<User> users =
                userRepository.findByManagerEmployeeId(requester.getEmployeeId())
                        .stream()
                        .filter(u -> projectId.equals(u.getProjectId()))
                        .toList();

        return generateMonthlyCsv(users, projectId, month, year);
    }

    // ================= SHARED CSV BUILDER =================
    private byte[] generateMonthlyCsv(
            List<User> users,
            String projectId,
            int month,
            int year
    ) {

        if (users.isEmpty()) {
            throw new BadRequestException("No users found for report");
        }

        List<Long> userIds =
                users.stream().map(User::getId).toList();

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<Attendance> records =
                attendanceRepository
                        .findByUserIdInAndAttendanceDateBetween(
                                userIds, start, end
                        );

        // Date -> (UserId -> Status)
        Map<LocalDate, Map<Long, AttendanceStatus>> calendar = new TreeMap<>();

        for (Attendance a : records) {
            calendar
                .computeIfAbsent(a.getAttendanceDate(), d -> new HashMap<>())
                .put(a.getUser().getId(), a.getStatus());
        }

        // CSV
        StringBuilder csv = new StringBuilder();

        csv.append("Date");
        for (User u : users) {
            csv.append(",").append(u.getFirstName()).append(" ").append(u.getLastName());
        }
        csv.append("\n");

        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

            csv.append(date);

            for (User u : users) {
                AttendanceStatus status =
                        calendar.getOrDefault(date, Map.of()).get(u.getId());

                if (status != null && status != AttendanceStatus.PRESENT) {
                    csv.append(",").append(status.name());
                } else {
                    csv.append(",");
                }
            }
            csv.append("\n");
        }

        return csv.toString().getBytes();
    }
}

