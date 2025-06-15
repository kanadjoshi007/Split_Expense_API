package com.example.split.expense.controllers;

import com.example.split.expense.dtos.ExpenseRequestDto;
import com.example.split.expense.dtos.ResponseDTO;
import com.example.split.expense.entities.Group;
import com.example.split.expense.services.ExpenseService;
import com.example.split.expense.views.Views;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/group/{groupId}/expense")
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping("/add")
    @PreAuthorize("@groupService.isMember(#request.groupId) and hasAuthority('expense:create')")
    public ResponseDTO createExpense(@Valid @RequestBody ExpenseRequestDto expenseRequestDto) {

        expenseService.createExpense(expenseRequestDto);
        return ResponseDTO.success("Expense created successfully", HttpStatus.CREATED);
    }

    @GetMapping("/all")
    public ResponseDTO<?> getAllExpense(@PathVariable Long groupId,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size
    ) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        return ResponseDTO.success("Expenses fetched successfully", "Expenses", expenseService.getAllExpenses(groupId, pageable), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @JsonView(Views.WithUserIds.class)
    public ResponseDTO<?> getExpense(@PathVariable Long id) {

        Group group = expenseService.getExpense(id);
        return ResponseDTO.success("Expense is fetched successfully !", "Group", group, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@expenseService.isOwner(#id) or @groupService.isCreator(#groupId) or hasRole('ADMIN')")
    public ResponseDTO updateExpense(@Valid @RequestBody ExpenseRequestDto expenseRequestDto, @PathVariable Long id) {

        expenseService.updateExpense(expenseRequestDto, id);
        return ResponseDTO.success("Expense created successfully", HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@expenseService.isOwner(#id) or @groupService.isCreator(#groupId) or hasRole('ADMIN')")
    public ResponseDTO<?> deleteExpense(@PathVariable Long id) {

        expenseService.deleteExpense(id);
        return ResponseDTO.success("Expense is deleted successfully", HttpStatus.NO_CONTENT);
    }
}
