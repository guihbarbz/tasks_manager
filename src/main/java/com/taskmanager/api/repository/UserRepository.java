package com.taskmanager.api.repository;

import com.taskmanager.api.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    // O Spring Security exige que o retorno seja UserDetails na hora do login
    UserDetails findByUsername(String username);
}