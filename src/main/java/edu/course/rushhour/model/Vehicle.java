package edu.course.rushhour.model;

import java.util.Objects;

/** An immutable vehicle occupying consecutive cells on one board axis. */
public final class Vehicle {
    private final String id;
    private final int length;
    private final int row;
    private final int column;
    private final Orientation orientation;
    private final Player owner;

    /**
     * Creates a vehicle; a null owner denotes a neutral obstacle.
     *
     * @param id unique board identifier
     * @param length number of occupied cells
     * @param row first row
     * @param column first column
     * @param orientation fixed movement axis
     * @param owner target owner, or null for a neutral vehicle
     */
    public Vehicle(String id, int length, int row, int column, Orientation orientation, Player owner) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Vehicle id must not be blank");
        }
        if (length < 1) {
            throw new IllegalArgumentException("Vehicle length must be positive");
        }
        this.id = id;
        this.length = length;
        this.row = row;
        this.column = column;
        this.orientation = Objects.requireNonNull(orientation, "orientation");
        this.owner = owner;
    }

    /**
     * Returns this vehicle's identifier.
     *
     * @return vehicle id
     */
    public String id() {
        return id;
    }

    /**
     * Returns the vehicle length in cells.
     *
     * @return vehicle length
     */
    public int length() {
        return length;
    }

    /**
     * Returns the first occupied row.
     *
     * @return row index
     */
    public int row() {
        return row;
    }

    /**
     * Returns the first occupied column.
     *
     * @return column index
     */
    public int column() {
        return column;
    }

    /**
     * Returns the vehicle's fixed orientation.
     *
     * @return orientation
     */
    public Orientation orientation() {
        return orientation;
    }

    /**
     * Returns the target owner, or null for neutral vehicles.
     *
     * @return owner or null
     */
    public Player owner() {
        return owner;
    }

    /**
     * Returns a copy translated along this vehicle's axis.
     *
     * @param distance signed number of cells
     * @return translated vehicle
     */
    public Vehicle translated(int distance) {
        if (distance == 0) {
            throw new IllegalArgumentException("A vehicle must move at least one cell");
        }
        return new Vehicle(id, length,
                row + (orientation == Orientation.VERTICAL ? distance : 0),
                column + (orientation == Orientation.HORIZONTAL ? distance : 0),
                orientation, owner);
    }

    /**
     * Tests value equality across all vehicle properties.
     *
     * @param other value to compare
     * @return true when all properties match
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Vehicle vehicle)) {
            return false;
        }
        return length == vehicle.length && row == vehicle.row && column == vehicle.column
                && id.equals(vehicle.id) && orientation == vehicle.orientation && owner == vehicle.owner;
    }

    /**
     * Computes a hash code consistent with {@link #equals(Object)}.
     *
     * @return vehicle hash
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, length, row, column, orientation, owner);
    }
}
