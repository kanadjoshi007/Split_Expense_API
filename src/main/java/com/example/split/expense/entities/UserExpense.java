package com.example.split.expense.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name="user_expense")
@Data
@NoArgsConstructor
public class UserExpense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "expense_id")
    private Expense expense;

    @Column(name = "is_paid")
    private boolean isPaid;

    @Column(precision = 19, scale = 4)
    private BigDecimal amountOwed;

    // What the user has paid so far (e.g., ₹500.00)
    @Column(precision = 19, scale = 4)
    private BigDecimal amountPaid;

    public BigDecimal getAmountOwed() {
        return amountOwed.stripTrailingZeros();
    }
}
