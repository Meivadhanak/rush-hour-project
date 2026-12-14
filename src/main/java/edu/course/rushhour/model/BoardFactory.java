package edu.course.rushhour.model;

import java.util.List;

/** Factory for the built-in two-player 6 by 12 sample layout. */
public final class BoardFactory {
    private BoardFactory() {
    }

    /**
     * Creates the default layout with separated target rows and opposing exits.
     *
     * @return default Rush Hour board
     */
    public static Board defaultBoard() {
        return new Board(6, 12, List.of(
                new Vehicle("H", 2, 2, 1, Orientation.HORIZONTAL, Player.HUMAN),
                new Vehicle("M", 2, 4, 9, Orientation.HORIZONTAL, Player.MACHINE),
                new Vehicle("A", 3, 0, 3, Orientation.VERTICAL, null),
                new Vehicle("B", 2, 3, 3, Orientation.VERTICAL, null),
                new Vehicle("C", 2, 0, 5, Orientation.HORIZONTAL, null),
                new Vehicle("D", 3, 1, 7, Orientation.VERTICAL, null),
                new Vehicle("E", 2, 4, 5, Orientation.HORIZONTAL, null),
                new Vehicle("F", 2, 0, 9, Orientation.VERTICAL, null),
                new Vehicle("G", 3, 5, 1, Orientation.HORIZONTAL, null),
                new Vehicle("J", 3, 3, 11, Orientation.VERTICAL, null),
                new Vehicle("K", 2, 1, 4, Orientation.HORIZONTAL, null),
                new Vehicle("L", 2, 2, 10, Orientation.VERTICAL, null),
                new Vehicle("N", 2, 3, 5, Orientation.HORIZONTAL, null),
                new Vehicle("P", 2, 0, 1, Orientation.VERTICAL, null)
        ), List.of(
                new Exit(Player.HUMAN, 2, 11, Direction.RIGHT),
                new Exit(Player.MACHINE, 4, 0, Direction.LEFT)
        ));
    }
}
