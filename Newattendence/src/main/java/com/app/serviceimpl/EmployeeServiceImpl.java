package com.app.serviceimpl;

import java.util.List;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.dto.AttendanceResponseDTO;
import com.app.dto.CompanyConstants;
import com.app.dto.EmployeeAttendanceResponseDTO;
import com.app.entity.EmployeeEntity;
import com.app.exception.ResourceNotFoundException;
import com.app.repository.EmployeeRepository;
import com.app.service.EmployeeService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public EmployeeAttendanceResponseDTO getEmployeeWithAttendance(Long employeeId) {
        EmployeeEntity employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        return mapEmployeeToDTO(employee);
    }

    @Transactional
    public EmployeeAttendanceResponseDTO getEmployeeByEmailWithAttendance(String email) {
        EmployeeEntity employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with email: " + email));

        return mapEmployeeToDTO(employee);
    }
 

    @Override
    @Transactional
    public EmployeeEntity authenticateEmployee(String email, String rawPassword) {
        EmployeeEntity employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with email: " + email));

        if (!passwordEncoder.matches(rawPassword, employee.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        return employee;
    }

    private EmployeeAttendanceResponseDTO mapEmployeeToDTO(EmployeeEntity employee) {

        List<AttendanceResponseDTO> attendanceList = employee.getAttendanceList().stream()
                .map(a -> AttendanceResponseDTO.builder()
                        .attendanceId(a.getAttendanceId())
                        .employeeId(employee.getEmployeeId())
                        .attendanceDate(a.getAttendanceDate())
                        .actualCheckInTime(a.getActualCheckInTime())
                        .actualCheckOutTime(a.getActualCheckOutTime())
                        .status(a.getStatus())
                        .companyStartTime(CompanyConstants.START_TIME)
                        .companyEndTime(CompanyConstants.END_TIME)
                        .build())
                .toList();

        return EmployeeAttendanceResponseDTO.builder()
                .employeeId(employee.getEmployeeId())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .role(employee.getRole())
                .attendanceList(attendanceList)
                .build();
    }
}