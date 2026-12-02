package includes.chessPieces;
import java.io.FileInputStream;
import java.io.FileNotFoundException;


import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import includes.chessBoard.GridSpace;
import includes.chessBoard.ChessBoard;


public abstract class Piece {
    private Rectangle hitbox;
    public int xpos;
    public int ypos;
    private final int width;
    private final int height;
    private int gridX;
    private int gridY;
    private ImageView imageView;
    private GridSpace currentGridSpace;
    private final boolean isWhitePiece;
    private final String spritePath;
    private String finalSpritePath;
    private boolean isDragging;

    public Piece(){
        this.hitbox = new Rectangle(0, 0, 48, 48);
        this.hitbox.setFill(Color.rgb(0, 0, 0, 0));
        this.xpos = 0;
        this.ypos = 0;
        this.gridX = 0;
        this.gridY = 0;
        this.width = 48;
        this.height = 48;
        this.currentGridSpace = null;
        this.isWhitePiece = true;
        this.spritePath = System.getProperty("user.dir") + "\\src\\includes\\sprites";
        this.isDragging = false;
    }

    public Rectangle getHitbox() { return this.hitbox; }
    public int getXPos() { return this.xpos; }
    public int getYPos() { return this.ypos; }
    public int getWidth() { return this.width; }
    public int getHeight() { return this.height; }
    public int getGridX() { return this.gridX; }
    public int getGridY() { return this.gridY; }
    public ImageView getImageView() { return this.imageView; }
    public GridSpace getGridSpace() { return this.currentGridSpace; }
    public boolean isWhite() { return this.isWhitePiece; }
    public String getSpritePath() { return this.spritePath; }
    public String getFinalSpritePath() { return this.finalSpritePath; }
    public boolean getIsDragging() { return this.isDragging; }

    public void setIsDragging(boolean isDragging) { this.isDragging = isDragging; }
    public void setFinalSpritePath(String filepath) { this.finalSpritePath = this.spritePath + filepath; }

    public void loadImageView(String filepath) throws FileNotFoundException{
        this.imageView = new ImageView(new Image(new FileInputStream(filepath)));
        this.imageView.setFitHeight(height);
        this.imageView.setFitWidth(width);
    }

    public void setGridSpace(GridSpace space) { 
        this.currentGridSpace = space;
        this.setGridX(space.getGridX());
        this.setGridY(space.getGridY());
     }
    public void setGridX(int gridX) { this.gridX = gridX; }
    public void setGridY(int gridY) { this.gridY = gridY; }

    public void setXPos(int xpos) { 
        this.xpos = xpos; 
        this.hitbox.setX(xpos);
        this.imageView.setX(xpos);
    }
    public void setYPos(int ypos) { 
        this.ypos = ypos; 
        this.hitbox.setY(ypos);
        this.imageView.setY(ypos);
    }

    public static boolean isWhitePiece(GridSpace space){
        if(space.getCurrentPiece() != null && space.getCurrentPiece().getFinalSpritePath().contains("w_")) return true;
        return false;
    }

    public static boolean isBlackPiece(GridSpace space){
        if(space.getCurrentPiece() != null && space.getCurrentPiece().getFinalSpritePath().contains("b_")) return true;
        return false;
    }

    public boolean hasMoves(GridSpace[] spaces){
        for(GridSpace space : spaces){
            if(space != null) {
                System.out.println("NO SPACES DETECTED");
                return true;
            }
        }


        return false;
    }

    public abstract GridSpace[] getAvailableMoves(ChessBoard chessboard);
    // public abstract GridSpace[] getAttackingMoves(ChessBoard chessBoard);
    public abstract boolean isValidMove(ChessBoard chessBoard, GridSpace currentSpace);

}
