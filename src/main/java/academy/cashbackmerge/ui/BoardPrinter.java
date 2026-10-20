package academy.cashbackmerge.ui;

import academy.cashbackmerge.model.Board;
import academy.cashbackmerge.model.Tile;

public final class BoardPrinter {
    private BoardPrinter() {}

    public static String printToString(Board board) {
        StringBuilder sb = new StringBuilder();
        sb.append("+------+------+------+------+\n");
        for (int r = 0; r < Board.SIZE; r++) {
            sb.append("|");
            for (int c = 0; c < Board.SIZE; c++) {
                Tile tile = board.getTile(r, c);
                String cell = (tile == null) ? "." : tile.toString();
                sb.append(String.format(" %-4s |", cell));
            }
            sb.append("\n");
            sb.append("+------+------+------+------+\n");
        }
        return sb.toString();
    }
}
