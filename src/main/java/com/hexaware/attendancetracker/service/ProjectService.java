package com.hexaware.attendancetracker.service;

import java.util.List;

import com.hexaware.attendancetracker.entity.Project;

public interface ProjectService {

    Project createProject(Project project);
    
    List<Project> getAllProjects();
}
