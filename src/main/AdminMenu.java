package main;

import java.util.Map;

public class AdminMenu {

    private static final int COLLECT_FEE_SELECTION = 10;
    private static final int ADD_INTEREST_SELECTION = 11;
    private static final int VIEW_ALL_BALANCES_SELECTION = 12;
    private static final int TOTAL_BANK_BALANCE_SELECTION = 14;
    private static final int FREEZE_ACCOUNT_SELECTION = 15;

    private final Bank bank;
    private final User currentUser;
    private final InputReader input;
    private final AccountSelector accountSelector;

    public AdminMenu(Bank bank, User currentUser, InputReader input, AccountSelector accountSelector) {
        this.bank = bank;
        this.currentUser = currentUser;
        this.input = input;
        this.accountSelector = accountSelector;
    }

    public void displayOptions() {
        System.out.println(COLLECT_FEE_SELECTION + ". Collect a fee (admin)");
        System.out.println(ADD_INTEREST_SELECTION + ". Add an interest payment (admin)");
        System.out.println(VIEW_ALL_BALANCES_SELECTION + ". View all accounts and balances (admin)");
	System.out.println(TOTAL_BANK_BALANCE_SELECTION + ". View total money in the bank (admin)");
        System.out.println(FREEZE_ACCOUNT_SELECTION + ". Freeze or unfreeze an account (admin)");
    }


    public void processInput(int selection) {
        if (!currentUser.isAdmin()) {
            throw new IllegalStateException("Administrator access required.");
        }

        switch (selection) {
            case COLLECT_FEE_SELECTION -> performCollectFee();
            case ADD_INTEREST_SELECTION -> performAddInterest();
            case VIEW_ALL_BALANCES_SELECTION -> performViewAllBalances();
	    case TOTAL_BANK_BALANCE_SELECTION -> performViewTotalBankBalance();
	    case FREEZE_ACCOUNT_SELECTION -> performToggleAccountFreeze();
        }
    }

    private void performCollectFee() {
        int accountNumber = accountSelector.selectAccountNumber();
        double feeAmount = input.readPositiveNumber("Enter the fee amount to collect: ");
        try {
            bank.getAccount(accountNumber).collectFee(feeAmount);
            System.out.printf("Collected $%.2f fee from account #%d%n", feeAmount, accountNumber);
        } catch (IllegalArgumentException e) {
            System.out.println("Fee failed: " + e.getMessage());
        }
    }

    private void performAddInterest() {
        int accountNumber = accountSelector.selectAccountNumber();
        double rate = input.readPositiveNumber("Enter the interest rate (%): ");
        try {
            bank.getAccount(accountNumber).addInterest(rate);
            System.out.printf("Account #%d balance: $%.2f%n", accountNumber, bank.getBalance(accountNumber));
        } catch (IllegalArgumentException e) {
            System.out.println("Interest failed: " + e.getMessage());
        }
    }

    private void performViewAllBalances() {
        Map<Integer, Double> balances = bank.getAllAccountBalances();
        if (balances.isEmpty()) {
            System.out.println("No accounts available.");
            return;
        }

        System.out.println("All accounts and balances:");
        for (Map.Entry<Integer, Double> entry : balances.entrySet()) {
            System.out.printf("Account #%d: $%.2f%n", entry.getKey(), entry.getValue());
        }
    }

    private void performToggleAccountFreeze() {
        int accountNumber = accountSelector.selectAccountNumber();
        BankAccount account = bank.getAccount(accountNumber);

        if (account.isFrozen()) {
            account.unfreeze();
            System.out.println("Account #" + accountNumber + " has been unfrozen.");
        } else {
            account.freeze();
            System.out.println("Account #" + accountNumber + " has been frozen.");
        }
    }

    private void performViewTotalBankBalance() {
        System.out.printf("Total money in the bank: $%.2f%n",
                bank.getTotalBankBalance());
    }
}
