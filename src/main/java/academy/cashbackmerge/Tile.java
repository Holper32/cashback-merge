package academy.cashbackmerge;

public record Tile(int value) {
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
