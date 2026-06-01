package org.tayatu.strategy;

import org.tayatu.models.Elevator;
import org.tayatu.models.ExternalRequest;

import java.util.List;

/**
 * Strategy Pattern — swap dispatch algorithms without touching ElevatorController.
 */
public interface ElevatorSelectionStrategy {
    /**
     * Pick the best elevator to serve an external (hall-call) request.
     *
     * @return chosen Elevator, or null if none is available
     */
    Elevator selectElevator(List<Elevator> elevators, ExternalRequest request);
}
