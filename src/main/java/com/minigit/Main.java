
package com.minigit;

public class Main {

    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println("MiniGit - Lightweight Version Control System");
            System.out.println("Usage: minigit <command>");
            System.out.println("Available commands: init, add, commit, log, status");
            return;
        }

        String command = args[0];

        switch (command) {

            case "init":
                Repository.init();
                break;

            case "add":
                if (args.length < 2) {
                    System.out.println("Usage: minigit add <file>");
                    return;
                }
                Repository.add(args[1]);
                break;
            case "rm":
            if (args.length < 2) {
                 System.out.println("Usage: minigit rm <file>");
                     return;
                        }
                    Repository.remove(args[1]);
                    break;

            case "commit":
                if (args.length < 2) {
                    System.out.println("Usage: minigit commit <message>");
                    return;
                }
                Repository.commit(args[1]);
                break;

            case "log":
                Repository.log();
                break;

            case "status":
                Repository.status();
                break;

            case "restore":
                Repository.restore(args[1]);
                break;
            case "diff":
                Repository.diff(args[1]);
                break;
            case "branch":
                Repository.branch(args.length > 1 ? args[1] : null);
                 break;

            case "checkout":
            if (args.length < 2) {
                System.out.println("Enter branch name!");
                break;
        }
            Repository.checkout(args[1]);
            break;
            case "merge":
            if (args.length < 2) {
                System.out.println("Enter branch name!");
                break;
                }
                Repository.merge(args[1]);
                break;

            default:
                System.out.println("Unknown command: " + command);
                System.out.println("Available commands: init, add, rm, commit, log, status");
        }
    }
}
