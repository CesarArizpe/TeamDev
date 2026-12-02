package includes.chessPieces;

import java.io.FileNotFoundException;
import java.util.Map;
import java.util.HashMap;

import includes.chessBoard.ChessBoard;
import includes.chessBoard.GridSpace;
import javafx.scene.Group;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

public class SelectionManager{
    private int imageWidth;
    private int imageHeight;
    private String spritePath;
    private double offsetX;
    private double offsetY;
    private Map<String, SelectionGenerator> whiteSelectionGenerators;
    private Map<String, SelectionGenerator> blackSelectionGenerators;

    private Rectangle whiteSelectionRect; 
    private Rectangle blackSelectionRect; 


    private Map<String, SelectionGenerator> whitePromotionGenerators;
    private Map<String, SelectionGenerator> blackPromotionGenerators;
    private Rectangle whitePromotionRect;
    private Rectangle blackPromotionRect;


    private Pane root;
    private Group overlay;
    private final boolean testerMode;
    

    public SelectionManager(ChessBoard chessBoard, Pane root) throws FileNotFoundException {
        this(chessBoard, root, true);
    }

    public SelectionManager(ChessBoard chessBoard, Pane root, boolean testerMode) throws FileNotFoundException{
        this.testerMode = testerMode;
        this.imageHeight = this.imageWidth = 48;
        this.root = root;
        this.overlay = new Group();
        this.spritePath = System.getProperty("user.dir") + "\\src\\includes\\sprites";
        this.whiteSelectionGenerators = new HashMap<>();
        this.whiteSelectionGenerators.put("Pawn", new SelectionGenerator(572, 439, this.spritePath + "\\w_Pawn.png"));
        this.whiteSelectionGenerators.put("Knight", new SelectionGenerator(572 + 48, 439, this.spritePath + "\\w_Knight.png"));
        this.whiteSelectionGenerators.put("Bishop", new SelectionGenerator(572 + 48 * 2, 439, this.spritePath + "\\w_Bishop.png"));
        this.whiteSelectionGenerators.put("Rook", new SelectionGenerator(572 + 48 * 3, 439, this.spritePath + "\\w_Rook.png"));
        this.whiteSelectionGenerators.put("Queen", new SelectionGenerator(572 + 48 * 4, 439, this.spritePath + "\\w_Queen.png"));
        this.whiteSelectionGenerators.put("King", new SelectionGenerator(572 + 48 * 5, 439, this.spritePath + "\\w_King.png"));
        // this.whiteSelectionGenerators = new SelectionGenerator(572, 439, this.spritePath + "\\w_Pawn.png");
        this.blackSelectionGenerators = new HashMap<>();
        this.blackSelectionGenerators.put("Pawn", new SelectionGenerator(572, 343, this.spritePath + "\\b_Pawn.png"));
        this.blackSelectionGenerators.put("Knight", new SelectionGenerator(572 + 48, 343, this.spritePath + "\\b_Knight.png"));
        this.blackSelectionGenerators.put("Bishop", new SelectionGenerator(572 + 48 * 2, 343, this.spritePath + "\\b_Bishop.png"));
        this.blackSelectionGenerators.put("Rook", new SelectionGenerator(572 + 48 * 3, 343, this.spritePath + "\\b_Rook.png"));
        this.blackSelectionGenerators.put("Queen", new SelectionGenerator(572 + 48 * 4, 343, this.spritePath + "\\b_Queen.png"));
        this.blackSelectionGenerators.put("King", new SelectionGenerator(572 + 48 * 5, 343, this.spritePath + "\\b_King.png"));
        
        this.whitePromotionGenerators = new HashMap<>();
        this.whitePromotionGenerators.put("Knight", new SelectionGenerator(20, 850 / 2 - 256 - 48 - 10, this.spritePath + "\\w_Knight.png"));
        this.whitePromotionGenerators.put("Bishop", new SelectionGenerator(20 + 48, 850 / 2 - 256 - 48 - 10, this.spritePath + "\\w_Bishop.png"));
        this.whitePromotionGenerators.put("Rook", new SelectionGenerator(20 + 48 * 2, 850 / 2 - 256 - 48 - 10, this.spritePath + "\\w_Rook.png"));
        this.whitePromotionGenerators.put("Queen", new SelectionGenerator(20 + 48 * 3, 850 / 2 - 256 - 48 - 10, this.spritePath + "\\w_Queen.png"));
        //
        this.blackPromotionGenerators = new HashMap<>();
        this.blackPromotionGenerators.put("Knight", new SelectionGenerator(20, 850 / 2 + 256 + 10, this.spritePath + "\\b_Knight.png"));
        this.blackPromotionGenerators.put("Bishop", new SelectionGenerator(20 + 48, 850 / 2 + 256 + 10, this.spritePath + "\\b_Bishop.png"));
        this.blackPromotionGenerators.put("Rook", new SelectionGenerator(20 + 48 * 2, 850 / 2 + 256 + 10, this.spritePath + "\\b_Rook.png"));
        this.blackPromotionGenerators.put("Queen", new SelectionGenerator(20 + 48 * 3, 850 / 2 + 256 + 10, this.spritePath + "\\b_Queen.png"));

        this.whitePromotionRect = new Rectangle(20, 850 / 2 - 256 - 48 - 10, 192, 48);
        this.whitePromotionRect.setFill(Color.rgb(70, 70, 70));
        // root.getChildren().add(whitePromotionRect);

        this.blackPromotionRect = new Rectangle(20, 850 / 2 + 256 + 10, 192, 48);
        this.blackPromotionRect.setFill(Color.rgb(70, 70, 70));

        this.root.getChildren().add(this.whitePromotionRect);
        this.root.getChildren().add(this.blackPromotionRect);

        this.whitePromotionRect.setVisible(false);
        this.whitePromotionRect.setMouseTransparent(true);
        
        this.blackPromotionRect.setVisible(false);
        this.blackPromotionRect.setMouseTransparent(true);

         for(String key : this.whitePromotionGenerators.keySet()){
            SelectionGenerator currentPromotion = this.whitePromotionGenerators.get(key);

            this.overlay.getChildren().add(currentPromotion.getHitbox());
            this.overlay.getChildren().add(currentPromotion.getImageView());

            currentPromotion.getHitbox().setVisible(false);
            currentPromotion.getHitbox().setMouseTransparent(true);
            currentPromotion.getImageView().setVisible(false);
            currentPromotion.getImageView().setMouseTransparent(true);
            
            
        }
        
        for(String key : this.blackPromotionGenerators.keySet()){
            SelectionGenerator currentPromotion = this.blackPromotionGenerators.get(key);
            
            this.overlay.getChildren().add(currentPromotion.getHitbox());
            this.overlay.getChildren().add(currentPromotion.getImageView());
            
            currentPromotion.getHitbox().setVisible(false);
            currentPromotion.getHitbox().setMouseTransparent(true);
            currentPromotion.getImageView().setVisible(false);
            currentPromotion.getImageView().setMouseTransparent(true);


         }

       
        if (testerMode) setupAllDragHandlers(chessBoard);
        else {
            for (SelectionGenerator g : whiteSelectionGenerators.values()) { g.getHitbox().setVisible(false); g.getHitbox().setMouseTransparent(true); g.getImageView().setVisible(false); g.getImageView().setMouseTransparent(true); }
            for (SelectionGenerator g : blackSelectionGenerators.values()) { g.getHitbox().setVisible(false); g.getHitbox().setMouseTransparent(true); g.getImageView().setVisible(false); g.getImageView().setMouseTransparent(true); }
        }
        setupAllClickHandlers(chessBoard);
    }

