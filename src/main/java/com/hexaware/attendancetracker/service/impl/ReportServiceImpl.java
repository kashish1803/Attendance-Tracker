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

    @Override
    public byte[] downloadMonthlyProjectReport(
            String projectId,
            int month,
            int year,
            User requester
    ) {

        // AUTHORIZATION
        List<User> users;

        if (requester.getRole() == Role.ADMIN) {
            users = userRepository.findByProjectId(projectId);
        } else if (requester.getRole() == Role.MANAGER) {
            users = userRepository.findByManagerEmployeeId(requester.getEmployeeId())
                    .stream()
                    .filter(u -> u.getProjectId().equals(projectId))
                    .toList();
        } else {
            throw new BadRequestException("Not authorized");
        }

        if (users.isEmpty()) {
            throw new BadRequestException("No users found for report");
        }

        List<Long> userIds =
                users.stream().map(User::getId).toList();

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<Attendance> records =
                attendanceRepository
                        .findByUserIdInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                                userIds, end, start
                        );

        // 🔄 Expand date-wise map
        Map<LocalDate, Map<Long, AttendanceStatus>> calendar = new TreeMap<>();

        for (Attendance a : records) {
            for (LocalDate d = a.getStartDate();
                 !d.isAfter(a.getEndDate());
                 d = d.plusDays(1)) {

                calendar
                    .computeIfAbsent(d, k -> new HashMap<>())
                    .put(a.getUser().getId(), a.getStatus());
            }
        }

        // 🧾 CSV BUILD
        StringBuilder csv = new StringBuilder();

        // Header
        csv.append("Date");
        for (User u : users) {
            csv.append(",").append(u.getFirstName()).append(" ").append(u.getLastName());
        }
        csv.append("\n");

        // Rows
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

            csv.append(date);

            for (User u : users) {
                AttendanceStatus status =
                        calendar.getOrDefault(date, Map.of()).get(u.getId());

                if (status == AttendanceStatus.LEAVE ||
                    status == AttendanceStatus.HALF_DAY ||
                    status == AttendanceStatus.MANDATORY_HOLIDAY ||
                    status == AttendanceStatus.OPTIONAL_HOLIDAY) {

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
