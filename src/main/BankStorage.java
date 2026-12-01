package main;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class BankStorage {

    private final Bank bank;
    private final Map<String, User> users;

    public BankStorage(Bank bank, Map<String, User> users) {
        this.bank = bank;
        this.users = users;
    }

    public Bank getBank() {
        return bank;
    }

    public Map<String, User> getUsers() {
        return users;
    }

    public void save(Path file) throws IOException {
        Properties data = new Properties();
        data.setProperty("userCount", Integer.toString(users.size()));
        data.setProperty("nextAccountNumber", Integer.toString(bank.getNextAccountNumber()));
        int i = 0;
        // Save users
        for (User user : users.values()) {
            String prefix = "user." + i + ".";
            data.setProperty(prefix + "username", user.getUsername());
            data.setProperty(prefix + "admin", Boolean.toString(user.isAdmin()));
            data.setProperty(prefix + "salt", Base64.getEncoder().encodeToString(user.getSalt()));
            data.setProperty(prefix + "hash", Base64.getEncoder().encodeToString(user.getPasswordHash()));
            i++;
        }
        Map<Integer, BankAccount> accounts = bank.getAccounts();
        data.setProperty("accountCount", Integer.toString(accounts.size()));
        i = 0;
        // Save accounts
        for (int number : accounts.keySet()) {
            BankAccount account = accounts.get(number);
            String prefix = "account." + i + ".";
            data.setProperty(prefix + "number", Integer.toString(number));
            data.setProperty(prefix + "owner", account.getOwnerUsername());
            data.setProperty(prefix + "name", account.getName());
            data.setProperty(prefix + "balance", Double.toString(account.getBalance()));
            List<String> history = account.getTransactionHistory();
            data.setProperty(prefix + "historyCount", Integer.toString(history.size()));
            // Save transaction history
            for (int j = 0; j < history.size(); j++) {
                data.setProperty(prefix + "history." + j, history.get(j));
            }
            i++;
        }
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            data.store(writer, "CSE237 Bank Saved Data");
        }
    }

    public static BankStorage load(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file);) {
            Properties data = new Properties();
            data.load(reader);

            Map<String, User> users = new HashMap<>();
            int userCount = Integer.parseInt(data.getProperty("userCount"));
            // Load users
            for (int i = 0; i < userCount; i++) {
                String prefix = "user." + i + ".";
                boolean role = Boolean.parseBoolean(data.getProperty(prefix + "admin"));
                String username = data.getProperty(prefix + "username");
                String hash = data.getProperty(prefix + "hash");
                String salt = data.getProperty(prefix + "salt");
                User user = new User(username, role, Base64.getDecoder().decode(hash), Base64.getDecoder().decode(salt));
                users.put(username, user);
            }
            Map<Integer, BankAccount> accounts = new LinkedHashMap<>();
            int accountCount = Integer.parseInt(data.getProperty("accountCount"));
            // Load accounts
            for (int i = 0; i < accountCount; i++) {
                String prefix = "account." + i + ".";
                int number = Integer.parseInt(data.getProperty(prefix + "number"));
                String owner = data.getProperty(prefix + "owner");
                String name = data.getProperty(prefix + "name");
                double balance = Double.parseDouble(data.getProperty(prefix + "balance"));

                // Load transaction history for the account
                List<String> history = new ArrayList<>();
                int historyCount = Integer.parseInt(data.getProperty(prefix + "historyCount"));
                for (int j = 0; j < historyCount; j++) {
                    history.add(data.getProperty(prefix + "history." + j));
                }
                BankAccount account = new BankAccount(owner, name, balance, history);
                if (accounts.putIfAbsent(number, account) != null) {
                    throw new IOException("Duplicate saved account number.");
                }
            }
            Bank bank = new Bank(accounts, Integer.parseInt(data.getProperty("nextAccountNumber")));
            return new BankStorage(bank, users);
        } catch (NoSuchFileException e) {
            return null;
        } catch (RuntimeException e) {
            throw new IOException("Invalid saved data.", e);
        }
    }
}
