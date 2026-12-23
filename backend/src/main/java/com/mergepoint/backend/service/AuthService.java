package com.mergepoint.backend.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mergepoint.backend.dto.auth.*;
import com.mergepoint.backend.entity.User;
import com.mergepoint.backend.exception.BadRequestException;
import com.mergepoint.backend.exception.ConflictException;
import com.mergepoint.backend.mapper.UserMapper;
import com.mergepoint.backend.repository.UserRepository;
import com.mergepoint.backend.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            UserMapper userMapper,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    private void validatePasswordLength(String password) {

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadRequestException(
                "Password must not exceed 72 bytes"
            );
        }
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {

        String email = request.getEmail().trim()
                .toLowerCase(Locale.ROOT);

        String name = request.getName().trim();

        validatePasswordLength(request.getPassword());

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException(
                "EMAIL_ALREADY_EXISTS",
                "Email already exists"
            );
        }

        String passwordHash =
                passwordEncoder.encode(request.getPassword());

        User user = new User(name, email, passwordHash);

        User savedUser = userRepository.saveAndFlush(user);

        return userMapper.toResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String email = request.getEmail().trim()
                .toLowerCase(Locale.ROOT);

        validatePasswordLength(request.getPassword());

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                email,
                request.getPassword()
            )
        );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new BadCredentialsException("Invalid credentials")
                );

        String token = jwtService.generateToken(user);

        return new AuthResponse(
            token,
            "Bearer",
            userMapper.toResponse(user)
        );
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new BadCredentialsException("Authentication failed")
                );

        return userMapper.toResponse(user);
    }
}