    public int getImageHeight() { return this.imageHeight; }
    public int getImageWidth() { return this.imageWidth; }
    public String getSpritePath() { return this.spritePath; }
    public Group getOverlay() { return this.overlay; }

    public Map<String, SelectionGenerator> getWhiteSelectionGenerators() { return this.whiteSelectionGenerators; }
    public Map<String, SelectionGenerator> getBlackSelectionGenerators() { return this.blackSelectionGenerators; }

    protected void setupAllDragHandlers(ChessBoard chessBoard){
        setupWhiteDragHandlers(chessBoard);
        setupBlackDragHandlers(chessBoard);

    }

    protected void setupWhiteDragHandlers(ChessBoard chessBoard){
        for(String key : this.whiteSelectionGenerators.keySet()){
            SelectionGenerator currentSelectionGenerator = this.whiteSelectionGenerators.get(key);
            this.overlay.getChildren().add(currentSelectionGenerator.getHitbox());
            this.overlay.getChildren().add(currentSelectionGenerator.getImageView());


            Rectangle hitbox = currentSelectionGenerator.getHitbox();
            
            hitbox.setOnMousePressed(event -> {
                offsetX = event.getX() - hitbox.getX();
                offsetY = event.getY() - hitbox.getY();
                chessBoard.toggleAllSpaces();
            });
            
            currentSelectionGenerator.getHitbox().setOnMouseDragged(event -> onMouseDraggedSelectionGenerator(event, chessBoard, currentSelectionGenerator));
            
            currentSelectionGenerator.getHitbox().setOnMouseClicked(event -> {
                try{
                    handleSelectionOptionClick(chessBoard, event, hitbox, currentSelectionGenerator) ;
                }catch (FileNotFoundException e){
                    e.printStackTrace();
                }
            });
            
            currentSelectionGenerator.getImageView().setOnMousePressed(event -> {
                offsetX = event.getX() - hitbox.getX();
                offsetY = event.getY() - hitbox.getY();
                chessBoard.toggleAllSpaces();
            });
            
            currentSelectionGenerator.getImageView().setOnMouseClicked(event ->  {
                try{
                    handleSelectionOptionClick(chessBoard, event, hitbox, currentSelectionGenerator) ;
                }catch (FileNotFoundException e){
                    e.printStackTrace();
                }
            });
    
            currentSelectionGenerator.getImageView().setOnMouseDragged(event -> onMouseDraggedSelectionGenerator(event, chessBoard, currentSelectionGenerator));
        }

    }
    
