package com.splitsettle.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * An Expense represents money that one person paid on behalf of a group.
 *
 * Example: Rahul paid ₹1200 for dinner. The group has 4 members.
 * Each member owes Rahul ₹300. This is stored as one Expense with
 * four ExpenseSplit records.
 *
 * Using BigDecimal (not double) for money — critical for financial accuracy.
 * Never use float/double for currency calculations.
 */
@Entity
@Table(name = "expenses")
@Getter
@Setter
@NoArgsConstructor
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String description;

    // BigDecimal for precise monetary arithmetic (no floating point errors)
    @NotNull
    @DecimalMin(value = "0.01")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    // The person who actually paid
    @ManyToOne
    @JoinColumn(name = "paid_by_user_id", nullable = false)
    private User paidBy;

    // Which group this expense belongs to
    @ManyToOne
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // How this expense is split among members
    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL)
    private List<ExpenseSplit> splits = new ArrayList<>();

    public Expense(String description, BigDecimal amount, User paidBy, Group group) {
        this.description = description;
        this.amount = amount;
        this.paidBy = paidBy;
        this.group = group;
    }
}
