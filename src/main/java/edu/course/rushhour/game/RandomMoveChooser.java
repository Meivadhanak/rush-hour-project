package edu.course.rushhour.game;

import edu.course.rushhour.model.Board;
import edu.course.rushhour.model.Move;
import edu.course.rushhour.model.MoveOption;
import edu.course.rushhour.model.Player;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Strategy that chooses uniformly from distinct legal successor states. */
public final class RandomMoveChooser implements MoveChooser {
    private final Random random;

    /**
     * Creates a chooser using a non-deterministic random source.
     */
    public RandomMoveChooser() {
        this(new Random());
    }

    /**
     * Creates a chooser with an injectable random source for reproducible tests.
     *
     * @param random random number generator
     */
    public RandomMoveChooser(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * Selects one successor uniformly at random.
     *
     * @param board current board
     * @param player active player
     * @return selected legal move
     * @throws IllegalStateException when the player has no legal successors
     */
    @Override
    public Move choose(Board board, Player player) {
        List<MoveOption> options = board.successors(player);
        if (options.isEmpty()) {
            throw new IllegalStateException("No legal moves for " + player);
        }
        return options.get(random.nextInt(options.size())).move();
    }
}
