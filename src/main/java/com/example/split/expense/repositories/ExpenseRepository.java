package com.example.split.expense.repositories;

import com.example.split.expense.entities.Expense;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    @Query("Select e from Expense e JOIN FETCH e.group g where g.id=:groupId")
    Set<Expense> findAllByGroupId(@Param("groupId") Long groupId);
}
