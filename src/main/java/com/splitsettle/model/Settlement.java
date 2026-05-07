package com.splitsettle.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Records an actual payment from one user to another to clear a debt.
 *
 * This is the "ledger entry" — once the algorithm calculates who should pay
 * whom, each suggested payment can be recorded here when it actually happens.
 *
 * Think of this like a transaction record in a financial system.
 */
@Entity
@Table(name = "settlements")
@Getter
@Setter
@NoArgsConstructor
public class Settlement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Person who pays
    @ManyToOne
    @JoinColumn(name = "from_user_id", nullable = false)
    private User fromUser;

    // Person who receives
    @ManyToOne
    @JoinColumn(name = "to_user_id", nullable = false)
    private User toUser;

    @ManyToOne
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime settledAt = LocalDateTime.now();

    public Settlement(User fromUser, User toUser, Group group, BigDecimal amount) {
        this.fromUser = fromUser;
        this.toUser = toUser;
        this.group = group;
        this.amount = amount;
    }
}
