package com.hexaware.attendancetracker.service;

import com.hexaware.attendancetracker.dto.LoginRequest;
import com.hexaware.attendancetracker.dto.LoginResponse;
import com.hexaware.attendancetracker.dto.SignupRequest;
import com.hexaware.attendancetracker.dto.SignupResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    SignupResponse register(SignupRequest request);
}
