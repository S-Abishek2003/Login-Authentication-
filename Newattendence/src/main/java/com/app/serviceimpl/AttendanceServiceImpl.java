package com.app.serviceimpl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.app.dto.AttendanceRequestDTO;
import com.app.dto.AttendanceResponseDTO;
import com.app.dto.CompanyConstants;
import com.app.entity.AttendanceEntity;
import com.app.entity.EmployeeEntity;
import com.app.exception.ResourceNotFoundException;
import com.app.repository.AttendanceRepository;
import com.app.repository.EmployeeRepository;
import com.app.service.AttendanceService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    public AttendanceResponseDTO markAttendance(AttendanceRequestDTO request) {
        EmployeeEntity employee = getEmployeeById(request.getEmployeeId());

        LocalDate date = request.getAttendanceDate() != null ? request.getAttendanceDate() : LocalDate.now();

        
        attendanceRepository.findByEmployeeEmployeeIdAndAttendanceDate(employee.getEmployeeId(), date)
                .ifPresent(a -> {
                    throw new RuntimeException(
                            "Attendance already marked for employeeId " + employee.getEmployeeId() + " on " + date
                    );
                });

        AttendanceEntity attendance = AttendanceEntity.builder()
                .attendanceDate(date)
                .actualCheckInTime(request.getActualCheckInTime())
                .actualCheckOutTime(request.getActualCheckOutTime())
                .status(request.getStatus() != null ? request.getStatus() : "PRESENT")
                .companyStartTime(CompanyConstants.START_TIME)
                .companyEndTime(CompanyConstants.END_TIME)
                .employee(employee)
                .build();

        AttendanceEntity saved = attendanceRepository.save(attendance);
        return mapToResponse(saved);
    }

    @Override
    public AttendanceResponseDTO updateCheckOut(Long employeeId, LocalDate date, AttendanceRequestDTO request) {
        AttendanceEntity attendance = attendanceRepository
                .findByEmployeeEmployeeIdAndAttendanceDate(employeeId, date)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attendance not found for employeeId " + employeeId + " on " + date
                ));

        attendance.setActualCheckOutTime(request.getActualCheckOutTime());
        if (request.getStatus() != null) {
            attendance.setStatus(request.getStatus());
        }

        AttendanceEntity updated = attendanceRepository.save(attendance);
        return mapToResponse(updated);
    }

    @Override
    public List<AttendanceResponseDTO> getAttendanceByDate(LocalDate date) {
        List<AttendanceEntity> list = attendanceRepository.findByAttendanceDate(date);
        return list.stream().map(this::mapToResponse).toList();
    }

    @Override
    public List<AttendanceResponseDTO> getAttendanceByEmployee(Long employeeId) {
        getEmployeeById(employeeId); 

        List<AttendanceEntity> list = attendanceRepository.findByEmployeeEmployeeId(employeeId);
        return list.stream().map(this::mapToResponse).toList();
    }


    @Override
    public AttendanceResponseDTO markAttendanceByEmail(String email, AttendanceRequestDTO request) {
        EmployeeEntity employee = getEmployeeByEmail(email);
        request.setEmployeeId(employee.getEmployeeId());
        return markAttendance(request); 
    }

    @Override
    public AttendanceResponseDTO updateCheckOutByEmail(String email, LocalDate date, AttendanceRequestDTO request) {
        EmployeeEntity employee = getEmployeeByEmail(email);
        return updateCheckOut(employee.getEmployeeId(), date, request); // reuse employeeId-based logic
    }

    @Override
    public List<AttendanceResponseDTO> getAttendanceByEmail(String email) {
        EmployeeEntity employee = getEmployeeByEmail(email);
        return getAttendanceByEmployee(employee.getEmployeeId());
    }


    private EmployeeEntity getEmployeeById(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
    }

    private EmployeeEntity getEmployeeByEmail(String email) {
        return employeeRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with email: " + email));
    }

    private AttendanceResponseDTO mapToResponse(AttendanceEntity entity) {
        return AttendanceResponseDTO.builder()
                .attendanceId(entity.getAttendanceId())
                .employeeId(entity.getEmployee().getEmployeeId())
                .attendanceDate(entity.getAttendanceDate())
                .actualCheckInTime(entity.getActualCheckInTime())
                .actualCheckOutTime(entity.getActualCheckOutTime())
                .status(entity.getStatus())
                .companyStartTime(CompanyConstants.START_TIME)
                .companyEndTime(CompanyConstants.END_TIME)
                .build();
    }
    @Override
    public AttendanceResponseDTO markAbsent(Long employeeId, LocalDate date) {

        EmployeeEntity employee = getEmployeeById(employeeId);

        attendanceRepository
                .findByEmployeeEmployeeIdAndAttendanceDate(employeeId, date)
                .ifPresent(a -> {
                    throw new RuntimeException(
                            "Attendance already exists for employeeId "
                                    + employeeId + " on " + date);
                });

        AttendanceEntity attendance = AttendanceEntity.builder()
                .attendanceDate(date)
                .status("ABSENT")
                .actualCheckInTime(null)
                .actualCheckOutTime(null)
                .companyStartTime(CompanyConstants.START_TIME)
                .companyEndTime(CompanyConstants.END_TIME)
                .employee(employee)
                .build();

        AttendanceEntity saved = attendanceRepository.save(attendance);

        return mapToResponse(saved);
    }
}