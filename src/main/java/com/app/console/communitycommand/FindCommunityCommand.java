package com.app.console.communitycommand;

import com.app.console.core.Command;
import com.app.console.core.ConsolePrinter;
import com.app.console.core.ConsoleReader;
import com.app.model.Community;
import com.app.service.CommunityAbstract;

// Console command that prompts for a community name and displays it if found.

public class FindCommunityCommand extends Command {

    private final CommunityAbstract communityAbstract;
    private final ConsoleReader consoleReader;

    public FindCommunityCommand(ConsolePrinter consolePrinter, CommunityAbstract communityAbstract, ConsoleReader consoleReader) {
        super(consolePrinter);
        this.communityAbstract = communityAbstract;
        this.consoleReader = consoleReader;
    }

    @Override
    public void execute(String[] args) {

        if (args.length >= 1) {
            consolePrinter.printError("Too Many Arguments");
            return;
        }

        try {
            consolePrinter.printPrompt("Type community name");

            // read with console
            String communityName = consoleReader.readLine();

            Community community = communityAbstract.findCommunityByName(communityName);
            consolePrinter.displayCommunity(community);
        } catch (Exception e) {
            consolePrinter.printError(e.getMessage());
        }
    }
}