package com.lawn.main.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.lawn.main.dto.CustomerSearchDto;
import com.lawn.main.model.Customer;
import com.lawn.main.model.User;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {
	@Query("""
			  SELECT new com.lawn.main.dto.CustomerSearchDto(
			    c.customerId, c.user.userId, c.name, c.email, c.phoneNumber, c.address, COUNT(a)
			  )
			  FROM Customer c
			  LEFT JOIN Appointment a ON a.customer = c
			  WHERE (:customerId IS NULL OR c.customerId = :customerId)
			    AND (:userId IS NULL      OR c.user.userId = :userId)
			    AND (:name IS NULL        OR LOWER(c.name) LIKE LOWER(CONCAT('%',:name,'%')))
			    AND (:email IS NULL       OR c.email = :email)
			    AND (:phone IS NULL       OR c.phoneNumber LIKE CONCAT('%',:phone,'%'))
			    AND (:address IS NULL     OR LOWER(c.address) LIKE LOWER(CONCAT('%',:address,'%')))
			  GROUP BY c
			""")
	List<CustomerSearchDto> search(
			@Param("customerId") Integer customerId,
			@Param("userId")      Integer userId,
			@Param("name")        String name,
			@Param("email")       String email,
			@Param("phone")       String phone,
			@Param("address")     String address
			);

	Customer findByUser_UserId(Integer userId);
	void deleteByUser_UserId(Integer id);
}