package com.example.split.expense.repositories;

import com.example.split.expense.entities.Group;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {

    @Query("Select g from Group g JOIN FETCH Group.user u where u.email=:email ")
    Set<Group> findAllByUserEmail(@Param("email") String email);

    @Query("Select g from Group g JOIN FETCH Group.user u where u.id=:id ")
    Set<Group> findAllByUserId(@Param("id") Long id);

}
