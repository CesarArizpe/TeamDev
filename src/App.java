import java.io.FileNotFoundException;

import includes.chessBoard.ChessBoard;
import includes.chessPieces.BlackBishop;
import includes.chessPieces.BlackKing;
import includes.chessPieces.BlackKnight;
import includes.chessPieces.BlackPawn;
import includes.chessPieces.BlackQueen;
import includes.chessPieces.BlackRook;
import includes.chessPieces.Piece;
import includes.chessPieces.SelectionManager;
import includes.chessPieces.WhiteBishop;
import includes.chessPieces.WhiteKing;
import includes.chessPieces.WhiteKnight;
import includes.chessPieces.WhitePawn;
import includes.chessPieces.WhiteQueen;
import includes.chessPieces.WhiteRook;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/** Standard two-player chess application. */
public class App extends Application {
    private static final int WIDTH = 900;
    private static final int HEIGHT = 850;

    @Override
    public void start(Stage stage) throws FileNotFoundException {
        stage.setTitle("ChessApp");
        stage.setResizable(false);

        Pane root = new Pane();
        root.setPrefSize(WIDTH, HEIGHT);
        root.setStyle("-fx-background-color: #252525;");

        ChessBoard board = new ChessBoard(20, HEIGHT / 2 - 256);
        SelectionManager selectionManager = new SelectionManager(board, root, false);
        selectionManager.drawGrid(board, root);

        // Black back rank and pawns.
        add(selectionManager, board, new BlackRook(), 0, 0, root);
        add(selectionManager, board, new BlackKnight(), 1, 0, root);
        add(selectionManager, board, new BlackBishop(), 2, 0, root);
        add(selectionManager, board, new BlackQueen(), 3, 0, root);
        add(selectionManager, board, new BlackKing(), 4, 0, root);
        add(selectionManager, board, new BlackBishop(), 5, 0, root);
        add(selectionManager, board, new BlackKnight(), 6, 0, root);
        add(selectionManager, board, new BlackRook(), 7, 0, root);
        for (int x = 0; x < 8; x++) add(selectionManager, board, new BlackPawn(), x, 1, root);

        // White pawns and back rank.
        for (int x = 0; x < 8; x++) add(selectionManager, board, new WhitePawn(), x, 6, root);
        add(selectionManager, board, new WhiteRook(), 0, 7, root);
        add(selectionManager, board, new WhiteKnight(), 1, 7, root);
        add(selectionManager, board, new WhiteBishop(), 2, 7, root);
        add(selectionManager, board, new WhiteQueen(), 3, 7, root);
        add(selectionManager, board, new WhiteKing(), 4, 7, root);
        add(selectionManager, board, new WhiteBishop(), 5, 7, root);
        add(selectionManager, board, new WhiteKnight(), 6, 7, root);
        add(selectionManager, board, new WhiteRook(), 7, 7, root);

        Label title = new Label("CHESS");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("Arial", 26));
        title.setLayoutX(572);
        title.setLayoutY(55);

        Label instructions = new Label("Select a piece, then select\na highlighted destination.");
        instructions.setTextFill(Color.LIGHTGRAY);
        instructions.setFont(Font.font("Arial", 14));
        instructions.setLayoutX(572);
        instructions.setLayoutY(100);

        Label status = new Label("White to move");
        status.setTextFill(Color.WHITE);
        status.setFont(Font.font("Arial", 17));
        status.setWrapText(true);
        status.setPrefWidth(300);
        status.setLayoutX(572);
        status.setLayoutY(170);
        status.setPadding(new Insets(8));
        status.setStyle("-fx-background-color: #3b3b3b; -fx-background-radius: 5;");

        Button claimDraw = new Button("Claim draw (50-move / repetition)");
        claimDraw.setLayoutX(572);
        claimDraw.setLayoutY(230);
        claimDraw.setOnAction(event -> board.claimDraw());
        claimDraw.setDisable(true);

        Label rules = new Label("Rules enabled\n\n• Check and checkmate\n• Stalemate and dead positions\n• Castling\n• En passant\n• Pawn promotion\n• 50/75-move rules\n• Threefold/fivefold repetition");
        rules.setTextFill(Color.LIGHTGRAY);
        rules.setFont(Font.font("Arial", 13));
        rules.setLayoutX(580);
        rules.setLayoutY(270);

        root.getChildren().addAll(title, instructions, status, claimDraw, rules);
        root.getChildren().add(selectionManager.getOverlay());
        board.setStatusListener(message -> {
            status.setText(message);
            claimDraw.setDisable(!board.canClaimDraw());
        });
        board.startRulesGame();

        Scene scene = new Scene(root, WIDTH, HEIGHT, Color.GREY);
        stage.setScene(scene);
        stage.show();
    }

    private static void add(SelectionManager manager, ChessBoard board, Piece piece,
                            int x, int y, Pane root) {
        manager.addPiece(board, piece, x, y, root);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
