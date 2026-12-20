package com.example.produtivoBackend.infra.security;

import com.example.produtivoBackend.domain.exceptions.domainExceptions.ExpiredOrInvalidTokenException;
import com.example.produtivoBackend.infra.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class SecurityConfig extends OncePerRequestFilter {

    @Autowired
    private TokenService tokenService;
    @Autowired
    private UserRepository userRepo;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if(header != null){
            try {
                String token = header.substring("Bearer ".length());
                String email = tokenService.validateToken(token);
                UserDetails user = userRepo.findByEmail(email);

                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(auth);

            }catch (ExpiredOrInvalidTokenException e){
                log.info("{}", e.getMessage(),e);
                throw new ExpiredOrInvalidTokenException("Token inválido. Não foi possível realizar a autenticação.");
            }
        }
        filterChain.doFilter(request, response);

    }

    private String recoverToken(String token){
        if(token == null) return null;
        return token.replace("Bearer " , "");
    }

}


