package com.lawn.main.controller;

import com.lawn.main.dto.AppointmentDto;
import com.lawn.main.model.Appointment;
import com.lawn.main.service.AppointmentService;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;


@RestController
@RequestMapping("/api/employee") 
public class EmployeeController {

    private final AppointmentService appointmentService;

    @Autowired
    public EmployeeController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }
    
    @GetMapping("/day/{date}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<List<Appointment>> getAppointmentsByDay(@PathVariable String date) {
        try {
            // Parse the date string into LocalDate
            LocalDate localDate = LocalDate.parse(date);
            List<Appointment> appointments = appointmentService.findAppointmentsByDate(localDate);
            return ResponseEntity.ok(appointments);
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/schedule/week")
    public ResponseEntity<List<AppointmentDto>> getWeeklySchedule(
            @RequestParam(defaultValue = "0") int offset,
            @AuthenticationPrincipal UserDetails userDetails) {
        List<AppointmentDto> schedule = appointmentService.getEmployeeWeeklySchedule(userDetails.getUsername(), offset);
        return ResponseEntity.ok(schedule);
    }

    @PostMapping("/appointments/{id}/complete")
    public ResponseEntity<Void> markAppointmentAsCompleted(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails userDetails) throws AccessDeniedException {
        appointmentService.markAppointmentCompleted(id, userDetails.getUsername());
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/appointments/{id}/on-route")
    public ResponseEntity<Void> markAppointmentAsOnRoute(
            @PathVariable Integer id,
            @AuthenticationPrincipal UserDetails userDetails) throws AccessDeniedException {
        appointmentService.markAppointmentOnRoute(id, userDetails.getUsername());
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/appointments/{id}/start")
    public ResponseEntity<Void> markAppointmentAsStarted(  @PathVariable Integer id,  @AuthenticationPrincipal UserDetails userDetails) {
        try {
            appointmentService.markAppointmentStarted(id, userDetails.getUsername());
            return ResponseEntity.ok().build();
        } catch (AccessDeniedException ade) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (EntityNotFoundException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/appointments/{id}/cancel")
    public ResponseEntity<Void> markAppointmentAsCancelled(@PathVariable Integer id, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            appointmentService.markAppointmentCancelled(id, userDetails.getUsername());
            return ResponseEntity.ok().build();
        } catch (AccessDeniedException ade) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

