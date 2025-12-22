package com.hexaware.attendancetracker.repository;

import com.hexaware.attendancetracker.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByProjectId(String projectId);

    boolean existsByProjectId(String projectId);
}
