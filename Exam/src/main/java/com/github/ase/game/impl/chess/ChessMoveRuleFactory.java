package com.github.ase.game.impl.chess;

import com.github.ase.game.domain.*;
import com.github.ase.game.ports.MoveRule;

import java.util.ArrayList;
import java.util.List;

/** Sliding piece helper: rook-style (orthogonal) and bishop-style (diagonal). */
class SlidingRule {
    static List<Move> slide(Square from, Piece piece, Board board, int[][] dirs) {
        List<Move> moves = new ArrayList<>();
        for (int[] d : dirs) {
            int r = from.row() + d[0];
            int c = from.col() + d[1];
            while (true) {
                Square sq = new Square(r, c);
                if (!sq.isValid()) break;
                Piece target = board.get(sq);
                if (target == null) {
                    moves.add(new Move(from, sq));
                } else {
                    if (target.color() != piece.color()) moves.add(new Move(from, sq));
                    break;
                }
                r += d[0]; c += d[1];
            }
        }
        return moves;
    }
}

class KingRule implements MoveRule {
    private static final int[][] DIRS = {{-1,-1},{-1,0},{-1,1},{0,-1},{0,1},{1,-1},{1,0},{1,1}};
    @Override
    public List<Move> legalMoves(Square from, Piece piece, Board board) {
        List<Move> moves = new ArrayList<>();
        for (int[] d : DIRS) {
            Square sq = new Square(from.row()+d[0], from.col()+d[1]);
            if (!sq.isValid()) continue;
            Piece t = board.get(sq);
            if (t == null || t.color() != piece.color()) moves.add(new Move(from, sq));
        }
        return moves;
    }
}

class QueenRule implements MoveRule {
    private static final int[][] DIRS = {{-1,-1},{-1,0},{-1,1},{0,-1},{0,1},{1,-1},{1,0},{1,1}};
    @Override
    public List<Move> legalMoves(Square from, Piece piece, Board board) {
        return SlidingRule.slide(from, piece, board, DIRS);
    }
}

class RookRule implements MoveRule {
    private static final int[][] DIRS = {{-1,0},{1,0},{0,-1},{0,1}};
    @Override
    public List<Move> legalMoves(Square from, Piece piece, Board board) {
        return SlidingRule.slide(from, piece, board, DIRS);
    }
}

class BishopRule implements MoveRule {
    private static final int[][] DIRS = {{-1,-1},{-1,1},{1,-1},{1,1}};
    @Override
    public List<Move> legalMoves(Square from, Piece piece, Board board) {
        return SlidingRule.slide(from, piece, board, DIRS);
    }
}

class KnightRule implements MoveRule {
    private static final int[][] JUMPS = {{-2,-1},{-2,1},{-1,-2},{-1,2},{1,-2},{1,2},{2,-1},{2,1}};
    @Override
    public List<Move> legalMoves(Square from, Piece piece, Board board) {
        List<Move> moves = new ArrayList<>();
        for (int[] j : JUMPS) {
            Square sq = new Square(from.row()+j[0], from.col()+j[1]);
            if (!sq.isValid()) continue;
            Piece t = board.get(sq);
            if (t == null || t.color() != piece.color()) moves.add(new Move(from, sq));
        }
        return moves;
    }
}

class PawnRule implements MoveRule {
    @Override
    public List<Move> legalMoves(Square from, Piece piece, Board board) {
        List<Move> moves = new ArrayList<>();
        boolean white = piece.color() == Color.WHITE;
        int dir  = white ? -1 : 1;
        int start = white ? 6 : 1;

        // one step forward
        Square one = new Square(from.row()+dir, from.col());
        if (one.isValid() && board.isEmpty(one)) {
            moves.add(new Move(from, one));
            // two steps from starting row
            if (from.row() == start) {
                Square two = new Square(from.row()+2*dir, from.col());
                if (board.isEmpty(two)) moves.add(new Move(from, two));
            }
        }
        // captures
        for (int dc : new int[]{-1, 1}) {
            Square cap = new Square(from.row()+dir, from.col()+dc);
            if (!cap.isValid()) continue;
            Piece t = board.get(cap);
            if (t != null && t.color() != piece.color()) moves.add(new Move(from, cap));
        }
        return moves;
    }
}

/** Factory Method: maps type string to MoveRule instance. */
public class ChessMoveRuleFactory {
    public static MoveRule forType(String type) {
        return switch (type) {
            case "K" -> new KingRule();
            case "Q" -> new QueenRule();
            case "R" -> new RookRule();
            case "B" -> new BishopRule();
            case "N" -> new KnightRule();
            case "P" -> new PawnRule();
            default  -> throw new IllegalArgumentException("Unknown chess piece: " + type);
        };
    }
}
