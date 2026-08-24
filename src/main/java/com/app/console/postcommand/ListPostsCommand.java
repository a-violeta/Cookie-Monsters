package com.app.console.postcommand;

import com.app.console.core.Command;
import com.app.console.core.ConsolePrinter;
import com.app.console.core.ConsoleReader;
import com.app.model.Community;
import com.app.model.Post;
import com.app.service.CommunityAbstract;
import com.app.service.PostAbstract;

import java.util.List;

// Console command that lets the user pick a community by index and prints every post inside it.

public class ListPostsCommand extends Command {

    private final CommunityAbstract communityAbstract;
    private final ConsoleReader consoleReader;

    public ListPostsCommand(ConsolePrinter printer, PostAbstract postAbstract, CommunityAbstract communityAbstract, ConsoleReader consoleReader) {
        super(printer);
        this.communityAbstract = communityAbstract;
        this.consoleReader = consoleReader;
    }

    @Override
    public void execute(String[] args) {
        if (args.length > 0) {
            consolePrinter.printError("Too Many Arguments");
            consolePrinter.printExplanation("list-posts");
            return;
        }

        try {

            List<Community> communities = communityAbstract.listCommunities();

            for (int i = 0; i < communities.size(); i++) {
                consolePrinter.printCommunityListItem(i+1, communities.get(i));
            }

            consolePrinter.printPrompt("Choose a community by typing its index");

            // read with console
            // and check the number chosen for validity
            String input = consoleReader.readLine();

            int chosenIndex;
            try {
                chosenIndex = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("'" + input + "' is not a valid number!");
            }

            if (chosenIndex < 1 || chosenIndex > communities.size()) {
                throw new IllegalArgumentException("Index out of bounds!");
            }

            String communityName = communities.get(chosenIndex-1).getName();

            List<Post> posts = communityAbstract.listCommunityPosts(communityName);

            if (posts.isEmpty()) {
                consolePrinter.printError("No posts to list!");
                return;
            }
            for (Post post : posts) {
                consolePrinter.displayPost(post);
            }
        } catch (Exception e){
            consolePrinter.printError(e.getMessage());
        }
    }
}