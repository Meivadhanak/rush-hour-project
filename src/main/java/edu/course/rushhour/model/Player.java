package edu.course.rushhour.model;

/** Identifies one of the two players. */
public enum Player {
    HUMAN,
    MACHINE;

    /**
     * Returns the other player.
     *
     * @return the opponent of this player
     */
    public Player opponent() {
        return this == HUMAN ? MACHINE : HUMAN;
    }
}
