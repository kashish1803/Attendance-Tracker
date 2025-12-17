package com.hexaware.attendancetracker.service.impl;

import com.hexaware.attendancetracker.entity.Attendance;
//import com.hexaware.attendancetracker.entity.Holiday;
import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.entity.enums.AttendanceStatus;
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

    private Attendance findLeave(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found: " + id));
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

    /**
     * editLeave: same rules as before but also prevent edits if target dates include mandatory holiday/weekend.
     * Employee can edit only if (startDate - today) >= 15 (your rule)
     */
    @Override
    @Transactional
    public Attendance editLeave(Long leaveId, Long userId, Attendance updated) {
        Attendance leave = findLeave(leaveId);

        if (!leave.getUser().getId().equals(userId)) {
            throw new BadRequestException("You cannot edit someone else's leave.");
        }

        LocalDate today = LocalDate.now();
        long daysGap = ChronoUnit.DAYS.between(today, leave.getStartDate());

        if (daysGap < 15) {
            throw new BadRequestException("Leave cannot be edited within 15 days of start date.");
        }

        // updated dates must be future and cannot include weekend/mandatory holiday
        if (!updated.getStartDate().isAfter(today)) {
            throw new BadRequestException("Leave start date must be in the future.");
        }
        if (updated.getEndDate().isBefore(updated.getStartDate())) {
            throw new BadRequestException("endDate must be >= startDate");
        }
        List<LocalDate> newDays = datesBetween(updated.getStartDate(), updated.getEndDate());
        for (LocalDate d : newDays) {
            if (isWeekend(d) || holidayService.isMandatoryHoliday(d)) {
                throw new BadRequestException("Cannot set leave that includes mandatory holiday/weekend: " + d);
            }
            boolean conflict =
                    attendanceRepository.existsByUserIdAndStartDateAndIsWithdrawnFalseAndIdNot(
                            userId,
                            d,
                            leaveId
                    );

            if (conflict) {
                throw new BadRequestException(
                        "Attendance exists for date: " + d
                );
            }
        }
        
        if (updated.getStatus() != null) {
            leave.setStatus(updated.getStatus());
        }
        leave.setStartDate(updated.getStartDate());
        leave.setEndDate(updated.getEndDate());
        leave.setReason(updated.getReason());
        return attendanceRepository.save(leave);
    }

    /* withdrawLeave: same semantics plus optional holiday/have to obey 15-day rule for employee.
       Manager can withdraw future leaves of employees in same project. */
    @Override
    @Transactional
    public Attendance withdrawLeave(Long leaveId, Long requesterId) {
        Attendance leave = findLeave(leaveId);
        User requester = findUser(requesterId);
        User leaveOwner = leave.getUser();

        LocalDate today = LocalDate.now();

        if (!leave.getStartDate().isAfter(today)) {
            throw new BadRequestException("Past leaves cannot be withdrawn.");
        }

        long daysGap = ChronoUnit.DAYS.between(today, leave.getStartDate());

        switch (requester.getRole()) {
            case EMPLOYEE:
                if (!leaveOwner.getId().equals(requesterId)) {
                    throw new BadRequestException("You cannot withdraw someone else's leave.");
                }
                if (daysGap < 15) {
                    throw new BadRequestException("Cannot withdraw leave within 15 days of start date.");
                }
                break;
            case MANAGER:
                if (!leaveOwner.getProjectId().equals(requester.getProjectId())) {
                    throw new BadRequestException("Manager can only withdraw leaves of employees under same project.");
                }
                break;
            case ADMIN:
                // full access
                break;
        }

        // Withdraw (mark withdrawn and change status to PRESENT)
        leave.setIsWithdrawn(true);
        leave.setStatus(AttendanceStatus.PRESENT);
        return attendanceRepository.save(leave);
    }

    @Override
    public List<Attendance> getUserLeaves(Long userId) {
        findUser(userId);
        return attendanceRepository.findByUserId(userId);
    }

    @Override
    public List<Attendance> getActiveLeaves(Long userId) {
        return attendanceRepository.findByUserIdAndStatus(userId, AttendanceStatus.LEAVE);
    }
}
