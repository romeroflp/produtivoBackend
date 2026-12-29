package com.example.produtivoBackend.infra.controllers;

import com.example.produtivoBackend.domain.exceptions.domainExceptions.InvalidCredentialsException;
import com.example.produtivoBackend.domain.users.DTOs.*;
import com.example.produtivoBackend.domain.users.entities.Users;
import com.example.produtivoBackend.domain.users.services.AccountService;
import com.example.produtivoBackend.infra.security.TokenService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("api/")
public class AccountController {

    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private AccountService accountService;

    @PostMapping("auth/login")
    public ResponseEntity<UserLoginResponseDTO> login(@RequestBody @Valid AuthenticationUserRequestDTO auth){
        UsernamePasswordAuthenticationToken authToken = this.accountService.validateCredentials(auth);
        Authentication authentication = this.authenticationManager.authenticate(authToken);
        log.warn("{}", authToken.getAuthorities());
        Users user = (Users) Objects.requireNonNull(authentication.getPrincipal(),
                "Nenhum token foi gerado. Verifique os métodos de geração de tokens.");
        String accessToken = tokenService.generateAccessToken(user);
        String refreshToken = tokenService.generateRefreshToken(user);

        Users currentUser = accountService.findByEmail(auth.email());
        return ResponseEntity.status(HttpStatus.OK).body(new UserLoginResponseDTO(currentUser.getId(),
                currentUser.getName(), currentUser.getEmail(), accessToken, refreshToken,currentUser.getCreatedIn()));
    }

    @PostMapping("auth/register")
    public ResponseEntity<AuthenticationUserResponseDTO> registerUser(@RequestBody @Valid UserRequestDTO userRequestDTO){
        AuthenticationUserResponseDTO userResponse = accountService.registerUser(userRequestDTO);
        UsernamePasswordAuthenticationToken data = new UsernamePasswordAuthenticationToken(userRequestDTO.email(), userRequestDTO.password());
        Authentication auth = this.authenticationManager.authenticate(data);
        Users user = (Users) Objects.requireNonNull(auth.getPrincipal(),
                "Nenhum token foi gerado. Verifique os métodos de geração de tokens.");

        String accessToken = tokenService.generateAccessToken(user);
        String refreshToken = tokenService.generateRefreshToken(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthenticationUserResponseDTO(userResponse,accessToken, refreshToken));

    }

    @PostMapping("/token/refresh")
    public ResponseEntity<TokenPairResponseDTO> refresh(@RequestBody @Valid RefreshTokenRequestDTO request){
        return ResponseEntity.ok(accountService.refresh(request.refreshToken()));

    }

    @PostMapping("/token/logout")
    public ResponseEntity<Void> logout (@RequestBody @Valid RefreshTokenRequestDTO request){
        accountService.logout(request.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("resetPassword/validate")
        public ResponseEntity<String> validatingResetPassword(@RequestBody RequestResetPasswordValidateCode codeProvideByUser){
            accountService.resetTokenIsUsedOrExpired(codeProvideByUser.resetToken());
            accountService.validationCodeConfirmation(codeProvideByUser);
        return ResponseEntity.status(HttpStatus.OK).body("Código validado com sucesso!");
    }

    @PostMapping("resetPassword/confirm")
    public ResponseEntity<String> ResetPassword(@RequestBody RequestResetPasswordConfirm credentials){
        accountService.resetPasswordConfirm(credentials);
        return ResponseEntity.status(HttpStatus.OK).body("Nova senha atualizada com sucesso!");
    }


    //Criar Role de Admin para uso
    @GetMapping("users")
    public ResponseEntity<Page<AuthenticationUserResponseDTO>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK).body(accountService.findAll(pageable));

    }

    @DeleteMapping("users/deleteUser")
    public ResponseEntity<Void> deleteUser(Authentication token){
        String email = token.getName();
        accountService.deleteUser(email);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();

    }

    @DeleteMapping("users/{id}")
    public ResponseEntity<Void> deleteUserById(@PathVariable UUID id){
        accountService.deleteUserById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("users")
    public ResponseEntity<UserResponseDTO> updateNameUser(Authentication email, @Valid String newName){
        if(newName.isEmpty()){
            throw new InvalidCredentialsException("O campo nome está vazio! Informe o nome corretamente.");
        }
        return ResponseEntity.status(HttpStatus.OK).body(accountService.updateNameUser(email, newName));
    }

}
