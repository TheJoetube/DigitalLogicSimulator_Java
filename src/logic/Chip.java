package logic;
import util.Logger;
import util.Logger.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class Chip
{
    public enum Defaults {
        NONE,
        AND,
        OR,
        NOT
    }

    public UUID id;
    public String name;
    Defaults dMode = Defaults.NONE;
    public HashMap<UUID, Chip> chips;
    public ArrayList<Pin> iPins;
    public ArrayList<Pin> oPins;
    public ArrayList<Pin> allPins;
    boolean editable = true;

    public Chip(String pName, Defaults mode)
    {
        id = UUID.randomUUID();
        name = pName;
        chips = new HashMap<>();
        iPins = new ArrayList<>();
        oPins = new ArrayList<>();
        allPins = new ArrayList<>();
        setDefault(mode);
    }

    public Chip(UUID uuid, String pName, Defaults mode)
    {
        id = uuid;
        name = pName;
        chips = new HashMap<>();
        iPins = new ArrayList<>();
        oPins = new ArrayList<>();
        allPins = new ArrayList<>();
        setDefault(mode);
    }

    public void logic()
    {

        switch(dMode) {
            case AND:
                //oPins.getLast().activated = (iPins.getFirst().activated && iPins.getLast().activated);
                oPins.getFirst().activated = (iPins.get(0).activated && iPins.get(1).activated);
                break;

            case NOT:
                //oPins.getLast().activated = !iPins.getFirst().activated;
                oPins.getFirst().activated = !iPins.getFirst().activated;
                break;

            case OR:
                //oPins.getLast().activated = (iPins.getFirst().activated || iPins.getLast().activated);
                oPins.getFirst().activated = (iPins.get(0).activated || iPins.get(1).activated);
                break;

            case NONE:
                break;
        }
    }

    public Chip setDefault(Defaults d) {
        dMode = d;
        switch(dMode) {
            case AND:
            case OR:
                editable = false;
                this.addInput("A");
                this.addInput("B");
                this.addOutput("C");
                break;

            case NOT:
                editable = false;
                this.addInput("A");
                this.addOutput("B");
                break;

            case NONE:
                break;
        }
        return this;
    }

    public Chip connectIn(String startPin, UUID endChip, String endPin)
    {
        Pin start = getPin(startPin);
        for(Pin p: getChip(endChip).iPins) {
            if(p.name.equals(endPin)) {
                start.connectionsOut.add(p);
                return this;
            }
        }
        Logger.log(Level.WARNING, getClass().getName(), "connectIn", "Couldn't connect pins.");
        return this;
    }

    public Chip connectOut(UUID startChip, String startPin, String endPin)
    {
        Chip start = getChip(startChip);
        for(Pin p: oPins) {
            if(p.name.equals(endPin)) {
                start.getOutput(startPin).connectionsOut.add(p);
                return this;
            }
        }
        Logger.log(Level.WARNING, getClass().getName(), "connectOut", "Couldn't connect pins.");
        return this;
    }

    public Chip interconnect(UUID startChip, String startPin, UUID endChip, String endPin)
    {
        Chip start = getChip(startChip);
        Chip end = getChip(endChip);
        for(Pin p: end.iPins) {
            if(p.name.equals(endPin)) {
                start.getOutput(startPin).connectionsOut.add(end.getInput(endPin));
                return this;
            }
        }
        Logger.log(Level.WARNING, getClass().getName(), "interconnect", "Couldn't connect pins.");
        return this;
    }

    public Chip addInput(String name)
    {
        if(pinNameExists(name)) {
            Logger.log(Level.WARNING, getClass().getName(), "addInput", "Pin with name: " + name + " already exists.");
            return this;
        }
        Pin p = new Pin(Pin.PINMODE.INPUT, name);
        p.setChip(this);
        allPins.add(p);
        iPins.add(p);
        return this;
    }

    public Chip addInput(Pin newPin)
    {
        if(pinNameExists(newPin.name)) {
            Logger.log(Level.WARNING, getClass().getName(), "addInput", "Pin with name: " + newPin.name + " already exists.");
            return this;
        }
        newPin.setChip(this);
        allPins.add(newPin);
        iPins.add(newPin);
        return this;
    }

    public Chip addOutput(String name)
    {
        if(pinNameExists(name)) {
            Logger.log(Level.WARNING, getClass().getName(), "addOutput", "Pin with name: " + name + " already exists.");
            return this;
        }
        Pin p = new Pin(Pin.PINMODE.OUTPUT, name);
        p.setChip(this);
        allPins.add(p);
        oPins.add(p);
        return this;
    }

    public Chip addOutput(Pin newPin)
    {
        if(pinNameExists(newPin.name)) {
            Logger.log(Level.WARNING, getClass().getName(), "addOutput", "Pin with name: " + newPin.name + " already exists.");
            return this;
        }
        newPin.setChip(this);
        allPins.add(newPin);
        oPins.add(newPin);
        return this;
    }

    public Chip addChip(Chip chip)
    {
        chips.put(chip.id, chip);
        return this;
    }

    public Chip getChip(UUID id)
    {
        Chip c = chips.get(id);
        if(c != null) {
            return c;
        }
        Logger.log(Level.WARNING, getClass().getName(), "getChip", "No Chip with id: " + id.toString());
        return null;
    }

    public Pin getInput(String name)
    {
        for(Pin p: iPins) {
            if(p.name.equals(name)) {
                return p;
            }
        }
        Logger.log(Level.WARNING, getClass().getName(), "getInput", "No Input with name: " + name);
        return null;
    }

    public Pin getOutput(String name)
    {
        for(Pin p: oPins) {
            if(p.name.equals(name)) {
                return p;
            }
        }
        Logger.log(Level.WARNING, getClass().getName(), "getOutput", "No Output with name: " + name);
        return null;
    }

    public Pin getPin(String name)
    {
        for(Pin p: allPins) {
            if(p.name.equals(name)) {
                return p;
            }
        }
        Logger.log(Level.WARNING, getClass().getName(), "getPin", "No pin with name: " + name);
        return null;
    }

    public Defaults getDMode() {
        return dMode;
    }

    private boolean pinNameExists(String name) {
        for(Pin pin: allPins) {
            if(pin.name.equals(name)) {
                return true;
            }
        }
        return false;
    }
}
