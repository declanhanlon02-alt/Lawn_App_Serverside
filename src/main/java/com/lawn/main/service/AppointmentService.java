package com.lawn.main.service;

import com.lawn.main.dto.AppointmentDto;
import com.lawn.main.dto.NewAppointmentRequest;
import com.lawn.main.dto.PendingAppointmentRequest;
import com.lawn.main.dto.ScheduledAppointmentDto;
import com.lawn.main.dto.WeekScheduleDto;
import com.lawn.main.model.*;
import com.lawn.main.repository.*;

import io.jsonwebtoken.io.CodecException;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.AccessDeniedException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final CustomerRepository    custRepo;
    private final ServiceEntityRepository svcRepo;
    private final EmployeeRepository   empRepo;
    private final PaymentRepository paymentRepo;
    private final AppointmentInvoiceRepository appointmentInvoiceRepo;

    public AppointmentService(AppointmentRepository appointmentRepository,CustomerRepository custRepo,ServiceEntityRepository svcRepo,
    		EmployeeRepository empRepo,PaymentRepository paymentRepo, AppointmentInvoiceRepository appointmentInvoiceRepo) {
        this.appointmentRepository = appointmentRepository;
        this.custRepo = custRepo;
        this.svcRepo  = svcRepo;
        this.empRepo  = empRepo;
		this.paymentRepo = paymentRepo;
		this.appointmentInvoiceRepo = appointmentInvoiceRepo;
    }
    

    public List<Appointment> findByStatus(AppointmentStatus status) {
        return appointmentRepository.findByStatusOrderByScheduledDate(status);
    }

    public WeekScheduleDto weekSchedule(Integer employeeId) {

        LocalDate today   = LocalDate.now();               
        LocalDate monday  = today.with(DayOfWeek.MONDAY);
        LocalDate sunday  = monday.plusDays(6);

        LocalDateTime start = monday.atStartOfDay();
        LocalDateTime end   = sunday.atTime(23, 59, 59);

        List<Appointment> apps = appointmentRepository.week(employeeId, start, end);

        WeekScheduleDto dto = new WeekScheduleDto();   

        for (Appointment a : apps) {
            ScheduledAppointmentDto sa = ScheduledAppointmentDto.from(a);

            switch (a.getScheduledDate().getDayOfWeek()) {
                case MONDAY    -> dto.getMonday()   .add(sa);
                case TUESDAY   -> dto.getTuesday()  .add(sa);
                case WEDNESDAY -> dto.getWednesday().add(sa);
                case THURSDAY  -> dto.getThursday() .add(sa);
                case FRIDAY    -> dto.getFriday()   .add(sa);
                case SATURDAY  -> dto.getSaturday() .add(sa);
                case SUNDAY    -> dto.getSunday()   .add(sa);
            }
        }

        return dto;
    }

    @Transactional
    public void assign(Integer appointmentId, Integer employeeId) {

        Appointment appt = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new EntityNotFoundException("Appointment not found"));

        if (appt.getStatus() != AppointmentStatus.PENDING) {
            throw new IllegalStateException("Only PENDING appointments can be assigned");
        }

        Employee emp = empRepo.findById(employeeId)
            .orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        boolean clash = appointmentRepository.existsAtSlot(employeeId, appt.getScheduledDate());
        if (clash) {
        }

        
        appt.setEmployee(emp);
        appt.setStatus(AppointmentStatus.CONFIRMED);
       
    }

    
    public List<AppointmentDto> findPastByUser(Integer userId, LocalDateTime now) {
        return appointmentRepository
                .findByCustomerUserUserIdAndScheduledDateBeforeOrderByScheduledDateDesc(userId, now)
                .stream()
                .map(AppointmentDto::from)
                .toList();
    }

    public List<AppointmentDto> findUpcomingByUser(Integer userId, LocalDateTime now) {
        return appointmentRepository
                .findByCustomerUserUserIdAndScheduledDateAfterOrderByScheduledDateAsc(userId, now)
                .stream()
                .map(AppointmentDto::from)
                .toList();
    }

    public List<Appointment> findPast(Integer cid, OffsetDateTime now) {
        return appointmentRepository.findByCustomerCustomerIdAndScheduledDateBeforeOrderByScheduledDateDesc(
                cid, now.toLocalDateTime());
    }

    public List<Appointment> findUpcoming(Integer cid, OffsetDateTime now) {
        return appointmentRepository.findByCustomerCustomerIdAndScheduledDateGreaterThanEqualOrderByScheduledDateAsc(
                cid, now.toLocalDateTime());
    }


    @Transactional
    public void cancel(Integer id) {
        var a = appointmentRepository.findById(id).orElseThrow();
        a.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(a);
    }

    @Transactional
    public void book(Integer cid, NewAppointmentRequest r) {
        Customer      c   = custRepo.findById(cid).orElseThrow();
        ServiceEntity svc = svcRepo.findById(r.getServiceId()).orElseThrow();
        Employee      emp = empRepo.findById(r.getEmployeeId()).orElseThrow();

        var a = new Appointment();
        a.setCustomer(c);
        a.setService(svc);
        a.setEmployee(emp);

        try {
            OffsetDateTime odt = OffsetDateTime.parse(r.getScheduledDate());
            a.setScheduledDate(odt.toLocalDateTime());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Invalid datetime format. Use ISO-8601 with timezone, " +
                    "e.g. 2025-04-23T15:50:47Z", ex);
        }

        a.setAddress(r.getAddress());
        a.setNotes(r.getNotes());
        a.setStatus(AppointmentStatus.CONFIRMED);

        appointmentRepository.save(a);
    }
    
    @Transactional
    public void book(Integer cid, PendingAppointmentRequest r) {
        Customer      c   = custRepo.findById(cid).orElseThrow();
        ServiceEntity svc = svcRepo.findById(r.getServiceId()).orElseThrow();
        Employee      emp = null; 

        var a = new Appointment();
        a.setCustomer(c);
        a.setService(svc);
        

        try {
            OffsetDateTime odt = OffsetDateTime.parse(r.getScheduledDate());
            a.setScheduledDate(odt.toLocalDateTime());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Invalid datetime format. Use ISO-8601 with timezone, " +
                    "e.g. 2025-04-23T15:50:47Z", ex);
        }

        a.setAddress(r.getAddress());
        a.setNotes(r.getNotes());
        a.setStatus(AppointmentStatus.PENDING);

        appointmentRepository.save(a);
    }

 
    
    public List<AppointmentDto> getEmployeeWeeklySchedule(String username, int offset) {
        LocalDate today = LocalDate.now().plusWeeks(offset);
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = today.with(DayOfWeek.SUNDAY);

        return appointmentRepository
            .findAllByEmployee_User_UsernameAndScheduledDateBetweenOrderByScheduledDateAsc(
                username,
                monday.atStartOfDay(),
                sunday.atTime(LocalTime.MAX)
            )
            .stream()
            .map(AppointmentDto::from)
            .collect(Collectors.toList());
    }
    
    public List<Appointment> findAppointmentsByDate(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59);
        return appointmentRepository.findByDate(startOfDay, endOfDay);
    }
    

    
    
    @Transactional
    public void markAppointmentOnRoute(Integer appointmentId, String username) throws AccessDeniedException {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        
        if (!appointment.getStatus().equals(AppointmentStatus.CONFIRMED)) {
            throw new IllegalStateException("Cannot mark as ON ROUTE unless CONFIRMED");
        }

        appointment.setStatus(AppointmentStatus.ON_ROUTE);
        appointmentRepository.save(appointment);
    }
    
    
    @Transactional
    public void markAppointmentStarted(Integer appointmentId, String employeeUsername)
            throws AccessDeniedException, IllegalStateException {
        Appointment appt = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new EntityNotFoundException("Appointment not found"));


        if (appt.getStatus() != AppointmentStatus.ON_ROUTE) {
            throw new IllegalStateException("Cannot start unless status is ON_ROUTE");
        }

        appt.setStatus(AppointmentStatus.STARTED);
        appointmentRepository.save(appt);
    }

    @Transactional
    public void markAppointmentCompleted(Integer appointmentId, String employeeUsername) throws AccessDeniedException {
        Appointment appointment = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new EntityNotFoundException("Appointment not found"));

        if (!appointment.getEmployee().getUser().getUsername().equals(employeeUsername)) {
            throw new AccessDeniedException("Unauthorized access");
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        generateInvoiceForAppointment(appointment);

    }
    
    private void generateInvoiceForAppointment(Appointment appointment) {
        BigDecimal basePrice = appointment.getService().getPrice(); 
        Integer lawnSize = appointment.getCustomer().getLawnSize(); 

        if (lawnSize == null || lawnSize <= 0) {
            throw new IllegalArgumentException("Invalid lawn size for customer");
        }

        BigDecimal scaledCost = basePrice.multiply(BigDecimal.valueOf(lawnSize))
                                         .divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP)
                                         .divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP);

        BigDecimal vatRate = new BigDecimal("0.20");
        BigDecimal costAfterVat = scaledCost.multiply(BigDecimal.ONE.add(vatRate)).setScale(2, RoundingMode.HALF_UP);

        AppointmentInvoice invoice = new AppointmentInvoice();
        invoice.setAppointment(appointment);
        invoice.setCustomer(appointment.getCustomer());
        invoice.setCost(scaledCost);
        invoice.setCostAfterVat(costAfterVat);

        appointmentInvoiceRepo.save(invoice);
    }
    

    
    @Transactional
    public void markAppointmentCancelled(Integer appointmentId, String employeeUsername)
            throws AccessDeniedException {
        Appointment appt = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new EntityNotFoundException("Appointment not found"));

        appt.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appt);
    }
    
    
    
    private void createPaymentForAppointment(Appointment appointment) {
        Customer customer = appointment.getCustomer();
        ServiceEntity service = appointment.getService();
        BigDecimal amountDue = service.getPrice()
            .multiply(BigDecimal.valueOf(customer.getLawnSize()));

        Payment payment = new Payment(appointment, customer, amountDue);
        payment.setPaymentStatus(PaymentStatus.PENDING);
       
        paymentRepo.save(payment);
    }

    public BigDecimal getOutstandingBalanceForUser(Integer userId) {
        BigDecimal totalInvoiced = appointmentInvoiceRepo.findByCustomer_User_UserId(userId)
            .stream()
            .map(AppointmentInvoice::getCostAfterVat)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPaid = getTotalPaid(userId);
        return totalInvoiced.subtract(totalPaid);
    }

    public BigDecimal getTotalPaid(Integer customerId) {
        List<Payment> payments = paymentRepo.findByCustomer_CustomerId(customerId);
        if (!payments.isEmpty()) {
            System.out.println(payments.get(0).getAmount().toPlainString());
        } else {
            System.out.println("No payments found");
        }
        
        return payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
