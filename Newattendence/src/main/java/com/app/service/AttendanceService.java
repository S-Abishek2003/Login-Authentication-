package com.app.service;

import java.time.LocalDate;
import java.util.List;

import com.app.dto.AttendanceRequestDTO;
import com.app.dto.AttendanceResponseDTO;

public interface AttendanceService {

    // Existing employeeId-based methods
    AttendanceResponseDTO markAttendance(AttendanceRequestDTO request);

    AttendanceResponseDTO updateCheckOut(Long employeeId, LocalDate date, AttendanceRequestDTO request);

    List<AttendanceResponseDTO> getAttendanceByDate(LocalDate date);

    List<AttendanceResponseDTO> getAttendanceByEmployee(Long employeeId);

    AttendanceResponseDTO markAttendanceByEmail(String email, AttendanceRequestDTO request);

    AttendanceResponseDTO updateCheckOutByEmail(String email, LocalDate date, AttendanceRequestDTO request);

    List<AttendanceResponseDTO> getAttendanceByEmail(String email);
    
    AttendanceResponseDTO markAbsent(Long employeeId, LocalDate date);
}