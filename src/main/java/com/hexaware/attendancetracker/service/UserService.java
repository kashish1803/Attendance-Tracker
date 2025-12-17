package com.hexaware.attendancetracker.service;

import com.hexaware.attendancetracker.entity.User;
import java.util.Optional;

public interface UserService {
	
    User createUser(User user);
    
    Optional<User> getUserById(Long userId);
    
    Optional<User> getUserByEmail(String projectEmailId);
    
    User updateUser(Long userId, User user);
    
    String deleteUser(Long userId);
    
}