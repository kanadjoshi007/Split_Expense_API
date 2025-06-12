package com.example.split.expense.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;

@Data
public class GroupRequestDto {

    @NotBlank
    private String title;

    @NotNull
    private boolean setteled;

    @NotNull
    private Set<Long> userIds;

}
