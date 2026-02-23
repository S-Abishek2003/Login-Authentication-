package com.app.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.app.dto.AttendanceRequestDTO;
import com.app.dto.AttendanceResponseDTO;
import com.app.service.AttendanceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping
    public ResponseEntity<AttendanceResponseDTO> markAttendance(
            @RequestBody AttendanceRequestDTO request) {

        String email = getLoggedInEmail();

        return ResponseEntity.ok(
                attendanceService.markAttendanceByEmail(email, request)
        );
    }

    @PutMapping("/checkout")
    public ResponseEntity<AttendanceResponseDTO> updateCheckout(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @RequestBody AttendanceRequestDTO request) {

        String email = getLoggedInEmail();

        return ResponseEntity.ok(
                attendanceService.updateCheckOutByEmail(email, date, request)
        );
    }


    @GetMapping("/my-attendance")
    public ResponseEntity<List<AttendanceResponseDTO>> getMyAttendance() {

        String email = getLoggedInEmail();

        return ResponseEntity.ok(
                attendanceService.getAttendanceByEmail(email)
        );
    }

    private String getLoggedInEmail() {
        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();
        return auth.getName();
    }
    
    @PutMapping("/employees/{employeeId}/absent")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<AttendanceResponseDTO> markAbsent(
            @PathVariable Long employeeId,
            @RequestParam String date) {

        LocalDate localDate = LocalDate.parse(date);

        return ResponseEntity.ok(
                attendanceService.markAbsent(employeeId, localDate)
        );
    }
}