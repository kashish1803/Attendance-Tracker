package com.hexaware.attendancetracker.controller;

import com.hexaware.attendancetracker.dto.AttendanceDTO;
import com.hexaware.attendancetracker.entity.Attendance;
import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    /* APPLY LEAVE (EMPLOYEE / MANAGER / ADMIN)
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

    /* EDIT LEAVE (EMPLOYEE can edit only their own leave)
      Manager/Admin do NOT edit leaves → they only withdraw.*/
    @PutMapping("/edit/{leaveId}")
    @PreAuthorize("hasRole('EMPLOYEE','MANAGER')")
    public ResponseEntity<AttendanceDTO> editLeave(
            @PathVariable Long leaveId,
            @RequestBody AttendanceDTO dto,
            Authentication auth
    ) {
    	User loggedUser = (User) auth.getPrincipal();
    	Long loggedUserId = loggedUser.getId();

        Attendance updated = attendanceService.editLeave(
                leaveId,
                loggedUserId,
                toEntity(dto)
        );

        return ResponseEntity.ok(toDTO(updated));
    }

    /*  WITHDRAW LEAVE
      - Employee can withdraw OWN leave (>=15 days rule)
      - Manager can withdraw employees under same project
      - Admin can withdraw any leave */
    
    @PutMapping("/withdraw/{leaveId}")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER','ADMIN')")
    public ResponseEntity<AttendanceDTO> withdrawLeave(
            @PathVariable Long leaveId,
            Authentication auth
    ) {
    	User requester = (User) auth.getPrincipal();
    	Long requesterId = requester.getId();

        Attendance updated = attendanceService.withdrawLeave(leaveId, requesterId);

        return ResponseEntity.ok(toDTO(updated));
    }

    // GET ALL LEAVES OF LOGGED USER
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER')")
    public ResponseEntity<List<AttendanceDTO>> getMyLeaves(Authentication auth) {
    	User loggedUser = (User) auth.getPrincipal();
    	Long loggedUserId = loggedUser.getId();

        List<AttendanceDTO> list = attendanceService.getUserLeaves(loggedUserId)
                .stream().map(this::toDTO).collect(Collectors.toList());

        return ResponseEntity.ok(list);
    }

    // GET ACTIVE LEAVES OF LOGGED USER
    @GetMapping("/my-active")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER')")
    public ResponseEntity<List<AttendanceDTO>> getMyActiveLeaves(Authentication auth) {
    	User loggedUser = (User) auth.getPrincipal();
    	Long loggedUserId = loggedUser.getId();

        List<AttendanceDTO> list = attendanceService.getActiveLeaves(loggedUserId)
                .stream().map(this::toDTO).collect(Collectors.toList());

        return ResponseEntity.ok(list);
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
        a.setStatus(dto.getStatus()); // ✅ REQUIRED
        return a;
    }
}
