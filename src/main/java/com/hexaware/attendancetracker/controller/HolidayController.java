/*
package com.hexaware.attendancetracker.controller;

import com.hexaware.attendancetracker.dto.HolidayDTO;
import com.hexaware.attendancetracker.entity.Holiday;
import com.hexaware.attendancetracker.entity.enums.HolidayType;
import com.hexaware.attendancetracker.exception.BadRequestException;
import com.hexaware.attendancetracker.service.HolidayService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/holidays")
@RequiredArgsConstructor
public class HolidayController {

    private final HolidayService holidayService;

    // CREATE HOLIDAY  (ADMIN ONLY)
    /*
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HolidayDTO> createHoliday(@RequestBody HolidayDTO dto) {
        Holiday saved = holidayService.createHoliday(toEntity(dto));
        return ResponseEntity.ok(toDTO(saved));
    }
    */

    // UPDATE HOLIDAY  (ADMIN ONLY)
    /*
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HolidayDTO> updateHoliday(
            @PathVariable Long id,
            @RequestBody HolidayDTO dto
    ) {
        Holiday updated = holidayService.updateHoliday(id, toEntity(dto));
        return ResponseEntity.ok(toDTO(updated));
    }
	*/

    // DELETE HOLIDAY (ADMIN ONLY)
    /*
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteHoliday(@PathVariable Long id) {
        holidayService.deleteHoliday(id);
        return ResponseEntity.ok("Holiday deleted successfully");
    }
	*/

    // LIST ALL HOLIDAYS (ANY AUTHENTICATED USER) 
    /*
    @GetMapping
    public ResponseEntity<List<HolidayDTO>> listAllHolidays() {
        return ResponseEntity.ok(
            holidayService.listAllHolidays()
                .stream()
                .map(this::toDTO)
                .toList()
        );
    }
	*/

    // LIST HOLIDAYS BY YEAR & TYPE
    // Example: /api/holidays/2025?type=MANDATORY
    /*
    @GetMapping("/year/{year}")
    public ResponseEntity<List<Holiday>> getHolidaysByYear(
            @PathVariable Integer year,
            @RequestParam(required = false) HolidayType type
    ) {
        if (type == null) {
            return ResponseEntity.ok(holidayService.listHolidaysByYear(year));
        }
        return ResponseEntity.ok(holidayService.listHolidaysByYearAndType(year, type));
    }
	*/

    // CHECK IF DATE IS OPTIONAL HOLIDAY
    /*
    @GetMapping("/check/optional")
    public ResponseEntity<Boolean> isOptionalHoliday(@RequestParam String date) {
        try {
            return ResponseEntity.ok(
                holidayService.isOptionalHoliday(LocalDate.parse(date))
            );
        } catch (Exception e) {
            throw new BadRequestException("Invalid date format. Expected yyyy-MM-dd");
        }
    }
	*/

    // CHECK IF DATE IS MANDATORY HOLIDAY
    /*
    @GetMapping("/check/mandatory")
    public ResponseEntity<Boolean> isMandatoryHoliday(@RequestParam String date) {
        LocalDate parsed = LocalDate.parse(date);
        return ResponseEntity.ok(holidayService.isMandatoryHoliday(parsed));
    }
    */
    
    // DTO <-> ENTITY MAPPERS
	/*
	private Holiday toEntity(HolidayDTO dto) {
		return Holiday.builder()
		.id(dto.getId())
		.name(dto.getName())
		.date(dto.getDate())
		.type(dto.getType())
		// do not trust year from frontend
		.build();
	}
	
	private HolidayDTO toDTO(Holiday holiday) {
		return HolidayDTO.builder()
		.id(holiday.getId())
		.name(holiday.getName())
		.date(holiday.getDate())
		.type(holiday.getType())
		.year(holiday.getYear())
		.build();
	}
	
}

*/