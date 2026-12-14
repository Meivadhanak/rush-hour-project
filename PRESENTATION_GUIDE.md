# Rush Hour: simple project presentation

Use this as a study guide. Try to understand the examples and explain them in your own words.

## A short introduction

> My project is a two-player version of Rush Hour. The board is a grid. Each vehicle is either horizontal or vertical and can only slide along that direction. The human controls target H and the computer controls target M. Both players can move any vehicle, but each player can only win by taking their own target out through its exit. The computer looks at the legal next moves and chooses one randomly.

## How one move works

1. The game asks which vehicle to move and by how many cells.
2. The board checks that the vehicle moves along its fixed direction.
3. It checks every cell on the path. Another vehicle or the board edge makes the move illegal.
4. If the move is valid, the board returns an updated state.
5. After the human's move, the computer makes a random legal move.
6. A player wins by using `exit H` or `exit M` when their target is aligned with its exit and the way out is clear.

The starting layout has obstacles next to H, so `move H 1` is not legal. Use `moves` after starting to see legal options. For example, `move H -1` is a valid opening move on the default board.

## The important code, in plain language

| File or class | What it does |
|---|---|
| `Main.java` | Reads commands such as `start`, `move`, `save`, and `load`. |
| `Board.java` | Holds the board and checks legal moves, collisions, and exits. |
| `Vehicle.java` | Stores one vehicle's ID, size, position, direction, and owner. |
| `BoardFactory.java` | Builds the default board at program startup. |
| `LevelLoader.java` | Reads a board layout from a text file. |
| `GameSession.java` | Tracks whose turn it is and whether someone won. |
| `RandomMoveChooser.java` | Picks one of the computer's possible next moves at random. |
| `BoardRenderer.java` | Prints the board as a grid in the console. |
| `SqliteBoardRepository.java` | Saves and loads boards in the local SQLite database. |

The code is split into classes so each class has a smaller job. The board rules are separate from the console commands and the database.

## How to read the main game logic

Start with `Board.legalMoves`. It goes through each vehicle and tries the directions that match the vehicle's orientation.

For each direction, `addDistances` tries moving one cell, then two, then three, until it reaches a blocked position. `canSlide` checks each step. `inside` checks the board edge, and `collides` checks other vehicles.

When a move is chosen, `apply` checks that it is legal, copies the vehicle list, and returns a new `Board`. The old board is left unchanged. This makes it easier to reason about each move: there is a clear old state and a clear new state.

The exit check is separate from an ordinary slide. `addPossibleExit` checks that the target belongs to the player, is lined up with its exit, and has a clear path out.

## Design patterns

- **Factory:** `BoardFactory` creates the default board.
- **Strategy:** `MoveChooser` describes how a move is selected. `RandomMoveChooser` is the computer's random strategy.
- **Repository:** `BoardRepository` describes saving and loading. `SqliteBoardRepository` does that work with SQLite.

## Database and tests

The database has a `games` table for board dimensions and save names, a `vehicles` table for vehicles, and an `exits` table for exits. A saved board is written as a group of related rows, then reconstructed when loaded.

JUnit tests check important business rules: invalid layouts, collisions, movement, exits, turn changes, level-file parsing, and saving/loading with SQLite. The tests cover these cases, but do not prove every possible board or move is correct.

## A simple live demonstration

Start the application and enter:

```text
start
moves
move H -1
```

The game starts with the human turn. `moves` lists legal options. `move H -1` slides H left by one cell; the computer then responds with a random legal move. To save the current board, enter `save demo`. To finish, enter `quit`.

To run the tests from PowerShell:

```powershell
cd D:\progtech\rushhour
mvn test
```

## Questions to be ready for

**Why is `move H 1` rejected at the start?**

Another vehicle is immediately to the right of H, so the path is blocked.

**Can a vehicle turn or pass through another vehicle?**

No. Its orientation never changes, and every cell along a slide must be empty.

**How does the computer choose a move?**

The board generates legal next states for the computer's turn. The random chooser selects one of them.

**Why use SQLite?**

It stores board saves in a relational database file on the same computer, without needing a separate database server.

**What does a unit test do here?**

It checks one expected behavior, such as rejecting an overlapping board or accepting a clear slide.

If you are asked about a detail you do not know, say so and trace the relevant class or test rather than guessing.
