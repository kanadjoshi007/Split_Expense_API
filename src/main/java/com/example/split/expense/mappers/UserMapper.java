package com.example.split.expense.mappers;

import com.example.split.expense.dtos.user.UserSummaryDTO;
import com.example.split.expense.entities.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserSummaryDTO toDto(User user);
}

