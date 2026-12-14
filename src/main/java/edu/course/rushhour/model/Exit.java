package edu.course.rushhour.model;

import java.util.Objects;

/** The board-margin coordinate and outward direction assigned to a target. */
public record Exit(Player owner, int row, int column, Direction direction) {
    /**
     * Validates the exit's owner, coordinate, and outward direction.
     *
     * @param owner player whose target uses the exit
     * @param row exit row
     * @param column exit column
     * @param direction outward direction
     */
    public Exit {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(direction, "direction");
        if (row < 0 || column < 0) {
            throw new IllegalArgumentException("Exit coordinates cannot be negative");
        }
    }
}
