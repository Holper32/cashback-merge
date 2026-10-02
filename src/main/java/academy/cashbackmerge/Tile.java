package academy.cashbackmerge;

import java.util.Objects;

public class Tile {
    private final int value;
    public Tile(int value){
        if(value<0){
            throw new IllegalArgumentException("Значение должно быть только положительным");
        }
        this.value=value;
    }

    public int getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Tile tile = (Tile) o;
        return value == tile.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value + "%";
    }
}
