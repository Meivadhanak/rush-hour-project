package edu.course.rushhour.game;

import edu.course.rushhour.model.Board;
import edu.course.rushhour.model.BoardFactory;
import edu.course.rushhour.model.Direction;
import edu.course.rushhour.model.Exit;
import edu.course.rushhour.model.Move;
import edu.course.rushhour.model.Orientation;
import edu.course.rushhour.model.Player;
import edu.course.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for turn progression and random successor selection. */
class GameSessionTest {
    /**
     * Confirms the human starts and each non-winning move alternates the active player.
     */
    @Test
    void turnsAlternateAfterEachMove() {
        GameSession game = new GameSession(BoardFactory.defaultBoard());
        Move humanMove = game.board().legalMoves(Player.HUMAN).get(0);

        game.play(humanMove);

        assertEquals(Player.MACHINE, game.currentPlayer());
        Move machineMove = game.board().legalMoves(Player.MACHINE).get(0);
        game.play(machineMove);
        assertEquals(Player.HUMAN, game.currentPlayer());
        assertEquals(2, game.history().size());
    }

    /**
     * Confirms the random strategy always returns a legal one-turn successor.
     */
    @Test
    void randomStrategyChoosesAnAvailableSuccessor() {
        Board board = BoardFactory.defaultBoard();
        MoveChooser chooser = new RandomMoveChooser(new Random(7));

        Move move = chooser.choose(board, Player.HUMAN);

        assertTrue(board.legalMoves(Player.HUMAN).contains(move));
        assertFalse(board.successors(Player.HUMAN).isEmpty());
    }

    /**
     * Confirms a winning move ends the session without advancing to another turn.
     */
    @Test
    void winningMoveEndsSessionAndKeepsWinnerAsLastPlayer() {
        Board board = new Board(3, 4, List.of(
                new Vehicle("H", 2, 1, 0, Orientation.HORIZONTAL, Player.HUMAN),
                new Vehicle("M", 2, 0, 1, Orientation.HORIZONTAL, Player.MACHINE)
        ), List.of(
                new Exit(Player.HUMAN, 1, 3, Direction.RIGHT),
                new Exit(Player.MACHINE, 0, 0, Direction.LEFT)
        ));
        GameSession game = new GameSession(board);

        game.play(new Move("H", 4, true));

        assertTrue(game.isFinished());
        assertEquals(Player.HUMAN, game.board().winner());
        assertEquals(Player.HUMAN, game.currentPlayer());
    }
}
