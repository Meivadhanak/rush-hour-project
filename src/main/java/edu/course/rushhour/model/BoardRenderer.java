package edu.course.rushhour.model;

/** Formats board states and vehicle information for the console interface. */
public final class BoardRenderer {
    /**
     * Creates a renderer.
     */
    public BoardRenderer() {
    }

    /**
     * Renders a board using row numbers and column letters.
     *
     * @param board state to render
     * @return human-readable board grid
     */
    public String render(Board board) {
        StringBuilder output = new StringBuilder();
        output.append("    ");
        for (int column = 0; column < board.columns(); column++) {
            output.append((char) ('a' + column)).append(' ');
        }
        output.append('\n');
        for (int row = 0; row < board.rows(); row++) {
            output.append(String.format("%2d  ", row + 1));
            for (int column = 0; column < board.columns(); column++) {
                output.append(cell(board, row, column)).append(' ');
            }
            output.append('\n');
        }
        return output.toString();
    }

    /**
     * Finds the vehicle occupying a coordinate, if any.
     *
     * @param board board to inspect
     * @param row cell row
     * @param column cell column
     * @return vehicle id or a dot for an empty cell
     */
    private String cell(Board board, int row, int column) {
        for (Vehicle vehicle : board.vehicles()) {
            int offset = vehicle.orientation() == Orientation.HORIZONTAL
                    ? column - vehicle.column() : row - vehicle.row();
            boolean sameLine = vehicle.orientation() == Orientation.HORIZONTAL
                    ? row == vehicle.row() : column == vehicle.column();
            if (sameLine && offset >= 0 && offset < vehicle.length()) {
                return vehicle.id();
            }
        }
        return ".";
    }
}
