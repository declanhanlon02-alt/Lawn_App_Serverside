package com.lawn.main.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lawn.main.controller.CustomerAppointmentController.PaymentDto;
import com.lawn.main.model.Appointment;
import com.lawn.main.model.Customer;
import com.lawn.main.model.Payment;
import com.lawn.main.model.PaymentMethod;
import com.lawn.main.model.PaymentStatus;
import com.lawn.main.repository.AppointmentRepository;
import com.lawn.main.repository.CustomerRepository;
import com.lawn.main.repository.PaymentRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private CustomerRepository customerRepository;


    @Transactional
    public void recordCashPaymentForCustomer(Integer customerId, Double amount) {
        Customer c = customerRepository.findById(customerId)
            .orElseThrow(() -> new IllegalArgumentException("Invalid customer"));

        Payment p = new Payment();
        p.setCustomer(c);
        p.setAmount(BigDecimal.valueOf(amount));
        p.setPaymentMethod(PaymentMethod.CASH);
        p.setPaymentStatus(PaymentStatus.COMPLETED);
        paymentRepository.save(p);
    }
}