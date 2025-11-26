package com.example.Hospital_System.mapper;

import com.example.Hospital_System.dto.UserResponseDto;
import com.example.Hospital_System.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    // Map Entity -> Response DTO
    public static UserResponseDto toResponseDto(User user) {
        return new UserResponseDto(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress(),
                user.getRole()
        );
    }
}
