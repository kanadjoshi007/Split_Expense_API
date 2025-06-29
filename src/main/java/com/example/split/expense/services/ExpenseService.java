package com.example.split.expense.services;

import com.example.split.expense.dtos.expense.ExpenseCreateRequestDTO;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final SettlementRepository settlementRepository;
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final FriendService friendService;
    private final GroupService groupService;

    @Transactional
    public boolean settlementNeeded(Group group, User fromUser, User toUser, BigDecimal amount, ExpenseType type) {

        if (type == ExpenseType.EXPENSE_TYPE) {
            Settlement settlementForReduceSettlement = settlementRepository.findByFromUserAndToUser(toUser.getId(), fromUser.getId(), group.getId());
            Settlement settlementForAddAmount = settlementRepository.findByFromUserAndToUser(fromUser.getId(), toUser.getId(), group.getId());

            if (settlementForReduceSettlement != null) {
                if (settlementForReduceSettlement.getAmount().equals(amount)) {
                    settlementForReduceSettlement.getGroup().getSettlements().remove(settlementForReduceSettlement);
                    settlementRepository.delete(settlementForReduceSettlement);
                    return false;
                } else {
                    if (settlementForReduceSettlement.getAmount().compareTo(amount) > 0) {
                        settlementForReduceSettlement.setAmount(settlementForReduceSettlement.getAmount().subtract(amount));
                    } else {
                        settlementForReduceSettlement.setGroup(group);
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
        } else {
            Settlement settlementPresentFromUserToToUser = settlementRepository.findByFromUserAndToUser(fromUser.getId(), toUser.getId(), group.getId());
            if (settlementPresentFromUserToToUser != null) {
                if (settlementPresentFromUserToToUser.getAmount().compareTo(amount) > 0) {
                    settlementPresentFromUserToToUser.setAmount(settlementPresentFromUserToToUser.getAmount().subtract(amount));
                    settlementRepository.save(settlementPresentFromUserToToUser);
                    return true;
                } else if (settlementPresentFromUserToToUser.getAmount().compareTo(amount) == 0) {
                    group.getSettlements().remove(settlementPresentFromUserToToUser);
                    settlementRepository.delete(settlementPresentFromUserToToUser);
                    return true;
                } else {
                    BigDecimal settlementAmount = settlementPresentFromUserToToUser.getAmount();
                    settlementPresentFromUserToToUser.setToUser(fromUser);
                    settlementPresentFromUserToToUser.setFromUser(toUser);
                    settlementPresentFromUserToToUser.setAmount(amount.subtract(settlementAmount));
                    settlementRepository.save(settlementPresentFromUserToToUser);
                    return true;
                }
            }
        }
        return false;
    }

    @Transactional
    public void createExpense(ExpenseCreateRequestDTO expenseRequestDto) {

        Group group = groupRepository.findById(expenseRequestDto.getGroupId()).orElseThrow(() -> new EntityNotFoundException("Group not found ! at createExpense method"));
        User expenseOwner = userRepository.findById(expenseRequestDto.getExpenseOwnerId()).orElseThrow(() -> new EntityNotFoundException("User not found ! at createExpense method"));
        Expense expense = new Expense();
        expense.setExpenseOwner(expenseOwner);


        if (expenseOwner.getCurrentBalance().compareTo(expenseRequestDto.getAmount()) > 0) {
            expense.setAmount(expenseRequestDto.getAmount());
            expenseOwner.setCurrentBalance(expenseOwner.getCurrentBalance().subtract(expenseRequestDto.getAmount()));
        } else {
            throw new IllegalArgumentException("Your current balance is not sufficient for expense !");
        }
        expense.setGroup(group);
        expense.setDescription(expenseRequestDto.getDescription());
        expense.setType(expenseRequestDto.getType());
        expense.setUsers(Set.copyOf(userRepository.findAllById(expenseRequestDto.getExpenseUserIds())));

        Set<Settlement> settlements = new HashSet<>();

        BigDecimal averageAmount = ((BigDecimal) (expenseRequestDto.getAmount())).divide(BigDecimal.valueOf(expenseRequestDto.getExpenseUserIds().size()), 2, RoundingMode.HALF_UP);

        if (!(checkExpenesUsers(expenseRequestDto.getExpenseUserIds(), group))) {
            throw new IllegalArgumentException("Please select expense-user from group members only !");
        }

        if (expense.getType().equals(ExpenseType.PAYMENT_TYPE)) {
            User expenseUser = userRepository
                    .findById(expenseRequestDto
                            .getExpenseUserIds()
                            .stream()
                            .findFirst()
                            .orElseThrow(() -> new EntityNotFoundException("Please enter exist user ! for manual payment at creation")))
                    .orElseThrow(() -> new EntityNotFoundException("User not found ! for manual payment at creation"));

            if (!settlementNeeded(group, expenseOwner, expenseUser, averageAmount, ExpenseType.PAYMENT_TYPE)) {
                settlements.add(
                        new Settlement(
                                group,
                                expenseOwner,
                                expenseUser,
                                averageAmount
                        )
                );
            }
        } else {
            Set<User> expenseUsers = Set.copyOf(userRepository.findAllById(expenseRequestDto.getExpenseUserIds()));

            expenseUsers
                    .forEach(user ->
                    {
                        if (!settlementNeeded(group, user, expenseOwner, averageAmount, ExpenseType.EXPENSE_TYPE)) {
                            settlements.add(
                                    new Settlement(
                                            group,
                                            user,
                                            expenseOwner,
                                            averageAmount
                                    )
                            );
                        }
                    });
        }
        group.getSettlements().addAll(settlements);
        groupRepository.save(group);
        expenseRepository.save(expense);

        boolean settlementExists = settlementRepository.existsAnySettlements(group.getId());
        if (!settlementExists) {
            group.setSetteled(true);
            groupRepository.save(group);
        }
    }

    @Transactional
    public Set<String> updateExpense(ExpenseCreateRequestDTO expenseRequestDto, Long expenseId) {

        if (!isOwner(expenseId) &&
                !groupService.isGroupOwner(expenseRequestDto.getGroupId()) &&
                !friendService.getCurrentUser().getRole().equals(Role.ROLE_ADMIN)) {
            throw new AccessDeniedException("Access denied");
        }

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new EntityNotFoundException("Expense not found"));

        Group group = expense.getGroup();
        Set<String> unChangedFields = new HashSet<>(Arrays.asList("description", "amount", "expenseOwnerId", "expenseUserIds"));

        User expenseOwner;

        // Update expense owner
        if (!Objects.equals(expense.getExpenseOwner().getId(), expenseRequestDto.getExpenseOwnerId()) && !Objects.equals(expenseRequestDto.getExpenseOwnerId(), null)) {
            expenseOwner = userRepository.findById(expenseRequestDto.getExpenseOwnerId()).orElseThrow(() -> new EntityNotFoundException("User (Group Owner) not found !)"));
            expense.setExpenseOwner(expenseOwner);
            unChangedFields.remove("expenseOwnerId");
        } else {
            expenseOwner = expense.getExpenseOwner();
        }

        BigDecimal newAmount;
        if (!expense.getAmount().equals(expenseRequestDto.getAmount()) && (expenseRequestDto.getAmount().compareTo(BigDecimal.ZERO) > 0) && expenseRequestDto.getAmount() != null) {

            newAmount = expenseRequestDto.getAmount();

            BigDecimal sufficientAmount = (newAmount.compareTo(expense.getAmount()) > 0) ? (newAmount.subtract(expense.getAmount())) : (expense.getAmount().subtract(newAmount));
            System.out.println("sufficientAmount : "+sufficientAmount);
            if (newAmount.compareTo(expense.getAmount()) > 0) {
                if (expenseOwner.getCurrentBalance().compareTo(sufficientAmount) > 0) {
                    System.out.println("Operation in greater : "+expenseOwner.getCurrentBalance() + " - "+sufficientAmount);
                    expenseOwner.setCurrentBalance(expenseOwner.getCurrentBalance().subtract(sufficientAmount));
                } else {
                    throw new IllegalArgumentException("Your current balance is not sufficient for expense !");
                }
            } else {
                System.out.println("Operation in lesser : "+expenseOwner.getCurrentBalance() + " - "+sufficientAmount);
                expenseOwner.setCurrentBalance((expenseOwner.getCurrentBalance().add(sufficientAmount)));
            }

            unChangedFields.remove("amount");

        } else {
            newAmount = expense.getAmount();
        }

        // Update description
        if (!expense.getDescription().equals(expenseRequestDto.getDescription()) && expense.getDescription().isBlank()) {
            expense.setDescription(expenseRequestDto.getDescription());
            unChangedFields.remove("description");
        } else {
            expense.setDescription(expense.getDescription());
        }

        Set<Long> newUserIds;
        BigDecimal averageAmount;
        Set<User> existingUsers = new HashSet<>(expense.getUsers());

        // Participants check
        if (expenseRequestDto.getExpenseUserIds() != null) {
            if (!checkExpenesUsers(expenseRequestDto.getExpenseUserIds(), group)) {
                throw new IllegalArgumentException("Users must belong to the group");
            }
            Set<User> updatedUsers = new HashSet<>(userRepository.findAllById(expenseRequestDto.getExpenseUserIds()));
            existingUsers.removeIf(user -> !updatedUsers.contains(user));
            for (User user : updatedUsers) {
                if (!existingUsers.contains(user)) {
                    existingUsers.add(user);
                }
            }
            newUserIds = existingUsers.stream().map(User::getId).collect(Collectors.toSet());
            averageAmount = newAmount.divide(BigDecimal.valueOf(newUserIds.size()), 2, RoundingMode.HALF_UP);
        } else {
            newUserIds = expense.getUsers().stream().map(User::getId).collect(Collectors.toSet());
            averageAmount = newAmount.divide(BigDecimal.valueOf(newUserIds.size()), 2, RoundingMode.HALF_UP);
        }
        Set<Settlement> allSettlements = group.getSettlements();
        Set<Settlement> updatedSettlements = new HashSet<>();

        Set<Long> expenseUsersIds = expense.getUsers().stream().map(User::getId).collect(Collectors.toSet());
        BigDecimal size = BigDecimal.valueOf(expenseUsersIds.size());
        BigDecimal perUserOldAmount = expense.getAmount().divide(size, 2, RoundingMode.HALF_UP);

        // Managing amount

        for (Iterator<Settlement> iterator = allSettlements.iterator(); iterator.hasNext(); ) {
            Settlement settlement = iterator.next();

            // Remove amount of old expense
            System.out.println("Expense userIds : " + expenseUsersIds);
            if (expenseUsersIds.contains(settlement.getFromUser().getId()) && settlement.getToUser().equals(expenseOwner)) {
                // Subtract old amount
                System.out.println("substract amount to : " + settlement.getAmount() + " - " + (perUserOldAmount) + " for user : " + settlement.getFromUser().getId());

                if (settlement.getAmount().compareTo(perUserOldAmount) > 0) {
                    settlement.setAmount(settlement.getAmount().subtract(perUserOldAmount));

                } else {
                    settlement.setAmount(perUserOldAmount.subtract(settlement.getAmount()));
                }

                System.out.println("exense amount is : " + expense.getAmount() + " size of expenseUsers : " + size);
                System.out.println();
                if (settlement.getAmount().compareTo(BigDecimal.ZERO) == 0) {
                    iterator.remove(); // remove if zero
                }
            }

        }

        for (Iterator<Settlement> iterator = allSettlements.iterator(); iterator.hasNext(); ) {
            Settlement settlement = iterator.next();

            // Adding amount as per updated expense
            Long fromUserId = settlement.getFromUser().getId();
            boolean stillRelevant = newUserIds.contains(fromUserId) && settlement.getToUser().equals(expenseOwner);

            if (stillRelevant) {

                System.out.println("new amount added to : " + averageAmount + " + " + settlement.getAmount() + " for user : " + fromUserId);
                settlement.setAmount(averageAmount.add(settlement.getAmount()));

                newUserIds.remove(fromUserId);

            } else {
                iterator.remove(); // removes from group.getSettlements()
            }
        }
        expense.setAmount(newAmount);

        // Handle remaining new users
        Set<User> newUsers = Set.copyOf(userRepository.findAllById(newUserIds));
        for (User newUser : newUsers) {
            if (!settlementNeeded(group, newUser, expenseOwner, averageAmount, expense.getType())) {
                updatedSettlements.add(new Settlement(group, newUser, expenseOwner, averageAmount));
            }
        }

        expense.setUsers(existingUsers);
        group.getSettlements().addAll(updatedSettlements);
        groupRepository.save(group);
        expenseRepository.save(expense);
        unChangedFields.remove("expenseUserIds");

        return unChangedFields;
    }

    public Expense getExpense(Long expenseId) {
        return expenseRepository.findById(expenseId).orElseThrow(() -> new EntityNotFoundException("Expense not found ! at given id"));
    }

    // Using Transactional because : Could not initialize proxy
    @Transactional
    public boolean isOwner(Long expenseId) {
        Expense expense = expenseRepository.findById(expenseId).orElseThrow(() -> new EntityNotFoundException("Expense not found ! at deleteExpense."));
        return expense.getExpenseOwner().equals(friendService.getCurrentUser());
    }

    @Transactional
    public Slice<Expense> getAllExpenses(Long groupId, Pageable pageable) {

        Set<Expense> expenses = expenseRepository.findAllByGroupId(groupId);
        return Utils.toSlice(expenses, pageable);
    }

    @Transactional
    public void deleteExpense(Long expenseId) {

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new EntityNotFoundException("Expense not found"));
        Group group = expense.getGroup();
        BigDecimal perUserOldAmount = expense.getAmount();
        Set<Long> expenseUsersIds = expense.getUsers().stream().map(User::getId).collect(Collectors.toSet());
        User expenseOwner = expense.getExpenseOwner();
        expenseOwner.setCurrentBalance(expenseOwner.getCurrentBalance().add(expense.getAmount()));

        for (Iterator<Settlement> iterator = group.getSettlements().iterator(); iterator.hasNext(); ) {
            Settlement settlement = iterator.next();

            // Remove amount of old expense
            System.out.println("Expense userIds : " + expenseUsersIds);
            if (expenseUsersIds.contains(settlement.getFromUser().getId()) && settlement.getToUser().equals(expenseOwner)) {
                // Subtract old amount
                System.out.println("substract amount to : " + settlement.getAmount() + " - " + (perUserOldAmount) + " for user : " + settlement.getFromUser().getId());

                if (settlement.getAmount().compareTo(perUserOldAmount) > 0) {
                    settlement.setAmount(settlement.getAmount().subtract(perUserOldAmount));

                } else {
                    settlement.setAmount(perUserOldAmount.subtract(settlement.getAmount()));
                }

                if (settlement.getAmount().compareTo(BigDecimal.ZERO) == 0) {
                    iterator.remove(); // remove if zero
                }
            }
        }
        groupRepository.save(group);
        expenseRepository.deleteById(expenseId);
    }


    public boolean checkExpenesUsers(Set<Long> expenseUserIds, Group group) {
        if (expenseUserIds == null || group.getUsers() == null) {
            return false;
        }

        Set<Long> groupUserIds = group.getUsers().stream()
                .map(User::getId)
                .collect(Collectors.toSet());
        groupUserIds.add(group.getGroupOwner().getId());
        return groupUserIds.containsAll(expenseUserIds);
    }
}