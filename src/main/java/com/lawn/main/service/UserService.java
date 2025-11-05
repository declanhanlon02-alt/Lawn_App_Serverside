package com.lawn.main.service;

import java.security.Principal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.lawn.main.dto.UserDto;
import com.lawn.main.model.Employee;
import com.lawn.main.model.Role;
import com.lawn.main.model.User;
import com.lawn.main.repository.EmployeeRepository;
import com.lawn.main.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepo;
    private final EmployeeRepository empRepo;

    public UserService(UserRepository userRepo, EmployeeRepository empRepo) {
        this.userRepo = userRepo;
        this.empRepo  = empRepo;
    }

    
    
    public List<UserDto> getEmployeesAndAdmins() {
        List<Role> roles = List.of(Role.EMPLOYEE, Role.ADMIN);
        return userRepo.findByRoleIn(roles).stream()
            .map(this::toDto)
            .collect(Collectors.toList());
    }
    
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }
    

    public Optional<UserDto> findById(Integer id) {
        return userRepo.findById(id).map(this::toDto);
    }

    private UserDto toDto(User u) {
        String skillset    = null;
        String availability= null;
        String location    = null;

        if (u.getRole() == Role.EMPLOYEE) {
            Employee e = empRepo.findByUser_UserId(u.getUserId());
            if (e != null) {
                skillset     = e.getSkillset();
                availability = e.getAvailability();
                location     = e.getLocation();
            }
        }

        return new UserDto(
            u.getUserId(),
            u.getUsername(),
            u.getEmail(),
            u.getPhoneNumber(),
            u.getRole().name().toLowerCase(),
            skillset,
            availability,
            location
        );
    }
    
    public Integer getUserIdFromPrincipal(Principal principal) {
        String username = principal.getName(); 
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return user.getUserId();
    }
}
