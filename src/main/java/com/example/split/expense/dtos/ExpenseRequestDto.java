package com.example.split.expense.dtos;

import com.example.split.expense.annotations.EnumValidation;
import com.example.split.expense.enums.ExpenseType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Data
public class ExpenseRequestDto {

    @NotBlank(message = "Description cannot be blank")
    private String description;

    @EnumValidation(enumClass = ExpenseType.class, message = "Type of expense must be EXPENSE_TYPE or PAYMENT_TYPE")
    private ExpenseType type;

    @Positive(message = "Amount must be positive")
    @NotNull(message = "Amount cannot be null")
    private BigDecimal amount;

    @NotNull(message = "Expense Owner Id cannot be null")
    private Long expenseOwnerId;

    @NotNull(message = "Expense User Id cannot be null")
    private Set<Long> expenseUserIds;

    @NotNull(message = "Group Id cannot be null")
    private Long groupId;
}
