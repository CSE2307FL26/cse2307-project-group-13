package main;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class LoginMenu {

    private final Bank bank;
    private final Map<String, User> users; //Map because we don't want duplicate usernames and makes it easier to look up users by username
    private final Scanner keyboardInput;
    private static final int REGISTER_SELECTION = 1;
    private static final int LOGIN_SELECTION = 2;
    private static final int EXIT_SELECTION = 3;
    private static final int MAX_SELECTION = EXIT_SELECTION;
    private static final Path DATA_FILE = Path.of("bank-data.txt");
    private final BankStorage storage;

    public LoginMenu() {
        BankStorage loaded;

        try {
            loaded = BankStorage.load(DATA_FILE);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load bank-data.txt.", e);
        }

        if (loaded == null) {
            Bank newBank = new Bank();
            Map<String, User> newUsers = new HashMap<>();

            User admin = new User("admin", "admin123", true);
            newUsers.put(admin.getUsername(), admin);
            newBank.openAccount(admin);

            loaded = new BankStorage(newBank, newUsers);
        }

        this.storage = loaded;
        this.bank = storage.getBank();
        this.users = storage.getUsers();
        this.keyboardInput = new Scanner(System.in);
    }

    private String readLine(String prompt) {
        System.out.println(prompt);
        return keyboardInput.nextLine();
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

    public void run() {
        while (true) {
            System.out.println(REGISTER_SELECTION + ". Register");
            System.out.println(LOGIN_SELECTION + ". Log in");
            System.out.println(EXIT_SELECTION + ". Exit");

            int selection = readInteger("Please make a selection: ");

            switch (selection) {
                case REGISTER_SELECTION ->
                    performRegister();
                case LOGIN_SELECTION ->
                    performLogin();
                case EXIT_SELECTION -> {
                    if (saveData()) {
                        return;
                    } else {
                        System.out.println("Please retry saving the data before exiting. Could not save data.");
                    }
                }
                default ->
                    System.out.println("Invalid input. Please enter a number between 1 and " + MAX_SELECTION + ".");
            }
        }
    }

    private void performRegister() {
        String username = readLine("Choose a username: ").trim();
        String password = readLine("Choose a password: ");

        if (users.containsKey(username)) {
            System.out.println("Username is already taken.");
            return;
        }

        try {
            User user = new User(username, password, false);

            bank.openAccount(user);
            users.put(user.getUsername(), user);

            if (saveData()) {
                System.out.println(
                        "Registration successful. You can now log in.");
            } else {
                System.out.println("Registration is available this run, but there was an error saving the data.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void performLogin() {
        String username = readLine("Username: ").trim();
        String password = readLine("Password: ");

        User user = users.get(username);

        if (user == null || !user.matchesPassword(password)) {
            System.out.println("Incorrect username or password.");
            return;
        }

        System.out.println("Welcome, " + user.getUsername() + "!");

        new MainMenu(bank, user, keyboardInput).run();

        saveData(); // Save data after user logs out

        System.out.println("You have logged out.");
    }

    private boolean saveData() {
        try {
            storage.save(DATA_FILE);
            return true;
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
            return false;
        }
    }
}