    protected void setupBlackDragHandlers(ChessBoard chessBoard){
        for(String key : this.blackSelectionGenerators.keySet()){
            SelectionGenerator currentSelectionGenerator = this.blackSelectionGenerators.get(key);
            this.overlay.getChildren().add(currentSelectionGenerator.getHitbox());
            this.overlay.getChildren().add(currentSelectionGenerator.getImageView());


            Rectangle hitbox = currentSelectionGenerator.getHitbox();
            
            hitbox.setOnMousePressed(event -> {
                offsetX = event.getX() - hitbox.getX();
                offsetY = event.getY() - hitbox.getY();
                chessBoard.toggleAllSpaces();
            });
            
            currentSelectionGenerator.getHitbox().setOnMouseDragged(event -> onMouseDraggedSelectionGenerator(event, chessBoard, currentSelectionGenerator));
            
            currentSelectionGenerator.getHitbox().setOnMouseClicked(event -> {
                try{
                    handleSelectionOptionClick(chessBoard, event, hitbox, currentSelectionGenerator) ;
                }catch (FileNotFoundException e){
                    e.printStackTrace();
                }
            });
            
            currentSelectionGenerator.getImageView().setOnMousePressed(event -> {
                offsetX = event.getX() - hitbox.getX();
                offsetY = event.getY() - hitbox.getY();
                chessBoard.toggleAllSpaces();
            });
            
            currentSelectionGenerator.getImageView().setOnMouseClicked(event ->  {
                try{
                    handleSelectionOptionClick(chessBoard, event, hitbox, currentSelectionGenerator) ;
                }catch (FileNotFoundException e){
                    e.printStackTrace();
                }
            });
    
            currentSelectionGenerator.getImageView().setOnMouseDragged(event -> onMouseDraggedSelectionGenerator(event, chessBoard, currentSelectionGenerator));
        }

    }

    protected void onMouseDraggedSelectionGenerator(javafx.scene.input.MouseEvent event, ChessBoard chessBoard, SelectionGenerator currentSelectionGenerator) {
        currentSelectionGenerator.getHitbox().setX(event.getSceneX() - offsetX);
        currentSelectionGenerator.getHitbox().setY(event.getSceneY() - offsetY);

        currentSelectionGenerator.getImageView().setX(currentSelectionGenerator.getHitbox().getX());
        currentSelectionGenerator.getImageView().setY(currentSelectionGenerator.getHitbox().getY());
        // chessBoard.checkOverlappingArea(this.whiteSelectionGenerators.getHitbox());
    }

