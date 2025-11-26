package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.UserRegistrationDto;
import com.example.Hospital_System.dto.UserResponseDto;
import com.example.Hospital_System.dto.request.LoginDto;
import com.example.Hospital_System.dto.response.AuthResponseDto;
import com.example.Hospital_System.exception.EmailAlreadyExistsException;
import com.example.Hospital_System.mapper.UserMapper;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.UserRepository;
import com.example.Hospital_System.security.JwtUtil;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Transactional
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil tokenProvider;

    @Autowired
    private AuthenticationManager authenticationManager;

    public UserResponseDto register(UserRegistrationDto registrationDto) {
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new EmailAlreadyExistsException("Email already registered");
        }

        User user = User.builder()
                .name(registrationDto.getName())
                .email(registrationDto.getEmail())
                .password(passwordEncoder.encode(registrationDto.getPassword()))
                .role(registrationDto.getRole())
                .phone(registrationDto.getPhone())
                .address(registrationDto.getAddress())
                .gender(registrationDto.getGender())
                .dateOfBirth(registrationDto.getDateOfBirth())
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        registrationDto.getEmail(),
                        registrationDto.getPassword()
                )
        );

        return UserResponseDto.builder()
                .id(savedUser.getUserId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .phone(savedUser.getPhone())
                .address(savedUser.getAddress())
                .role(savedUser.getRole())
                .build();
    }

    public AuthResponseDto login(LoginDto loginDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDto.getEmail(),
                        loginDto.getPassword()
                )
        );

        // Check user existence first
        User user = userRepository.findByEmail(loginDto.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Only generate token after ensuring user exists
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);

        return AuthResponseDto.builder()
                .token(jwt)
                .message("Login successful")
                .build();
    }

}
