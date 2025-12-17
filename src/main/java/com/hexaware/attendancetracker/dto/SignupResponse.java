package com.hexaware.attendancetracker.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignupResponse {

    private Long userId;
    private String projectEmailId;
    private String role;
    private String message;
}
