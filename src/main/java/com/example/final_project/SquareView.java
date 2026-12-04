package com.example.final_project;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class SquareView extends StackPane 
{
    public static final int SIZE = 70;
    private static final String LIGHT = "#f0d9b5";
    private static final String DARK = "#b58863";
    private static final String HIGHLIGHTED = "#fdfd96";

    private final int row;   
    private final int col; 
    private final Text pieceLabel = new Text();

    public SquareView(int row, int col) 
    {
        this.row = row;
        this.col = col;
        setPrefSize(SIZE, SIZE);
        setStyle("-fx-background-color: " + (isLight() ? LIGHT:DARK) + ";");
        getChildren().add(pieceLabel);

        if (col == 0) addCoordinate(String.valueOf(8 - row), Pos.TOP_LEFT);
        if (row == 7) addCoordinate(String.valueOf((char) ('a' + col)), Pos.BOTTOM_RIGHT);
    }

    private void addCoordinate(String text, Pos corner)
    {
        Text label = new Text(text);
        label.setFont(Font.font(12));
        label.setFill(Color.web(isLight() ? DARK : LIGHT));
        label.setMouseTransparent(true);
        StackPane.setAlignment(label, corner);
        StackPane.setMargin(label, new Insets(3));
        getChildren().add(label);
    }

    public boolean isLight()
    {
        return (row + col) % 2 == 0;
    }

    public String squareName() {
        return "" + (char) ('a' + col) + (8 - row);
    }

    public int getRow() 
    { 
        return row; 
    }

    public int getCol()
    { 
        return col;
    }

    public void setHighLighted(boolean isTrue){
        if(isTrue){
            setStyle("-fx-background-color: " + HIGHLIGHTED + ";");
        }
        else{
            if(isLight()){
                setStyle("-fx-background-color: " + LIGHT + ";");
            }
            else{
                setStyle("-fx-background-color: " + DARK + ";");
            }
        }
    }

    public void setPiece(String glyph)
    { 
        pieceLabel.setText(glyph);
        pieceLabel.setFont(Font.font(30));
    }

    public void clearPiece() 
    { 
        pieceLabel.setText("");
    }

    // next -> piece size, font, and color implementation
}