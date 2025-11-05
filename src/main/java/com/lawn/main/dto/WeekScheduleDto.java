package com.lawn.main.dto;

import java.util.ArrayList;
import java.util.List;

public class WeekScheduleDto {

    private List<ScheduledAppointmentDto> monday    = new ArrayList<>();
    private List<ScheduledAppointmentDto> tuesday   = new ArrayList<>();
    private List<ScheduledAppointmentDto> wednesday = new ArrayList<>();
    private List<ScheduledAppointmentDto> thursday  = new ArrayList<>();
    private List<ScheduledAppointmentDto> friday    = new ArrayList<>();
    private List<ScheduledAppointmentDto> saturday  = new ArrayList<>();
    private List<ScheduledAppointmentDto> sunday    = new ArrayList<>();

    // getters & setters
    public List<ScheduledAppointmentDto> getMonday()    { return monday; }
    public void setMonday   (List<ScheduledAppointmentDto> l) { monday = l; }
    public List<ScheduledAppointmentDto> getTuesday()   { return tuesday; }
    public void setTuesday  (List<ScheduledAppointmentDto> l) { tuesday = l; }
    public List<ScheduledAppointmentDto> getWednesday() { return wednesday; }
    public void setWednesday(List<ScheduledAppointmentDto> l) { wednesday = l; }
    public List<ScheduledAppointmentDto> getThursday()  { return thursday; }
    public void setThursday (List<ScheduledAppointmentDto> l) { thursday = l; }
    public List<ScheduledAppointmentDto> getFriday()    { return friday; }
    public void setFriday   (List<ScheduledAppointmentDto> l) { friday = l; }
    public List<ScheduledAppointmentDto> getSaturday()  { return saturday; }
    public void setSaturday (List<ScheduledAppointmentDto> l) { saturday = l; }
    public List<ScheduledAppointmentDto> getSunday()    { return sunday; }
    public void setSunday   (List<ScheduledAppointmentDto> l) { sunday = l; }
}