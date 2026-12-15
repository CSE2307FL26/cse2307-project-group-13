package main;

import java.util.Set;

public class AccountSelector {

    private final Bank bank;
    private final User currentUser;
    private final InputReader input;

    public AccountSelector(Bank bank, User currentUser, InputReader input) {
        this.bank = bank;
        this.currentUser = currentUser;
        this.input = input;
    }

    public int selectAccountNumber() {
        Set<Integer> accountNumbers = bank.getAccountNumbers(currentUser);
        if (accountNumbers.isEmpty()) {
            throw new IllegalStateException("No accounts available. Open a new account first.");
        }

        printAccounts(accountNumbers);
        return readAccountNumber(accountNumbers);
    }

    private void printAccounts(Set<Integer> accountNumbers) {
        System.out.println("Your accounts:");
        for (int accountNumber : accountNumbers) {
            System.out.println(accountNumber + ". " + bank.getAccount(accountNumber).getName());
        }
    }

    private int readAccountNumber(Set<Integer> accountNumbers) {
        while (true) {
            int accountNumber = input.readInteger("Enter an account number: ");
            if (accountNumbers.contains(accountNumber)) {
                return accountNumber;
            }
            System.out.println("That account number does not exist. Please try again.");
        }
    }
}
