package com.hexaware.attendancetracker.service.impl;

import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.exception.ResourceNotFoundException;
import com.hexaware.attendancetracker.repository.UserRepository;
import com.hexaware.attendancetracker.service.UserService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User createUser(User user) {
        return userRepository.save(user);
    }

    @Override
    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }

    @Override
    public Optional<User> getUserByEmail(String projectEmailId) {
        return userRepository.findByProjectEmailId(projectEmailId);
    }

    @Override
    public User updateUser(Long userId, User updatedUser) {
        return userRepository.findById(userId)
                .map(existing -> {

                    existing.setProjectId(updatedUser.getProjectId());
                    existing.setProjectEmailId(updatedUser.getProjectEmailId());
                    existing.setFirstName(updatedUser.getFirstName());
                    existing.setLastName(updatedUser.getLastName());
                    existing.setIsActive(updatedUser.getIsActive());

                    // ALLOW ROLE UPDATE IF PROVIDED
                    if (updatedUser.getRole() != null) {
                        existing.setRole(updatedUser.getRole());
                    }

                    return userRepository.save(existing);
                })
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId
                ));
    }


    @Override
    public String deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        userRepository.deleteById(userId);
        return "User deleted successfully";
    }

    
}
