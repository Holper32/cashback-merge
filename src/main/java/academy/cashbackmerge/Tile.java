package academy.cashbackmerge;

public record Tile(int value) {
    public Tile {
        if (value <= 0) {
            throw new IllegalArgumentException("Значение должно быть только положительным");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Tile tile = (Tile) o;
        return value == tile.value;
    }

    @Override
    public String toString() {
        return value + "%";
    }
}
