package com.github.ase.game.domain;

public enum Color {
    WHITE, BLACK, LIGHT, DARK;

    public boolean isWhiteSide() { return this == WHITE || this == LIGHT; }

    public Color opponent() {
        return switch (this) {
            case WHITE -> BLACK;
            case BLACK -> WHITE;
            case LIGHT -> DARK;
            case DARK  -> LIGHT;
        };
    }

    public String displayName() {
        return switch (this) {
            case WHITE -> "White";
            case BLACK -> "Black";
            case LIGHT -> "Light";
            case DARK  -> "Dark";
        };
    }
}
