package game.gui.views;

import game.engine.Role;
import game.engine.cells.*;
import game.engine.monsters.Monster;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.ArrayList;

public class BoardView {
    private Scene scene;
    private GridPane boardGrid;
    private Label turnLabel, pStats, oStats;
    private Button rollBtn, powerBtn, debugWinBtn, debugLoseBtn;
    private TextArea logBox;
    private Color pColor, oColor;
    private Image p1Img, p2Img;
    private String pName, oName;

    public BoardView(String playerChar, String opponentChar, Color pC, Color oC) {
        this.pColor = pC;
        this.oColor = oC;
        this.pName = playerChar.toUpperCase();
        this.oName = opponentChar.toUpperCase();
        this.p1Img = new Image("file:src/resources/" + playerChar.toLowerCase() + ".png");
        this.p2Img = new Image("file:src/resources/" + opponentChar.toLowerCase() + ".png");
        
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f2027, #203a43, #2c5364);");
        
        boardGrid = new GridPane();
        boardGrid.setAlignment(Pos.CENTER);
        boardGrid.setHgap(4); 
        boardGrid.setVgap(4);
        root.setCenter(boardGrid);

        VBox side = new VBox(15);
        side.setPadding(new Insets(20));
        side.setPrefWidth(320);
        side.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4); -fx-background-radius: 15; -fx-border-color: rgba(255,255,255,0.1); -fx-border-radius: 15; -fx-border-width: 2px;");

        turnLabel = new Label("Turn: ");
        turnLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #00E676;");

        // --- ACTION BUTTONS & INDICATOR ---
        VBox actionBox = new VBox(5);
        actionBox.setAlignment(Pos.CENTER);
        
        HBox btnsRow1 = new HBox(10);
        btnsRow1.setAlignment(Pos.CENTER);
        rollBtn = new Button("Roll Dice");
        powerBtn = new Button("Powerup");
        
        String btnStyleNormal = "-fx-background-color: #00B0FF; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 10; -fx-cursor: hand;";
        String btnStyleHover = "-fx-background-color: #40C4FF; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 10; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,176,255,0.6), 5, 0, 0, 0);";
        
        rollBtn.setStyle(btnStyleNormal);
        powerBtn.setStyle(btnStyleNormal);
        rollBtn.setOnMouseEntered(e -> rollBtn.setStyle(btnStyleHover));
        rollBtn.setOnMouseExited(e -> rollBtn.setStyle(btnStyleNormal));
        powerBtn.setOnMouseEntered(e -> powerBtn.setStyle(btnStyleHover));
        powerBtn.setOnMouseExited(e -> powerBtn.setStyle(btnStyleNormal));
        
        btnsRow1.getChildren().addAll(powerBtn, rollBtn);
        
        Label powerupCostLabel = new Label("⚡ Powerup Cost: 500 Energy");
        powerupCostLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #FFD700;");
        
        actionBox.getChildren().addAll(btnsRow1, powerupCostLabel);
        
        // --- BUTTONS ROW 2 (DEBUG) ---
        HBox btnsRow2 = new HBox(10);
        btnsRow2.setAlignment(Pos.CENTER);
        debugWinBtn = new Button("Win (Test)");
        debugWinBtn.setStyle("-fx-background-color: #00E676; -fx-text-fill: black; -fx-font-weight: bold; -fx-background-radius: 10;");
        
        debugLoseBtn = new Button("Lose (Test)");
        debugLoseBtn.setStyle("-fx-background-color: #FF5252; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10;");
        btnsRow2.getChildren().addAll(debugWinBtn, debugLoseBtn);

        // --- STATS ---
        Label pHeader = new Label("--- " + pName + " ---");
        pHeader.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        pHeader.setTextFill(pColor);
        pStats = new Label();
        pStats.setTextFill(Color.WHITE);
        pStats.setStyle("-fx-font-size: 13px; -fx-line-spacing: 2px;");
        pStats.setWrapText(true); 

        Label oHeader = new Label("--- " + oName + " ---");
        oHeader.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        oHeader.setTextFill(oColor);
        oStats = new Label();
        oStats.setTextFill(Color.WHITE);
        oStats.setStyle("-fx-font-size: 13px; -fx-line-spacing: 2px;");
        oStats.setWrapText(true); 

        // --- LOG ---
        Label logHeader = new Label("--- CONSOLE LOG ---");
        logHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #A0A0A0;");
        
        logBox = new TextArea();
        logBox.setEditable(false);
        logBox.setWrapText(true);
        logBox.setPrefHeight(250);
        logBox.setStyle("-fx-control-inner-background: #121212; -fx-text-fill: #00E676; -fx-font-family: 'Consolas'; -fx-font-weight: bold; -fx-background-radius: 5;");

