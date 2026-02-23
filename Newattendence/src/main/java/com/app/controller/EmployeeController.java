package com.app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.dto.AttendanceResponseDTO;
import com.app.dto.EmployeeAttendanceResponseDTO;
import com.app.service.AttendanceService;
import com.app.service.EmployeeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    
    private final AttendanceService attendanceService;

    @GetMapping("/{employeeId}/attendance")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')") 
    public ResponseEntity<List<AttendanceResponseDTO>> getAttendanceByEmployeeId(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(attendanceService.getAttendanceByEmployee(employeeId));
    }

    @GetMapping("/me")
    public ResponseEntity<EmployeeAttendanceResponseDTO> getMyProfile() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        String email = auth.getName();

        return ResponseEntity.ok(
                employeeService.getEmployeeByEmailWithAttendance(email)
        );
    }
}