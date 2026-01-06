package com.hexaware.attendancetracker.controller;

import com.hexaware.attendancetracker.dto.AttendanceDTO;
// import com.hexaware.attendancetracker.dto.AttendanceEditRequestDTO;
import com.hexaware.attendancetracker.dto.EmployeeLeaveHistoryDTO;
import com.hexaware.attendancetracker.dto.TeamLeaveByDateDTO;
import com.hexaware.attendancetracker.entity.Attendance;
import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.entity.enums.AttendanceStatus;
import com.hexaware.attendancetracker.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
// import java.time.LocalDate;
import java.util.List;
//import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    /**
     * APPLY ATTENDANCE (LEAVE / HALF_DAY / HOLIDAY)
     * - Single day only
     * - No reason required
     * - EMPLOYEE, MANAGER, ADMIN allowed
     */
    @PostMapping("/apply")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER','ADMIN')")
    public ResponseEntity<AttendanceDTO> applyAttendance(
            @RequestBody AttendanceDTO dto,
            Authentication auth
    ) {
        User loggedUser = (User) auth.getPrincipal();

        Attendance saved = attendanceService.applyAttendance(
                loggedUser.getId(),
                dto.getAttendanceDate(),
                dto.getStatus()
        );

        return ResponseEntity.ok(toDTO(saved));
    }

    // View own leaves (LEAVE / HALF_DAY / HOLIDAY)
     
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER','ADMIN')")
    public ResponseEntity<List<AttendanceDTO>> getMyLeaves(Authentication auth) {

        User loggedUser = (User) auth.getPrincipal();

        List<AttendanceDTO> list =
                attendanceService.getUserLeaves(loggedUser.getId())
                        .stream()
                        .map(this::toDTO)
                        .toList();

        return ResponseEntity.ok(list);
    }

    /**
     * Manager / Admin → view employees leave history
     */
    @GetMapping("/manager/employees/leaves")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ResponseEntity<List<EmployeeLeaveHistoryDTO>> getEmployeesLeaveHistory(
            Authentication auth
    ) {
        if (auth == null || auth.getPrincipal() == null) {
            throw new RuntimeException("Unauthenticated access");
        }

        User manager = (User) auth.getPrincipal();

        return ResponseEntity.ok(
                attendanceService.getLeavesOfEmployeesUnderManager(manager.getId())
        );
    }


    /**
     * Attendance timeline from joining date till today
     */
    @GetMapping("/my/timeline")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER','ADMIN')")
    public ResponseEntity<List<AttendanceDTO>> getMyAttendanceTimeline(
            Authentication auth
    ) {
        User loggedUser = (User) auth.getPrincipal();

        return ResponseEntity.ok(
                attendanceService.getMyAttendanceTillDate(loggedUser.getId())
        );
    }

    /**
     * Manager → team daily leaves (grouped by date)
     */
    @GetMapping("/manager/my-team")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<TeamLeaveByDateDTO>> getMyTeamDailyLeaves(
            Authentication auth
    ) {
        if (auth == null || auth.getPrincipal() == null) {
            throw new RuntimeException("Unauthenticated access");
        }

        User manager = (User) auth.getPrincipal();

        return ResponseEntity.ok(
                attendanceService.getMyTeamDailyLeaves(manager.getId())
        );
    }
    
    @PutMapping("/my/edit")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER', 'ADMIN')")
    public ResponseEntity<?> editMyAttendance(
            @RequestParam LocalDate date,
            @RequestParam AttendanceStatus status,
            Authentication auth
    ) {
        User user = (User) auth.getPrincipal();

        Attendance updated =
                attendanceService.editMyAttendance(
                        user.getId(),
                        date,
                        status
                );

        // If reset to PRESENT
        if (updated == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(toDTO(updated));
    }



    // ---------------- DTO MAPPER ----------------

    private AttendanceDTO toDTO(Attendance a) {
        return AttendanceDTO.builder()
                .id(a.getId())
                .userId(a.getUser().getId())
                .appliedDate(a.getAppliedDate())
                .attendanceDate(a.getAttendanceDate())
                .status(a.getStatus())
                .reason(a.getReason())     // nullable
                .isWithdrawn(a.getIsWithdrawn())
                .build();
    }
    
    
    /*  WITHDRAW LEAVE
    - Employee can withdraw OWN leave (>=15 days rule)
    - Manager can withdraw employees under same project
    - Admin can withdraw any leave */
  /*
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
	*/


  /*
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
  }*/

    
}
    
