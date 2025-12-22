package com.hexaware.attendancetracker.dto;

import com.hexaware.attendancetracker.entity.enums.Role;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminCreateUserDTO {

    private String employeeId;
    private String projectId;
    private String projectEmailId;
    private String firstName;
    private String lastName;
    private Role role;                 // EMPLOYEE / MANAGER / ADMIN
    private String managerEmployeeId;  // optional
    private LocalDate joiningDate;
}
