package com.example.split.expense.dtos.expense;

import com.example.split.expense.dtos.group.GroupSummaryDTO;
import com.example.split.expense.dtos.user.UserSummaryDTO;
import com.example.split.expense.enums.ExpenseType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ExpenseResponseDTO {
    private Long id;
    private String description;
    private ExpenseType type;
    private BigDecimal amount;
    private UserSummaryDTO owner;
    private GroupSummaryDTO group;
    private LocalDateTime createdAt;
}
