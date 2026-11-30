package com.github.ase.game.domain;

public final class Move {
    private final Square from;
    private final Square to;
    private final Square captured; // null if no capture

    public Move(Square from, Square to) {
        this(from, to, null);
    }

    public Move(Square from, Square to, Square captured) {
        this.from     = from;
        this.to       = to;
        this.captured = captured;
    }

    public Square from()     { return from; }
    public Square to()       { return to; }
    public Square captured() { return captured; }
    public boolean isCapture() { return captured != null; }

    /** Opaque string ID used by the UI move list. */
    public String id() {
        String base = from + "-" + to;
        return captured != null ? base + "x" + captured : base;
    }

    @Override
    public String toString() { return id(); }
}
