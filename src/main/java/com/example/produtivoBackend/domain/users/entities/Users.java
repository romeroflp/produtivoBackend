package com.example.produtivoBackend.domain.users.entities;

import com.example.produtivoBackend.domain.users.DTOs.UserRequestDTO;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Table(name = "users")
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Users implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Email
    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private UserRoles userRole = UserRoles.USER;

    private LocalDateTime createdIn;

    @Setter(AccessLevel.NONE)
    @Column(name = "token_version", nullable = false, updatable = false)
    private int tokenVersion = 0;


    public Users(UserRequestDTO requestDTO){
        this.name = requestDTO.name();
        this.email = requestDTO.email();
        this.password = requestDTO.password();
        this.createdIn = LocalDateTime.now();
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if(this.userRole == UserRoles.ADMIN) return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("ROLE_USER"));
        return List.of(new SimpleGrantedAuthority("USER"));

    }

    @Override
    public String getUsername() {
        return email;
    }


}
