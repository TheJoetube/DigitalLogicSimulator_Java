package Logic;

import java.util.ArrayList;
import java.util.UUID;

public class Pin
{
    public enum PINMODE {
        INPUT,
        OUTPUT
    }

    public UUID id;
    public String name;
    public PINMODE mode;
    public boolean activated;
    Pin connectionIn = null;
    public ArrayList<Pin> connectionsOut = new ArrayList<>();
    public Chip chip;

    public Pin(PINMODE mode)
    {
        id = UUID.randomUUID();
        name = "Unnamed";
        this.mode = mode;
        activated = false;
    }

    public Pin(PINMODE mode, String pName)
    {
        id = UUID.randomUUID();
        name = pName;
        this.mode = mode;
        activated = false;
    }

    public void setChip(Chip c) {
        chip = c;
    }

    public void setActivated(boolean activated)
    {
        this.activated = activated;
    }

    public void setUUID(UUID id) {
        this.id = id;
    }

    public UUID getID() {
        return id;
    }
}
