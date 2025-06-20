package com.example.split.expense.repositories;

import com.example.split.expense.entities.RefreshToken;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.user.id = :userId")
    int deleteByUserId(@Param("userId") Long userId);


    @Query("SELECT t FROM RefreshToken t WHERE t.user.id = :userId")
    RefreshToken findByUserId(@Param("userId") Long userId);


    @Query("SELECT t FROM RefreshToken t JOIN FETCH t.user u WHERE t.token = :token and t.expirationTime > :dateTime")
    RefreshToken findByTokenAndExpirationTimeAfter(String token, LocalDateTime dateTime);

}
