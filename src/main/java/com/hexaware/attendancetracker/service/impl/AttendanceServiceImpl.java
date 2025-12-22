package com.hexaware.attendancetracker.service.impl;

import com.hexaware.attendancetracker.dto.AttendanceDTO;
import com.hexaware.attendancetracker.dto.EmployeeLeaveHistoryDTO;
import com.hexaware.attendancetracker.dto.TeamLeaveByDateDTO;
import com.hexaware.attendancetracker.dto.TeamLeaveEmployeeDTO;
import com.hexaware.attendancetracker.entity.Attendance;
//import com.hexaware.attendancetracker.entity.Holiday;
import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.entity.enums.AttendanceStatus;
import com.hexaware.attendancetracker.entity.enums.Role;
//import com.hexaware.attendancetracker.entity.enums.HolidayType;
//import com.hexaware.attendancetracker.entity.enums.Role;
import com.hexaware.attendancetracker.exception.BadRequestException;
import com.hexaware.attendancetracker.exception.ResourceNotFoundException;
import com.hexaware.attendancetracker.repository.AttendanceRepository;
import com.hexaware.attendancetracker.repository.UserRepository;
import com.hexaware.attendancetracker.service.AttendanceService;
import com.hexaware.attendancetracker.service.HolidayService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final HolidayService holidayService;

    private List<LocalDate> datesBetween(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) return Collections.emptyList();
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        List<LocalDate> list = new ArrayList<>((int) days);
        for (long i = 0; i < days; i++) {
            list.add(start.plusDays(i));
        }
        return list;
    }

    private boolean isWeekend(LocalDate date) {
        DayOfWeek d = date.getDayOfWeek();
        return d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY;
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    /*
      Apply leave / half-day / optional-holiday
      req.status determines the kind:
       - LEAVE     => full days range, reason required
       - HALF_DAY  => must be single day (start==end)
       - OPTIONAL_HOLIDAY => must be single day and date must be in optional holiday list
     */
    @Override
    @Transactional
    public Attendance applyLeave(Long userId, Attendance req) {
        User user = findUser(userId);
        LocalDate today = LocalDate.now();

        if (req.getStartDate() == null || req.getEndDate() == null) {
            throw new BadRequestException("startDate and endDate are required");
        }

        // Validate date order
        if (req.getEndDate().isBefore(req.getStartDate())) {
            throw new BadRequestException("endDate must be on or after startDate");
        }

        // If any date in range is a mandatory holiday or weekend -> cannot apply leave there
        List<LocalDate> days = datesBetween(req.getStartDate(), req.getEndDate());
        for (LocalDate d : days) {
            if (isWeekend(d) || holidayService.isMandatoryHoliday(d)) {
                throw new BadRequestException("Cannot apply leave on mandatory holiday or weekend: " + d);
            }
        }

        // Employee rule: startDate must be in future
        if (!req.getStartDate().isAfter(today)) {
            throw new BadRequestException("Leave start date must be in the future.");
        }

        AttendanceStatus status = req.getStatus() == null ? AttendanceStatus.LEAVE : req.getStatus();

        if (status == AttendanceStatus.LEAVE) {
            // reason mandatory
            if (req.getReason() == null || req.getReason().isBlank()) {
                throw new BadRequestException("Reason is required for leave.");
            }

            // duplicates check: ensure no attendance record exists for the user in requested applied dates
            List<LocalDate> conflicts = days.stream()
                    .filter(d ->
                            attendanceRepository.existsByUserIdAndStartDateAndIsWithdrawnFalse(
                                    userId,
                                    d
                            )
                    )
                    .collect(Collectors.toList());

            if (!conflicts.isEmpty()) {
                throw new BadRequestException("Attendance already exists for dates: " + conflicts);
            }

            
            // create one Attendance entry representing the leave range (based on your schema you store start/end)
            Attendance leave = Attendance.builder()
                    .user(user)
                    .appliedDate(LocalDate.now())   // actual applied date
                    .startDate(req.getStartDate())  // leave start
                    .endDate(req.getEndDate())
                    .reason(req.getReason())
                    .status(AttendanceStatus.LEAVE)
                    .isWithdrawn(false)
                    .build();


            return attendanceRepository.save(leave);
        }

        if (status == AttendanceStatus.HALF_DAY) {
            // must be single date
            if (!req.getStartDate().equals(req.getEndDate())) {
                throw new BadRequestException("Half-day must be for a single date (startDate == endDate).");
            }
            LocalDate d = req.getStartDate();
            if (!d.isAfter(today)) {
                throw new BadRequestException("Half-day must be for a future date.");
            }
            if (attendanceRepository.existsByUserIdAndStartDateAndIsWithdrawnFalse(userId, d)) {
                throw new BadRequestException("Attendance already exists for date: " + d);
            }

            Attendance hd = Attendance.builder()
                    .user(user)
                    .appliedDate(today)
                    .startDate(d)
                    .endDate(d)
                    .status(AttendanceStatus.HALF_DAY)
                    .reason(req.getReason())
                    .isWithdrawn(false)
                    .build();
            return attendanceRepository.save(hd);
        }

        if (status == AttendanceStatus.OPTIONAL_HOLIDAY) {
            // must be single date and present in optional holiday list
            if (!req.getStartDate().equals(req.getEndDate())) {
                throw new BadRequestException("Optional holiday must be a single date.");
            }
            LocalDate d = req.getStartDate();
            if (!d.isAfter(today)) {
                throw new BadRequestException("Optional holiday must be for a future date.");
            }
            if (!holidayService.isOptionalHoliday(d)) {
                throw new BadRequestException("Not an optional holiday: " + d);
            }
            if (attendanceRepository.existsByUserIdAndStartDateAndIsWithdrawnFalse(userId, d)) {
                throw new BadRequestException("Attendance already exists for date: " + d);
            }

            Attendance oh = Attendance.builder()
                    .user(user)
                    .appliedDate(today)
                    .startDate(d)
                    .endDate(d)
                    .status(AttendanceStatus.OPTIONAL_HOLIDAY)
                    .reason(req.getReason())
                    .isWithdrawn(false)
                    .build();
            return attendanceRepository.save(oh);
        }

        throw new BadRequestException("Unsupported attendance status for apply: " + status);
    }


    /* withdrawLeave: same semantics plus optional holiday/have to obey 15-day rule for employee.
       Manager can withdraw future leaves of employees in same project. */
    @Override
    @Transactional
    public Attendance withdrawLeaveByContext(
            String employeeEmployeeId,
            LocalDate startDate,
            Long requesterId
    ) {
        User requester = findUser(requesterId);

        Attendance leave = attendanceRepository
                .findByUserEmployeeIdAndStartDateAndIsWithdrawnFalse(
                        employeeEmployeeId, startDate
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave not found for employeeId=" + employeeEmployeeId +
                        " on date=" + startDate
                ));

        User leaveOwner = leave.getUser();
        LocalDate today = LocalDate.now();

        switch (requester.getRole()) {

            case EMPLOYEE:
                // own leave only
                if (!leaveOwner.getId().equals(requesterId)) {
                    throw new BadRequestException("You can withdraw only your own leave");
                }

                long daysGap = ChronoUnit.DAYS.between(today, leave.getStartDate());
                if (daysGap < 15) {
                    throw new BadRequestException(
                            "Leave can be withdrawn only if start date is at least 15 days away"
                    );
                }
                break;

            case MANAGER:
                // manager → only his employees
                if (!leaveOwner.getManagerEmployeeId()
                        .equals(requester.getEmployeeId())) {
                    throw new BadRequestException(
                            "You can withdraw leave only for employees reporting to you"
                    );
                }
                break;

            case ADMIN:
                // admin → same project
                if (!leaveOwner.getProjectId()
                        .equals(requester.getProjectId())) {
                    throw new BadRequestException(
                            "Admin can withdraw leaves only within same project"
                    );
                }
                break;
        }

        // Withdraw
        leave.setIsWithdrawn(true);
        leave.setStatus(AttendanceStatus.PRESENT);

        return attendanceRepository.save(leave);
    }


    // own leaves and holidays
    @Override
    public List<Attendance> getUserLeaves(Long userId) {
        findUser(userId);

        return attendanceRepository.findByUserIdAndStatusInAndIsWithdrawnFalse(
                userId,
                List.of(
                        AttendanceStatus.LEAVE,
                        AttendanceStatus.HALF_DAY,
                        AttendanceStatus.OPTIONAL_HOLIDAY
                )
        );
    }

    @Override
    public List<EmployeeLeaveHistoryDTO> getLeavesOfEmployeesUnderManager(Long managerUserId) {

        User manager = findUser(managerUserId);

        if (manager.getRole() != Role.MANAGER && manager.getRole() != Role.ADMIN) {
            throw new BadRequestException("Only manager or admin can view employee leaves");
        }

        // 1️⃣ Find employees reporting to this manager
        List<User> employees =
                userRepository.findByManagerEmployeeId(manager.getEmployeeId());

        if (employees.isEmpty()) {
            return Collections.emptyList();
        }

        // 2️⃣ Fetch leave records
        List<Attendance> leaves =
                attendanceRepository.findByUserInOrderByAppliedDateDesc(employees);

        // 3️⃣ Map to DTO
        return leaves.stream()
                .map(a -> EmployeeLeaveHistoryDTO.builder()
                        .employeeId(a.getUser().getEmployeeId())
                        .employeeName(
                                a.getUser().getFirstName() + " " + a.getUser().getLastName()
                        )
                        .projectId(a.getUser().getProjectId())
                        .startDate(a.getStartDate())
                        .endDate(a.getEndDate())
                        .status(a.getStatus())
                        .reason(a.getReason())
                        .build()
                )
                .collect(Collectors.toList());
    }

    @Override
    public List<AttendanceDTO> getMyAttendanceTillDate(Long userId) {

        User user = findUser(userId);

        LocalDate start = user.getJoiningDate();
        LocalDate end = LocalDate.now();

        // 1. Fetch attendance records (leaves, half-days, optional holidays)
        List<Attendance> records =
                attendanceRepository.findByUserId(userId);

        Map<LocalDate, Attendance> attendanceMap = new HashMap<>();
        for (Attendance a : records) {
            LocalDate d = a.getStartDate();
            while (!d.isAfter(a.getEndDate())) {
                attendanceMap.put(d, a);
                d = d.plusDays(1);
            }
        }

        List<AttendanceDTO> result = new ArrayList<>();

        // 2. Build timeline
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

            // Mandatory holiday
            if (holidayService.isMandatoryHoliday(date)) {
                result.add(buildDTO(date, AttendanceStatus.MANDATORY_HOLIDAY, null));
                continue;
            }

            // Weekend (optional – keep or skip)
            DayOfWeek d = date.getDayOfWeek();
            if (d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY) {
                continue; // or mark as WEEKEND if you add enum later
            }

            // Leave / Half-day / Optional holiday
            if (attendanceMap.containsKey(date)) {
                Attendance a = attendanceMap.get(date);
                result.add(buildDTO(date, a.getStatus(), a.getReason()));
            } else {
                // Default PRESENT
                result.add(buildDTO(date, AttendanceStatus.PRESENT, null));
            }
        }

        return result;
    }

    private AttendanceDTO buildDTO(
            LocalDate date,
            AttendanceStatus status,
            String reason
    ) {
        return AttendanceDTO.builder()
                .startDate(date)
                .endDate(date)
                .status(status)
                .reason(reason)
                .build();
    }

    @Override
    @Transactional
    public Attendance editEmployeeAttendance(
            Long managerUserId,
            String employeeId,
            LocalDate date,
            AttendanceStatus status,
            String reason
    ) {
        User manager = findUser(managerUserId);

        if (manager.getRole() != Role.MANAGER) {
            throw new BadRequestException("Only manager can edit attendance");
        }

        // No future dates
        if (date.isAfter(LocalDate.now())) {
            throw new BadRequestException("Cannot mark attendance for future dates");
        }

        User employee = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        // Ensure reporting hierarchy
        if (!employee.getManagerEmployeeId().equals(manager.getEmployeeId())) {
            throw new BadRequestException("Employee does not report to you");
        }

        Attendance attendance = attendanceRepository
                .findByUserEmployeeIdAndStartDateAndIsWithdrawnFalse(employeeId, date)
                .orElseGet(() -> Attendance.builder()
                        .user(employee)
                        .appliedDate(LocalDate.now())
                        .startDate(date)
                        .endDate(date)
                        .build()
                );

        attendance.setStatus(status);
        attendance.setReason(reason);
        attendance.setIsWithdrawn(false);

        return attendanceRepository.save(attendance);
    }
    
    
    @Override
    public List<TeamLeaveByDateDTO> getMyTeamDailyLeaves(Long managerUserId) {

        User manager = findUser(managerUserId);

        if (manager.getRole() != Role.MANAGER) {
            throw new BadRequestException("Only manager can view team leaves");
        }

        // 1. Get team members
        List<User> teamMembers =
                userRepository.findByManagerEmployeeId(manager.getEmployeeId());

        if (teamMembers.isEmpty()) {
            return List.of();
        }

        // 2. Fetch leave records
        List<Attendance> leaves =
                attendanceRepository.findByUserInOrderByAppliedDateDesc(teamMembers)
                        .stream()
                        .filter(a -> !a.getIsWithdrawn())
                        .filter(a -> List.of(
                                AttendanceStatus.LEAVE,
                                AttendanceStatus.HALF_DAY,
                                AttendanceStatus.OPTIONAL_HOLIDAY
                        ).contains(a.getStatus()))
                        .toList();

        // 3. Expand date ranges
        Map<LocalDate, List<TeamLeaveEmployeeDTO>> map = new HashMap<>();

        for (Attendance a : leaves) {
            LocalDate date = a.getStartDate();

            while (!date.isAfter(a.getEndDate())) {

                map.computeIfAbsent(date, d -> new ArrayList<>())
                   .add(
                       TeamLeaveEmployeeDTO.builder()
                           .employeeId(a.getUser().getEmployeeId())
                           .employeeName(
                               a.getUser().getFirstName() + " " + a.getUser().getLastName()
                           )
                           .projectId(a.getUser().getProjectId())
                           .status(a.getStatus())
                           .reason(a.getReason())
                           .build()
                   );

                date = date.plusDays(1);
            }
        }

        // 4. Convert to response (sorted DESC)
        return map.entrySet()
                .stream()
                .sorted(Map.Entry.<LocalDate, List<TeamLeaveEmployeeDTO>>comparingByKey().reversed())
                .map(e -> TeamLeaveByDateDTO.builder()
                        .date(e.getKey())
                        .employees(e.getValue())
                        .build())
                .toList();
    }



}

