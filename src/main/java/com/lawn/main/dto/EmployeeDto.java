package com.lawn.main.dto;

public class EmployeeDto {
    private Integer employeeId;
    private String name;

    public EmployeeDto(Integer employeeId, String name) {
        this.employeeId = employeeId;
        this.name = name;
    }

	public Integer getEmployeeId() {
		return employeeId;
	}

	public void setEmployeeId(Integer employeeId) {
		this.employeeId = employeeId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public EmployeeDto() {
		super();
	}

}
