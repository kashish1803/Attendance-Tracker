package com.hexaware.attendancetracker.service.impl;

import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.exception.ResourceNotFoundException;
import com.hexaware.attendancetracker.dto.LoginRequest;
import com.hexaware.attendancetracker.dto.LoginResponse;
import com.hexaware.attendancetracker.repository.UserRepository;
import com.hexaware.attendancetracker.config.JwtService;
import com.hexaware.attendancetracker.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.hexaware.attendancetracker.exception.BadRequestException;


@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    
    
    @Override
    public LoginResponse login(LoginRequest request) {

        // validate
        if (request.getProjectEmailId() == null || request.getProjectEmailId().isBlank()) {
        	throw new BadRequestException("Project email ID is required");
        }

        // fetch user
        User user = userRepository
                .findByProjectEmailId(request.getProjectEmailId())
                .orElseThrow(() ->
                    new ResourceNotFoundException("No user found with project email: " + request.getProjectEmailId())
                );

        // generate jwt token
        String token = jwtService.generateToken(user);

        // prepare response
        return LoginResponse.builder()
                .userId(user.getId())
                .projectEmailId(user.getProjectEmailId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .token(token)
                .build();
    }
}
