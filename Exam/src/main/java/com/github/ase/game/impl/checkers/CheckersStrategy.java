package com.github.ase.game.impl.checkers;

import com.github.ase.game.domain.*;
import com.github.ase.game.ports.GameStrategy;

import java.util.ArrayList;
import java.util.List;

public class CheckersStrategy implements GameStrategy {

    @Override
    public void setup(Board board) {
        // Light occupies rows 5-7 (bottom), Dark rows 0-2 (top), dark squares only
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 8; c++)
                if ((r + c) % 2 == 1) board.put(new Square(r, c), new Piece(Color.DARK, "M"));

        for (int r = 5; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if ((r + c) % 2 == 1) board.put(new Square(r, c), new Piece(Color.LIGHT, "M"));
    }

    @Override
    public List<Move> legalMoves(Square from, Board board) {
        Piece piece = board.get(from);
        if (piece == null) return List.of();
        List<Move> moves = new ArrayList<>();
        boolean isKing = piece.type().equals("K");
        boolean isLight = piece.color() == Color.LIGHT;

        // Forward direction: light moves up (row-1), dark moves down (row+1)
        int[] forwardDirs = isLight ? new int[]{-1} : new int[]{1};
        int[] allDirs = {-1, 1};
        int[] rowDirs = isKing ? allDirs : forwardDirs;

        for (int dr : rowDirs) {
            for (int dc : new int[]{-1, 1}) {
                Square step = new Square(from.row() + dr, from.col() + dc);
                if (!step.isValid()) continue;
                Piece target = board.get(step);
                if (target == null) {
                    // normal move
                    moves.add(new Move(from, step));
                } else if (target.color() != piece.color()) {
                    // capture jump
                    Square land = new Square(from.row() + 2*dr, from.col() + 2*dc);
                    if (land.isValid() && board.isEmpty(land)) {
                        moves.add(new Move(from, land, step));
                    }
                }
            }
        }
        return moves;
    }

    @Override
    public void applyMove(Move move, Board board) {
        Piece piece = board.get(move.from());
        board.remove(move.from());
        if (move.isCapture()) board.remove(move.captured());

        // Promotion: man reaching last row becomes king
        boolean isLight = piece.color() == Color.LIGHT;
        boolean promoted = (isLight && move.to().row() == 0) ||
                           (!isLight && move.to().row() == 7);
        board.put(move.to(), promoted ? new Piece(piece.color(), "K") : piece);
    }

    @Override
    public boolean isGameOver(Board board, Color justMoved) {
        return board.count(justMoved.opponent()) == 0;
    }

    @Override
    public String winner(Board board, Color justMoved) {
        return justMoved.displayName();
    }

    @Override
    public Color startingColor() { return Color.LIGHT; }

    @Override
    public String playerName(Color color) { return color.displayName(); }
}
