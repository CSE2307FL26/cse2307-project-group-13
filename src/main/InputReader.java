package main;

import java.util.Scanner;

public class InputReader {

    private final Scanner keyboardInput;

    public InputReader(Scanner keyboardInput) {
        this.keyboardInput = keyboardInput;
    }

    public String readLine(String prompt) {
        System.out.println(prompt);
        return keyboardInput.nextLine();
    }

    public int readInteger(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt).trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    public double readPositiveNumber(String prompt) {
        while (true) {
            double number = readNumber(prompt);
            if (number > 0 && Double.isFinite(number)) {
                return number;
            }
            System.out.println("Please enter a positive number.");
        }
    }

    public int readSelection(int max) {
        while (true) {
            int selection = readInteger("Please make a selection: ");
            if (selection >= 1 && selection <= max) {
                return selection;
            }
            System.out.println("Invalid input. Please enter a number between 1 and " + max + ".");
        }
    }

    private double readNumber(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readLine(prompt).trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a positive number.");
            }
        }
    }
}
