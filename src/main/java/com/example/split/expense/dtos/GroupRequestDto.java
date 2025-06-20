package com.example.split.expense.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;

@Data
public class GroupRequestDto {

    @NotBlank(message = "Title can not be null")
    private String title;

    @NotNull(message = "User ids can not null")
    private Set<Long> userIds;

}
