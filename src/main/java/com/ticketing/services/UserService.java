package com.ticketing.services;

import com.ticketing.models.User;
import com.ticketing.models.Role;
import com.ticketing.repositories.UserRepository;
import com.ticketing.dto.RegisterRequest;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public User register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setFullName(req.getFullName());
        Set<Role> roles = new HashSet<>();
        if (req.getRole() != null) {
            switch (req.getRole().toUpperCase()) {
                case "ADMIN": roles.add(Role.ROLE_ADMIN); break;
                case "SUPPORT": roles.add(Role.ROLE_SUPPORT); break;
                default: roles.add(Role.ROLE_USER);
            }
        } else {
            roles.add(Role.ROLE_USER);
        }
        u.setRoles(roles);
        return userRepository.save(u);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
