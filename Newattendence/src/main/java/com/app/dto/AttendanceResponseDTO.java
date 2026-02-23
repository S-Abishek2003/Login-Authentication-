package com.app.dto;


import java.time.LocalDate;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceResponseDTO {

    private Long attendanceId;

    private Long employeeId;

    private LocalDate attendanceDate;
    
    private LocalTime companyStartTime;
    
    private LocalTime companyEndTime;

    private LocalTime actualCheckInTime;

    private LocalTime actualCheckOutTime;

    private String status;
}
