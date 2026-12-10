package com.example.final_project;

import java.io.*;
import java.net.*;
import java.util.Date;

import java.io.*;
import java.net.*;
import java.util.Date;

import com.github.bhlangonijr.chesslib.Board;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.stage.Stage;


public class ChessClient extends Application {

    // Indicate whether the player has the turn
    private volatile boolean myTurn = false;

    //Either Black or White
    private String playerColor;

    // Create and initialize a title label
    private Label lblTitle = new Label();

    // Create and initialize a status label
    private Label lblStatus = new Label();

    private DataInputStream fromServer;
    private DataOutputStream toServer;

    // Host name or ip
    private String host = "localhost";

    private BoardView boardView;
    private volatile boolean waiting = true;
    private String moveSelected;

    private String playerUsername;

    @Override // Override the start method in the Application class
    public void start(Stage primaryStage) {

        BorderPane borderPane = new BorderPane();
        boardView = new BoardView();
        boardView.showFen(new Board().getFen());
        boardView.setOnMove(move -> {
            if (myTurn) {
                moveSelected = move;
                myTurn = false;
                lblStatus.setText("Checking if it's a legal move");
                waiting = false;
            }
        });
        borderPane.setCenter(boardView);
        borderPane.setTop(lblTitle);
        borderPane.setBottom(lblStatus);

        Scene scene = new Scene(borderPane, 600, 600);
        primaryStage.setTitle("ChessClient"); // Set the stage title
        primaryStage.setScene(scene); // Place the scene in the stage
        primaryStage.show(); // Display the stage

        // Connect to the server
        connectToServer();

    }

    public void setPlayerUsername(String playerUsername){
        this.playerUsername = playerUsername;
    }

    private void connectToServer() {
        try {
            // Create a socket to connect to the server
            Socket socket = new Socket(host, 8000);

            // Create an input stream to receive data from the server
            fromServer = new DataInputStream(socket.getInputStream());

            // Create an output stream to send data to the server
            toServer = new DataOutputStream(socket.getOutputStream());
        }
        catch (Exception ex) {
            ex.printStackTrace();
            lblStatus.setText("Cannot connect to server");
            return;
        }

        // Control the game on a separate thread
        new Thread(() -> {
            try {

                toServer.writeUTF(playerUsername);

                // Get notification from the server
                playerColor = fromServer.readUTF();

                // Am I player 1 or 2?
                if (playerColor.equals("WHITE")) {
                    Platform.runLater(() -> {
                        lblTitle.setText("Player 1 : WHITE");
                        lblStatus.setText("Waiting for player 2 to join");
                    });

                    // Receive startup notification from the server
                    fromServer.readUTF(); // Whatever read is ignored

                    // The other player has joined
                    Platform.runLater(() ->
                            lblStatus.setText("Player 2 has joined. WHITE start first"));

                    // It is my turn
                    myTurn = true;
                }
                else if (playerColor.equals("BLACK")) {
                    Platform.runLater(() -> {
                        boardView.setFlipped(true);
                        lblTitle.setText("Player 2 : BLACK");
                        lblStatus.setText("Waiting for player 1 to move");
                    });
                    receiveOpponentMove();
                    gameContinue();
                }

                while(true){
                    waitForPlayerAction();
                    sendMove(moveSelected);
                    if(willReceiveInfoFromServer()){

                        if(!receiveBoardUpdate()){
                            break;
                        }
                        if(!receiveBoardUpdate()){
                            break;
                        }

                        myTurn = true;
                        Platform.runLater(() -> lblStatus.setText("Your turn"));
                    }
                }
            }
            catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private void waitForPlayerAction() throws InterruptedException {
        while (waiting) {
            Thread.sleep(100);
        }

        waiting = true;
    }

    /** Send this player's move to the server */
    private void sendMove(String message) throws IOException {
        toServer.writeUTF(message); // Send the selected rown
    }

    private void receiveOpponentMove() throws IOException{
        receiveNewFen();
        myTurn = true;
        Platform.runLater(() -> lblStatus.setText("Your turn"));

    }

    private void receiveNewFen() throws IOException{
        String newFen = fromServer.readUTF();
        Platform.runLater(() -> boardView.showFen(newFen));
    }

    private void receiveGameResult() throws IOException{
        String result = fromServer.readUTF();
        Platform.runLater(() -> lblStatus.setText(result));
    }

    private boolean receiveBoardUpdate() throws IOException{

        receiveNewFen();

        if(!gameContinue()){
            receiveGameResult();
            myTurn = false;
            return false;
        }
        return true;
    }

    private boolean gameContinue() throws IOException {
        // Receive game status
        String status = fromServer.readUTF();

        if (status.equals("STOP")) {
            return false;
        }
        else {
            return true;
        }
    }

    /** Receive info from the server */
    private boolean willReceiveInfoFromServer() throws IOException {
        // Receive game status
        String status = fromServer.readUTF();

        if (status.equals("ILLEGAL")) {
            // Player 1 won, stop playing
            Platform.runLater(() -> lblStatus.setText("Illegal move"));
            myTurn = true;
            return false;
        }
        else {
            Platform.runLater(() -> lblStatus.setText("Waiting for the other player to move"));
            myTurn = false;
            return true;
        }
    }


    public static void main(String[] args){
        launch(args);
    }
}
