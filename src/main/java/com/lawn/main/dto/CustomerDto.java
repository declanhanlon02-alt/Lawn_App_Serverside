package com.lawn.main.dto;

public record CustomerDto(
	    Integer customerId,
	    String  name,
	    String address,
	    String phoneNumber
	) {}