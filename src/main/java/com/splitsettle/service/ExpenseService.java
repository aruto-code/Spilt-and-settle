package com.splitsettle.service;

import com.splitsettle.dto.CreateExpenseRequest;
import com.splitsettle.dto.SettlementSuggestion;
import com.splitsettle.exception.BadRequestException;
import com.splitsettle.exception.ResourceNotFoundException;
import com.splitsettle.model.*;
import com.splitsettle.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles the business logic for creating expenses and calculating settlements.
 *
 * @Transactional ensures that if anything fails halfway through (e.g. saving splits),
 * the entire operation is rolled back. Critical for financial data integrity.
 */
@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final DebtSimplificationService debtSimplificationService;

    /**
     * Creates a new expense and calculates how it should be split.
     * If no custom splits provided, splits equally among all group members.
     */
    @Transactional
    public Expense createExpense(CreateExpenseRequest request) {
        // Fetch and validate the group
        Group group = groupRepository.findById(request.getGroupId())
                .orElseThrow(() -> new ResourceNotFoundException("Group not found: " + request.getGroupId()));

        // Fetch and validate the payer
        User paidBy = userRepository.findById(request.getPaidByUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.getPaidByUserId()));

        // Payer must be in the group
        if (!group.getMembers().contains(paidBy)) {
            throw new BadRequestException("User " + paidBy.getName() + " is not a member of this group");
        }

        // Create the expense
        Expense expense = new Expense(request.getDescription(), request.getAmount(), paidBy, group);

        // Determine splits
        List<ExpenseSplit> splits;
        if (request.getCustomSplits() == null || request.getCustomSplits().isEmpty()) {
            splits = splitEqually(expense, group.getMembers());
        } else {
            splits = splitCustom(expense, request.getCustomSplits(), group);
        }
        expense.setSplits(splits);

        return expenseRepository.save(expense);
    }

    /**
     * Splits an expense equally among all group members.
     * Uses integer division carefully to avoid rounding errors.
     */
    private List<ExpenseSplit> splitEqually(Expense expense, List<User> members) {
        int count = members.size();
        // Divide and round to 2 decimal places
        BigDecimal share = expense.getAmount()
                .divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);

        return members.stream()
                .map(member -> new ExpenseSplit(expense, member, share))
                .toList();
    }

    /**
     * Splits an expense with custom amounts.
     * Validates that the custom amounts sum to the total expense amount.
     */
    private List<ExpenseSplit> splitCustom(
            Expense expense,
            List<CreateExpenseRequest.SplitEntry> customSplits,
            Group group) {

        // Validate: sum of custom splits must equal total amount
        BigDecimal total = customSplits.stream()
                .map(s -> s.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (total.compareTo(expense.getAmount()) != 0) {
            throw new BadRequestException(
                "Custom split amounts (" + total + ") must equal expense total (" + expense.getAmount() + ")"
            );
        }

        return customSplits.stream().map(entry -> {
            User user = userRepository.findById(entry.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + entry.getUserId()));
            if (!group.getMembers().contains(user)) {
                throw new BadRequestException(user.getName() + " is not in this group");
            }
            return new ExpenseSplit(expense, user, entry.getAmount());
        }).toList();
    }

    /**
     * Calculates net balances for each group member, then runs the simplification algorithm.
     *
     * Net balance = total paid by this user - total owed by this user
     * Positive = they are owed money (creditor)
     * Negative = they owe money (debtor)
     */
    public SettlementSuggestion calculateSettlements(Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found: " + groupId));

        List<Expense> expenses = expenseRepository.findByGroupId(groupId);

        // Build net balance map: userId → net amount
        Map<User, BigDecimal> netBalances = new HashMap<>();

        // Initialize everyone to 0
        for (User member : group.getMembers()) {
            netBalances.put(member, BigDecimal.ZERO);
        }

        // Process every expense
        for (Expense expense : expenses) {
            User payer = expense.getPaidBy();

            // Payer's balance increases by the full amount (they paid for everyone)
            netBalances.merge(payer, expense.getAmount(), BigDecimal::add);

            // Each participant's balance decreases by their share
            for (ExpenseSplit split : expense.getSplits()) {
                if (!split.isSettled()) {
                    netBalances.merge(split.getUser(), split.getShareAmount().negate(), BigDecimal::add);
                }
            }
        }

        // Hand off to the algorithm
        return debtSimplificationService.simplify(netBalances);
    }

    public List<Expense> getExpensesByGroup(Long groupId) {
        return expenseRepository.findByGroupId(groupId);
    }
}
