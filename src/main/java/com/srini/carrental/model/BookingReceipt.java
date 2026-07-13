package com.srini.carrental.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class BookingReceipt {
    private final long bookingId;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final BigDecimal totalCost;

    public BookingReceipt(long bookingId, LocalDate startDate, LocalDate endDate, BigDecimal totalCost) {
        this.bookingId = bookingId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalCost = totalCost;
    }

    public long getBookingId() { return bookingId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public BigDecimal getTotalCost() { return totalCost; }
}
