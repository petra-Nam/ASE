package com.github.ase.game.domain;

public final class Piece {
    private final Color color;
    private final String type; // e.g. "K","Q","R","B","N","P","M"

    public Piece(Color color, String type) {
        this.color = color;
        this.type  = type;
    }

    public Color color() { return color; }
    public String type() { return type; }

    public String code() {
        char c = switch (color) {
            case WHITE -> 'w';
            case BLACK -> 'b';
            case LIGHT -> 'l';
            case DARK  -> 'd';
        };
        return "" + c + type;
    }

    @Override
    public String toString() { return code(); }
}
