package main;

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

    public LoginMenu() {
        this.bank = new Bank();
        this.users = new HashMap<>();
        this.keyboardInput = new Scanner(System.in);

        User adminUser = new User("admin", "admin123", true);
        users.put(adminUser.getUsername(), adminUser);
        bank.openAccount(adminUser);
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
                case REGISTER_SELECTION -> performRegister();
                case LOGIN_SELECTION -> performLogin();
                case EXIT_SELECTION -> {
                    return;
                }
                default -> System.out.println("Invalid input. Please enter a number between 1 and " + MAX_SELECTION + ".");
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

            System.out.println("Registration successful. You can now log in.");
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

        System.out.println("You have logged out.");
    }
}
