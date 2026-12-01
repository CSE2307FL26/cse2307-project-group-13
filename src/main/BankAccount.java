package main;

import java.util.ArrayList;
import java.util.List;

public class BankAccount {

    private double balance;
    private String name;
    private final List<String> transactionHistory;

    public BankAccount() {
        this.balance = 0;
        this.name = "Unnamed";
        transactionHistory = new ArrayList<>();
    }

    // Helper method to validate that the amount is positive and finite
    private void validatePositiveAmount(double amount, String errorMessage) {
        if (amount <= 0 || !Double.isFinite(amount)) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public void deposit(double amount) {
        validatePositiveAmount(amount, "Deposit amount must be positive.");
        this.balance += amount;
        transactionHistory.add(String.format("Deposit: +$%.2f", amount));
    }

    public double getBalance() {
        return this.balance;
    }

    public void withdraw(double amount) {
        validatePositiveAmount(amount, "Enter a positive withdrawal amount.");
        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient funds.");
        }

        balance -= amount;
        transactionHistory.add(String.format("Withdrawal: -$%.2f", amount));
    }

    public void collectFee(double amount) {
        validatePositiveAmount(amount, "Fee must be positive.");
        if (amount > balance) {
            throw new IllegalArgumentException("Fee cannot exceed the balance.");
        }

        balance -= amount;
        transactionHistory.add(String.format("Fee: -$%.2f", amount));
    }

    // rate is a percent, so 5 means 5%
    public void addInterest(double rate) {
        validatePositiveAmount(rate, "Interest rate must be positive.");

        double interest = balance * rate / 100;
        balance += interest;
        transactionHistory.add(String.format("Interest: +$%.2f", interest));
    }

    public List<String> getTransactionHistory() {
        return transactionHistory;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Account name cannot be empty."
            );
        }

        this.name = name.trim();
    }

}
