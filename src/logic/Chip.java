package logic;
import util.Logger;
import util.Logger.Level;

import java.util.ArrayList;

public class Chip
{
    public enum Defaults {
        NONE,
        AND,
        OR,
        NOT
    }

    public String name;
    public String chipDef;
    Defaults dMode = Defaults.NONE;
    public ArrayList<Chip> chips;
    public ArrayList<Pin> iPins;
    public ArrayList<Pin> oPins;
    public ArrayList<Pin> allPins;
    boolean editable = true;

    public Chip(String pName, Defaults mode)
    {
        chipDef = pName;
        name = pName;
        chips = new ArrayList<>();
        iPins = new ArrayList<>();
        oPins = new ArrayList<>();
        allPins = new ArrayList<>();
        setDefault(mode);
    }

    public Chip(String pChipDef, String pName, Defaults mode)
    {
        chipDef = pChipDef;
        name = pName;
        chips = new ArrayList<>();
        iPins = new ArrayList<>();
        oPins = new ArrayList<>();
        allPins = new ArrayList<>();
        setDefault(mode);
    }

    /**
     * Runs the respective logic function of the chip if its mode is AND/OR/NOT.
     * If the mode is NONE then this function does nothing.
     */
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

    /**
     * Sets the default mode of the chip.
     *
     * @param defaultMode The default mode to set it to.
     * @return This chip for chaining.
     */
    private Chip setDefault(Defaults defaultMode) {
        dMode = defaultMode;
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

    /**
     * Connects an input pin of this chip to an input pin on a contained chip.
     *
     * @param startPin The input pin's name.
     * @param endChip The chip's name to where the input should be connected to.
     * @param endPin The pin's name on the chip that's being connected to.
     * @return This chip for chaining.
     */
    public Chip connectIn(String startPin, String endChip, String endPin)
    {
        Pin start = getPin(startPin);
        for(Pin p: getChip(endChip).iPins) {
            if(p.name.equals(endPin)) {
                start.connectionsOut.add(p);
                p.connectedIn = start;
                return this;
            }
        }
        Logger.log(Level.WARNING, getClass().getName(), "connectIn", "Couldn't connect pins.");
        return this;
    }

    /**
     * Connects an output pin of an internal chip to an output pin on this chip.
     *
     * @param startChip The internal chip's name.
     * @param startPin The pin's name from where the input should be taken.
     * @param endPin The output pin's name of this chip.
     * @return This chip for chaining.
     */
    public Chip connectOut(String startChip, String startPin, String endPin)
    {
        Chip start = getChip(startChip);
        for(Pin p: oPins) {
            if(p.name.equals(endPin)) {
                start.getOutput(startPin).connectionsOut.add(p);
                p.connectedIn = start.getOutput(startPin);
                return this;
            }
        }
        Logger.log(Level.WARNING, getClass().getName(), "connectOut", "Couldn't connect pins.");
        return this;
    }

    /**
     * Connects an output pin of an internal chip to the input pin of another internal chip.
     *
     * @param startChip The internal chip to connect from.
     * @param startPin The internal chip's output pin to connect from.
     * @param endChip The internal chip to connect to.
     * @param endPin The internal chip's input pin to connect tp.
     * @return This chip for chaining.
     */
    public Chip interconnect(String startChip, String startPin, String endChip, String endPin)
    {
        Chip start = getChip(startChip);
        Chip end = getChip(endChip);
        for(Pin p: end.iPins) {
            if(p.name.equals(endPin)) {
                start.getOutput(startPin).connectionsOut.add(end.getInput(endPin));
                end.getInput(endPin).connectedIn = start.getOutput(startPin);
                return this;
            }
        }
        Logger.log(Level.WARNING, getClass().getName(), "interconnect", "Couldn't connect pins.");
        return this;
    }

    /**
     * Adds a new input pin to this chip.
     *
     * @param name The name of the input pin.
     * @return This chip for chaining.
     */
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

    /**
     * Adds a new input pin to this chip.
     *
     * @param newPin The new pin to add.
     * @return This chip for chaining.
     */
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

    /**
     * Adds an output pin to this chip.
     *
     * @param name The name of the output pin.
     * @return This chip for chaining.
     */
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

    /**
     * Adds an output pin to this chip.
     *
     * @param newPin The pin to add.
     * @return This chip for chaining.
     */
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

    /**
     * Adds a new internal chip to this chip.
     *
     * @param chip The new chip to add.
     * @return This chip for chaining.
     */
    public Chip addChip(Chip chip)
    {
        chips.add(chip);
        return this;
    }

    /**
     * Gets an internal chip by name.
     *
     * @param name The name of the chip to find.
     * @return The found chip or null if no chip was found.
     */
    public Chip getChip(String name)
    {
        for(Chip chip: chips) {
            if(chip.name.equals(name)) {
                return chip;
            }
        }
        Logger.log(Level.WARNING, getClass().getName(), "getChip", "No Chip with name: " + name);
        return null;
    }

    /**
     * Gets an input pin by name.
     *
     * @param name The name of the pin to get.
     * @return The found pin or null if none was found.
     */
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

    /**
     * Gets an output pin by name.
     *
     * @param name The name of the pin to get.
     * @return The found pin or null if none was found.
     */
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

    /**
     * Gets a pin by name.
     *
     * @param name The name of the pin to get.
     * @return The found pin or null if none was found.
     */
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

    /**
     * Checks if a pin with a name already exists.
     *
     * @param name The name to search for.
     * @return True if found, false if not.
     */
    private boolean pinNameExists(String name) {
        for(Pin pin: allPins) {
            if(pin.name.equals(name)) {
                return true;
            }
        }
        return false;
    }
}
