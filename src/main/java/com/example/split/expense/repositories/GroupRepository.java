package com.example.split.expense.repositories;

import com.example.split.expense.entities.Group;
import com.example.split.expense.entities.User;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {

    @EntityGraph(attributePaths = {"users"})
    Optional<Group> findById(Long userId);

    @Query("Select g from Group g JOIN FETCH g.users u where u.id=:id ")
    Set<Group> findAllByUserId(@Param("id") Long id);

    @Query("Select g from Group g JOIN FETCH g.users u where g.id=:groupId ")
    Group findByIdWithUsers(@Param("groupId") Long groupId);
}
