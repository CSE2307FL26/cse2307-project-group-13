package main;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class MainMenu {

    private static final int DEPOSIT_SELECTION = 1;
    private static final int OPEN_ACCOUNT_SELECTION = 2;
    private static final int CHECK_BALANCE_SELECTION = 3;
    private static final int CLOSE_ACCOUNT_SELECTION = 4;
    private static final int WITHDRAW_SELECTION = 5;
    private static final int TRANSFER_SELECTION = 6;
    private static final int SHOW_HISTORY_SELECTION = 7;
    private static final int COLLECT_FEE_SELECTION = 8;
    private static final int ADD_INTEREST_SELECTION = 9;
    private static final int VIEW_ALL_BALANCES_SELECTION = 10;
    private static final int NAME_ACCOUNT_SELECTION = 11;
    private static final int EXIT_SELECTION = 12;
    private static final int MAX_SELECTION = EXIT_SELECTION;

    private Bank bank;
    private User currentUser;
    private Scanner keyboardInput;

    public MainMenu(Bank bank, User currentUser, Scanner keyboardInput) {
        this.bank = bank;
        this.currentUser = currentUser;
        this.keyboardInput = keyboardInput;
    }

    public void displayOptions() {
        System.out.println(DEPOSIT_SELECTION + ". Make a deposit");
        System.out.println(OPEN_ACCOUNT_SELECTION + ". Open a new account");
        System.out.println(CHECK_BALANCE_SELECTION + ". Check an account balance");
        System.out.println(CLOSE_ACCOUNT_SELECTION + ". Close an account");
        System.out.println(WITHDRAW_SELECTION + ". Withdraw funds");
        System.out.println(TRANSFER_SELECTION + ". Transfer between accounts");
        System.out.println(SHOW_HISTORY_SELECTION + ". Show transaction history");
        if (currentUser.isAdmin()) {
            System.out.println(COLLECT_FEE_SELECTION + ". Collect a fee (admin)");
            System.out.println(ADD_INTEREST_SELECTION + ". Add an interest payment (admin)");
            System.out.println(VIEW_ALL_BALANCES_SELECTION + ". View all accounts and balances (admin)");
        }
        System.out.println(NAME_ACCOUNT_SELECTION + ". Give an account a name");
        System.out.println(EXIT_SELECTION + ". Log out");

    }

    private String readLine(String prompt) {
        System.out.println(prompt);
        return keyboardInput.nextLine().trim();
    }

    private int readInteger(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private double readPositiveNumber(String prompt) {
        while (true) {
            try {
                double number = Double.parseDouble(readLine(prompt));
                if (number <= 0 || !Double.isFinite(number)) {
                    System.out.println("Please enter a positive number.");
                    continue;
                }
                return number;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a positive number.");
            }
        }
    }

    private void requireAdmin() {
        if (!currentUser.isAdmin()) {
            throw new IllegalStateException(
                    "Administrator access required.");
        }
    }

    public int getUserSelection(int max) {
        int selection = -1;
        while (true) {
            selection = readInteger("Please make a selection: ");
            if (selection < 1 || selection > max) {
                System.out.println("Invalid input. Please enter a number between 1 and " + max + ".");
            } else {
                return selection;
            }
        }
    }

    public void processInput(int selection) {
        try {
            switch (selection) {
                case DEPOSIT_SELECTION ->
                    performDeposit();
                case OPEN_ACCOUNT_SELECTION ->
                    performOpenAccount();
                case CHECK_BALANCE_SELECTION ->
                    performCheckBalance();
                case CLOSE_ACCOUNT_SELECTION ->
                    performCloseAccount();
                case WITHDRAW_SELECTION ->
                    performWithdraw();
                case TRANSFER_SELECTION ->
                    performTransfer();
                case SHOW_HISTORY_SELECTION ->
                    performShowHistory();
                case COLLECT_FEE_SELECTION ->
                    performCollectFee();
                case ADD_INTEREST_SELECTION ->
                    performAddInterest();
                case VIEW_ALL_BALANCES_SELECTION ->
                    performViewAllBalances();
                case NAME_ACCOUNT_SELECTION ->
                    performNameAccount();
            }
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public int selectAccountNumber() {
        Set<Integer> accountNumbers = bank.getAccountNumbers(currentUser);
        if (accountNumbers.isEmpty()) {
            throw new IllegalStateException(
                    "No accounts available. Open a new account first.");
        }

        System.out.println("Your accounts:");

        for (int accountNumber : accountNumbers) {
            System.out.println(accountNumber + ". "
                    + bank.getAccount(accountNumber).getName());
        }

        while (true) {
            int accountNumber = readInteger("Enter an account number: ");
            if (accountNumbers.contains(accountNumber)) {
                return accountNumber;
            }
            System.out.println("That account number does not exist. Please try again.");
        }
    }

    public void performDeposit() {
        BankAccount account = bank.getAccount(selectAccountNumber());
        double depositAmount = readPositiveNumber("How much would you like to deposit: ");
        account.deposit(depositAmount);
        System.out.printf("Deposited $%.2f%n", depositAmount);
    }

    public void performOpenAccount() {
        int accountNumber = bank.openAccount(currentUser);
        System.out.println("Opened new account #" + accountNumber);
    }

    public void performCheckBalance() {
        int accountNumber = selectAccountNumber();
        System.out.printf("Account #%d balance: $%.2f%n", accountNumber, bank.getBalance(accountNumber));
    }

    public void performCloseAccount() {
        int accountNumber = selectAccountNumber();

        try {
            bank.closeAccount(accountNumber);
            System.out.println("Account #" + accountNumber + " has been closed successfully.");
        } catch (IllegalStateException e) {
            System.out.println("Cannot close account: " + e.getMessage());
        }
    }

    public void performWithdraw() {
        int accountNumber = selectAccountNumber();
        BankAccount account = bank.getAccount(accountNumber);

        double withdrawAmount = readPositiveNumber("How much would you like to withdraw: ");
        try {
            account.withdraw(withdrawAmount);
            System.out.println("Successfully withdrew $" + withdrawAmount + " from account #" + accountNumber);
        } catch (IllegalArgumentException e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
        }
    }

    public void performTransfer() {
        System.out.println("Transfer from:");
        int fromAccountNumber = selectAccountNumber();

        System.out.println("Transfer to:");
        int toAccountNumber = selectAccountNumber();

        double transferAmount = readPositiveNumber("How much would you like to transfer: ");
        try {
            bank.transfer(fromAccountNumber, toAccountNumber, transferAmount);
            System.out.printf("Transferred $%.2f from account #%d to account #%d%n",
                    transferAmount, fromAccountNumber, toAccountNumber);
        } catch (IllegalArgumentException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    public void performShowHistory() {
        int accountNumber = selectAccountNumber();
        List<String> history = bank.getAccount(accountNumber).getTransactionHistory();

        System.out.println("Transaction history for account #" + accountNumber + ":");
        if (history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (String transaction : history) {
            System.out.println(transaction);
        }
    }

    public void performCollectFee() {
        requireAdmin();
        int accountNumber = selectAccountNumber();
        double feeAmount = readPositiveNumber("Enter the fee amount to collect: ");
        try {
            bank.getAccount(accountNumber).collectFee(feeAmount);
            System.out.printf("Collected $%.2f fee from account #%d%n", feeAmount, accountNumber);
        } catch (IllegalArgumentException e) {
            System.out.println("Fee failed: " + e.getMessage());
        }
    }

    public void performAddInterest() {
        requireAdmin();
        int accountNumber = selectAccountNumber();
        double rate = readPositiveNumber("Enter the interest rate (%): ");
        try {
            bank.getAccount(accountNumber).addInterest(rate);
            System.out.printf("Account #%d balance: $%.2f%n", accountNumber, bank.getBalance(accountNumber));
        } catch (IllegalArgumentException e) {
            System.out.println("Interest failed: " + e.getMessage());
        }
    }

    public void performViewAllBalances() {
        requireAdmin();
        Map<Integer, Double> balances = bank.getAllAccountBalances();

        if (balances.isEmpty()) {
            System.out.println("No accounts available.");
            return;
        }

        System.out.println("All accounts and balances:");

        for (Map.Entry<Integer, Double> entry : balances.entrySet()) {
            System.out.printf("Account #%d: $%.2f%n",
                    entry.getKey(), entry.getValue());
        }

    }

    public void performNameAccount() {
        int accountNumber = selectAccountNumber();

        String name = readLine("Enter a name for account #" + accountNumber + ": ");

        try {
            bank.getAccount(accountNumber).setName(name);
            System.out.println("Account #" + accountNumber
                    + " is now named " + bank.getAccount(accountNumber).getName());
        } catch (IllegalArgumentException e) {
            System.out.println("Could not name account: " + e.getMessage());
        }
    }

    public void run() {
        int selection = -1;
        while (selection != EXIT_SELECTION) {
            displayOptions();
            selection = getUserSelection(MAX_SELECTION);
            processInput(selection);
        }
    }

    public static void main(String[] args) {
        new LoginMenu().run();
    }

}
