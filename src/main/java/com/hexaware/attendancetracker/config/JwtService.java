package com.hexaware.attendancetracker.config;

//import com.hexaware.attendancetracker.config.JwtUtil;
import com.hexaware.attendancetracker.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtUtil jwtUtil;

    /**
     * Generate JWT Token for a user
     */
    public String generateToken(User user) {
        return jwtUtil.generateToken(user);
    }

    /**
     * Extract email (subject) from token
     */
    public String extractEmail(String token) {
        return jwtUtil.extractEmail(token);
    }

    /**
     * Validate token format and expiration
     */
    public boolean isTokenValid(String token) {
        return jwtUtil.isTokenValid(token);
    }
}
