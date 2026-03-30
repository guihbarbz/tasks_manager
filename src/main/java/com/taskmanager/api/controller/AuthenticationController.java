package com.taskmanager.api.controller;

import com.taskmanager.api.domain.User;
import com.taskmanager.api.dto.AuthenticationDTO;
import com.taskmanager.api.dto.LoginResponseDTO;
import com.taskmanager.api.infra.security.TokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody @Valid AuthenticationDTO data) {

        // Empacota o usuário e senha que vieram da internet
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.username(), data.password());

        // O Spring Security vai até o banco, criptografa a senha digitada e compara. Se bater, ele autentica.
        var auth = this.authenticationManager.authenticate(usernamePassword);

        // Pega o usuário autenticado e manda fabricar o token
        var token = tokenService.generateToken((User) auth.getPrincipal());

        return ResponseEntity.ok(new LoginResponseDTO(token));
    }
}