package com.example.split.expense.dtos;

import com.example.split.expense.enums.ExpenseType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Set;

@Data
public class ExpenseRequestDto {

    @NotBlank(message = "Description cannot be blank")
    private String description;

    @Enumerated(EnumType.STRING)
    private ExpenseType type;

    @Positive(message = "Amount must be positive")
    @NotNull(message = "Amount cannot be null")
    private BigDecimal amount;

    @NotNull
    private Long expenseOwnerId;

    @NotNull
    private Set<Long> expenseUserIds;

    @NotNull
    private Long groupId;
}
