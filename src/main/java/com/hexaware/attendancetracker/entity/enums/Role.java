package com.hexaware.attendancetracker.entity.enums;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;

public enum Role {
    ADMIN,
    MANAGER,
    EMPLOYEE;

    /**
     * Converts enum role into Spring Security authorities.
     * 
     * Example:
     *  ADMIN   -> ROLE_ADMIN
     *  MANAGER -> ROLE_MANAGER
     *  EMPLOYEE -> ROLE_EMPLOYEE
     */
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + this.name()));
    }
}
