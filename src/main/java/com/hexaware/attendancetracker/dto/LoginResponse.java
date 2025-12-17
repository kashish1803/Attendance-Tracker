package com.hexaware.attendancetracker.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private Long userId;
    private String projectEmailId;
    private String firstName;
    private String lastName;
    private String role;
    private String token;
}
