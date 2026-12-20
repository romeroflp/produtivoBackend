package com.example.produtivoBackend.domain.exceptions.domainExceptions;

import com.example.produtivoBackend.domain.exceptions.handlers.GlobalErrorExceptionsHandlers;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public class UserNotFoundException extends GlobalErrorExceptionsHandlers {
    public UserNotFoundException() {
        super(LocalDateTime.now(),HttpStatus.NOT_FOUND, "Erro: Usuário não existe.");
    }
    public UserNotFoundException(String message){
        super(LocalDateTime.now(), HttpStatus.NOT_FOUND, message);
    }
}
