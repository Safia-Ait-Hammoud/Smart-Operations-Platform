package com.example.smart_ops_platform.User_Management.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.User_Management.repository.UserRepository;
import com.example.smart_ops_platform.User_Management.service.facade.UserService;
import com.example.smart_ops_platform.auth.dto.RegisterRequest;
import com.example.smart_ops_platform.bean_enums.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository repository;
     @Autowired
    private PasswordEncoder passwordEncoder;
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    @Override
    public List<User> findAll() {
        return repository.findAll();
    }

    @Override
    public User findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public User save(User u) {
        if (u.getEmail() == null || u.getEmail().isEmpty())
            throw new IllegalArgumentException("Email is required");
        if (repository.findByEmail(u.getEmail()) != null)
            return null;
        return repository.save(u);
    }

    @Override
    public User update(User u) {
        if (repository.findById(u.getId()).orElse(null) == null)
            return null;
        return repository.save(u);
    }

    @Override
    @Transactional
    public int deleteById(Long id) {
        if (repository.findById(id).orElse(null) == null)
            return -1;
        repository.deleteById(id);
        return 1;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email);
    }
    @Override
    public User register(RegisterRequest request) {
         logger.info("📥 Register Request received:");
        logger.info("Email: {}", request.getEmail());
        logger.info("FirstName: {}", request.getFirstName());
        logger.info("LastName: {}", request.getLastName());
        logger.info("Password (raw): {}", request.getPassword());


        if (repository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
 
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setactive(true);
        user.setRole(Role.EMPLOYEE); 
        // Default role
        logger.info("🛠️ User BEFORE saving:");
    logger.info("{}", user);
        return repository.save(user);
       
    }

    
}
