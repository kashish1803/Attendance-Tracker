package com.hexaware.attendancetracker.service;

import com.hexaware.attendancetracker.dto.LoginRequest;
import com.hexaware.attendancetracker.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

}
