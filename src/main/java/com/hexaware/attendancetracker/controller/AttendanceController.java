package com.hexaware.attendancetracker.controller;

import com.hexaware.attendancetracker.dto.AttendanceDTO;
import com.hexaware.attendancetracker.dto.AttendanceEditRequestDTO;
import com.hexaware.attendancetracker.dto.EmployeeLeaveHistoryDTO;
import com.hexaware.attendancetracker.dto.TeamLeaveByDateDTO;
import com.hexaware.attendancetracker.entity.Attendance;
import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    /* APPLY LEAVE (EMPLOYEE / MANAGER)
       User applies for leave for THEMSELVES only. */
    @PostMapping("/apply")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER')")
    public ResponseEntity<AttendanceDTO> applyLeave(
            @RequestBody AttendanceDTO dto,
            Authentication auth
    ) {
    	User loggedUser = (User) auth.getPrincipal();
    	Long loggedUserId = loggedUser.getId();


        Attendance request = toEntity(dto);
        Attendance saved = attendanceService.applyLeave(loggedUserId, request);

        return ResponseEntity.ok(toDTO(saved));
    }

    /*  WITHDRAW LEAVE
      - Employee can withdraw OWN leave (>=15 days rule)
      - Manager can withdraw employees under same project
      - Admin can withdraw any leave */
    
    @PutMapping("/withdraw")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER','ADMIN')")
    public ResponseEntity<Void> withdrawLeave(
            @RequestParam String employeeId,
            @RequestParam LocalDate startDate,
            Authentication auth
    ) {
        User requester = (User) auth.getPrincipal();

        attendanceService.withdrawLeaveByContext(
                employeeId,
                startDate,
                requester.getId()
        );

        return ResponseEntity.ok().build();
    }



    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER')")
    public ResponseEntity<List<AttendanceDTO>> getMyLeaves(Authentication auth) {
        User loggedUser = (User) auth.getPrincipal();
        Long loggedUserId = loggedUser.getId();

        List<AttendanceDTO> list = attendanceService.getUserLeaves(loggedUserId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(list);
    }

    @GetMapping("/manager/employees/leaves")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<EmployeeLeaveHistoryDTO>> getEmployeesLeaveHistory(
            Authentication auth
    ) {
        User manager = (User) auth.getPrincipal();
        Long managerId = manager.getId();

        return ResponseEntity.ok(
                attendanceService.getLeavesOfEmployeesUnderManager(managerId)
        );
    }

    @GetMapping("/my/timeline")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER')")
    public ResponseEntity<List<AttendanceDTO>> getMyAttendanceTimeline(
            Authentication auth
    ) {
        User loggedUser = (User) auth.getPrincipal();

        return ResponseEntity.ok(
                attendanceService.getMyAttendanceTillDate(loggedUser.getId())
        );
    }


    @PutMapping("/manager/edit")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<AttendanceDTO> editEmployeeAttendance(
            @RequestBody AttendanceEditRequestDTO dto,
            Authentication auth
    ) {
        User manager = (User) auth.getPrincipal();

        Attendance updated = attendanceService.editEmployeeAttendance(
                manager.getId(),
                dto.getEmployeeId(),
                dto.getDate(),
                dto.getStatus(),
                dto.getReason()
        );

        return ResponseEntity.ok(toDTO(updated));
    }

    
    @GetMapping("/manager/my-team")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<TeamLeaveByDateDTO>> getMyTeamDailyLeaves(
            Authentication auth
    ) {
        User manager = (User) auth.getPrincipal();
        return ResponseEntity.ok(
                attendanceService.getMyTeamDailyLeaves(manager.getId())
        );
    }




    // DTO <-> ENTITY MAPPERS

    private AttendanceDTO toDTO(Attendance a) {
        return AttendanceDTO.builder()
                .id(a.getId())
                .userId(a.getUser().getId())
                .appliedDate(a.getAppliedDate())
                .status(a.getStatus())
                .startDate(a.getStartDate())
                .endDate(a.getEndDate())
                .reason(a.getReason())
                .isWithdrawn(a.getIsWithdrawn())
                .build();
    }

    private Attendance toEntity(AttendanceDTO dto) {
        Attendance a = new Attendance();
        a.setStartDate(dto.getStartDate());
        a.setEndDate(dto.getEndDate());
        a.setReason(dto.getReason());
        a.setStatus(dto.getStatus()); // REQUIRED
        return a;
    }
}
