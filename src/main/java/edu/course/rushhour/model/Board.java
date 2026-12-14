package edu.course.rushhour.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Stores a board and contains the rules for moving its vehicles. */
public final class Board {
    private final int rows;
    private final int columns;
    private final List<Vehicle> vehicles;
    private final List<Exit> exits;
    private final Player winner;

    /** Creates a board that has not been won yet. */
    public Board(int rows, int columns, List<Vehicle> vehicles, List<Exit> exits) {
        this(rows, columns, vehicles, exits, null);
    }

    /** Creates and checks a board. Winner is null while the game is still in progress. */
    public Board(int rows, int columns, List<Vehicle> vehicles, List<Exit> exits, Player winner) {
        if (rows < 1 || columns < 1) {
            throw new IllegalArgumentException("Board dimensions must be positive");
        }
        this.rows = rows;
        this.columns = columns;
        this.vehicles = List.copyOf(vehicles);
        this.exits = List.copyOf(exits);
        this.winner = winner;
        checkBoard();
    }

    /** Returns the number of rows. */
    public int rows() {
        return rows;
    }

    /** Returns the number of columns. */
    public int columns() {
        return columns;
    }

    /** Returns all vehicles on the board. */
    public List<Vehicle> vehicles() {
        return vehicles;
    }

    /** Returns the exits assigned to the players. */
    public List<Exit> exits() {
        return exits;
    }

    /** Returns the winner, or null if the game is not finished. */
    public Player winner() {
        return winner;
    }

    /** Finds a vehicle by its ID. */
    public Vehicle vehicle(String id) {
        for (Vehicle vehicle : vehicles) {
            if (vehicle.id().equals(id)) {
                return vehicle;
            }
        }
        throw new IllegalArgumentException("Unknown vehicle: " + id);
    }

    /** Lists all legal moves for the player whose turn it is. */
    public List<Move> legalMoves(Player player) {
        List<Move> moves = new ArrayList<>();
        if (winner != null) {
            return moves;
        }

        for (Vehicle vehicle : vehicles) {
            for (Direction direction : Direction.values()) {
                if (direction.orientation() == vehicle.orientation()) {
                    addDistances(moves, vehicle, direction);
                }
            }
            addPossibleExit(moves, vehicle, player);
        }
        return moves;
    }

    /**
     * Makes one new board for each legal move. Each vehicle and distance produces
     * a different board state, so no extra state-deduplication step is needed.
     */
    public List<MoveOption> successors(Player player) {
        List<MoveOption> options = new ArrayList<>();
        for (Move move : legalMoves(player)) {
            options.add(new MoveOption(move, apply(move, player)));
        }
        return options;
    }

