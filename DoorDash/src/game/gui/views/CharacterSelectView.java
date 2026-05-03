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
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.Arrays;
import java.util.List;

public class CharacterSelectView {

    private Scene scene;
    private ToggleGroup characterGroup;
    private Button continueButton;
    private Button backButton;

    public CharacterSelectView(Role selectedRole) {
        VBox layout = new VBox(25);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));

        Label titleLabel = new Label("Choose Your " + (selectedRole == Role.SCARER ? "Scarer" : "Laugher"));
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        characterGroup = new ToggleGroup();
        VBox radioContainer = new VBox(15);
        radioContainer.setAlignment(Pos.CENTER_LEFT);
        radioContainer.setMaxWidth(200); 

        List<String> names = (selectedRole == Role.SCARER) ?
            Arrays.asList("Sulley", "Randall", "Waternoose", "Roz", "Yeti") :
            Arrays.asList("Mike", "Celia", "Fungus");

        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            RadioButton rb = new RadioButton(name);
            rb.setUserData(name);
            rb.setToggleGroup(characterGroup);
            rb.setFont(Font.font("Arial", FontWeight.BOLD, 18));
            
            String hexColor = toHexString(getCharacterColor(name));
            rb.setStyle("-fx-text-fill: " + hexColor + ";");

            if (i == 0) rb.setSelected(true);
            radioContainer.getChildren().add(rb);
        }

        continueButton = new Button("Start Match");
        backButton = new Button("Back");
        continueButton.setPrefWidth(120);
        backButton.setPrefWidth(80);

        HBox buttonsBox = new HBox(20, backButton, continueButton);
        buttonsBox.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(titleLabel, radioContainer, buttonsBox);
        this.scene = new Scene(layout, 450, 500);
    }

    private Color getCharacterColor(String name) {
        String lower = name.toLowerCase();
        if (lower.contains("sull")) return Color.DODGERBLUE;
        if (lower.contains("mike")) return Color.LIMEGREEN;
        if (lower.contains("rand")) return Color.BLUEVIOLET;
        if (lower.contains("roz")) return Color.DARKGREEN;
        if (lower.contains("celia")) return Color.PINK;
        if (lower.contains("fungus")) return Color.RED;
        if (lower.contains("waternoose")) return Color.DIMGRAY;
        if (lower.contains("yeti")) return Color.BLACK;
        return Color.BLACK;
    }

    private String toHexString(Color color) {
        return String.format("#%02X%02X%02X",
            (int)(color.getRed() * 255),
            (int)(color.getGreen() * 255),
            (int)(color.getBlue() * 255));
    }

    public Scene getScene() { return scene; }
    public String getSelectedCharacter() { return (String) characterGroup.getSelectedToggle().getUserData(); }
    public Button getContinueButton() { return continueButton; }
    public Button getBackButton() { return backButton; }
}