package com.example.split.expense.controllers;

import com.example.split.expense.dtos.ExpenseRequestDto;
import com.example.split.expense.dtos.ResponseDTO;
import com.example.split.expense.entities.Expense;
import com.example.split.expense.entities.Group;
import com.example.split.expense.services.ExpenseService;
import com.example.split.expense.services.GroupService;
import com.example.split.expense.views.Views;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping("/group/expense/add")
    @PreAuthorize("@groupService.isMember(#expenseRequestDto.groupId)")
    public ResponseDTO createExpense(@Valid @RequestBody ExpenseRequestDto expenseRequestDto) {

        expenseService.createExpense(expenseRequestDto);
        return ResponseDTO.success("Expense created successfully", HttpStatus.CREATED);
    }

    @GetMapping("/group/{groupId}/expense/all")
    public ResponseDTO<?> getAllExpense(@PathVariable Long groupId,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size
    ) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        return ResponseDTO.success("Expenses fetched successfully", "Expenses", expenseService.getAllExpenses(groupId, pageable), HttpStatus.OK);
    }

    @GetMapping("/group/expense/{id}")
    public ResponseDTO<?> getExpense(@PathVariable Long id) {

        Expense expense = expenseService.getExpense(id);
        return ResponseDTO.success("Expense is fetched successfully !", "Expense", expense, HttpStatus.OK);
    }

    @PatchMapping("/group/expense/{id}")
//    @PreAuthorize("@expenseService.isOwner(#id) or hasRole('ADMIN') or @groupService.isGroupOwner(#expenseRequestDto.groupId)")
    public ResponseDTO<?> updateExpense(@RequestBody ExpenseRequestDto expenseRequestDto, @PathVariable Long id) {

        Set<String> unChangedFields = expenseService.updateExpense(expenseRequestDto, id);
        String message;
        if (unChangedFields.isEmpty()) {
            message = "Expense updated successfully";
        } else{
            message = "No Change in Expense !";
        }
        return ResponseDTO.success(message, HttpStatus.OK);
    }

    @DeleteMapping("/group/{groupId}/expense/{id}")
    @PreAuthorize("@expenseService.isOwner(#id) or hasRole('ADMIN') or @groupService.isGroupOwner(#groupId)")
    public ResponseDTO<?> deleteExpense(@PathVariable Long groupId,@PathVariable Long id) {

        expenseService.deleteExpense(id);
        return ResponseDTO.success("Expense is deleted successfully", HttpStatus.NO_CONTENT);
    }
}
