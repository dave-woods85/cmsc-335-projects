import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.Time;
import java.time.LocalTime;
import java.util.*;

/*
David Woods
CMSC335
7 Dec 2026
Project 3

This is the main GUI interface for the TrafficGUI program. This program will bring up a window with
a list of 3 cars to start. Also adds some simple graphical representations of cars. (Background and cars were drawn in
PowerPoint, so give me a bit of artistic slack haha). The vehicles start in a paused state until the play button is
pressed. The cars will drive along their path, stop at red lights, and eventually drive off the map. The cars can be
paused at any time with the pause button. The stop button will remove all Cars from the simulation. There are buttons
to add and remove individual cars along the right side of the Details window.

 */

public class TrafficGUI extends Application{
    // Repository for TrafficLight Objects
    private static final Map<TrafficLightLocation, TrafficLight> runningLights = new HashMap<>();
    // Repository for the circle objects and their locations to animate the lights
    private static final Map<TrafficLightLocation, Map<String, Circle>> trafficLightList = new HashMap<>();
    // Repository for the Threads running the lights
    private static List<Thread> activeSimulationThreads = new ArrayList<>();

    // Repositories for Cars
    private static Map<Car, Point2D> carList = new HashMap<>();
    private static List<Thread> carSimulationThreads = new ArrayList<>();

    // Global simulation pause
    private static volatile boolean isPaused = false;



    public void start(Stage primaryStage) {

        // Set up the initial pane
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


        //Add Play/Pause and Stop Buttons
        HBox hbPlayStop = new HBox();
        hbPlayStop.setStyle("-fx-background-color: black");
        hbPlayStop.setLayoutX(75);
        hbPlayStop.setLayoutY(495);
        ToggleButton btnPlayPause = new ToggleButton();
        Button btnStop = new Button();
        btnStop.setStyle(
                "-fx-background-image: url('stop.png');-fx-background-repeat: no-repeat;" +
                "-fx-background-size: contain; -fx-pref-height: 50; -fx-max-height: 50;" +
                "-fx-pref-width: 50; -fx-max-width: 50;");

        // The stop button activates the simStop() method when pressed.
        btnStop.setOnAction( e ->{
            simStop();
        });
        btnPlayPause.setStyle("-fx-background-image: url('pause.png');");

        // The Play/Pause button is a toggle between the states.
        btnPlayPause.setOnAction(e -> {
            // Pause toggled
            if (btnPlayPause.isSelected()) {
                TrafficGUI.isPaused = true;
                btnPlayPause.setStyle(
                        "-fx-background-image: url('play.png'); -fx-background-size: contain;" +
                        " -fx-background-repeat: no-repeat; -fx-pref-height: 50; -fx-max-height: 50;" +
                                "-fx-pref-width: 50; -fx-max-width: 50;"
                );
            }
            // Play toggled
            else {
                TrafficGUI.isPaused = false;
                btnPlayPause.setStyle(
                        "-fx-background-image: url('pause.png'); -fx-background-size: contain;" +
                        "-fx-background-repeat: no-repeat; -fx-pref-height: 50; -fx-max-height: 50;" +
                        "-fx-pref-width: 50; -fx-max-width: 50;"
                );
            }
        });
        // Start the Simulation paused
        btnPlayPause.fire();
        // add the GUI elements
        hbPlayStop.getChildren().addAll(btnPlayPause, btnStop);
        mainPane.getChildren().add(hbPlayStop);


        // Add detailsDisplay to display all the car information
        VBox detailsDisplay = new VBox();
        detailsDisplay.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 15px 15px 15px 15px;"
        );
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

        // Start the traffic light timers
        startTrafficSimulation();

        // Add All GUI Elements from above
        mainPane.getChildren().addAll(clock, detailsDisplay);

