package com.example.smart_ops_platform.User_Management.service.facade;

import java.util.List;
import java.util.Optional;

import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.auth.dto.RegisterRequest;

public interface UserService {
    List<User> findAll();

    User findById(Long id);

    User save(User u);

    User update(User u);

    int deleteById(Long id);

    Optional<User> findByEmail(String email);

    User register(RegisterRequest request);
}
