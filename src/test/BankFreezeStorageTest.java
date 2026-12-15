
package test;

import main.Bank;
import main.BankStorage;
import main.User;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

public class BankFreezeStorageTest {

    @Test
    public void testFrozenAccountStaysFrozen(@TempDir Path tempDir) throws IOException {
        User customer = new User("customer", "password123", false);
        Bank bank = new Bank();

        int accountNumber = bank.openAccount(customer);
        bank.getAccount(accountNumber).deposit(100);
        bank.getAccount(accountNumber).freeze();

        Path file = tempDir.resolve("bank-test.txt");

        BankStorage storage = new BankStorage(
                bank, Map.of(customer.getUsername(), customer));
        storage.save(file);

        BankStorage loaded = BankStorage.load(file);

        assertNotNull(loaded);
        assertTrue(loaded.getBank().getAccount(accountNumber).isFrozen());
        assertEquals(100, loaded.getBank().getBalance(accountNumber), 0.01);

        assertThrows(IllegalStateException.class,
                () -> loaded.getBank().getAccount(accountNumber).withdraw(20));
    }
}

