package com.example.split.expense.controllers;

import com.example.split.expense.dtos.ExpenseRequestDto;
import com.example.split.expense.dtos.GroupRequestDto;
import com.example.split.expense.dtos.ResponseDTO;
import com.example.split.expense.entities.Expense;
import com.example.split.expense.entities.Group;
import com.example.split.expense.entities.User;
import com.example.split.expense.services.ExpenseService;
import com.example.split.expense.views.Views;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/expense")
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping("/add")
    public ResponseDTO createExpense(@Valid @RequestBody ExpenseRequestDto expenseRequestDto){

        expenseService.createExpense(expenseRequestDto);
        return ResponseDTO.success("Expense created successfully");
    }

    @GetMapping("/{groupId}/all")
    public ResponseDTO<?> getAllExpense(Long groupId){

        Set<Expense> expenses=  expenseService.getAllExpenses(groupId);
        return ResponseDTO.success("Expenses fetched successfully","Expenses",expenses);
    }

    @GetMapping("/{id}")
    @JsonView(Views.WithUserIds.class)
    public ResponseDTO<?> getExpense(@PathVariable Long id){

        Group group = expenseService.getExpense(id);
        return ResponseDTO.success("Expense is fetched successfully !","Group",group);
    }

    @PutMapping("/{id}")
    public ResponseDTO updateExpense(@Valid @RequestBody ExpenseRequestDto expenseRequestDto,@PathVariable Long id ){

        expenseService.updateExpense(expenseRequestDto,id);
        return ResponseDTO.success("Expense created successfully");
    }

    @DeleteMapping("/{id}")
    public ResponseDTO<?> deleteExpense(@PathVariable Long id){

        expenseService.deleteExpense(id);
        return ResponseDTO.success("Expense is deleted successfully !");
    }
}
