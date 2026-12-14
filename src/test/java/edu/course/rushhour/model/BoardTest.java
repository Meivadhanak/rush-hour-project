package edu.course.rushhour.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Exhaustive focused checks for board validation, sliding, exits, and turn rules. */
class BoardTest {
    /**
     * Confirms the provided level is an in-bounds 6 by 12 layout with both targets.
     */
    @Test
    void defaultBoardIsValid() {
        Board board = BoardFactory.defaultBoard();

        assertEquals(6, board.rows());
        assertEquals(12, board.columns());
        assertEquals(2, board.vehicles().stream().filter(vehicle -> vehicle.owner() != null).count());
        assertFalse(board.legalMoves(Player.HUMAN).isEmpty());
    }

    /**
     * Confirms multi-cell slides are available only when every intermediate cell is clear.
     */
    @Test
    void slidesIncludeEveryClearDistanceAndCannotJumpAnObstacle() {
        Board board = boardWithHumanTargetAndBlocker();

        assertTrue(board.legalMoves(Player.HUMAN).contains(new Move("H", 1, false)));
        assertFalse(board.legalMoves(Player.HUMAN).contains(new Move("H", 2, false)));
        assertFalse(board.legalMoves(Player.HUMAN).contains(new Move("H", 4, true)));
    }

    /**
     * Confirms a player's target can leave only through its own clear exit.
     */
    @Test
    void targetExitsOnlyThroughItsOwnClearLaneAndEndsTheGame() {
        Board board = openBoard();

        assertTrue(board.legalMoves(Player.HUMAN).contains(new Move("H", 4, true)));
        assertFalse(board.legalMoves(Player.HUMAN).contains(new Move("M", -3, true)));
        Board won = board.apply(new Move("H", 4, true), Player.HUMAN);

        assertEquals(Player.HUMAN, won.winner());
        assertThrows(IllegalArgumentException.class,
                () -> won.apply(new Move("M", -3, true), Player.MACHINE));
        assertTrue(won.successors(Player.MACHINE).isEmpty());
    }

    /**
     * Confirms horizontal and vertical translations cannot change a vehicle's axis.
     */
    @Test
    void editorSlidesKeepVehiclesInBoundsAndOnTheirAxis() {
        Board board = openBoard();

        Board edited = board.slideForEditing("M", 1);
        assertEquals(2, edited.vehicle("M").column());
        assertEquals(0, edited.vehicle("M").row());
        assertThrows(IllegalArgumentException.class, () -> board.slideForEditing("M", -2));
    }

    /**
     * Confirms invalid board dimensions, overlaps, and out-of-bounds vehicles are rejected.
     */
    @Test
    void invalidLayoutsAreRejected() {
        List<Exit> exits = openBoard().exits();
        assertThrows(IllegalArgumentException.class, () -> new Board(0, 4, List.of(), exits));
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 4, List.of(
                new Vehicle("H", 2, 1, 0, Orientation.HORIZONTAL, Player.HUMAN),
                new Vehicle("X", 2, 1, 1, Orientation.HORIZONTAL, null),
                new Vehicle("M", 2, 0, 1, Orientation.HORIZONTAL, Player.MACHINE)
        ), exits));
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 4, List.of(
                new Vehicle("H", 2, 1, 3, Orientation.HORIZONTAL, Player.HUMAN),
                new Vehicle("M", 2, 0, 1, Orientation.HORIZONTAL, Player.MACHINE)
        ), exits));
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 4, List.of(
                new Vehicle("H", 2, 0, 0, Orientation.HORIZONTAL, Player.HUMAN),
                new Vehicle("M", 2, 2, 1, Orientation.HORIZONTAL, Player.MACHINE)
        ), exits));
    }

    /**
     * Confirms successor generation returns each distinct board state once.
     */
    @Test
    void successorsRepresentDistinctPossibleStates() {
        Board board = openBoard();
        List<MoveOption> options = board.successors(Player.HUMAN);

        assertEquals(options.size(), options.stream().map(MoveOption::resultingBoard).distinct().count());
        assertTrue(options.stream().anyMatch(option -> option.move().exit()));
    }

    /**
     * Creates a small board with open lanes for both targets.
     *
     * @return valid test board
     */
    private Board openBoard() {
        return new Board(3, 4, List.of(
                new Vehicle("H", 2, 1, 0, Orientation.HORIZONTAL, Player.HUMAN),
                new Vehicle("M", 2, 0, 1, Orientation.HORIZONTAL, Player.MACHINE)
        ), List.of(
                new Exit(Player.HUMAN, 1, 3, Direction.RIGHT),
                new Exit(Player.MACHINE, 0, 0, Direction.LEFT)
        ));
    }

    /**
     * Creates a small board with the human target's exit lane blocked.
     *
     * @return valid blocked-lane test board
     */
    private Board boardWithHumanTargetAndBlocker() {
        return new Board(3, 4, List.of(
                new Vehicle("H", 2, 1, 0, Orientation.HORIZONTAL, Player.HUMAN),
                new Vehicle("M", 2, 0, 1, Orientation.HORIZONTAL, Player.MACHINE),
                new Vehicle("X", 1, 1, 3, Orientation.HORIZONTAL, null)
        ), List.of(
                new Exit(Player.HUMAN, 1, 3, Direction.RIGHT),
                new Exit(Player.MACHINE, 0, 0, Direction.LEFT)
        ));
    }
}
