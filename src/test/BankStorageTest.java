package test;

import main.Bank;
import main.BankAccount;
import main.BankStorage;
import main.User;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class BankStorageTest {

    private final User user = new User("testUser", " myPassword ", false);

    private final User admin = new User("admin", "adminPassword", true);

    private final Bank bank = new Bank();

    private final BankStorage storage = new BankStorage(bank, Map.of(user.getUsername(), user, admin.getUsername(), admin));

    private Path createTestFile() throws IOException {
        Path file = Files.createTempFile("bank-storage-test", ".txt");
        file.toFile().deleteOnExit();
        return file;
    }

    @Test
    public void testMissingFileReturnsNull() throws IOException {
        Path file = createTestFile();
        Files.delete(file);

        assertNull(BankStorage.load(file));
    }

    @Test
    public void testPasswordSurvivesReloading() throws IOException {
        Path file = createTestFile();
        storage.save(file);

        BankStorage loaded = BankStorage.load(file);
        assertNotNull(loaded);

        User restored = loaded.getUsers().get("testUser");
        assertNotNull(restored);

        assertTrue(restored.matchesPassword(" myPassword "));
        assertFalse(restored.matchesPassword("myPassword"));

        assertArrayEquals(user.getSalt(), restored.getSalt());
        assertArrayEquals(user.getPasswordHash(), restored.getPasswordHash());
    }

    @Test
    public void testRolesSurviveReloading() throws IOException {
        Path file = createTestFile();
        storage.save(file);

        BankStorage loaded = BankStorage.load(file);
        assertNotNull(loaded);

        assertFalse(loaded.getUsers().get("testUser").isAdmin());
        assertTrue(loaded.getUsers().get("admin").isAdmin());
    }

    @Test
    public void testAccountSurvivesReloading() throws IOException {

        Path file = createTestFile();

        int accountNumber = bank.openAccount(user);

        BankAccount account = bank.getAccount(accountNumber);
        account.setName("Savings");
        account.deposit(100);
        account.withdraw(20);
        account.collectFee(5);
        account.addInterest(10);

        List<String> history
                = List.copyOf(account.getTransactionHistory());

        storage.save(file);

        BankStorage loaded = BankStorage.load(file);
        assertNotNull(loaded);

        Bank restored = loaded.getBank();

        assertEquals("testUser", restored.getAccount(accountNumber).getOwnerUsername());
        assertEquals("Savings", restored.getAccount(accountNumber).getName());

        assertEquals(82.5, restored.getBalance(accountNumber), 0.001);

        assertEquals(history, restored.getAccount(accountNumber).getTransactionHistory());
    }

    @Test
    public void testClosedAccountStaysClosedAfterReloading() throws IOException {
        Path file = createTestFile();

        int accountNumber = bank.openAccount(user);
        bank.closeAccount(accountNumber);
        storage.save(file);

        BankStorage loaded = BankStorage.load(file);
        assertNotNull(loaded);

        assertFalse(loaded.getBank().hasAccount(accountNumber));
        assertFalse(loaded.getBank().getAccountNumbers(user).contains(accountNumber));
    }

    @Test
    public void testWithdrawalLimitSurvivesReloading() throws IOException {
        Path file = createTestFile();

        int accountNumber = bank.openAccount(user);
        BankAccount account = bank.getAccount(accountNumber);
        account.deposit(500);
        account.getWithdrawalLimit().setLimit(100);
        account.withdraw(70);
        storage.save(file);

        BankStorage loaded = BankStorage.load(file);
        assertNotNull(loaded);

        BankAccount restored = loaded.getBank().getAccount(accountNumber);
        assertEquals(100, restored.getWithdrawalLimit().getLimit(), 0.01);
        assertEquals(70, restored.getWithdrawalLimit().getWithdrawnToday(), 0.01);
    }

    @Test
    public void testSavingAgainUpdatesTheFile() throws IOException {
        Path file = createTestFile();

        int accountNumber = bank.openAccount(user);
        bank.getAccount(accountNumber).deposit(50);
        storage.save(file);

        bank.getAccount(accountNumber).withdraw(20);
        storage.save(file);

        BankStorage loaded = BankStorage.load(file);
        assertNotNull(loaded);

        assertEquals(30, loaded.getBank().getBalance(accountNumber), 0.001);
    }

    @Test
    public void testChangedPasswordSurvivesReloading() throws IOException {
        Path file = createTestFile();

        user.changePassword(" myPassword ", "newPassword");
        storage.save(file);

        BankStorage loaded = BankStorage.load(file);
        assertNotNull(loaded);

        User restored = loaded.getUsers().get("testUser");

        assertTrue(restored.matchesPassword("newPassword"));
        assertFalse(restored.matchesPassword(" myPassword "));
    }
}
