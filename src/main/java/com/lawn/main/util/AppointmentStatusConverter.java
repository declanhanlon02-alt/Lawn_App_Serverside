package com.lawn.main.util;

import com.lawn.main.model.AppointmentStatus;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AppointmentStatusConverter implements AttributeConverter<AppointmentStatus,String> {

  @Override
  public String convertToDatabaseColumn(AppointmentStatus status) {
    if (status == AppointmentStatus.ON_ROUTE) {
      return "ON ROUTE";
    }
    return status.name();  
  }

  @Override
  public AppointmentStatus convertToEntityAttribute(String dbValue) {
    if ("ON ROUTE".equals(dbValue)) {
      return AppointmentStatus.ON_ROUTE;
    }
    return AppointmentStatus.valueOf(dbValue);
  }
}