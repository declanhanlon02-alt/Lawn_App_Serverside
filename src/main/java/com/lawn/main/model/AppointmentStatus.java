package com.lawn.main.model;

public enum AppointmentStatus {
    PENDING,
    CONFIRMED,
    ON_ROUTE,    // DB uses "ON ROUTE" 
    STARTED,
    COMPLETED,
    CANCELLED
}
