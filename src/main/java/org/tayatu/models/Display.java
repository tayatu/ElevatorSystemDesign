package org.tayatu.models;

import org.tayatu.enums.Direction;

/**
 * Display panel shown inside the elevator and on each floor.
 * Observers (floors) update their display when elevator arrives.
 */
public class Display {
    private int currentFloor;
    private Direction direction;

    public void update(int floor, Direction direction) {
        this.currentFloor = floor;
        this.direction = direction;
        System.out.printf("  [Display] Floor: %d | Direction: %s%n", floor, direction);
    }
}
