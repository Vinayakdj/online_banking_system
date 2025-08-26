package com.example.banking_sys.service;

import com.example.banking_sys.dto.*;
import com.example.banking_sys.entity.User;
import com.example.banking_sys.exception.BadRequestException;
import com.example.banking_sys.repository.UserRepository;
import com.example.banking_sys.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Value("${app.admin.secret.key:SUPER_SECRET_ADMIN_KEY_2024}")
    private String adminSecretKey;

    @Transactional
    public String registerUser(RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new BadRequestException("Username is already taken!");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole(User.Role.ROLE_USER);

        userRepository.save(user);

        return "User registered successfully!";
    }

    @Transactional
    public String registerAdmin(AdminRegisterRequest registerRequest) {
        // Verify admin secret key
        if (!adminSecretKey.equals(registerRequest.getAdminSecretKey())) {
            throw new BadRequestException("Invalid admin secret key!");
        }

        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new BadRequestException("Username is already taken!");
        }

        User admin = new User();
        admin.setUsername(registerRequest.getUsername());
        admin.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        admin.setRole(User.Role.ROLE_ADMIN);

        userRepository.save(admin);

        return "Admin registered successfully!";
    }

    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new BadRequestException("User not found"));

        return new JwtResponse(jwt, user.getUsername(), user.getRole().name());
    }
}