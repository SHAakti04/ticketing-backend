package com.ticketing.controllers;

import com.ticketing.dto.AuthRequest;
import com.ticketing.dto.AuthResponse;
import com.ticketing.dto.RegisterRequest;
import com.ticketing.models.User;
import com.ticketing.repositories.UserRepository;
import com.ticketing.services.UserService;
import com.ticketing.config.JwtUtil;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Set;
import java.util.stream.Collectors; // ✅ IMPORTANT FIX

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthController(
            UserService userService,
            JwtUtil jwtUtil,
            UserRepository userRepository,
            BCryptPasswordEncoder passwordEncoder
    ) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ================= REGISTER =================
    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest req) {

        User user = userService.register(req);

        String token = jwtUtil.generateToken(user.getUsername());

        Set<String> roles = user.getRoles()
                .stream()
                .map(r -> r.name().replace("ROLE_", ""))
                .collect(Collectors.toSet());

        return new AuthResponse(token, user.getUsername(), roles);
    }

    // ================= LOGIN =================
    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest req) {

        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getUsername());

        Set<String> roles = user.getRoles()
                .stream()
                .map(r -> r.name().replace("ROLE_", ""))
                .collect(Collectors.toSet());

        return new AuthResponse(token, user.getUsername(), roles);
    }
}
