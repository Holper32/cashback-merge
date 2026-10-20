package academy.cashbackmerge.ui;

import academy.cashbackmerge.model.Board;
import academy.cashbackmerge.model.Tile;

public final class BoardPrinter {

    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";

    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String PURPLE = "\u001B[35m";
    private static final String CYAN = "\u001B[36m";
    private static final String WHITE = "\u001B[37m";
    private static final String GRAY = "\u001B[90m";

    private static final int TILE_2 = 2;
    private static final int TILE_4 = 4;
    private static final int TILE_8 = 8;
    private static final int TILE_16 = 16;
    private static final int TILE_32 = 32;

    private BoardPrinter() {}

    public static String printToString(Board board) {
        StringBuilder sb = new StringBuilder();
        String horizontalLine = "+------+------+------+------+\n";

        sb.append(horizontalLine);
        for (int r = 0; r < Board.SIZE; r++) {
            sb.append("|");
            for (int c = 0; c < Board.SIZE; c++) {
                Tile tile = board.getTile(r, c);
                String cell = (tile == null) ? "." : tile.toString();

                String paddedCell = String.format("%-4s", cell);

                if (tile == null) {
                    sb.append(" ").append(GRAY).append(paddedCell).append(RESET).append(" |");
                } else {
                    String color = getColorForTile(tile.value());
                    sb.append(" ")
                            .append(color)
                            .append(BOLD)
                            .append(paddedCell)
                            .append(RESET)
                            .append(" |");
                }
            }
            sb.append("\n").append(horizontalLine);
        }
        return sb.toString();
    }

    private static String getColorForTile(int value) {
        return switch (value) {
            case 1 -> WHITE;
            case TILE_2 -> CYAN;
            case TILE_4 -> GREEN;
            case TILE_8 -> YELLOW;
            case TILE_16 -> BLUE;
            case TILE_32 -> PURPLE;
            default -> RED;
        };
    }
}
