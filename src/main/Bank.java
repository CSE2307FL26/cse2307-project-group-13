package main;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class Bank {

    private Map<Integer, BankAccount> accounts;
    private int nextAccountNumber;

    public Bank() {
        this.accounts = new LinkedHashMap<>();
        this.nextAccountNumber = 1;
    }

    public Bank(Map<Integer, BankAccount> savedAccounts, int nextNumber) {
        this();

        if (savedAccounts == null || nextNumber < 1) {
            throw new IllegalArgumentException("Invalid saved bank.");
        }

        this.accounts = new LinkedHashMap<>(savedAccounts);
        this.nextAccountNumber = nextNumber;
    }

    public int openAccount(User user) {
        int accountNumber = nextAccountNumber;
        accounts.put(accountNumber, new BankAccount(user.getUsername()));
        nextAccountNumber++;
        return accountNumber;
    }

    public boolean hasAccount(int accountNumber) {
        return accounts.containsKey(accountNumber);
    }

    public BankAccount getAccount(int accountNumber) {
        if (!hasAccount(accountNumber)) {
            throw new IllegalArgumentException("Account number " + accountNumber + " does not exist.");
        }
        return accounts.get(accountNumber);
    }

    public double getBalance(int accountNumber) {
        return getAccount(accountNumber).getBalance();
    }

    public Set<Integer> getAccountNumbers(User user) {
        Set<Integer> visibleAccounts = new LinkedHashSet<>();

        for (int accountNumber : accounts.keySet()) {
            BankAccount account = accounts.get(accountNumber);

            boolean isOwner = user.getUsername().equals(account.getOwnerUsername());

            if (user.isAdmin() || isOwner) {
                visibleAccounts.add(accountNumber);
            }
        }

        return visibleAccounts;
    }

    public Map<Integer, BankAccount> getAccounts() {
        return accounts;
    }

    public void closeAccount(int accountNumber) {
        BankAccount account = getAccount(accountNumber);

        if (account.getBalance() != 0) {
            throw new IllegalStateException(
                    "Account still has money. Please withdraw or transfer it first."
            );
        }

        accounts.remove(accountNumber);

    }

    public void transfer(int fromAccountNumber, int toAccountNumber, double amount) {
        if (fromAccountNumber == toAccountNumber) {
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        }

        BankAccount fromAccount = getAccount(fromAccountNumber);
        BankAccount toAccount = getAccount(toAccountNumber);

        if (fromAccount.isFrozen() || toAccount.isFrozen()) {
            throw new IllegalStateException(
                    "Cannot transfer money to or from a frozen account."
            );
        }

        fromAccount.withdraw(amount);
        toAccount.deposit(amount);
    }


    public Map<Integer, Double> getAllAccountBalances() {
        Map<Integer, Double> balances = new LinkedHashMap<>();

        for (int accountNumber : accounts.keySet()) {
            balances.put(accountNumber, accounts.get(accountNumber).getBalance());
        }

        return balances;
    }

    public int getNextAccountNumber() {
        return nextAccountNumber;
    }


    public double getTotalBankBalance() {
        double total = 0;

        for (BankAccount account : accounts.values()) {
            total += account.getBalance();
        }

        return total;
    }

}
