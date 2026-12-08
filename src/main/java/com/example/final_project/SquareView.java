package com.example.final_project;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class SquareView extends StackPane 
{
    public static final int SIZE = 70;
    private static final String LIGHT = "#f0d9b5";
    private static final String DARK = "#b58863";
    private static final String HIGHLIGHTED = "#fdfd96";
    private static final int PIECE_SIZE = 70;
    private static final Map<String, Image> IMAGES = new HashMap<>();

    private final int row;   
    private final int col; 
    private final Text pieceLabel = new Text();
    private final Circle moveDot = new Circle();
    private final ImageView pieceImage = new ImageView();
    private final Text rankLabel;
    private final Text fileLabel;

    public SquareView(int row, int col) 
    {
        this.row = row;
        this.col = col;
        setPrefSize(SIZE, SIZE);
        setStyle("-fx-background-color: " + (isLight() ? LIGHT:DARK) + ";");
        getChildren().add(pieceLabel);
        pieceImage.setFitWidth(PIECE_SIZE);
        pieceImage.setFitHeight(PIECE_SIZE);
        pieceImage.setPreserveRatio(true);
        pieceImage.setSmooth(true);
        pieceImage.setMouseTransparent(true);
        getChildren().add(pieceImage);
        moveDot.setMouseTransparent(true);
        moveDot.setVisible(false);
        getChildren().add(moveDot);

        rankLabel = createCoordinate(String.valueOf(8 - row), Pos.TOP_LEFT);
        fileLabel = createCoordinate(String.valueOf((char) ('a' + col)), Pos.BOTTOM_RIGHT);
    }

    private Text createCoordinate(String text, Pos corner)
    {
        Text label = new Text(text);
        label.setFont(Font.font(12));
        label.setFill(Color.web(isLight() ? DARK : LIGHT));
        label.setMouseTransparent(true);
        StackPane.setAlignment(label, corner);
        StackPane.setMargin(label, new Insets(3));
        label.setVisible(false);
        getChildren().add(label);
        return label;
    }

    public void showCoordinates(boolean rank, boolean file)
    {
        rankLabel.setVisible(rank);
        fileLabel.setVisible(file);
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

    public boolean hasPiece()
    {
        return !pieceLabel.getText().isEmpty() || pieceImage.getImage() != null;
    }

    public void setMoveTarget(boolean on)
    {
        moveDot.setVisible(on);
        if (!on) return;
        if (hasPiece())
        {
            moveDot.setRadius(32);
            moveDot.setFill(Color.TRANSPARENT);
            moveDot.setStroke(Color.rgb(0, 0, 0, 0.3));
            moveDot.setStrokeWidth(4);
        }
        else
        {
            moveDot.setRadius(11);
            moveDot.setFill(Color.rgb(0, 0, 0, 0.25));
            moveDot.setStroke(null);
        }
    }

    public void setPiece(String glyph, String imageName)
    {
        Image image = loadImage(imageName);
        if (image == null)
        {
            setPiece(glyph);
            return;
        }
        pieceLabel.setText("");
        pieceImage.setImage(image);
    }

    private static Image loadImage(String name)
    {
        if (!IMAGES.containsKey(name))
        {
            Image image = null;
            String path = "/com/example/final_project/pieces/" + name + ".png";
            try (InputStream in = SquareView.class.getResourceAsStream(path))
            {
                if (in != null) image = new Image(in);
            }
            catch (Exception e)
            {
                image = null;
            }
            IMAGES.put(name, image);
        }
        return IMAGES.get(name);
    }

    public void setPiece(String glyph)
    { 
        pieceImage.setImage(null);
        pieceLabel.setText(glyph);
        pieceLabel.setFont(Font.font(30));
    }

    public void clearPiece() 
    { 
        pieceLabel.setText("");
        pieceImage.setImage(null);
    }

    // next -> piece size, font, and color implementation
}