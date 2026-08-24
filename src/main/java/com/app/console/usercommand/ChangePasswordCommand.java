package com.app.console.usercommand;

import com.app.console.core.Command;
import com.app.console.core.ConsolePrinter;
import com.app.console.core.ConsoleReader;
import com.app.service.UserAbstract;

// Console command that prompts for the current and new password and updates the logged-in user's credentials.

public class ChangePasswordCommand extends Command {
    private final UserAbstract userAbstract;
    private final ConsoleReader consoleReader;

    public ChangePasswordCommand(ConsolePrinter consolePrinter, UserAbstract userAbstract, ConsoleReader consoleReader) {
        super(consolePrinter);
        this.userAbstract = userAbstract;
        this.consoleReader = consoleReader;
    }

    @Override
    public void execute(String[] args) {
        if (args.length >= 1) {
            consolePrinter.printError("Too Many Arguments");
            return;
        }

        try {
            String currentUsername = userAbstract.getLoggedInUser().getUsername();

            consolePrinter.printPrompt("Current password");
            String currentPassword = consoleReader.readSecret();

            consolePrinter.printPrompt("New password");
            String newPassword = consoleReader.readSecret();

            consolePrinter.printPrompt("Confirm new password");
            String confirmPassword = consoleReader.readSecret();

            if (!newPassword.equals(confirmPassword)) {
                throw new IllegalArgumentException("New password and confirmation do not match");
            }

            userAbstract.changePassword(currentUsername, currentPassword, newPassword);
            consolePrinter.printSuccess("Password changed successfully!");
        } catch (Exception e) {
            consolePrinter.printError(e.getMessage());
        }
    }
}
