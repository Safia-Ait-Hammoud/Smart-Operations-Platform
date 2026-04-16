package com.example.smart_ops_platform.User_Management.repository;

import com.example.smart_ops_platform.User_Management.bean.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);
}
