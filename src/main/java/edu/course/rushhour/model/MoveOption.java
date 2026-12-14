package edu.course.rushhour.model;

import java.util.Objects;

/** A legal move paired with the board state it produces. */
public record MoveOption(Move move, Board resultingBoard) {
    /**
     * Validates both members of this transition.
     *
     * @param move legal move
     * @param resultingBoard state after the move
     */
    public MoveOption {
        Objects.requireNonNull(move, "move");
        Objects.requireNonNull(resultingBoard, "resultingBoard");
    }
}
