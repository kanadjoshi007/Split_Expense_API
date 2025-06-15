package com.example.split.expense.services;

import com.example.split.expense.dtos.ExpenseRequestDto;
import com.example.split.expense.entities.Expense;
import com.example.split.expense.entities.Group;
import com.example.split.expense.entities.Settlement;
import com.example.split.expense.entities.User;
import com.example.split.expense.enums.ExpenseType;
import com.example.split.expense.enums.Role;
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
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final SettlementRepository settlementRepository;
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final FriendService friendService;

    @Transactional
    public boolean settlementNeeded(Expense newExpense, User fromUser, User toUser, BigDecimal amount) {

        Settlement settlementForReduceSettlement = settlementRepository.findByFromUserAndToUser(toUser.getId(), fromUser.getId());
        Settlement settlementForAddAmount = settlementRepository.findByFromUserAndToUser(fromUser.getId(), toUser.getId());

        if (settlementForReduceSettlement != null) {
            if (settlementForReduceSettlement.getAmount().equals(amount)) {
                settlementRepository.delete(settlementForReduceSettlement);
                return false;
            } else {
                if (settlementForReduceSettlement.getAmount().compareTo(amount) > 0) {
                    settlementForReduceSettlement.setAmount(settlementForReduceSettlement.getAmount().subtract(amount));
                } else {
                    settlementForReduceSettlement.setExpense(newExpense);
                    settlementForReduceSettlement.setAmount(amount.subtract(settlementForReduceSettlement.getAmount()));
                    settlementForReduceSettlement.setFromUser(fromUser);
                    settlementForReduceSettlement.setToUser(toUser);
                }
                settlementRepository.save(settlementForReduceSettlement);
                return true;
            }
        } else if (settlementForAddAmount != null) {
            settlementForAddAmount.setAmount(amount.add(settlementForAddAmount.getAmount()));
            settlementRepository.save(settlementForAddAmount);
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

        Set<Settlement> settlements = new HashSet<>();

        BigDecimal averageAmount = expenseRequestDto.getAmount().divide(BigDecimal.valueOf(expenseRequestDto.getExpenseUserIds().size()), 2, RoundingMode.HALF_UP);

        if (expense.getType().equals(ExpenseType.PAYMENT_TYPE)) {
            User expenseUser = userRepository
                    .findById(expenseRequestDto
                            .getExpenseUserIds()
                            .stream()
                            .findFirst()
                            .orElseThrow(() -> new EntityNotFoundException("Please enter exist user ! for manual payment at creation")))
                    .orElseThrow(() -> new EntityNotFoundException("User not found ! for manual payment at creation"));

            if (!settlementNeeded(expense, expenseOwner, expenseUser, averageAmount)) {
                settlements.add(
                        new Settlement(
                                expense,
                                expenseUser,
                                expenseOwner,
                                averageAmount
                        )
                );
            }
        } else {
            Set<User> expenseUsers = userRepository.findAllById(expenseRequestDto.getExpenseUserIds());

            expenseUsers
                    .forEach(user ->
                    {
                        if (!settlementNeeded(expense, expenseOwner, user, averageAmount)) {
                            settlements.add(
                                    new Settlement(
                                            expense,
                                            user,
                                            expenseOwner,
                                            averageAmount
                                    )
                            );
                        }
                    });
        }
        expense.setSettlements(settlements);
        expenseRepository.save(expense);
    }

    @Transactional
    public void updateExpense(ExpenseRequestDto expenseRequestDto, Long expenseId) {

        Group group = groupRepository.findById(expenseRequestDto.getGroupId()).orElseThrow(() -> new EntityNotFoundException("Group not found ! at updateExpense method"));
        User expenseOwner = userRepository.findById(expenseRequestDto.getExpenseOwnerId()).orElseThrow(() -> new EntityNotFoundException("User not found ! at updateExpense method"));

        if (friendService.getCurrentUser() != expenseOwner || !(friendService.getCurrentUser().getRole().equals(Role.ROLE_ADMIN)) || friendService.getCurrentUser() != group.getGroupOwner()) {
            throw new AccessDeniedException("Either admin or owner of the expense can update");
        }

        Expense expense = expenseRepository.findById(expenseId).orElseThrow(() -> new EntityNotFoundException("Expense not found ! at updateExpense method"));

        if (friendService.getCurrentUser() == expenseOwner || friendService.getCurrentUser().getRole().equals(Role.ROLE_ADMIN)) {
            expense.setExpenseOwner(expenseOwner);
        }
        expense.setAmount(expenseRequestDto.getAmount());
        expense.setGroup(group);
        expense.setDescription(expenseRequestDto.getDescription());
        expense.setType(ExpenseType.EXPENSE_TYPE);

        Set<Settlement> settlements = new HashSet<>();

        BigDecimal averageAmount = expenseRequestDto.getAmount().divide(BigDecimal.valueOf(expenseRequestDto.getExpenseUserIds().size()), 2, RoundingMode.HALF_UP);

        if (expenseRequestDto.getExpenseUserIds().isEmpty()) {
            throw new IllegalArgumentException("At least one participant required");
        }

        if (expense.getType().equals(ExpenseType.PAYMENT_TYPE)) {
            User expenseUser = userRepository
                    .findById(expenseRequestDto
                            .getExpenseUserIds()
                            .stream()
                            .findFirst()
                            .orElse(null))
                    .orElseThrow(() -> new EntityNotFoundException("User not found ! for manual payment"));

            if (!settlementNeeded(expense, expenseOwner, expenseUser, averageAmount)) {
                settlements.add(
                        new Settlement(
                                expense,
                                expenseUser,
                                expenseOwner,
                                averageAmount
                        )
                );
            }
        } else {
            Set<User> expenseUsers = userRepository.findAllById(expenseRequestDto.getExpenseUserIds());

            expenseUsers
                    .forEach(user ->
                    {
                        if (!settlementNeeded(expense, expenseOwner, user, averageAmount)) {
                            settlements.add(
                                    new Settlement(
                                            expense,
                                            user,
                                            expenseOwner,
                                            averageAmount
                                    )
                            );
                        }
                    });
        }
        expense.setSettlements(settlements);
        expenseRepository.save(expense);
    }

    public Group getExpense(Long expenseId) {

        return groupRepository.findById(expenseId).orElseThrow(() -> new EntityNotFoundException("Expense not found ! at getExpense method"));
    }

    public boolean isOwner(Long expenseId) {
        Expense expense = expenseRepository.findById(expenseId).orElseThrow(() -> new EntityNotFoundException("Expense not found ! at deleteExpense."));
        return expense.getExpenseOwner() != friendService.getCurrentUser();
    }

    public Slice<Expense> getAllExpenses(Long groupId, Pageable pageable) {

        Set<Expense> expenses = expenseRepository.findAllByGroupId(groupId);
        return Utils.toSlice(expenses, pageable);
    }

    @Transactional
    public void deleteExpense(Long expenseId) {

        expenseRepository.deleteById(expenseId);
    }
}