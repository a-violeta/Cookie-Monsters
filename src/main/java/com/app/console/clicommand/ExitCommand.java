package com.app.console.clicommand;

import com.app.console.core.Command;
import com.app.console.core.ConsolePrinter;

// Console command for 'exit'/'0': prints a goodbye message and stops the CLI.

public class ExitCommand extends Command {

    public ExitCommand(ConsolePrinter consolePrinter) {
        super(consolePrinter);
    }

    @Override
    public void execute(String[] args) {
        consolePrinter.printGoodbye();
        System.exit(0);
    }
}