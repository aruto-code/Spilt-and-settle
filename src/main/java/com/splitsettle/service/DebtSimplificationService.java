package com.splitsettle.service;

import com.splitsettle.dto.SettlementSuggestion;
import com.splitsettle.dto.SettlementSuggestion.Payment;
import com.splitsettle.model.User;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * THE CORE ALGORITHM: Debt Simplification via Net Balance Reduction
 *
 * ─── The Problem ────────────────────────────────────────────────────────────
 * 5 friends go on a trip. Each person pays for different things:
 *   - Rahul   paid ₹1200 for hotel (everyone shares equally = ₹240 each)
 *   - Priya   paid ₹600  for dinner (everyone shares equally = ₹120 each)
 *   - Arjun   paid ₹300  for fuel   (everyone shares equally = ₹60 each)
 *
 * Naively, you'd calculate: Rahul is owed by everyone, Priya is owed by everyone,
 * Arjun is owed by everyone → up to 12 separate transactions.
 *
 * ─── The Insight ────────────────────────────────────────────────────────────
 * Instead of tracking individual debts, compute each person's NET BALANCE:
 *
 *   net_balance = total_paid - total_owed
 *
 * If net > 0: this person overpaid → they should RECEIVE money
 * If net < 0: this person underpaid → they should PAY money
 * If net = 0: perfectly settled already
 *
 * Then: match the person who owes the MOST with the person who is owed the MOST.
 * One payment clears (at least) one person's debt completely.
 * Repeat until all balances are zero.
 *
 * ─── Result ─────────────────────────────────────────────────────────────────
 * For N people, we need at most N-1 transactions (instead of N*(N-1)/2).
 * 5 people → at most 4 payments instead of 20.
 *
 * This is the same algorithm used by Splitwise.
 */
@Service
public class DebtSimplificationService {

    /**
     * Given a map of userID → net balance, returns the minimum set of payments.
     *
     * @param balances  Map of User → net balance (positive = owed money, negative = owes money)
     * @return          List of Payment objects: who pays whom how much
     */
    public SettlementSuggestion simplify(Map<User, BigDecimal> balances) {
        // Separate into creditors (net > 0, should receive) and debtors (net < 0, should pay)
        // Use PriorityQueues so we always process the largest amounts first
        PriorityQueue<UserBalance> creditors = new PriorityQueue<>(
                Comparator.comparing(UserBalance::amount).reversed()  // largest credit first
        );
        PriorityQueue<UserBalance> debtors = new PriorityQueue<>(
                Comparator.comparing(ub -> ub.amount().abs())         // largest debt first
        );

        for (Map.Entry<User, BigDecimal> entry : balances.entrySet()) {
            BigDecimal net = entry.getValue().setScale(2, RoundingMode.HALF_UP);
            if (net.compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(new UserBalance(entry.getKey(), net));
            } else if (net.compareTo(BigDecimal.ZERO) < 0) {
                debtors.add(new UserBalance(entry.getKey(), net.abs()));
            }
            // net == 0: person already balanced, skip
        }

        List<Payment> payments = new ArrayList<>();

        // Greedy matching: pair the biggest debtor with the biggest creditor
        while (!debtors.isEmpty() && !creditors.isEmpty()) {
            UserBalance debtor   = debtors.poll();    // person who owes most
            UserBalance creditor = creditors.poll();  // person owed most

            // The payment is the smaller of the two amounts
            BigDecimal paymentAmount = debtor.amount().min(creditor.amount());

            // Record this payment
            payments.add(new Payment(
                    debtor.user().getId(),
                    debtor.user().getName(),
                    creditor.user().getId(),
                    creditor.user().getName(),
                    paymentAmount
            ));

            // Calculate remaining balances after this payment
            BigDecimal remainingDebt   = debtor.amount().subtract(paymentAmount);
            BigDecimal remainingCredit = creditor.amount().subtract(paymentAmount);

            // If debtor still owes money, put them back in the queue
            if (remainingDebt.compareTo(BigDecimal.ZERO) > 0) {
                debtors.add(new UserBalance(debtor.user(), remainingDebt));
            }
            // If creditor is still owed money, put them back in the queue
            if (remainingCredit.compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(new UserBalance(creditor.user(), remainingCredit));
            }
        }

        return new SettlementSuggestion(payments.size(), payments);
    }

    // Simple record to hold a user + their balance amount
    private record UserBalance(User user, BigDecimal amount) {}
}
