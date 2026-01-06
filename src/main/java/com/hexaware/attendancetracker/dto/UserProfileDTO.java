package com.hexaware.attendancetracker.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileDTO {

    private String employeeId;
    private String fullName;
    private String projectId;
    private String managerName; // null if no manager
}
