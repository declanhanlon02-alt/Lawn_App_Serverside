package com.lawn.main.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lawn.main.model.Appointment;
import com.lawn.main.model.Payment;
import com.lawn.main.model.PaymentMethod;
import com.lawn.main.model.PaymentStatus;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    List<Payment> findByPaymentMethodAndPaymentStatus(PaymentMethod paymentMethod, PaymentStatus paymentStatus);
    
    Optional<Payment> findByAppointmentAndPaymentStatus(Appointment appointment, PaymentStatus paymentStatus);
    
    List<Payment> findByCustomer_CustomerId(Integer customerId);
    
    List<Payment> findByAppointment(Appointment appointment);
}
