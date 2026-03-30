package com.taskmanager.api.domain;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Table(name = "users")
@Entity(name = "User")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class User implements UserDetails { // Implementamos a interface do Spring Security

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @Column(unique = true)
    private String username; // Alterado de email para username

    @Column(name = "password_hash")
    private String password;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // ==============================================================
    // MÉTODOS OBRIGATÓRIOS DO CONTRATO USERDETAILS (SPRING SECURITY)
    // ==============================================================

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Converte o nosso Enum de Cargo para o formato de Permissão que o Spring entende
        if (this.role == UserRole.BOSS) {
            return List.of(new SimpleGrantedAuthority("ROLE_BOSS"), new SimpleGrantedAuthority("ROLE_EMPLOYEE"));
        } else {
            return List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE"));
        }
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Conta não expira
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // Conta não bloqueia
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Senha não expira
    }

    @Override
    public boolean isEnabled() {
        return true; // Usuário está ativo
    }
}