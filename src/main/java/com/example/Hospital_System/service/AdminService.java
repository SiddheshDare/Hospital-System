package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.UserResponseDto;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.UserRepository;
import com.example.Hospital_System.mapper.UserMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {
    private final UserRepository userRepository;

    public List<UserResponseDto> getAllUsers(){
        log.info("Fetching all users...");
        return userRepository.findAll()
                .stream()
                .map(UserMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    public UserResponseDto getUserById(long id) {
        log.info("Fetching user by id: " + id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id : " + id));
        return UserMapper.toResponseDto(user);
    }

    @Transactional
    public void deleteUserById(long id) {
        if (!userRepository.existsById(id)) {
            log.warn("Attempt to delete user with id {} but not found", id);
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
        log.info("User with id {} deleted successfully", id);
    }
}
