package com.kirana_store;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import java.util.Map;
import java.util.Optional;
import java.util.HashMap;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final JwtUtil jwtUtil;

    @Value("${kirana.store.api.key}")
    private String masterApiKey;

    public AuthController(UserRepository userRepository, EmailService emailService, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        // 1. Handle Email Duplication
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Registration Failed");
            error.put("message", "Email '" + user.getEmail() + "' is already registered.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        // 2. Store password exactly as received (No Encoding)
        user.setPassword(user.getPassword());
        
        // 3. Set Master API Key from properties
        user.setApiKey(masterApiKey); 
        
        // 4. Save to Database
        userRepository.save(user);
        
        // 5. Trigger Multithreaded Email
        emailService.sendWelcomeEmail(user.getEmail(), user.getName());
        
        // 6. Generate JWT Token
        String token = jwtUtil.generateToken(user.getEmail());

        // 7. Proper Success Response
        Map<String, Object> success = new HashMap<>();
        success.put("message", "User Registered Successfully");
        success.put("token", token);
        success.put("apiKey", masterApiKey);
        
        return ResponseEntity.ok(success);
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        String email = loginRequest.get("email");
        String password = loginRequest.get("password");

        // 1. Check if user exists
        Optional<User> userOptional = userRepository.findByEmail(email);
        
        if (userOptional.isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "User not found with email: " + email);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        User user = userOptional.get();

        // 2. Verify Plain Text Password
        if (!user.getPassword().equals(password)) {
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "Invalid password. Please try again.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        // 3. Generate Token on Success
        String token = jwtUtil.generateToken(user.getEmail());

        Map<String, Object> success = new HashMap<>();
        success.put("status", "success");
        success.put("message", "Login successful");
        success.put("token", token);
        success.put("apiKey", masterApiKey); // Returning the API key from properties
        success.put("userName", user.getName());

        return ResponseEntity.ok(success);
    }
}