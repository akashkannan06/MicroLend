package com.microfinance.lending.service.impl;

import com.microfinance.lending.service.HolidayService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class HolidayServiceImpl implements HolidayService {

    private final Set<LocalDate> publicHolidays;

    public HolidayServiceImpl(@Value("${app.holidays:}") List<String> holidays) {
        if (holidays == null || holidays.isEmpty()) {
            this.publicHolidays = Collections.emptySet();
        } else {
            this.publicHolidays = holidays.stream()
                    .map(LocalDate::parse)
                    .collect(Collectors.toSet());
        }
    }

    @Override
    public boolean isHoliday(LocalDate date) {
        // A day is a holiday if it's a Sunday or in the public holidays set
        return date.getDayOfWeek() == DayOfWeek.SUNDAY || publicHolidays.contains(date);
    }

    @Override
    public LocalDate getNextWorkingDay(LocalDate date) {
        LocalDate temp = date;
        while (isHoliday(temp)) {
            temp = temp.plusDays(1);
        }
        return temp;
    }
}
