package com.app.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.app.entity.AttendanceEntity;

public interface AttendanceRepository extends JpaRepository<AttendanceEntity, Long> {

    Optional<AttendanceEntity> findByEmployeeEmployeeIdAndAttendanceDate(Long employeeId, LocalDate attendanceDate);

  
    List<AttendanceEntity> findByAttendanceDate(LocalDate attendanceDate);

   
    List<AttendanceEntity> findByEmployeeEmployeeId(Long employeeId);
}
