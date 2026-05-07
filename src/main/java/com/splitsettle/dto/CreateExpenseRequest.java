package com.splitsettle.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * Used when logging a new expense via POST /api/expenses
 *
 * splitAmounts: optional. If null, the amount is split equally.
 * If provided, must be a list of {userId, amount} pairs that sum to total amount.
 */
@Data
public class CreateExpenseRequest {
    @NotBlank
    public String description;

    @NotNull
    @DecimalMin("0.01")
    public BigDecimal amount;

    @NotNull
    public Long groupId;

    @NotNull
    public Long paidByUserId;

    // Optional: custom split. Null = split equally among all group members.
    public List<SplitEntry> customSplits;

    @Data
    public static class SplitEntry {
        public Long userId;
        public BigDecimal amount;
    }
}
