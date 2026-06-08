package com.example.smart_ops_platform.auth;

import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.User_Management.service.facade.UserService;
import com.example.smart_ops_platform.auth.dto.JwtResponse;
import com.example.smart_ops_platform.auth.dto.LoginRequest;
import com.example.smart_ops_platform.auth.dto.RegisterRequest;
import com.example.smart_ops_platform.security.JwtUtil;
 
@Service
public class AuthService {
 
    @Autowired
    private AuthenticationManager authenticationManager;
 
    @Autowired
    private JwtUtil jwtUtil;
 
    @Autowired
    private UserService userService;
 
    public JwtResponse authenticate(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
 
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtil.generateToken(userDetails);
 
        User user = userService.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
 
        JwtResponse response = new JwtResponse();
        response.setToken(token);
        response.setType("Bearer");
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole().toString());
 
        return response;
    }
 
    public JwtResponse register(RegisterRequest request) {
        User user = userService.register(request);
        String token = jwtUtil.generateToken(user);
 
        JwtResponse response = new JwtResponse();
        response.setToken(token);
        response.setType("Bearer");
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole().toString());
        Logger logger = org.apache.logging.log4j.LogManager.getLogger(AuthService.class);
        logger.info("New user registered: " + user.getEmail());
        logger.debug("User details: " + user.toString());
        logger.debug("Generated JWT token: " + token);
        return response;
    }
 
    public void logout() {
        SecurityContextHolder.clearContext();
    }
}