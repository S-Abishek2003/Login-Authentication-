package com.app.dto;

import java.util.List;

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
public class EmployeeAttendanceResponseDTO {

    private Long employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private String role;

    private List<AttendanceResponseDTO> attendanceList;
}
