package org.tayatu.models;

import org.tayatu.enums.Direction;

/**
 * Represents a floor in the building.
 * Each floor has UP/DOWN hall buttons and a display.
 */
public class Floor {
    private final int floorNumber;
    private final Display display;
    private boolean upButtonActive;
    private boolean downButtonActive;

    public Floor(int floorNumber) {
        this.floorNumber = floorNumber;
        this.display = new Display();
    }

    public int getFloorNumber() { return floorNumber; }

    public void pressUpButton()   { upButtonActive = true; }
    public void pressDownButton() { downButtonActive = true; }

    public void elevatorArrived(Direction direction) {
        display.update(floorNumber, direction);
        if (direction == Direction.UP)   upButtonActive = false;
        if (direction == Direction.DOWN) downButtonActive = false;
        System.out.printf("  [Floor %d] Doors open — going %s%n", floorNumber, direction);
    }

    public boolean isUpButtonActive()   { return upButtonActive; }
    public boolean isDownButtonActive() { return downButtonActive; }
}
