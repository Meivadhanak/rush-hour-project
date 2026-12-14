package edu.course.rushhour;

import edu.course.rushhour.game.GameSession;
import edu.course.rushhour.game.MoveChooser;
import edu.course.rushhour.game.RandomMoveChooser;
import edu.course.rushhour.level.LevelLoader;
import edu.course.rushhour.model.Board;
import edu.course.rushhour.model.BoardFactory;
import edu.course.rushhour.model.BoardRenderer;
import edu.course.rushhour.model.Move;
import edu.course.rushhour.model.MoveOption;
import edu.course.rushhour.model.Player;
import edu.course.rushhour.model.Vehicle;
import edu.course.rushhour.persistence.SqliteBoardRepository;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Console entry point and command interface for editing and playing Rush Hour. */
public final class Main {
    private final Scanner input;
    private final BoardRenderer renderer = new BoardRenderer();
    private final MoveChooser machine = new RandomMoveChooser();
    private final SqliteBoardRepository repository;
    private Board board;
    private GameSession game;

    /**
     * Creates the command application with the chosen initial board and local database.
     *
     * @param initialBoard initial editable board
     * @param repository local SQL repository
     * @param input console input source
     */
    private Main(Board initialBoard, SqliteBoardRepository repository, Scanner input) {
        this.board = initialBoard;
        this.repository = repository;
        this.input = input;
    }

    /**
     * Starts the application, optionally loading a text level from the first argument.
     *
     * @param args optional path to a text level file
     * @throws SQLException when the SQLite database cannot be initialized
     * @throws IOException when the supplied level cannot be read
     */
    public static void main(String[] args) throws SQLException, IOException {
        Board initialBoard = args.length == 0 ? BoardFactory.defaultBoard() : new LevelLoader().load(Path.of(args[0]));
        SqliteBoardRepository repository = new SqliteBoardRepository(Path.of("rushhour.db"));
        new Main(initialBoard, repository, new Scanner(System.in)).run();
    }

