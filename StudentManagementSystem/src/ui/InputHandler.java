package ui;

import java.util.Scanner;

public class InputHandler {

    private final Scanner scanner;

    public InputHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine() {
        try {
            if (scanner.hasNextLine()) {
                return scanner.nextLine().trim();
            }
            return "";
        } catch (Exception e) {
            return "";
        }
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return readLine();
    }

    public int readInt(String prompt) {
        System.out.print(prompt);
        String raw = readLine();
        if (raw.isEmpty()) return Integer.MIN_VALUE;
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return Integer.MIN_VALUE;
        }
    }

    public boolean readConfirmation(String prompt) {
        System.out.print(prompt);
        String answer = readLine().trim();
        return answer.equalsIgnoreCase("Y");
    }

    public void pressEnterToContinue() {
        System.out.print("\n  Press [Enter] to return to the main menu...");
        readLine();
    }

    public void close() {
        scanner.close();
    }
}
