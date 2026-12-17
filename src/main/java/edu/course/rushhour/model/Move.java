package edu.course.rushhour.model;

import java.util.Objects;

/** A one-turn slide, or an exit action for the active player's target. */
public record Move(String vehicleId, int distance, boolean exit) {
    /**
     * Validates the vehicle identifier and non-zero movement distance.
     *
     * @param vehicleId moved vehicle
     * @param distance signed displacement
     * @param exit true when the target leaves the board and wins
     */
    public Move {
        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("Vehicle id must not be blank");
        }
        if (distance == 0) {
            throw new IllegalArgumentException("Move distance must not be zero");
        }
        Objects.requireNonNull(vehicleId);
    }

    /**
     * Shows the move in the same form that a player types into the console.
     *
     * @return simple console command, such as "move H -1" or "exit H"
     */
    @Override
    public String toString() {
        if (exit) {
            return "exit " + vehicleId;
        }
        return "move " + vehicleId + " " + distance;
    }
}
