package com.lawn.main.dto;

import jakarta.validation.constraints.NotNull;

public class NewAppointmentRequest {
 @NotNull private Integer serviceId;
 @NotNull private Integer employeeId;
 @NotNull private String scheduledDate;
 @NotNull private String address;
          private String notes;
          
		public Integer getServiceId() {
			return serviceId;
		}
		public void setServiceId(Integer serviceId) {
			this.serviceId = serviceId;
		}
		public Integer getEmployeeId() {
			return employeeId;
		}
		public void setEmployeeId(Integer employeeId) {
			this.employeeId = employeeId;
		}
		public String getScheduledDate() {
			return scheduledDate;
		}
		public void setScheduledDate(String scheduledDate) {
			this.scheduledDate = scheduledDate;
		}
		public String getAddress() {
			return address;
		}
		public void setAddress(String address) {
			this.address = address;
		}
		public String getNotes() {
			return notes;
		}
		public void setNotes(String notes) {
			this.notes = notes;
		}
 
}

