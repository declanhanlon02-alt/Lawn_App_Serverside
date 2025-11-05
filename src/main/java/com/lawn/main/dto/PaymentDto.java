package com.lawn.main.dto;


public record PaymentDto(
    Integer paymentId,
    String transactionId,
    Double amount,
    String status
) { }