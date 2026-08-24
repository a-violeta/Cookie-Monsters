package com.app.console.core;

import java.io.Console;
import java.util.Scanner;

/*Thin wrapper around System.in/Scanner for reading a line of console input, with
  a readSecret() variant that hides password input when a real terminal is available.*/

public class ConsoleReader {

    private final Scanner scanner;

    public ConsoleReader() {
        this.scanner = new Scanner(System.in);
    }

    public void cliPrompt() {
        System.out.print("Reddit-CLI> ");
    }

    public String readLine() {
        if (scanner.hasNextLine()) {
            return scanner.nextLine().trim();
        }
        return "";
    }

    public String readSecret() {
        Console console = System.console();

        if (console != null) {
            char[] passwordChars = console.readPassword();
            return new String(passwordChars);
        } else {
            if (scanner.hasNextLine()) {
                return scanner.nextLine().trim();
            }
            return "";
        }
    }
}