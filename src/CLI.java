import logic.Chip;
import logic.Pin;
import util.ConsoleColors;
import util.Logger;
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

    /**
     * Defines all commands and their ARGs for display in the help command.
     */
    private void defineCommands() {
        commands.put(".clear/.cls", "Clears the console.");
        commands.put(".help", "Displays this text.");
        commands.put(".defs", "Displays a list of all defined Chips.");
        commands.put(".chips", "Displays a list of all Chips in the current chip directory.");
        commands.put(".cd", "Changes the current chip directory");
        commandArgs.put(".cd", new String[]{"DIR"});
        commands.put(".quit", "Quits the program.");
        commands.put(".pinOut", "Displays a pinout of the current chip.");
        commands.put(".info", "Displays information about the current or given chip.");
        commandArgs.put(".info", new String[]{"?CHIP?"});
        commands.put(".table", "Displays a truth table of the current chip.");
        commands.put(".createDef", "Creates a new chipdef NAME with the given Default setting.");
        commandArgs.put(".createDef", new String[]{"NAME", "AND/OR/NOT/NONE"});
        commands.put(".deleteDef", "Removes the given chipdef.");
        commandArgs.put(".deleteDef", new String[]{"CHIP"});
        commands.put(".save", "Saves all Chips to JSON.");
        commands.put(".addPin", "Adds a new pin to this chip.");
        commandArgs.put(".addPin", new String[]{"-i/-o", "NAME"});
        commands.put(".delPin", "Deletes a pin from this chip.");
        commandArgs.put(".delPin", new String[]{"NAME"});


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

    /**
     * Dynamically gets the spacing between a command and the info text.
     * 
     * @param command The command to generate the spacing from.
     * @return A {@link String} containing only spaces.
     */
    private String getSpacer(String command) {
        int length;
        if(commandArgs.containsKey(command)) {
            length = command.length() + getArgs(command).length();
        } else {
            length = command.length();
        }
        StringBuilder builder = new StringBuilder();
        builder.repeat(" ", Math.max(0, longestCommand - length) + 6);

        return builder.toString();
    }

    /**
     * Generates a {@link String} with all args of {@code command}.
     *
     * @param command The command to get the args for.
     * @return A String consisting of the args, separated by spaces.
     */
    private String getArgs(String command) {
        StringBuilder builder = new StringBuilder();
        for(String str: commandArgs.get(command)) {
            builder.append(" ").append(str);
        }

        return builder.toString();
    }

    /**
     * Cleans the {@link String} provided by {@code input} by removing all tabs and line breaks and trimming all whitespaces.
     *
     * @param input The {@link String} to clean.
     * @return The cleaned {@link String}.
     */
    private String cleanInput(String input) {
        return input.replace("\n", "").replace("\t", "").trim();
    }

    private void loop() {
        while(running) {
            System.out.print(curDirectory + "> ");
            ArrayList<String> input = new ArrayList<> (Arrays.asList(cleanInput(sc.nextLine()).split(" ")));
            if(!argCheck(input)) {
                continue;
            }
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
                case ".createdef":
                    String fArg2 = input.get(ARG2).toLowerCase();
                    if(!fArg2.equals("and") && !fArg2.equals("or") && !fArg2.equals("not") && !fArg2.equals("none")) {
                        System.out.println("Invalid chip type for arg 2: '" + input.get(ARG2) + "'");
                    } else {
                        Chip.Defaults defaultMode = switch (fArg2) {
                            case "and" -> Chip.Defaults.AND;
                            case "or" -> Chip.Defaults.OR;
                            case "not" -> Chip.Defaults.NOT;
                            default -> Chip.Defaults.NONE;
                        };
                        editor.createChipDef(input.get(ARG1), defaultMode);
                    }
                    break;
                case ".deletedef":
                    /* todo */
                    break;
                case ".addpin":
                    if(!curDirectory.equals(ROOTDIR)) {
                        String fArg1 = input.get(ARG1).toLowerCase();
                        Chip current = getChipAtCurrentDir(curDirectory);
                        if(!fArg1.equals("-i") && !fArg1.equals("-o")) {
                            System.out.println("Invalid argument for: '-i/-o'.");
                            break;
                        } else {
                            if(fArg1.equals("-i")) {
                                current.addInput(input.get(ARG2));
                            } else {
                                current.addOutput(input.get(ARG2));
                            }
                        }
                    } else {
                        System.out.println("Please move into a chip directory first.");
                    }
                    break;
                case ".delpin":
                    if(!curDirectory.equals(ROOTDIR)) {
                        Chip current = getChipAtCurrentDir(curDirectory);
                        Pin foundPin =  current.getPin(input.get(ARG1));
                        if(foundPin != null) {
                            foundPin.connectedIn.connectionsOut.remove(foundPin);
                            for(Pin connected: foundPin.connectionsOut) {
                                connected.connectedIn = null;
                            }
                        } else {
                            System.out.println("No Pin with name: '" + input.get(ARG1) + "'.");
                        }
                    } else {
                        System.out.println("Please move into a chip directory first.");
                    }
                    break;
                case ".save":
                    editor.saveAll();
                    break;
                case ".pinout":
                    if(!curDirectory.equals(ROOTDIR)) {
                        Chip current = getChipAtCurrentDir(curDirectory);
                        editor.pinOut(current);
                    } else {
                        System.out.println("Please move into a chip directory first.");
                    }
                    break;
                case ".table":
                    if(!curDirectory.equals(ROOTDIR)) {
                        Chip current = getChipAtCurrentDir(curDirectory);
                        editor.printTruthTable(current);
                    } else {
                        System.out.println("Please move into a chip directory first.");
                    }
                    break;
                case ".info":
                    if(!curDirectory.equals(ROOTDIR)) {
                        if(input.size() > 1) {
                            String[] pathArr = new String[input.size()];
                            pathArr = input.toArray(pathArr);
                            Chip c = getChipAtCurrentDir(curDirectory + "/" + Utils.arrayToPath(Arrays.copyOfRange(pathArr, 1, pathArr.length)));
                            if(c == null) {
                                System.out.println("Invalid Path: " + curDirectory + "/" + Utils.arrayToPath(Arrays.copyOfRange(pathArr, 1, pathArr.length)));
                                break;
                            }
                            printMetaData(c);
                        } else {
                            printMetaData(getChipAtCurrentDir(curDirectory));
                        }
                    }  else if(input.size() > 1) {
                        String[] pathArr = cleanInput(input.get(ARG1)).split("/");
                        Chip c = getChipAtCurrentDir(curDirectory + Utils.arrayToPath(pathArr));
                        if(c == null) {
                            System.out.println("Invalid Path: " + curDirectory + Utils.arrayToPath(pathArr));
                            break;
                        }
                        printMetaData(c);
                    } else {
                        System.out.println("Please move into a chip directory first.");
                    }
                    break;
                case ".quit":
                    running = false;
                    return;
                default:
                    System.out.println("Unknown command: " + arrayListToFormattedInput(input));
            }
            loop();
        }
        end();
    }

    private void end() {
        sc.close();
        running = false;
        editor.saveAll();
    }

    /**
     * Checks if too many or too little arguments were provided for the command.
     *
     * @param input The command to check.
     * @return True if enough arguments were provided.
     */
    private boolean argCheck(ArrayList<String> input) {
        if(commandArgs.containsKey(input.get(COMMAND))) {
            ArrayList<String> realArgs = new ArrayList<>(commandArgs.get(input.get(COMMAND)).length);
            for(String k: commandArgs.get(input.get(COMMAND))) {
                if(!k.startsWith("?") && !k.endsWith("?")) {
                    realArgs.add(k);
                }
            }
            if(!realArgs.isEmpty()) {
                if(realArgs.size() > input.size() - 1) {
                    System.out.println("Insufficient arguments.");
                    return false;
                } else if(realArgs.size() < input.size() - 1) {
                    System.out.println("Too many arguments.");
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Prints a {@link Chip} metadata.
     *
     * @param chip The {@link Chip} to print the metadata from.
     */
    private void printMetaData(Chip chip) {
        String pType = "Type: " + chip.chipDef;
        String pChipCount = "ChipCount: " + chip.chips.size();
        String pInputs = "Inputs: ";
        for(int i = 0; i < chip.iPins.size(); i++) {
            pInputs = pInputs.concat(chip.iPins.get(i).name);
            if(i < chip.iPins.size()-1) {
                pInputs = pInputs.concat(", ");
            }
        }
        String pOutputs = "Outputs: ";
        for(int i = 0; i < chip.oPins.size(); i++) {
            pOutputs = pOutputs.concat(chip.oPins.get(i).name);
            if(i < chip.oPins.size()-1) {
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
        System.out.print("┤" + ConsoleColors.WHITE_UNDERLINED + chip.name + ConsoleColors.RESET + "├");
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
     * Converts the {@link ArrayList<String>} generated by the entered command back into a {@link String}.
     *
     * @param list The {@link ArrayList<String> to convert.
     * @return The originally entered command.
     */
    private String arrayListToFormattedInput(ArrayList<String> list) {
        StringBuilder builder = new StringBuilder();
        for(int i = 0; i < list.size(); i++) {
            builder.append(list.get(i));
            if(i < list.size()-1) {
                builder.append(" ");
            }
        }
        return builder.toString();
    }

    /**
     * Returns the chip at the directory specified by {@code path}.
     *
     * @param path The full path from the root directory
     * @return The chip at the given directory
     */
    private Chip getChipAtCurrentDir(String path) {
        String[] parts = path.split("/");
        Chip current = editor.getChipDef(parts[1]);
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
     * @param chip The chip to start the search from.
     * @return The validity of the path.
     */
    private boolean traversePath(String[] path, int index, Chip chip) {
        if(index >= path.length-1 && path[index == path.length-1 ? index : index-1].equals(chip.name)) {
            return true;
        }
        if(chip.getChip(path[index == path.length-1 ? index : index+1]) != null) {
            index += 1;
            return traversePath(path, index, chip.getChip(path[index == path.length ? index-1 : index]));
        }
        return false;
    }
}
