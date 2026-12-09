package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InputReader {
    private Scanner scanner;

    public InputReader() {
        this.scanner = new Scanner(System.in);
    }

    public String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("  Input cannot be empty. Please try again.");
            } else if (input.contains(",") || input.contains(";")) {
                System.out.println("  Input cannot contain commas or semicolons (R9).");
            } else {
                return input;
            }
        }
    }

    public String readOptionalText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.contains(",") || input.contains(";")) {
                System.out.println("  Input cannot contain commas or semicolons (R9).");
            } else {
                return input;
            }
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                } else {
                    System.out.println("  Value must be between " + min + " and " + max + ".");
                }
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt + " (yes/no): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("yes") || input.equals("y")) {
                return true;
            } else if (input.equals("no") || input.equals("n")) {
                return false;
            } else {
                System.out.println("  Please answer 'yes' or 'no'.");
            }
        }
    }

    public int readChoice(String prompt, String[] options) {
        System.out.println();
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
        return readInt(prompt, 1, options.length) - 1;
    }

    public List<Integer> readChoices(String prompt, String[] options) {
        System.out.println();
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }

        while (true) {
            System.out.print(prompt + " (e.g. 1 3 4): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return new ArrayList<>();
            }

            List<Integer> choices = new ArrayList<>();
            boolean valid = true;

            String[] parts = input.split("\\s+");
            for (String part : parts) {
                try {
                    int num = Integer.parseInt(part);
                    if (num < 1 || num > options.length) {
                        System.out.println("  Invalid number: " + num);
                        valid = false;
                        break;
                    }
                    if (!choices.contains(num - 1)) {
                        choices.add(num - 1);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("  Invalid input: " + part);
                    valid = false;
                    break;
                }
            }

            if (valid) {
                return choices;
            }
        }
    }
}