package com.app.console.clicommand;

import com.app.console.core.Command;
import com.app.console.core.ConsolePrinter;

// Console command for 'help'/'h': prints the list of available commands.

public class HelpCommand extends Command {

    public HelpCommand(ConsolePrinter consolePrinter) {
        super(consolePrinter);
    }

    @Override
    public void execute(String[] args) {
        consolePrinter.printHelp();
    }
}