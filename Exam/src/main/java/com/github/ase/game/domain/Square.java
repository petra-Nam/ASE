package com.github.ase.game.domain;

public final class Square {
    private final int row;
    private final int col;

    public Square(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int row() { return row; }
    public int col() { return col; }

    public boolean isValid() {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Square s)) return false;
        return row == s.row && col == s.col;
    }

    @Override
    public int hashCode() { return row * 8 + col; }

    @Override
    public String toString() {
        return (char)('a' + col) + String.valueOf(8 - row);
    }
}
