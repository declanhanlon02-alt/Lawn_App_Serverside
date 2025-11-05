package com.lawn.main.dto;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import com.lawn.main.model.Appointment;


public record AppointmentDto(
        Integer        appointmentId,
        OffsetDateTime scheduledDate,
        String         serviceName,
        String         status,
        String         staffName,
        String         address,
        String         notes) {



	public static AppointmentDto from(Appointment a) {
        return new AppointmentDto(
                a.getAppointmentId(),
                a.getScheduledDate().atOffset(ZoneOffset.UTC),      
                a.getService().getName(),
                a.getStatus().name(),
                a.getEmployee() != null ? a.getEmployee().getName() : null,
                a.getAddress(),
                a.getNotes()
        );
    }
}