     protected void setupAllClickHandlers(ChessBoard chessBoard){
        setupWhiteClickHandlers(chessBoard);
        setupBlackClickHandlers(chessBoard);
    }

    protected void setupWhiteClickHandlers(ChessBoard chessBoard){
        for(String key : this.whitePromotionGenerators.keySet()){
            SelectionGenerator currentPromotion = this.whitePromotionGenerators.get(key);

            // this.overlay.getChildren().add(currentPromotion.getHitbox());
            // this.overlay.getChildren().add(currentPromotion.getImageView());

            currentPromotion.getHitbox().setVisible(false);
            currentPromotion.getHitbox().setMouseTransparent(true);

            currentPromotion.getHitbox().setOnMouseClicked(event -> {
                handleGeneratorClick(currentPromotion, chessBoard);
            });

            currentPromotion.getImageView().setOnMouseClicked(event -> {
                handleGeneratorClick(currentPromotion, chessBoard);
            });


        }    
    }

      protected void setupBlackClickHandlers(ChessBoard chessBoard){
        for(String key : this.blackPromotionGenerators.keySet()){
            SelectionGenerator currentPromotion = this.blackPromotionGenerators.get(key);

            // this.overlay.getChildren().add(currentPromotion.getHitbox());
            // this.overlay.getChildren().add(currentPromotion.getImageView());

            currentPromotion.getHitbox().setVisible(false);
            currentPromotion.getHitbox().setMouseTransparent(true);

            currentPromotion.getHitbox().setOnMouseClicked(event -> {
                handleGeneratorClick(currentPromotion, chessBoard);
            });
            
            currentPromotion.getImageView().setOnMouseClicked(event -> {
                handleGeneratorClick(currentPromotion, chessBoard);
            });
        }    
    }

    protected void handleGeneratorClick(SelectionGenerator generator, ChessBoard chessBoard){

        GridSpace currentSpace = chessBoard.getPieceToReplace().getGridSpace();
        System.out.println("GENERATOR CLICKDE");

        currentSpace.setCurrentPiece(null);

        // System.out.println("CURRENT PIECE: " + currentSpace.getCurrentPiece().toString());

        chessBoard.getBoard()[chessBoard.getPieceToReplace().getGridY()][chessBoard.getPieceToReplace().getGridX()].setCurrentPiece(null);

        Pane parent = (Pane) chessBoard.getPieceToReplace().getHitbox().getParent();

        parent.getChildren().removeAll(
            chessBoard.getPieceToReplace().getHitbox(),
            chessBoard.getPieceToReplace().getImageView()
        );

        chessBoard.getPieceToReplace().getHitbox().setVisible(false);
        chessBoard.getPieceToReplace().getHitbox().setMouseTransparent(true);
        chessBoard.setIsPromotionWhite(false);
        chessBoard.setIsPromotionBlack(false);
        chessBoard.resetPieceToReplace();

        try{
            generateChessboardPiece(generator, chessBoard, currentSpace);
        }catch(FileNotFoundException e){
            System.out.println("ERROR" + e.toString());
        }

        for(String key : this.whitePromotionGenerators.keySet()){
            SelectionGenerator currentPromotion = this.whitePromotionGenerators.get(key);
            currentPromotion.getHitbox().setVisible(false);
            currentPromotion.getHitbox().setMouseTransparent(true);
            currentPromotion.getImageView().setVisible(false);
            currentPromotion.getImageView().setMouseTransparent(true);
        }
        
        for(String key : this.blackPromotionGenerators.keySet()){
            SelectionGenerator currentPromotion = this.blackPromotionGenerators.get(key);
            
            currentPromotion.getHitbox().setVisible(false);
            currentPromotion.getHitbox().setMouseTransparent(true);
            currentPromotion.getImageView().setVisible(false);
            currentPromotion.getImageView().setMouseTransparent(true);
         }


        this.whitePromotionRect.setVisible(false);
        this.whitePromotionRect.setMouseTransparent(true);
        
        this.blackPromotionRect.setVisible(false);
        this.blackPromotionRect.setMouseTransparent(true);
        chessBoard.refreshStatus();
    }
    
  




