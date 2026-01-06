package com.hexaware.attendancetracker.controller;

import com.hexaware.attendancetracker.dto.UserProfileDTO;
import com.hexaware.attendancetracker.entity.User;
import com.hexaware.attendancetracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

 // CREATE USER
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        return ResponseEntity.ok(userService.createUser(user));
    }

    // GET USER BY EMPLOYEE ID
    @GetMapping("/{employeeId}")
    public ResponseEntity<User> getUser(@PathVariable String employeeId) {
        return userService.getUserByEmployeeId(employeeId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UPDATE USER
    @PutMapping("/{employeeId}")
    public ResponseEntity<User> updateUser(
            @PathVariable String employeeId,
            @RequestBody User user
    ) {
        return ResponseEntity.ok(
                userService.updateUserByEmployeeId(employeeId, user)
        );
    }

    // DELETE USER
    @DeleteMapping("/{employeeId}")
    public ResponseEntity<String> deleteUser(@PathVariable String employeeId) {
        return ResponseEntity.ok(
                userService.deleteUserByEmployeeId(employeeId)
        );
    }

    // LIST USERS WITH FILTERS
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String projectId
    ) {
        return ResponseEntity.ok(
                userService.getAllUsers(role, projectId)
        );
    }
    
    // Get your own profile details (any user role)
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileDTO> getMyProfile() {

        User loggedInUser = (User) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return ResponseEntity.ok(
                userService.getMyProfile(loggedInUser.getEmployeeId())
        );
    }

}