    /**
     * Reads and dispatches commands until the user quits or the input stream ends.
     */
    private void run() {
        System.out.println("Two-player Rush Hour. Type 'help' to see commands.");
        showBoard();
        while (true) {
            if (game == null) {
                System.out.print("edit> ");
            } else if (game.isFinished()) {
                System.out.print("finished> ");
            } else {
                System.out.print("human> ");
            }
            if (!input.hasNextLine()) {
                return;
            }
            String line = input.nextLine().trim();
            if (line.equalsIgnoreCase("quit")) {
                return;
            }
            if (line.isEmpty()) {
                continue;
            }
            try {
                if (!dispatch(line)) {
                    return;
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Error: " + exception.getMessage());
            } catch (SQLException exception) {
                System.err.println("Database error: " + exception.getMessage());
            } catch (IOException exception) {
                System.err.println("Level file error: " + exception.getMessage());
            }
        }
    }

    /**
     * Executes one supported command.
     *
     * @param line entered command
     * @return false when the command requests application exit
     * @throws SQLException when persistence fails
     * @throws IOException when a level file cannot be loaded
     */
    private boolean dispatch(String line) throws SQLException, IOException {
        String[] parts = line.split("\\s+");
        String command = parts[0].toLowerCase();

        if (command.equals("help")) {
            showHelp();
        } else if (command.equals("board")) {
            showBoard();
        } else if (command.equals("vehicles")) {
            showVehicles();
        } else if (command.equals("moves")) {
            showMoves();
        } else if (command.equals("start")) {
            startGame();
        } else if (command.equals("move")) {
            moveVehicle(parts);
        } else if (command.equals("exit")) {
            exitVehicle(parts);
        } else if (command.equals("save")) {
            saveBoard(parts);
        } else if (command.equals("load")) {
            loadBoard(parts);
        } else if (command.equals("level")) {
            loadLevel(parts);
        } else if (command.equals("quit")) {
            return false;
        } else {
            System.out.println("Unknown command. Type 'help'.");
        }
        return true;
    }

    /**
     * Prints available commands and explains edit and play modes.
     */
    private void showHelp() {
        System.out.println("""
                Commands:
                  board                 show the grid
                  vehicles              list vehicle IDs, positions, and owners
                  moves                 list every legal next state
                  move <id> <cells>     slide (signed cells: positive right/down, negative left/up)
                  exit <id>             send the active player's aligned target through its exit
                  start                 begin play (human moves first; machine replies randomly)
                  save <name>           save the current layout/state in rushhour.db
                  load <name>           load the most recently saved layout/state
                  level <path>          load a text level file
                  help                  show this help
                  quit                  exit
                Before 'start', move commands edit the layout. After 'start', turns alternate.
                """);
    }

    /**
     * Prints the current board and any game result.
     */
    private void showBoard() {
        Board current = currentBoard();
        System.out.print(renderer.render(current));
        if (current.winner() != null) {
            System.out.println(current.winner() + " wins!");
        } else if (game != null) {
            System.out.println("Turn: " + game.currentPlayer());
        }
    }

    /**
     * Lists each vehicle's orientation, coordinate, length, and role.
     */
    private void showVehicles() {
        for (Vehicle vehicle : currentBoard().vehicles()) {
            System.out.printf("%s: %s length %d at row %d, column %d (%s)%n",
                    vehicle.id(), vehicle.orientation(), vehicle.length(), vehicle.row() + 1,
                    vehicle.column() + 1, vehicle.owner() == null ? "neutral" : vehicle.owner() + " target");
        }
    }

    /**
     * Displays all currently legal moves for the human's turn or editable board.
     */
    private void showMoves() {
        if (game == null) {
            System.out.println("In edit mode, use 'move <id> <cells>'; the board validates each slide.");
            return;
        }
        if (game.isFinished()) {
            System.out.println("The game has finished.");
            return;
        }
        List<MoveOption> options = game.board().successors(game.currentPlayer());
        for (MoveOption option : options) {
            System.out.println(option.move() + (option.move().exit() ? " (wins)" : ""));
        }
        if (options.isEmpty()) {
            System.out.println("No legal moves.");
        }
    }

    /**
     * Begins a new game from the currently edited board.
     */
    private void startGame() {
        if (game != null && !game.isFinished()) {
            throw new IllegalStateException("A game is already in progress");
        }
        game = new GameSession(board);
        System.out.println("Game started. Human moves first.");
    }

    /**
     * Parses a normal slide and either edits the layout or plays the human turn.
     *
     * @param parts tokenized command
     */
    private void moveVehicle(String[] parts) {
        requireArity(parts, 3);
        int distance = Integer.parseInt(parts[2]);
        if (game == null) {
            board = board.slideForEditing(parts[1], distance);
            showBoard();
            return;
        }
        requireHumanTurn();
        playHumanMove(new Move(parts[1], distance, false));
    }

    /**
     * Plays the active player's target exit action.
     *
     * @param parts tokenized command
     */
    private void exitVehicle(String[] parts) {
        requireArity(parts, 2);
        requireHumanTurn();
        for (Move move : game.board().legalMoves(game.currentPlayer())) {
            if (move.exit() && move.vehicleId().equals(parts[1])) {
                playHumanMove(move);
                return;
            }
        }
        throw new IllegalArgumentException("That target cannot exit on this turn");
    }

    /**
     * Applies the human move and lets the random strategy take its reply.
     *
     * @param move human move
     */
    private void playHumanMove(Move move) {
        game.play(move);
        showBoard();
        if (!game.isFinished()) {
            Move machineMove = machine.choose(game.board(), Player.MACHINE);
            System.out.println("Machine plays " + machineMove);
            game.play(machineMove);
            showBoard();
        }
        board = game.board();
    }

    /**
     * Saves the current board snapshot under a label.
     *
     * @param parts tokenized command
     * @throws SQLException when database persistence fails
     */
    private void saveBoard(String[] parts) throws SQLException {
        requireArity(parts, 2);
        long id = repository.save(parts[1], currentBoard());
        System.out.println("Saved as '" + parts[1] + "' (database id " + id + ").");
    }

    /**
     * Loads a saved layout and returns the application to edit mode.
     *
     * @param parts tokenized command
     * @throws SQLException when database access fails
     */
    private void loadBoard(String[] parts) throws SQLException {
        requireArity(parts, 2);
        Optional<Board> savedBoard = repository.load(parts[1]);
        if (savedBoard.isEmpty()) {
            throw new IllegalArgumentException("No saved board named " + parts[1]);
        }
        board = savedBoard.get();
        game = null;
        showBoard();
    }

    /**
     * Loads an external text level and returns the application to edit mode.
     *
     * @param parts tokenized command
     * @throws IOException when the level file cannot be read
     */
    private void loadLevel(String[] parts) throws IOException {
        requireArity(parts, 2);
        board = new LevelLoader().load(Path.of(parts[1]));
        game = null;
        showBoard();
    }

    /**
     * Returns the active board snapshot, including the latest in-game move.
     *
     * @return current board
     */
    private Board currentBoard() {
        if (game == null) {
            return board;
        }
        return game.board();
    }

    /**
     * Rejects commands issued outside the human player's turn.
     */
    private void requireHumanTurn() {
        if (game == null) {
            throw new IllegalStateException("Start a game before playing moves");
        }
        if (game.isFinished()) {
            throw new IllegalStateException("The game has finished");
        }
        if (game.currentPlayer() != Player.HUMAN) {
            throw new IllegalStateException("It is not the human player's turn");
        }
    }

    /**
     * Verifies an exact number of command tokens.
     *
     * @param parts command tokens
     * @param expected expected token count
     */
    private void requireArity(String[] parts, int expected) {
        if (parts.length != expected) {
            throw new IllegalArgumentException("Expected " + (expected - 1) + " argument(s)");
        }
    }
}