    public void addPiece(
        ChessBoard chessBoard, Piece piece,
        int gridX, int gridY, Pane root) {

        chessBoard.addPiece(gridX, gridY, piece);

        Rectangle hitbox = piece.getHitbox();
        root.getChildren().add(hitbox);

        ImageView image = piece.getImageView();
        root.getChildren().add(image);

        hitbox.setOnMouseClicked(event -> {
            handlePieceClick(chessBoard, event, piece);
        });


        image.setOnMouseClicked(event -> {
            handlePieceClick(chessBoard, event, piece);
        });

    }

    public void handlePieceClick(ChessBoard chessBoard, MouseEvent event, Piece piece){

        if (chessBoard.isRulesEnabled() && chessBoard.isGameOver()) return;
        if(chessBoard.getIsPromotionWhite() || chessBoard.getIsPromotionBlack()) return;

        if(chessBoard.getActivePiece() != null && chessBoard.canMove(chessBoard.getActivePiece(), piece.getGridSpace())){
            System.out.println("IMPLEMENT CAPTURE");
            chessBoard.capturePiece(chessBoard.getActivePiece(), piece);
            chessBoard.spacesWithPieces();
            chessBoard.toggleActiveSpaces();
            if(chessBoard.isTurnBased()) chessBoard.toggleTurnWhite();
            System.out.println("White promotion: " + chessBoard.getIsPromotionWhite());
            System.out.println("Black promotion: " + chessBoard.getIsPromotionBlack());
            if (chessBoard.getIsPromotionWhite()) {
                System.out.println("SETTING WHITE PROMOTION VISIBLE");

                whitePromotionRect.setVisible(true);
                whitePromotionRect.setMouseTransparent(false);

                for (String key : this.whitePromotionGenerators.keySet()) {
                    SelectionGenerator currentPromotion =
                        this.whitePromotionGenerators.get(key);

                    currentPromotion.getHitbox().setVisible(true);
                    currentPromotion.getHitbox().setMouseTransparent(false);

                    currentPromotion.getImageView().setVisible(true);
                    currentPromotion.getImageView().setMouseTransparent(false);
                }
            }

            if (chessBoard.getIsPromotionBlack()) {
                System.out.println("SETTING BLACK PROMOTION VISIBLE");

                blackPromotionRect.setVisible(true);
                blackPromotionRect.setMouseTransparent(false);

                for (String key : this.blackPromotionGenerators.keySet()) {
                    SelectionGenerator currentPromotion =
                        this.blackPromotionGenerators.get(key);

                    currentPromotion.getHitbox().setVisible(true);
                    currentPromotion.getHitbox().setMouseTransparent(false);

                    currentPromotion.getImageView().setVisible(true);
                    currentPromotion.getImageView().setMouseTransparent(false);
                }
            }
            return;
        }

        System.out.println("clicked");
        if(chessBoard.isTurnBased()){
            if(chessBoard.getActivePiece() == piece){
                chessBoard.toggleActiveSpaces();
                chessBoard.setActivePiece(null);
            }else if((chessBoard.getActivePiece() == null || chessBoard.getActivePiece() != piece) && isCorrectColorTurn(piece, chessBoard.isTurnWhite())){
                if(!piece.hasMoves(chessBoard.getAvailableMoves(piece))) return;
                else{
                    chessBoard.setActivePiece(piece);
                    chessBoard.toggleActiveSpaces();
                    System.out.println("BEFORE METHOD GRID X:" + piece.getGridX() + " Y: " + piece.getGridY());
                    chessBoard.toggleAvailableSpaces(chessBoard.getAvailableMoves(piece));
                }
            }
        }else{
            if(chessBoard.getActivePiece() == piece){
                chessBoard.toggleActiveSpaces();
                chessBoard.setActivePiece(null);
            }else if(chessBoard.getActivePiece() == null){
                if(!piece.hasMoves(chessBoard.getAvailableMoves(piece))) return;
                else{
                    chessBoard.setActivePiece(piece);
                    chessBoard.toggleActiveSpaces();
                    System.out.println("BEFORE METHOD GRID X:" + piece.getGridX() + " Y: " + piece.getGridY());
                    chessBoard.toggleAvailableSpaces(chessBoard.getAvailableMoves(piece));
                }
            }

        }
        
        
    
       
        System.out.println("ACTIVE PIECE - " + chessBoard.getActivePiece() == null? "NULL" : chessBoard.getActivePiece());
        chessBoard.spacesWithPieces();


            // event.consume();
    }
        
