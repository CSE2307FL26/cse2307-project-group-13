package test;

import main.BankAccount;
import main.DailyWithdrawalLimit;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

public class DailyWithdrawalLimitTest {

    @Test
    public void testNoLimitByDefault() {
        BankAccount account = new BankAccount("testUser");
        account.deposit(1000);
        account.withdraw(900);
        assertEquals(100, account.getBalance(), 0.01);
    }

    @Test
    public void testWithdrawOverLimit() {
        BankAccount account = new BankAccount("testUser");
        account.deposit(500);
        account.getWithdrawalLimit().setLimit(100);

        assertThrows(IllegalArgumentException.class, () -> account.withdraw(150));
        assertEquals(500, account.getBalance(), 0.01);
    }

    @Test
    public void testLimitAddsUpWithdrawals() {
        BankAccount account = new BankAccount("testUser");
        account.deposit(500);
        account.getWithdrawalLimit().setLimit(100);
        account.withdraw(60);

        assertThrows(IllegalArgumentException.class, () -> account.withdraw(50));
        account.withdraw(40);
        assertEquals(400, account.getBalance(), 0.01);
    }

    @Test
    public void testLimitResetsOnNewDay() {
        DailyWithdrawalLimit yesterday = new DailyWithdrawalLimit(100, 100, LocalDate.now().minusDays(1));
        assertEquals(0, yesterday.getWithdrawnToday(), 0.01);

        BankAccount account = new BankAccount("testUser");
        account.deposit(500);
        account.restoreWithdrawalLimit(yesterday);
        account.withdraw(100);
        assertEquals(400, account.getBalance(), 0.01);
    }

    @Test
    public void testInvalidLimit() {
        DailyWithdrawalLimit limit = new DailyWithdrawalLimit();
        assertThrows(IllegalArgumentException.class, () -> limit.setLimit(0));
        assertThrows(IllegalArgumentException.class, () -> limit.setLimit(-20));
    }
}
