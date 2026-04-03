package com.zorvyn.iam_service.service;

import com.zorvyn.iam_service.entity.User;
import com.zorvyn.iam_service.repository.UserRepository;
import com.zorvyn.iam_service.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public String register(String email, String password, com.zorvyn.iam_service.entity.Role role) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already registered");
        }
        User user = User.builder().email(email).password(passwordEncoder.encode(password))
                .role(role != null ? role : com.zorvyn.iam_service.entity.Role.VIEWER).build();
        userRepository.save(user);
        return jwtUtil.generateToken(user);
    }

    public String login(String email, String password) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Invalid credentials"));
        if (!passwordEncoder.matches(password, user.getPassword())) throw new RuntimeException("Invalid credentials");
        if (!user.isActive()) throw new RuntimeException("Account is inactive.");
        return jwtUtil.generateToken(user);
    }

    @Transactional
    public void updateStatus(UUID userId, boolean isActive) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(isActive);
        userRepository.save(user);
    }
}