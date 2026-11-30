package com.github.ase.game;

import com.github.ase.game.domain.*;
import com.github.ase.game.impl.checkers.CheckersStrategy;
import com.github.ase.game.ports.GameStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CheckersStrategy — unit tests")
class CheckersStrategyTest {

    private GameStrategy strategy;
    private Board board;

    @BeforeEach
    void setUp() {
        strategy = new CheckersStrategy();
        board    = new Board();
    }

    // ── Setup ─────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Board setup")
    class Setup {

        @BeforeEach
        void setupBoard() { strategy.setup(board); }

        @Test
        @DisplayName("Light has 12 pieces after setup")
        void lightHas12Pieces() {
            assertEquals(12, board.count(Color.LIGHT));
        }

        @Test
        @DisplayName("Dark has 12 pieces after setup")
        void darkHas12Pieces() {
            assertEquals(12, board.count(Color.DARK));
        }

        @Test
        @DisplayName("Pieces only on dark squares")
        void pieces_onlyOnDarkSquares() {
            for (int r = 0; r < 8; r++)
                for (int c = 0; c < 8; c++) {
                    Piece p = board.get(new Square(r, c));
                    if (p != null) assertEquals(1, (r + c) % 2,
                        "Piece on light square at (" + r + "," + c + ")");
                }
        }

        @Test
        @DisplayName("Light pieces only in rows 5-7")
        void lightPieces_inRows5to7() {
            for (int r = 0; r < 5; r++)
                for (int c = 0; c < 8; c++) {
                    Piece p = board.get(new Square(r, c));
                    if (p != null) assertNotEquals(Color.LIGHT, p.color(),
                        "Light piece found above row 5 at (" + r + "," + c + ")");
                }
        }

        @Test
        @DisplayName("Dark pieces only in rows 0-2")
        void darkPieces_inRows0to2() {
            for (int r = 3; r < 8; r++)
                for (int c = 0; c < 8; c++) {
                    Piece p = board.get(new Square(r, c));
                    if (p != null) assertNotEquals(Color.DARK, p.color(),
                        "Dark piece found below row 2 at (" + r + "," + c + ")");
                }
        }

        @Test
        @DisplayName("Starting color is Light")
        void startingColor_isLight() {
            assertEquals(Color.LIGHT, strategy.startingColor());
        }

        @Test
        @DisplayName("Player name for Light is Light")
        void playerName_light() {
            assertEquals("Light", strategy.playerName(Color.LIGHT));
        }

        @Test
        @DisplayName("Player name for Dark is Dark")
        void playerName_dark() {
            assertEquals("Dark", strategy.playerName(Color.DARK));
        }
    }

    // ── Man legal moves ───────────────────────────────────────────────────────

    @Nested
    @DisplayName("Man — legal moves")
    class ManLegalMoves {

