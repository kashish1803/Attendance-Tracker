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
//import com.hexaware.attendancetracker.service.HolidayService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
//import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    // private final HolidayService holidayService;

//    private List<LocalDate> datesBetween(LocalDate start, LocalDate end) {
//        if (end.isBefore(start)) return Collections.emptyList();
//        long days = ChronoUnit.DAYS.between(start, end) + 1;
//        List<LocalDate> list = new ArrayList<>((int) days);
//        for (long i = 0; i < days; i++) {
//            list.add(start.plusDays(i));
//        }
//        return list;
//    }

//    private boolean isWeekend(LocalDate date) {
//        DayOfWeek d = date.getDayOfWeek();
//        return d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY;
//    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    /*
      Apply leave / half-day / holiday
      req.status determines the kind:
       - LEAVE     => full days range, reason required
       - HALF_DAY  => must be single day (start==end)
     */
    @Override
    @Transactional
    public Attendance applyAttendance(
            Long userId,
            LocalDate date,
            AttendanceStatus status
    ) {
        User user = findUser(userId);

        if (date == null || status == null) {
            throw new BadRequestException("date and status are required");
        }

        if (attendanceRepository.existsByUserIdAndAttendanceDate(userId, date)) {
            throw new BadRequestException(
                    "Attendance already marked for date: " + date
            );
        }

        Attendance attendance = Attendance.builder()
                .user(user)
                .attendanceDate(date)
                .appliedDate(LocalDate.now())
                .status(status)
                .reason(null)
                .isWithdrawn(false)
                .build();

        return attendanceRepository.save(attendance);
    }


    /* withdrawLeave: same semantics plus optional holiday/have to obey 15-day rule for employee.
       Manager can withdraw future leaves of employees in same project. */
    /*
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
    */


    // own leaves and holidays
    @Override
    public List<Attendance> getUserLeaves(Long userId) {

        findUser(userId);

        return attendanceRepository.findByUserIdAndStatusIn(
                userId,
                List.of(
                        AttendanceStatus.LEAVE,
                        AttendanceStatus.HALF_DAY,
                        AttendanceStatus.HOLIDAY
                )
        );
    }


    @Override
    public List<EmployeeLeaveHistoryDTO> getLeavesOfEmployeesUnderManager(Long managerUserId) {

        User manager = findUser(managerUserId);

        if (manager.getRole() != Role.MANAGER && manager.getRole() != Role.ADMIN) {
            throw new BadRequestException("Only manager or admin can view employee leaves");
        }

        List<User> employees =
                userRepository.findByManagerEmployeeId(manager.getEmployeeId());

        if (employees.isEmpty()) {
            return List.of();
        }

        List<Attendance> leaves =
                attendanceRepository
                        .findByUserInAndStatusInAndIsWithdrawnFalseOrderByAttendanceDateDesc(
                                employees,
                                List.of(
                                        AttendanceStatus.LEAVE,
                                        AttendanceStatus.HALF_DAY,
                                        AttendanceStatus.HOLIDAY
                                )
                        );

        return leaves.stream()
                .map(a -> EmployeeLeaveHistoryDTO.builder()
                        .employeeId(a.getUser().getEmployeeId())
                        .employeeName(
                                a.getUser().getFirstName() + " " + a.getUser().getLastName()
                        )
                        .projectId(a.getUser().getProjectId())
                        .startDate(a.getAttendanceDate()) // single-day
                        .endDate(a.getAttendanceDate())   // kept for backward DTO compatibility
                        .status(a.getStatus())
                        .reason(a.getReason())            // nullable
                        .build()
                )
                .toList();
    }



    @Override
    public List<AttendanceDTO> getMyAttendanceTillDate(Long userId) {

        User user = findUser(userId);

        LocalDate start = user.getJoiningDate();
        LocalDate end = LocalDate.now();

        Map<LocalDate, Attendance> map =
                attendanceRepository.findByUserId(userId)
                        .stream()
                        .collect(Collectors.toMap(
                                Attendance::getAttendanceDate,
                                a -> a
                        ));

        List<AttendanceDTO> result = new ArrayList<>();

        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

            Attendance a = map.get(date);

            result.add(
                    AttendanceDTO.builder()
                            .attendanceDate(date)
                            .status(a == null ? AttendanceStatus.PRESENT : a.getStatus())
                            .reason(a == null ? null : a.getReason())
                            .build()
            );
        }

        return result;
    }



    /*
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
    */
    
    
    @Override
    public List<TeamLeaveByDateDTO> getMyTeamDailyLeaves(Long managerUserId) {

        User manager = findUser(managerUserId);

        if (manager.getRole() != Role.MANAGER) {
            throw new BadRequestException("Only manager can view team leaves");
        }

        List<User> teamMembers =
                userRepository.findByManagerEmployeeId(manager.getEmployeeId());

        if (teamMembers.isEmpty()) {
            return List.of();
        }

        List<Attendance> leaves =
                attendanceRepository
                        .findByUserInAndStatusInAndIsWithdrawnFalseOrderByAttendanceDateDesc(
                                teamMembers,
                                List.of(
                                        AttendanceStatus.LEAVE,
                                        AttendanceStatus.HALF_DAY,
                                        AttendanceStatus.HOLIDAY
                                )
                        );

        Map<LocalDate, List<TeamLeaveEmployeeDTO>> map = new HashMap<>();

        for (Attendance a : leaves) {

            LocalDate date = a.getAttendanceDate();

            map.computeIfAbsent(date, d -> new ArrayList<>())
               .add(
                   TeamLeaveEmployeeDTO.builder()
                       .employeeId(a.getUser().getEmployeeId())
                       .employeeName(
                           a.getUser().getFirstName() + " " + a.getUser().getLastName()
                       )
                       .projectId(a.getUser().getProjectId())
                       .status(a.getStatus())
                       .reason(a.getReason()) // nullable
                       .build()
               );
        }

        return map.entrySet()
                .stream()
                .sorted(Map.Entry.<LocalDate, List<TeamLeaveEmployeeDTO>>
                        comparingByKey().reversed())
                .map(e -> TeamLeaveByDateDTO.builder()
                        .date(e.getKey())
                        .employees(e.getValue())
                        .build()
                )
                .toList();
    }
    
    @Override
    @Transactional
    public Attendance editMyAttendance(
            Long userId,
            LocalDate date,
            AttendanceStatus status
    ) {
        User user = findUser(userId);

        if (date == null || status == null) {
            throw new BadRequestException("date and status are required");
        }

        LocalDate today = LocalDate.now();

        // Cannot edit previous month
        if (date.getYear() < today.getYear()
            || (date.getYear() == today.getYear()
                && date.getMonthValue() < today.getMonthValue())) {
            throw new BadRequestException(
                    "You cannot edit attendance for previous months"
            );
        }

        Optional<Attendance> existingOpt =
                attendanceRepository.findByUserIdAndAttendanceDate(userId, date);

        // Reset to PRESENT → delete record
        if (status == AttendanceStatus.PRESENT) {

            existingOpt.ifPresent(a ->
                    attendanceRepository.delete(a)
            );

            return null; // controller can return 204
        }

        // Update existing attendance
        if (existingOpt.isPresent()) {
            Attendance existing = existingOpt.get();
            existing.setStatus(status);
            existing.setIsWithdrawn(false);
            existing.setReason(null);
            return attendanceRepository.save(existing);
        }

        // Create new attendance (edit = apply)
        Attendance attendance = Attendance.builder()
                .user(user)
                .attendanceDate(date)
                .appliedDate(today)
                .status(status)
                .reason(null)
                .isWithdrawn(false)
                .build();

        return attendanceRepository.save(attendance);
    }


}

