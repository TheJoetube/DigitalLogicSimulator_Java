package logic;

import java.util.ArrayList;

public class Pin
{
    public enum PINMODE {
        INPUT,
        OUTPUT
    }

    public String name;
    public PINMODE mode;
    public boolean activated;
    public Pin connectedIn;
    public ArrayList<Pin> connectionsOut = new ArrayList<>();
    public Chip chip;

    public Pin(PINMODE mode, String pName)
    {
        name = pName;
        this.mode = mode;
        activated = false;
    }

    /**
     * Sets the chips that this pin belongs to.
     *
     * @param newChip The chip to set.
     */
    public void setChip(Chip newChip) {
        chip = newChip;
    }

    /**
     * Sets the activation state of this pin.
     * ONLY USE FOR DEBUGGING.
     *
     * @param activated The state to set the pin to.
     */
    public void setActivated(boolean activated)
    {
        this.activated = activated;
    }
}
