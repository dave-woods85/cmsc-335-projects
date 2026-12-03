import javafx.application.Application;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.Label;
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

        // Add detailsDisplay to display all the car information
        VBox detailsDisplay = new VBox();
        detailsDisplay.setStyle("-fx-background-color: white;" +
                "-fx-background-radius: 15px 15px 15px 15px;");
        detailsDisplay.setPrefSize(777, 459);
        detailsDisplay.setLayoutX(20);
        detailsDisplay.setLayoutY(18);

        // Title bar for the Details window and column labels
        Label lbDetailsDisplay = new Label("  Details");
        lbDetailsDisplay.setPrefWidth(detailsDisplay.getPrefWidth()); // Tied to DetailsDisplay
        lbDetailsDisplay.setStyle(
                "-fx-background-color: #787373; -fx-text-fill: black;" +
                        "-fx-text-alignment: center; -fx-font-size: 18; " +
                        "-fx-font-family: 'Arial Black'; -fx-background-radius: 15px 15px 0px 0px;"
        );
        HBox columnLabels = new HBox();
        Label lbID = new Label("ID");
        lbID.setStyle(
                "-fx-background-color: white; -fx-text-fill: black; -fx-border-color: black;" +
                        "-fx-alignment: center; -fx-font-size: 20; -fx-pref-width: 147;" +
                        "-fx-font-family: 'Arial Black';"
        );
        Label lbPosition = new Label("Position");
        lbPosition.setStyle(
                "-fx-background-color: white; -fx-text-fill: black; -fx-border-color: black;" +
                        "-fx-alignment: center; -fx-font-size: 20; -fx-pref-width: 147;" +
                        "-fx-font-family: 'Arial Black';"
        );
        Label lbSpeed = new Label("Speed (mph)");
        lbSpeed.setStyle(
                "-fx-background-color: white; -fx-text-fill: black; -fx-border-color: black;" +
                        "-fx-alignment: center; -fx-font-size: 20; -fx-pref-width: 148;" +
                        "-fx-font-family: 'Arial Black';"
        );
        Label lbVehStatus = new Label("Vehicle Status");
        lbVehStatus.setStyle(
                "-fx-background-color: white; -fx-text-fill: black; -fx-border-color: black;" +
                        "-fx-alignment: center; -fx-font-size: 20; -fx-pref-width: 335;" +
                        "-fx-font-family: 'Arial Black';"
        );
        columnLabels.getChildren().addAll(lbID, lbPosition, lbSpeed, lbVehStatus);
        detailsDisplay.getChildren().addAll(lbDetailsDisplay, columnLabels);


        // Circles to find locations of the lights
        for(TrafficLightLocation l : TrafficLightLocation.values()) {
            Circle circleR = new Circle(7);
            Circle circleY = new Circle(7);
            Circle circleG = new Circle(7);
            circleR.setStyle("-fx-fill:  red");
            circleY.setStyle("-fx-fill: yellow");
            circleG.setStyle("-fx-fill: green");
            Point2D coordsR = l.getCoordinateOf("Red");
            circleR.setLayoutX(coordsR.getX());
            circleR.setLayoutY(coordsR.getY());
            Point2D coordsY = l.getCoordinateOf("Yellow");
            circleY.setLayoutX(coordsY.getX());
            circleY.setLayoutY(coordsY.getY());
            Point2D coordsG = l.getCoordinateOf("Green");
            circleG.setLayoutX(coordsG.getX());
            circleG.setLayoutY(coordsG.getY());
            mainPane.getChildren().addAll(circleR, circleY, circleG);
        }

        // Add All GUI Elements
        mainPane.getChildren().addAll(clock, detailsDisplay);

        // Add cars to the simulation
        for (int i = 0; i < 13; i++){
            detailsDisplay.getChildren().addAll(new Car("car" + i));
        }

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
