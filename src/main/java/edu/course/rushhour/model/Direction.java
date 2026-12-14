package edu.course.rushhour.model;

/** A one-cell movement direction on the board. */
public enum Direction {
    LEFT(0, -1, Orientation.HORIZONTAL),
    RIGHT(0, 1, Orientation.HORIZONTAL),
    UP(-1, 0, Orientation.VERTICAL),
    DOWN(1, 0, Orientation.VERTICAL);

    private final int rowDelta;
    private final int columnDelta;
    private final Orientation orientation;

    Direction(int rowDelta, int columnDelta, Orientation orientation) {
        this.rowDelta = rowDelta;
        this.columnDelta = columnDelta;
        this.orientation = orientation;
    }

    /**
     * Returns the row change for one step in this direction.
     *
     * @return row delta
     */
    public int rowDelta() {
        return rowDelta;
    }

    /**
     * Returns the column change for one step in this direction.
     *
     * @return column delta
     */
    public int columnDelta() {
        return columnDelta;
    }

    /**
     * Returns the orientation compatible with this direction.
     *
     * @return required vehicle orientation
     */
    public Orientation orientation() {
        return orientation;
    }
}
