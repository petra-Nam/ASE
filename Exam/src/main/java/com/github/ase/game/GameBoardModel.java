package com.github.ase.game;

import com.github.ase.BoardModel;
import com.github.ase.game.domain.*;
import com.github.ase.game.impl.checkers.CheckersStrategy;
import com.github.ase.game.impl.chess.ChessStrategy;
import com.github.ase.game.ports.GameStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * BoardModel implementation for Chess and Checkers.
 * Each game's rules live in a separate GameStrategy — swapping the strategy
 * switches the entire game without touching this class.
 */
public class GameBoardModel implements BoardModel {

    private Board        board;
    private GameStrategy strategy;
    private Color        currentColor;
    private Square       selected;
    private List<Move>   legalCache;
    private List<String> moveHistory;
    private List<Move>   fullMoves;
    private boolean      gameOver;
    private String       status;

    public GameBoardModel() {
        this.board       = new Board();
        this.moveHistory = new ArrayList<>();
        this.fullMoves   = new ArrayList<>();
        this.legalCache  = new ArrayList<>();
        this.status      = "";
    }

    private GameStrategy createStrategy(Game game) {
        return switch (game) {
            case CHESS    -> new ChessStrategy();
            case CHECKERS -> new CheckersStrategy();
        };
    }

    @Override
    public void setup(Game game) {
        strategy     = createStrategy(game);
        board        = new Board();
        strategy.setup(board);
        currentColor = strategy.startingColor();
        selected     = null;
        legalCache   = new ArrayList<>();
        moveHistory  = new ArrayList<>();
        fullMoves    = new ArrayList<>();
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

        if (selected != null) {
            Move move = findMove(clicked);
            if (move != null) {
                applyAndRecord(move);
                selected   = null;
                legalCache = new ArrayList<>();
                return;
            }
        }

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
        if (strategy == null) return;
        int idx = moveHistory.indexOf(moveId);
        if (idx < 0) return;

        // Replay from scratch to the chosen move, then truncate history so
        // any new move the user makes continues from this point cleanly.
        board = new Board();
        strategy.setup(board);
        currentColor = strategy.startingColor();
        gameOver     = false;

        List<Move> movesToReplay = new ArrayList<>(fullMoves.subList(0, idx + 1));
        for (Move m : movesToReplay) {
            strategy.applyMove(m, board);
            if (strategy.isGameOver(board, currentColor)) {
                gameOver = true;
                status   = strategy.winner(board, currentColor) + " wins!";
            }
            currentColor = currentColor.opponent();
        }

        // Truncate so playing a new move after replay doesn't corrupt history
        moveHistory = new ArrayList<>(moveHistory.subList(0, idx + 1));
        fullMoves   = movesToReplay;

        if (!gameOver) {
            status = buildStatus(currentColor);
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

    // ── Internal helpers ──────────────────────────────────────────────────────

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
            status = buildStatus(currentColor);
        }
    }

    /** Builds the status line for the given color's turn, including check detection for chess. */
    private String buildStatus(Color color) {
        String playerName = strategy.playerName(color);
        if (strategy instanceof ChessStrategy chess && chess.isInCheck(color, board)) {
            return playerName + " is in Check!";
        }
        return playerName + " to move";
    }
}

