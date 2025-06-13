package com.example.split.expense.services;

import com.example.split.expense.dtos.ExpenseRequestDto;
import com.example.split.expense.entities.Expense;
import com.example.split.expense.entities.Group;
import com.example.split.expense.entities.Settlement;
import com.example.split.expense.entities.User;
import com.example.split.expense.helper.Utils;
import com.example.split.expense.repositories.ExpenseRepository;
import com.example.split.expense.repositories.GroupRepository;
import com.example.split.expense.repositories.SettlementRepository;
import com.example.split.expense.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final SettlementRepository settlementRepository;
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;

    @Transactional
    public boolean settlementNeeded(Expense newExpense, User fromUser, User toUser, BigDecimal amount) {

        Settlement settlementRequired = settlementRepository.findByFromUserAndToUser(toUser, fromUser);
        Settlement settlementExists = settlementRepository.findByFromUserAndToUser(fromUser, toUser);
        BigDecimal resultAmount;
        if (settlementRequired != null) {
            if (settlementRequired.getAmount().equals(amount)) {
                settlementRepository.delete(settlementRequired);
                return false;
            } else {
                if (settlementRequired.getAmount().compareTo(amount) > 0) {
                    settlementRequired.setAmount(settlementRequired.getAmount().subtract(amount));
                } else {
                    settlementRequired.setExpense(newExpense);
                    settlementRequired.setAmount(amount.subtract(settlementRequired.getAmount()));
                    settlementRequired.setFromUser(toUser);
                    settlementRequired.setToUser(fromUser);
                }
                settlementRepository.save(settlementRequired);
                return true;
            }
        } else if (settlementExists != null) {
            settlementExists.setAmount(amount.add(settlementExists.getAmount()));
            settlementRepository.save(settlementExists);
            return true;
        }
        return false;
    }

    @Transactional
    public void createExpense(ExpenseRequestDto expenseRequestDto) {

        Group group = groupRepository.findById(expenseRequestDto.getGroupId()).orElseThrow(() -> new EntityNotFoundException("Group not found ! at createExpense method"));
        User expenseOwner = userRepository.findById(expenseRequestDto.getExpenseOwnerId()).orElseThrow(() -> new EntityNotFoundException("User not found ! at createExpense method"));
        Expense expense = new Expense();
        expense.setExpenseOwner(expenseOwner);
        expense.setAmount(expenseRequestDto.getAmount());
        expense.setGroup(group);
        expense.setDescription(expenseRequestDto.getDescription());
        expense.setType(expenseRequestDto.getType());

        Expense result = expenseRepository.save(expense);

        Set<Settlement> settlements = new HashSet<>();

        BigDecimal averageAmount = expenseRequestDto.getAmount().divide(BigDecimal.valueOf(expenseRequestDto.getExpenseUserIds().size()), 2, RoundingMode.HALF_UP);

        Set<User> expenseUsers = userRepository.findAllById(expenseRequestDto.getExpenseUserIds());

        expenseUsers.stream()
                .forEach(user ->
                {
                    if (!settlementNeeded(result, expenseOwner, user, averageAmount)) {
                        settlements.add(
                                new Settlement(
                                        result,
                                        user,
                                        expenseOwner,
                                        averageAmount
                                )
                        );
                    }
                });
        settlementRepository.saveAll(settlements);
    }

    @Transactional
    public void updateExpense(ExpenseRequestDto expenseRequestDto, Long expenseId) {

        Group group = groupRepository.findById(expenseRequestDto.getGroupId()).orElseThrow(() -> new EntityNotFoundException("Group not found ! at updateExpense method"));
        User expenseOwner = userRepository.findById(expenseRequestDto.getExpenseOwnerId()).orElseThrow(() -> new EntityNotFoundException("User not found ! at updateExpense method"));
        Expense expense = expenseRepository.findById(expenseId).orElseThrow(() -> new EntityNotFoundException("Expense not found ! at updateExpense method"));
        expense.setExpenseOwner(expenseOwner);
        expense.setAmount(expenseRequestDto.getAmount());
        expense.setGroup(group);
        expense.setDescription(expenseRequestDto.getDescription());
        expense.setType(expenseRequestDto.getType());

        Expense result = expenseRepository.save(expense);

        Set<Settlement> settlements = new HashSet<>();

        BigDecimal averageAmount = expenseRequestDto.getAmount().divide(BigDecimal.valueOf(expenseRequestDto.getExpenseUserIds().size()), 2, RoundingMode.HALF_UP);

        if (expenseRequestDto.getExpenseUserIds().isEmpty()) {
            throw new IllegalArgumentException("At least one participant required");
        }
        Set<User> expenseUsers = userRepository.findAllById(expenseRequestDto.getExpenseUserIds());

        expenseUsers.stream()
                .forEach(user ->
                {
                    if (!settlementNeeded(result, expenseOwner, user, averageAmount)) {
                        settlements.add(
                                new Settlement(
                                        result,
                                        user,
                                        expenseOwner,
                                        averageAmount
                                )
                        );
                    }
                });
        settlementRepository.saveAll(settlements);
    }

    public Group getExpense(Long expenseId) {

        return groupRepository.findById(expenseId).orElseThrow(() -> new EntityNotFoundException("Expense not found ! at getExpense method"));
    }

    public Slice<Expense> getAllExpenses(Long groupId, Pageable pageable) {

        Set<Expense> expenses = expenseRepository.findAllByGroupId(groupId);
        return Utils.toSlice(expenses,pageable);
    }

    @Transactional
    public void deleteExpense(Long expenseId) {
        Expense expense = expenseRepository.findById(expenseId).orElseThrow(() -> new EntityNotFoundException("Expense not found ! at deleteExpense."));
        if (!expense.getExpenseOwner().getEmail().equals(SecurityContextHolder.getContext().getAuthentication().getPrincipal()) || SecurityContextHolder.getContext().getAuthentication().getAuthorities().contains("group:delete")) {
            throw new AccessDeniedException("Only Expense owners can delete Expense or manual payment.");
        }
        expenseRepository.deleteById(expenseId);
    }
}