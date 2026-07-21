package com.profresumebuilder.service;

import com.profresumebuilder.dto.AuthDto;
import com.profresumebuilder.model.User;
import com.profresumebuilder.repository.UserRepository;
import com.profresumebuilder.security.JwtUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthService authService;

    @Test
    void demoAuthCreatesOrReusesDemoUser() {
        when(userRepository.findByEmail("demo@profresumebuilder.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtUtils.generateToken(anyString(), anyString())).thenReturn("token");

        AuthDto.AuthResponse response = authService.demoAuth();

        assertEquals("token", response.token());
        assertEquals("demo@profresumebuilder.com", response.email());
        verify(userRepository).save(any(User.class));
    }
}
