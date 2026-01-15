package com.ticketing.controllers;

import com.ticketing.models.User;
import com.ticketing.repositories.UserRepository;
import com.ticketing.services.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class UserController {
    private final UserRepository userRepository;
    private final UserService userService;
    public UserController(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    // Admin only (configured in SecurityConfig)
    @GetMapping("/users")
    public List<User> allUsers() {
        return userRepository.findAll();
    }

    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    @PutMapping("/users/{id}/role")
    public User changeRole(@PathVariable Long id, @RequestParam String role) {
        User u = userRepository.findById(id).orElseThrow();
        u.getRoles().clear();
        switch(role.toUpperCase()) {
            case "ADMIN": u.getRoles().add(com.ticketing.models.Role.ROLE_ADMIN); break;
            case "SUPPORT": u.getRoles().add(com.ticketing.models.Role.ROLE_SUPPORT); break;
            default: u.getRoles().add(com.ticketing.models.Role.ROLE_USER);
        }
        return userRepository.save(u);
    }
}
