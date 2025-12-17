package com.hexaware.attendancetracker.service.impl;

import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.entity.enums.Role;
import com.hexaware.attendancetracker.exception.ResourceNotFoundException;
import com.hexaware.attendancetracker.dto.LoginRequest;
import com.hexaware.attendancetracker.dto.LoginResponse;
import com.hexaware.attendancetracker.dto.SignupRequest;
import com.hexaware.attendancetracker.dto.SignupResponse;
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
    public SignupResponse register(SignupRequest request) {

    	if (request.getEmployeeId() == null || request.getEmployeeId().isBlank()) {
    	    throw new BadRequestException("Employee ID is required");
    	}

    	if (request.getProjectId() == null || request.getProjectId().isBlank()) {
    	    throw new BadRequestException("Project ID is required");
    	}

    	if (request.getProjectEmailId() == null || request.getProjectEmailId().isBlank()) {
    	    throw new BadRequestException("Project email ID is required");
    	}

    	if (userRepository.existsByEmployeeId(request.getEmployeeId())) {
    	    throw new BadRequestException("Employee ID already exists");
    	}

    	if (userRepository.findByProjectEmailId(request.getProjectEmailId()).isPresent()) {
    	    throw new BadRequestException("Email already registered");
    	}

        User user = User.builder()
                .employeeId(request.getEmployeeId())
                .projectId(request.getProjectId())
                .projectEmailId(request.getProjectEmailId())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(Role.EMPLOYEE)        // 🔒 FORCE EMPLOYEE
                .isActive(true)
                .build();

        User saved = userRepository.save(user);

        return SignupResponse.builder()
                .userId(saved.getId())
                .projectEmailId(saved.getProjectEmailId())
                .role(saved.getRole().name())
                .message("Signup successful. Admin may update role later.")
                .build();
    }

    
    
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

        // check active status
        if (!user.getIsActive()) {
        	throw new BadRequestException("User account is inactive. Contact admin.");
        }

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
