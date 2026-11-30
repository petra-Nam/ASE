package com.github.ase.game;

import com.github.ase.BoardModel;
import com.github.ase.game.domain.*;
import com.github.ase.game.impl.checkers.CheckersStrategy;
import com.github.ase.game.impl.chess.ChessStrategy;
import com.github.ase.game.ports.GameStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * Implements BoardModel using the Strategy pattern.
 * ChessStrategy and CheckersStrategy are injected via setup(Game).
 * Adding a third game = adding a new GameStrategy. No changes here (OCP).
 */
public class GameBoardModel implements BoardModel {

    private Board        board;
    private GameStrategy strategy;
    private Color        currentColor;
    private Square       selected;        // currently selected square (highlighted)
    private List<Move>   legalCache;      // legal moves for selected piece
    private List<String> moveHistory;     // move IDs in play order
    private boolean      gameOver;
    private String       status;

    public GameBoardModel() {
        this.board       = new Board();
        this.moveHistory = new ArrayList<>();
        this.legalCache  = new ArrayList<>();
        this.status      = "";
    }

    // ── Factory Method: maps Game enum to strategy ────────────────────────────

    private GameStrategy createStrategy(Game game) {
        return switch (game) {
            case CHESS    -> new ChessStrategy();
            case CHECKERS -> new CheckersStrategy();
        };
    }

    // ── BoardModel contract ───────────────────────────────────────────────────

    @Override
    public void setup(Game game) {
        strategy     = createStrategy(game);
        board        = new Board();
        strategy.setup(board);
        currentColor = strategy.startingColor();
        selected     = null;
        legalCache   = new ArrayList<>();
        moveHistory  = new ArrayList<>();
        gameOver     = false;
        status       = strategy.playerName(currentColor) + " to move";
    }

    @Override
    public String pieceAt(int row, int col) {
        Piece p = board.get(new Square(row, col));
        return p == null ? null : p.code();
    }

    @Override
    public boolean isCellHighlighted(int row, int col) {
        if (selected != null && selected.row() == row && selected.col() == col) return true;
        Square sq = new Square(row, col);
        for (Move m : legalCache) if (m.to().equals(sq)) return true;
        return false;
    }

    @Override
    public void onCellClick(int row, int col) {
        if (gameOver || strategy == null) return;
        Square clicked = new Square(row, col);

        // If a piece is already selected, try to move to clicked square
        if (selected != null) {
            Move move = findMove(clicked);
            if (move != null) {
                applyAndRecord(move);
                selected   = null;
                legalCache = new ArrayList<>();
                return;
            }
        }

        // Select the piece on the clicked square if it belongs to current player
        Piece piece = board.get(clicked);
        if (piece != null && piece.color() == currentColor) {
            selected   = clicked;
            legalCache = strategy.legalMoves(clicked, board);
        } else {
            selected   = null;
            legalCache = new ArrayList<>();
        }
    }

    @Override
    public List<String> moves() {
        return List.copyOf(moveHistory);
    }

    @Override
    public void onSelectMove(String moveId) {
        // Replay from scratch to the selected move
        if (strategy == null) return;
        int idx = moveHistory.indexOf(moveId);
        if (idx < 0) return;

        // Rebuild board state up to and including idx
        board = new Board();
        strategy.setup(board);
        currentColor = strategy.startingColor();
        gameOver = false;

        // We need to store actual Move objects - rebuild from stored history
        // Since we only have IDs, replay using the stored full moves list
        for (int i = 0; i <= idx && i < fullMoves.size(); i++) {
            Move m = fullMoves.get(i);
            strategy.applyMove(m, board);
            if (strategy.isGameOver(board, currentColor)) {
                gameOver = true;
                status = strategy.playerName(currentColor) + " wins!";
            }
            currentColor = currentColor.opponent();
        }
        selected   = null;
        legalCache = new ArrayList<>();
    }

    @Override
    public String currentPlayer() {
        return strategy == null ? "" : strategy.playerName(currentColor);
    }

    @Override
    public String getStatus() { return status; }

    // ── Internal helpers ─────────────────────────────────────────────────────

    private final List<Move> fullMoves = new ArrayList<>();

    private Move findMove(Square to) {
        for (Move m : legalCache) if (m.to().equals(to)) return m;
        return null;
    }

    private void applyAndRecord(Move move) {
        strategy.applyMove(move, board);
        moveHistory.add(move.id());
        fullMoves.add(move);

        if (strategy.isGameOver(board, currentColor)) {
            gameOver = true;
            status   = strategy.winner(board, currentColor) + " wins!";
        } else {
            currentColor = currentColor.opponent();
            status = strategy.playerName(currentColor) + " to move";
        }
    }
}
