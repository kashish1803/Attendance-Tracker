package com.hexaware.attendancetracker.dto;

import com.hexaware.attendancetracker.entity.enums.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {

    private Long id;
    private String employeeId;
    private String projectId;
    private String projectEmailId;
    private String firstName;
    private String lastName;
    private Role role;
    private String managerEmployeeId;

}
