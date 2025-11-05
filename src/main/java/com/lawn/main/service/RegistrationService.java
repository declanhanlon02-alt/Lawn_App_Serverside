package com.lawn.main.service;

import com.lawn.main.dto.CustomerRegistrationRequest;
import com.lawn.main.model.Customer;
import com.lawn.main.model.Role;
import com.lawn.main.model.User;
import com.lawn.main.repository.CustomerRepository;
import com.lawn.main.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {
    
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Autowired
    public RegistrationService(UserRepository userRepository,
                               CustomerRepository customerRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public void registerCustomer(CustomerRegistrationRequest request) {
        if(userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        if(userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole(Role.CUSTOMER);
      
        userRepository.save(user);
        Customer customer = new Customer();
        
        customer.setUser(user);
        customer.setName(request.getName());
        customer.setAddress(request.getAddress());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());
        
        customerRepository.save(customer);
    }
}