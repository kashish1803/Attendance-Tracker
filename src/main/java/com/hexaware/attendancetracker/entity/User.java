package com.hexaware.attendancetracker.entity;

import java.time.LocalDate;

import com.hexaware.attendancetracker.entity.enums.Role;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false, unique = true)
    private String employeeId;

    @Column(name = "project_id", nullable = false)
    private String projectId;

    @Column(name = "project_email_id")
    private String projectEmailId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    
    /**
     * Manager's employeeId
     * NULL → employee has no manager
     */
    @Column(name = "manager_employee_id")
    private String managerEmployeeId;

    @Column(name = "joining_date", nullable = false)
    private LocalDate joiningDate;
    

}
