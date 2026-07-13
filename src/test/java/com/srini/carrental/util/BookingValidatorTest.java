package com.srini.carrental.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class BookingValidatorTest {
    @Test void calculatesRentalDays() {
        assertEquals(3, BookingValidator.rentalDays(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 4)));
    }

    @Test void rejectsSameOrEarlierEndDate() {
        LocalDate date = LocalDate.of(2026, 1, 1);
        assertThrows(IllegalArgumentException.class, () -> BookingValidator.rentalDays(date, date));
        assertThrows(IllegalArgumentException.class, () -> BookingValidator.rentalDays(date, date.minusDays(1)));
    }
}
