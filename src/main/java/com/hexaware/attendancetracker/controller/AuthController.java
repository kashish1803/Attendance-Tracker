package com.hexaware.attendancetracker.controller;

import com.hexaware.attendancetracker.dto.LoginRequest;
import com.hexaware.attendancetracker.dto.LoginResponse;
import com.hexaware.attendancetracker.dto.SignupRequest;
import com.hexaware.attendancetracker.dto.SignupResponse;
import com.hexaware.attendancetracker.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<SignupResponse> register(
            @RequestBody SignupRequest request
    ) {
        return ResponseEntity.ok(authService.register(request));
    }

    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
