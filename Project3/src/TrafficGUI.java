import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.Objects;

public class TrafficGUI extends Application{

    // Correct the file directory for each user
    private final String fileDir = System.getProperty("user.dir");

    public void start(Stage primaryStage) {

        // Set up the initial pane and eliminate borders
        AnchorPane mainPane = new AnchorPane();

        // Load the image from the project src folder, with error catching if the image isn't there
        Image bgImage = null;
        try {
            bgImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/trafficGUI.png")));
        } catch (NullPointerException n) {
            System.out.println("\nImage failed to load! Check Project3/src/ for trafficGUI.png");
            System.exit(1);
        }

        // Set the background of the window to the trafficGUI image
        mainPane.setStyle(
                "-fx-background-image: url('trafficGUI.png'); " +
                        "-fx-background-size: stretch; " +     // stretch to fill
                        "-fx-background-position: center; " +   // center the image
                        "-fx-background-repeat: no-repeat;" // do not allow tiling
        );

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
