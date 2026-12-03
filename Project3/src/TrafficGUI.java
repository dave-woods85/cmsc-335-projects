import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import java.util.Objects;

public class TrafficGUI extends Application{

    public void start(Stage primaryStage) {

        // Set up the initial pane and eliminate borders
        AnchorPane mainPane = new AnchorPane();

        // Set the background of the window to the trafficGUI image
        mainPane.setStyle(
                "-fx-background-image: url('trafficGUI.png'); " +
                        "-fx-background-size: stretch; " +     // stretch to fill
                        "-fx-background-position: center; " +   // center the image
                        "-fx-background-repeat: no-repeat;" // do not allow tiling
        );

        // Add the TimeDisplay GUI Element
        TimeDisplay clock = new TimeDisplay("Clock");

        // Circles to find locations of the lights
        for(TrafficLightLocation l : TrafficLightLocation.values()) {
            Circle circle = new Circle(7);
            circle.setStyle("-fx-fill:  red");
            circle.setLayoutX(l.getLightX());
            circle.setLayoutY(l.getLightY());
            mainPane.getChildren().add(circle);
        }




        // Add All GUI Elements
        mainPane.getChildren().addAll(clock);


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
