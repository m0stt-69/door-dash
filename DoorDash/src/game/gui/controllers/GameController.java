package game.gui.controllers;

import game.engine.Game;
import game.engine.Role;
import game.engine.monsters.Monster;
import game.engine.cells.CardCell;
import game.gui.views.BoardView;
import game.gui.views.CharacterSelectView;
import game.gui.views.StartView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.InputStream;

public class GameController {
    private Stage primaryStage;
    private Game gameEngine;
    private BoardView boardView;

    public GameController(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void showStartScreen() {
        StartView startView = new StartView();
        startView.getInstructionsButton().setOnAction(e -> showInstructions());
        startView.getStartButton().setOnAction(e -> showCharacterSelectionScreen(startView.getSelectedRole()));
        primaryStage.setScene(startView.getScene());
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    private void showCharacterSelectionScreen(Role selectedRole) {
        CharacterSelectView charView = new CharacterSelectView(selectedRole);
        charView.getBackButton().setOnAction(e -> showStartScreen());
        charView.getContinueButton().setOnAction(e -> startGame(selectedRole, charView.getSelectedCharacter()));
        primaryStage.setScene(charView.getScene());
        primaryStage.centerOnScreen();
    }

    private void showInstructions() {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Rules & Regulations");
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #e8e8e8; -fx-border-color: #333; -fx-border-width: 2px;");
        
        ImageView rozView = new ImageView();
        Image rozImg = getMonsterImage("roz");
        if (rozImg != null) {
            rozView.setImage(rozImg);
            rozView.setFitHeight(200);
            rozView.setPreserveRatio(true);
        }

        Label header = new Label("I'm watching you, player. Always watching.");
        header.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        header.setTextFill(Color.DARKGREEN);
        
        Label rules = new Label(
            "1. Roll the dice to navigate the board.\n" +
            "2. Land on Door Cells of your role to gain energy.\n" +
            "3. Powerups provide unique tactical advantages.\n" +
            "4. Reach Cell 99 with 1000 Energy to win the game."
        );
        rules.setWrapText(true);
        rules.setTextAlignment(TextAlignment.CENTER);
        
        Button btn = new Button("Done");
        btn.setOnAction(e -> stage.close());
        layout.getChildren().addAll(rozView, header, rules, btn);
        stage.setScene(new Scene(layout, 400, 480));
        stage.showAndWait();
    }

    private void startGame(Role playerRole, String characterName) {
        try {
            gameEngine = new Game(playerRole);
            gameEngine.getPlayer().setName(characterName);
            
            String[] scarers = {"Sulley", "Randall", "Waternoose", "Roz", "Yeti"};
            String[] laughers = {"Mike", "Celia", "Fungus"};
            String opp = (playerRole == Role.SCARER) ? laughers[(int)(Math.random()*laughers.length)] : scarers[(int)(Math.random()*scarers.length)];
            gameEngine.getOpponent().setName(opp);
            
            boardView = new BoardView(gameEngine);
            boardView.getRollButton().setOnAction(e -> handleRollDice());
            boardView.getPowerupButton().setOnAction(e -> handlePowerup());
            primaryStage.setScene(boardView.getScene());
            primaryStage.centerOnScreen();
        } catch (Exception e) {
            showPopup("Initialization Error", e.getMessage());
        }
    }

    private void handleRollDice() {
        try {
            Monster active = gameEngine.getCurrent();
            Monster opponent = (active == gameEngine.getPlayer()) ? gameEngine.getOpponent() : gameEngine.getPlayer();
            
            int oldPos = active.getPosition();
            int oldOppPos = opponent.getPosition();
            int oldEnergy = active.getEnergy();
            int oldOppEnergy = opponent.getEnergy();
            boolean wasShielded = active.isShielded();
            boolean wasConfused = active.isConfused();
            
            gameEngine.playTurn();
            
            String moveMsg = "Moved from " + oldPos + " to " + active.getPosition();
            if (active == gameEngine.getPlayer()) boardView.setPlayerLog(moveMsg);
            else boardView.setOpponentLog(moveMsg);

            int currentIdx = active.getPosition();
            int row = currentIdx / 10;
            int col = currentIdx % 10;
            if (row % 2 == 1) col = 9 - col;

            if (gameEngine.getBoard().getBoardCells()[row][col] instanceof CardCell) {
                String name = "Card Drawn";
                String effect = "A mysterious effect was applied.";

                if (active.getPosition() == oldOppPos && opponent.getPosition() == oldPos) {
                    name = "Swapper Card";
                    effect = "You swapped positions with your opponent!";
                } else if (active.isShielded() && !wasShielded) {
                    name = "Shield Card";
                    effect = "A protective shield now surrounds you!";
                } else if (active.getPosition() == 0 && oldPos != 0) {
                    name = "Start Over Card";
                    effect = "Back to square one! You've been reset to cell 0.";
                } else if (active.isConfused() && !wasConfused) {
                    name = "Confusion Card";
                    effect = "Everything is backwards! You are now confused.";
                } else if (active.getEnergy() > oldEnergy && opponent.getEnergy() < oldOppEnergy) {
                    name = "Energy Steal Card";
                    effect = "You drained energy from your opponent!";
                }

                handleCardDraw(name, effect);
            }
            
            boardView.updateBoardAndStats(gameEngine);
            checkWinCondition();
        } catch (Exception e) {
            showPopup("Action Error", e.getMessage());
            boardView.updateBoardAndStats(gameEngine);
        }
    }

    private void handlePowerup() {
        try {
            Monster active = gameEngine.getCurrent();
            gameEngine.usePowerup();
            String pwrMsg = "Used Powerup!";
            if (active == gameEngine.getPlayer()) boardView.setPlayerLog(pwrMsg);
            else boardView.setOpponentLog(pwrMsg);
            boardView.updateBoardAndStats(gameEngine);
        } catch (Exception e) {
            showPopup("Powerup Error", e.getMessage());
        }
    }

    private void handleCardDraw(String cardName, String cardEffect) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Card Event");

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #fff3cd; -fx-border-color: #ffeeba; -fx-border-width: 5px; -fx-background-radius: 10;");

        Label nameLabel = new Label("🎴 " + cardName.toUpperCase() + " 🎴");
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        nameLabel.setTextFill(Color.DARKGOLDENROD);

        Label effectLabel = new Label(cardEffect);
        effectLabel.setWrapText(true);
        effectLabel.setTextAlignment(TextAlignment.CENTER);
        effectLabel.setFont(Font.font("Arial", 16));

        Button btn = new Button("Continue");
        btn.setPrefWidth(100);
        btn.setOnAction(e -> stage.close());

        layout.getChildren().addAll(nameLabel, effectLabel, btn);
        stage.setScene(new Scene(layout, 400, 300));
        stage.showAndWait();
    }

    private void checkWinCondition() {
        Monster winner = gameEngine.getWinner();
        if (winner != null) {
            Monster loser = (winner == gameEngine.getPlayer()) ? gameEngine.getOpponent() : gameEngine.getPlayer();
            showGameOverScreen(winner, loser);
        }
    }

    private void showGameOverScreen(Monster winner, Monster loser) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Match Results");
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        
        boolean win = (winner == gameEngine.getPlayer());
        Label title = new Label(win ? "🏆 VICTORY! 🏆" : "❌ DEFEAT... ❌");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setTextFill(win ? Color.GOLDENROD : Color.CRIMSON);
        
        ImageView portrait = new ImageView();
        Image img = getMonsterImage(winner.getName());
        if (img != null) {
            portrait.setImage(img);
            portrait.setFitHeight(200);
            portrait.setPreserveRatio(true);
        }
        
        Label msg = new Label(winner.getName() + " (" + winner.getRole() + ") Wins!\n" +
                              "Final Energy: " + winner.getEnergy() + "\n" +
                              "Opponent Final Energy: " + loser.getEnergy());
        msg.setTextAlignment(TextAlignment.CENTER);
        msg.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        Button btn = new Button("Return to Start Window");
        btn.setOnAction(e -> { stage.close(); showStartScreen(); });
        
        layout.getChildren().addAll(title, portrait, msg, btn);
        stage.setScene(new Scene(layout, 450, 550));
        stage.showAndWait();
    }

    private Image getMonsterImage(String name) {
        String base = "/resources/" + name.toLowerCase();
        String[] ext = {".png", ".jpg", ".jpeg"};
        for (String s : ext) {
            InputStream is = getClass().getResourceAsStream(base + s);
            if (is != null) return new Image(is);
        }
        return null;
    }

    private void showPopup(String title, String msg) {
        Stage s = new Stage();
        s.initModality(Modality.APPLICATION_MODAL);
        s.setTitle(title);
        VBox l = new VBox(15, new Label(msg), new Button("Close"));
        ((Button)l.getChildren().get(1)).setOnAction(e -> s.close());
        l.setAlignment(Pos.CENTER);
        l.setPadding(new Insets(20));
        s.setScene(new Scene(l, 400, 150));
        s.show();
    }
}