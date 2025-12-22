package com.hexaware.attendancetracker.controller;

import com.hexaware.attendancetracker.entity.Project;
import com.hexaware.attendancetracker.service.ProjectService;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    // CREATE PROJECT (ADMIN ONLY)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Project> createProject(
            @RequestBody Project project
    ) {
        return ResponseEntity.ok(projectService.createProject(project));
    }
    
 // LIST ALL PROJECTS (ADMIN / MANAGER)
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<List<Project>> getAllProjects() {
        return ResponseEntity.ok(
                projectService.getAllProjects()
        );
    }
}
