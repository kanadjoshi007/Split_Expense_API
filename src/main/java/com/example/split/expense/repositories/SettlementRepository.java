package com.example.split.expense.repositories;

import com.example.split.expense.entities.Settlement;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement, Long> {

    @Query("Select s from Settlement s where fromUser=:fromUserId and toUser=:toUserId")
    Settlement findByFromUserAndToUser(@Param("fromUserId") Long fromUserId, @Param("toUserId") Long toUserId);

    @Query("Select s from Settlement s where fromUser=:userId or toUser=:userId")
    Set<Settlement> findByFromUserIdAndToUserId(@Param("userId") Long userId);

}
