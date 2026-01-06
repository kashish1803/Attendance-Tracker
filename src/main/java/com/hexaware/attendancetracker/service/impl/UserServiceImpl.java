package com.hexaware.attendancetracker.service.impl;

import com.hexaware.attendancetracker.dto.UserProfileDTO;
import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.entity.enums.Role;
import com.hexaware.attendancetracker.exception.BadRequestException;
import com.hexaware.attendancetracker.exception.ResourceNotFoundException;
import com.hexaware.attendancetracker.repository.UserRepository;
import com.hexaware.attendancetracker.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User createUser(User user) {

        if (user.getEmployeeId() == null || user.getEmployeeId().isBlank()) {
            throw new BadRequestException("Employee ID is required");
        }

        if (userRepository.existsByEmployeeId(user.getEmployeeId())) {
            throw new BadRequestException("Employee ID already exists");
        }

        if (userRepository.findByProjectEmailId(user.getProjectEmailId()).isPresent()) {
            throw new BadRequestException("Project email already exists");
        }

        if (user.getJoiningDate() == null) {
            throw new BadRequestException("Joining date is required");
        }

        if (user.getJoiningDate().isAfter(LocalDate.now())) {
            throw new BadRequestException("Joining date cannot be in the future");
        }

	     // Manager validation
	     // ADMIN users can have NULL managerEmployeeId
	     if (user.getRole() != Role.ADMIN) {
	
	         if (user.getManagerEmployeeId() == null || user.getManagerEmployeeId().isBlank()) {
	             throw new BadRequestException("Manager employeeId is required for non-admin users");
	         }
	
	         if (user.getManagerEmployeeId().equals(user.getEmployeeId())) {
	             throw new BadRequestException("User cannot be their own manager");
	         }
	
	         User manager = userRepository
	                 .findByEmployeeId(user.getManagerEmployeeId())
	                 .orElseThrow(() ->
	                         new BadRequestException("Manager employeeId does not exist")
	                 );
	
	         if (manager.getRole() != Role.MANAGER && manager.getRole() != Role.ADMIN) {
	             throw new BadRequestException("Assigned manager must be MANAGER or ADMIN");
	         }
	     }


        return userRepository.save(user);
    }


    @Override
    public Optional<User> getUserByEmployeeId(String employeeId) {
        return userRepository.findByEmployeeId(employeeId);
    }

    @Override
    public Optional<User> getUserByEmail(String projectEmailId) {
        return userRepository.findByProjectEmailId(projectEmailId);
    }

    @Override
    public User updateUserByEmployeeId(String employeeId, User updatedUser) {

        User existing = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with employeeId: " + employeeId)
                );

        // Role update (important to do first)
        if (updatedUser.getRole() != null) {
            existing.setRole(updatedUser.getRole());
        }

        // Manager validation
        if (existing.getRole() == Role.ADMIN) {
            // ADMIN should not have a manager
            existing.setManagerEmployeeId(null);
        } else {
            if (updatedUser.getManagerEmployeeId() == null || updatedUser.getManagerEmployeeId().isBlank()) {
                throw new BadRequestException("Manager employeeId is required for non-admin users");
            }

            if (updatedUser.getManagerEmployeeId().equals(existing.getEmployeeId())) {
                throw new BadRequestException("User cannot be their own manager");
            }

            User manager = userRepository
                    .findByEmployeeId(updatedUser.getManagerEmployeeId())
                    .orElseThrow(() ->
                            new BadRequestException("Manager employeeId does not exist")
                    );

            if (manager.getRole() != Role.MANAGER && manager.getRole() != Role.ADMIN) {
                throw new BadRequestException("Assigned manager must be MANAGER or ADMIN");
            }

            existing.setManagerEmployeeId(updatedUser.getManagerEmployeeId());
        }


        existing.setFirstName(updatedUser.getFirstName());
        existing.setLastName(updatedUser.getLastName());
        existing.setProjectId(updatedUser.getProjectId());
        existing.setProjectEmailId(updatedUser.getProjectEmailId());

        if (updatedUser.getRole() != null) {
            existing.setRole(updatedUser.getRole());
        }

        return userRepository.save(existing);
    }


    @Override
    public String deleteUserByEmployeeId(String employeeId) {

        User user = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with employeeId: " + employeeId)
                );

        userRepository.delete(user);
        return "User deleted successfully";
    }

    @Override
    public List<User> getAllUsers(String role, String projectId) {

        List<User> users = userRepository.findAll();

        if (role != null && !role.isBlank()) {
            users = users.stream()
                    .filter(u -> u.getRole().name().equalsIgnoreCase(role))
                    .toList();
        }

        if (projectId != null && !projectId.isBlank()) {
            users = users.stream()
                    .filter(u -> u.getProjectId().equalsIgnoreCase(projectId))
                    .toList();
        }

        return users;
    }

    
    @Override
    public UserProfileDTO getMyProfile(String employeeId) {

        User user = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        String managerName = null;

        if (user.getManagerEmployeeId() != null) {
            User manager = userRepository
                    .findByEmployeeId(user.getManagerEmployeeId())
                    .orElse(null);

            if (manager != null) {
                managerName = manager.getFirstName() + " " + manager.getLastName();
            }
        }

        return UserProfileDTO.builder()
                .employeeId(user.getEmployeeId())
                .fullName(user.getFirstName() + " " + user.getLastName())
                .projectId(user.getProjectId())
                .managerName(managerName)
                .build();
    }

    
}
