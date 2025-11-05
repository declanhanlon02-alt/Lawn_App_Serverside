package com.lawn.main.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateUserRequest {

 @NotBlank(message = "Username is required")
 @Size(max = 50)
 private String username;

 @NotBlank(message = "Password is required")
 @Size(min = 6, message = "Password must be at least 6 characters")
 private String password;

 @NotBlank(message = "Email is required")
 @Email(message = "Invalid email format")
 @Size(max = 100)
 private String email;

 @Size(max = 15)
 private String phoneNumber;

 @NotBlank(message = "Role is required")
 private String role; 


 private String skillset;
 private String availability;
 private String location;



 public String getUsername() {
     return username;
 }

 public void setUsername(String username) {
     this.username = username;
 }

 public String getPassword() {
     return password;
 }

 public void setPassword(String password) {
     this.password = password;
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