package game.gui.controllers;

import game.engine.Board;
import game.engine.Game;
import game.engine.Role;
import game.engine.cells.Cell;
import game.engine.cells.ConveyorBelt;
import game.engine.exceptions.GameActionException;
import game.engine.monsters.Monster;
import game.gui.views.BoardView;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Random;

public class GameController {
    private Stage primaryStage;
    private Game gameEngine;
    private BoardView boardView;
    private String selectedCharName = null;
    private Color selectedCharColor = Color.BLACK;

    private double xOffset = 0;
    private double yOffset = 0;

    public GameController(Stage primaryStage) {
        this.primaryStage = primaryStage;
        setupConsoleRedirection();
    }

    private void setupConsoleRedirection() {
        PrintStream originalOut = System.out;
        OutputStream interceptor = new OutputStream() {
            private StringBuilder sb = new StringBuilder();

            @Override
            public void write(int b) {
                originalOut.write(b);
                if (b == '\n') {
                    final String text = sb.toString();
                    Platform.runLater(() -> {
                        if (boardView != null) {
                            boardView.logAction(text);
                        }
                    });
                    sb.setLength(0);
                } else if (b != '\r') {
                    sb.append((char) b);
                }
            }
        };
        System.setOut(new PrintStream(interceptor, true));
    }

