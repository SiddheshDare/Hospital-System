package com.example.Hospital_System.service;

import com.example.Hospital_System.dto.UserRegistrationDto;
import com.example.Hospital_System.dto.UserResponseDto;
import com.example.Hospital_System.dto.response.AuthResponseDto;
import com.example.Hospital_System.dto.request.LoginDto;
import com.example.Hospital_System.exception.EmailAlreadyExistsException;
import com.example.Hospital_System.model.Role;
import com.example.Hospital_System.model.User;
import com.example.Hospital_System.repository.UserRepository;
import com.example.Hospital_System.security.JwtUtil;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil tokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Nested
    class Register {
        @Test
        void register_WithValidData_ReturnsUserResponseDto() {
            // Arrange
            UserRegistrationDto registrationDto = UserRegistrationDto.builder()
                    .email("test@example.com")
                    .password("password123")
                    .name("Test User")
                    .role(Role.PATIENT)
                    .build();

            User savedUser = User.builder()
                    .userId(1L)
                    .email(registrationDto.getEmail())
                    .password("encodedPassword")
                    .name(registrationDto.getName())
                    .role(registrationDto.getRole())
                    .build();

            when(userRepository.existsByEmail(registrationDto.getEmail())).thenReturn(false);
            when(passwordEncoder.encode(registrationDto.getPassword())).thenReturn("encodedPassword");
            when(userRepository.save(any(User.class))).thenReturn(savedUser);

            // Act
            UserResponseDto userResponseDto = authService.register(registrationDto);

            // Assert
            assertThat(userResponseDto).isNotNull();
            assertThat(userResponseDto.getId()).isEqualTo(savedUser.getUserId());
            assertThat(userResponseDto.getEmail()).isEqualTo(savedUser.getEmail());
            assertThat(userResponseDto.getName()).isEqualTo(savedUser.getName());
            assertThat(userResponseDto.getRole()).isEqualTo(savedUser.getRole());

            verify(userRepository).existsByEmail(registrationDto.getEmail());
            verify(passwordEncoder).encode(registrationDto.getPassword());
            verify(userRepository).save(any(User.class));
        }

        @Test
        void register_WithExistingEmail_ThrowsEmailAlreadyExistsException() {
            // Arrange
            UserRegistrationDto registrationDto = UserRegistrationDto.builder()
                    .email("existing@example.com")
                    .password("password123")
                    .build();

            when(userRepository.existsByEmail(registrationDto.getEmail())).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> authService.register(registrationDto))
                    .isInstanceOf(EmailAlreadyExistsException.class)
                    .hasMessage("Email already registered");

            verify(userRepository).existsByEmail(registrationDto.getEmail());
            verifyNoMoreInteractions(userRepository);
            verifyNoInteractions(passwordEncoder, authenticationManager, tokenProvider);
        }

        @Test
        void register_WhenAuthenticationFails_ThrowsAuthenticationException() {
            // Arrange
            UserRegistrationDto registrationDto = UserRegistrationDto.builder()
                    .email("test@example.com")
                    .password("password123")
                    .name("Test User")
                    .role(Role.PATIENT)
                    .build();

            User savedUser = User.builder()
                    .userId(1L)
                    .email(registrationDto.getEmail())
                    .password("encodedPassword")
                    .build();

            when(userRepository.existsByEmail(registrationDto.getEmail())).thenReturn(false);
            when(passwordEncoder.encode(registrationDto.getPassword())).thenReturn("encodedPassword");
            when(userRepository.save(any(User.class))).thenReturn(savedUser);
            when(authenticationManager.authenticate(any()))
                    .thenThrow(new BadCredentialsException("Authentication failed"));

            // Act & Assert
            assertThatThrownBy(() -> authService.register(registrationDto))
                    .isInstanceOf(BadCredentialsException.class)
                    .hasMessage("Authentication failed");
        }
    }

    @Nested
    class Login {
        @Test
        void login_WithValidCredentials_ReturnsAuthResponseDto() {
            // Arrange
            LoginDto loginDto = new LoginDto("test@example.com", "password123");
            User user = User.builder()
                    .userId(1L)
                    .email(loginDto.getEmail())
                    .password("encodedPassword")
                    .name("Test User")
                    .role(Role.PATIENT)
                    .build();

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    loginDto.getEmail(), loginDto.getPassword());

            when(authenticationManager.authenticate(any())).thenReturn(authentication);
            when(tokenProvider.generateToken(authentication)).thenReturn("test.jwt.token");
            when(userRepository.findByEmail(loginDto.getEmail())).thenReturn(Optional.of(user));

            // Act
            AuthResponseDto response = authService.login(loginDto);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getToken()).isEqualTo("test.jwt.token");

            verify(authenticationManager).authenticate(any());
            verify(tokenProvider).generateToken(authentication);
            verify(userRepository).findByEmail(loginDto.getEmail());
        }

        @Test
        void login_WithInvalidCredentials_ThrowsBadCredentialsException() {
            // Arrange
            LoginDto loginDto = new LoginDto("test@example.com", "wrongpassword");

            when(authenticationManager.authenticate(any()))
                    .thenThrow(new BadCredentialsException("Invalid credentials"));

            // Act & Assert
            assertThatThrownBy(() -> authService.login(loginDto))
                    .isInstanceOf(BadCredentialsException.class)
                    .hasMessage("Invalid credentials");

            verify(authenticationManager).authenticate(any());
            verifyNoInteractions(tokenProvider, userRepository);
        }

        @Test
        void login_WithNonexistentUser_ThrowsUsernameNotFoundException() {
            // Arrange
            LoginDto loginDto = new LoginDto("nonexistent@example.com", "password123");
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    loginDto.getEmail(), loginDto.getPassword());

            when(authenticationManager.authenticate(any())).thenReturn(authentication);
            when(userRepository.findByEmail(loginDto.getEmail())).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> authService.login(loginDto))
                    .isInstanceOf(UsernameNotFoundException.class)
                    .hasMessage("User not found");

            verify(authenticationManager).authenticate(any());
            verify(userRepository).findByEmail(loginDto.getEmail());
            verifyNoInteractions(tokenProvider);
        }
    }
}