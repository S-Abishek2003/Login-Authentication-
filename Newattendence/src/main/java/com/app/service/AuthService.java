package com.app.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.app.dto.EmployeeRequestDTO;
import com.app.dto.LoginRequestDTO;
import com.app.dto.LoginResponseDTO;
import com.app.entity.EmployeeEntity;
import com.app.repository.EmployeeRepository;
import com.app.security.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

 
    public LoginResponseDTO login(LoginRequestDTO dto) {

        EmployeeEntity emp = employeeRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(dto.getPassword(), emp.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

       
        String token = jwtUtil.generateToken(emp.getEmail(), emp.getRole());

        return new LoginResponseDTO(token);
    }

    // ---------------- REGISTER ----------------
    public void register(EmployeeRequestDTO dto) {

        if (employeeRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        EmployeeEntity emp = EmployeeEntity.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(dto.getRole())
                .build();

        employeeRepository.save(emp);
    }
}