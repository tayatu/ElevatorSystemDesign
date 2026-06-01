package org.tayatu.models;

import org.tayatu.enums.Direction;
import org.tayatu.enums.ElevatorState;

import java.util.TreeSet;

/**
 * Core elevator entity.
 *
 * Scheduling: LOOK algorithm
 *   - Serve all floors in the current direction before reversing.
 *   - upQueue   : floors to stop at while going UP   (ascending order)
 *   - downQueue : floors to stop at while going DOWN  (descending order)
 */
public class Elevator {

    private final int id;
    private int currentFloor;
    private Direction direction;
    private ElevatorState state;
    private final int capacity;
    private int currentLoad;

    // TreeSet gives O(log n) insert and O(1) min/max — perfect for LOOK
    private final TreeSet<Integer> upQueue   = new TreeSet<>();
    private final TreeSet<Integer> downQueue = new TreeSet<>();

    private final Display display = new Display();

    public Elevator(int id, int totalFloors, int capacity) {
        this.id = id;
        this.currentFloor = 0;       // start at ground floor
        this.direction = Direction.IDLE;
        this.state = ElevatorState.IDLE;
        this.capacity = capacity;
    }

    // ------------------------------------------------------------------ //
    //  Public API called by ElevatorController                            //
    // ------------------------------------------------------------------ //

    /**
     * Add a floor stop to this elevator's schedule.
     * Thread-safe: controller calls this from a single dispatch thread.
     */
    public synchronized void addFloor(int floor) {
        if (floor == currentFloor) return;
        if (floor > currentFloor) upQueue.add(floor);
        else                      downQueue.add(floor);

        if (state == ElevatorState.IDLE) {
            direction = (floor > currentFloor) ? Direction.UP : Direction.DOWN;
            state = ElevatorState.MOVING;
        }
    }

    /**
     * Advance the elevator by one stop (called by a simulation/timer thread).
     */
    public synchronized void step(java.util.List<Floor> floors) {
        if (state == ElevatorState.MAINTENANCE) return;

        if (direction == Direction.UP) {
            if (!upQueue.isEmpty()) {
                currentFloor = upQueue.first();
                upQueue.remove(currentFloor);
                arrive(floors);
            } else if (!downQueue.isEmpty()) {
                direction = Direction.DOWN;  // next tick will serve downQueue
                return;
            } else {
                goIdle();
            }

        } else if (direction == Direction.DOWN) {
            if (!downQueue.isEmpty()) {
                currentFloor = downQueue.last();
                downQueue.remove(currentFloor);
                arrive(floors);
            } else if (!upQueue.isEmpty()) {
                direction = Direction.UP;   // next tick will serve upQueue
                return;
            } else {
                goIdle();
            }
        }
    }

    // ------------------------------------------------------------------ //
    //  Estimated-cost helper used by the selection strategy               //
    // ------------------------------------------------------------------ //

    /**
     * Returns an approximate "distance cost" to reach the target floor
     * heading in the requested direction.
     *
     * Lower is better. Used by OptimalSelectionStrategy.
     */
    public int estimatedCost(int targetFloor, Direction requestedDir) {
        if (state == ElevatorState.MAINTENANCE) return Integer.MAX_VALUE;

        // Idle: straight-line distance
        if (direction == Direction.IDLE) return Math.abs(currentFloor - targetFloor);

        // Same direction and target is ahead — best case
        if (direction == Direction.UP && requestedDir == Direction.UP && targetFloor >= currentFloor)
            return targetFloor - currentFloor;

        if (direction == Direction.DOWN && requestedDir == Direction.DOWN && targetFloor <= currentFloor)
            return currentFloor - targetFloor;

        // Must finish current sweep then come back
        int turnaround = direction == Direction.UP
                ? (upQueue.isEmpty()   ? currentFloor : upQueue.last())
                : (downQueue.isEmpty() ? currentFloor : downQueue.first());

        return Math.abs(turnaround - currentFloor) + Math.abs(turnaround - targetFloor);
    }

    // ------------------------------------------------------------------ //
    //  Internal helpers                                                   //
    // ------------------------------------------------------------------ //

    private void arrive(java.util.List<Floor> floors) {
        display.update(currentFloor, direction);
        System.out.printf("[Elevator %d] Arrived at floor %d (dir=%s, upQ=%s, downQ=%s)%n",
                id, currentFloor, direction, upQueue, downQueue);
        if (currentFloor < floors.size()) {
            floors.get(currentFloor).elevatorArrived(direction);
        }
    }

    private void goIdle() {
        direction = Direction.IDLE;
        state = ElevatorState.IDLE;
        System.out.printf("[Elevator %d] Now IDLE at floor %d%n", id, currentFloor);
    }

    // ------------------------------------------------------------------ //
    //  Accessors                                                          //
    // ------------------------------------------------------------------ //

    public int getId()           { return id; }
    public int getCurrentFloor() { return currentFloor; }
    public Direction getDirection()    { return direction; }
    public ElevatorState getState()    { return state; }
    public boolean isAtCapacity()      { return currentLoad >= capacity; }

    public void setUnderMaintenance()  { state = ElevatorState.MAINTENANCE; }

    @Override
    public String toString() {
        return String.format("Elevator{id=%d, floor=%d, dir=%s, state=%s}", id, currentFloor, direction, state);
    }
}
