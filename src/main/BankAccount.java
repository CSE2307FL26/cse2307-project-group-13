package main;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BankAccount {

    private double balance;
    private boolean frozen;
    private String ownerUsername;
    private String name; // Account name
    private final List<String> transactionHistory;
    private DailyWithdrawalLimit withdrawalLimit;
    private static final DateTimeFormatter TRANSACTION_FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");

    public BankAccount(String ownerUsername) {
        if (ownerUsername == null || ownerUsername.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "An account must have an owner.");
        }

        this.ownerUsername = ownerUsername.trim();
        this.balance = 0;
        this.frozen = false;
        this.name = "Unnamed";
        this.transactionHistory = new ArrayList<>();
        this.withdrawalLimit = new DailyWithdrawalLimit();
    }

    public BankAccount(String ownerUsername, String name, double balance, List<String> history) {
        this(ownerUsername);

        if (!Double.isFinite(balance) || balance < 0 || history == null) {
            throw new IllegalArgumentException("Invalid saved account.");
        }

        this.name = name;
        this.balance = balance;
        this.transactionHistory.addAll(history);
    }

    // Helper method to validate that the amount is positive and finite
    private void validatePositiveAmount(double amount, String errorMessage) {
        if (amount <= 0 || !Double.isFinite(amount)) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private void recordTransaction(String description) {
        String timestamp = LocalDateTime.now().format(TRANSACTION_FORMAT);
        transactionHistory.add(timestamp + " | " + description);
    }

    public void deposit(double amount) {
	ensureNotFrozen();
        validatePositiveAmount(amount, "Deposit amount must be positive.");
        this.balance += amount;
        recordTransaction(String.format("Deposit: +$%.2f", amount));
    }

    public double getBalance() {
        return this.balance;
    }

    public void withdraw(double amount) {
        ensureNotFrozen();
        validatePositiveAmount(amount, "Enter a positive withdrawal amount.");
        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient funds.");
        }
        withdrawalLimit.checkAllowed(amount);

        balance -= amount;
        withdrawalLimit.record(amount);
        recordTransaction(String.format("Withdrawal: -$%.2f", amount));
    }

    public void collectFee(double amount) {
        validatePositiveAmount(amount, "Fee must be positive.");
        if (amount > balance) {
            throw new IllegalArgumentException("Fee cannot exceed the balance.");
        }

        balance -= amount;
        recordTransaction(String.format("Fee: -$%.2f", amount));
    }

    // rate is a percent, so 5 means 5%
    public void addInterest(double rate) {
        validatePositiveAmount(rate, "Interest rate must be positive.");

        double interest = balance * rate / 100;
        balance += interest;
        recordTransaction(String.format("Interest: +$%.2f", interest));
    }

    public List<String> getTransactionHistory() {
        return transactionHistory;
    }

    public String getName() {
        return name;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public DailyWithdrawalLimit getWithdrawalLimit() {
        return withdrawalLimit;
    }

    public void restoreWithdrawalLimit(DailyWithdrawalLimit savedLimit) {
        this.withdrawalLimit = savedLimit;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Account name cannot be empty."
            );
        }

        this.name = name.trim();
    }

    public boolean isFrozen() {
        return frozen;
    }

    public void freeze() {
        frozen = true;
    }

    public void unfreeze() {
        frozen = false;
    }

    private void ensureNotFrozen() {
        if (frozen) {
            throw new IllegalStateException(
                    "This account is frozen."
            );
        }
    }
}
