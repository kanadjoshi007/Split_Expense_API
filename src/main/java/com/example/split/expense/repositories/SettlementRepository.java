package com.example.split.expense.repositories;

import com.example.split.expense.entities.Settlement;
import com.example.split.expense.entities.User;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement,Long> {

    @Query("Select s from Settlement s where fromUser=:fromUser and toUser=:toUser")
    Settlement findByFromUserAndToUser(@Param("fromUser") User fromUser,@Param("toUser") User toUser);
}
