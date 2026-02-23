package com.app.service;

import com.app.dto.EmployeeAttendanceResponseDTO;
import com.app.entity.EmployeeEntity;

public interface EmployeeService {

	EmployeeAttendanceResponseDTO getEmployeeWithAttendance(Long employeeId);
	
    EmployeeEntity authenticateEmployee(String email, String password);
    
    EmployeeAttendanceResponseDTO getEmployeeByEmailWithAttendance(String email);
}
