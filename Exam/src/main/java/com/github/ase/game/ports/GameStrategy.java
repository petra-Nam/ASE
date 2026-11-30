package com.github.ase.game.ports;

import com.github.ase.game.domain.Board;
import com.github.ase.game.domain.Color;
import com.github.ase.game.domain.Move;
import com.github.ase.game.domain.Piece;
import com.github.ase.game.domain.Square;

import java.util.List;

/**
 * Strategy: each game (chess, checkers) defines its own setup and rules.
 * Adding a new game = adding a new GameStrategy. No existing code changes (OCP).
 */
public interface GameStrategy {
    /** Place all pieces on the board for this game. */
    void setup(Board board);

    /** All legal moves for the piece at the given square. */
    List<Move> legalMoves(Square from, Board board);

    /** Apply a move to the board (move piece, remove captured, promote if needed). */
    void applyMove(Move move, Board board);

    /** True if the game is over after the given move was applied. */
    boolean isGameOver(Board board, Color justMoved);

    /** Name of the winner, or empty string if game is not over. */
    String winner(Board board, Color justMoved);

    /** Starting color. */
    Color startingColor();

    /** Display name of the current player. */
    String playerName(Color color);
}
