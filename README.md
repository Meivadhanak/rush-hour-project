# Two-player Rush Hour

A Java 21 Maven console application for editing and playing a two-player Rush Hour game. The human controls target `H`; the machine controls target `M`. Both players may slide any vehicle, and the machine selects uniformly from the distinct board states reachable in one move.

## Requirements and run

- JDK 21 or newer
- Maven 3.9 or newer

```powershell
mvn test
mvn package
java -cp "target\classes;target\dependency\*" edu.course.rushhour.Main
```

Maven's normal package does not copy runtime dependencies. To run from the command line after packaging, either launch `edu.course.rushhour.Main` from VS Code with the Maven classpath, or build a dependency classpath with:

```powershell
mvn dependency:copy-dependencies
java -cp "target\classes;target\dependency\*" edu.course.rushhour.Main
```

The SQLite database is created locally as `rushhour.db` in the current directory and is excluded from Git.

## Console commands

- `board`, `vehicles`, and `moves` inspect the current board.
- Before starting, `move <id> <signed-cells>` edits a vehicle. Positive values slide right/down; negative values slide left/up.
- `start` begins a new game; the human always moves first. During play, `move <id> <signed-cells>` makes a legal slide and the machine immediately replies.
- `exit <id>` sends the active player's aligned target out of its assigned, unobstructed edge. Exiting ends the game.
- `save <name>` stores a snapshot; `load <name>` loads the newest snapshot with that name and returns to edit mode.
- `level <path>` loads an external level file. The default level is used when no path is supplied at startup.
- `help` lists commands; `quit` exits.

The board is immutable between actions. A regular slide may cover any positive number of contiguous empty cells but stays inside the grid. An exit is a separate winning action; the assigned target must be aligned with its exit and its lane must be clear. Targets can be moved by either player but only their owner can exit them.

## Text level format

Coordinates in level files are zero-based. Blank lines and lines beginning with `#` are ignored. The supplied [example-level.txt](./example-level.txt) shows the complete syntax:

```text
rows=6
columns=12
exit=HUMAN,2,11,RIGHT
exit=MACHINE,4,0,LEFT
vehicle=H,2,1,2,HORIZONTAL,HUMAN
vehicle=M,4,9,2,HORIZONTAL,MACHINE
vehicle=A,0,3,3,VERTICAL,NEUTRAL
```

Each board needs positive dimensions, exactly one exit and target for each player, and uniquely identified non-overlapping vehicles. A vehicle record is `id,row,column,length,orientation,owner`; use `NEUTRAL` for an obstacle.

## Design and testing

- **Factory:** `BoardFactory` creates the built-in board; `LevelLoader` creates boards from files.
- **Strategy:** `MoveChooser` allows move-selection algorithms to be swapped; `RandomMoveChooser` implements the machine opponent.
- **Repository:** `BoardRepository` separates persistence from the game model; `SqliteBoardRepository` stores snapshots in related `games`, `vehicles`, and `exits` tables.
- Board/game logic is separated from rendering, input, and persistence. Game activity is logged through `java.util.logging`.
- `mvn test` covers board validation, collision-free multi-cell movement, exit ownership and win states, turn progression, random legal moves, level parsing, and SQLite round-trips.

Every production method has JavaDoc developer documentation.
