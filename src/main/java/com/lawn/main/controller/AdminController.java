package com.lawn.main.controller;

import com.lawn.main.dto.CreateUserRequest; 
import com.lawn.main.model.Employee;
import com.lawn.main.model.Role;
import com.lawn.main.model.ServiceEntity;
import com.lawn.main.model.User;
import com.lawn.main.repository.CustomerRepository;
import com.lawn.main.repository.EmployeeRepository;
import com.lawn.main.repository.ServiceEntityRepository;
import com.lawn.main.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository        userRepository;
    private final EmployeeRepository    employeeRepository;
    private final CustomerRepository    customerRepository;
    private final ServiceEntityRepository serviceRepo;
    private final PasswordEncoder       encoder;

    public AdminController(UserRepository userRepository,EmployeeRepository employeeRepository, CustomerRepository customerRepository,ServiceEntityRepository serviceRepo,PasswordEncoder encoder) {
        this.userRepository     = userRepository;
        this.employeeRepository = employeeRepository;
        this.customerRepository = customerRepository;
        this.serviceRepo        = serviceRepo;
        this.encoder            = encoder;
    }

    //services CRUD APIs
    @GetMapping("/services") //  GET /api/admin/services
    public List<ServiceEntity> listServices() { return serviceRepo.findAll(); }

    @PostMapping("/services") //  POST /api/admin/services
    public ResponseEntity<?> createService(@RequestBody ServiceEntity s) {
        if (s.getName() == null || s.getPrice() == null)
            return ResponseEntity.badRequest().body("Name & price required");
        s.setPrice(s.getPrice().setScale(2, BigDecimal.ROUND_HALF_UP));
        return ResponseEntity.ok(serviceRepo.save(s));
    }

    @PutMapping("/services/{id}") //  PUT /api/admin/services/123
    public ResponseEntity<?> updateService(@PathVariable Integer id, @RequestBody ServiceEntity s) {
        return serviceRepo.findById(id)
            .map(db -> {
                db.setName(s.getName());
                db.setDescription(s.getDescription());
                db.setPrice(s.getPrice().setScale(2, BigDecimal.ROUND_HALF_UP));
                db.setDuration(s.getDuration());
                return ResponseEntity.ok(serviceRepo.save(db));
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/services/{id}") //  DELETE /api/admin/services/123
    public ResponseEntity<?> deleteService(@PathVariable Integer id) {
        if (!serviceRepo.existsById(id)) return ResponseEntity.notFound().build();
        serviceRepo.deleteById(id);
        return ResponseEntity.ok("Deleted");
    }

  //users CRUD APIs
    @PostMapping("/create-user")
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserRequest req, BindingResult br) {
        if (br.hasErrors()) {
            return ResponseEntity.badRequest().body(br.getFieldError().getDefaultMessage());
        }
        if (userRepository.existsByUsername(req.getUsername()))
            return ResponseEntity.badRequest().body("Username already exists");
        if (userRepository.existsByEmail(req.getEmail()))
            return ResponseEntity.badRequest().body("Email already exists");

        User user = new User();
        user.setUsername(req.getUsername());
        user.setPasswordHash(encoder.encode(req.getPassword()));
        user.setEmail(req.getEmail());
        user.setPhoneNumber(req.getPhoneNumber());
        user.setRole(Role.valueOf(req.getRole().toUpperCase()));
        userRepository.save(user);

        if (user.getRole() == Role.EMPLOYEE) {
            Employee emp = new Employee();
            emp.setUser(user);
            emp.setName(req.getUsername());
            emp.setEmail(req.getEmail());
            emp.setPhoneNumber(req.getPhoneNumber());
            emp.setSkillset(req.getSkillset());
            emp.setAvailability(req.getAvailability());
            emp.setLocation(req.getLocation());
            employeeRepository.save(emp);
        }
        return ResponseEntity.ok("User created successfully");
    }

    @PutMapping("/update-user/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Integer id, @RequestBody CreateUserRequest req) {
        Optional<User> opt = userRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        User u = opt.get();

        u.setUsername(req.getUsername());
        u.setEmail(req.getEmail());
        u.setPhoneNumber(req.getPhoneNumber());
        if (req.getPassword() != null && !req.getPassword().isBlank())
            u.setPasswordHash(encoder.encode(req.getPassword()));
        u.setRole(Role.valueOf(req.getRole().toUpperCase()));
        userRepository.save(u);
        return ResponseEntity.ok("Updated");
    }

    @DeleteMapping("/delete-user/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id) {
        if (!userRepository.existsById(id)) return ResponseEntity.notFound().build();

        customerRepository.deleteByUser_UserId(id);
        employeeRepository.deleteByUser_UserId(id);
        userRepository.deleteById(id);
        return ResponseEntity.ok("Deleted");
    }
    

    
}