package com.hexaware.attendancetracker.service.impl;

import com.hexaware.attendancetracker.entity.Project;
import com.hexaware.attendancetracker.exception.BadRequestException;
import com.hexaware.attendancetracker.repository.ProjectRepository;
import com.hexaware.attendancetracker.service.ProjectService;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;

    @Override
    @Transactional
    public Project createProject(Project project) {

        if (project.getProjectId() == null || project.getProjectId().isBlank()) {
            throw new BadRequestException("Project ID is required");
        }

        if (project.getProjectName() == null || project.getProjectName().isBlank()) {
            throw new BadRequestException("Project name is required");
        }

        if (projectRepository.existsByProjectId(project.getProjectId())) {
            throw new BadRequestException("Project ID already exists");
        }

        return projectRepository.save(project);
    }
    
    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }
}
