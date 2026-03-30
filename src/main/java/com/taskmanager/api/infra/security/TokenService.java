package com.taskmanager.api.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.taskmanager.api.domain.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class TokenService {

    // Puxa aquela senha secreta que colocamos no application.properties
    @Value("${api.security.token.secret}")
    private String secret;

    // Método que CRIA o crachá quando o usuário faz login
    public String generateToken(User user) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret); // O algoritmo de criptografia
            return JWT.create()
                    .withIssuer("taskmanager-api") // Quem está emitindo o token
                    .withSubject(user.getUsername()) // Quem é o dono do token (o username/matrícula)
                    .withExpiresAt(genExpirationDate()) // Quando o crachá perde a validade
                    .sign(algorithm); // Assina com a nossa senha secreta
        } catch (JWTCreationException exception) {
            throw new RuntimeException("Erro ao gerar o token JWT", exception);
        }
    }

    // Método que LÊ e VALIDA o crachá nas requisições do dia a dia
    public String validateToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.require(algorithm)
                    .withIssuer("taskmanager-api")
                    .build()
                    .verify(token) // Verifica se o token é válido e não expirou
                    .getSubject(); // Devolve o username de dentro do token
        } catch (JWTVerificationException exception) {
            // Se o token for falso, expirado ou inválido, devolve vazio e barra o usuário
            return "";
        }
    }

    // Regra de negócio da segurança: o token dura exatamente 2 horas
    private Instant genExpirationDate() {
        return LocalDateTime.now().plusHours(2).toInstant(ZoneOffset.of("-03:00"));
    }
}