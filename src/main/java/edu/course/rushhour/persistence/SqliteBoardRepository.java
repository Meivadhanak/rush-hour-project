package edu.course.rushhour.persistence;

import edu.course.rushhour.model.Board;
import edu.course.rushhour.model.Direction;
import edu.course.rushhour.model.Exit;
import edu.course.rushhour.model.Orientation;
import edu.course.rushhour.model.Player;
import edu.course.rushhour.model.Vehicle;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** SQLite implementation of the board repository using normalized relational tables. */
public final class SqliteBoardRepository implements BoardRepository {
    private final String jdbcUrl;

    /**
     * Creates a repository at the supplied local database file.
     *
     * @param databasePath SQLite file path
     * @throws SQLException when the schema cannot be initialized
     */
    public SqliteBoardRepository(Path databasePath) throws SQLException {
        this.jdbcUrl = "jdbc:sqlite:" + databasePath.toAbsolutePath();
        initialize();
    }

    /**
     * Writes a board, its vehicles, and its exits in one transaction.
     *
     * @param label save name
     * @param board board snapshot
     * @return generated game row id
     * @throws SQLException when any insert fails
     */
    @Override
    public long save(String label, Board board) throws SQLException {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Save label must not be blank");
        }
        try (Connection connection = DriverManager.getConnection(jdbcUrl)) {
            connection.setAutoCommit(false);
            try {
                long id = insertGame(connection, label.trim(), board);
                insertVehicles(connection, id, board);
                insertExits(connection, id, board);
                connection.commit();
                return id;
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    /**
     * Loads the latest board snapshot saved under a label.
     *
     * @param label save name
     * @return matching board, or empty when no save exists
     * @throws SQLException when query or board reconstruction fails
     */
    @Override
    public Optional<Board> load(String label) throws SQLException {
        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT game_id, rows, columns, winner FROM games WHERE label = ? ORDER BY game_id DESC LIMIT 1")) {
            statement.setString(1, label);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                long id = result.getLong("game_id");
                int rows = result.getInt("rows");
                int columns = result.getInt("columns");
                String winnerText = result.getString("winner");
                Player winner = winnerText == null ? null : Player.valueOf(winnerText);
                return Optional.of(new Board(rows, columns, readVehicles(connection, id),
                        readExits(connection, id), winner));
            }
        }
    }

    /**
     * Creates the relational schema when the database is first opened.
     *
     * @throws SQLException when schema creation fails
     */
    private void initialize() throws SQLException {
        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS games (
                        game_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        label TEXT NOT NULL,
                        rows INTEGER NOT NULL,
                        columns INTEGER NOT NULL,
                        winner TEXT,
                        created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS vehicles (
                        game_id INTEGER NOT NULL REFERENCES games(game_id) ON DELETE CASCADE,
                        vehicle_id TEXT NOT NULL,
                        length INTEGER NOT NULL,
                        row_index INTEGER NOT NULL,
                        column_index INTEGER NOT NULL,
                        orientation TEXT NOT NULL,
                        owner TEXT,
                        PRIMARY KEY (game_id, vehicle_id)
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS exits (
                        game_id INTEGER NOT NULL REFERENCES games(game_id) ON DELETE CASCADE,
                        owner TEXT NOT NULL,
                        row_index INTEGER NOT NULL,
                        column_index INTEGER NOT NULL,
                        direction TEXT NOT NULL,
                        PRIMARY KEY (game_id, owner)
                    )
                    """);
        }
    }

    /**
     * Inserts the game header and returns its generated primary key.
     *
     * @param connection transaction connection
     * @param label save name
     * @param board snapshot
     * @return inserted game id
     * @throws SQLException when insertion fails
     */
    private long insertGame(Connection connection, String label, Board board) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO games(label, rows, columns, winner) VALUES (?, ?, ?, ?)")) {
            statement.setString(1, label);
            statement.setInt(2, board.rows());
            statement.setInt(3, board.columns());
            statement.setString(4, board.winner() == null ? null : board.winner().name());
            statement.executeUpdate();
        }
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT last_insert_rowid()")) {
            if (!result.next()) {
                throw new SQLException("SQLite did not return the inserted game id");
            }
            return result.getLong(1);
        }
    }

    /**
     * Inserts every vehicle belonging to a saved board.
     *
     * @param connection transaction connection
     * @param gameId parent game id
     * @param board board snapshot
     * @throws SQLException when a vehicle insert fails
     */
    private void insertVehicles(Connection connection, long gameId, Board board) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO vehicles(game_id, vehicle_id, length, row_index, column_index, orientation, owner)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """)) {
            for (Vehicle vehicle : board.vehicles()) {
                statement.setLong(1, gameId);
                statement.setString(2, vehicle.id());
                statement.setInt(3, vehicle.length());
                statement.setInt(4, vehicle.row());
                statement.setInt(5, vehicle.column());
                statement.setString(6, vehicle.orientation().name());
                statement.setString(7, vehicle.owner() == null ? null : vehicle.owner().name());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    /**
     * Inserts both player exits for a saved board.
     *
     * @param connection transaction connection
     * @param gameId parent game id
     * @param board board snapshot
     * @throws SQLException when an exit insert fails
     */
    private void insertExits(Connection connection, long gameId, Board board) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO exits(game_id, owner, row_index, column_index, direction) VALUES (?, ?, ?, ?, ?)
                """)) {
            for (Exit exit : board.exits()) {
                statement.setLong(1, gameId);
                statement.setString(2, exit.owner().name());
                statement.setInt(3, exit.row());
                statement.setInt(4, exit.column());
                statement.setString(5, exit.direction().name());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    /**
     * Reads all vehicles belonging to a saved game.
     *
     * @param connection database connection
     * @param gameId parent game id
     * @return vehicles in stable identifier order
     * @throws SQLException when a query fails
     */
    private List<Vehicle> readVehicles(Connection connection, long gameId) throws SQLException {
        List<Vehicle> vehicles = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT vehicle_id, length, row_index, column_index, orientation, owner
                FROM vehicles WHERE game_id = ? ORDER BY vehicle_id
                """)) {
            statement.setLong(1, gameId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    String ownerText = result.getString("owner");
                    vehicles.add(new Vehicle(result.getString("vehicle_id"), result.getInt("length"),
                            result.getInt("row_index"), result.getInt("column_index"),
                            Orientation.valueOf(result.getString("orientation")),
                            ownerText == null ? null : Player.valueOf(ownerText)));
                }
            }
        }
        return vehicles;
    }

    /**
     * Reads both player exits belonging to a saved game.
     *
     * @param connection database connection
     * @param gameId parent game id
     * @return exits in owner order
     * @throws SQLException when a query fails
     */
    private List<Exit> readExits(Connection connection, long gameId) throws SQLException {
        List<Exit> exits = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT owner, row_index, column_index, direction
                FROM exits WHERE game_id = ? ORDER BY owner
                """)) {
            statement.setLong(1, gameId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    exits.add(new Exit(Player.valueOf(result.getString("owner")), result.getInt("row_index"),
                            result.getInt("column_index"), Direction.valueOf(result.getString("direction"))));
                }
            }
        }
        return exits;
    }
}
