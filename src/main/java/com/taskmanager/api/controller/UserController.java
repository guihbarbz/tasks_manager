package com.taskmanager.api.controller;

import com.taskmanager.api.domain.User;
import com.taskmanager.api.dto.UserRegistrationDTO;
import com.taskmanager.api.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserRepository repository;

    // INJEÇÃO DA NOSSA NOVA FERRAMENTA DE CRIPTOGRAFIA
    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping
    @Transactional
    public ResponseEntity<Void> registerUser(@RequestBody @Valid UserRegistrationDTO data) {

        User newUser = new User();
        newUser.setName(data.name());
        newUser.setUsername(data.username());
        newUser.setRole(data.role());

        // CRIPTOGRAFANDO A SENHA ANTES DE SALVAR
        String encryptedPassword = passwordEncoder.encode(data.password());
        newUser.setPassword(encryptedPassword);

        repository.save(newUser);

        return ResponseEntity.ok().build();
    }
}