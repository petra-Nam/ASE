package com.github.ase.game.ports;

import com.github.ase.game.domain.Board;
import com.github.ase.game.domain.Move;
import com.github.ase.game.domain.Piece;
import com.github.ase.game.domain.Square;

import java.util.List;

/**
 * Strategy: each piece type knows its own legal moves.
 * Adding a new piece = adding a new MoveRule. No existing code changes.
 */
public interface MoveRule {
    /** Returns all squares this piece can legally move to from its current square. */
    List<Move> legalMoves(Square from, Piece piece, Board board);
}