    private HBox buildTitleBar(Stage stage, String titleText, String colorHex) {
        HBox titleBar = new HBox();
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.setPadding(new Insets(8, 12, 8, 12));
        titleBar.setStyle("-fx-background-color: #0a1114; -fx-border-color: " + colorHex + "; -fx-border-width: 0 0 1px 0;");

        Label icon = new Label("M");
        icon.setStyle("-fx-text-fill: #00E676; -fx-font-weight: bold; -fx-font-size: 15px; -fx-font-family: 'Impact'; -fx-padding: 0 8 0 0;");

        Label title = new Label(titleText);
        title.setStyle("-fx-text-fill: " + colorHex + "; -fx-font-weight: bold; -fx-font-size: 13px; -fx-font-family: 'Arial';");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("X");
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #A0A0A0; -fx-font-weight: bold; -fx-cursor: hand; -fx-font-size: 13px;");
        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle("-fx-background-color: #FF5252; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-font-size: 13px; -fx-background-radius: 50%;"));
        closeBtn.setOnMouseExited(e -> closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #A0A0A0; -fx-font-weight: bold; -fx-cursor: hand; -fx-font-size: 13px;"));
        closeBtn.setOnAction(e -> stage.close());

        titleBar.getChildren().addAll(icon, title, spacer, closeBtn);

        titleBar.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });
        titleBar.setOnMouseDragged(event -> {
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });

        return titleBar;
    }

    public void showStartScreen() {
        VBox layout = new VBox(25);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f2027, #203a43, #2c5364);");

        Label mainTitle = new Label("MONSTERS, INC.");
        mainTitle.setStyle("-fx-font-size: 46px; -fx-font-weight: bold; -fx-font-family: 'Impact'; -fx-text-fill: #00E676; -fx-effect: dropshadow(gaussian, rgba(0,230,118,0.6), 15, 0, 0, 0);");
        
        Label subTitle = new Label("SCARER VS LAUGHER");
        subTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #00B0FF; -fx-letter-spacing: 2px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 5, 0, 0, 3);");

        VBox titleBox = new VBox(0, mainTitle, subTitle);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(0, 0, 10, 0));

        ComboBox<Role> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(Role.SCARER, Role.LAUGHER);
        roleCombo.setPromptText("Choose Your Team");
        roleCombo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 10px; -fx-padding: 2px;");

        HBox characterBox = new HBox(20);
        characterBox.setAlignment(Pos.CENTER);
        characterBox.setPrefHeight(160);

        Label selectionLabel = new Label("Awaiting Roster Selection...");
        selectionLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #A0A0A0; -fx-font-style: italic;");

        roleCombo.setOnAction(e -> {
            characterBox.getChildren().clear();
            selectedCharName = null;
            selectionLabel.setText("Select your Monster");
            selectionLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

            String[] chars = roleCombo.getValue() == Role.SCARER 
                ? new String[]{"sulley", "randall", "waternoose", "yeti"} 
                : new String[]{"mike", "celia", "roz", "fungus"};

            for (String cName : chars) {
                VBox card = new VBox(10);
                card.setAlignment(Pos.CENTER);
                card.setPadding(new Insets(15));
                
                String baseStyle = "-fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 15; -fx-border-color: rgba(255,255,255,0.1); -fx-border-radius: 15; -fx-border-width: 2px; -fx-cursor: hand;";
                String hoverStyle = "-fx-background-color: rgba(255,255,255,0.15); -fx-background-radius: 15; -fx-border-color: #00B0FF; -fx-border-radius: 15; -fx-border-width: 2px; -fx-cursor: hand; -fx-scale-x: 1.05; -fx-scale-y: 1.05;";
                String selectedStyle = "-fx-background-color: rgba(0,230,118,0.15); -fx-background-radius: 15; -fx-border-color: #00E676; -fx-border-radius: 15; -fx-border-width: 3px; -fx-effect: dropshadow(gaussian, rgba(0,230,118,0.5), 15, 0, 0, 0); -fx-scale-x: 1.1; -fx-scale-y: 1.1;";

                card.setStyle(baseStyle);
                
                ImageView img = new ImageView(new Image("file:src/resources/" + cName + ".png"));
                img.setFitWidth(80); img.setFitHeight(80);
                
                Label nameLbl = new Label(cName.substring(0, 1).toUpperCase() + cName.substring(1));
                nameLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
                nameLbl.setTextFill(getCharColor(cName));
                
                card.getChildren().addAll(img, nameLbl);
                
                card.setOnMouseEntered(ev -> {
                    if (!nameLbl.getText().equals(selectedCharName)) {
                        card.setStyle(hoverStyle);
                    }
                });
                card.setOnMouseExited(ev -> {
                    if (!nameLbl.getText().equals(selectedCharName)) {
                        card.setStyle(baseStyle);
                    }
                });

                card.setOnMouseClicked(ev -> {
                    characterBox.getChildren().forEach(n -> n.setStyle(baseStyle)); 
                    card.setStyle(selectedStyle); 
                    selectedCharName = nameLbl.getText();
                    selectedCharColor = (Color) nameLbl.getTextFill();
                    selectionLabel.setText("Selected: " + selectedCharName);
                    selectionLabel.setTextFill(selectedCharColor);
                    selectionLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 3, 0, 0, 2);");
                });
                characterBox.getChildren().add(card);
            }
        });

        HBox menuBtns = new HBox(20);
        menuBtns.setAlignment(Pos.CENTER);
        menuBtns.setPadding(new Insets(10, 0, 0, 0));

        Button instructBtn = new Button("Instructions");
        Button startBtn = new Button("Enter the Floor");

        String btnBase = "-fx-background-color: #1f4037; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12 30 12 30; -fx-background-radius: 25; -fx-border-color: #99f2c8; -fx-border-radius: 25; -fx-border-width: 2px; -fx-cursor: hand;";
        String btnHover = "-fx-background-color: #99f2c8; -fx-text-fill: #1f4037; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12 30 12 30; -fx-background-radius: 25; -fx-border-color: white; -fx-border-radius: 25; -fx-border-width: 2px; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(153,242,200,0.6), 10, 0, 0, 0);";

        instructBtn.setStyle(btnBase);
        startBtn.setStyle(btnBase);

        instructBtn.setOnMouseEntered(e -> instructBtn.setStyle(btnHover));
        instructBtn.setOnMouseExited(e -> instructBtn.setStyle(btnBase));
        startBtn.setOnMouseEntered(e -> startBtn.setStyle(btnHover));
        startBtn.setOnMouseExited(e -> startBtn.setStyle(btnBase));

        instructBtn.setOnAction(e -> showInstructions());
        
        startBtn.setOnAction(e -> {
            if (roleCombo.getValue() == null || selectedCharName == null) {
                showPopup("Selection Missing", "Pick a team and a monster to begin!");
                return;
            }
            try { initGame(roleCombo.getValue()); } catch (IOException ex) { }
        });

        menuBtns.getChildren().addAll(instructBtn, startBtn);

        layout.getChildren().addAll(titleBox, roleCombo, characterBox, selectionLabel, menuBtns);
        primaryStage.setScene(new Scene(layout, 700, 550));
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    private void showInstructions() {
        Stage s = new Stage();
        s.initModality(Modality.APPLICATION_MODAL);
        s.initStyle(StageStyle.UNDECORATED); 

        ImageView rozImg = new ImageView(new Image("file:src/resources/roz.png"));
        rozImg.setFitWidth(90);
        rozImg.setFitHeight(90);

        Label quote = new Label("\"I'm watching you, Player. Always watching...\"");
        quote.setStyle("-fx-font-style: italic; -fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #00E676;");

        // Rules Section
        Label rulesTitle = new Label("📌 HOW TO WIN");
        rulesTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #FFD700;"); // Gold
        Label rules = new Label("Reach cell 99 with 1000+ Energy.\nRed cells are Scarer Doors, Blue cells are Laugher Doors.");
        rules.setWrapText(true);
        rules.setStyle("-fx-font-size: 13px; -fx-text-fill: #E0E0E0; -fx-text-alignment: center; -fx-alignment: center;");
        VBox rulesBox = new VBox(5, rulesTitle, rules);
        rulesBox.setAlignment(Pos.CENTER);

        // Cards Section
        Label cardsTitle = new Label("🃏 THE CARDS");
        cardsTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #00B0FF;"); // Blue
        Label cards = new Label(
            "• Swapper: Swaps your position with the opponent.\n" +
            "• Start Over: Sends a target back to the start (Cell 0).\n" +
            "• Shield: Blocks the next negative energy loss.\n" +
            "• Energy Steal: Siphons energy from the opponent.\n" +
            "• Confusion: Temporarily swaps your Role (Scarer ↔ Laugher)."
        );
        cards.setStyle("-fx-font-size: 13px; -fx-text-fill: #E0E0E0; -fx-line-spacing: 3px;");
        VBox cardsBox = new VBox(5, cardsTitle, cards);
        cardsBox.setAlignment(Pos.CENTER_LEFT);

        // Powerups Section
        Label powerTitle = new Label("⚡ POWERUPS (Cost: 500 Energy)");
        powerTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #FF5252;"); // Red
        Label powerups = new Label(
            "Click the 'Powerup' button before rolling to activate!\n\n" +
            "• Dynamo: Double Energy (Next door gain is doubled)\n" +
            "• Dasher: Momentum Rush (Move twice in one turn)\n" +
            "• MultiTasker: Focus Mode (Enhanced tile effects)\n" +
            "• Schemer: Dodge (Evade negative tile effects)"
        );
        powerups.setStyle("-fx-font-size: 13px; -fx-text-fill: #E0E0E0; -fx-line-spacing: 3px;");
        VBox powerBox = new VBox(5, powerTitle, powerups);
        powerBox.setAlignment(Pos.CENTER_LEFT);

        // Put Cards and Powerups side-by-side
        HBox infoBox = new HBox(30, cardsBox, powerBox);
        infoBox.setAlignment(Pos.TOP_CENTER);
        infoBox.setPadding(new Insets(10, 0, 10, 0));

        Button b = new Button("Understood");
        String bBase = "-fx-background-color: #1f4037; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 8 25 8 25; -fx-background-radius: 15; -fx-border-color: #99f2c8; -fx-border-radius: 15; -fx-cursor: hand;";
        String bHover = "-fx-background-color: #99f2c8; -fx-text-fill: #1f4037; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 8 25 8 25; -fx-background-radius: 15; -fx-border-color: white; -fx-border-radius: 15; -fx-cursor: hand;";
        
        b.setStyle(bBase);
        b.setOnMouseEntered(e -> b.setStyle(bHover));
        b.setOnMouseExited(e -> b.setStyle(bBase));
        b.setOnAction(e -> s.close());

        VBox content = new VBox(15, rozImg, quote, rulesBox, infoBox, b);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(20));

        VBox root = new VBox();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f2027, #203a43, #2c5364); -fx-border-color: #00B0FF; -fx-border-width: 2px;");
        root.getChildren().addAll(buildTitleBar(s, "Official Paperwork", "#00B0FF"), content);

        s.setScene(new Scene(root, 750, 480));
        s.showAndWait();
    }

    private void initGame(Role playerRole) throws IOException {
        gameEngine = new Game(playerRole);
        gameEngine.getPlayer().setName(selectedCharName + " (You)");
        
        Role opponentRole = (playerRole == Role.SCARER) ? Role.LAUGHER : Role.SCARER;
        String[] oppChars = (opponentRole == Role.SCARER) 
            ? new String[]{"Sulley", "Randall", "Waternoose", "Yeti"} 
            : new String[]{"Mike", "Celia", "Roz", "Fungus"};
        String opponentCharName = oppChars[new Random().nextInt(oppChars.length)];
        Color opponentColor = getCharColor(opponentCharName);
        gameEngine.getOpponent().setName(opponentCharName + " (Opponent)");

        boardView = new BoardView(selectedCharName, opponentCharName, selectedCharColor, opponentColor);
        setupActions();
        refreshBoard();
        primaryStage.setScene(boardView.getScene());
        primaryStage.centerOnScreen();
    }

    private Color getCharColor(String name) {
        switch (name.toLowerCase()) {
            case "sulley": return Color.DARKCYAN;
            case "randall": return Color.PURPLE;
            case "waternoose": return Color.GRAY;
            case "yeti": return Color.BLACK;
            case "mike": return Color.LIMEGREEN;
            case "celia": return Color.MAGENTA;
            case "roz": return Color.DARKRED;
            case "fungus": return Color.ORANGERED;
            default: return Color.BLACK;
        }
    }

    private void setupActions() {
        boardView.getPowerupButton().setOnAction(e -> {
            try {
                gameEngine.usePowerup();
                refreshBoard();
            } catch (GameActionException ex) {
                showPopup("Exception", ex.getMessage());
            }
        });
        
        boardView.getRollButton().setOnAction(e -> executeTurn());

        // --- WIRED UP TEST BUTTONS HERE ---
        boardView.getDebugWinButton().setOnAction(e -> {
            triggerWinScreen(gameEngine.getPlayer()); 
        });
        
        boardView.getDebugLoseButton().setOnAction(e -> {
            triggerWinScreen(gameEngine.getOpponent()); 
        });
    }

    private void executeTurn() {
        try {
            boardView.logAction("\n-----------------------");
            Monster m = gameEngine.getCurrent();
            int oldPos = m.getPosition();
            
            Cell[][] cells = null;
            Object topCardBefore = null;

            try {
                java.lang.reflect.Field bf = Game.class.getDeclaredField("board");
                bf.setAccessible(true);
                Board b = (Board) bf.get(gameEngine);
                
                java.lang.reflect.Field cf = Board.class.getDeclaredField("boardCells");
                cf.setAccessible(true);
                cells = (Cell[][]) cf.get(b);

                java.lang.reflect.Field cardsField = Board.class.getDeclaredField("cards");
                cardsField.setAccessible(true);
                java.util.ArrayList<?> cardsList = (java.util.ArrayList<?>) cardsField.get(null);
                if (cardsList != null && !cardsList.isEmpty()) {
                    topCardBefore = cardsList.get(0);
                }
            } catch (Exception e) {}

            String cardNameStr = "Mystery Card";
            String cardDescStr = "An unknown magical effect was triggered.";
            if (topCardBefore != null) {
                try {
                    java.lang.reflect.Method mName = topCardBefore.getClass().getMethod("getName");
                    java.lang.reflect.Method mDesc = topCardBefore.getClass().getMethod("getDescription");
                    cardNameStr = (String) mName.invoke(topCardBefore);
                    cardDescStr = (String) mDesc.invoke(topCardBefore);
                } catch (Exception ex) {
                    cardNameStr = topCardBefore.getClass().getSimpleName().replace("Card", " Card");
                }
            }

            gameEngine.playTurn();
            int newPos = m.getPosition();
            
            Object topCardAfter = null;
            try {
                java.lang.reflect.Field cardsField = Board.class.getDeclaredField("cards");
                cardsField.setAccessible(true);
                java.util.ArrayList<?> cardsList = (java.util.ArrayList<?>) cardsField.get(null);
                if (cardsList != null && !cardsList.isEmpty()) {
                    topCardAfter = cardsList.get(0);
                }
            } catch (Exception e) {}

            boolean cardDrawn = (topCardBefore != null && topCardBefore != topCardAfter);

            boolean hitBelt = false;
            int beltPos = -1;

            if (cells != null && oldPos != newPos) {
                for (int roll = 1; roll <= 6; roll++) {
                    int checkPos = oldPos + roll;
                    if (checkPos > 99) continue;

                    int bRow = checkPos / 10;
                    int bCol = (bRow % 2 == 0) ? (checkPos % 10) : (9 - (checkPos % 10));

                    Cell c = cells[bRow][bCol];
                    if (c instanceof ConveyorBelt) {
                        try {
                            java.lang.reflect.Field shiftField = ConveyorBelt.class.getDeclaredField("shift");
                            shiftField.setAccessible(true);
                            int shift = (int) shiftField.get(c);

                            if (checkPos + shift == newPos) {
                                hitBelt = true;
                                beltPos = checkPos;
                                break; 
                            }
                        } catch (Exception ex) {
                            hitBelt = true;
                            beltPos = checkPos;
                        }
                    }
                }
            }

            refreshBoard();

            if (cardDrawn) {
                boardView.logAction(m.getName() + " landed on a CARD CELL!");
                showCardPopup(m.getName(), cardNameStr, cardDescStr);
            } else if (hitBelt) {
                boardView.logAction(m.getName() + " rolled and landed on a CONVEYOR BELT at cell " + beltPos + "!");
                boardView.logAction(">> The belt rapidly moved them to cell " + newPos + "!");
            } else if (oldPos != newPos) {
                boardView.logAction(m.getName() + " moved from cell " + oldPos + " to cell " + newPos);
            } else {
                boardView.logAction(m.getName() + " remained at cell " + oldPos);
            }

            checkWinCondition();
        } catch (GameActionException ex) {
            showPopup("Exception", ex.getMessage());
        }
    }

    private void refreshBoard() {
        try {
            java.lang.reflect.Field bf = Game.class.getDeclaredField("board");
            bf.setAccessible(true);
            Board b = (Board) bf.get(gameEngine);
            java.lang.reflect.Field cf = Board.class.getDeclaredField("boardCells");
            cf.setAccessible(true);
            game.engine.cells.Cell[][] cells = (game.engine.cells.Cell[][]) cf.get(b);
            boardView.updateBoard(cells, gameEngine.getPlayer(), gameEngine.getOpponent(), gameEngine.getCurrent());
        } catch (Exception e) { }
    }

    private void checkWinCondition() {
        Monster winner = gameEngine.getWinner();
        if (winner != null) {
            triggerWinScreen(winner);
        }
    }

    private void showCardPopup(String monsterName, String cardName, String cardDesc) {
        Stage s = new Stage();
        s.initModality(Modality.APPLICATION_MODAL);
        s.initStyle(StageStyle.UNDECORATED); 

        Label title = new Label("🃏 CARD DRAWN! 🃏");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #FFD700; -fx-effect: dropshadow( gaussian , rgba(0,0,0,0.8) , 0,0,0,2 );");

        Label subtitle = new Label(monsterName.split(" ")[0] + " landed on a Card Cell!");
        subtitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label cName = new Label(cardName);
        cName.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #00E676;");

        Label cDesc = new Label(cardDesc);
        cDesc.setWrapText(true);
        cDesc.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #E0E0E0; -fx-alignment: center; -fx-text-alignment: center;");
        
        Button b = new Button("Apply Effect");
        String bBase = "-fx-background-color: #1f4037; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 8 20 8 20; -fx-background-radius: 15; -fx-border-color: #99f2c8; -fx-border-radius: 15; -fx-cursor: hand;";
        String bHover = "-fx-background-color: #99f2c8; -fx-text-fill: #1f4037; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 8 20 8 20; -fx-background-radius: 15; -fx-border-color: white; -fx-border-radius: 15; -fx-cursor: hand;";
        
        b.setStyle(bBase);
        b.setOnMouseEntered(e -> b.setStyle(bHover));
        b.setOnMouseExited(e -> b.setStyle(bBase));
        b.setOnAction(e -> s.close());

        VBox content = new VBox(12, title, subtitle, cName, cDesc, b);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(15, 25, 25, 25));

        VBox root = new VBox();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #2b1055, #7597de); -fx-border-color: #FFD700; -fx-border-width: 3px;");
        root.getChildren().addAll(buildTitleBar(s, "Card Activation", "#FFD700"), content);

        s.setScene(new Scene(root, 450, 340));
        s.showAndWait();
    }

    private void triggerWinScreen(Monster winner) {
        String winRole = winner.getOriginalRole().toString();
        Monster p1 = gameEngine.getPlayer();
        Monster p2 = gameEngine.getOpponent();
        
        boolean isPlayerWin = (winner == p1);
        String emoji = isPlayerWin ? "🏆" : "❌";
        String colorHex = isPlayerWin ? "#FFD700" : "#FF4444"; 
        String popupTitle = isPlayerWin ? "VICTORY!" : "DEFEAT!";

        Stage popupStage = new Stage();
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.initStyle(StageStyle.UNDECORATED); 
        
        String baseName = winner.getName().split(" ")[0].toLowerCase();
        ImageView winnerImg = new ImageView(new Image("file:src/resources/" + baseName + ".png"));
        winnerImg.setFitWidth(130);
        winnerImg.setFitHeight(130);
        
        Label titleLabel = new Label(emoji + " " + winner.getName().split(" ")[0].toUpperCase() + " WINS! " + emoji);
        titleLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + "; -fx-effect: dropshadow( gaussian , rgba(0,0,0,0.8) , 0,0,0,2 );");
        
        Label subtitleLabel = new Label("Top " + winRole + " of Monstropolis!");
        subtitleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label statsLabel = new Label(
                     "--- Final Score ---\n" +
                     p1.getName() + ": " + p1.getEnergy() + " Energy\n" +
                     p2.getName() + ": " + p2.getEnergy() + " Energy"
        );
        statsLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #E0E0E0; -fx-alignment: center; -fx-padding: 10;");
        
        Button okButton = new Button("Play Again");
        String btnStyleNormal = "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 25 10 25; -fx-background-radius: 25; -fx-cursor: hand;";
        String btnStyleHover = "-fx-background-color: #45a049; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 25 10 25; -fx-background-radius: 25; -fx-cursor: hand;";
        
        okButton.setStyle(btnStyleNormal);
        okButton.setOnMouseEntered(e -> okButton.setStyle(btnStyleHover));
        okButton.setOnMouseExited(e -> okButton.setStyle(btnStyleNormal));

        okButton.setOnAction(e -> {
            popupStage.close();
            showStartScreen(); 
        });
        
        VBox content = new VBox(15);
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.CENTER);
        content.getChildren().addAll(winnerImg, titleLabel, subtitleLabel, statsLabel, okButton);

        VBox root = new VBox();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #141E30, #243B55); -fx-border-color: " + colorHex + "; -fx-border-width: 2px;");
        root.getChildren().addAll(buildTitleBar(popupStage, popupTitle, colorHex), content);
        
        popupStage.setScene(new Scene(root, 450, 500));
        popupStage.showAndWait();
    }

    private void showPopup(String t, String m) {
        Stage s = new Stage();
        s.initModality(Modality.APPLICATION_MODAL);
        s.initStyle(StageStyle.UNDECORATED); 

        Label l = new Label(m);
        l.setWrapText(true);
        l.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-alignment: center; -fx-text-alignment: center;");
        
        Button b = new Button("Acknowledge");
        b.setStyle("-fx-background-color: #00B0FF; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 8 20 8 20; -fx-cursor: hand;");
        b.setOnAction(e -> s.close());
        
        VBox content = new VBox(20, l, b);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(25));
        
        VBox root = new VBox();
        root.setStyle("-fx-background-color: #1a1a1a; -fx-border-color: #00B0FF; -fx-border-width: 2px;");
        root.getChildren().addAll(buildTitleBar(s, t, "#00B0FF"), content);
        
        s.setScene(new Scene(root, 340, 200));
        s.showAndWait();
    }
}