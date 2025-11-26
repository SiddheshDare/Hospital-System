package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.UserResponseDto;
import com.example.Hospital_System.exception.ResourceNotFoundException;
import com.example.Hospital_System.model.Role;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminService adminService;


    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllUsers() {
        // arrange data
        User user1 = User.builder().
                userId(1L)
                .name("Israa")
                .email("israa@example.com")
                .role(Role.DOCTOR)
                .gender("female")
                .build();
        User user2 = User.builder().
                userId(2L)
                .name("Ahmed")
                .email("Ahmed@example.com")
                .role(Role.ADMIN)
                .gender("male")
                .build();
        when(userRepository.findAll()).thenReturn(Arrays.asList(user1,user2));

        //act
        List<UserResponseDto> users = adminService.getAllUsers();

        //assert
        assertEquals(2, users.size());
        assertEquals("Israa", users.get(0).getName());
        assertEquals("Ahmed", users.get(1).getName());
    }

    @Test
    void testDeleteUser_Success() {
        // Arrange
        Long userId = 1L;
        when(userRepository.existsById(userId)).thenReturn(true);

        // Act
        adminService.deleteUserById(userId);

        // Assert
        verify(userRepository, times(1)).deleteById(userId);
    }

    @Test
    void testDeleteUser_NotFound() {
        // Arrange
        Long userId = 99L;
        when(userRepository.existsById(userId)).thenReturn(false);

        // Act + Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> adminService.deleteUserById(userId));
        assertEquals("User not found with id: 99", exception.getMessage());
        verify(userRepository, never()).deleteById(userId);
    }

}