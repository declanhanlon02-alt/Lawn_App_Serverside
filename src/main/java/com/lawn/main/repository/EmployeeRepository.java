package com.lawn.main.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.lawn.main.model.Appointment;
import com.lawn.main.model.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
	Employee findByUser_UserId(Integer userId);
	void deleteByUser_UserId(Integer id);
	
	
}