package org.tayatu.models;

import org.tayatu.enums.Direction;
import org.tayatu.enums.RequestType;

/**
 * Hall call: someone on a floor presses UP or DOWN.
 * destinationFloor here is the source floor (where the person is standing).
 */
public class ExternalRequest extends Request {
    private final int sourceFloor;

    public ExternalRequest(int sourceFloor, Direction direction) {
        super(sourceFloor, direction, RequestType.EXTERNAL);
        this.sourceFloor = sourceFloor;
    }

    public int getSourceFloor() { return sourceFloor; }

    @Override
    public String toString() {
        return String.format("ExternalRequest[floor=%d, dir=%s]", sourceFloor, direction);
    }
}
