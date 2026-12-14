package edu.course.rushhour.game;

import edu.course.rushhour.model.Board;
import edu.course.rushhour.model.Move;
import edu.course.rushhour.model.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

/** Coordinates turns, applies moves, records history, and logs game activity. */
public final class GameSession {
    private static final Logger LOGGER = Logger.getLogger(GameSession.class.getName());
    private Board board;
    private Player currentPlayer;
    private final List<Move> history = new ArrayList<>();

    /**
     * Starts a game with the human player taking the first turn.
     *
     * @param board starting board
     */
    public GameSession(Board board) {
        this.board = Objects.requireNonNull(board, "board");
        if (board.winner() != null) {
            throw new IllegalArgumentException("Cannot start a game from a finished board");
        }
        this.currentPlayer = Player.HUMAN;
        LOGGER.info("Game started");
    }

    /**
     * Returns the current immutable board state.
     *
     * @return current board
     */
    public Board board() {
        return board;
    }

    /**
     * Returns the player whose turn it is.
     *
     * @return active player
     */
    public Player currentPlayer() {
        return currentPlayer;
    }

    /**
     * Returns an immutable copy of the moves played in this session.
     *
     * @return move history
     */
    public List<Move> history() {
        return List.copyOf(history);
    }

    /**
     * Applies one legal move for the current player and advances the turn.
     *
     * @param move move chosen by the active player
     * @return resulting board
     */
    public Board play(Move move) {
        Player movingPlayer = currentPlayer;
        board = board.apply(move, movingPlayer);
        history.add(move);
        LOGGER.info(() -> movingPlayer + " played " + move);
        if (board.winner() == null) {
            currentPlayer = currentPlayer.opponent();
        } else {
            LOGGER.info(() -> movingPlayer + " won");
        }
        return board;
    }

    /**
     * Reports whether a target has exited and the game is over.
     *
     * @return true when a winner exists
     */
    public boolean isFinished() {
        return board.winner() != null;
    }
}
