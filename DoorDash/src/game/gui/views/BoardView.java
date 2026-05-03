package game.gui.views;

import game.engine.Game;
import game.engine.Role;
import game.engine.cells.*;
import game.engine.monsters.Monster;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.io.InputStream;

public class BoardView {
    private Scene scene;
    private GridPane boardGrid;
    private Label turnLabel;
    private Button rollButton;
    private Button powerupButton;
    private Label playerStatsLabel;
    private Label opponentStatsLabel;
    private Label playerLog;
    private Label opponentLog;
    private ImageView playerPortrait;
    private ImageView opponentPortrait;
    private Label pTitle;
    private Label oTitle;

    public BoardView(Game game) {
        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(10));
        boardGrid = new GridPane();
        boardGrid.setAlignment(Pos.CENTER);
        boardGrid.setHgap(5); boardGrid.setVgap(5);

        VBox right = new VBox(20);
        right.setPadding(new Insets(20));
        right.setPrefWidth(350);
        right.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #cccccc; -fx-border-width: 2px;");

        turnLabel = new Label();
        turnLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        rollButton = new Button("Roll Dice");
        powerupButton = new Button("Use Powerup");
        HBox btns = new HBox(15, rollButton, powerupButton);
        btns.setAlignment(Pos.CENTER);

        playerLog = new Label("Waiting...");
        playerLog.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        playerLog.setWrapText(true);
        playerLog.setTextFill(Color.DARKSLATEGRAY);

        opponentLog = new Label("Waiting...");
        opponentLog.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        opponentLog.setWrapText(true);
        opponentLog.setTextFill(Color.DARKSLATEGRAY);

        playerPortrait = new ImageView(); playerPortrait.setFitHeight(100); playerPortrait.setPreserveRatio(true);
        opponentPortrait = new ImageView(); opponentPortrait.setFitHeight(100); opponentPortrait.setPreserveRatio(true);

        pTitle = new Label(); pTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        oTitle = new Label(); oTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        playerStatsLabel = new Label(); playerStatsLabel.setWrapText(true);
        opponentStatsLabel = new Label(); opponentStatsLabel.setWrapText(true);

        VBox pBox = new VBox(8, pTitle, new HBox(10, playerPortrait, playerStatsLabel), new Label("LAST ACTION:"), playerLog);
        pBox.setPadding(new Insets(10));
        pBox.setStyle("-fx-background-color: #ffffff; -fx-border-color: #eeeeee; -fx-background-radius: 5;");

        VBox oBox = new VBox(8, oTitle, new HBox(10, opponentPortrait, opponentStatsLabel), new Label("LAST ACTION:"), opponentLog);
        oBox.setPadding(new Insets(10));
        oBox.setStyle("-fx-background-color: #ffffff; -fx-border-color: #eeeeee; -fx-background-radius: 5;");

        right.getChildren().addAll(turnLabel, btns, pBox, oBox);

        layout.setCenter(boardGrid);
        layout.setRight(right);
        updateBoardAndStats(game);
        this.scene = new Scene(layout, 1300, 900);
    }

    public void updateBoardAndStats(Game game) {
        boardGrid.getChildren().clear();
        Cell[][] cells = game.getBoard().getBoardCells();
        for (int i = 0; i < 100; i++) {
            int r = i / 10, c = i % 10;
            if (r % 2 == 1) c = 9 - c;
            boardGrid.add(createCell(i, cells[r][c], game), c, 9 - r);
        }
        
        turnLabel.setText("Current Turn: " + game.getCurrent().getName());
        turnLabel.setTextFill(getThemeColor(game.getCurrent().getName()));
        
        pTitle.setText(game.getPlayer().getName() + " (YOU)");
        pTitle.setTextFill(getThemeColor(game.getPlayer().getName()));
        oTitle.setText(game.getOpponent().getName() + " (Opponent)");
        oTitle.setTextFill(getThemeColor(game.getOpponent().getName()));

        playerStatsLabel.setText(formatStats(game.getPlayer()));
        opponentStatsLabel.setText(formatStats(game.getOpponent()));
        
        playerPortrait.setImage(getMonsterImage(game.getPlayer().getName()));
        opponentPortrait.setImage(getMonsterImage(game.getOpponent().getName()));
    }

    private String formatStats(Monster m) {
        String roleStatus = m.isConfused() ? "CONFUSED" : m.getRole().toString();
        String effects = (m.isShielded() ? "\n[SHIELDED]" : "") + (m.isFrozen() ? "\n[FROZEN]" : "");
        return "Type: " + m.getClass().getSimpleName() + "\n" +
               "Role: " + m.getRole() + "\n" +
               "Status: " + roleStatus + "\n" +
               "Energy: " + m.getEnergy() + "\n" +
               "Position: " + m.getPosition() + effects;
    }

    private StackPane createCell(int idx, Cell cell, Game game) {
        StackPane p = new StackPane();
        Rectangle bg = new Rectangle(75, 75);
        bg.setStroke(Color.BLACK);
        
        String info = String.valueOf(idx);

        if (cell instanceof DoorCell) {
            DoorCell d = (DoorCell) cell;
            if (d.isActivated()) {
                bg.setFill(Color.DARKGRAY);
                info += "\n[USED]";
            } else {
                bg.setFill(d.getRole() == Role.SCARER ? Color.web("#d9534f") : Color.web("#5cb85c"));
                info += "\n" + d.getEnergy() + " E";
            }
        } else if (cell instanceof MonsterCell) {
            bg.setFill(Color.web("#5bc0de"));
            info += "\nMONSTER";
        } else if (cell instanceof CardCell) {
            bg.setFill(Color.web("#f0ad4e"));
            info += "\nCARD";
        } else {
            bg.setFill(Color.web("#e0e0e0"));
        }

        Label l = new Label(info);
        l.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        p.getChildren().addAll(bg, l);

        HBox icons = new HBox(2); icons.setAlignment(Pos.BOTTOM_CENTER);
        if (game.getPlayer().getPosition() == idx) icons.getChildren().add(createIcon(game.getPlayer().getName()));
        if (game.getOpponent().getPosition() == idx) icons.getChildren().add(createIcon(game.getOpponent().getName()));
        p.getChildren().add(icons);
        return p;
    }

    private ImageView createIcon(String name) {
        ImageView iv = new ImageView(getMonsterImage(name));
        iv.setFitWidth(40); iv.setFitHeight(40);
        return iv;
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

    private Color getThemeColor(String n) {
        String s = n.toLowerCase();
        if (s.contains("sull")) return Color.DODGERBLUE;
        if (s.contains("mike")) return Color.LIMEGREEN;
        if (s.contains("roz")) return Color.DARKGREEN;
        return Color.BLACK;
    }

    public Scene getScene() { return scene; }
    public Button getRollButton() { return rollButton; }
    public Button getPowerupButton() { return powerupButton; }
    public void setPlayerLog(String m) { playerLog.setText(m); }
    public void setOpponentLog(String m) { opponentLog.setText(m); }
}