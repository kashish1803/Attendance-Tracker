package com.hexaware.attendancetracker.entity;

// import com.hexaware.attendancetracker.entity.enums.HolidayType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "holidays",
       uniqueConstraints = @UniqueConstraint(name = "uk_holiday_date", columnNames = {"holiday_date"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Holiday {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "holiday_date", nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private String name;

    /*
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HolidayType type;
    */

    /**
     * Optional - which year this belongs to (helpful for admin listing)
     */
    private Integer year;
}
