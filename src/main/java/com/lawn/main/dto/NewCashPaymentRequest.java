package com.lawn.main.dto;

public record NewCashPaymentRequest(
	    Integer customerId,
	    Double  amount
	) {}