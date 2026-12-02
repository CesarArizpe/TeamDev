package includes.chessPieces;

import java.io.FileNotFoundException;
import java.util.LinkedList;

import includes.chessBoard.ChessBoard;
import includes.chessBoard.GridSpace;

public abstract class King extends Piece {
    private boolean isChecked;
    private boolean isCheckMated;
    private LinkedList<Piece> checkingPieces;

    public King() throws FileNotFoundException{
        super();
        this.isChecked = false;
        this.isCheckMated = false;
        this.checkingPieces = new LinkedList<>();
    }

    public boolean getIsChecked() { return this.isChecked; }
    public boolean getIsCheckmated() { return this.isCheckMated; }
    public LinkedList<Piece> getCheckingPieces() { return this.checkingPieces; }

    public void setIsChecked(boolean checked) { this.isChecked = checked; }
    public void setIsCheckMated(boolean checkMated) { this.isCheckMated = checkMated; }

    @Override 
    public abstract GridSpace[] getAvailableMoves(ChessBoard chessBoard);

        public GridSpace[] getAttackingMoves(ChessBoard chessBoard){
        GridSpace[] attackingMoves = new GridSpace[28];
        int moveCounter = 0;
        GridSpace currentSpace = null;

        // CHECK UP MOVES
        int xSpacesToCheck = 0;
        int ySpacesToCheck = super.getGridY() - 1;

        if(ySpacesToCheck > -1){
            currentSpace = chessBoard.getBoard()[ySpacesToCheck][super.getGridX()];
            attackingMoves[moveCounter] = currentSpace;
            moveCounter += 1;
        }

        // CHECK DOWN MOVES
        ySpacesToCheck = super.getGridY() + 1;

        if(ySpacesToCheck < 8){
            currentSpace = chessBoard.getBoard()[ySpacesToCheck][super.getGridX()];
            
            attackingMoves[moveCounter] = currentSpace;
            moveCounter += 1;
        }
        
        
        // CHECK LEFT MOVES
        xSpacesToCheck = super.getGridX() - 1;
        
        if(xSpacesToCheck > -1){
            currentSpace = chessBoard.getBoard()[super.getGridY()][xSpacesToCheck];
          
            attackingMoves[moveCounter] = currentSpace;
            moveCounter += 1;
        }
        
        
        // CHECK RIGHT MOVES
        xSpacesToCheck = super.getGridX() + 1;

        if(xSpacesToCheck < 8){
            currentSpace = chessBoard.getBoard()[super.getGridY()][xSpacesToCheck];
            
            attackingMoves[moveCounter] = currentSpace;
            moveCounter += 1;
        }
            

        // CHECK TOP RIGHT DIAGONAL
        xSpacesToCheck = super.getGridX() + 1;
        ySpacesToCheck = super.getGridY() - 1;

        if(xSpacesToCheck < 8 && ySpacesToCheck > -1){
            currentSpace = chessBoard.getBoard()[ySpacesToCheck][xSpacesToCheck];
    
            attackingMoves[moveCounter] = currentSpace;
            moveCounter += 1;
        }

        // CHECK TOP LEFT DIAGONAL
        xSpacesToCheck = super.getGridX() - 1;
        ySpacesToCheck = super.getGridY() - 1;

        if(xSpacesToCheck > -1 && ySpacesToCheck > -1){
            currentSpace = chessBoard.getBoard()[ySpacesToCheck][xSpacesToCheck];
    
            
            attackingMoves[moveCounter] = currentSpace;
            moveCounter += 1;
        }
        
        // CHECK BOTTOM RIGHT DIAGONAL
        xSpacesToCheck = super.getGridX() + 1;
        ySpacesToCheck = super.getGridY() + 1;

        if(xSpacesToCheck < 8 && ySpacesToCheck < 8){
            currentSpace = chessBoard.getBoard()[ySpacesToCheck][xSpacesToCheck];
    
            
            attackingMoves[moveCounter] = currentSpace;
            moveCounter += 1;
        }
        
        // CHECK BOTTOM LEFT DIAGONAL
        xSpacesToCheck = super.getGridX() - 1;
        ySpacesToCheck = super.getGridY() + 1;

        if(xSpacesToCheck > -1 && ySpacesToCheck < 8){
            currentSpace = chessBoard.getBoard()[ySpacesToCheck][xSpacesToCheck];
    
            attackingMoves[moveCounter] = currentSpace;
            moveCounter += 1;
        }
        return attackingMoves;
    }

    @Override 
    public abstract boolean isValidMove(ChessBoard chessBoard, GridSpace currentSpace);

    public abstract void detectCheck(ChessBoard chessBoard);
    public abstract void detectCheckMate(ChessBoard chessBoard);

    
}
