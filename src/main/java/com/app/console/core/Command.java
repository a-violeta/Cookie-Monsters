package com.app.console.core;

/*Base class every console command extends: gives access to the shared
  ConsolePrinter and defines the execute(args) contract InputParser calls.*/

public abstract class Command {

    protected ConsolePrinter consolePrinter;

    protected Command(ConsolePrinter consolePrinter){
        this.consolePrinter=consolePrinter;
    }

    public abstract void execute(String[] args);

}