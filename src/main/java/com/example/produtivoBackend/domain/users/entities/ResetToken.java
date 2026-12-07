package com.example.produtivoBackend.domain.users.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;
@Entity
@Table(name = "reset_token")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResetToken {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID token;
    @JoinColumn(name = "user_id", nullable = false)
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    private Users user;
    private String hashConfirmationCode;
    private Instant expiredAt;
    private boolean isVerified;

    public ResetToken(Users user, String confirmationCode, Instant expiredAt, boolean isVerified) {
        this.user = user;
        this.hashConfirmationCode = confirmationCode;
        this.expiredAt = expiredAt;
        this.isVerified = isVerified;
    }


}
