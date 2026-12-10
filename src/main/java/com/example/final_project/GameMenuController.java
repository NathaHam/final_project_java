
package com.example.final_project;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class GameMenuController {

    @FXML
    private Label lblUsername;

    @FXML
    private Label lblStatus;

    @FXML
    private ListView<String> lstAvailableGames;

    private User currentUser;

    private final ObservableList<String> availableGames = FXCollections.observableArrayList();

    public void setUser(User user) {
        currentUser = user;

        lblUsername.setText("Welcome, " + user.getUsername());
        refreshGames();
    }

    @FXML
    private void refreshGames() {

        try {
            availableGames.clear();

            List<String> games = ChessStorage.getAvailableGames();

            availableGames.addAll(games);

            lstAvailableGames.setItems(availableGames);

            if (games.isEmpty()) {
                lblStatus.setText("No available games. Create a new game!");
            } else {
                lblStatus.setText(
                        games.size() + " available game(s)"
                );
            }

        } catch (SQLException e) {
            lblStatus.setText("Could not load available games.");
            e.printStackTrace();
        }
    }


    @FXML
    private void createGame() {
        try {
            int gameId = ChessStorage.createWaitingGame(currentUser.getUsername());

            if (gameId > 0) {

                lblStatus.setText("Game created! Waiting for an opponent...");

                startChessClient();
                refreshGames();
            }

        } catch (SQLException e) {
            lblStatus.setText("Could not create game.");
            e.printStackTrace();
            showMessage("Database Error", e.getMessage());
        }
    }

    @FXML
    private void joinGame() {

        String selectedGame = lstAvailableGames.getSelectionModel()
                .getSelectedItem();

        if (selectedGame == null) {
            showMessage(
                    "No Game Selected",
                    "Please select a game from the available games list."
            );
            return;
        }

        try {
            int gameId = Integer.parseInt(selectedGame.substring(selectedGame.indexOf(":") + 1, selectedGame.indexOf("|")).trim());

            boolean joined = ChessStorage.joinWaitingGame(
                    gameId,
                    currentUser.getUsername()
            );

            if (!joined) {
                showMessage("Game Unavailable", "This game is no longer available."
                );

                refreshGames();
                return;
            }

            startChessClient();

        } catch (SQLException e) {
            lblStatus.setText("Could not join game.");
            e.printStackTrace();
        }
    }

    private void startChessClient() {

        try {

            ChessClient client = new ChessClient();
            client.setPlayerUsername(currentUser.getUsername());

            client.start(new Stage());
        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Connection Error", "Could not open chess game."
            );
        }
    }

    @FXML
    private void backToProfile() {

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("profile-view.fxml"));

            Scene scene = new Scene(loader.load());

            ProfileController controller = loader.getController();

            controller.setUser(currentUser);

            Stage stage = (Stage) lblUsername.getScene().getWindow();

            stage.setScene(scene);
            stage.setTitle("Chess - Player Profile");
            stage.setWidth(700);
            stage.setHeight(650);
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
