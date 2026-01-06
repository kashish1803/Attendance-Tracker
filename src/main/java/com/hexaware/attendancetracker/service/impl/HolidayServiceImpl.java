/*
package com.hexaware.attendancetracker.service.impl;

import com.hexaware.attendancetracker.entity.Holiday;
import com.hexaware.attendancetracker.entity.enums.HolidayType;
import com.hexaware.attendancetracker.exception.BadRequestException;
import com.hexaware.attendancetracker.exception.ResourceNotFoundException;
import com.hexaware.attendancetracker.repository.HolidayRepository;
import com.hexaware.attendancetracker.service.HolidayService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HolidayServiceImpl implements HolidayService {

    private final HolidayRepository holidayRepository;

    @Override
    public Holiday createHoliday(Holiday holiday) {

        if (holiday.getDate() == null) {
            throw new BadRequestException("Holiday date is required");
        }

        if (holidayRepository.findByDate(holiday.getDate()).isPresent()) {
            throw new BadRequestException("Holiday already exists for date: " + holiday.getDate());
        }

        if (holiday.getName() == null || holiday.getName().isBlank()) {
            throw new BadRequestException("Holiday name is required");
        }

        if (holiday.getType() == null) {
            throw new BadRequestException("Holiday type is required");
        }

        // ✅ BACKEND IS THE SOURCE OF TRUTH
        holiday.setYear(holiday.getDate().getYear());

        return holidayRepository.save(holiday);
    }


    @Override
    public Holiday updateHoliday(Long id, Holiday holiday) {
        return holidayRepository.findById(id).map(existing -> {

            if (holiday.getDate() == null) {
                throw new BadRequestException("Holiday date is required");
            }

            existing.setName(holiday.getName());
            existing.setDate(holiday.getDate());
            existing.setType(holiday.getType());

            // BACKEND IS SOURCE OF TRUTH
            existing.setYear(holiday.getDate().getYear());

            return holidayRepository.save(existing);

        }).orElseThrow(() -> new ResourceNotFoundException("Holiday not found: " + id));
    }


    @Override
    public void deleteHoliday(Long id) {
        if (!holidayRepository.existsById(id)) {
            throw new ResourceNotFoundException("Holiday not found: " + id);
        }
        holidayRepository.deleteById(id);
    }

    @Override
    public List<Holiday> listAllHolidays() {
        return holidayRepository.findAll();
    }

    @Override
    public List<Holiday> listHolidaysByYear(Integer year) {
        return holidayRepository.findByDateBetween(
                LocalDate.of(year, 1, 1),
                LocalDate.of(year, 12, 31)
        );
    }

    @Override
    public List<Holiday> listHolidaysByYearAndType(Integer year, HolidayType type) {
        return holidayRepository.findByTypeAndYear(type, year);
    }


    @Override
    public boolean isOptionalHoliday(LocalDate date) {
        return holidayRepository.findByDate(date)
                .map(h -> h.getType() == HolidayType.OPTIONAL)
                .orElse(false);
    }

    @Override
    public boolean isMandatoryHoliday(LocalDate date) {
        return holidayRepository.findByDate(date)
                .map(h -> h.getType() == HolidayType.MANDATORY)
                .orElse(false);
    }

    @Override
    public Holiday getHolidayByDate(LocalDate date) {
        return holidayRepository.findByDate(date).orElse(null);
    }
}

*/
