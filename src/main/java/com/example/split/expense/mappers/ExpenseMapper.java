package com.example.split.expense.mappers;

import com.example.split.expense.dtos.expense.ExpenseCreateRequestDTO;
import com.example.split.expense.dtos.expense.ExpenseResponseDTO;
import com.example.split.expense.entities.Expense;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {UserMapper.class, GroupMapper.class} )
public interface ExpenseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "group.id", source = "groupId")
    @Mapping(target = "expenseOwner.id", source = "expenseOwnerId")
    Expense toEntity(ExpenseCreateRequestDTO dto);

    ExpenseResponseDTO toDto(Expense expense);
}