        @Test
        @DisplayName("Light man on empty board moves forward-left and forward-right")
        void lightMan_emptyBoard_twoForwardMoves() {
            board.put(new Square(4, 3), new Piece(Color.LIGHT, "M"));
            List<Move> moves = strategy.legalMoves(new Square(4, 3), board);
            assertEquals(2, moves.size());
            assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Square(3, 2))));
            assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Square(3, 4))));
        }

        @Test
        @DisplayName("Dark man on empty board moves forward-down")
        void darkMan_emptyBoard_twoForwardMoves() {
            board.put(new Square(3, 2), new Piece(Color.DARK, "M"));
            List<Move> moves = strategy.legalMoves(new Square(3, 2), board);
            assertEquals(2, moves.size());
            assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Square(4, 1))));
            assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Square(4, 3))));
        }

        @Test
        @DisplayName("Man at board edge has only one forward move")
        void man_atEdge_oneForwardMove() {
            board.put(new Square(4, 0), new Piece(Color.LIGHT, "M"));
            List<Move> moves = strategy.legalMoves(new Square(4, 0), board);
            assertEquals(1, moves.size());
            assertEquals(new Square(3, 1), moves.get(0).to());
        }

        @Test
        @DisplayName("Man blocked by friendly piece has no move on that side")
        void man_blockedByFriendly_oneLessMove() {
            board.put(new Square(4, 3), new Piece(Color.LIGHT, "M"));
            board.put(new Square(3, 4), new Piece(Color.LIGHT, "M")); // blocks right
            List<Move> moves = strategy.legalMoves(new Square(4, 3), board);
            assertTrue(moves.stream().noneMatch(m -> m.to().equals(new Square(3, 4))));
        }

        @Test
        @DisplayName("Empty square returns no moves")
        void emptySquare_noMoves() {
            List<Move> moves = strategy.legalMoves(new Square(4, 4), board);
            assertTrue(moves.isEmpty());
        }
    }

    // ── Capture logic ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Captures")
    class Captures {

        @Test
        @DisplayName("Light man captures Dark man forward diagonally")
        void lightMan_capturesDarkMan() {
            // Light at (4,3), Dark at (3,4) — landing at (2,5) must be empty
            board.put(new Square(4, 3), new Piece(Color.LIGHT, "M"));
            board.put(new Square(3, 4), new Piece(Color.DARK,  "M"));
            List<Move> moves = strategy.legalMoves(new Square(4, 3), board);
            assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Square(2, 5)) && m.isCapture()));
        }

        @Test
        @DisplayName("Capture removes the jumped piece")
        void capture_removesCapturedPiece() {
            board.put(new Square(4, 3), new Piece(Color.LIGHT, "M"));
            board.put(new Square(3, 4), new Piece(Color.DARK,  "M"));
            List<Move> moves = strategy.legalMoves(new Square(4, 3), board);
            Move jump = moves.stream().filter(Move::isCapture).findFirst().orElseThrow();
            strategy.applyMove(jump, board);
            assertNull(board.get(new Square(3, 4))); // captured piece gone
        }

        @Test
        @DisplayName("Jump is blocked when landing square is occupied")
        void jump_blockedWhenLandingOccupied() {
            board.put(new Square(4, 3), new Piece(Color.LIGHT, "M"));
            board.put(new Square(3, 4), new Piece(Color.DARK,  "M"));
            board.put(new Square(2, 5), new Piece(Color.DARK,  "M")); // blocks landing
            List<Move> moves = strategy.legalMoves(new Square(4, 3), board);
            assertFalse(moves.stream().anyMatch(m -> m.to().equals(new Square(2, 5))));
        }

        @Test
        @DisplayName("Man cannot capture backward")
        void man_cannotCaptureBackward() {
            board.put(new Square(4, 3), new Piece(Color.LIGHT, "M"));
            board.put(new Square(5, 4), new Piece(Color.DARK,  "M")); // behind light
            List<Move> moves = strategy.legalMoves(new Square(4, 3), board);
            assertFalse(moves.stream().anyMatch(m -> m.to().equals(new Square(6, 5))));
        }
    }

    // ── Promotion ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Promotion")
    class Promotion {

        @Test
        @DisplayName("Light man promoted to King when reaching row 0")
        void lightMan_promotedToKing_atRow0() {
            board.put(new Square(1, 2), new Piece(Color.LIGHT, "M"));
            List<Move> moves = strategy.legalMoves(new Square(1, 2), board);
            Move toRow0 = moves.stream().filter(m -> m.to().row() == 0).findFirst().orElseThrow();
            strategy.applyMove(toRow0, board);
            Piece promoted = board.get(toRow0.to());
            assertNotNull(promoted);
            assertEquals("K", promoted.type());
            assertEquals(Color.LIGHT, promoted.color());
        }

        @Test
        @DisplayName("Dark man promoted to King when reaching row 7")
        void darkMan_promotedToKing_atRow7() {
            board.put(new Square(6, 1), new Piece(Color.DARK, "M"));
            List<Move> moves = strategy.legalMoves(new Square(6, 1), board);
            Move toRow7 = moves.stream().filter(m -> m.to().row() == 7).findFirst().orElseThrow();
            strategy.applyMove(toRow7, board);
            Piece promoted = board.get(toRow7.to());
            assertNotNull(promoted);
            assertEquals("K", promoted.type());
            assertEquals(Color.DARK, promoted.color());
        }

        @Test
        @DisplayName("Man NOT at promotion row stays a Man")
        void man_notAtPromotionRow_staysMan() {
            board.put(new Square(4, 3), new Piece(Color.LIGHT, "M"));
            List<Move> moves = strategy.legalMoves(new Square(4, 3), board);
            Move step = moves.get(0);
            strategy.applyMove(step, board);
            assertEquals("M", board.get(step.to()).type());
        }
    }

    // ── King movement ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("King — legal moves")
    class KingMovement {

        @Test
        @DisplayName("King in center can move in all 4 diagonal directions")
        void king_center_allFourDirections() {
            board.put(new Square(4, 4), new Piece(Color.LIGHT, "K"));
            List<Move> moves = strategy.legalMoves(new Square(4, 4), board);
            assertEquals(4, moves.size());
            assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Square(3, 3))));
            assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Square(3, 5))));
            assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Square(5, 3))));
            assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Square(5, 5))));
        }

        @Test
        @DisplayName("King can capture backward")
        void king_capturesBackward() {
            board.put(new Square(4, 4), new Piece(Color.LIGHT, "K"));
            board.put(new Square(5, 5), new Piece(Color.DARK,  "M")); // behind king
            List<Move> moves = strategy.legalMoves(new Square(4, 4), board);
            assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Square(6, 6)) && m.isCapture()));
        }

        @Test
        @DisplayName("Man does NOT move backward (not a king)")
        void man_doesNotMoveBackward() {
            board.put(new Square(4, 4), new Piece(Color.LIGHT, "M"));
            List<Move> moves = strategy.legalMoves(new Square(4, 4), board);
            assertFalse(moves.stream().anyMatch(m -> m.to().row() > 4));
        }
    }

    // ── Game over ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Game over condition")
    class GameOverCondition {

        @Test
        @DisplayName("Game not over when both sides have pieces")
        void gameNotOver_bothHavePieces() {
            board.put(new Square(4, 3), new Piece(Color.LIGHT, "M"));
            board.put(new Square(3, 4), new Piece(Color.DARK,  "M"));
            assertFalse(strategy.isGameOver(board, Color.LIGHT));
        }

        @Test
        @DisplayName("Game over when Dark has no pieces left")
        void gameOver_darkHasNoPieces() {
            board.put(new Square(4, 3), new Piece(Color.LIGHT, "M")); // only light remains
            assertTrue(strategy.isGameOver(board, Color.LIGHT));
        }

        @Test
        @DisplayName("Game over when Light has no pieces left")
        void gameOver_lightHasNoPieces() {
            board.put(new Square(3, 4), new Piece(Color.DARK, "M")); // only dark remains
            assertTrue(strategy.isGameOver(board, Color.DARK));
        }

        @Test
        @DisplayName("Winner is the player who just moved")
        void winner_isJustMoved() {
            board.put(new Square(4, 3), new Piece(Color.LIGHT, "M"));
            assertEquals("Light", strategy.winner(board, Color.LIGHT));
        }
    }
}
