package main;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class MainMenu {

    private static final int DEPOSIT_SELECTION = 1;
    private static final int OPEN_ACCOUNT_SELECTION = 2;
    private static final int CHECK_BALANCE_SELECTION = 3;
    private static final int CLOSE_ACCOUNT_SELECTION = 4;
    private static final int WITHDRAW_SELECTION = 5;
    private static final int TRANSFER_SELECTION = 6;
    private static final int SHOW_HISTORY_SELECTION = 7;
    private static final int NAME_ACCOUNT_SELECTION = 8;
    private static final int WITHDRAWAL_LIMIT_SELECTION = 9;
    private static final int CHANGE_PASSWORD_SELECTION = 13;
    private static final int LOGOUT_SELECTION = 15;
    private static final int MAX_SELECTION = LOGOUT_SELECTION;

    private final BankStorage storage;
    private final Bank bank;
    private final User currentUser;
    private final InputReader input;
    private final AccountSelector accountSelector;
    private final AdminMenu adminMenu;

    public MainMenu(BankStorage storage, User currentUser, InputReader input) {
        this.storage = storage;
        this.bank = storage.getBank();
        this.currentUser = currentUser;
        this.input = input;
        this.accountSelector = new AccountSelector(bank, currentUser, input);
        this.adminMenu = new AdminMenu(bank, currentUser, input, accountSelector);
    }

    public void displayOptions() {
        System.out.println(DEPOSIT_SELECTION + ". Make a deposit");
        System.out.println(OPEN_ACCOUNT_SELECTION + ". Open a new account");
        System.out.println(CHECK_BALANCE_SELECTION + ". Check an account balance");
        System.out.println(CLOSE_ACCOUNT_SELECTION + ". Close an account");
        System.out.println(WITHDRAW_SELECTION + ". Withdraw funds");
        System.out.println(TRANSFER_SELECTION + ". Transfer money to any account");
        System.out.println(SHOW_HISTORY_SELECTION + ". Show transaction history");
        System.out.println(NAME_ACCOUNT_SELECTION + ". Give an account a name");
        System.out.println(WITHDRAWAL_LIMIT_SELECTION + ". Set a daily withdrawal limit");
        if (currentUser.isAdmin()) {
            adminMenu.displayOptions();
        }
        System.out.println(CHANGE_PASSWORD_SELECTION + ". Change password");
        System.out.println(LOGOUT_SELECTION + ". Log out");
    }

    public void processInput(int selection) {
    try {
        switch (selection) {
            case DEPOSIT_SELECTION -> performDeposit();
            case OPEN_ACCOUNT_SELECTION -> performOpenAccount();
            case CHECK_BALANCE_SELECTION -> performCheckBalance();
            case CLOSE_ACCOUNT_SELECTION -> performCloseAccount();
            case WITHDRAW_SELECTION -> performWithdraw();
            case TRANSFER_SELECTION -> performTransfer();
            case SHOW_HISTORY_SELECTION -> performShowHistory();
            case NAME_ACCOUNT_SELECTION -> performNameAccount();
            case WITHDRAWAL_LIMIT_SELECTION -> performSetWithdrawalLimit();
            case CHANGE_PASSWORD_SELECTION -> performChangePassword();
            case LOGOUT_SELECTION -> { }
            default -> adminMenu.processInput(selection);
        }
    } catch (IllegalStateException e) {
        System.out.println(e.getMessage());
    }
}

    public void performDeposit() {
        int accountNumber = accountSelector.selectAccountNumber();
        double depositAmount = input.readPositiveNumber("How much would you like to deposit: ");
        bank.getAccount(accountNumber).deposit(depositAmount);
        System.out.printf("Deposited $%.2f%n", depositAmount);
    }

    public void performOpenAccount() {
        int accountNumber = bank.openAccount(currentUser);
        System.out.println("Opened new account #" + accountNumber);
    }

    public void performCheckBalance() {
        int accountNumber = accountSelector.selectAccountNumber();
        System.out.printf("Account #%d balance: $%.2f%n", accountNumber, bank.getBalance(accountNumber));
    }

    public void performCloseAccount() {
        int accountNumber = accountSelector.selectAccountNumber();
        try {
            bank.closeAccount(accountNumber);
            System.out.println("Account #" + accountNumber + " has been closed successfully.");
        } catch (IllegalStateException e) {
            System.out.println("Cannot close account: " + e.getMessage());
        }
    }

    public void performWithdraw() {
        int accountNumber = accountSelector.selectAccountNumber();
        double withdrawAmount = input.readPositiveNumber("How much would you like to withdraw: ");
        try {
            bank.getAccount(accountNumber).withdraw(withdrawAmount);
            System.out.printf("Withdrew $%.2f from account #%d%n", withdrawAmount, accountNumber);
        } catch (IllegalArgumentException e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
        }
    }

    public void performTransfer() {
        System.out.println("Transfer from:");
        int fromAccountNumber = accountSelector.selectAccountNumber();
        int toAccountNumber = input.readInteger("Enter the account number to transfer to: ");
        double transferAmount = input.readPositiveNumber("How much would you like to transfer: ");
        try {
            bank.transfer(fromAccountNumber, toAccountNumber, transferAmount);
            System.out.printf("Transferred $%.2f from account #%d to account #%d%n",
                    transferAmount, fromAccountNumber, toAccountNumber);
        } catch (IllegalArgumentException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    public void performShowHistory() {
        int accountNumber = accountSelector.selectAccountNumber();
        List<String> history = bank.getAccount(accountNumber).getTransactionHistory();
        System.out.println("Transaction history for account #" + accountNumber + ":");
        if (history.isEmpty()) {
            System.out.println("No transactions found.");
        }
        for (String transaction : history) {
            System.out.println(transaction);
        }
    }

    public void performNameAccount() {
        int accountNumber = accountSelector.selectAccountNumber();
        String name = input.readLine("Enter a name for account #" + accountNumber + ": ");
        try {
            bank.getAccount(accountNumber).setName(name);
            System.out.println("Account #" + accountNumber + " is now named " + bank.getAccount(accountNumber).getName());
        } catch (IllegalArgumentException e) {
            System.out.println("Could not name account: " + e.getMessage());
        }
    }

    public void performSetWithdrawalLimit() {
        int accountNumber = accountSelector.selectAccountNumber();
        double limit = input.readPositiveNumber("Enter a daily withdrawal limit: ");
        bank.getAccount(accountNumber).getWithdrawalLimit().setLimit(limit);
        System.out.printf("Account #%d can now withdraw up to $%.2f per day%n", accountNumber, limit);
    }

    private void performChangePassword() {
        String current = input.readLine("Enter your current password: ");
        String next = input.readLine("Enter your new password: ");
        String confirmation = input.readLine("Confirm your new password: ");

        if (!next.equals(confirmation)) {
            System.out.println("New passwords do not match.");
            return;
        }

        try {
            currentUser.changePassword(current, next);
            System.out.println("Password changed successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void run() {
        int selection = -1;
        while (selection != LOGOUT_SELECTION) {
            displayOptions();
            selection = input.readSelection(MAX_SELECTION);
            processInput(selection);
            storage.trySave();
        }
    }

    public static void main(String[] args) {
        try {
            BankStorage storage = BankStorage.loadOrCreate(BankStorage.DATA_FILE);
            new LoginMenu(storage, new InputReader(new Scanner(System.in))).run();
        } catch (IOException e) {
            System.out.println("Could not load saved data: " + e.getMessage());
        }
    }

}
