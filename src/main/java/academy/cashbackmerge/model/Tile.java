package academy.cashbackmerge.model;

public record Tile(int value) {
    public static final int MAX_VALUE = 32;

    public Tile {
        if (value <= 0) {
            throw new IllegalArgumentException("Значение должно быть только положительным");
        }
    }

    @Override
    public String toString() {
        return value + "%";
    }
}
