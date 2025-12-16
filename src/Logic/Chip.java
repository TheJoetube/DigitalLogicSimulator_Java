package Logic;
import java.util.ArrayList;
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
    public ArrayList<Chip> chips;
    public ArrayList<Pin> iPins;
    public ArrayList<Pin> oPins;
    public ArrayList<Pin> allPins;
    boolean editable = true;

    public Chip(String pName, Defaults mode)
    {
        id = UUID.randomUUID();
        name = pName;
        chips = new ArrayList<>();
        iPins = new ArrayList<>();
        oPins = new ArrayList<>();
        allPins = new ArrayList<>();
        setDefault(mode);
    }

    public void setUUID(UUID id) {
        this.id = id;
    }

    public Chip logic()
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
        return this;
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

    public Chip connectIn(UUID startPin, UUID endChip, UUID endPin)
    {
        Pin start = getPin(startPin);
        for(Pin p: getChip(endChip).iPins) {
            if(p.name.equals(endPin)) {
                start.connectionsOut.add(p);
                return this;
            }
        }
        System.out.println("Couldn't connect Pins");
        return this;
    }

    public Chip connectOut(UUID startChip, UUID startPin, UUID endPin)
    {
        Chip start = getChip(startChip);
        for(Pin p: oPins) {
            if(p.name.equals(endPin)) {
                start.getOutput(startPin).connectionsOut.add(p);
                return this;
            }
        }
        System.out.println("Couldn't connect Pins");
        return this;
    }

    public Chip interconnect(UUID startChip, UUID startPin, UUID endChip, UUID endPin)
    {
        Chip start = getChip(startChip);
        Chip end = getChip(endChip);
        for(Pin p: end.iPins) {
            if(p.name.equals(endPin)) {
                start.getOutput(startPin).connectionsOut.add(end.getInput(endPin));
                return this;
            }
        }
        System.out.println("Couldn't connect Pins");
        return this;
    }

    public Chip addInput(String name)
    {
        Pin p = new Pin(Pin.PINMODE.INPUT, name);
        p.setChip(this);
        iPins.add(p);
        allPins.add(p);
        return this;
    }

    public Chip addOutput(String name)
    {
        Pin p = new Pin(Pin.PINMODE.OUTPUT, name);
        p.setChip(this);
        oPins.add(p);
        allPins.add(p);
        return this;
    }

    public Chip addChip(Chip chip)
    {
        chips.add(chip);
        return this;
    }

    public Chip getChip(UUID id)
    {
        if(name == null) {
            return null;
        }
        for(Chip c: chips) {
            if(c.id.equals(id)) {
                return c;
            }
        }
        throw new RuntimeException("No Chip with name: " + name);
    }

    public Pin getInput(UUID id)
    {
        for(Pin p: iPins) {
            if(p.id.equals(id)) {
                return p;
            }
        }
        throw new RuntimeException("No input with name: " + name);
    }

    public Pin getOutput(UUID id)
    {
        for(Pin p: oPins) {
            if(p.id.equals(id)) {
                return p;
            }
        }
        throw new RuntimeException("No output with name: " + name);
    }

    public Pin getPin(UUID id)
    {
        for(Pin p: allPins) {
            if(p.id.equals(id)) {
                return p;
            }
        }
        throw new RuntimeException("No pin with name: " + name);
    }

    public Defaults getDMode() {
        return dMode;
    }

    public void activateInput(String name, boolean a)
    {
        getInput(name).setActivated(a);
    }
}
