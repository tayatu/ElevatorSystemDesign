package org.tayatu.controller;

import org.tayatu.models.Elevator;
import org.tayatu.models.ExternalRequest;
import org.tayatu.models.Floor;
import org.tayatu.models.InternalRequest;
import org.tayatu.strategy.ElevatorSelectionStrategy;
import org.tayatu.strategy.OptimalSelectionStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * Central brain of the system — Singleton.
 *
 * Responsibilities:
 *   1. Accept external (hall-call) and internal (in-cabin) requests.
 *   2. Delegate elevator selection to a pluggable Strategy.
 *   3. Drive the simulation step-by-step.
 */
public class ElevatorController {

    // ------------------------------------------------------------------ //
    //  Singleton                                                           //
    // ------------------------------------------------------------------ //

    private static volatile ElevatorController instance;

    public static ElevatorController getInstance(int numElevators, int numFloors, int capacity) {
        if (instance == null) {
            synchronized (ElevatorController.class) {
                if (instance == null) {
                    instance = new ElevatorController(numElevators, numFloors, capacity);
                }
            }
        }
        return instance;
    }

    // ------------------------------------------------------------------ //
    //  State                                                               //
    // ------------------------------------------------------------------ //

    private final List<Elevator> elevators;
    private final List<Floor>    floors;
    private ElevatorSelectionStrategy strategy;

    private ElevatorController(int numElevators, int numFloors, int capacity) {
        this.strategy  = new OptimalSelectionStrategy();
        this.elevators = new ArrayList<>();
        this.floors    = new ArrayList<>();

        for (int i = 0; i < numElevators; i++) {
            elevators.add(new Elevator(i, numFloors, capacity));
        }
        for (int f = 0; f < numFloors; f++) {
            floors.add(new Floor(f));
        }

        System.out.printf("[Controller] Building ready — %d elevators, %d floors%n",
                numElevators, numFloors);
    }

    // ------------------------------------------------------------------ //
    //  Public request handlers                                            //
    // ------------------------------------------------------------------ //

    /**
     * Someone on floor {@code sourceFloor} pressed the UP/DOWN hall button.
     */
    public void handleExternalRequest(ExternalRequest request) {
        System.out.printf("%n[Controller] External request received: %s%n", request);
        floors.get(request.getSourceFloor())
              .pressUpButton(); // simplified: direction-agnostic for display

        Elevator chosen = strategy.selectElevator(elevators, request);
        if (chosen == null) {
            System.out.println("[Controller] WARNING — no elevator available!");
            return;
        }
        System.out.printf("[Controller] Dispatching %s%n", chosen);
        chosen.addFloor(request.getSourceFloor());
    }

    /**
     * A passenger inside elevator {@code elevatorId} pressed floor {@code dest}.
     */
    public void handleInternalRequest(InternalRequest request) {
        System.out.printf("%n[Controller] Internal request: Elevator %d -> Floor %d%n",
                request.getElevatorId(), request.getDestinationFloor());

        elevators.get(request.getElevatorId())
                 .addFloor(request.getDestinationFloor());
    }

    /**
     * Advance the entire system by one time step.
     * In production this would be driven by a scheduled executor.
     */
    public void step() {
        for (Elevator elevator : elevators) {
            elevator.step(floors);
        }
    }

    /**
     * Run {@code steps} simulation ticks.
     */
    public void simulate(int steps) {
        for (int t = 1; t <= steps; t++) {
            System.out.printf("%n--- Tick %d ---%n", t);
            step();
        }
    }

    // ------------------------------------------------------------------ //
    //  Configuration                                                      //
    // ------------------------------------------------------------------ //

    /** Swap the dispatch algorithm at runtime — Strategy Pattern. */
    public void setStrategy(ElevatorSelectionStrategy strategy) {
        this.strategy = strategy;
    }

    public void setElevatorMaintenance(int elevatorId) {
        elevators.get(elevatorId).setUnderMaintenance();
        System.out.printf("[Controller] Elevator %d set to MAINTENANCE%n", elevatorId);
    }

    public List<Elevator> getElevators() { return elevators; }
    public List<Floor>    getFloors()    { return floors; }
}
