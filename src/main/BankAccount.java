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

    public void deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
            transactionHistory.add(String.format("Deposit: +$%.2f", amount));
        } else {
            throw new IllegalArgumentException();
        }
    }

    public double getBalance() {
        return this.balance;
    }

    public void withdraw(double amount) {
        if (amount <= 0 || !Double.isFinite(amount)) {
            throw new IllegalArgumentException("Enter a positive withdrawal amount.");
        }
        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient funds.");
        }

        balance -= amount;
        transactionHistory.add(String.format("Withdrawal: -$%.2f", amount));
    }

    public void collectFee(double amount) {
        if (amount <= 0 || amount > balance) {
            throw new IllegalArgumentException("Fee must be positive and no more than the balance.");
        }

        balance -= amount;
        transactionHistory.add(String.format("Fee: -$%.2f", amount));
    }

    // rate is a percent, so 5 means 5%
    public void addInterest(double rate) {
        if (rate <= 0) {
            throw new IllegalArgumentException("Interest rate must be positive.");
        }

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
