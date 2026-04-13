package com.example.smart_ops_platform.User_Management.service.impl;

import com.example.smart_ops_platform.User_Management.bean.user;
import com.example.smart_ops_platform.User_Management.repository.UserRepository;
import com.example.smart_ops_platform.User_Management.service.facade.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository repository;

    @Override
    public List<user> findAll() {
        return repository.findAll();
    }

    @Override
    public user findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public user save(user u) {
        if (u.getEmail() == null || u.getEmail().isEmpty())
            throw new IllegalArgumentException("Email is required");
        if (repository.findByEmail(u.getEmail()) != null)
            return null;
        return repository.save(u);
    }

    @Override
    public user update(user u) {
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
    public user findByEmail(String email) {
        return repository.findByEmail(email);
    }
}
