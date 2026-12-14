package edu.course.rushhour.game;

import edu.course.rushhour.model.Board;
import edu.course.rushhour.model.Move;
import edu.course.rushhour.model.Player;

/** Strategy interface for selecting one legal move for a player. */
@FunctionalInterface
public interface MoveChooser {
    /**
     * Chooses a legal move from the board's possible successor states.
     *
     * @param board current board
     * @param player active player
     * @return chosen legal move
     */
    Move choose(Board board, Player player);
}
