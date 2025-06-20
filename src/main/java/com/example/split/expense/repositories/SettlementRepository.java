package com.example.split.expense.repositories;

import com.example.split.expense.entities.Settlement;
import com.example.split.expense.enums.ExpenseType;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement, Long> {

    @Query("Select s from Settlement s where s.fromUser.id=:fromUserId and s.toUser.id=:toUserId and s.group.id=:groupId")
    Settlement findByFromUserAndToUser(@Param("fromUserId") Long fromUserId, @Param("toUserId") Long toUserId, @Param("groupId") Long groupId);

    @Query("Select s from Settlement s where s.fromUser.id=:userId or s.toUser.id=:userId and s.group.id=:groupId")
    Set<Settlement> findByFromUserIdAndToUserId(@Param("userId") Long userId, @Param("groupId") Long groupId);

    @Query("SELECT COUNT(s)> 0 from Settlement s where s.group.id=:groupId")
    Boolean existsAnySettlements(@Param("groupId") Long groupId);
}
