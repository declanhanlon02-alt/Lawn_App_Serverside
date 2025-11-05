package com.lawn.main.controller;

import com.lawn.main.dto.*;
import com.lawn.main.model.AppointmentStatus;
import com.lawn.main.repository.EmployeeRepository;
import com.lawn.main.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminAppointmentController {

    private final CustomerService      custSvc;
    private final AppointmentService   apptSvc;
    private final EmployeeRepository   employeeRepo;
    private final UserService          userSvc;
    private final EmployeeService employeeService;

    public AdminAppointmentController(CustomerService c, AppointmentService a,EmployeeRepository e,UserService u, EmployeeService employeeService) {
        this.custSvc      = c;
        this.apptSvc      = a;
        this.employeeRepo = e;
        this.userSvc      = u;
        this.employeeService = employeeService;
    }
    @GetMapping("/appointments")
    public List<AppointmentDto> listByStatus(@RequestParam AppointmentStatus status) {
        return apptSvc.findByStatus(status).stream()
                      .map(AppointmentDto::from)
                      .toList();
    }
  
    @GetMapping("/employees/{id}/schedule/week")
    public WeekScheduleDto week(@PathVariable Integer id) {
        return apptSvc.weekSchedule(id);
    }
    
    @PostMapping("/appointments/{appId}/assign/{empId}")
    public void assign(@PathVariable Integer appId,
                       @PathVariable Integer empId) {
        apptSvc.assign(appId, empId);
    }
    
    @GetMapping("/customers")
    public List<CustomerSearchDto> searchCustomers(CustomerSearchDto q) {
        return custSvc.search(q.customerId(), q.userId(), q.name(),
                              q.email(), q.phoneNumber(), q.address());
    }


    @GetMapping("/customers/{cid}/appointments")
    public List<AppointmentDto> customerAppointments(@PathVariable Integer cid,
                                                     @RequestParam boolean past) {
        var now = OffsetDateTime.now();
        return (past
                ? apptSvc.findPast(cid, now)
                : apptSvc.findUpcoming(cid, now))
                .stream()
                .map(AppointmentDto::from)
                .toList();
    }

    @PutMapping("/appointments/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Integer id) {
        apptSvc.cancel(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/customer/appointments")
    public List<AppointmentDto> myAppointments(@RequestParam boolean past,
                                               Principal principal) {
        Integer userId = userSvc.getUserIdFromPrincipal(principal);
        var now        = OffsetDateTime.now().toLocalDateTime();
        return past
                ? apptSvc.findPastByUser(userId, now)
                : apptSvc.findUpcomingByUser(userId, now);
    }

    @PostMapping("/customers/{cid}/appointments")
    public ResponseEntity<Void> book(@PathVariable Integer        cid,
                                     @RequestBody NewAppointmentRequest req) {
        apptSvc.book(cid, req);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/employees")
    public List<EmployeeDto> employees() {
        return employeeRepo.findAll().stream()
                           .map(e -> new EmployeeDto(e.getEmployeeId(), e.getName()))
                           .toList();
    }
}
