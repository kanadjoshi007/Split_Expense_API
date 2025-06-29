package com.example.split.expense.dtos.group;

import lombok.Data;

@Data
public class GroupSummaryDTO {
    private Long id;
    private String title;
    private boolean setteled;
}
