package com.lawn.main.controller;

import com.lawn.main.dto.AppointmentDto;
import com.lawn.main.dto.CustomerDto;
import com.lawn.main.dto.NewCashPaymentRequest;
import com.lawn.main.model.Appointment;
import com.lawn.main.model.Payment;
import com.lawn.main.model.PaymentMethod;
import com.lawn.main.model.PaymentStatus;
import com.lawn.main.repository.AppointmentRepository;
import com.lawn.main.repository.CustomerRepository;
import com.lawn.main.repository.PaymentRepository;
import com.lawn.main.service.AppointmentService;
import com.lawn.main.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/employee/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private  AppointmentRepository appointmentRepo;
    
    @Autowired
    private AppointmentService appointmentService;
    
    @Autowired 
    private CustomerRepository customerRepo;

    @GetMapping("/customers/week")
    public List<CustomerDto> customersForWeek(@RequestParam(defaultValue = "0") int offset,
            @AuthenticationPrincipal UserDetails principal) {

        String username = principal.getUsername();

        LocalDate today  = LocalDate.now().plusWeeks(offset);
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);
        LocalDateTime start = monday.atStartOfDay();
        LocalDateTime end   = sunday.atTime(23,59,59);

        List<Appointment> apps = appointmentRepo
            .findAllByEmployee_User_UsernameAndScheduledDateBetweenOrderByScheduledDateAsc(
                username, start, end);
        
        Set<Integer> custIds = apps.stream()
            .map(a -> a.getCustomer().getCustomerId())
            .collect(Collectors.toSet());

        return custIds.stream()
            .map(customerRepo::findById)
            .flatMap(Optional::stream)
            .map(c -> new CustomerDto(
                      c.getCustomerId(),
                      c.getName(),
                      c.getAddress(),
                      c.getPhoneNumber()))
            .collect(Collectors.toList());
    }

    @PostMapping("/cash")
    public ResponseEntity<Void> recordCash(
            @RequestBody NewCashPaymentRequest req) {
        paymentService.recordCashPaymentForCustomer(
            req.customerId(), req.amount()
        );
        return ResponseEntity.status(201).build();
    }

    //i can't remember where this is used 
    @PostMapping("/appointments/{appointmentId}/complete")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<?> completeAppointmentAndGeneratePayment(
            @PathVariable Integer appointmentId,
            Authentication authentication) {
        try {
            appointmentService.markAppointmentCompleted(appointmentId, authentication.getName());
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}