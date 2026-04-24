import logic.*;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.*;
import java.util.*;

import com.bethecoder.ascii_table.ASCIITable;
import com.bethecoder.ascii_table.ASCIITableHeader;
import util.Logger;
import util.Logger.Level;

class Editor
{
    Map<UUID,Chip> chipList;

    public Editor()
    {
        chipList = new HashMap<>();

        loadAll(new File("./chips/"));
    }

    public void loadAll(final File folder) {
        FileFilter filter = new FileFilter() {
            @Override
            public boolean accept(File pathname) {
                return pathname.getName().endsWith(".json");
            }
        };
        for(final File file: Objects.requireNonNull(folder.listFiles(filter))) {
            Logger.log(Level.INFO, getClass().getName(), "loadAll", "Found Chip: " + file.getName().replaceAll(".json", ""));
            loadFromJson(file.getName().replaceAll(".json", ""));
        }
    }

    @SuppressWarnings("unchecked")
    public void saveChipToFile(Chip c) {
        JSONObject json = new JSONObject();
        json.put("id", c.id.toString());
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

        for(UUID internalID: c.chips.keySet()) {
            Chip internal = c.getChip(internalID);
            JSONObject chip = new JSONObject();

            chip.put("id", internal.id.toString());
            chip.put("name", internal.name);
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

                // Format: "ChipID:PinNAME"
                String from;
                String to;

                if(pin.mode == Pin.PINMODE.INPUT) {
                    from = pin.chip.id.toString() + ":" + pin.name;
                    to = connectedPin.chip.id.toString() + ":" + connectedPin.name;
                } else {
                    from = connectedPin.chip.id.toString() + ":" + connectedPin.name;
                    to = pin.chip.id.toString() + ":" + pin.name;
                }

                connection.put("from", from);
                connection.put("to", to);

                connections.add(connection);

            }
        }

