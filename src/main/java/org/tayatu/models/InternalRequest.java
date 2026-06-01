package org.tayatu.models;

import org.tayatu.enums.Direction;
import org.tayatu.enums.RequestType;

/**
 * A passenger inside elevator presses a floor button.
 */
public class InternalRequest extends Request {
    private final int elevatorId;

    public InternalRequest(int elevatorId, int currentFloor, int destinationFloor) {
        super(destinationFloor,
              destinationFloor > currentFloor ? Direction.UP : Direction.DOWN,
              RequestType.INTERNAL);
        this.elevatorId = elevatorId;
    }

    public int getElevatorId() { return elevatorId; }

    @Override
    public String toString() {
        return String.format("InternalRequest[elevatorId=%d, dest=%d]", elevatorId, destinationFloor);
    }
}
