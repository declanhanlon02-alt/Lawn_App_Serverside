package com.lawn.main.controller;

import com.lawn.main.dto.AppointmentDto;
import com.lawn.main.dto.PendingAppointmentRequest;
import com.lawn.main.model.Appointment;
import com.lawn.main.model.Customer;
import com.lawn.main.model.Payment;
import com.lawn.main.model.PaymentMethod;
import com.lawn.main.model.PaymentStatus;
import com.lawn.main.model.ServiceEntity;
import com.lawn.main.repository.AppointmentRepository;
import com.lawn.main.repository.CustomerRepository;
import com.lawn.main.repository.PaymentRepository;
import com.lawn.main.repository.ServiceEntityRepository;
import com.lawn.main.service.AppointmentService;
import com.lawn.main.service.UserService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;


@RestController
@RequestMapping("/api/customer")
public class CustomerAppointmentController {

	private final AppointmentService appointmentService;
	private final CustomerRepository customerRepo;
	private final UserService        userService;
	private final ServiceEntityRepository serviceRepo;
	private final PaymentRepository paymentRepo;
	private final AppointmentRepository apptRepo;

	public CustomerAppointmentController(AppointmentService appointmentService,
			CustomerRepository customerRepo,
			UserService        userService,
			ServiceEntityRepository serviceRepo,
			PaymentRepository paymentRepo,
			AppointmentRepository apptRepo) {
		
		this.appointmentService = appointmentService;
		this.customerRepo       = customerRepo;
		this.userService        = userService;
		this.serviceRepo = serviceRepo;
		this.paymentRepo = paymentRepo;
		this.apptRepo = apptRepo;
		
	}

	@PostMapping("/book-service")
	public ResponseEntity<Void> bookService(@RequestBody PendingAppointmentRequest req, Principal principal) {

		Integer userId = userService.getUserIdFromPrincipal(principal);
		Customer customer = customerRepo.findByUser_UserId(userId);
		if (customer == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		appointmentService.book(customer.getCustomerId(), req);
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}

	@GetMapping("/services")
	public List<ServiceEntity> getAvailableServices() {
		System.out.println(serviceRepo.findAll().toString());
		return serviceRepo.findAll();
	}



	@GetMapping("/me")
	public ResponseEntity<CustomerProfileDto> me(Principal principal) {
		Integer userId = userService.getUserIdFromPrincipal(principal);
		Customer customer = customerRepo.findByUser_UserId(userId);
		if (customer == null) return ResponseEntity.notFound().build();

		return ResponseEntity.ok(toDto(customer));
	}


	@PutMapping("/me")
	public ResponseEntity<Void> updateProfile(@RequestBody UpdateProfileRequest req,
			Principal principal) {
		Integer userId = userService.getUserIdFromPrincipal(principal);
		Customer customer = customerRepo.findByUser_UserId(userId);
		if (customer == null) return ResponseEntity.notFound().build();

		/* update editable fields */
		customer.setName(req.name());
		customer.setEmail(req.email());
		customer.setPhoneNumber(req.phoneNumber());
		customer.setAddress(req.address());
		customerRepo.save(customer);
		return ResponseEntity.ok().build();
	}



	@GetMapping("/appointments")
	public List<AppointmentDto> myAppointments(@RequestParam(value = "past", defaultValue = "false") boolean past,
			Principal principal) {
		Integer userId = userService.getUserIdFromPrincipal(principal);
		var now = OffsetDateTime.now().toLocalDateTime();
		return past ? appointmentService.findPastByUser(userId, now)
				: appointmentService.findUpcomingByUser(userId, now);
	}

	@GetMapping("/payments")
	public ResponseEntity<List<PaymentDto>> payments(Principal principal) {
		// 1. find the customer
		Integer userId = userService.getUserIdFromPrincipal(principal);
		Customer customer = customerRepo.findByUser_UserId(userId);
		if (customer == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}


		List<PaymentDto> dtos = paymentRepo
				.findByCustomer_CustomerId(customer.getCustomerId())
				.stream()
				.map(p -> new PaymentDto(
						p.getPaymentId(),
						p.getTransactionId(),
						p.getAmount().doubleValue(),
						p.getPaymentStatus().name()
						))
				.toList();

		return ResponseEntity.ok(dtos);
	}
	
	@PostMapping("/payments")
    public ResponseEntity<Void> createPayment(
            @RequestBody CreatePaymentRequest req,
            Principal principal
    ) {    
        Integer userId = userService.getUserIdFromPrincipal(principal);
        Customer cust = customerRepo.findByUser_UserId(userId);
        if (cust == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Payment p = new Payment();
        p.setCustomer(cust);
        p.setAppointment(null);                 
        p.setAmount(req.amount());
        p.setPaymentMethod(PaymentMethod.PAYPAL);
        p.setPaymentStatus(PaymentStatus.COMPLETED);
        p.setCreatedAt(LocalDateTime.now());

        paymentRepo.save(p);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

	@GetMapping("/account-summary")
	public ResponseEntity<AccountSummaryDto> accountSummary(Principal principal) {
	    Integer userId = userService.getUserIdFromPrincipal(principal);
	    Customer c = customerRepo.findByUser_UserId(userId);
	    if (c == null) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
	    }

	    int completed = appointmentService
	        .findPastByUser(userId, LocalDateTime.now()).size();  

	    BigDecimal totalSpent = appointmentService.getTotalPaid(c.getCustomerId());
	    BigDecimal outstanding = appointmentService.getOutstandingBalanceForUser(userId);

	    AccountSummaryDto dto = new AccountSummaryDto(
	        c.getName(), c.getEmail(), c.getPhoneNumber(), c.getAddress(),
	        completed, totalSpent, outstanding
	    );
	    
	    return ResponseEntity.ok(dto);
	}

	//DTOs	
	private CustomerProfileDto toDto(Customer c) {
		return new CustomerProfileDto(c.getName(), c.getEmail(), c.getPhoneNumber(), c.getAddress());
	}

	public static record CreatePaymentRequest(
			@NotNull Integer   appointmentId,
			@NotNull BigDecimal amount
			) {}

	public record AccountSummaryDto(
		    String name, String email, String phoneNumber, String address,
		    int completedAppointments, BigDecimal totalSpent, BigDecimal outstandingBalance
		) {}


	public record CustomerProfileDto(String name, String email, String phoneNumber, String address) {}

	public record PaymentDto(Integer paymentId, String transactionId, Double amount, String status) {}

	public record UpdateProfileRequest(
			@NotBlank(message="Name required")        String name,
			@NotBlank(message="Email required")
			@Email(message="Invalid email format")    String email,
			@Size(max=15)                              String phoneNumber,
			@Size(max=255)                             String address) {}
}


