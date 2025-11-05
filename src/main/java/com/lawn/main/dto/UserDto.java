package com.lawn.main.dto;


public class UserDto {
    private Integer userId;
    private String username;
    private String email;
    private String phoneNumber;
    private String role;
    
    private String skillset;
    private String availability;
    private String location;

    public UserDto() {}

    public UserDto(Integer userId,
                   String username,
                   String email,
                   String phoneNumber,
                   String role,
                   String skillset,
                   String availability,
                   String location) {
        this.userId      = userId;
        this.username    = username;
        this.email       = email;
        this.phoneNumber = phoneNumber;
        this.role        = role;
        this.skillset    = skillset;
        this.availability= availability;
        this.location    = location;
    }

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public String getSkillset() {
		return skillset;
	}

	public void setSkillset(String skillset) {
		this.skillset = skillset;
	}

	public String getAvailability() {
		return availability;
	}

	public void setAvailability(String availability) {
		this.availability = availability;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}


}
