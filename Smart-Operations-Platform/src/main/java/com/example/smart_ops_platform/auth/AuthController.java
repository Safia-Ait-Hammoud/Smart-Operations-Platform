package com.example.smart_ops_platform.auth;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.smart_ops_platform.auth.dto.JwtResponse;
import com.example.smart_ops_platform.auth.dto.LoginRequest;
import com.example.smart_ops_platform.auth.dto.RegisterRequest;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
public class AuthController {
 
    @Autowired
    private AuthService authService;
 
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            JwtResponse response = authService.authenticate(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }
 
 @PostMapping("/register")
public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
    System.out.println("\n=== CONTROLLER DEBUG ===");
    System.out.println("Email: " + request.getEmail());
    System.out.println("Password: " + request.getPassword());
    System.out.println("FirstName: " + request.getFirstName());
    System.out.println("LastName: " + request.getLastName());
    System.out.println("========================\n");
    
    try {
        JwtResponse response = authService.register(request);
        return ResponseEntity.ok(response);
    } catch (RuntimeException e) {
        return ResponseEntity.status(400).body(e.getMessage());
    }
}
 
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        authService.logout();
        return ResponseEntity.ok("Logged out successfully");
    }
 
    @GetMapping("/validate")
    public ResponseEntity<?> validateToken() {
        return ResponseEntity.ok("Token is valid");
    }
    @PostMapping("/test")
public ResponseEntity<?> test(@RequestBody Map<String, String> body) {
    System.out.println("\n=== MAP TEST ===");
    System.out.println("Received map: " + body);
    System.out.println("Email from map: " + body.get("email"));
    System.out.println("=================\n");
    return ResponseEntity.ok(body);
}
}
