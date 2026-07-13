package com.srini.carrental.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class BookingValidator {
    private BookingValidator() { }

    public static long rentalDays(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date must be after start date.");
        }
        return ChronoUnit.DAYS.between(startDate, endDate);
    }
}
