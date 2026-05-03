package game.gui.views;

import game.engine.Role;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class StartView {

    private Scene scene;
    private ToggleGroup roleGroup;
    private Button startButton;
    private Button instructionsButton;

    public StartView() {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));

        Label titleLabel = new Label("DooR DasH\nScarer vs Laugher");
        titleLabel.setFont(new Font("Arial", 24));
        titleLabel.setStyle("-fx-text-alignment: center;");
        titleLabel.setAlignment(Pos.CENTER);

        Label roleLabel = new Label("Choose your side:");
        RadioButton scarerBtn = new RadioButton("SCARER");
        RadioButton laugherBtn = new RadioButton("LAUGHER");
        scarerBtn.setUserData(Role.SCARER);
        laugherBtn.setUserData(Role.LAUGHER);

        roleGroup = new ToggleGroup();
        scarerBtn.setToggleGroup(roleGroup);
        laugherBtn.setToggleGroup(roleGroup);
        scarerBtn.setSelected(true);

        HBox rolesBox = new HBox(20, scarerBtn, laugherBtn);
        rolesBox.setAlignment(Pos.CENTER);

        instructionsButton = new Button("How to Play");
        startButton = new Button("Start Game");

        HBox buttonsBox = new HBox(20, instructionsButton, startButton);
        buttonsBox.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(titleLabel, roleLabel, rolesBox, buttonsBox);

        this.scene = new Scene(layout, 400, 400);
    }

    public Scene getScene() {
        return scene;
    }

    public Role getSelectedRole() {
        return (Role) roleGroup.getSelectedToggle().getUserData();
    }

    public Button getStartButton() {
        return startButton;
    }

    public Button getInstructionsButton() {
        return instructionsButton;
    }
}