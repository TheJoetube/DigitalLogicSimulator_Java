import logic.Chip;
import logic.Pin;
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
        commands.put(".info", "Displays information about the current or given chip.");
        commandArgs.put(".info", new String[]{"?CHIP?"});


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
                    if(!curDirectory.equals(ROOTDIR)) {
                        Chip current = getChipAtCurrentDir(curDirectory);
                        editor.pinOut(current);
                    } else {
                        System.out.println("Please move into a chip directory first.");
                    }
                    break;
                case ".info":
                    if(!curDirectory.equals(ROOTDIR)) {
                        if(input.size() > 1) {
                            String[] pathArr = new String[input.size()];
                            pathArr = input.toArray(pathArr);
                            printMetaData(getChipAtCurrentDir(curDirectory + "/" + Utils.arrayToPath(Arrays.copyOfRange(pathArr, 1, pathArr.length))));
                        } else {
                            printMetaData(getChipAtCurrentDir(curDirectory));
                        }
                    }  else if(input.size() > 1) {
                        String[] pathArr = cleanInput(input.get(ARG1)).split("/");
                        printMetaData(getChipAtCurrentDir(curDirectory + Utils.arrayToPath(pathArr)));
                    } else {
                        System.out.println("Please move into a chip directory first.");
                    }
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

    private void printMetaData(Chip c) {
        String pType = "Type: " + c.chipDef;
        String pChipCount = "ChipCount: " + c.chips.size();
        String pInputs = "Inputs: ";
        for(int i = 0; i < c.iPins.size(); i++) {
            pInputs = pInputs.concat(c.iPins.get(i).name);
            if(i < c.iPins.size()-1) {
                pInputs = pInputs.concat(", ");
            }
        }
        String pOutputs = "Outputs: ";
        for(int i = 0; i < c.oPins.size(); i++) {
            pOutputs = pOutputs.concat(c.oPins.get(i).name);
            if(i < c.oPins.size()-1) {
                pOutputs = pOutputs.concat(", ");
            }
        }
        String[] parts = {pType, pChipCount, pInputs, pOutputs};
        int nameBarLength = 0;
        for(String part: parts) {
            if(part.length() >= nameBarLength) {
                nameBarLength = part.length();
            }
        }
        nameBarLength /= 2;

        for(int i = 0; i < nameBarLength; i++) {
            System.out.print("─");
        }
        System.out.print("┤" + c.name + "├");
        for(int i = 0; i < nameBarLength; i++) {
            System.out.print("─");
        }
        System.out.println();

        System.out.println(pType);
        System.out.println(pChipCount);
        System.out.println(pInputs);
        System.out.println(pOutputs);
    }

    /**
     * Returns the chip at the directory specified by {@code path}.
     *
     * @param path The full path from the root directory
     * @return The chip at the given directory
     */
    private Chip getChipAtCurrentDir(String path) {
        Chip current = null;
        String[] parts = path.split("/");
        current = editor.getChipDef(parts[1]);
        for(int i = 2; i < parts.length; i++) {
            if(i >= parts.length-1 && (current.getChip(parts[parts.length-1]) == null || !current.name.equals(parts[parts.length-1]))) {
                current = current.getChip(parts[i]);
            }
        }

        return current;
    }

    /**
     * Traverses through a file path given by {@code path}, starting at chip {@code c}.
     *
     * @param path The array of folders/chip names
     * @param index An optional index of {@code path} to start from
     * @param c The chip to start the search from.
     * @return The validity of the path.
     */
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
