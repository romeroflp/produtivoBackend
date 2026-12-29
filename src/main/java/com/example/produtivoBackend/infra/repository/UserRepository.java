package com.example.produtivoBackend.infra.repository;

import com.example.produtivoBackend.domain.users.entities.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<Users, UUID>, PagingAndSortingRepository<Users, UUID> {
    Users findByEmail(String email);
    Optional<Users> findById(UUID uuid);

    @Modifying
    @Query(value = "UPDATE users SET token_version = token_version + 1 WHERE id = :id ", nativeQuery = true)
    int incremetTokenVersion(@Param("id") UUID id);

}
