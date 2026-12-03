package com.ngo.ngo_management.user.service;

import com.ngo.ngo_management.common.exception.ResourceNotFoundException;
import com.ngo.ngo_management.common.exception.UnauthorizedException;
import com.ngo.ngo_management.user.dto.AuthResponse;
import com.ngo.ngo_management.user.dto.LoginRequest;
import com.ngo.ngo_management.user.dto.RegisterRequest;
import com.ngo.ngo_management.user.entity.Role;
import com.ngo.ngo_management.user.entity.User;
import com.ngo.ngo_management.user.repository.UserRepository;
import com.ngo.ngo_management.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already in use");
        }

        Role role = request.getRole() != null ? request.getRole() : Role.USER;

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .build();

        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        return new AuthResponse(token, user.getRole().name(), user.getFullName());
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid password");
        }

        if (!user.isEnabled()) {
           throw new UnauthorizedException("Your account has been disabled");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        return new AuthResponse(token, user.getRole().name(), user.getFullName());
    }
}
