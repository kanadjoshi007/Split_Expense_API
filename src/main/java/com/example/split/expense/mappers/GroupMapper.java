package com.example.split.expense.mappers;

import com.example.split.expense.dtos.group.GroupSummaryDTO;
import com.example.split.expense.entities.Group;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GroupMapper {
    GroupSummaryDTO toDto(Group group);
}