package com.example.split.expense.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

}
