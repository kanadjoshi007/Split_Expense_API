package com.example.split.expense.repositories;

import com.example.split.expense.entities.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    int deleteByToken(String token);

    RefreshToken findByTokenAndExpirationTimeAfter(String token, LocalDateTime dateTime);

}
