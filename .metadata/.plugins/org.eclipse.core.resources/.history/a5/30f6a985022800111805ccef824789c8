package com.founderlink.auth;

import com.founderlink.auth.dto.AuthResponse;
import com.founderlink.auth.dto.LoginRequest;
import com.founderlink.auth.dto.RegisterRequest;
import com.founderlink.auth.entity.Role;
import com.founderlink.auth.entity.User;
import com.founderlink.auth.exception.DuplicateResourceException;
import com.founderlink.auth.exception.InvalidInputException;
import com.founderlink.auth.exception.ResourceNotFoundException;
import com.founderlink.auth.repository.RoleRepository;
import com.founderlink.auth.repository.UserRepository;
import com.founderlink.auth.security.JwtUtil;
import com.founderlink.auth.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;
    private Role role;

    @BeforeEach
    public void setUp() {
        // Setup register request
        registerRequest = new RegisterRequest();
        registerRequest.setName("John Founder");
        registerRequest.setEmail("john@example.com");
        registerRequest.setPassword("secret123");
        registerRequest.setRole("ROLE_FOUNDER");

        // Setup login request
        loginRequest = new LoginRequest();
        loginRequest.setEmail("john@example.com");
        loginRequest.setPassword("secret123");

        // Setup role
        role = new Role();
        role.setId(1L);
        role.setName("ROLE_FOUNDER");

        // Setup user
        user = new User();
        user.setId(1L);
        user.setName("John Founder");
        user.setEmail("john@example.com");
        user.setPassword("encodedPassword");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
    }

    // ─── REGISTER TESTS ───

    @Test
    public void testRegister_Success() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(roleRepository.findByName(anyString())).thenReturn(Optional.of(role));
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtUtil.generateToken(anyString(), anyString())).thenReturn("mockToken");

        // Act
        AuthResponse response = authService.register(registerRequest);

        // Assert
        assertNotNull(response);
        assertEquals("mockToken", response.getToken());
        assertEquals("john@example.com", response.getEmail());
        assertEquals("ROLE_FOUNDER", response.getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    public void testRegister_DuplicateEmail() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> {
            authService.register(registerRequest);
        });
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    public void testRegister_EmptyName() {
        // Arrange
        registerRequest.setName("");

        // Act & Assert
        assertThrows(InvalidInputException.class, () -> {
            authService.register(registerRequest);
        });
    }

    @Test
    public void testRegister_EmptyEmail() {
        // Arrange
        registerRequest.setEmail("");

        // Act & Assert
        assertThrows(InvalidInputException.class, () -> {
            authService.register(registerRequest);
        });
    }

    @Test
    public void testRegister_ShortPassword() {
        // Arrange
        registerRequest.setPassword("123");

        // Act & Assert
        assertThrows(InvalidInputException.class, () -> {
            authService.register(registerRequest);
        });
    }

    // ─── LOGIN TESTS ───

    @Test
    public void testLogin_Success() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtUtil.generateToken(anyString(), anyString())).thenReturn("mockToken");

        // Act
        AuthResponse response = authService.login(loginRequest);

        // Assert
        assertNotNull(response);
        assertEquals("mockToken", response.getToken());
        assertEquals("john@example.com", response.getEmail());
    }

    @Test
    public void testLogin_UserNotFound() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            authService.login(loginRequest);
        });
    }

    @Test
    public void testLogin_WrongPassword() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        // Act & Assert
        assertThrows(InvalidInputException.class, () -> {
            authService.login(loginRequest);
        });
    }

    @Test
    public void testLogin_EmptyEmail() {
        // Arrange
        loginRequest.setEmail("");

        // Act & Assert
        assertThrows(InvalidInputException.class, () -> {
            authService.login(loginRequest);
        });
    }

    @Test
    public void testLogin_EmptyPassword() {
        // Arrange
        loginRequest.setPassword("");

        // Act & Assert
        assertThrows(InvalidInputException.class, () -> {
            authService.login(loginRequest);
        });
    }
}