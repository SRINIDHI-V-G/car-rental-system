package com.srini.carrental.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class Vehicle {
    private final long id;
    private final String model;
    private final String brand;
    private final boolean available;
    private final BigDecimal ratePerDay;
    private final LocalDate serviceDate;

    public Vehicle(long id, String model, String brand, boolean available, BigDecimal ratePerDay, LocalDate serviceDate) {
        this.id = id;
        this.model = model;
        this.brand = brand;
        this.available = available;
        this.ratePerDay = ratePerDay;
        this.serviceDate = serviceDate;
    }

    public long getId() { return id; }
    public String getModel() { return model; }
    public String getBrand() { return brand; }
    public boolean isAvailable() { return available; }
    public BigDecimal getRatePerDay() { return ratePerDay; }
    public LocalDate getServiceDate() { return serviceDate; }
}
