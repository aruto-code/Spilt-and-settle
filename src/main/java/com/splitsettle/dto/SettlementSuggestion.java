package com.splitsettle.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * The response from GET /api/groups/{id}/settle
 *
 * Contains the minimum list of payments needed to clear all debts in the group.
 *
 * Example response:
 * {
 *   "totalTransactionsNeeded": 3,
 *   "payments": [
 *     { "from": "Rahul", "to": "Priya", "amount": 450.00 },
 *     { "from": "Arjun", "to": "Priya", "amount": 200.00 },
 *     { "from": "Arjun", "to": "Rahul", "amount": 150.00 }
 *   ]
 * }
 */
@Data
@AllArgsConstructor
public class SettlementSuggestion {
    private int totalTransactionsNeeded;
    private List<Payment> payments;

    @Data
    @AllArgsConstructor
    public static class Payment {
        private Long fromUserId;
        private String fromUserName;
        private Long toUserId;
        private String toUserName;
        private BigDecimal amount;
    }
}
