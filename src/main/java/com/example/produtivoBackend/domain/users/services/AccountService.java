package com.example.produtivoBackend.domain.users.services;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.produtivoBackend.domain.exceptions.domainExceptions.*;
import com.example.produtivoBackend.domain.users.DTOs.*;
import com.example.produtivoBackend.domain.users.entities.ResetToken;
import com.example.produtivoBackend.domain.users.entities.UserRoles;
import com.example.produtivoBackend.domain.users.entities.Users;
import com.example.produtivoBackend.infra.repository.ResetTokenRepository;
import com.example.produtivoBackend.infra.repository.UserRepository;
import com.example.produtivoBackend.infra.security.TokenService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
public class AccountService implements UserDetailsService {

    @Autowired
    private UserRepository userRepo;
    @Autowired
    private PasswordEncoder encoder;
    @Autowired
    private ResetTokenRepository resetTokenRepo;
    @Autowired
    private TokenService tokenService;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        UserDetails userDetails = userRepo.findByEmail(email);
        if(userDetails == null){
            log.warn("Email fornecido pelo usuário inválido.");
            throw new InvalidCredentialsException("Dados inválidos. Verifique se o email e senha foram digitados corretamente.");
        }
        return userDetails;

    }

    public Users findByEmail(String email){
        if(userRepo.findByEmail(email) != null){
            return userRepo.findByEmail(email);
        }
        throw new UserNotFoundException();
    }

    public TokenPairResponseDTO refresh(String refreshToken){
        DecodedJWT jwt = tokenService.verify(refreshToken, TokenService.REFRESH);
        Users user = userRepo.findByEmail(jwt.getSubject());

        if(user == null || !tokenService.matchesVersion(jwt, user)){
            throw new ExpiredOrInvalidTokenException("Token inválido ou expirado.");
        }
        return new TokenPairResponseDTO(tokenService.generateAccessToken(user), tokenService.generateRefreshToken(user));
    }

    @Transactional
    public void logout(String refresh){
        try{
            DecodedJWT jwt = tokenService.verify(refresh, TokenService.REFRESH);
            Users user = userRepo.findByEmail(jwt.getSubject());

            if (user != null && tokenService.matchesVersion(jwt, user)) {
                userRepo.incremetTokenVersion(user.getId());
            }
        } catch (JWTVerificationException e) {
            log.warn("JWT error - Possível Token já revogado utilizado: {}", e.getMessage(), e);
            throw new ExpiredOrInvalidTokenException();
        }
    }

    @Transactional
    public void revokeAllSessions(UUID userId){
        userRepo.incremetTokenVersion(userId);
    }

    public UsernamePasswordAuthenticationToken validateCredentials(AuthenticationUserRequestDTO auth){
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(auth.email(), auth.password());
        UserDetails details = loadUserByUsername(auth.email());
        if (!encoder.matches(auth.password(), details.getPassword())) {
            log.warn("Senha fornecida pelo usuário inválido.");
            throw new InvalidCredentialsException("Dados inválidos. Verifique se o email e senha foram digitados corretamente.");
        }

        return authToken;
    }


    public AuthenticationUserResponseDTO registerUser(UserRequestDTO request){
        if(userRepo.findByEmail(request.email()) != null) {
            throw new UserAlreadyExistOrInvalidException();
        }
        Users newUser = new Users(request);
        newUser.setPassword(encoder.encode(newUser.getPassword()));
        return new AuthenticationUserResponseDTO(userRepo.save(newUser));
    }

    public String saveConfirmCodeInDb(String emailUser, String confirmationCode){
        Users user = userRepo.findByEmail(emailUser);
        if(user == null){
            throw new UserNotFoundException();
        }
        String encodeConfirmationCode = encoder.encode(confirmationCode);
        ResetToken resetToken= resetTokenRepo.save(
                new ResetToken(user, encodeConfirmationCode, Instant.now().plus(5, ChronoUnit.MINUTES), false));

        return resetToken.getToken().toString();
    }

    public void resetTokenIsUsedOrExpired(UUID tokenResponse){
        ResetToken token = resetTokenRepo.findByToken(tokenResponse);
        if(token.isVerified() || token.getExpiredAt().isBefore(Instant.now())){
            resetTokenRepo.delete(token);
            throw new ExpiredOrInvalidTokenException("Token para alteração de senha expirado ou inválido");
        }
    }

    public void validationCodeConfirmation(RequestResetPasswordValidateCode requestReset){
        ResetToken resetToken = resetTokenRepo.findByToken(requestReset.resetToken());
        if(encoder.matches(requestReset.codeProvideByUser(), resetToken.getHashConfirmationCode())){
            resetToken.setVerified(true);
            resetTokenRepo.save(resetToken);
            return;
        }
        throw new InvalidNewPasswordConfirmation("Código de confirmação incorreto.");

    }

    public void resetPasswordConfirm(RequestResetPasswordConfirm credentials){
        ResetToken resetToken = resetTokenRepo.findByToken(credentials.resetToken());
        if(!resetToken.isVerified()){
            throw new InvalidNewPasswordConfirmation("Código de confirmação por email incorreto. ");
        }

        UUID userId = resetTokenRepo.findByToken(credentials.resetToken()).getUser().getId();

        Users user = userRepo.findById(userId).orElseThrow(
                () -> new UserAlreadyExistOrInvalidException("Usuário não foi encontrado. Dados inválidos."));

        user.setPassword(this.encoder.encode(credentials.newPassword()));
        userRepo.save(user);

        this.revokeAllSessions(userId);

    }

    public Page<AuthenticationUserResponseDTO> findAll(Pageable pageable){
        return userRepo.findAll(pageable).map(AuthenticationUserResponseDTO::new);
    }

    public UserResponseDTO updateNameUser(Authentication email,
                                          String newName){
        Users user = userRepo.findByEmail(email.getName());

        if(newName.length() <= 2 || newName.length() > 30 ||
           !newName.matches("^[A-ZÀ-Úa-zà-ú][A-ZÀ-Úa-zà-ú]*(?:[ '-][A-ZÀ-Úa-zà-ú]+)*$") ||
           newName.isBlank()){
            throw new InvalidCredentialsException("O nome informado não é permitido. Tente novamente.");
        }
        user.setName(newName.trim());
        return new UserResponseDTO(userRepo.save(user));

    }

    public void deleteUser(String email){
        userRepo.delete(userRepo.findByEmail(email));
    }

    public void deleteUserById(UUID id){
        userRepo.deleteById(id);
    }

}
