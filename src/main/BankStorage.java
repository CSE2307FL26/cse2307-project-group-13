package main;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class BankStorage {

    public static final Path DATA_FILE = Path.of("bank-data.txt");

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

    public static BankStorage loadOrCreate(Path file) throws IOException {
        BankStorage loaded = load(file);
        if (loaded != null) {
            return loaded;
        }

        User admin = new User("admin", "admin123", true);
        Bank bank = new Bank();
        bank.openAccount(admin);
        Map<String, User> users = new HashMap<>();
        users.put(admin.getUsername(), admin);
        return new BankStorage(bank, users);
    }

    public void trySave() {
        try {
            save(DATA_FILE);
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    public void save(Path file) throws IOException {
        Properties data = new Properties();
        saveUsers(data);
        saveAccounts(data);
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            data.store(writer, "CSE237 Bank Saved Data");
        }
    }

    private void saveUsers(Properties data) {
        data.setProperty("userCount", Integer.toString(users.size()));
        int i = 0;
        for (User user : users.values()) {
            String prefix = "user." + i + ".";
            data.setProperty(prefix + "username", user.getUsername());
            data.setProperty(prefix + "admin", Boolean.toString(user.isAdmin()));
            data.setProperty(prefix + "salt", Base64.getEncoder().encodeToString(user.getSalt()));
            data.setProperty(prefix + "hash", Base64.getEncoder().encodeToString(user.getPasswordHash()));
            i++;
        }
    }

    private void saveAccounts(Properties data) {
        data.setProperty("accountCount", Integer.toString(bank.getAccounts().size()));
        data.setProperty("nextAccountNumber", Integer.toString(bank.getNextAccountNumber()));
        int i = 0;
        for (Map.Entry<Integer, BankAccount> entry : bank.getAccounts().entrySet()) {
            saveAccount(data, "account." + i + ".", entry.getKey(), entry.getValue());
            i++;
        }
    }

    private void saveAccount(Properties data, String prefix, int number, BankAccount account) {
        data.setProperty(prefix + "number", Integer.toString(number));
        data.setProperty(prefix + "owner", account.getOwnerUsername());
        data.setProperty(prefix + "name", account.getName());
        data.setProperty(prefix + "balance", Double.toString(account.getBalance()));
        data.setProperty(prefix + "frozen", Boolean.toString(account.isFrozen()));
        saveWithdrawalLimit(data, prefix, account.getWithdrawalLimit());

        List<String> history = account.getTransactionHistory();
        data.setProperty(prefix + "historyCount", Integer.toString(history.size()));
        for (int j = 0; j < history.size(); j++) {
            data.setProperty(prefix + "history." + j, history.get(j));
        }
    }

    private void saveWithdrawalLimit(Properties data, String prefix, DailyWithdrawalLimit limit) {
        data.setProperty(prefix + "dailyLimit", Double.toString(limit.getLimit()));
        data.setProperty(prefix + "withdrawnToday", Double.toString(limit.getWithdrawnToday()));
        data.setProperty(prefix + "withdrawalDate", limit.getDate().toString());
    }

    public static BankStorage load(Path file) throws IOException {
        if (!Files.exists(file)) {
            return null;
        }

        Properties data = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            data.load(reader);
            return new BankStorage(loadBank(data), loadUsers(data));
        } catch (RuntimeException e) {
            throw new IOException("Invalid saved data.", e);
        }
    }

    private static Map<String, User> loadUsers(Properties data) {
        Map<String, User> users = new HashMap<>();
        int userCount = Integer.parseInt(data.getProperty("userCount"));
        for (int i = 0; i < userCount; i++) {
            String prefix = "user." + i + ".";
            boolean isAdmin = Boolean.parseBoolean(data.getProperty(prefix + "admin"));
            byte[] hash = Base64.getDecoder().decode(data.getProperty(prefix + "hash"));
            byte[] salt = Base64.getDecoder().decode(data.getProperty(prefix + "salt"));
            User user = new User(data.getProperty(prefix + "username"), isAdmin, hash, salt);
            users.put(user.getUsername(), user);
        }
        return users;
    }

    private static Bank loadBank(Properties data) {
        Map<Integer, BankAccount> accounts = new LinkedHashMap<>();
        int accountCount = Integer.parseInt(data.getProperty("accountCount"));
        for (int i = 0; i < accountCount; i++) {
            String prefix = "account." + i + ".";
            int number = Integer.parseInt(data.getProperty(prefix + "number"));
            if (accounts.putIfAbsent(number, loadAccount(data, prefix)) != null) {
                throw new IllegalArgumentException("Duplicate saved account number.");
            }
        }
        return new Bank(accounts, Integer.parseInt(data.getProperty("nextAccountNumber")));
    }

    private static BankAccount loadAccount(Properties data, String prefix) {
        String owner = data.getProperty(prefix + "owner");
        String name = data.getProperty(prefix + "name");
        double balance = Double.parseDouble(data.getProperty(prefix + "balance"));

        List<String> history = new ArrayList<>();
        int historyCount = Integer.parseInt(data.getProperty(prefix + "historyCount"));
        for (int j = 0; j < historyCount; j++) {
            history.add(data.getProperty(prefix + "history." + j));
        }


BankAccount account = new BankAccount(owner, name, balance, history);
account.restoreWithdrawalLimit(loadWithdrawalLimit(data, prefix));

if (Boolean.parseBoolean(data.getProperty(prefix + "frozen", "false"))) {
    account.freeze();
}

return account;

}

    // older save files have no limit, so default to no limit
    private static DailyWithdrawalLimit loadWithdrawalLimit(Properties data, String prefix) {
        double limit = Double.parseDouble(data.getProperty(prefix + "dailyLimit", "0"));
        double withdrawnToday = Double.parseDouble(data.getProperty(prefix + "withdrawnToday", "0"));
        LocalDate date = LocalDate.parse(data.getProperty(prefix + "withdrawalDate", LocalDate.now().toString()));
        return new DailyWithdrawalLimit(limit, withdrawnToday, date);
    }
}