    public void handleHoverRectClick(ChessBoard chessBoard, MouseEvent event, Piece piece, GridSpace gridSpace){
        System.out.println("clicked hover rect");
        if (chessBoard.isRulesEnabled() && chessBoard.isGameOver()) return;

        if(chessBoard.getIsPromotionWhite() || chessBoard.getIsPromotionBlack()) return;

        if(chessBoard.isTurnBased()){
            if(chessBoard.getActivePiece() == null || !chessBoard.canMove(chessBoard.getActivePiece(), gridSpace)) return;
            if(isCorrectColorTurn(chessBoard.getActivePiece(), chessBoard.isTurnWhite())){
                chessBoard.movePiece(chessBoard.getActivePiece().getGridSpace(), gridSpace, chessBoard.getActivePiece());
                chessBoard.toggleActiveSpaces();
                chessBoard.spacesWithPieces();
                chessBoard.toggleTurnWhite();
                
            }else{
                chessBoard.movePiece(chessBoard.getActivePiece().getGridSpace(), gridSpace, chessBoard.getActivePiece());
                chessBoard.toggleActiveSpaces();
                chessBoard.spacesWithPieces();
                chessBoard.toggleTurnWhite();
            }
            
        }else{
            if(chessBoard.getActivePiece() == piece){
                chessBoard.movePiece(chessBoard.getActivePiece().getGridSpace(), gridSpace, chessBoard.getActivePiece());
                chessBoard.toggleActiveSpaces();
            }else if(chessBoard.getActivePiece() == null || piece != chessBoard.getActivePiece()){
                chessBoard.setActivePiece(piece);
                chessBoard.toggleActiveSpaces();
                chessBoard.toggleAvailableSpaces(chessBoard.getAvailableMoves(piece));
            }
        }

        if(chessBoard.getIsPromotionWhite()){
            System.out.println("SETTING VISIBLE");
            whitePromotionRect.setVisible(true);
            whitePromotionRect.setMouseTransparent(false);

            for(String key : this.whitePromotionGenerators.keySet()){
                SelectionGenerator currentPromotion = this.whitePromotionGenerators.get(key);

                currentPromotion.getHitbox().setVisible(true);
                currentPromotion.getHitbox().setMouseTransparent(false);
                currentPromotion.getImageView().setVisible(true);
                currentPromotion.getImageView().setMouseTransparent(false);
            }


        }

        if(chessBoard.getIsPromotionBlack()){
            System.out.println("SETTING VISIBLE");
            blackPromotionRect.setVisible(true);
            blackPromotionRect.setMouseTransparent(false);

            for(String key : this.blackPromotionGenerators.keySet()){
                SelectionGenerator currentPromotion = this.blackPromotionGenerators.get(key);

                currentPromotion.getHitbox().setVisible(true);
                currentPromotion.getHitbox().setMouseTransparent(false);
                currentPromotion.getImageView().setVisible(true);
                currentPromotion.getImageView().setMouseTransparent(false);
            }
        }
    }

    public void handleSelectionOptionClick(ChessBoard chessBoard, MouseEvent event, Rectangle rect1, SelectionGenerator currentSelectionGenerator) throws FileNotFoundException{
        GridSpace space = chessBoard.getClosestGridSpace(rect1);
        chessBoard.toggleAllSpaces();
        System.out.println("click tetected");
        currentSelectionGenerator.returnToOriginalPos();

        if(space != null){ 
            System.out.println("CLOSEST SPACE X: " + space.getGridX() + " Y: " + space.getGridY());
            generateChessboardPiece(currentSelectionGenerator, chessBoard, space);
        }
        
    }

    public static boolean isWhitePiece(Piece piece){
        if(piece instanceof WhitePawn){
            return true;
        }
        return false;
    }

