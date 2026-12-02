package includes.chessPieces;

import java.io.FileNotFoundException;
import includes.chessBoard.ChessBoard;
import includes.chessBoard.GridSpace;

/** White king movement for the free-placement tester. The normal game uses ChessBoard's legal-move engine. */
public class WhiteKing extends King {
    public WhiteKing() throws FileNotFoundException {
        super();
        setFinalSpritePath("\\w_King.png");
        loadImageView(getFinalSpritePath());
    }

    @Override
    public boolean isValidMove(ChessBoard chessBoard, GridSpace currentSpace) {
        return currentSpace.getCurrentPiece() == null || isBlackPiece(currentSpace);
    }

    @Override
    public GridSpace[] getAvailableMoves(ChessBoard chessBoard) {
        GridSpace[] moves = new GridSpace[8];
        int count = 0;
        int x = getGridX(), y = getGridY();
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;
                int nx = x + dx, ny = y + dy;
                if (nx < 0 || nx >= 8 || ny < 0 || ny >= 8) continue;
                GridSpace target = chessBoard.getBoard()[ny][nx];
                if (isValidMove(chessBoard, target)) moves[count++] = target;
            }
        }
        return moves;
    }

    public void detectCheck(ChessBoard chessBoard) {
        if (chessBoard.isRulesEnabled() && chessBoard.isKingInCheck(true))
            System.out.println("WHITE KING IN CHECK");
    }

    public void detectCheckMate(ChessBoard chessBoard) {
        if (chessBoard.isRulesEnabled() && chessBoard.isCheckmate(true))
            System.out.println("WHITE KING CHECKMATE");
    }
}
