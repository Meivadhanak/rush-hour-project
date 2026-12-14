package edu.course.rushhour.level;

import edu.course.rushhour.model.Board;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tests for parsing valid and malformed external text levels. */
class LevelLoaderTest {
    @TempDir
    Path temporaryDirectory;

    /**
     * Confirms a text level is parsed into the expected dimensions and vehicle set.
     *
     * @throws IOException when writing the temporary test file fails
     */
    @Test
    void loadsValidTextLevel() throws IOException {
        Path level = temporaryDirectory.resolve("level.txt");
        Files.writeString(level, """
                rows=3
                columns=4
                exit=HUMAN,1,3,RIGHT
                exit=MACHINE,0,0,LEFT
                vehicle=H,1,0,2,HORIZONTAL,HUMAN
                vehicle=M,0,1,2,HORIZONTAL,MACHINE
                """);

        Board board = new LevelLoader().load(level);

        assertEquals(3, board.rows());
        assertEquals(2, board.vehicles().size());
    }

    /**
     * Confirms malformed field counts and invalid board definitions report a level error.
     *
     * @throws IOException when writing the temporary test file fails
     */
    @Test
    void rejectsMalformedTextLevel() throws IOException {
        Path level = temporaryDirectory.resolve("broken.txt");
        Files.writeString(level, "rows=3\ncolumns=4\nvehicle=H,1,0\n");

        assertThrows(IllegalArgumentException.class, () -> new LevelLoader().load(level));
    }
}
