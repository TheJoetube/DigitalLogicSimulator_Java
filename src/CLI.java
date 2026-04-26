import logic.Chip;
import util.Logger;
import util.Logger.Level;
import util.Utils;

import java.util.*;

public class CLI
{
    //CONSTS for input parts
    final int COMMAND = 0;
    final int ARG1 = 1;
    final int ARG2 = 2;
    final int ARG3 = 3;
    final int ARG4 = 4;

    final HashMap<String, String> commands;
    final HashMap<String, String[]> commandArgs;
    int longestCommand = 0;
    final String ROOTDIR = "./";
    String curDirectory;

    //Other stuff
    Editor editor;
    boolean running = true;
    Scanner sc;

    public CLI(Editor editor) {
        sc = new Scanner(System.in);
        this.editor = editor;

        commands = new HashMap<>();
        commandArgs = new HashMap<>();
        curDirectory = ROOTDIR;
        defineCommands();

        System.out.println("\nCommand Line Interface for Digital Logic Simulator Java\nWritten by The_Joetube\nType '.help' for help");
        loop();
    }

    private void defineCommands() {
        commands.put(".clear/.cls", "Clears the console.");
        commands.put(".help", "Displays this text.");
        commands.put(".defs", "Displays a list of all defined Chips.");
        commands.put(".chips", "Displays a list of all Chips in the current chip directory.");
        commands.put(".cd", "Changes the current chip directory");
        commandArgs.put(".cd", new String[]{"?DIR?"});
        commands.put(".quit", "Quits the program.");
        commands.put(".pinOut", "Displays a pinout of the current chip.");

        for(String k: commands.keySet()) {
            int commandLength;
            if(commandArgs.containsKey(k)) {
                commandLength = k.length() + getArgs(k).length();
            } else {
                commandLength = k.length();
            }
            if(commandLength > longestCommand) {
                longestCommand = commandLength;
            }
        }
    }

    private String getSpacer(String k) {
        int length;
        if(commandArgs.containsKey(k)) {
            length = k.length() + getArgs(k).length();
        } else {
            length = k.length();
        }
        StringBuilder builder = new StringBuilder();
        builder.repeat(" ", Math.max(0, longestCommand - length) + 6);

        return builder.toString();
    }

    private String getArgs(String k) {
        StringBuilder builder = new StringBuilder();
        for(String str: commandArgs.get(k)) {
            builder.append(" ").append(str);
        }

        return builder.toString();
    }

    private String cleanInput(String input) {
        return input.replace("\n", "").replace("\t", "").trim();
    }

    private void loop() {
        while(running) {
            System.out.print(curDirectory + "> ");
            ArrayList<String> input = new ArrayList<> (Arrays.asList(cleanInput(sc.nextLine()).split(" ")));
            switch(input.get(COMMAND).toLowerCase()) {
                case ".clear":
                case ".cls":
                    Logger.clearConsole();
                    break;
                case ".help":
                    for(String k: commands.keySet()) {
                        if(commandArgs.containsKey(k)) {
                            System.out.println(k + getArgs(k) + getSpacer(k) + commands.get(k));
                        } else {
                            System.out.println(k + getSpacer(k) + commands.get(k));
                        }
                    }
                    break;
                case ".cd":
                    if(input.get(ARG1).equals("..")) {
                        curDirectory = ROOTDIR;
                    } else if(input.get(ARG1).equals(".") && !curDirectory.equals(ROOTDIR)) {
                        String[] path = curDirectory.split("/");
                        String[] trimmedArray = Arrays.copyOfRange(path, 0, path.length-1);
                        if(trimmedArray.length == 1) {
                            curDirectory = ROOTDIR;
                        } else {
                            curDirectory = Utils.arrayToPath(trimmedArray);
                        }
                    } else {
                        String[] path = cleanInput(input.get(ARG1)).split("/");
                        if(curDirectory.equals(ROOTDIR)) {
                            if(editor.chipDefs.containsKey(path[0])) {
                                if(path.length == 1) {
                                    curDirectory = ROOTDIR + input.get(ARG1);
                                } else if(traversePath(path, 0, editor.getChipDef(path[0]))){
                                    curDirectory = ROOTDIR + input.get(ARG1);
                                } else {
                                    System.out.println("Invalid Path: " + Utils.arrayToPath(path));
                                }
                            } else {
                                System.out.println("Invalid Path: " + Utils.arrayToPath(path));
                            }
                        } else {
                            if(traversePath(path, 0, getChipAtCurrentDir(curDirectory + "/" + Utils.arrayToPath(path)))) {
                                curDirectory = curDirectory + "/" + Utils.arrayToPath(path);
                            } else {
                                System.out.println("Invalid Path: " + Utils.arrayToPath(path));
                            }
                        }
                    }
                    break;
                case ".chips":
                    if(curDirectory.equals(ROOTDIR)) {
                        for(String str: editor.chipDefs.keySet()) {
                            System.out.println(str);
                        }
                    } else {
                        ArrayList<Chip> chips = getChipAtCurrentDir(curDirectory).chips;
                        for(Chip chip: chips) {
                            System.out.println(chip.name);
                        }
                    }
                    break;
                case ".defs":
                    for(String str: editor.chipDefs.keySet()) {
                        System.out.println(str);
                    }
                    break;
                case ".pinout":
                    Chip current = getChipAtCurrentDir(curDirectory);
                    editor.pinOut(current);
                    break;
                case ".quit":
                    end();
                    return;
                default:
                    System.out.println("Unknown command: " + Arrays.toString(input.toArray()));
            }
            loop();
        }
        end();
    }

    private Chip getChipAtCurrentDir(String path) {
        Chip current = null;
        if(!curDirectory.equals(ROOTDIR)) {
            String[] parts = path.split("/");
            current = editor.getChipDef(parts[1]);
            for(int i = 2; i < parts.length; i++) {
                if(i >= parts.length-1 && current.getChip(parts[parts.length-1]) == null) {
                    current = current.getChip(parts[i]);
                }
            }
        }
        return current;
    }

    private boolean traversePath(String[] path, int index, Chip c) {
        if(index >= path.length-1 && path[index == path.length-1 ? index : index-1].equals(c.name)) {
            return true;
        }
        if(c.getChip(path[index == path.length-1 ? index : index+1]) != null) {
            index += 1;
            return traversePath(path, index, c.getChip(path[index == path.length ? index-1 : index]));
        }
        return false;
    }

    private void end() {
        sc.close();
        running = false;
    }
}
