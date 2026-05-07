package com.splitsettle.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Tracks exactly how much one user owes for a specific expense.
 *
 * Example: Expense "Dinner ₹1200", split equally among 4 people.
 * → 4 ExpenseSplit records, each with shareAmount = 300.00
 *
 * If split is unequal (e.g. Rahul ate more), each split has a custom amount.
 * The sum of all splits must always equal the parent Expense amount.
 */
@Entity
@Table(name = "expense_splits")
@Getter
@Setter
@NoArgsConstructor
public class ExpenseSplit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Which expense this split belongs to
    @ManyToOne
    @JoinColumn(name = "expense_id", nullable = false)
    private Expense expense;

    // Which user owes this portion
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // How much this user owes for this expense
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal shareAmount;

    // Whether this user has already paid back their share
    @Column(nullable = false)
    private boolean settled = false;

    public ExpenseSplit(Expense expense, User user, BigDecimal shareAmount) {
        this.expense = expense;
        this.user = user;
        this.shareAmount = shareAmount;
    }
}