        for(UUID internalID: c.chips.keySet()) {
            Chip internal = c.chips.get(internalID);
            for (Pin pin : internal.oPins) {
                for (Pin connectedPin : pin.connectionsOut) {
                    JSONObject connection = new JSONObject();

                    // Format: "ChipID:PinNAME"
                    String from;
                    String to;

                    if(pin.mode == Pin.PINMODE.OUTPUT) {
                        from = pin.chip.id.toString() + ":" + pin.name;
                        to = connectedPin.chip.id.toString() + ":" + connectedPin.name;
                    } else {
                        from = connectedPin.chip.id.toString() + ":" + connectedPin.name;
                        to = pin.chip.id.toString() + ":" + pin.name;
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
        UUID id;
        try 
        {
            reader = new FileReader("./Chips/" + fileName + ".json");
            json = (JSONObject) parser.parse(reader);
        } catch (IOException | ParseException e) {
            Logger.log(Level.ERROR, getClass().getName(), "loadFromJson", e.getMessage());
        }

        assert json != null;
        name = (String) json.get("name");
        id = UUID.fromString((String) json.get("id"));
        if(isLoaded(id)) {
            Logger.log(Level.INFO, getClass().getName(), "loadFromJson", "Chip '" + name + "' already loaded.");
            return getChip(id);
        }

        createChip(id, name, Chip.Defaults.NONE);

        JSONArray inputs = (JSONArray) json.get("inputs");
        JSONArray outputs = (JSONArray) json.get("outputs");

        for(Object s: inputs.toArray()) {
            getChip(id).addInput(s.toString());
        }
        for(Object s: outputs.toArray()) {
            getChip(id).addOutput(s.toString());
        }

        JSONArray chipsArr = (JSONArray) json.get("internal_chips");
        JSONObject[] chips = new JSONObject[chipsArr.size()];

        for(int i = 0; i < chips.length; i++) {
            chips[i] = (JSONObject) chipsArr.get(i);
        }

        for(JSONObject chip: chips) {
            if(!chip.get("type").equals("AND") && !chip.get("type").equals("OR") && !chip.get("type").equals("NOT")) {
                if(!isLoaded(UUID.fromString((String) chip.get("name")))) {
                    loadFromJson((String) chip.get("name"));
                }
                getChip(id).addChip(getChip(UUID.fromString((String) chip.get("id"))));
            } else {
                Chip.Defaults defaultMode = switch ((String) chip.get("type")) {
                    case "AND" -> Chip.Defaults.AND;
                    case "OR" -> Chip.Defaults.OR;
                    case "NOT" -> Chip.Defaults.NOT;
                    default -> Chip.Defaults.NONE;
                };
                getChip(id).addChip(new Chip(UUID.fromString((String) chip.get("id")), (String) chip.get("name"), defaultMode));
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

            if(fromParts[0].equals(id.toString())) {
                getChip(id).connectIn(fromParts[1], UUID.fromString(toParts[0]), toParts[1]);
            } else if(toParts[0].equals(id.toString())) {
                getChip(id).connectOut(UUID.fromString(fromParts[0]), fromParts[1], toParts[1]);
            } else {
                getChip(id).interconnect(UUID.fromString(fromParts[0]), fromParts[1], UUID.fromString(toParts[0]), toParts[1]);
            }
        }

        try {
            reader.close();
        } catch (IOException e) {
            Logger.log(Level.ERROR, getClass().getName(), "loadFromFile", e.getMessage());
        }

        Logger.log(Level.INFO, getClass().getName(), "loadFromFile", "Chip '" + name + "' loaded successfully.");
        return getChip(id);
    }

    public boolean isLoaded(UUID id) {
        return chipList.containsKey(id);
    }

    public void createChip(String name, Chip.Defaults mode)
    {
        Chip c = new Chip(name, mode);
        chipList.put(c.id, c);
    }

    public void createChip(UUID id, String name, Chip.Defaults mode)
    {
        Chip c = new Chip(id, name, mode);
        chipList.put(c.id, c);
    }

    public Chip getChip(UUID id)
    {
        return chipList.get(id);
    }

    public void runSimulation(Chip c)
    {
        if(c.getDMode() == Chip.Defaults.NONE) {
            for(Pin p: c.iPins) {
                for(Pin connected: p.connectionsOut) {
                    connected.activated = p.activated;
                }
            }
            for(Pin p: c.iPins) {
                for(Pin connected: p.connectionsOut) {
                    runSimulation(connected.chip);
                }
            }
            for(Pin p: c.oPins) {
                for(Pin connected: p.connectionsOut) {
                    connected.activated = p.activated;
                }
            }
        } else {
            c.logic();
            for(Pin p: c.oPins) {
                for(Pin connected: p.connectionsOut) {
                    connected.activated = p.activated;
                }
            }
            for(Pin p: c.oPins) {
                for(Pin connected: p.connectionsOut) {
                    if(connected.mode != Pin.PINMODE.OUTPUT) {
                        runSimulation(connected.chip);
                    }
                }
            }
        }
    }

    public void pinOutOld(Chip c)
    {
        System.out.println("IN:");
        for(Pin p: c.iPins) {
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
        for(Pin p: c.oPins) {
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
        System.out.println(c.name + ":");
        int longestPinNameL = 0;
        for(Pin p: c.iPins) {
            if(p.name.length() >= longestPinNameL) {
                longestPinNameL = p.name.length();
            }
        }
        for(int i = 0; i < longestPinNameL + 4; i++) {
            System.out.print(" ");
        }
        System.out.print("┌─┐");

        for(int i = 0; i < Math.max(c.iPins.size(), c.oPins.size()); i++) {
            int padding;
            if(i < c.iPins.size()) {
                padding = longestPinNameL - c.iPins.get(i).name.length();
                for(int j = 0; j < padding; j++) {
                    System.out.print(" ");
                }
                System.out.println();
                System.out.print(c.iPins.get(i).name + " -> ");
                System.out.print("│ │");
            }
            if(i < c.oPins.size()) {
                System.out.print(" <- " + c.oPins.get(i).name);
            }
        }
        System.out.println();
        for(int i = 0; i < longestPinNameL + 4; i++) {
            System.out.print(" ");
        }
        System.out.println("└─┘");
    }

    public static void main(String[] args) {
        Editor e = new Editor();
    }
}
