package edu.course.rushhour.level;

import edu.course.rushhour.model.Board;
import edu.course.rushhour.model.Direction;
import edu.course.rushhour.model.Exit;
import edu.course.rushhour.model.Orientation;
import edu.course.rushhour.model.Player;
import edu.course.rushhour.model.Vehicle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Loads a board from the simple, documented key/value text level format. */
public final class LevelLoader {
    /**
     * Creates a level loader.
     */
    public LevelLoader() {
    }

    /**
     * Parses a UTF-8 level file and validates its board layout.
     *
     * @param path level file path
     * @return parsed board
     * @throws IOException when the file cannot be read
     * @throws IllegalArgumentException when a line or board is invalid
     */
    public Board load(Path path) throws IOException {
        int rows = -1;
        int columns = -1;
        List<Exit> exits = new ArrayList<>();
        List<Vehicle> vehicles = new ArrayList<>();
        List<String> lines = Files.readAllLines(path);
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            try {
                if (line.startsWith("rows=")) {
                    rows = Integer.parseInt(value(line, "rows"));
                } else if (line.startsWith("columns=")) {
                    columns = Integer.parseInt(value(line, "columns"));
                } else if (line.startsWith("exit=")) {
                    exits.add(parseExit(value(line, "exit")));
                } else if (line.startsWith("vehicle=")) {
                    vehicles.add(parseVehicle(value(line, "vehicle")));
                } else {
                    throw new IllegalArgumentException("Unknown line");
                }
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException("Invalid level line " + (index + 1) + ": " + line, exception);
            }
        }
        return new Board(rows, columns, vehicles, exits);
    }

    /**
     * Extracts and checks a key/value line's value.
     *
     * @param line full input line
     * @param key expected key
     * @return trimmed value
     */
    private String value(String line, String key) {
        return line.substring((key + "=").length()).trim();
    }

    /**
     * Parses an exit encoded as owner,row,column,direction.
     *
     * @param text exit fields
     * @return parsed exit
     */
    private Exit parseExit(String text) {
        String[] parts = fields(text, 4);
        return new Exit(Player.valueOf(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                Direction.valueOf(parts[3]));
    }

    /**
     * Parses a vehicle encoded as id,row,column,length,orientation,owner.
     *
     * @param text vehicle fields
     * @return parsed vehicle
     */
    private Vehicle parseVehicle(String text) {
        String[] parts = fields(text, 6);
        Player owner = parts[5].equalsIgnoreCase("NEUTRAL") ? null : Player.valueOf(parts[5]);
        return new Vehicle(parts[0], Integer.parseInt(parts[3]), Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2]), Orientation.valueOf(parts[4]), owner);
    }

    /**
     * Splits a comma-separated record and verifies its arity.
     *
     * @param text record body
     * @param expected number of fields
     * @return trimmed fields
     */
    private String[] fields(String text, int expected) {
        String[] parts = text.split(",", -1);
        if (parts.length != expected) {
            throw new IllegalArgumentException("Expected " + expected + " comma-separated fields");
        }
        for (int index = 0; index < parts.length; index++) {
            parts[index] = parts[index].trim();
        }
        return parts;
    }
}
