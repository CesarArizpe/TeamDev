package includes.chessPieces;

import java.io.FileNotFoundException;
import includes.chessBoard.ChessBoard;
import includes.chessBoard.GridSpace;

/** Black king movement for the free-placement tester. The normal game uses ChessBoard's legal-move engine. */
public class BlackKing extends King {
    public BlackKing() throws FileNotFoundException {
        super();
        setFinalSpritePath("\\b_King.png");
        loadImageView(getFinalSpritePath());
    }

    @Override
    public boolean isValidMove(ChessBoard chessBoard, GridSpace currentSpace) {
        return currentSpace.getCurrentPiece() == null || isWhitePiece(currentSpace);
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
        if (chessBoard.isRulesEnabled() && chessBoard.isKingInCheck(false))
            System.out.println("BLACK KING IN CHECK");
    }

    public void detectCheckMate(ChessBoard chessBoard) {
        if (chessBoard.isRulesEnabled() && chessBoard.isCheckmate(false))
            System.out.println("BLACK KING CHECKMATE");
    }
}
