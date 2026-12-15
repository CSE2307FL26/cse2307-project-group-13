package test;

import main.Bank;
import main.User;

import main.BankAccount;
import java.util.Map;
import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.jupiter.api.Test;

public class BankTest {

    private Bank testBank = new Bank();
    private User testUser = new User("testUser", "testPassword", false);

    @Test
    public void testOpenAccountGivesNewNumbers() {
        assertEquals(1, testBank.openAccount(testUser));
        assertEquals(2, testBank.openAccount(testUser));
    }

    @Test
    public void testOpenAccountStartsEmpty() {
        int accountNumber = testBank.openAccount(testUser);
        assertEquals(0, testBank.getAccount(accountNumber).getBalance(), 0.01);
    }

    @Test
    public void testOpenAccountAddsToAccountList() {
        testBank.openAccount(testUser);
        testBank.openAccount(testUser);
        assertEquals(2, testBank.getAccountNumbers(testUser).size());
    }

    @Test
    public void testHasAccount() {
        int accountNumber = testBank.openAccount(testUser);
        assertTrue(testBank.hasAccount(accountNumber));
        assertFalse(testBank.hasAccount(accountNumber + 1));
    }

    @Test
    public void testGetInvalidAccount() {
        try {
            testBank.getAccount(5);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testBalanceOfEachAccount() {
        int firstAccount = testBank.openAccount(testUser);
        int secondAccount = testBank.openAccount(testUser);
        testBank.getAccount(firstAccount).deposit(50);
        testBank.getAccount(secondAccount).deposit(20);
        assertEquals(50, testBank.getBalance(firstAccount), 0.01);
        assertEquals(20, testBank.getBalance(secondAccount), 0.01);
    }

    @Test
    public void testBalanceOfNewAccount() {
        int accountNumber = testBank.openAccount(testUser);
        assertEquals(0, testBank.getBalance(accountNumber), 0.01);
    }

    @Test
    public void testBalanceOfInvalidAccount() {
        try {
            testBank.getBalance(5);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testCloseEmptyAccount() {
        int accountNumber = testBank.openAccount(testUser);

        testBank.closeAccount(accountNumber);

        assertFalse(testBank.hasAccount(accountNumber));
        assertEquals(0, testBank.getAccountNumbers(testUser).size());
    }

    @Test
    public void testClosedAccountNotInAdminView() {
        int accountNumber = testBank.openAccount(testUser);

        testBank.closeAccount(accountNumber);

        assertFalse(testBank.getAllAccountBalances().containsKey(accountNumber));
    }

    @Test
    public void testCannotCloseAccountWithMoney() {
        int accountNumber = testBank.openAccount(testUser);

        testBank.getAccount(accountNumber).deposit(100);

        try {
            testBank.closeAccount(accountNumber);
            fail();
        } catch (IllegalStateException e) {
            // test passes
        }

        assertTrue(testBank.hasAccount(accountNumber));
        assertEquals(100, testBank.getAccount(accountNumber).getBalance(), 0.01);
    }

    @Test
    public void testCannotCloseInvalidAccount() {
        try {
            testBank.closeAccount(99);
            fail();
        } catch (IllegalArgumentException e) {
            // test passes
        }
    }

    @Test
    public void testTransfer() {
        int fromAccount = testBank.openAccount(testUser);
        int toAccount = testBank.openAccount(testUser);
        testBank.getAccount(fromAccount).deposit(100);
        testBank.transfer(fromAccount, toAccount, 40);
        assertEquals(60, testBank.getBalance(fromAccount), 0.01);
        assertEquals(40, testBank.getBalance(toAccount), 0.01);
    }

    @Test
    public void testTransferMoreThanBalance() {
        int fromAccount = testBank.openAccount(testUser);
        int toAccount = testBank.openAccount(testUser);
        testBank.getAccount(fromAccount).deposit(50);
        try {
            testBank.transfer(fromAccount, toAccount, 80);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
        assertEquals(50, testBank.getBalance(fromAccount), 0.01);
        assertEquals(0, testBank.getBalance(toAccount), 0.01);
    }

    @Test
    public void testTransferNegativeAmount() {
        int fromAccount = testBank.openAccount(testUser);
        int toAccount = testBank.openAccount(testUser);
        testBank.getAccount(fromAccount).deposit(50);
        try {
            testBank.transfer(fromAccount, toAccount, -20);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testTransferToSameAccount() {
        int accountNumber = testBank.openAccount(testUser);
        testBank.getAccount(accountNumber).deposit(50);
        try {
            testBank.transfer(accountNumber, accountNumber, 20);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testTransferToInvalidAccount() {
        int fromAccount = testBank.openAccount(testUser);
        testBank.getAccount(fromAccount).deposit(50);
        try {
            testBank.transfer(fromAccount, 99, 20);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
        assertEquals(50, testBank.getBalance(fromAccount), 0.01);
    }

    @Test
    public void testTransferToAnotherCustomer() {
        User otherUser = new User("otherUser", "otherPassword", false);
        int fromAccount = testBank.openAccount(testUser);
        int toAccount = testBank.openAccount(otherUser);
        testBank.getAccount(fromAccount).deposit(100);

        testBank.transfer(fromAccount, toAccount, 40);

        assertEquals(60, testBank.getBalance(fromAccount), 0.01);
        assertEquals(40, testBank.getBalance(toAccount), 0.01);
        assertFalse(testBank.getAccountNumbers(testUser).contains(toAccount));
    }

    @Test
    public void testTransferCountsTowardWithdrawalLimit() {
        int fromAccount = testBank.openAccount(testUser);
        int toAccount = testBank.openAccount(testUser);
        testBank.getAccount(fromAccount).deposit(500);
        testBank.getAccount(fromAccount).getWithdrawalLimit().setLimit(100);

        try {
            testBank.transfer(fromAccount, toAccount, 150);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
        assertEquals(500, testBank.getBalance(fromAccount), 0.01);
    }

    @Test
    public void testGetAllAccountBalances() {
        int account1 = testBank.openAccount(testUser);
        int account2 = testBank.openAccount(testUser);

        testBank.getAccount(account1).deposit(100);
        testBank.getAccount(account2).deposit(50);

        assertEquals(2, testBank.getAllAccountBalances().size());
        assertEquals(100, testBank.getAllAccountBalances().get(account1), 0.01);
        assertEquals(50, testBank.getAllAccountBalances().get(account2), 0.01);
    }

    @Test
    public void testGetAllAccountBalancesEmpty() {
        assertTrue(testBank.getAllAccountBalances().isEmpty());
    }

    @Test
    public void testCustomerSeesOnlyTheirOwnAccounts() {
        Bank bank = new Bank();
        User customer1 = new User("testUser1", "password1", false);
        User customer2 = new User("testUser2", "password2", false);

        int account1 = bank.openAccount(customer1);
        int account2 = bank.openAccount(customer1);
        int account3 = bank.openAccount(customer2);

        assertEquals("testUser1", bank.getAccount(account1).getOwnerUsername());

        assertEquals(2, bank.getAccountNumbers(customer1).size());
        assertTrue(bank.getAccountNumbers(customer1).contains(account1));
        assertTrue(bank.getAccountNumbers(customer1).contains(account2));
        assertFalse(bank.getAccountNumbers(customer1).contains(account3));

        assertEquals(1, bank.getAccountNumbers(customer2).size());
        assertTrue(bank.getAccountNumbers(customer2).contains(account3));
        assertFalse(bank.getAccountNumbers(customer2).contains(account1));
    }

    @Test
    public void testAdminSeesEveryAccount() {
        Bank bank = new Bank();
        User customer = new User("customer", "password", false);
        User admin = new User("admin", "adminPassword", true);

        int customerAccount = bank.openAccount(customer);
        int adminAccount = bank.openAccount(admin);

        assertEquals("admin", bank.getAccount(adminAccount).getOwnerUsername());

        assertEquals(2, bank.getAccountNumbers(admin).size());
        assertTrue(bank.getAccountNumbers(admin).contains(customerAccount));
        assertTrue(bank.getAccountNumbers(admin).contains(adminAccount));
    }

    @Test
    public void testTotalBankBalance() {
        Map<Integer, BankAccount> accounts = new LinkedHashMap<>();

        BankAccount account1 = new BankAccount("customer1");
        BankAccount account2 = new BankAccount("customer2");

        account1.deposit(100);
        account2.deposit(250);

        accounts.put(1, account1);
        accounts.put(2, account2);

        Bank testBank = new Bank(accounts, 3);

        assertEquals(350, testBank.getTotalBankBalance(), 0.01);
    }

    @Test
    public void testTotalBankBalanceEmpty() {
        Bank testBank = new Bank();

        assertEquals(0, testBank.getTotalBankBalance(), 0.01);
    }


    @Test
    public void testCannotTransferFromFrozenAccount() {
        Bank bank = new Bank();
        User customer = new User("customer", "password123", false);

        int from = bank.openAccount(customer);
        int to = bank.openAccount(customer);

        bank.getAccount(from).deposit(100);
        bank.getAccount(from).freeze();

        assertThrows(IllegalStateException.class,
                () -> bank.transfer(from, to, 50));

        assertEquals(100, bank.getBalance(from), 0.01);
        assertEquals(0, bank.getBalance(to), 0.01);
    }

    @Test
    public void testCannotTransferToFrozenAccount() {
        Bank bank = new Bank();
        User customer = new User("customer", "password123", false);

        int from = bank.openAccount(customer);
        int to = bank.openAccount(customer);

        bank.getAccount(from).deposit(100);
        bank.getAccount(to).freeze();

        assertThrows(IllegalStateException.class,
                () -> bank.transfer(from, to, 50));

        assertEquals(100, bank.getBalance(from), 0.01);
        assertEquals(0, bank.getBalance(to), 0.01);
    }
}
