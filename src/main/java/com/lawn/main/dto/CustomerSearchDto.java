package com.lawn.main.dto;

public record CustomerSearchDto(
 Integer customerId,
 Integer userId,
 String name,
 String email,
 String phoneNumber,
 String address,
 Long totalAppointments
 
) {

	public Integer customerId() {
		return customerId;
	}

	public Integer userId() {
		return userId;
	}

	public String name() {
		return name;
	}

	public String email() {
		return email;
	}

	public String phoneNumber() {
		return phoneNumber;
	}

	public String address() {
		return address;
	}

	public Long totalAppointments() {
		return totalAppointments;
	} }
