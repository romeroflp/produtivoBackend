package com.example.produtivoBackend.infra.security;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.produtivoBackend.domain.exceptions.domainExceptions.ExpiredOrInvalidTokenException;
import com.example.produtivoBackend.domain.users.entities.Users;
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
public class SecurityFilter extends OncePerRequestFilter {

    @Autowired
    private TokenService tokenService;
    @Autowired
    private UserRepository userRepo;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if(header != null && header.startsWith("Bearer ")){
            try {
                String token = header.substring("Bearer ".length());
                DecodedJWT jwt = tokenService.verify(token, TokenService.ACCESS);
                Users user = userRepo.findByEmail(jwt.getSubject());

                if(user != null && tokenService.matchesVersion(jwt, user)){
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }

            }catch (ExpiredOrInvalidTokenException e){
                log.debug("{}", e.getMessage(),e);
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);

    }


}


