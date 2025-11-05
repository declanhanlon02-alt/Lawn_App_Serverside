package com.lawn.main.repository;

import com.lawn.main.model.AppointmentInvoice;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentInvoiceRepository extends JpaRepository<AppointmentInvoice, Integer> {
	List<AppointmentInvoice> findByCustomer_User_UserId(Integer userId);
	
	@Query("SELECT SUM(i.costAfterVat) FROM AppointmentInvoice i WHERE i.customer.customerId = :customerId")
	Optional<BigDecimal> sumCostAfterVatByCustomerId(@Param("customerId") Integer customerId);
}
