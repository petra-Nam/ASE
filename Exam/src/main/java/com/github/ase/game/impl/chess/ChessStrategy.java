package com.github.ase.game.impl.chess;

import com.github.ase.game.domain.*;
import com.github.ase.game.ports.GameStrategy;
import com.github.ase.game.ports.MoveRule;

import java.util.ArrayList;
import java.util.List;

public class ChessStrategy implements GameStrategy {

    @Override
    public void setup(Board board) {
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
    }

    @Override
    public boolean isGameOver(Board board, Color justMoved) {
        Color opponent = justMoved.opponent();
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++) {
                Piece p = board.get(new Square(r, c));
                if (p != null && p.color() == opponent && p.type().equals("K")) return false;
            }
        return true;
    }

    /** Returns true if the given color's king is currently attacked by any opponent piece. */
    public boolean isInCheck(Color color, Board board) {
        Square kingSquare = findKing(color, board);
        if (kingSquare == null) return false;
        Color opponent = color.opponent();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = board.get(new Square(r, c));
                if (p == null || p.color() != opponent) continue;
                MoveRule rule = ChessMoveRuleFactory.forType(p.type());
                List<Move> attacks = rule.legalMoves(new Square(r, c), p, board);
                for (Move m : attacks) {
                    if (m.to().equals(kingSquare)) return true;
                }
            }
        }
        return false;
    }

    private Square findKing(Color color, Board board) {
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++) {
                Piece p = board.get(new Square(r, c));
                if (p != null && p.color() == color && p.type().equals("K"))
                    return new Square(r, c);
            }
        return null;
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

