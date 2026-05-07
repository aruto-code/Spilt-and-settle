package com.splitsettle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Split & Settle application.
 *
 * Split & Settle is a group expense manager that lets friends create groups,
 * log shared expenses, and calculates the MINIMUM number of payments needed
 * for everyone to settle up — instead of everyone paying everyone else back.
 *
 * Example: 5 friends on a trip. Instead of 10 back-and-forth transactions,
 * the debt simplification algorithm finds 4 transactions that clear all debts.
 */
@SpringBootApplication
public class SplitAndSettleApplication {

    public static void main(String[] args) {
        SpringApplication.run(SplitAndSettleApplication.class, args);
    }
}
