package test;

import main.BankAccount;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

public class BankAccountTest {

    @Test
    public void testDeposit() {
        BankAccount testAccount = new BankAccount("testUser");
        testAccount.deposit(50);
        assertEquals(50, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testInvalidDeposit() {
        BankAccount testAccount = new BankAccount("testUser");
        try {
            testAccount.deposit(-50);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testWithdrawReducesBalance() {
        BankAccount testAccount = new BankAccount("testUser");
        testAccount.deposit(100);
        testAccount.withdraw(50);
        assertEquals(50, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testWithdrawFullBalance() {
        BankAccount testAccount = new BankAccount("testUser");
        testAccount.deposit(100);
        testAccount.withdraw(100);
        assertEquals(0, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testInvalidOverdraftWithdrawal() {
        BankAccount testAccount = new BankAccount("testUser");
        testAccount.deposit(100);
        try {
            testAccount.withdraw(150);
            fail();
        } catch (IllegalArgumentException e) {
        }
    }

    @Test
    public void testInvalidNegativeWithdrawal() {
        BankAccount testAccount = new BankAccount("testUser");
        testAccount.deposit(100);
        try {
            testAccount.withdraw(-50);
            fail();
        } catch (IllegalArgumentException e) {
        }
    }

    @Test
    public void testInvalidWithdrawZero() {
        BankAccount testAccount = new BankAccount("testUser");
        testAccount.deposit(100);
        try {
            testAccount.withdraw(0);
            fail();
        } catch (IllegalArgumentException e) {
        }
    }

    @Test
    public void testTransactionHistoryInOrder() {
        String today = LocalDate.now().toString();
        BankAccount account = new BankAccount("testUser");

        account.deposit(50);
        account.withdraw(12.50);

        List<String> history = account.getTransactionHistory();
        assertEquals(2, history.size());
        assertTrue(history.get(0).startsWith(today));
        assertTrue(history.get(0).endsWith(" | Deposit: +$50.00"));
        assertTrue(history.get(1).startsWith(today));
        assertTrue(history.get(1).endsWith(" | Withdrawal: -$12.50"));
    }   

    @Test
    public void testRejectedWithdrawalNotInHistory() {
        String today = LocalDate.now().toString();
        BankAccount account = new BankAccount("testUser");
        account.deposit(50);

        assertThrows(IllegalArgumentException.class, () -> account.withdraw(60));

        List<String> history = account.getTransactionHistory();
        assertEquals(1, history.size());
        assertTrue(history.get(0).startsWith(today));
        assertTrue(history.get(0).endsWith(" | Deposit: +$50.00"));
    }

    @Test
    public void testRejectedDepositNotInHistory() {
        BankAccount account = new BankAccount("testUser");

        assertThrows(IllegalArgumentException.class, () -> account.deposit(-20));

        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    public void testCollectFeeReducesBalance() {
        BankAccount account = new BankAccount("testUser");
        account.deposit(100);
        account.collectFee(15);
        assertEquals(85, account.getBalance(), 0.01);
    }

    @Test
    public void testCollectFeeInHistory() {
        String today = LocalDate.now().toString();
        BankAccount account = new BankAccount("testUser");

        account.deposit(100);
        account.collectFee(15);

        List<String> history = account.getTransactionHistory();
        assertEquals(2, history.size());
        assertTrue(history.get(0).startsWith(today));
        assertTrue(history.get(0).endsWith(" | Deposit: +$100.00"));
        assertTrue(history.get(1).startsWith(today));
        assertTrue(history.get(1).endsWith(" | Fee: -$15.00"));
    }

    @Test
    public void testFeeMoreThanBalance() {
        BankAccount account = new BankAccount("testUser");
        account.deposit(10);
        assertThrows(IllegalArgumentException.class, () -> account.collectFee(20));
        assertEquals(10, account.getBalance(), 0.01);
    }

    @Test
    public void testNegativeFee() {
        BankAccount account = new BankAccount("testUser");
        account.deposit(10);
        assertThrows(IllegalArgumentException.class, () -> account.collectFee(-5));
    }

    @Test
    public void testAddInterest() {
        BankAccount account = new BankAccount("testUser");
        account.deposit(200);
        account.addInterest(5);
        assertEquals(210, account.getBalance(), 0.01);
    }

    @Test
    public void testAddInterestInHistory() {
        String today = LocalDate.now().toString();
        BankAccount account = new BankAccount("testUser");

        account.deposit(200);
        account.addInterest(5);

        List<String> history = account.getTransactionHistory();
        assertEquals(2, history.size());
        assertTrue(history.get(0).startsWith(today));
        assertTrue(history.get(0).endsWith(" | Deposit: +$200.00"));
        assertTrue(history.get(1).startsWith(today));
        assertTrue(history.get(1).endsWith(" | Interest: +$10.00"));
    }

    @Test
    public void testAddInterestToEmptyAccount() {
        BankAccount account = new BankAccount("testUser");
        account.addInterest(5);
        assertEquals(0, account.getBalance(), 0.01);
    }

    @Test
    public void testNegativeInterestRate() {
        BankAccount account = new BankAccount("testUser");
        account.deposit(200);
        assertThrows(IllegalArgumentException.class, () -> account.addInterest(-5));
        assertEquals(200, account.getBalance(), 0.01);
    }

    @Test
    public void testAccountStartsUnnamed() {
        BankAccount account = new BankAccount("testUser");

        assertEquals("Unnamed", account.getName());
    }

    @Test
    public void testCanNameAccount() {
        BankAccount account = new BankAccount("testUser");

        account.setName("Savings");

        assertEquals("Savings", account.getName());
    }

    @Test
    public void testDifferentAccountsHaveDifferentNames() {
        BankAccount account1 = new BankAccount("testUser");
        BankAccount account2 = new BankAccount("testUser");

        account1.setName("Checking");
        account2.setName("Savings");

        assertEquals("Checking", account1.getName());
        assertEquals("Savings", account2.getName());
    }

    @Test
    public void testCannotUseBlankAccountName() {
        BankAccount account = new BankAccount("testUser");

        try {
            account.setName("   ");
            fail();
        } catch (IllegalArgumentException e) {
            // test passes
        }

        assertEquals("Unnamed", account.getName());
    }

    @Test
    public void testRejectsNonPositiveAmounts() {
        BankAccount account = new BankAccount("testUser");

        try {
            account.deposit(0);
            fail();
        } catch (IllegalArgumentException e) {
            // test passes
        }

        try {
            account.deposit(-10);
            fail();
        } catch (IllegalArgumentException e) {
            // test passes
        }

        assertEquals(0, account.getBalance(), 0.01);
        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    public void testRejectsNonFiniteAmounts() {
        BankAccount account = new BankAccount("testUser");

        try {
            account.deposit(Double.NaN);
            fail();
        } catch (IllegalArgumentException e) {
            // test passes
        }

        try {
            account.deposit(Double.POSITIVE_INFINITY);
            fail();
        } catch (IllegalArgumentException e) {
            // test passes
        }

        try {
            account.deposit(Double.NEGATIVE_INFINITY);
            fail();
        } catch (IllegalArgumentException e) {
            // test passes
        }

        assertEquals(0, account.getBalance(), 0.01);
        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    public void testAccountRequiresAnOwner() {
        try {
            new BankAccount(null);
            fail();
        } catch (IllegalArgumentException e) {
            // Expected: account owner is required.
        }

        try {
            new BankAccount("");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected: account owner is required.
        }

        try {
            new BankAccount("     ");
            fail();
        } catch (IllegalArgumentException e) {
            // Expected: account owner is required.
        }
    }

    @Test
    public void testAccountStartsUnfrozen() {
        BankAccount account = new BankAccount("customer");

        assertFalse(account.isFrozen());
    }

    @Test
    public void testFreezeAccount() {
        BankAccount account = new BankAccount("customer");

        account.deposit(100);
        account.freeze();

        assertTrue(account.isFrozen());
        assertEquals(100, account.getBalance(), 0.01);
    }

    @Test
    public void testCannotDepositIntoFrozenAccount() {
        BankAccount account = new BankAccount("customer");

        account.freeze();

        assertThrows(IllegalStateException.class,
                () -> account.deposit(50));

        assertEquals(0, account.getBalance(), 0.01);
        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    public void testCannotWithdrawFromFrozenAccount() {
        BankAccount account = new BankAccount("customer");

        account.deposit(100);
        int historySize = account.getTransactionHistory().size();

        account.freeze();

        assertThrows(IllegalStateException.class,
                () -> account.withdraw(50));

        assertEquals(100, account.getBalance(), 0.01);
        assertEquals(historySize, account.getTransactionHistory().size());
    }

    @Test
    public void testUnfreezeAccount() {
        BankAccount account = new BankAccount("customer");

        account.freeze();
        account.unfreeze();

        assertFalse(account.isFrozen());

        account.deposit(50);
        assertEquals(50, account.getBalance(), 0.01);
    }

    @Test
    public void testRestoredHistoryKeepsOriginalDate() {
        String previous = "2025-01-15 | Deposit: +$50.00";

        BankAccount account = new BankAccount("testUser", "Savings", 50, List.of(previous));

        account.withdraw(10);

        List<String> history = account.getTransactionHistory();
        assertEquals(2, history.size());
        assertEquals(previous, history.get(0));
        assertTrue(history.get(1).startsWith(LocalDate.now().toString()));
        assertTrue(history.get(1).endsWith(" | Withdrawal: -$10.00"));
    }
}
