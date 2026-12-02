import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.io.File;
import java.util.Objects;

public class TrafficGUI extends Application{

    // Correct the file directory for each user
    private final String fileDir = System.getProperty("user.dir");

    public void start(Stage primaryStage) {

        // Set up the initial pane and use the background image
        AnchorPane mainPane = new AnchorPane();
        // Load the image from the project src folder, with error catching if the image isn't there
        Image bgImage = null;
        try {
            bgImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/trafficGUI.png")));
        } catch (NullPointerException n) {
            System.out.println("\nImage failed to load! Check Project3/src/ for trafficGUI.png");
            System.exit(1);
        }
        // Size the image to match the window
        BackgroundSize backgroundSize = new BackgroundSize(800, 1200, true, true, true, false);
        // Set Image tile and position properties
        BackgroundImage backgroundImage = new BackgroundImage(
                bgImage, // Image
                BackgroundRepeat.NO_REPEAT, // Horizontal
                BackgroundRepeat.NO_REPEAT, // Vertical
                BackgroundPosition.CENTER, // Position
                backgroundSize  // Size
        );
        mainPane.setBackground(new Background(backgroundImage));

        // Add a box for the clock
        TimeDisplay clock = new TimeDisplay("Clock");
        mainPane.getChildren().add(clock);


        //Set a scene with the panes
        Scene scene = new Scene(mainPane);

        //Set up the window and display the scene
        primaryStage.setTitle("Traffic GUI");
        primaryStage.setMaxHeight(800);
        primaryStage.setMaxWidth(1200);
        primaryStage.setMinHeight(800);
        primaryStage.setMinWidth(1200);
        primaryStage.setResizable(false);
        primaryStage.setScene(scene);
        primaryStage.show();



    }


    public static void main(String[] args) {
        launch(args);
    }
}
