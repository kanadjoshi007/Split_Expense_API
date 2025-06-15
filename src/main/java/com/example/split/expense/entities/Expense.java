package com.example.split.expense.entities;

import com.example.split.expense.annotations.EnumValidation;
import com.example.split.expense.enums.ExpenseType;
import com.example.split.expense.views.ExpenseGroupView;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "expense", indexes = {
        @Index(name = "idx_expense_owner", columnList = "expense_owner_id"),
        @Index(name = "idx_expense_group", columnList = "group_id"),
})
@Data
@NoArgsConstructor
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Description cannot be blank")
    private String description;

    @EnumValidation(enumClass = ExpenseType.class, message = "Type of Expense must be EXPENSE_TYPE or PAYMENT_TYPE")
    private ExpenseType type;

    @Positive(message = "Amount must be positive")
    @NotNull(message = "Amount cannot be null")
    private BigDecimal amount;

    @NotNull
    @OneToOne(fetch = FetchType.LAZY)
    private User expenseOwner;

    @JsonView(ExpenseGroupView.WithGruopDetails.class)
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    private Group group;

    @JsonView(ExpenseGroupView.WithGruopDetails.class)
    @NotNull
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Settlement> settlements;

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