        // Make a button to add cars
        Button btnAddCar = new Button("+");
        btnAddCar.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent actionEvent) {
                // Limit creation of cars if the details pane is full (13 rows)
                if (carList.size() < 13) {
                    String newCarName = "Car " + carList.size();
                    // Tracks the specific delete button for this instance
                    final Car[] newCarWrapper = new Car[1];
                    // Tracks the specific thread to point to for removal or pausing
                    final Thread[] spawnedThreadWrapper = new Thread[1];
                    HBox carGraphic = new HBox();
                    Timeline carAnim = new Timeline();

                    Car newCar = spawnCar(newCarName, new Runnable() {
                        // This runnable carries the code for removal of this car block from main GUI and carList
                        // when the delete button "X" is pressed from the Car instance
                        @Override
                        public void run() {
                            Car carInstance = newCarWrapper[0];
                            Thread threadInstance = spawnedThreadWrapper[0];
                            if (carInstance != null) {

                                // Remove this instance from the carList
                                carList.remove(carInstance);
                                if (threadInstance != null) {
                                    // Remove the thread from carSimulationThreads
                                    carSimulationThreads.remove(threadInstance);
                                    // Run the delete method from the Car class
                                    carInstance.deleteCar();
                                }

                                // Remove the row containing the car details and the car graphic
                                Platform.runLater(new Runnable() {
                                    @Override
                                    public void run() {
                                        carAnim.stop();
                                        detailsDisplay.getChildren().remove(carInstance);
                                        mainPane.getChildren().remove(carGraphic);
                                    }
                                });
                            }
                        }
                    });

                    newCarWrapper[0] = newCar;
                    Point2D newCarXY = new Point2D(newCar.getX(), newCar.getY());
                    carList.put(newCar, newCarXY);
                    detailsDisplay.getChildren().addAll(newCar);

                    // Implement the  car graphics
                    String imageRotate = "-fx-rotate: 0;";
                    switch (newCar.getDirectionOfTravel()){
                        case NB -> imageRotate = "-fx-rotate: 0;";
                        case SB -> imageRotate = "-fx-rotate: 180;";
                        case WB -> imageRotate = "-fx-rotate: 270;";
                        case EB -> imageRotate = "-fx-rotate: 90;";
                    }
                    carGraphic.setStyle(
                            newCar.getCarColor() +
                            "-fx-pref-width: 60; -fx-pref-height: 60;" +
                            "-fx-background-size: contain; -fx-background-repeat: no-repeat;" +
                            "-fx-alignment: center;" + imageRotate
                    );


                    carAnim.getKeyFrames().add(new KeyFrame(Duration.millis(100), e -> {
                        carGraphic.setLayoutX(newCar.getX());
                        carGraphic.setLayoutY(newCar.getY());
                    }));
                    carAnim.setCycleCount(Animation.INDEFINITE);
                    mainPane.getChildren().add(carGraphic);
                    carAnim.play();

                    // Create a thread to manage this instance
                    Thread carThread = new Thread(newCar, "Thread-" + newCarName);
                    carThread.setDaemon(true);

                    // Save to the thread pointer wrapper so the "X" button can find it
                    spawnedThreadWrapper[0] = carThread;

                    // Add this thread to the carSimulationThreads list
                    carSimulationThreads.add(carThread);

                    // Fire up the background execution cycle pipeline loop
                    carThread.start();
                }
                else{
                    // Notification for too many cars
                    System.out.println("Too many cars!");
                }
            }
        });
        btnAddCar.setLayoutX(767);
        btnAddCar.setLayoutY(46);
        // Makes the button a big plus sign with a green background
        btnAddCar.setStyle(
                "-fx-background-color: green; -fx-text-fill: white; -fx-font-family: 'Arial Black'; " +
                "-fx-alignment: center; -fx-pref-height: 28; -fx-max-height: 28; -fx-min-height: 28;" +
                "-fx-pref-width: 30;  -fx-max-width: 30; -fx-padding: -5 0 0 0; -fx-font-size: 28;");
        mainPane.getChildren().addAll(btnAddCar);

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

        // Add 3 starter cars to the simulation
        for (int i = 0; i < 3; i++) {
            btnAddCar.fire();
        }

    }

    public static void main(String[] args) {
        launch(args);
    }


    // USED GEMINI AI TO HELP: Instantiates all the traffic lights and start their threads
    public void startTrafficSimulation() {
        for (TrafficLightLocation tll : TrafficLightLocation.values()) {
            // Create traffic light threads
            TrafficLight trafficLight = new TrafficLight(tll);

            // Add traffic light object to the list
            runningLights.put(tll, trafficLight);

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
        // Send update to GUI safely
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

    // Creates a car object at a random spawn point and passes the deletion instructions as a Runnable object
    public static Car spawnCar(String carName, Runnable deleteCar) {
        int randomSpawn = (int) ((Math.random() * 4) + 1);

        // case 1 = N, 2 = S, 3 = E, default = W
        switch (randomSpawn) {
            case 1 -> {
                return new Car(carName, DirectionOfTravel.NB, deleteCar);
            }
            case 2 -> {
                return new Car(carName, DirectionOfTravel.SB, deleteCar);
            }
            case 3 -> {
                return new Car(carName, DirectionOfTravel.EB, deleteCar);
            }
            default -> {
                return new Car(carName, DirectionOfTravel.WB, deleteCar);
            }
        }
    }


    // Stop and delete all Cars and the associated threads
    public static void simStop(){
        List<Car> carsToStop = new ArrayList<>(carList.keySet());
        // Delete all cars
        for (Car c : carsToStop) {
            if (c != null) {
                c.deleteCar();
            }
        }

        // Interrupt all threads
        for (Thread t : carSimulationThreads) {
            if (t != null && t.isAlive()) {
                t.interrupt();
            }
        }
        carSimulationThreads.clear();
        carList.clear();

    }

    // Getters
    public static boolean isPaused(){
        return isPaused;
    }

    public static Map<Car, Point2D> getCarList() {
        return carList;
    }

    public static Map<TrafficLightLocation, TrafficLight> getRunningLights(){
        return runningLights;
    }

    public static Map<TrafficLightLocation, Map<String, Circle>> getTrafficLightList(){
        return trafficLightList;
    }

    public static List<Thread> getActiveSimulationThreads(){
        return activeSimulationThreads;
    }
}
