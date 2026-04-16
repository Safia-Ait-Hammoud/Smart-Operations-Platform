package com.example.smart_ops_platform.User_Management.service.facade;

import com.example.smart_ops_platform.User_Management.bean.User;
import java.util.List;

public interface UserService {
    List<User> findAll();

    User findById(Long id);

    User save(User u);

    User update(User u);

    int deleteById(Long id);

    User findByEmail(String email);
}
