package com.microfinance.lending.service;

import java.time.LocalDate;

public interface HolidayService {
    boolean isHoliday(LocalDate date);
    LocalDate getNextWorkingDay(LocalDate date);
}
