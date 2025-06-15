package com.example.split.expense.repositories;

import com.example.split.expense.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByResetPasswordToken(String resetPasswordToken);

    @Modifying
    @Query("DELETE FROM User u WHERE u.id = :id")
    int deleteUserById(@Param("id") Long id);

    Set<User> findAllById(Set<Long> userIds);

    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.friends WHERE u.id = :userId")
    User findUserWithFriends(@Param("id") Long userId);
}
