package com.example.final_project;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Square;
import java.util.function.Consumer;
import javafx.scene.layout.GridPane;

public class BoardView extends GridPane 
{
    private final SquareView[][] squares = new SquareView[8][8];
    private SquareView selected = null;
    private Consumer<String> onMove;

    public BoardView() 
    {
        for (int row = 0; row < 8; row++) 
        {
            for (int col = 0; col < 8; col++) 
            {
                squares[row][col] = new SquareView(row, col);
                add(squares[row][col], col, row);
                SquareView square = squares[row][col];
                square.setOnMouseClicked(e -> squareClicked(square));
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
            }
        }
    }

    private void squareClicked(SquareView square){
        if(selected == null){
            selected = square;
            selected.setHighLighted(true);
        }
        else{
            String firstSquare = selected.squareName();
            String secondSquare = square.squareName();
            String move = firstSquare + secondSquare;
            if(onMove != null){
                onMove.accept(move);
            }
            selected.setHighLighted(false);
            selected = null;
        }
    }

    public void showFen(String fen) 
    {
        clearAll();
        Board board = new Board();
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
                    squares[row][col].setPiece(piece.getFanSymbol());
                }

            }
        }
    }
}