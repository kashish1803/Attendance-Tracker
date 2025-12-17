package com.hexaware.attendancetracker.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignupRequest {

    private String employeeId;
    private String projectId;
    private String projectEmailId;
    private String firstName;
    private String lastName;
}
