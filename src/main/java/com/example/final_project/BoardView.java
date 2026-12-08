package com.example.final_project;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import java.util.function.Consumer;
import javafx.scene.layout.GridPane;

public class BoardView extends GridPane 
{
    private final SquareView[][] squares = new SquareView[8][8];
    private SquareView selected = null;
    private Consumer<String> onMove;
    private final Board board = new Board();
    private boolean flipped = false;

    public BoardView() 
    {
        for (int row = 0; row < 8; row++) 
        {
            for (int col = 0; col < 8; col++) 
            {
                squares[row][col] = new SquareView(row, col);
                SquareView square = squares[row][col];
                square.setOnMouseClicked(e -> squareClicked(square));
            }
        }
        layoutSquares();

    }

    public void setFlipped(boolean flipped){
        this.flipped = flipped;
        layoutSquares();
    }

    private void layoutSquares(){
        getChildren().clear();
        for(int row = 0; row < 8; row++){
            for(int col = 0; col < 8; col++){
                int screenRow = flipped ? 7 - row : row;
                int screenCol = flipped ? 7 - col : col;
                add(squares[row][col], screenCol, screenRow);
                squares[row][col].showCoordinates(screenCol == 0, screenRow == 7);
            }
        }
    }

    public void setOnMove(Consumer<String> onMove){
        this.onMove = onMove;
    }

    public SquareView getSquare(int row, int col) 
    {
        return squares[row][col];
    }

    public void clearAll() 
    {
        for (SquareView[] rank : squares) 
        {
            for (SquareView square : rank) 
            {
                square.clearPiece();
                square.setMoveTarget(false);
            }
        }
    }

    private void squareClicked(SquareView square){
        if(selected == null){
            if(!square.hasPiece()){
                return;
            }
            selected = square;
            selected.setHighLighted(true);
            showLegalTargets(true);
        }
        else{
            showLegalTargets(false);
            selected.setHighLighted(false);
            if(square != selected && onMove != null){
                onMove.accept(selected.squareName() + square.squareName());
            }
            selected = null;
        }
    }

    private void showLegalTargets(boolean on){
        String from = selected.squareName().toUpperCase();
        for(Move move : board.legalMoves()){
            if(move.getFrom().name().equals(from)){
                Square to = move.getTo();
                squares[7 - to.getRank().ordinal()][to.getFile().ordinal()].setMoveTarget(on);
            }
        }
    }

    public void showFen(String fen) 
    {
        if(selected != null){
            selected.setHighLighted(false);
            selected = null;
        }
        clearAll();
        board.loadFromFen(fen);

        String squareName = "";
        for (int row = 0; row < 8; row++)
        {
            for (int col = 0; col < 8; col++)
            {
                squareName = "" + (char) ('A' + col) + (8 - row);
                Square square = Square.valueOf(squareName);
                Piece piece = board.getPiece(square);
                if(piece != Piece.NONE){
                    String symbol = piece.getFenSymbol();
                    String name = (Character.isUpperCase(symbol.charAt(0)) ? "w" : "b") + symbol.toUpperCase();
                    squares[row][col].setPiece(piece.getFanSymbol(), name);
                }

            }
        }
    }
}