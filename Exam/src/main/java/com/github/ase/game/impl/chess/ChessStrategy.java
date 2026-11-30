package com.github.ase.game.impl.chess;

import com.github.ase.game.domain.*;
import com.github.ase.game.ports.GameStrategy;
import com.github.ase.game.ports.MoveRule;

import java.util.ArrayList;
import java.util.List;

public class ChessStrategy implements GameStrategy {

    @Override
    public void setup(Board board) {
        // Black back rank (row 0)
        String[] backRank = {"R","N","B","Q","K","B","N","R"};
        for (int c = 0; c < 8; c++) {
            board.put(new Square(0, c), new Piece(Color.BLACK, backRank[c]));
            board.put(new Square(1, c), new Piece(Color.BLACK, "P"));
            board.put(new Square(6, c), new Piece(Color.WHITE, "P"));
            board.put(new Square(7, c), new Piece(Color.WHITE, backRank[c]));
        }
    }

    @Override
    public List<Move> legalMoves(Square from, Board board) {
        Piece piece = board.get(from);
        if (piece == null) return List.of();
        MoveRule rule = ChessMoveRuleFactory.forType(piece.type());
        return rule.legalMoves(from, piece, board);
    }

    @Override
    public void applyMove(Move move, Board board) {
        Piece piece = board.get(move.from());
        board.remove(move.from());
        board.put(move.to(), piece);
        // no pawn promotion per exam rules
    }

    @Override
    public boolean isGameOver(Board board, Color justMoved) {
        // Game over when the opponent's king is gone (was just captured)
        Color opponent = justMoved.opponent();
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++) {
                Piece p = board.get(new Square(r, c));
                if (p != null && p.color() == opponent && p.type().equals("K")) return false;
            }
        return true;
    }

    @Override
    public String winner(Board board, Color justMoved) {
        return justMoved.displayName();
    }

    @Override
    public Color startingColor() { return Color.WHITE; }

    @Override
    public String playerName(Color color) { return color.displayName(); }
}
