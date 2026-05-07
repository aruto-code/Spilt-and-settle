package com.splitsettle.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a user of the application.
 * A user can belong to many groups and can be the payer on many expenses.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Email
    @Column(nullable = false, unique = true)
    private String email;

    // A user can be a member of many groups
    @ManyToMany(mappedBy = "members")
    private List<Group> groups = new ArrayList<>();

    // Expenses this user has paid for
    @OneToMany(mappedBy = "paidBy")
    private List<Expense> expensesPaid = new ArrayList<>();

    public User(String name, String email) {
        this.name = name;
        this.email = email;
    }
}
