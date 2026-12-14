package edu.course.rushhour.persistence;

import edu.course.rushhour.model.Board;
import edu.course.rushhour.model.BoardFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Integration tests for normalized SQLite board persistence. */
class SqliteBoardRepositoryTest {
    @TempDir
    Path temporaryDirectory;

    /**
     * Confirms a board can be saved and reconstructed from a temporary SQLite database.
     *
     * @throws Exception when SQLite setup or persistence fails
     */
    @Test
    void savesAndLoadsBoardSnapshot() throws Exception {
        Board board = BoardFactory.defaultBoard();
        SqliteBoardRepository repository =
                new SqliteBoardRepository(temporaryDirectory.resolve("boards.db"));

        long id = repository.save("default", board);
        Board restored = repository.load("default").orElseThrow();

        assertTrue(id > 0);
        assertEquals(board, restored);
    }

    /**
     * Confirms loading an unknown label yields an empty result.
     *
     * @throws Exception when SQLite setup or query fails
     */
    @Test
    void unknownSaveNameIsEmpty() throws Exception {
        SqliteBoardRepository repository =
                new SqliteBoardRepository(temporaryDirectory.resolve("empty.db"));

        assertTrue(repository.load("missing").isEmpty());
    }
}
