package com.example.training.controller;


import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.training.entity.User;
import com.example.training.repository.UserRepository;
import com.example.training.security.JwtService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;  // Autowire the PasswordEncoder

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        try {
        	System.out.println("Inisde login");
        	/*authenticationManager (usually injected via Spring Security) checks if these credentials are valid.

        	If valid, it returns an Authentication object — if not, it throws an exception.*/
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.get("username"),
                            request.get("password")));
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid username or password");
        }

        User user = userRepository.findByUsername(request.get("username"))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(Map.of("token", token));
    }
 // Create User endpoint
    @PostMapping("/create")
    public ResponseEntity<?> createUser(@RequestBody Map<String, String> request) {
        // Extract username and raw password from the request
        String username = request.get("username");
        String rawPassword = request.get("password");

        // Check if the user already exists
        if (userRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        // Encode the password
        String encodedPassword = passwordEncoder.encode(rawPassword);

        // Create a new user object
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(encodedPassword);

        // Save the user to the database
        userRepository.save(newUser);

        return ResponseEntity.ok("User created successfully");
    }

    
 // ✅ List All Users endpoint
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }
}
