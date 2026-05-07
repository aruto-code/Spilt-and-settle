package com.splitsettle.service;

import com.splitsettle.dto.SettlementSuggestion;
import com.splitsettle.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for the DebtSimplificationService.
 *
 * These tests verify the core algorithm in isolation — no database, no Spring context.
 * This is fast, reliable, and exactly what FNZ means by "unit tests to ensure quality gateways."
 *
 * We test the algorithm against hand-calculated scenarios so we can verify correctness.
 */
class DebtSimplificationServiceTest {

    private DebtSimplificationService service;

    // Reusable test users
    private User rahul, priya, arjun, sara, dev;

    @BeforeEach
    void setUp() {
        service = new DebtSimplificationService();

        // Create users with IDs set manually (since no DB in unit tests)
        rahul = createUser(1L, "Rahul");
        priya = createUser(2L, "Priya");
        arjun = createUser(3L, "Arjun");
        sara  = createUser(4L, "Sara");
        dev   = createUser(5L, "Dev");
    }

    @Test
    @DisplayName("Already balanced group produces zero transactions")
    void testAlreadyBalanced() {
        // All net balances are zero — no one owes anyone anything
        Map<User, BigDecimal> balances = new HashMap<>();
        balances.put(rahul, BigDecimal.ZERO);
        balances.put(priya, BigDecimal.ZERO);

        SettlementSuggestion result = service.simplify(balances);

        assertThat(result.getPayments()).isEmpty();
        assertThat(result.getTotalTransactionsNeeded()).isEqualTo(0);
    }

    @Test
    @DisplayName("Simple two-person debt: A owes B ₹500")
    void testTwoPersonDebt() {
        // Rahul is owed ₹500, Priya owes ₹500
        Map<User, BigDecimal> balances = new HashMap<>();
        balances.put(rahul, new BigDecimal("500.00"));   // creditor
        balances.put(priya, new BigDecimal("-500.00"));  // debtor

        SettlementSuggestion result = service.simplify(balances);

        assertThat(result.getTotalTransactionsNeeded()).isEqualTo(1);
        assertThat(result.getPayments()).hasSize(1);

        SettlementSuggestion.Payment payment = result.getPayments().get(0);
        assertThat(payment.getFromUserId()).isEqualTo(priya.getId());   // Priya pays
        assertThat(payment.getToUserId()).isEqualTo(rahul.getId());     // Rahul receives
        assertThat(payment.getAmount()).isEqualByComparingTo("500.00");
    }

    @Test
    @DisplayName("Three people: algorithm finds fewer transactions than naive approach")
    void testThreePeopleSimplification() {
        /**
         * Scenario:
         *   Rahul is owed ₹800 net (paid for hotel)
         *   Priya owes ₹300 net (didn't pay much)
         *   Arjun owes ₹500 net (didn't pay much)
         *
         * Naive: Priya→Rahul ₹300, Arjun→Rahul ₹500 = 2 transactions
         * Algorithm: same result — 2 transactions (already optimal for 3 people)
         */
        Map<User, BigDecimal> balances = new HashMap<>();
        balances.put(rahul, new BigDecimal("800.00"));
        balances.put(priya, new BigDecimal("-300.00"));
        balances.put(arjun, new BigDecimal("-500.00"));

        SettlementSuggestion result = service.simplify(balances);

        // Should need only 2 transactions, not 3 or more
        assertThat(result.getTotalTransactionsNeeded()).isEqualTo(2);

        // Total money flowing should equal total owed
        BigDecimal totalFlow = result.getPayments().stream()
                .map(SettlementSuggestion.Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(totalFlow).isEqualByComparingTo("800.00");
    }

    @Test
    @DisplayName("Five people trip: algorithm reduces 10 potential transactions to 4")
    void testFivePeopleTrip() {
        /**
         * Classic group trip scenario.
         * Net balances (positive = owed money, negative = owes money):
         *   Rahul: +600  (overpaid)
         *   Priya: +400  (overpaid)
         *   Arjun: -350  (underpaid)
         *   Sara:  -400  (underpaid)
         *   Dev:   -250  (underpaid)
         *
         * Sum must equal 0: 600 + 400 - 350 - 400 - 250 = 0 ✓
         *
         * Naive approach: up to 4*2 = 8 transactions
         * Algorithm: at most 4 transactions (N-1 for N people)
         */
        Map<User, BigDecimal> balances = new HashMap<>();
        balances.put(rahul, new BigDecimal("600.00"));
        balances.put(priya, new BigDecimal("400.00"));
        balances.put(arjun, new BigDecimal("-350.00"));
        balances.put(sara,  new BigDecimal("-400.00"));
        balances.put(dev,   new BigDecimal("-250.00"));

        SettlementSuggestion result = service.simplify(balances);

        // Must use fewer transactions than naive (which would be up to 8)
        assertThat(result.getTotalTransactionsNeeded()).isLessThanOrEqualTo(4);

        // All payments must be positive amounts
        result.getPayments().forEach(p ->
            assertThat(p.getAmount()).isGreaterThan(BigDecimal.ZERO)
        );

        // Total money paid out must equal total credit in the system
        BigDecimal totalPaid = result.getPayments().stream()
                .map(SettlementSuggestion.Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(totalPaid).isEqualByComparingTo("1000.00"); // 600+400 = 1000
    }

    @Test
    @DisplayName("Single debtor, multiple creditors")
    void testOneDebtorMultipleCreditors() {
        // Dev owes everyone — common scenario when someone forgets to chip in
        Map<User, BigDecimal> balances = new HashMap<>();
        balances.put(rahul, new BigDecimal("200.00"));
        balances.put(priya, new BigDecimal("300.00"));
        balances.put(dev,   new BigDecimal("-500.00"));

        SettlementSuggestion result = service.simplify(balances);

        // Dev needs to make 2 payments (one to each creditor)
        assertThat(result.getTotalTransactionsNeeded()).isEqualTo(2);

        // Every payment must come FROM Dev
        result.getPayments().forEach(p ->
            assertThat(p.getFromUserId()).isEqualTo(dev.getId())
        );
    }

    // Helper: creates a User with an ID (bypassing JPA since this is a unit test)
    private User createUser(Long id, String name) {
        User user = new User(name, name.toLowerCase() + "@test.com");
        // Use reflection to set the private ID field
        try {
            var field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(user, id);
        } catch (Exception e) {
            throw new RuntimeException("Could not set user id in test", e);
        }
        return user;
    }
}
