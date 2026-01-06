package com.hexaware.attendancetracker.service;

import com.hexaware.attendancetracker.dto.UserProfileDTO;
import com.hexaware.attendancetracker.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
	
    User createUser(User user);
    
    Optional<User> getUserByEmail(String projectEmailId);

	Optional<User> getUserByEmployeeId(String employeeId);

	User updateUserByEmployeeId(String employeeId, User updatedUser);

	List<User> getAllUsers(String role, String projectId);

	String deleteUserByEmployeeId(String employeeId);

	UserProfileDTO getMyProfile(String employeeId);
    
}