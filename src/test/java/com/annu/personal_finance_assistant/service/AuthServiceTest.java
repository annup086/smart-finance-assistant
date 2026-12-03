
package com.annu.personal_finance_assistant.service;

import com.annu.personal_finance_assistant.dto.request.LoginRequest;
import com.annu.personal_finance_assistant.dto.request.RegisterRequest;
import com.annu.personal_finance_assistant.dto.response.LoginResponse;
import com.annu.personal_finance_assistant.dto.response.RegisterResponse;
import com.annu.personal_finance_assistant.entity.User;
import com.annu.personal_finance_assistant.exception.EmailAlreadyExistsException;
import com.annu.personal_finance_assistant.exception.InvalidCredentialsException;
import com.annu.personal_finance_assistant.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private static final String EMAIL = "test@example.com";
    private static final String PASSWORD = "TestPassword123";
    private static final String HASHED_PASSWORD = "hashed-password";

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setFullName("Test User");
        registerRequest.setEmail(EMAIL);
        registerRequest.setPassword(PASSWORD);

        loginRequest = new LoginRequest();
        loginRequest.setEmail(EMAIL);
        loginRequest.setPassword(PASSWORD);

        user = new User(
                "Test User",
                EMAIL,
                HASHED_PASSWORD
        );
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        when(userRepository.existsByEmail(EMAIL))
                .thenReturn(false);

        when(passwordEncoder.encode(PASSWORD))
                .thenReturn(HASHED_PASSWORD);

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        RegisterResponse response =
                authService.register(registerRequest);

        assertEquals(EMAIL, response.getEmail());
        assertEquals("Test User", response.getFullName());
        assertEquals("User registered successfully",
                response.getMessage());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldRejectDuplicateEmail() {
        when(userRepository.existsByEmail(EMAIL))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.register(registerRequest)
        );

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void shouldEncodePasswordBeforeSavingUser() {
        when(userRepository.existsByEmail(EMAIL))
                .thenReturn(false);

        when(passwordEncoder.encode(PASSWORD))
                .thenReturn(HASHED_PASSWORD);

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        authService.register(registerRequest);

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        User capturedUser = userCaptor.getValue();

        assertEquals(HASHED_PASSWORD,
                capturedUser.getPassword());

        assertNotEquals(PASSWORD,
                capturedUser.getPassword());

        verify(passwordEncoder).encode(PASSWORD);
    }

    @Test
    void shouldLoginAndGenerateToken() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                PASSWORD, HASHED_PASSWORD))
                .thenReturn(true);

        when(jwtService.generateToken(EMAIL))
                .thenReturn("mock-jwt-token");

        LoginResponse response =
                authService.login(loginRequest);

        assertEquals(EMAIL, response.getEmail());
        assertEquals("mock-jwt-token",
                response.getAccessToken());

        assertEquals("Login successful",
                response.getMessage());

        verify(jwtService).generateToken(EMAIL);
    }

    @Test
    void shouldRejectIncorrectPassword() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                PASSWORD, HASHED_PASSWORD))
                .thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(loginRequest)
        );

        verifyNoInteractions(jwtService);
    }

    @Test
    void shouldRejectUnknownUser() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(loginRequest)
        );

        verifyNoInteractions(passwordEncoder, jwtService);
    }
}
