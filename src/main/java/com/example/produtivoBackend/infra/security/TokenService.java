package com.example.produtivoBackend.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.produtivoBackend.domain.exceptions.domainExceptions.ExpiredOrInvalidTokenException;
import com.example.produtivoBackend.domain.users.entities.Users;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Slf4j
@Service
public class TokenService {
    public static final String ACCESS = "access";
    public static final String REFRESH = "refresh";

    @Value("${api.security.token.secret}")
    protected String secretKey;
    @Value("${api.security.acess-token.minutes}")
    private long accessMinutes;
    @Value("${api.security.refresh-token.days}")
    private long refreshDays;

    public String generateAccessToken(Users user){
        try{
            Algorithm algorithm = Algorithm.HMAC256(secretKey);
            return JWT.create()
                    .withIssuer("produtivo-api")
                    .withSubject(user.getEmail())
                    .withClaim("type",ACCESS)
                    .withClaim("version", user.getTokenVersion())
                    .withExpiresAt(Instant.now().plus(accessMinutes, ChronoUnit.MINUTES))
                    .sign(algorithm);

        }catch (JWTCreationException e){
            throw new RuntimeException("Erro ao gerar token de autorização", e);
        }
    }

    public String generateRefreshToken(Users user){
        try{
            Algorithm algorithm = Algorithm.HMAC256(secretKey);
            return JWT.create()
                    .withIssuer("produtivo-api")
                    .withSubject(user.getEmail())
                    .withClaim("type", REFRESH)
                    .withClaim("version", user.getTokenVersion())
                    .withExpiresAt(Instant.now().plus(refreshDays, ChronoUnit.DAYS))
                    .sign(algorithm);
        }catch (JWTCreationException e){
            throw new RuntimeException("Erro ao gerar o token de autorização", e);
        }
    }

    public DecodedJWT verify(String token, String expectedType){
        try{
            return JWT.require(Algorithm.HMAC256(secretKey))
                    .withIssuer("produtivo-api")
                    .withClaim("type", expectedType)
                    .build()
                    .verify(token);
        }catch (JWTVerificationException e){
            log.warn("Token rejeitado: {}", e.getMessage());
            throw new ExpiredOrInvalidTokenException("Token invalido ou expirado.");
        }
    }

    public boolean matchesVersion(DecodedJWT jwt, Users user){
        return Objects.equals(jwt.getClaim("version").asInt(), user.getTokenVersion());
    }
}

