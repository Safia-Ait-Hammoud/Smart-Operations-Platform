package com.example.smart_ops_platform.User_Management.service.facade;

import com.example.smart_ops_platform.User_Management.bean.user;
import java.util.List;

public interface UserService {
    List<user> findAll();

    user findById(Long id);

    user save(user u);

    user update(user u);

    int deleteById(Long id);

    user findByEmail(String email);
}
