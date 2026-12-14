package edu.course.rushhour.persistence;

import edu.course.rushhour.model.Board;

import java.sql.SQLException;
import java.util.Optional;

/** Repository abstraction for saving and loading board snapshots. */
public interface BoardRepository {
    /**
     * Saves a board under a user-visible label.
     *
     * @param label save name
     * @param board board snapshot
     * @return generated database id
     * @throws SQLException when persistence fails
     */
    long save(String label, Board board) throws SQLException;

    /**
     * Loads the most recently saved board with the supplied label.
     *
     * @param label save name
     * @return board if a matching save exists
     * @throws SQLException when database access fails
     */
    Optional<Board> load(String label) throws SQLException;
}
