import logic.*;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

import com.bethecoder.ascii_table.ASCIITable;
import com.bethecoder.ascii_table.ASCIITableHeader;
import util.ConsoleColors;
import util.Logger;
import util.Logger.Level;
import util.Utils;

public class Editor
{
    ArrayList<Chip> chipList;
    Map<String,Chip> chipDefs;

    public Editor()
    {
        chipList = new ArrayList<>();
        chipDefs = new HashMap<>();

        try {
            Files.createDirectories(Paths.get("./chips"));
        } catch (IOException e) {
            Logger.log(Level.ERROR, getClass().getName(), "constructor", e.getMessage());
        }

        loadAll(new File("./chips/"));
    }

    public void saveAll() {
        for(String def: chipDefs.keySet()) {
            saveChipToFile(chipDefs.get(def));
        }
    }

    public void loadAll(final File folder) {
        FileFilter filter = pathname -> pathname.getName().endsWith(".json");

        for(final File file: Objects.requireNonNull(folder.listFiles(filter))) {
            Logger.log(Level.INFO, getClass().getName(), "loadAll", "Found Chip: " + file.getName().replaceAll(".json", ""));
            loadFromJson(file.getName().replaceAll(".json", ""));
        }
    }

    @SuppressWarnings("unchecked")
    public void saveChipToFile(Chip c) {
        JSONObject json = new JSONObject();
        json.put("chipDef", c.chipDef);
        json.put("name", c.name);

        JSONArray inputs = new JSONArray();
        JSONArray outputs = new JSONArray();

        for(Pin p: c.iPins) {
            inputs.add(p.name);
        }

        for(Pin p: c.oPins) {
            outputs.add(p.name);
        }

        json.put("inputs", inputs);
        json.put("outputs", outputs);

        JSONArray chipList = new JSONArray();

        for(Chip internal: c.chips) {
            JSONObject chip = new JSONObject();

            chip.put("name", internal.name);
            chip.put("chipDef", internal.chipDef);
            chip.put("type", internal.getDMode().toString());

            JSONArray cInputs = new JSONArray();
            JSONArray cOutputs = new JSONArray();

            for(Pin p: internal.iPins) {
                cInputs.add(p.name);
            }

            for(Pin p: internal.oPins) {
                cOutputs.add(p.name);
            }

            chip.put("inputs", cInputs);
            chip.put("outputs", cOutputs);

            chipList.add(chip);
        }

        json.put("internal_chips", chipList);

        JSONArray connections = new JSONArray();

        for (Pin pin : c.iPins) {
            for (Pin connectedPin : pin.connectionsOut) {
                JSONObject connection = new JSONObject();

                // Format: "ChipNAME:PinNAME"
                String from;
                String to;

                if(pin.mode == Pin.PINMODE.INPUT) {
                    from = pin.chip.name + ":" + pin.name;
                    to = connectedPin.chip.name + ":" + connectedPin.name;
                } else {
                    from = connectedPin.chip.name + ":" + connectedPin.name;
                    to = pin.chip.name + ":" + pin.name;
                }

                connection.put("from", from);
                connection.put("to", to);

                connections.add(connection);

            }
        }

        for(Chip internal: c.chips) {
            for (Pin pin : internal.oPins) {
                for (Pin connectedPin : pin.connectionsOut) {
                    JSONObject connection = new JSONObject();

                    // Format: "ChipNAME:PinNAME"
                    String from;
                    String to;

                    if(pin.mode == Pin.PINMODE.OUTPUT) {
                        from = pin.chip.name + ":" + pin.name;
                        to = connectedPin.chip.name + ":" + connectedPin.name;
                    } else {
                        from = connectedPin.chip.name + ":" + connectedPin.name;
                        to = pin.chip.name + ":" + pin.name;
                    }

                    connection.put("from", from);
                    connection.put("to", to);

                    connections.add(connection);
                }
            }
        }

        json.put("connections", connections);

        try {
            FileWriter file = new FileWriter("./Chips/" + c.name + ".json");
            file.write(json.toJSONString());
            file.close();
        } catch (IOException e) {
            Logger.log(Level.ERROR, getClass().getName(), "saveChipToFile", e.getMessage());
        }
    }

