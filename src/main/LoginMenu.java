package main;

import java.util.Map;

public class LoginMenu {

    private static final int REGISTER_SELECTION = 1;
    private static final int LOGIN_SELECTION = 2;
    private static final int EXIT_SELECTION = 3;
    private static final int MAX_SELECTION = EXIT_SELECTION;

    private final BankStorage storage;
    private final Bank bank;
    private final Map<String, User> users;
    private final InputReader input;

    public LoginMenu(BankStorage storage, InputReader input) {
        this.storage = storage;
        this.bank = storage.getBank();
        this.users = storage.getUsers();
        this.input = input;
    }

    public void run() {
        int selection = -1;
        while (selection != EXIT_SELECTION) {
            displayOptions();
            selection = input.readSelection(MAX_SELECTION);
            processInput(selection);
        }
    }

    private void displayOptions() {
        System.out.println(REGISTER_SELECTION + ". Register");
        System.out.println(LOGIN_SELECTION + ". Log in");
        System.out.println(EXIT_SELECTION + ". Exit");
    }

    private void processInput(int selection) {
        switch (selection) {
            case REGISTER_SELECTION -> performRegister();
            case LOGIN_SELECTION -> performLogin();
        }
    }

    private void performRegister() {
        String username = input.readLine("Choose a username: ").trim();
        String password = input.readLine("Choose a password: ");
        if (users.containsKey(username)) {
            System.out.println("Username is already taken.");
            return;
        }

        try {
            registerUser(new User(username, password, false));
            System.out.println("Registration successful. You can now log in.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void registerUser(User user) {
        users.put(user.getUsername(), user);
        bank.openAccount(user);
        storage.trySave();
    }

    private void performLogin() {
        User user = readLogin();
        if (user == null) {
            System.out.println("Incorrect username or password.");
            return;
        }

        System.out.println("Welcome, " + user.getUsername() + "!");
        new MainMenu(bank, user, input).run();
        storage.trySave();
        System.out.println("You have logged out.");
    }

    private User readLogin() {
        String username = input.readLine("Username: ").trim();
        String password = input.readLine("Password: ");
        User user = users.get(username);
        if (user != null && user.matchesPassword(password)) {
            return user;
        }
        return null;
    }
}
