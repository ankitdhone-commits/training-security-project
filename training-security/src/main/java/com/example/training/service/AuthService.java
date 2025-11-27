package com.example.training.service;

import java.util.Map;
import java.util.Optional;

import com.example.training.dto.*;
import com.example.training.entity.User;
import com.example.training.repository.UserRepository;
import com.example.training.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private JwtService jwtService;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private UserDetailsService userDetailsService;

    public LoginResponse login(LoginRequest req) {
        // authenticate (throws if invalid)
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(fro tUsername(), req.getPassword()));

        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtService.generateToken(user);

        UserDto u = mapToDto(user);
        return new LoginResponse(token, jwtService.extractClaim(token, Claims -> {
            // we won't expose raw claims here - we compute expiration separately
            return 0L;
        }), u, "Login successful");
    }

    public LoginResponse loginAndReturn(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        String token = jwtService.generateToken(user);
        return new LoginResponse(token, 3600L, mapToDto(user), "Refreshed token");
    }

    public UserDto createUser(CreateUserRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("username exists");
        }
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setFirstName(req.getFirstName());
        u.setLastName(req.getLastName());
        u.setEmail(req.getEmail());
        u.setRole("ROLE_USER");
        userRepository.save(u);
        return mapToDto(u);
    }

    private UserDto mapToDto(User u) {
        UserDto dto = new UserDto();
        dto.setId(u.getId());
        dto.setUsername(u.getUsername());
        dto.setEmail(u.getEmail());
        dto.setFirstName(u.getFirstName());
        dto.setLastName(u.getLastName());
        dto.setRole(u.getRole());
        return dto;
    }
}
