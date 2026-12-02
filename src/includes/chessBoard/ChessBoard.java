package includes.chessBoard;

import includes.chessPieces.BlackPawn;
import includes.chessPieces.Pawn;
import includes.chessPieces.WhitePawn;
import includes.chessPieces.WhiteRook;
import includes.chessPieces.WhiteQueen;
import includes.chessPieces.WhiteKing;
import includes.chessPieces.BlackKing;
import includes.chessPieces.Piece;
import includes.chessPieces.WhiteBishop;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import java.util.LinkedList;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class ChessBoard {
    private GridSpace [][] board;
    private Piece activePiece;
    private Piece pieceToReplace;
    private boolean turnWhite;
    private boolean turnBased;
    private boolean promotionWhite;
    private boolean promotionBlack;

    private WhiteKing whiteKing;
    private BlackKing blackKing;

    private LinkedList<Piece> allPieces;

    // Rules are enabled only for the normal chess application. The tester keeps free placement.
    private boolean rulesEnabled = false;
    private boolean gameOver = false;
    private String statusMessage = "White to move";
    private boolean whiteKingSide = true, whiteQueenSide = true;
    private boolean blackKingSide = true, blackQueenSide = true;
    private int enPassantX = -1, enPassantY = -1;
    private int halfMoveClock = 0;
    private int fullMoveNumber = 1;
    private final Map<String, Integer> repetitions = new HashMap<>();
    private Consumer<String> statusListener = null;

    public ChessBoard(int originalXPos, int ypos){
        this.board = new GridSpace[8][8];
        this.turnWhite = true;
        this.turnBased = true;
        this.promotionWhite = false;
        this.promotionBlack = false;

        this.whiteKing = null;
        this.blackKing = null;

        this.allPieces = new LinkedList<Piece>();

        boolean whiteSpace = true;
        int xpos = originalXPos;
        for(int i = 0; i < 8; i++){
            for(int j = 0; j < 8; j++){
                this.board[i][j] = new GridSpace(xpos, ypos, 
                    whiteSpace == true ? Color.rgb(180, 180, 180) : Color.rgb(70, 70, 70)
                    , j, i);
                xpos += 64;
                whiteSpace = !whiteSpace;
            }
            whiteSpace = !whiteSpace;
            ypos += 64;
            xpos = originalXPos;
        }
        this.activePiece = null;
        this.pieceToReplace = null;
    }

    public GridSpace[][] getBoard() { return this.board; }
    public Piece getActivePiece() { return this.activePiece; }
    public Piece getPieceToReplace() { return this.pieceToReplace; }
    public boolean isTurnWhite() { return this.turnWhite; }
    public boolean isTurnBased() { return this.turnBased; }
    public boolean getIsPromotionWhite() { return this.promotionWhite; }
    public boolean getIsPromotionBlack() { return this.promotionBlack; }

    public Piece getWhiteKing() { return this.whiteKing; }
    public Piece getBlackKing() { return this.blackKing; }
    public LinkedList<Piece> getAllPieces() { return this.allPieces; }

    
    public void setActivePiece(Piece piece) { this.activePiece = piece;}
    public void resetPieceToReplace() { this.activePiece = null; this.pieceToReplace = null;}
    public void toggleTurnWhite() {
        this.turnWhite = !this.turnWhite;
        if (rulesEnabled && !promotionWhite && !promotionBlack) updateGameStatus(true);
    }
    public boolean isRulesEnabled() { return rulesEnabled; }
    public boolean isGameOver() { return gameOver; }
    public String getStatusMessage() { return statusMessage; }
    public void setStatusListener(Consumer<String> listener) { statusListener = listener; if (listener != null) listener.accept(statusMessage); }
    public void refreshStatus() { if (rulesEnabled) updateGameStatus(true); }
    public boolean canClaimDraw() {
        if (!rulesEnabled || gameOver) return false;
        return halfMoveClock >= 100 || repetitions.getOrDefault(positionKey(), 0) >= 3;
    }
    public void claimDraw() {
        if (!canClaimDraw()) return;
        gameOver = true;
        statusMessage = halfMoveClock >= 100 ? "Draw claimed — fifty-move rule." : "Draw claimed — threefold repetition.";
        notifyStatus();
    }

    public void startRulesGame() {
        rulesEnabled = true;
        gameOver = false;
        turnWhite = true;
        whiteKingSide = whiteQueenSide = blackKingSide = blackQueenSide = true;
        enPassantX = enPassantY = -1;
        halfMoveClock = 0;
        fullMoveNumber = 1;
        repetitions.clear();
        statusMessage = "White to move";
        recordPosition();
        updateGameStatus(false);
    }

    public GridSpace[] getAvailableMoves(Piece piece) {
        if (!rulesEnabled) return piece.getAvailableMoves(this);
        if (piece == null || gameOver || isWhitePiece(piece) != turnWhite) return new GridSpace[64];
        List<GridSpace> legal = legalMoves(piece);
        GridSpace[] result = new GridSpace[64];
        for (int i = 0; i < legal.size(); i++) result[i] = legal.get(i);
        return result;
    }

    public boolean canMove(Piece piece, GridSpace target) {
        if (piece == null || target == null) return false;
        for (GridSpace space : getAvailableMoves(piece)) if (space == target) return true;
        return false;
    }

    public boolean isKingInCheck(boolean white) {
        int kx = -1, ky = -1;
        for (int y = 0; y < 8; y++) for (int x = 0; x < 8; x++) {
            Piece p = board[y][x].getCurrentPiece();
            if (p != null && isKing(p) && isWhitePiece(p) == white) { kx=x; ky=y; }
        }
        return kx >= 0 && isSquareAttacked(kx, ky, !white);
    }

    public boolean isCheckmate(boolean white) {
        if (!isKingInCheck(white)) return false;
        for (Piece p : allPieces) if (isWhitePiece(p) == white && !legalMoves(p).isEmpty()) return false;
        return true;
    }

    public boolean isStalemate(boolean white) {
        if (isKingInCheck(white)) return false;
        for (Piece p : allPieces) if (isWhitePiece(p) == white && !legalMoves(p).isEmpty()) return false;
        return true;
    }

    private static boolean isWhitePiece(Piece p) { return p.getFinalSpritePath().contains("w_"); }
    private static boolean isKing(Piece p) { return p.getFinalSpritePath().contains("King"); }
    private static boolean isPawn(Piece p) { return p.getFinalSpritePath().contains("Pawn"); }
    private static boolean isRook(Piece p) { return p.getFinalSpritePath().contains("Rook"); }
    private static boolean isKnight(Piece p) { return p.getFinalSpritePath().contains("Knight"); }
    private static boolean isBishop(Piece p) { return p.getFinalSpritePath().contains("Bishop"); }
    private static boolean isQueen(Piece p) { return p.getFinalSpritePath().contains("Queen"); }

    private List<GridSpace> legalMoves(Piece piece) {
        List<GridSpace> result = new ArrayList<>();
        if (piece == null || piece.getGridSpace() == null) return result;
        boolean white = isWhitePiece(piece);
        int x = piece.getGridX(), y = piece.getGridY();
        for (int ty = 0; ty < 8; ty++) for (int tx = 0; tx < 8; tx++) {
            if (tx == x && ty == y) continue;
            if (pseudoMove(piece, x, y, tx, ty) && leavesKingSafe(piece, x, y, tx, ty))
                result.add(board[ty][tx]);
        }
        // Castling is handled separately because its king path squares must also be safe.
        if (isKing(piece) && !isKingInCheck(white)) {
            int homeY = white ? 7 : 0;
            if (x == 4 && y == homeY) {
                boolean kingSide = white ? whiteKingSide : blackKingSide;
                boolean queenSide = white ? whiteQueenSide : blackQueenSide;
                if (kingSide && clearPathForCastle(white, true) &&
                    !isSquareAttacked(5, homeY, !white) && !isSquareAttacked(6, homeY, !white)) result.add(board[homeY][6]);
                if (queenSide && clearPathForCastle(white, false) &&
                    !isSquareAttacked(3, homeY, !white) && !isSquareAttacked(2, homeY, !white)) result.add(board[homeY][2]);
            }
        }
        return result;
    }

    private boolean pseudoMove(Piece piece, int x, int y, int tx, int ty) {
        Piece target = board[ty][tx].getCurrentPiece();
        boolean white = isWhitePiece(piece);
        if (target != null && isWhitePiece(target) == white) return false;
        if (target != null && isKing(target)) return false; // Kings are checked, never captured.
        int dx = tx - x, dy = ty - y;
        if (isPawn(piece)) {
            int dir = white ? -1 : 1;
            int startY = white ? 6 : 1;
            if (dx == 0 && dy == dir && target == null) return true;
            if (dx == 0 && dy == 2 * dir && y == startY && target == null && board[y + dir][x].getCurrentPiece() == null) return true;
            if (Math.abs(dx) == 1 && dy == dir) {
                if (target != null && isWhitePiece(target) != white) return true;
                return tx == enPassantX && ty == enPassantY;
            }
            return false;
        }
        if (isKnight(piece)) return (Math.abs(dx) == 1 && Math.abs(dy) == 2) || (Math.abs(dx) == 2 && Math.abs(dy) == 1);
        if (isKing(piece)) return Math.max(Math.abs(dx), Math.abs(dy)) == 1;
        boolean diagonal = Math.abs(dx) == Math.abs(dy) && dx != 0;
        boolean straight = (dx == 0) != (dy == 0);
        if (isBishop(piece) && !diagonal) return false;
        if (isRook(piece) && !straight) return false;
        if (isQueen(piece) && !(diagonal || straight)) return false;
        if (!(isBishop(piece) || isRook(piece) || isQueen(piece))) return false;
        int sx = Integer.compare(dx, 0), sy = Integer.compare(dy, 0);
        int cx = x + sx, cy = y + sy;
        while (cx != tx || cy != ty) {
            if (board[cy][cx].getCurrentPiece() != null) return false;
            cx += sx; cy += sy;
        }
        return true;
    }

    private boolean leavesKingSafe(Piece piece, int x, int y, int tx, int ty) {
        GridSpace from = board[y][x], to = board[ty][tx];
        Piece captured = to.getCurrentPiece();
        boolean white = isWhitePiece(piece);
        boolean epCapture = isPawn(piece) && tx == enPassantX && ty == enPassantY && captured == null && x != tx;
        Piece epPawn = epCapture ? board[ty + (white ? 1 : -1)][tx].getCurrentPiece() : null;
        from.setCurrentPiece(null); to.setCurrentPiece(piece);
        if (epCapture) board[ty + (white ? 1 : -1)][tx].setCurrentPiece(null);
        boolean safe = !isKingInCheck(white);
        from.setCurrentPiece(piece); to.setCurrentPiece(captured);
        if (epCapture) board[ty + (white ? 1 : -1)][tx].setCurrentPiece(epPawn);
        return safe;
    }

    private boolean clearPathForCastle(boolean white, boolean kingSide) {
        int y = white ? 7 : 0;
        Piece rook = board[y][kingSide ? 7 : 0].getCurrentPiece();
        if (rook == null || !isRook(rook) || isWhitePiece(rook) != white) return false;
        int start = kingSide ? 5 : 1, end = kingSide ? 6 : 3;
        for (int x = start; x <= end; x++) if (board[y][x].getCurrentPiece() != null) return false;
        return true;
    }

    private boolean isSquareAttacked(int tx, int ty, boolean byWhite) {
        for (int y = 0; y < 8; y++) for (int x = 0; x < 8; x++) {
            Piece p = board[y][x].getCurrentPiece();
            if (p == null || isWhitePiece(p) != byWhite) continue;
            int dx = tx - x, dy = ty - y;
            if (isPawn(p)) {
                int dir = byWhite ? -1 : 1;
                if (Math.abs(dx) == 1 && dy == dir) return true;
            } else if (isKnight(p)) {
                if ((Math.abs(dx)==1 && Math.abs(dy)==2)||(Math.abs(dx)==2&&Math.abs(dy)==1)) return true;
            } else if (isKing(p)) {
                if (Math.max(Math.abs(dx),Math.abs(dy))==1) return true;
            } else {
                boolean diagonal = Math.abs(dx)==Math.abs(dy)&&dx!=0;
                boolean straight = (dx==0)!=(dy==0);
                if ((isBishop(p)&&!diagonal)||(isRook(p)&&!straight)||(isQueen(p)&&!(diagonal||straight))) continue;
                int sx=Integer.compare(dx,0), sy=Integer.compare(dy,0), cx=x+sx, cy=y+sy;
                boolean blocked=false;
                while(cx!=tx||cy!=ty) { if(board[cy][cx].getCurrentPiece()!=null){blocked=true;break;} cx+=sx;cy+=sy; }
                if(!blocked) return true;
            }
        }
        return false;
    }

    private void removePieceView(Piece p) {
        if (p == null) return;
        if (p.getHitbox().getParent() instanceof Pane parent) parent.getChildren().removeAll(p.getHitbox(), p.getImageView());
        p.getHitbox().setVisible(false);
        p.getHitbox().setMouseTransparent(true);
        if (p.getImageView() != null) { p.getImageView().setVisible(false); p.getImageView().setMouseTransparent(true); }
        if (p == whiteKing) whiteKing = null;
        if (p == blackKing) blackKing = null;
    }

    private void updateGameStatus(boolean countPosition) {
        loadAllPieces();
        if (countPosition) recordPosition();
        boolean sideWhite = turnWhite;
        boolean check = isKingInCheck(sideWhite);
        boolean anyMove = false;
        for (Piece p : allPieces) if (isWhitePiece(p) == sideWhite && !legalMoves(p).isEmpty()) { anyMove = true; break; }
        if (!anyMove) {
            gameOver = true;
            statusMessage = check ? "Checkmate — " + (sideWhite ? "Black" : "White") + " wins!" : "Draw — stalemate.";
            notifyStatus(); return;
        }
        if (isInsufficientMaterial()) { gameOver = true; statusMessage = "Draw — insufficient material."; notifyStatus(); return; }
        if (halfMoveClock >= 150) { gameOver = true; statusMessage = "Draw — seventy-five-move rule."; notifyStatus(); return; }
        String key = positionKey();
        if (repetitions.getOrDefault(key, 0) >= 5) { gameOver = true; statusMessage = "Draw — fivefold repetition."; notifyStatus(); return; }
        gameOver = false;
        statusMessage = (sideWhite ? "White" : "Black") + " to move" + (check ? " — CHECK" : "");
        if (halfMoveClock >= 100) statusMessage += " (50-move draw claim available)";
        if (repetitions.getOrDefault(key, 0) >= 3) statusMessage += " (threefold draw claim available)";
        notifyStatus();
    }
    private void notifyStatus() { if (statusListener != null) statusListener.accept(statusMessage); }

    private void recordPosition() { String key=positionKey(); repetitions.put(key, repetitions.getOrDefault(key,0)+1); }
    private String positionKey() {
        StringBuilder b=new StringBuilder();
        for(int y=0;y<8;y++)for(int x=0;x<8;x++){Piece p=board[y][x].getCurrentPiece();b.append(p==null?'.':p.getFinalSpritePath().substring(p.getFinalSpritePath().lastIndexOf('\\')+1));b.append(',');}
        b.append(turnWhite).append(whiteKingSide).append(whiteQueenSide).append(blackKingSide).append(blackQueenSide).append(enPassantX).append(':').append(enPassantY);
        return b.toString();
    }
    private boolean isInsufficientMaterial() {
        List<String> pieces=new ArrayList<>(); List<Integer> bishopColors=new ArrayList<>();
        for(int y=0;y<8;y++)for(int x=0;x<8;x++){Piece p=board[y][x].getCurrentPiece();if(p==null||isKing(p))continue;if(isPawn(p)||isRook(p)||isQueen(p))return false;pieces.add(p.getFinalSpritePath());if(isBishop(p))bishopColors.add((x+y)%2);}
        if(pieces.isEmpty())return true;
        if(pieces.size()==1&&(pieces.get(0).contains("Knight")||pieces.get(0).contains("Bishop")))return true;
        if(pieces.size()==2 && pieces.get(0).contains("Knight") && pieces.get(1).contains("Knight")) {
            int whiteKnights=0, blackKnights=0;
            for(int y=0;y<8;y++)for(int x=0;x<8;x++){Piece p=board[y][x].getCurrentPiece();if(p!=null&&isKnight(p)){if(isWhitePiece(p))whiteKnights++;else blackKnights++;}}
            if(whiteKnights==2&&blackKnights==0 || blackKnights==2&&whiteKnights==0)return true;
        }
        if(pieces.size()==bishopColors.size()&&!bishopColors.isEmpty()){int color=bishopColors.get(0);for(int c:bishopColors)if(c!=color)return false;return true;}
        return false;
    }
    public void toggleTurnBased() { this.turnBased = !this.turnBased; }
    public void setIsPromotionWhite(boolean promotion) { this.promotionWhite = promotion; }
    public void setIsPromotionBlack(boolean promotion) { this.promotionBlack = promotion; }

    public void addPiece(int gridX, int gridY, Piece piece){
        GridSpace currentSpace = this.board[gridY][gridX];
        if (currentSpace.getCurrentPiece() != null && currentSpace.getCurrentPiece() != piece) {
            removePieceView(currentSpace.getCurrentPiece());
            currentSpace.setCurrentPiece(null);
        }
        piece.setXPos(currentSpace.getPieceXPos());
        piece.setYPos(currentSpace.getPieceYPos());
        piece.setGridX(currentSpace.getGridX());
        piece.setGridY(currentSpace.getGridY());
        piece.setGridSpace(currentSpace);
        currentSpace.setCurrentPiece(piece);
        
        this.board[gridY][gridX].setCurrentPiece(piece);

        if(piece.getFinalSpritePath().contains("King")){
            System.out.println("KING ADDED");

            if(piece.getFinalSpritePath().contains("w_")){
                System.out.println("WHITE KING SET");
                this.whiteKing = (WhiteKing)piece;
            }else{
                System.out.println("BLACK KING SET");
                this.blackKing = (BlackKing)piece;
            }
        }

        
        loadAllPieces();
        
        // Check state is computed by the rules engine after each legal move.
    }

    public void movePiece(GridSpace oldSpace, GridSpace newSpace, Piece movingPiece) {
        // Stop if the move does not have all the information it needs.
        if (oldSpace == null || newSpace == null || movingPiece == null) {
            return;
        }

        // In rules mode, only allow legal moves and stop after the game ends.
        if (rulesEnabled && (!canMove(movingPiece, newSpace) || gameOver)) {
            return;
        }

        // Save the piece's starting and destination coordinates.
        int oldX = oldSpace.getGridX();
        int oldY = oldSpace.getGridY();
        int newX = newSpace.getGridX();
        int newY = newSpace.getGridY();

        boolean isWhite = isWhitePiece(movingPiece);
        boolean isPawnMove = isPawn(movingPiece);
        Piece capturedPiece = newSpace.getCurrentPiece();

        // Step 1: Detect an en passant capture, where the captured pawn is
        // beside the destination square instead of on it.
        boolean isEnPassantCapture =
                rulesEnabled
                && isPawnMove
                && newX == enPassantX
                && newY == enPassantY
                && capturedPiece == null
                && oldX != newX;

        if (isEnPassantCapture) {
            int capturedPawnY = newY + (isWhite ? 1 : -1);
            capturedPiece = board[capturedPawnY][newX].getCurrentPiece();
        }

        // Step 2: Update castling rights when a king or rook moves or a rook
        // is captured on its original square.
        if (rulesEnabled) {
            if (isKing(movingPiece)) {
                if (isWhite) {
                    whiteKingSide = false;
                    whiteQueenSide = false;
                } else {
                    blackKingSide = false;
                    blackQueenSide = false;
                }
            }

            if (isRook(movingPiece)) {
                updateRookRight(isWhite, oldX, oldY);
            }

            if (capturedPiece != null && isRook(capturedPiece)) {
                boolean isCapturedRookWhite = isWhitePiece(capturedPiece);
                updateRookRight(isCapturedRookWhite, newX, newY);
            }
        }

        // Step 3: Remove the captured piece from the display and board.
        if (capturedPiece != null) {
            removePieceView(capturedPiece);
        }

        if (isEnPassantCapture) {
            int capturedPawnY = newY + (isWhite ? 1 : -1);
            board[capturedPawnY][newX].setCurrentPiece(null);
        }

        // Step 4: Move the selected piece to its destination square.
        oldSpace.setCurrentPiece(null);
        newSpace.setCurrentPiece(movingPiece);

        movingPiece.setXPos(newSpace.getPieceXPos());
        movingPiece.setYPos(newSpace.getPieceYPos());
        movingPiece.setGridX(newX);
        movingPiece.setGridY(newY);
        movingPiece.setGridSpace(newSpace);

        // Step 5: During castling, move the rook as part of the king's move.
        boolean isCastlingMove =
                rulesEnabled
                && isKing(movingPiece)
                && Math.abs(newX - oldX) == 2;

        if (isCastlingMove) {
            int rookStartingX;
            int rookDestinationX;

            if (newX > oldX) {
                // Kingside castling: the rook moves from column 7 to column 5.
                rookStartingX = 7;
                rookDestinationX = 5;
            } else {
                // Queenside castling: the rook moves from column 0 to column 3.
                rookStartingX = 0;
                rookDestinationX = 3;
            }

            Piece castlingRook = board[oldY][rookStartingX].getCurrentPiece();

            if (castlingRook != null) {
                GridSpace rookStartingSpace = board[oldY][rookStartingX];
                GridSpace rookDestinationSpace = board[oldY][rookDestinationX];

                rookStartingSpace.setCurrentPiece(null);
                rookDestinationSpace.setCurrentPiece(castlingRook);

                castlingRook.setGridX(rookDestinationX);
                castlingRook.setGridY(oldY);
                castlingRook.setGridSpace(rookDestinationSpace);
                castlingRook.setXPos(rookDestinationSpace.getPieceXPos());
                castlingRook.setYPos(rookDestinationSpace.getPieceYPos());
            }
        }

        // Step 6: Update special-move information and move counters.
        if (rulesEnabled) {
            // Clear the previous en passant target square.
            enPassantX = -1;
            enPassantY = -1;

            // A pawn moving two squares creates a new en passant target square.
            boolean isPawnDoubleMove =
                    isPawnMove && Math.abs(newY - oldY) == 2;

            if (isPawnDoubleMove) {
                enPassantX = oldX;
                enPassantY = (oldY + newY) / 2;
            }

            // The half-move clock resets after a pawn move or a capture.
            if (isPawnMove || capturedPiece != null) {
                halfMoveClock = 0;
            } else {
                halfMoveClock++;
            }

            // A full move is complete after Black has moved.
            if (!isWhite) {
                fullMoveNumber++;
            }

            // Check whether the pawn has reached the last rank and can promote.
            boolean isPawnPromotion =
                    isPawnMove
                    && ((isWhite && newY == 0)
                    || (!isWhite && newY == 7));

            if (isPawnPromotion) {
                if (isWhite) {
                    promotionWhite = true;
                    promotionBlack = false;
                } else {
                    promotionBlack = true;
                    promotionWhite = false;
                }

                pieceToReplace = movingPiece;
            }
        }

        // Step 7: Clear the selection and refresh the list of board pieces.
        activePiece = null;
        loadAllPieces();
    }

    private void updateRookRight(boolean white, int x, int y) {
        if(white && y==7 && x==0)whiteQueenSide=false;
        if(white && y==7 && x==7)whiteKingSide=false;
        if(!white && y==0 && x==0)blackQueenSide=false;
        if(!white && y==0 && x==7)blackKingSide=false;
    }

    public void capturePiece(Piece piece, Piece capture){
        if (piece == null || capture == null || !canMove(piece, capture.getGridSpace())) return;
        movePiece(piece.getGridSpace(), capture.getGridSpace(), piece);
    }

    public void toggleAllSpaces(){
        for(int i = 0; i < 8; i++){
            for(int j = 0; j < 8; j++){
                GridSpace gridSpace = this.board[i][j];
                gridSpace.getHoverRect().setVisible(!gridSpace.getHoverRect().isVisible());
                gridSpace.getHoverRect().setMouseTransparent(!gridSpace.getHoverRect().isMouseTransparent());
                
            }
        }
    }
    
    public void toggleAvailableSpaces(GridSpace[] availablSpaces){
        for(GridSpace gridSpace : availablSpaces){
            if(gridSpace != null){
                gridSpace.getHoverRect().setVisible(!gridSpace.getHoverRect().isVisible());
                gridSpace.getHoverRect().setMouseTransparent(!gridSpace.getHoverRect().isMouseTransparent());
            }
        }
    }

    public void toggleActiveSpaces(){
         for(int i = 0; i < 8; i++){
            for(int j = 0; j < 8; j++){
                GridSpace gridSpace = this.board[i][j];
                if(gridSpace.getHoverRect().isVisible()){
                    gridSpace.getHoverRect().setVisible(false);
                    gridSpace.getHoverRect().setMouseTransparent(true);
                }           
            }
        }
    }

    public void spacesWithPieces(){
        for(int i = 0; i < 8; i++){
            for(int j = 0; j < 8; j++){
                GridSpace gridSpace = this.board[i][j];
                if(gridSpace.getCurrentPiece() != null){
                    System.out.println("SPACE: X:" + gridSpace.getGridX() + " Y: " + gridSpace.getGridY());
                }     
            }
        }
    }

    public void checkOverlappingArea(Rectangle rect1){
        for(int i = 0; i < 8; i++){
            for(int j = 0; j < 8; j++){
                GridSpace gridSpace = this.board[i][j];
                
                System.out.println(overlappingArea(rect1, gridSpace.getHoverRect()));
            }
        }
    }

    public GridSpace getClosestGridSpace(Rectangle rect1){
        GridSpace space = null;
        double largestOverlappingArea = 0;
        for(int i = 0; i < 8; i++){
            for(int j = 0; j < 8; j++){
                GridSpace currentSpace = this.board[i][j];
                double overlap = overlappingArea(rect1, currentSpace.getHoverRect());
                
                if(overlap > largestOverlappingArea){
                    largestOverlappingArea = overlap;
                    space = currentSpace;
                }
            }
        }
        return space;
    }

    public GridSpace getClosestMove(GridSpace[] availSpaces, Rectangle rect2){
        GridSpace space = null;
        double largestOverlappingArea = 0;

        for(int i = 0; i < 5; i++){
            if(availSpaces[i] != null){
                GridSpace currentSpace = availSpaces[i];
                double overlap = overlappingArea(currentSpace.getHoverRect(), rect2);
                if(overlap > largestOverlappingArea){
                    largestOverlappingArea = overlap;
                    space = currentSpace;
                }
            }
        }
        return space;
    }


    public double overlappingArea(Rectangle r1, Rectangle r2) {
        double left = Math.max(r1.getBoundsInParent().getMinX(),
                            r2.getBoundsInParent().getMinX());

        double right = Math.min(r1.getBoundsInParent().getMaxX(),
                                r2.getBoundsInParent().getMaxX());

        double top = Math.max(r1.getBoundsInParent().getMinY(),
                            r2.getBoundsInParent().getMinY());

        double bottom = Math.min(r1.getBoundsInParent().getMaxY(),
                                r2.getBoundsInParent().getMaxY());

        if (right <= left || bottom <= top) {
            return 0.0;
        }

        return (right - left) * (bottom - top);
    }

    private void loadAllPieces(){
        this.allPieces.clear();
        for(int i = 0; i < 8; i++){
            for(int j = 0; j < 8; j++){
                GridSpace currentSpace = this.board[i][j];

                Piece piece = currentSpace.getCurrentPiece();
                if(currentSpace.getCurrentPiece() != null){
                    this.allPieces.add(piece);
                }
            }
        }
    }



}
