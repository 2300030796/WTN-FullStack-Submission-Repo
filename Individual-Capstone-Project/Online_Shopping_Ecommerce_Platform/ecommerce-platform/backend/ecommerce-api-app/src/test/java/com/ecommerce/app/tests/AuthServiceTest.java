package com.ecommerce.app.tests;

import com.ecommerce.auth.dto.AuthDtos.*;
import com.ecommerce.auth.repository.AddressRepository;
import com.ecommerce.auth.repository.RoleRepository;
import com.ecommerce.auth.repository.UserRepository;
import com.ecommerce.auth.service.AuthService;
import com.ecommerce.common.entity.Role;
import com.ecommerce.common.entity.User;
import com.ecommerce.common.enums.RoleName;
import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.UnauthorizedException;
import com.ecommerce.common.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private AddressRepository addressRepository;

    private PasswordEncoder passwordEncoder;
    private JwtTokenProvider jwtTokenProvider;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtTokenProvider = new JwtTokenProvider(
                "NovaKartUnitTestJwtSecretKeyThatIsLongEnoughForHS256Algorithm!", 3600000);
        authService = new AuthService(userRepository, roleRepository, addressRepository,
                passwordEncoder, jwtTokenProvider);
    }

    @Test
    void registerCustomer_Success_ReturnsJwtToken() {
        when(userRepository.existsByEmailIgnoreCase("john@test.com")).thenReturn(false);
        Role role = new Role(RoleName.ROLE_CUSTOMER, "Customer");
        role.setId(1L);
        when(roleRepository.findByName(RoleName.ROLE_CUSTOMER)).thenReturn(Optional.of(role));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        AuthResponse res = authService.register(new RegisterRequest(
                "John Doe", "john@test.com", "9876543210", "secret123"));

        assertNotNull(res.token());
        assertTrue(jwtTokenProvider.validateToken(res.token()));
        assertEquals("john@test.com", res.user().email());
        assertEquals("ROLE_CUSTOMER", res.user().role());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void registerCustomer_DuplicateEmail_ThrowsConflict() {
        when(userRepository.existsByEmailIgnoreCase("john@test.com")).thenReturn(true);
        assertThrows(ConflictException.class, () -> authService.register(
                new RegisterRequest("John Doe", "john@test.com", "9876543210", "secret123")));
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_ValidCredentials_ReturnsToken() {
        Role role = new Role(RoleName.ROLE_CUSTOMER, "Customer");
        User user = new User();
        user.setId(11L);
        user.setFullName("Priya");
        user.setEmail("priya@test.com");
        user.setPhone("9876543210");
        user.setPasswordHash(passwordEncoder.encode("pass1234"));
        user.setRole(role);
        user.setEnabled(true);

        when(userRepository.findByEmailIgnoreCase("priya@test.com")).thenReturn(Optional.of(user));

        AuthResponse res = authService.login(new LoginRequest("priya@test.com", "pass1234"));
        assertNotNull(res.token());
        assertEquals("Priya", res.user().fullName());
    }

    @Test
    void login_InvalidPassword_ThrowsUnauthorized() {
        Role role = new Role(RoleName.ROLE_CUSTOMER, "Customer");
        User user = new User();
        user.setEmail("priya@test.com");
        user.setPasswordHash(passwordEncoder.encode("correct"));
        user.setRole(role);
        user.setEnabled(true);

        when(userRepository.findByEmailIgnoreCase("priya@test.com")).thenReturn(Optional.of(user));

        assertThrows(UnauthorizedException.class,
                () -> authService.login(new LoginRequest("priya@test.com", "wrong")));
    }
}
