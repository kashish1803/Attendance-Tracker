package com.hexaware.attendancetracker.repository;

import com.hexaware.attendancetracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmployeeId(String employeeId);

    Optional<User> findByProjectEmailId(String projectEmailId);

    boolean existsByEmployeeId(String employeeId);
    
    List<User> findByProjectId(String projectId);

    List<User> findByManagerEmployeeId(String managerEmployeeId);

}
