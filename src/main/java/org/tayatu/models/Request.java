package org.tayatu.models;

import org.tayatu.enums.Direction;
import org.tayatu.enums.RequestType;

public abstract class Request {
    protected final int destinationFloor;
    protected final Direction direction;
    protected final RequestType type;

    protected Request(int destinationFloor, Direction direction, RequestType type) {
        this.destinationFloor = destinationFloor;
        this.direction = direction;
        this.type = type;
    }

    public int getDestinationFloor() { return destinationFloor; }
    public Direction getDirection()  { return direction; }
    public RequestType getType()     { return type; }
}