    /** Applies a legal move and returns the new board. */
    public Board apply(Move move, Player player) {
        if (!legalMoves(player).contains(move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }

        Vehicle vehicle = vehicle(move.vehicleId());
        if (move.exit()) {
            return boardWithout(vehicle, player);
        }
        return boardWith(vehicle.translated(move.distance()), null);
    }

    /** Slides a vehicle while editing the board, before a game starts. */
    public Board slideForEditing(String vehicleId, int distance) {
        if (winner != null) {
            throw new IllegalStateException("A finished board cannot be edited");
        }
        Vehicle vehicle = vehicle(vehicleId);
        if (distance == 0 || !canSlide(vehicle, distance)) {
            throw new IllegalArgumentException("Invalid editor slide for " + vehicleId);
        }
        return boardWith(vehicle.translated(distance), null);
    }

    /** Keeps adding one-cell moves until the next cell is blocked. */
    private void addDistances(List<Move> moves, Vehicle vehicle, Direction direction) {
        int sign = direction == Direction.LEFT || direction == Direction.UP ? -1 : 1;
        for (int distance = 1; canSlide(vehicle, distance * sign); distance++) {
            moves.add(new Move(vehicle.id(), distance * sign, false));
        }
    }

    /** Adds this player's exit move when their target has a clear path out. */
    private void addPossibleExit(List<Move> moves, Vehicle vehicle, Player player) {
        if (vehicle.owner() != player) {
            return;
        }

        Exit exit = exitFor(player);
        if (aligned(vehicle, exit) && exitIsClear(vehicle, exit)) {
            moves.add(new Move(vehicle.id(), distanceToExit(vehicle, exit), true));
        }
    }

    /** Checks all the cells a vehicle crosses, including intermediate cells. */
    private boolean canSlide(Vehicle vehicle, int distance) {
        int sign = Integer.signum(distance);
        for (int step = 1; step <= Math.abs(distance); step++) {
            Vehicle moved = vehicle.translated(step * sign);
            if (!inside(moved) || collides(moved, vehicle.id())) {
                return false;
            }
        }
        return true;
    }

    /** Checks if the complete vehicle is inside the board. */
    private boolean inside(Vehicle vehicle) {
        int lastRow = vehicle.row() + (vehicle.orientation() == Orientation.VERTICAL ? vehicle.length() : 1);
        int lastColumn = vehicle.column()
                + (vehicle.orientation() == Orientation.HORIZONTAL ? vehicle.length() : 1);
        return vehicle.row() >= 0 && vehicle.column() >= 0
                && lastRow <= rows && lastColumn <= columns;
    }

    /** Checks whether a proposed vehicle position overlaps another vehicle. */
    private boolean collides(Vehicle movedVehicle, String movingId) {
        for (int cell = 0; cell < movedVehicle.length(); cell++) {
            int row = movedVehicle.row();
            int column = movedVehicle.column();
            if (movedVehicle.orientation() == Orientation.HORIZONTAL) {
                column += cell;
            } else {
                row += cell;
            }

            for (Vehicle other : vehicles) {
                if (!other.id().equals(movingId) && occupies(other, row, column)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Checks whether a vehicle covers one board cell. */
    private boolean occupies(Vehicle vehicle, int row, int column) {
        if (vehicle.orientation() == Orientation.HORIZONTAL) {
            return vehicle.row() == row
                    && column >= vehicle.column()
                    && column < vehicle.column() + vehicle.length();
        }
        return vehicle.column() == column
                && row >= vehicle.row()
                && row < vehicle.row() + vehicle.length();
    }

    /** Finds the exit belonging to a player. */
    private Exit exitFor(Player player) {
        for (Exit exit : exits) {
            if (exit.owner() == player) {
                return exit;
            }
        }
        throw new IllegalStateException("No exit configured for " + player);
    }

    /** Checks whether a target is on the row or column of its exit. */
    private boolean aligned(Vehicle vehicle, Exit exit) {
        if (exit.direction().orientation() == Orientation.HORIZONTAL) {
            return vehicle.row() == exit.row();
        }
        return vehicle.column() == exit.column();
    }

    /** Checks the cells between a target and its exit. */
    private boolean exitIsClear(Vehicle target, Exit exit) {
        int start;
        int end;
        int row = exit.row();

        if (exit.direction() == Direction.RIGHT) {
            start = target.column() + target.length();
            end = columns;
        } else if (exit.direction() == Direction.LEFT) {
            start = 0;
            end = target.column();
        } else if (exit.direction() == Direction.DOWN) {
            start = target.row() + target.length();
            end = rows;
        } else {
            start = 0;
            end = target.row();
        }

        for (int position = start; position < end; position++) {
            int checkRow = row;
            int checkColumn = position;
            if (exit.direction() == Direction.UP || exit.direction() == Direction.DOWN) {
                checkRow = position;
                checkColumn = exit.column();
            }
            for (Vehicle other : vehicles) {
                if (!other.id().equals(target.id()) && occupies(other, checkRow, checkColumn)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Calculates how far the target moves to leave the board completely. */
    private int distanceToExit(Vehicle vehicle, Exit exit) {
        return switch (exit.direction()) {
            case RIGHT -> columns - vehicle.column();
            case LEFT -> -(vehicle.column() + vehicle.length());
            case DOWN -> rows - vehicle.row();
            case UP -> -(vehicle.row() + vehicle.length());
        };
    }

    /** Makes a copy of the board with one vehicle moved. */
    private Board boardWith(Vehicle replacement, Player newWinner) {
        List<Vehicle> newVehicles = new ArrayList<>();
        for (Vehicle vehicle : vehicles) {
            if (vehicle.id().equals(replacement.id())) {
                newVehicles.add(replacement);
            } else {
                newVehicles.add(vehicle);
            }
        }
        return new Board(rows, columns, newVehicles, exits, newWinner);
    }

    /** Makes a copy of the board after a target has left and won. */
    private Board boardWithout(Vehicle removed, Player newWinner) {
        List<Vehicle> newVehicles = new ArrayList<>();
        for (Vehicle vehicle : vehicles) {
            if (!vehicle.id().equals(removed.id())) {
                newVehicles.add(vehicle);
            }
        }
        return new Board(rows, columns, newVehicles, exits, newWinner);
    }

    /** Checks that the board has valid vehicles, exits, and target positions. */
    private void checkBoard() {
        Set<String> vehicleIds = new HashSet<>();
        Set<Player> targetOwners = new HashSet<>();

        for (Vehicle vehicle : vehicles) {
            if (!vehicleIds.add(vehicle.id())) {
                throw new IllegalArgumentException("Duplicate vehicle id: " + vehicle.id());
            }
            if (!inside(vehicle)) {
                throw new IllegalArgumentException("Vehicle outside board: " + vehicle.id());
            }
            if (vehicle.owner() != null && !targetOwners.add(vehicle.owner())) {
                throw new IllegalArgumentException("More than one target for " + vehicle.owner());
            }
        }

        for (int first = 0; first < vehicles.size(); first++) {
            for (int second = first + 1; second < vehicles.size(); second++) {
                if (vehiclesOverlap(vehicles.get(first), vehicles.get(second))) {
                    throw new IllegalArgumentException("Vehicles overlap");
                }
            }
        }

        checkExits(targetOwners);
    }

    /** Checks that each player has one valid exit and one target. */
    private void checkExits(Set<Player> targetOwners) {
        Set<Player> exitOwners = new HashSet<>();
        if (exits.size() != Player.values().length) {
            throw new IllegalArgumentException("Exactly one exit per player is required");
        }

        for (Exit exit : exits) {
            if (!exitOwners.add(exit.owner())) {
                throw new IllegalArgumentException("Duplicate exit for " + exit.owner());
            }
            if (!insideExit(exit)) {
                throw new IllegalArgumentException("Exit is not on its board edge");
            }
            if (!targetOwners.contains(exit.owner()) && winner != exit.owner()) {
                throw new IllegalArgumentException("Missing target for " + exit.owner());
            }
            for (Vehicle vehicle : vehicles) {
                if (vehicle.owner() == exit.owner()) {
                    if (vehicle.orientation() != exit.direction().orientation() || !aligned(vehicle, exit)) {
                        throw new IllegalArgumentException("Target is not aligned with its exit");
                    }
                }
            }
        }

        for (Player player : Player.values()) {
            if (!exitOwners.contains(player)) {
                throw new IllegalArgumentException("Missing exit for " + player);
            }
        }
    }

    /** Checks if the exit coordinate is on the edge named by its direction. */
    private boolean insideExit(Exit exit) {
        if (exit.row() < 0 || exit.row() >= rows || exit.column() < 0 || exit.column() >= columns) {
            return false;
        }
        return switch (exit.direction()) {
            case LEFT -> exit.column() == 0;
            case RIGHT -> exit.column() == columns - 1;
            case UP -> exit.row() == 0;
            case DOWN -> exit.row() == rows - 1;
        };
    }

    /** Checks that two vehicles share no cells. */
    private boolean vehiclesOverlap(Vehicle first, Vehicle second) {
        for (int cell = 0; cell < first.length(); cell++) {
            int row = first.row();
            int column = first.column();
            if (first.orientation() == Orientation.HORIZONTAL) {
                column += cell;
            } else {
                row += cell;
            }
            if (occupies(second, row, column)) {
                return true;
            }
        }
        return false;
    }

    /** Compares boards by their dimensions, contents, exits, and winner. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Board board)) {
            return false;
        }
        return rows == board.rows && columns == board.columns
                && new HashSet<>(vehicles).equals(new HashSet<>(board.vehicles))
                && new HashSet<>(exits).equals(new HashSet<>(board.exits))
                && winner == board.winner;
    }

    /** Returns a hash code for use in collections. */
    @Override
    public int hashCode() {
        return Objects.hash(rows, columns, new HashSet<>(vehicles), new HashSet<>(exits), winner);
    }
}