        side.getChildren().addAll(turnLabel, actionBox, btnsRow2, pHeader, pStats, oHeader, oStats, logHeader, logBox);
        root.setRight(side);
        scene = new Scene(root, 1200, 780);
    }

    public void updateBoard(Cell[][] cells, Monster p, Monster o, Monster cur) {
        boardGrid.getChildren().clear();
        turnLabel.setText("Active: " + cur.getName().split(" ")[0]);
        
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                int idx = (9 - i) * 10;
                idx += ((9 - i) % 2 == 0) ? j : (9 - j);
                
                int bRow = idx / 10;
                int bCol = (bRow % 2 == 0) ? (idx % 10) : (9 - (idx % 10));
                
                Cell cell;
                try {
                    cell = cells[bRow][bCol];
                } catch (Exception e) {
                    cell = cells[idx / 10][idx % 10]; 
                }
                
                boardGrid.add(createCell(cell, idx, p, o), j, i);
            }
        }
        pStats.setText(format(p));
        oStats.setText(format(o));
    }

    private StackPane createCell(Cell c, int idx, Monster p1, Monster p2) {
        StackPane pane = new StackPane();
        Rectangle r = new Rectangle(68, 68); 
        r.setArcWidth(15);
        r.setArcHeight(15);
        r.setStroke(Color.web("#3a3a4a"));
        r.setStrokeWidth(2);
        
        r.setFill(Color.web("#2A2A35"));

        VBox v = new VBox(2); 
        v.setAlignment(Pos.CENTER);
        
        Label idL = new Label(String.valueOf(idx));
        idL.setStyle("-fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: rgba(255,255,255,0.5);");
        
        Label typeL = new Label("CELL");
        typeL.setStyle("-fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-font-size: 9px; -fx-text-fill: white;");

        if (c instanceof DoorCell) {
            DoorCell dc = (DoorCell) c;
            r.setFill(dc.getRole() == Role.SCARER ? Color.web("#b71c1c") : Color.web("#0277bd")); 
            typeL.setText("DOOR (" + dc.getEnergy() + ")");
            if (dc.isActivated()) {
                pane.setOpacity(0.3);
                r.setStroke(Color.BLACK);
            }
        } else if (c instanceof MonsterCell) {
            r.setFill(Color.web("#6a1b9a"));
            typeL.setText(((MonsterCell) c).getCellMonster().getName().substring(0, Math.min(6, ((MonsterCell) c).getCellMonster().getName().length())));
        } else if (c instanceof CardCell) { 
            r.setFill(Color.web("#f57f17")); 
            typeL.setText("CARD"); 
        } else if (c instanceof ConveyorBelt) { 
            r.setFill(Color.web("#2e7d32")); 
            typeL.setText("BELT"); 
        } else if (c instanceof ContaminationSock) { 
            r.setFill(Color.web("#e65100")); 
            typeL.setText("SOCK"); 
        }

        v.getChildren().addAll(idL, typeL);
        pane.getChildren().addAll(r, v);

        HBox icons = new HBox(2);
        icons.setAlignment(Pos.BOTTOM_CENTER);
        icons.setPadding(new Insets(0, 0, 3, 0));
        
        if (p1.getPosition() == idx) {
            ImageView iv = new ImageView(p1Img); 
            iv.setFitWidth(24); iv.setFitHeight(24);
            icons.getChildren().add(iv);
        }
        if (p2.getPosition() == idx) {
            ImageView iv = new ImageView(p2Img); 
            iv.setFitWidth(24); iv.setFitHeight(24);
            icons.getChildren().add(iv);
        }
        
        pane.getChildren().add(icons);
        return pane;
    }

    // --- REFINED FORMAT METHOD ---
    private String format(Monster m) {
        ArrayList<String> activeEffects = new ArrayList<>();
        
        // Compile every active effect into a single dynamic list
        if (m.isShielded()) activeEffects.add("Shielded");
        if (m.isFrozen()) activeEffects.add("Frozen");
        if (m.getRole() != m.getOriginalRole()) activeEffects.add("Confused");
        
        try {
            java.lang.reflect.Method focus = m.getClass().getMethod("isFocusMode");
            if (focus != null && (Boolean) focus.invoke(m)) activeEffects.add("Focus Mode");
        } catch(Exception e) {}
        
        try {
            java.lang.reflect.Method rush = m.getClass().getMethod("isMomentumRush");
            if (rush != null && (Boolean) rush.invoke(m)) activeEffects.add("Momentum Rush");
        } catch(Exception e) {}

        String effectStr = activeEffects.isEmpty() ? "None" : String.join(", ", activeEffects);

        // Clean layout matching exactly what you highlighted!
        return "Type: " + m.getClass().getSimpleName() + "\n" +
               "Orig Role: " + m.getOriginalRole() + "\n" +
               "Curr Role: " + m.getRole() + "\n" +
               "Energy: " + m.getEnergy() + "\n" +
               "Position: " + m.getPosition() + "\n" +
               "Effects: " + effectStr;
    }

    public void logAction(String m) {
        logBox.appendText(m + "\n");
    }

    public Scene getScene() { return scene; }
    public Button getRollButton() { return rollBtn; }
    public Button getPowerupButton() { return powerBtn; }
    public Button getDebugWinButton() { return debugWinBtn; }
    public Button getDebugLoseButton() { return debugLoseBtn; }
}