    public Chip loadFromJson(String fileName) {
        JSONParser parser = new JSONParser();
        Reader reader = null;
        JSONObject json = null;
        String name;
        String chipDef;
        try 
        {
            reader = new FileReader("./chips/" + fileName + ".json");
            json = (JSONObject) parser.parse(reader);
        } catch (IOException | ParseException e) {
            Logger.log(Level.ERROR, getClass().getName(), "loadFromJson", e.getMessage());
        }

        assert json != null;
        name = (String) json.get("name");
        chipDef = (String) json.get("chipDef");
        if(isDefLoaded(chipDef)) {
            Logger.log(Level.INFO, getClass().getName(), "loadFromJson", "Chip '" + chipDef + "' already loaded.");
            return getChipDef(chipDef);
        }

        createChipDef(chipDef, Chip.Defaults.NONE);

        JSONArray inputs = (JSONArray) json.get("inputs");
        JSONArray outputs = (JSONArray) json.get("outputs");

        for(Object s: inputs.toArray()) {
            getChipDef(chipDef).addInput(s.toString());
        }
        for(Object s: outputs.toArray()) {
            getChipDef(chipDef).addOutput(s.toString());
        }

        JSONArray chipsArr = (JSONArray) json.get("internal_chips");
        JSONObject[] chips = new JSONObject[chipsArr.size()];

        for(int i = 0; i < chips.length; i++) {
            chips[i] = (JSONObject) chipsArr.get(i);
        }

        for(JSONObject chip: chips) {
            if(!chip.get("type").equals("AND") && !chip.get("type").equals("OR") && !chip.get("type").equals("NOT")) {
                if(!isDefLoaded((String) chip.get("chipDef"))) {
                    Logger.log(Level.INFO, getClass().getName(), "loadFromFile", "Loading dependency '" + chip.get("chipDef") + "' for '" + chipDef +"'.");
                    loadFromJson((String) chip.get("chipDef"));
                }
                getChipDef(chipDef).addChip(createChipFromDef((String) chip.get("chipDef"), (String) chip.get("name")));
            } else {
                Chip.Defaults defaultMode = switch ((String) chip.get("type")) {
                    case "AND" -> Chip.Defaults.AND;
                    case "OR" -> Chip.Defaults.OR;
                    case "NOT" -> Chip.Defaults.NOT;
                    default -> Chip.Defaults.NONE;
                };
                getChipDef(chipDef).addChip(new Chip((String) chip.get("type"), (String) chip.get("name"), defaultMode));
            }
        }

        JSONArray connectionsArr = (JSONArray) json.get("connections");
        JSONObject[] connections = new JSONObject[connectionsArr.size()];

        for(int i = 0; i < connections.length; i++) {
            connections[i] = (JSONObject) connectionsArr.get(i);
        }

        for(JSONObject connection: connections) {
            String from = (String) connection.get("from");
            String to = (String) connection.get("to");

            String[] fromParts = from.split(":");
            String[] toParts = to.split(":");

            if(fromParts[0].equals(name)) {
                getChipDef(chipDef).connectIn(fromParts[1], toParts[0], toParts[1]);
            } else if(toParts[0].equals(name)) {
                getChipDef(chipDef).connectOut(fromParts[0], fromParts[1], toParts[1]);
            } else {
                getChipDef(chipDef).interconnect(fromParts[0], fromParts[1], toParts[0], toParts[1]);
            }
        }

        try {
            reader.close();
        } catch (IOException e) {
            Logger.log(Level.ERROR, getClass().getName(), "loadFromFile", e.getMessage());
        }

        Logger.log(Level.INFO, getClass().getName(), "loadFromFile", "Chip '" + name + "' loaded successfully.");
        return getChipDef(chipDef);
    }

    public boolean isDefLoaded(String name) {
        return chipDefs.containsKey(name);
    }

    public Chip createChipDef(String def, Chip.Defaults mode)
    {
        Chip c = new Chip(def, def, mode);
        chipDefs.put(c.name, c);
        return chipDefs.get(def);
    }

    public Chip createChipFromDef(String def, String name) {
        Chip newChip = chipDefs.get(def);
        newChip.name = name;
        return newChip;
    }

    public Chip getChipDef(String def) {
        return chipDefs.get(def);
    }

    public Chip getChipInChip(String def, String name)
    {
        if(chipDefs.containsKey(def)) {
            Chip searched = chipDefs.get(def);
            return searched.getChip(name);
        }
        return null;
    }

    public void runSimulation(Chip chip)
    {
        if(chip.getDMode() == Chip.Defaults.NONE) {
            for(Pin iPin: chip.iPins) {
                for(Pin connected: iPin.connectionsOut) {
                    connected.activated = iPin.activated;
                }
            }
            for(Pin oPin: chip.iPins) {
                for(Pin connected: oPin.connectionsOut) {
                    runSimulation(connected.chip);
                }
            }
            for(Pin oPin: chip.oPins) {
                for(Pin connected: oPin.connectionsOut) {
                    connected.activated = oPin.activated;
                }
            }
        } else {
            chip.logic();
            for(Pin oPin: chip.oPins) {
                for(Pin connected: oPin.connectionsOut) {
                    connected.activated = oPin.activated;
                }
            }
            for(Pin oPin: chip.oPins) {
                for(Pin connected: oPin.connectionsOut) {
                    if(connected.mode != Pin.PINMODE.OUTPUT) {
                        runSimulation(connected.chip);
                    }
                }
            }
        }
    }

