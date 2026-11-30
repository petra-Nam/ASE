package com.github.ase.game.domain;

import java.util.HashMap;
import java.util.Map;

public final class Board {
    private final Map<Square, Piece> pieces = new HashMap<>();

    public Piece get(Square sq)               { return pieces.get(sq); }
    public void  put(Square sq, Piece piece)  { pieces.put(sq, piece); }
    public void  remove(Square sq)            { pieces.remove(sq); }
    public boolean isEmpty(Square sq)         { return !pieces.containsKey(sq); }

    public Board copy() {
        Board b = new Board();
        b.pieces.putAll(this.pieces);
        return b;
    }

    /** Count pieces of a given color. */
    public int count(Color color) {
        int n = 0;
        for (Piece p : pieces.values()) if (p.color() == color) n++;
        return n;
    }
}
