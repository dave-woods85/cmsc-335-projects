import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalTime;
import java.util.*;

public class TrafficGUI extends Application{
    // Repositories for TrafficLights
    private static final Map<TrafficLightLocation, Map<String, Circle>> trafficLightList = new HashMap<>();
    private final List<Thread> activeSimulationThreads = new ArrayList<>();

    //TODO: Add cars to the repository for cleanup later
    // Repositories for Cars
    private static Map<Car, Point2D> carList = new HashMap<>();
    private List<Thread> carSimulationThreads = new ArrayList<>();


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
                        "-fx-alignment: center; -fx-font-size: 20; -fx-pref-width: 153;" +
                        "-fx-font-family: 'Arial Black';"
        );
        Label lbPosition = new Label("Position/Lane");
        lbPosition.setStyle(
                "-fx-background-color: white; -fx-text-fill: black; -fx-border-color: black;" +
                        "-fx-alignment: center; -fx-font-size: 20; -fx-pref-width: 192;" +
                        "-fx-font-family: 'Arial Black';"
        );
        Label lbSpeed = new Label("Speed");
        lbSpeed.setStyle(
                "-fx-background-color: white; -fx-text-fill: black; -fx-border-color: black;" +
                        "-fx-alignment: center; -fx-font-size: 20; -fx-pref-width: 140;" +
                        "-fx-font-family: 'Arial Black';"
        );
        Label lbVehStatus = new Label("Vehicle Status");
        lbVehStatus.setStyle(
                "-fx-background-color: white; -fx-text-fill: black; -fx-border-color: black;" +
                        "-fx-alignment: center; -fx-font-size: 20; -fx-pref-width: 320;" +
                        "-fx-font-family: 'Arial Black';"
        );
        columnLabels.getChildren().addAll(lbID, lbPosition, lbSpeed, lbVehStatus);
        detailsDisplay.getChildren().addAll(lbDetailsDisplay, columnLabels);


        // Circles to animate the traffic light indicators
        for(TrafficLightLocation l : TrafficLightLocation.values()) {
            // Table for circle locations on this light
            Map<String, Circle> indicators = new HashMap<>();
            Circle circleR = new Circle(7);
            Circle circleY = new Circle(7);
            Circle circleG = new Circle(7);
            // Set all traffic light colors and make them dim
            circleR.setStyle("-fx-fill:  #4a0202");
            circleY.setStyle("-fx-fill: #494901");
            circleG.setStyle("-fx-fill: #034003");
            // Add each circle to the location specified in TrafficLightLocation enum
            Point2D coordsR = l.getColorXY("Red");
            circleR.setLayoutX(coordsR.getX());
            circleR.setLayoutY(coordsR.getY());
            Point2D coordsY = l.getColorXY("Yellow");
            circleY.setLayoutX(coordsY.getX());
            circleY.setLayoutY(coordsY.getY());
            Point2D coordsG = l.getColorXY("Green");
            circleG.setLayoutX(coordsG.getX());
            circleG.setLayoutY(coordsG.getY());
            // Add all to the mainPane
            mainPane.getChildren().addAll(circleR, circleY, circleG);
            indicators.put("Red", circleR);
            indicators.put("Yellow", circleY);
            indicators.put("Green", circleG);
            // Add this light to the trafficLightList
            trafficLightList.put(l, indicators);
        }

        startTrafficSimulation();


        // Add All GUI Elements
        mainPane.getChildren().addAll(clock, detailsDisplay);


        //TODO: Change this from a lopp to intentional spawns
        // Add cars to the simulation
        for (int i = 0; i < 13; i++){
            detailsDisplay.getChildren().addAll(spawnCar("Car " + i));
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


    // USED GEMINI AI TO HELP: Instantiates all the traffic lights and start their threads
    public void startTrafficSimulation() {
        for (TrafficLightLocation tll : TrafficLightLocation.values()) {
            // Create traffic light threads
            TrafficLight trafficLight = new TrafficLight(tll);

            // Create a thread for each light to operate in
            Thread simulationThread = new Thread(trafficLight, "Thread-" + tll.name());

            // Kill threads when closed
            simulationThread.setDaemon(true);

            // Add each trafficLight thread to the lise
            activeSimulationThreads.add(simulationThread);

            // Start the simulation
            simulationThread.start();
        }
    }
    // Method to listen for changes from TrafficLight threads and set the indicator color
    public static void changeLight(TrafficLightLocation tll, String color){
        Platform.runLater(() -> {
            Map<String, Circle> activeIndicator = trafficLightList.get(tll);

            // Reset all lights to dim
            activeIndicator.get("Red").setStyle("-fx-fill:  #4a0202");
            activeIndicator.get("Yellow").setStyle("-fx-fill: #494901");
            activeIndicator.get("Green").setStyle("-fx-fill: #034003");

            // Change to the color passed by the TrafficLight
            activeIndicator.get(color).setStyle("-fx-fill: " + color.toLowerCase() + ";");
        });
    }

    // Creates a car object at a random spawn point
    public static Car spawnCar(String carName) {
        int randomSpawn = (int) ((Math.random() * 4) + 1);

        // case 1 = N, 2 = S, 3 = E, default = W
        switch (randomSpawn) {
            case 1 -> {
                return new Car(carName, DirectionOfTravel.NB);
            }
            case 2 -> {
                return new Car(carName, DirectionOfTravel.SB);
            }
            case 3 -> {
                return new Car(carName, DirectionOfTravel.EB);
            }
            default -> {
                return new Car(carName, DirectionOfTravel.WB);
            }
        }
    }
}