    /**
     * A simplistic pinout of a {@link Chip}.
     * DO NOT USE THIS METHOD IS UGLY AS FUCK.
     *
     * @param chip The chip to display the pinout of.
     */
    private void pinOutOld(Chip chip)
    {
        System.out.println("IN:");
        for(Pin p: chip.iPins) {
            System.out.print(p.name);
            if(!p.connectionsOut.isEmpty()) {
                System.out.print("->");
            }
            for(Pin po: p.connectionsOut) {
                System.out.print(" " + po.name);
                if(p.connectionsOut.size() > 1) {
                    System.out.println(" |");
                }
            }
            System.out.println();
        }
        System.out.println("\nOUT:");
        for(Pin p: chip.oPins) {
            System.out.println(p.name);
        }
    }

    public void printTruthTable(Chip c) {
        int totalCombinations = 1 << c.iPins.size(); // 2^n combinations
        boolean[][] truthTable = new boolean[totalCombinations][c.iPins.size() + c.oPins.size()];

        for (int i = 0; i < totalCombinations; i++) {
            for (int j = 0; j < c.iPins.size(); j++) {
                truthTable[i][j] = (i & (1 << j)) != 0; // Extract the bit as boolean
            }
        }

        for(int i = 0; i < truthTable.length; i++) {
            for(int j = 0; j < c.iPins.size(); j++) {
                c.iPins.get(j).activated = truthTable[i][j];
            }
            runSimulation(c);
            for(int j = 0; j < c.oPins.size(); j++) {
                truthTable[i][c.iPins.size() + j] = c.oPins.get(j).activated;
            }
        }

        String[][] truthTableString = new String[totalCombinations][c.iPins.size() + c.oPins.size()];

        for(int i = 0; i < truthTable.length;i++) {
            for(int j = 0; j < truthTable[i].length; j++) {
                truthTableString[i][j] = Boolean.toString(truthTable[i][j]);
            }
        }

        ASCIITableHeader[] header = new ASCIITableHeader[c.iPins.size() + c.oPins.size()];

        ArrayList<Pin> both = new ArrayList<>();
        both.addAll(c.iPins);
        both.addAll(c.oPins);

        for(int i = 0; i < both.size(); i++) {
            header[i] = new ASCIITableHeader(both.get(i).name, ASCIITable.ALIGN_LEFT);
        }

        ASCIITable.getInstance().printTable(header, truthTableString);
    }

    public void pinOut(Chip c) {
        int longestPinNameL = 0;
        for(Pin p: c.iPins) {
            if(p.name.length() >= longestPinNameL) {
                longestPinNameL = p.name.length();
            }
        }
        for(int i = 0; i < longestPinNameL + 4; i++) {
            System.out.print(" ");
        }
        String nameBar = "┤" + c.name + "├";
        int nameBarLength = nameBar.length();
        nameBar = "┤" + ConsoleColors.WHITE_UNDERLINED + c.name + ConsoleColors.RESET + "├";
        System.out.print("┌");
        System.out.print(nameBar);
        System.out.print("┐");

        for(int i = 0; i < Math.max(c.iPins.size(), c.oPins.size()); i++) {
            int padding;
            if(i < c.iPins.size()) {
                padding = longestPinNameL - c.iPins.get(i).name.length();
                for(int j = 0; j < padding; j++) {
                    System.out.print(" ");
                }
                System.out.println();
                System.out.print(c.iPins.get(i).name + " -> ┤");
                System.out.print(Utils.getSpacer(nameBarLength));
            } else {
                System.out.print("│");
            }
            if(i < c.oPins.size()) {
                System.out.print("├ <- " + c.oPins.get(i).name);
            } else {
                System.out.print("│");
            }
        }
        System.out.println();
        for(int i = 0; i < longestPinNameL + 4; i++) {
            System.out.print(" ");
        }
        System.out.print("└");
        for(int i = 0; i < nameBarLength; i++) {
            System.out.print("─");
        }
        System.out.println("┘");
    }

    public static void main(String[] args) {
        Editor e = new Editor();
        CLI cli = new CLI(e);
    }
}
