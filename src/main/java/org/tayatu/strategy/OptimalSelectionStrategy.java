package org.tayatu.strategy;

import org.tayatu.enums.ElevatorState;
import org.tayatu.models.Elevator;
import org.tayatu.models.ExternalRequest;

import java.util.List;

/**
 * Picks the elevator with the lowest estimated travel cost to serve the request.
 * Skips elevators in MAINTENANCE or at capacity.
 */
public class OptimalSelectionStrategy implements ElevatorSelectionStrategy {

    @Override
    public Elevator selectElevator(List<Elevator> elevators, ExternalRequest request) {
        Elevator best = null;
        int bestCost  = Integer.MAX_VALUE;

        for (Elevator elevator : elevators) {
            if (elevator.getState() == ElevatorState.MAINTENANCE) continue;
            if (elevator.isAtCapacity()) continue;

            int cost = elevator.estimatedCost(request.getSourceFloor(), request.getDirection());
            if (cost < bestCost) {
                bestCost = cost;
                best     = elevator;
            }
        }
        return best;
    }
}