    public static boolean isCorrectColorTurn(Piece piece, boolean isWhiteTurn){
        if(piece.toString().contains("White") && isWhiteTurn){
            return true;
        }else if(piece.toString().contains("Black") && !isWhiteTurn){
            return true;
        }
        return false;
    }


    public void drawDots(Pane root){
        double xpos = 20;
        double ypos = 169;
        for(int i = 0; i < 9; i++){
            for(int j = 0; j < 9; j++){
                root.getChildren().add(new Circle(xpos, ypos, 2, Color.RED));
                xpos += 64;
            }
            xpos = 20;
            ypos += 64;
        }
    }

    public void drawGrid(ChessBoard chessBoard, Pane root){
        for(int i = 0; i < 8; i++){
            for(int j = 0; j < 8; j++){
                GridSpace gridSpace = chessBoard.getBoard()[i][j];
                root.getChildren().add(gridSpace.getGridRect());
                root.getChildren().add(gridSpace.getHoverRect());
                gridSpace.getHoverRect().setVisible(false);
                gridSpace.getHoverRect().setMouseTransparent(true);

                gridSpace.getHoverRect().setOnMouseClicked(event -> {
                    handleHoverRectClick(chessBoard, event, chessBoard.getActivePiece(), gridSpace);
                    
                });
            }
        }
    }

    public void generateChessboardPiece(SelectionGenerator currentsSelectionGenerator, ChessBoard chessBoard, GridSpace space) throws FileNotFoundException{
        if(currentsSelectionGenerator.getSpritePath().contains("w_")){
            if(currentsSelectionGenerator.getSpritePath().contains("Pawn")){
                addPiece(chessBoard, new WhitePawn(), space.getGridX(), space.getGridY(), this.root);
            }
            if(currentsSelectionGenerator.getSpritePath().contains("Knight")){
                addPiece(chessBoard, new WhiteKnight(), space.getGridX(), space.getGridY(), this.root);
            }
            if(currentsSelectionGenerator.getSpritePath().contains("Bishop")){
                addPiece(chessBoard, new WhiteBishop(), space.getGridX(), space.getGridY(), this.root);
            }
            if(currentsSelectionGenerator.getSpritePath().contains("Rook")){
                addPiece(chessBoard, new WhiteRook(), space.getGridX(), space.getGridY(), this.root);
            }
            if(currentsSelectionGenerator.getSpritePath().contains("Queen")){
                addPiece(chessBoard, new WhiteQueen(), space.getGridX(), space.getGridY(), this.root);
            }
            if(currentsSelectionGenerator.getSpritePath().contains("King") && chessBoard.getWhiteKing() == null){
                addPiece(chessBoard, new WhiteKing(), space.getGridX(), space.getGridY(), this.root);
            }
        }else{
            if(currentsSelectionGenerator.getSpritePath().contains("Pawn")){
                addPiece(chessBoard, new BlackPawn(), space.getGridX(), space.getGridY(), this.root);
            }
            if(currentsSelectionGenerator.getSpritePath().contains("Knight")){
                addPiece(chessBoard, new BlackKnight(), space.getGridX(), space.getGridY(), this.root);
            }
            if(currentsSelectionGenerator.getSpritePath().contains("Bishop")){
                addPiece(chessBoard, new BlackBishop(), space.getGridX(), space.getGridY(), this.root);
            }
            if(currentsSelectionGenerator.getSpritePath().contains("Rook")){
                addPiece(chessBoard, new BlackRook(), space.getGridX(), space.getGridY(), this.root);
            }
            if(currentsSelectionGenerator.getSpritePath().contains("Queen")){
                addPiece(chessBoard, new BlackQueen(), space.getGridX(), space.getGridY(), this.root);
            }
            if(currentsSelectionGenerator.getSpritePath().contains("King") && chessBoard.getBlackKing() == null){
                addPiece(chessBoard, new BlackKing(), space.getGridX(), space.getGridY(), this.root);
            }
        }
    }

    public static boolean inAvailableMoves(GridSpace[] availableMoves, Piece piece){
        for(GridSpace space : availableMoves){
            if (space != null && space.getCurrentPiece() == piece) return true;
        }
        return false;
    }
}