package edu.course.rushhour.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Checks that possible moves are easy for a console player to read. */
class MoveTest {
    /**
     * Confirms normal slides are shown as commands the player can type.
     */
    @Test
    void showsSlideAsConsoleCommand() {
        assertEquals("move H -1", new Move("H", -1, false).toString());
    }

    /**
     * Confirms exit moves are shown as commands the player can type.
     */
    @Test
    void showsExitAsConsoleCommand() {
        assertEquals("exit H", new Move("H", 6, true).toString());
    }
}
