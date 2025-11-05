package com.lawn.main.dto;

import com.lawn.main.model.Appointment;
import com.lawn.main.model.AppointmentStatus;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;


public class ScheduledAppointmentDto {
    private Integer appointmentId;
    private String customerName;
    private String serviceName;
    private OffsetDateTime scheduledDate;
    private String status;
    private String address;
    private Integer employeeId;

    public ScheduledAppointmentDto() {
    }

    public ScheduledAppointmentDto(Integer appointmentId, String customerName, String serviceName,
                                  OffsetDateTime scheduledDate, String status, String address, Integer employeeId) {
        this.appointmentId = appointmentId;
        this.customerName = customerName;
        this.serviceName = serviceName;
        this.scheduledDate = scheduledDate;
        this.status = status;
        this.address = address;
        this.employeeId = employeeId;
    }

    public static ScheduledAppointmentDto from(Appointment appointment) {
        return new ScheduledAppointmentDto(
                appointment.getAppointmentId(),
                appointment.getCustomer().getName(),
                appointment.getService().getName(),
                appointment.getScheduledDate().atOffset(ZoneOffset.UTC),
                appointment.getStatus().name(),
                appointment.getAddress(),
                appointment.getEmployee() != null ? appointment.getEmployee().getEmployeeId() : null
        );
    }

    public Integer getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Integer appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public OffsetDateTime getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(OffsetDateTime scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Integer employeeId) {
        this.employeeId = employeeId;
    }
}