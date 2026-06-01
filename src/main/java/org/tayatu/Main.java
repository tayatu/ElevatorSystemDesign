package org.tayatu;

import org.tayatu.controller.ElevatorController;
import org.tayatu.enums.Direction;
import org.tayatu.models.ExternalRequest;
import org.tayatu.models.InternalRequest;

/**
 * Elevator LLD — N elevators, M floors
 * Design patterns used:
 *   - Singleton  : ElevatorController (one brain for the building)
 *   - Strategy   : ElevatorSelectionStrategy (pluggable dispatch algorithm)
 *   - State      : Elevator.state (IDLE / MOVING / MAINTENANCE)
 *   - Template   : Request hierarchy (ExternalRequest / InternalRequest)
 *
 * Scheduling algorithm: LOOK
 *   Elevators scan in one direction, serving all queued floors,
 *   then reverse — minimising total travel distance.
 *
 * -----------------------------------------------------------------
 * How to walk through this in an interview
 * -----------------------------------------------------------------
 * 1. Requirements   → 3 classes of actors: Building, Elevator, Passenger
 * 2. Core entities  → Elevator, Floor, Request (External/Internal), Display
 * 3. Controller     → Singleton ElevatorController dispatches via Strategy
 * 4. Algorithm      → LOOK: upQueue (TreeSet asc) + downQueue (TreeSet desc)
 * 5. Extensibility  → new strategy? implement ElevatorSelectionStrategy.
 *                     new request type? extend Request.
 * 6. Thread-safety  → Elevator.addFloor / step are synchronized
 *                     Controller singleton uses double-checked locking
 * -----------------------------------------------------------------
 */
public class Main {

    public static void main(String[] args) {

        // Building: 3 elevators, 10 floors (0-9), capacity 8 per elevator
        ElevatorController controller = ElevatorController.getInstance(3, 10, 8);

        // ---- Scenario 1: Hall calls ----
        // Person on floor 5 wants to go UP
        controller.handleExternalRequest(new ExternalRequest(5, Direction.UP));

        // Person on floor 3 wants to go UP
        controller.handleExternalRequest(new ExternalRequest(3, Direction.UP));

        // Person on floor 8 wants to go DOWN
        controller.handleExternalRequest(new ExternalRequest(8, Direction.DOWN));

        // Run 4 ticks: elevators move toward their assigned pickup floors
        controller.simulate(4);

        // ---- Scenario 2: In-cabin button presses ----
        // Passenger in Elevator 0 (picked up at floor 3) wants floor 7
        controller.handleInternalRequest(new InternalRequest(0, 3, 7));

        // Passenger in Elevator 1 (picked up at floor 5) wants floor 9
        controller.handleInternalRequest(new InternalRequest(1, 5, 9));

        // Simulate 6 more ticks
        controller.simulate(6);

        // ---- Scenario 3: Maintenance ----
        controller.setElevatorMaintenance(2);

        // New hall call — controller must skip the maintenance elevator
        controller.handleExternalRequest(new ExternalRequest(2, Direction.UP));
        controller.simulate(3);
    }
}
