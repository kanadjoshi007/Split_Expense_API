package com.example.split.expense.dtos.expense;

import com.example.split.expense.enums.ExpenseType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExpenseUpdateRequestDTO {
    private String description;
    private ExpenseType type;
    private BigDecimal amount;
}
