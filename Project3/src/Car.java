import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.util.Duration;
import java.util.List;
import java.util.Map;
/*
David Woods
CMSC335
7 Dec 2026
Project 3

This is the Car class that handles the creation of the car details rows that are placed in the
details window. It also handles the logic for driving, stopping at lights, and avoiding the car in front (sort of),
as well as the dynamic updates for the car information. If the cars are spawned too quickly,
they will spawn on each other and ignore the distance between them.
 */

public class Car extends HBox implements Runnable {
    private Thread myActiveThread;
    private Timeline tlCarDetails;
    private String name;
    // Made fields volatile that update constantly
    private volatile boolean endSimulation = false;
    private volatile int x;
    private volatile int y;
    private volatile int mph;
    private volatile Point2D nearestLight;
    private volatile Car carInFront;
    private volatile int distanceToDespawn;
    private Button btnDelete;
    private String carColor;
    private DirectionOfTravel directionOfTravel;
    private CarStatus status = CarStatus.STOPPED_AT_LIGHT;
    private List<Thread> activeLights = TrafficGUI.getActiveSimulationThreads();

    // Constructor that spawns a car and creates an updating details row in the Details window
    Car(String carName, DirectionOfTravel direction, Runnable deleteCarRequest){
        name = carName;
        directionOfTravel = direction;
        carColor = carColor();

        this.setStyle("-fx-background-color: #c1c1c1");
        // Labels for each information display
        Label lbCarID = new Label(carName);
        lbCarID.setStyle(
                "-fx-border-color: black; -fx-font-size: 20; -fx-pref-width: 150;" +
                "-fx-alignment: center; -fx-font-family: 'Arial Black';" + carColor +
                "-fx-background-size: contain; -fx-background-repeat: no-repeat; -fx-background-position: 10px");
        Label lbCarPos = new Label();
        lbCarPos.setStyle(
                "-fx-border-color: black; -fx-font-size: 20; -fx-pref-width: 190;" +
                "-fx-alignment: center; -fx-font-family: 'Arial Black'");
        Label lbCarSpeed = new Label();
        lbCarSpeed.setStyle(
                "-fx-border-color: black; -fx-font-size: 20; -fx-pref-width: 135;" +
                "-fx-alignment: center; -fx-font-family: 'Arial Black'");
        Label lbCarStatus = new Label();
        lbCarStatus.setStyle(
                "-fx-border-color: black; -fx-font-size: 20; -fx-pref-width: 280;" +
                "-fx-alignment: center; -fx-font-family: 'Arial Black'");
        btnDelete = new Button("X");
        btnDelete.setStyle(
                "-fx-border-color: black; -fx-background-color: red; -fx-text-fill: white;" +
                " -fx-pref-width: 30px; -fx-max-width: 30px; -fx-pref-height: 20px; -fx-max-height: 20px;" +
                " -fx-font-size: 20; -fx-font-family: 'Arial Black'; -fx-padding: 0;");

        // Set car spawn location
        switch(direction) {
            case EB -> {
                Point2D coordsXY = direction.getSpawnXY("E");
                this.x = (int) coordsXY.getX();
                this.y = (int) coordsXY.getY();
                break;
            }
            case WB -> {
                Point2D coordsXY = direction.getSpawnXY("W");
                this.x = (int) coordsXY.getX();
                this.y = (int) coordsXY.getY();
                break;
            }
            case NB -> {
                Point2D coordsXY = direction.getSpawnXY("N");
                this.x = (int) coordsXY.getX();
                this.y = (int) coordsXY.getY();
                break;
            }
            case SB -> {
                Point2D coordsXY = direction.getSpawnXY("S");
                this.x = (int) coordsXY.getX();
                this.y = (int) coordsXY.getY();
                break;
            }
        }

        // Create updating car details
        tlCarDetails = new Timeline(new KeyFrame(Duration.millis(100), e -> {
            lbCarPos.setText("(" + x + ", " + y + ") " + direction);
            lbCarSpeed.setText(mph + " mph");
            lbCarStatus.setText(status.name());
        }));
        // Add all the information boxes
        this.getChildren().addAll(lbCarID, lbCarPos, lbCarSpeed, lbCarStatus, btnDelete);
        // Start the time animation and keep it running
        tlCarDetails.setCycleCount(Animation.INDEFINITE);

        // Let main GUI decide when updates happen
        Platform.runLater(() -> {
            tlCarDetails.play();
        });

        btnDelete.setOnAction(actionEvent -> {
            // Stop the animation for the details block
            tlCarDetails.stop();
            // run method for car and thread removal
            deleteCar();

            // Delete request from main GUI thread
            if (deleteCarRequest != null) {
                deleteCarRequest.run();
            }
        });

    }

    // Randomly chooses a .png from redcar, bluecar, or greencar
    private String carColor(){
        // Default car color to red
        String color = "-fx-background-image: url('redcar.png'); " ;
        int randomColor;
        // returns 1 2 or 3 for the random color choice
         randomColor = (int) ((Math.random() * 3) + 1);

         switch(randomColor) {
             case 1: {
                 color = "-fx-background-image: url('redcar.png'); ";
                 break;
             }
             case 2: {
                 color = "-fx-background-image: url('bluecar.png'); ";
                 break;
             }
             case 3: {
                 color = "-fx-background-image: url('greencar.png'); ";
                 break;
             }
         }

                 return color;
    }

    // All travel methods hold the logic for the cars driving, pausing, stopping at lights, and
    // despawning when the end of the path is reached.
    void travelE() throws InterruptedException {
        int end = (int) this.directionOfTravel.getSpawnXY("End").getX(); // x = 1200
        // Set initial distances
        distanceToDespawn = end - x;
        // Grab the TrafficLights from the list
        TrafficLight firstLight = TrafficGUI.getRunningLights().get(TrafficLightLocation.EASTBOUND_SW);
        TrafficLight secondLight = TrafficGUI.getRunningLights().get(TrafficLightLocation.EASTBOUND_SE);
        // Driving logic
        while (!endSimulation && distanceToDespawn > 4) {
            // Check for simulation global pause
            try {
                if (TrafficGUI.isPaused()) {
                    Thread.sleep(50);
                    continue; // Skip to the beginning of the loop
                }
            } catch (InterruptedException e) {
                this.endSimulation = true;
                Thread.currentThread().interrupt();
                break;
            }

            // Update this cars location in the global list
            TrafficGUI.getCarList().put(this, new Point2D(this.x, this.y));

            // Establish nearest car in front and the red light locations (for stopping at the bar)
            carInFront = this.getCarInFront();
            TrafficLight nextLight = null;
            boolean carStop = false;

            Point2D thisCarP2D = new Point2D(this.getX(), this.getY());
            // Create 2 points for the first and second lights in this lane
            Point2D firstLightLoc = TrafficLightLocation.EASTBOUND_SW.getColorXY("Red");
            Point2D secondLightLoc = TrafficLightLocation.EASTBOUND_SE.getColorXY("Red");

            // Figure out which light is next
            if (this.x <= firstLightLoc.getX()) {
                nextLight = firstLight;
                nearestLight = firstLightLoc;
            } else if (this.x <= secondLightLoc.getX()) {
                nextLight = secondLight;
                nearestLight = secondLightLoc;
            } else {
                nextLight = null;
            }

            // Check distance to car in front (if there is one) and stop
            if (carInFront != null && !carInFront.equals(this)) {
                Point2D carInFrontP2D = new Point2D(carInFront.getX(), carInFront.getY());
                if (carInFrontP2D.getX() - this.x < 75) {
                    this.status = CarStatus.STOPPED_IN_TRAFFIC;
                    this.mph = 0;
                    carStop = true;
                }
            }

            if (!carStop && nextLight != null && nearestLight != null) {
                // Get the color of the next light
                TrafficLightColor currentColor = nextLight.getColor();

                if (currentColor == TrafficLightColor.RED) {
                    if (this.x + 50 >= nearestLight.getX() && this.x < nearestLight.getX()) {
                        this.status = CarStatus.STOPPED_AT_LIGHT;
                        this.mph = 0;
                        carStop = true;
                    }
                }
            }


            if (carStop) {
                try {
                    Thread.sleep(100);
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println(this.name + " Interrupted");
                    break;
                }
            } else {
                try {
                    status = CarStatus.DRIVING;
                    distanceToDespawn = end - x;
                    x += 5;
                    this.mph = 30;
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println(this.name + " Interrupted");
                }


            }


        }
        // Remove the car once it leaves the map
        Platform.runLater(() -> {
            btnDelete.fire();
        });
    }



    void travelW() throws InterruptedException {
        int end = (int) this.directionOfTravel.getSpawnXY("End").getX(); // x = 0
        // Set initial distances
        distanceToDespawn = x - end;
        // Grab the TrafficLights from the list
        TrafficLight firstLight = TrafficGUI.getRunningLights().get(TrafficLightLocation.WESTBOUND_SE);
        TrafficLight secondLight = TrafficGUI.getRunningLights().get(TrafficLightLocation.WESTBOUND_SW);
        // Driving logic
        while(!endSimulation && distanceToDespawn > 4) {
            // Check for simulation global pause
            try {
                if (TrafficGUI.isPaused()) {
                    Thread.sleep(50);
                    continue; // Skip to the beginning of the loop
                }
            } catch (InterruptedException e){
                this.endSimulation = true;
                Thread.currentThread().interrupt();
                break;
            }
            // Update this cars location in the global list
            TrafficGUI.getCarList().put(this, new Point2D(this.x, this.y));

            // Establish nearest car in front and the red light locations (for stopping at the bar)
            carInFront = this.getCarInFront();
            TrafficLight nextLight = null;
            boolean carStop = false;

            Point2D thisCarP2D = new Point2D(this.getX(), this.getY());
            // Create 2 points for the first and second lights in this lane
            Point2D firstLightLoc = TrafficLightLocation.WESTBOUND_SE.getColorXY("Red");
            Point2D secondLightLoc = TrafficLightLocation.WESTBOUND_SW.getColorXY("Red");

            // Figure out which light is next
            if (this.x >= firstLightLoc.getX()) {
                nextLight = firstLight;
                nearestLight = firstLightLoc;
            } else if (this.x >= secondLightLoc.getX()) {
                nextLight = secondLight;
                nearestLight = secondLightLoc;
            } else {
                nextLight = null;
            }

            // Check distance to car in front (if there is one) and stop
            if (carInFront != null && !carInFront.equals(this)) {
                Point2D carInFrontP2D = new Point2D(carInFront.getX(), carInFront.getY());
                if (this.x - carInFrontP2D.getX() < 75) {
                    this.status = CarStatus.STOPPED_IN_TRAFFIC;
                    this.mph = 0;
                    carStop = true;
                }
            }

            if (!carStop && nextLight != null && nearestLight != null) {
                // Get the color of the next light
                TrafficLightColor currentColor = nextLight.getColor();

                // Stop if the next step will pass the intersection during a red light
                if (currentColor == TrafficLightColor.RED) {
                    if (this.x - 5 <= nearestLight.getX() && this.x > nearestLight.getX()) {
                        this.status = CarStatus.STOPPED_AT_LIGHT;
                        this.mph = 0;
                        carStop = true;
                    }
                }
            }

            if (carStop) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e){
                    this.endSimulation = true;
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            else {
                try {
                    status = CarStatus.DRIVING;
                    distanceToDespawn = x - end;
                    x -= 5;
                    this.mph = 30;
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println(this.name + " Interrupted");
                }

            }
        }
        // Remove the car once it leaves the map
        btnDelete.fire();

    }

    void travelN() throws InterruptedException {
        int end = (int) this.directionOfTravel.getSpawnXY("End").getY(); // y = 0
        // Set initial distances
        distanceToDespawn = y - end;
        // Grab the TrafficLights from the list
        TrafficLight firstLight = TrafficGUI.getRunningLights().get(TrafficLightLocation.NORTHBOUND_SE);
        TrafficLight secondLight = TrafficGUI.getRunningLights().get(TrafficLightLocation.NORTHBOUND_NE);
        // Driving logic
        while(!endSimulation && distanceToDespawn > 4) {
            // Check for simulation global pause
            try {
                if (TrafficGUI.isPaused()) {
                    Thread.sleep(50);
                    continue; // Skip to the beginning of the loop
                }
            } catch (InterruptedException e){
                this.endSimulation = true;
                Thread.currentThread().interrupt();
                break;
            }
            // Update this cars location in the global list
            TrafficGUI.getCarList().put(this, new Point2D(this.x, this.y));

            // Establish nearest car in front and the red light locations (for stopping at the bar)
            carInFront = this.getCarInFront();
            TrafficLight nextLight = null;
            boolean carStop = false;

            Point2D thisCarP2D = new Point2D(this.getX(), this.getY());
            // Create 2 points for the first and second lights in this lane
            Point2D firstLightLoc = TrafficLightLocation.NORTHBOUND_SE.getColorXY("Red");
            Point2D secondLightLoc = TrafficLightLocation.NORTHBOUND_NE.getColorXY("Red");

            // Figure out which light is next
            if (this.y >= firstLightLoc.getY()) {
                nextLight = firstLight;
                nearestLight = firstLightLoc;
            } else if (this.y >= secondLightLoc.getY()) {
                nextLight = secondLight;
                nearestLight = secondLightLoc;
            } else {
                nextLight = null;
            }

            // Check distance to car in front (if there is one) and stop
            if (carInFront != null && !carInFront.equals(this)) {
                Point2D carInFrontP2D = new Point2D(carInFront.getX(), carInFront.getY());
                if (this.y - carInFrontP2D.getY() < 75) {
                    this.status = CarStatus.STOPPED_IN_TRAFFIC;
                    this.mph = 0;
                    carStop = true;
                }
            }

            if (!carStop && nextLight != null && nearestLight != null) {
                // Get the color of the next light
                TrafficLightColor currentColor = nextLight.getColor();

                if (currentColor == TrafficLightColor.RED) {
                    if (this.y - 5 <= nearestLight.getY() && this.y > nearestLight.getY()) {
                        this.status = CarStatus.STOPPED_AT_LIGHT;
                        this.mph = 0;
                        carStop = true;
                    }
                }
            }

            if (carStop) {
                try{
                Thread.sleep(100);
                } catch (InterruptedException e){
                    this.endSimulation = true;
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            else {
                try {
                    status = CarStatus.DRIVING;
                    distanceToDespawn = y - end;
                    y -= 5;
                    this.mph = 30;
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println(this.name + " Interrupted");
                }

            }
        }
        // Remove the car once it leaves the map
        btnDelete.fire();

    }

    void travelS() throws InterruptedException {
        int end = (int) this.directionOfTravel.getSpawnXY("End").getY(); // y = 775
        // Set initial distances
        distanceToDespawn = end - y;
        // Grab the TrafficLights from the list
        TrafficLight firstLight = TrafficGUI.getRunningLights().get(TrafficLightLocation.SOUTHBOUND_NE);
        TrafficLight secondLight = TrafficGUI.getRunningLights().get(TrafficLightLocation.SOUTHBOUND_SE);
        // Driving logic
        while(!endSimulation && distanceToDespawn > 4) {
            // Check for simulation global pause
            try {
                if (TrafficGUI.isPaused()) {
                    Thread.sleep(50);
                    continue; // Skip to the beginning of the loop
                }
            } catch (InterruptedException e){
                this.endSimulation = true;
                Thread.currentThread().interrupt();
                break;
            }
            // Update this cars location in the global list
            TrafficGUI.getCarList().put(this, new Point2D(this.x, this.y));

            // Establish nearest car in front and the red light locations (for stopping at the bar)
            carInFront = this.getCarInFront();
            TrafficLight nextLight = null;
            boolean carStop = false;

            Point2D thisCarP2D = new Point2D(this.getX(), this.getY());
            // Create 2 points for the first and second lights in this lane
            Point2D firstLightLoc = TrafficLightLocation.SOUTHBOUND_NE.getColorXY("Red");
            Point2D secondLightLoc = TrafficLightLocation.SOUTHBOUND_SE.getColorXY("Red");

            // Figure out which light is next
            if (this.y <= firstLightLoc.getY()) {
                nextLight = firstLight;
                nearestLight = firstLightLoc;
            } else if (this.y <= secondLightLoc.getY()) {
                nextLight = secondLight;
                nearestLight = secondLightLoc;
            } else {
                nextLight = null;
            }

            // Check distance to car in front (if there is one) and stop
            if (carInFront != null && !carInFront.equals(this)) {
                Point2D carInFrontP2D = new Point2D(carInFront.getX(), carInFront.getY());
                if (carInFrontP2D.getY() - this.y  < 75) {
                    this.status = CarStatus.STOPPED_IN_TRAFFIC;
                    this.mph = 0;
                    carStop = true;
                }
            }

            if (!carStop && nextLight != null && nearestLight != null) {
                // Get the color of the next light
                TrafficLightColor currentColor = nextLight.getColor();

                if (currentColor == TrafficLightColor.RED) {
                    if (this.y + 50 >= nearestLight.getY() && this.y < nearestLight.getY()) {
                        this.status = CarStatus.STOPPED_AT_LIGHT;
                        this.mph = 0;
                        carStop = true;
                    }
                }
            }

            if (carStop) {
                try{
                Thread.sleep(100);
                } catch (InterruptedException e){
                    this.endSimulation = true;
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            else {
                try {
                    status = CarStatus.DRIVING;
                    distanceToDespawn = end - y;
                    y += 5;
                    this.mph = 30;
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println(this.name + " Interrupted");
                }

            }
        }
        // Remove the car once it leaves the map
        btnDelete.fire();

    }


    // Method for finding the nearest car in front of the current car.
    // Does not work properly if two cars happen to spawn in the same location.
    public Car getCarInFront(){
        // Grab the carList from the main GUI thread
        Map<Car, Point2D> carList = TrafficGUI.getCarList();
        DirectionOfTravel carDir = this.directionOfTravel;
        Point2D carLoc = carList.get(this);
        Car nearest = this;
        // Set an initial very high distance
        int distanceToNearest = 99999;
        // loop through the carList looking for the nearestCar's distance to this car
        switch (carDir){
            case EB -> {
                for (Car c : carList.keySet()){
                    // Only look at cars travelling the same direction
                    if (c.directionOfTravel == carDir) {
                        // Look for a car with a higher x value (which would be a car in front going EB)
                        int distanceToNext = (int)(c.getX() - carLoc.getX());
                        if (distanceToNext > 0 &&carLoc.distance(carList.get(c)) > 0 && distanceToNext < distanceToNearest) {
                            distanceToNearest = distanceToNext;
                            nearest = c;
                        }
                    }
                }
                return nearest;

            }
            case WB -> {
                for (Car c : carList.keySet()){
                    // Only look at cars travelling the same direction
                    if (c.directionOfTravel == carDir) {
                        // Look for a car with a lower x value (which would be a car in front going WB)
                        int distanceToNext = (int)(carLoc.getX() - c.getX());
                        if (distanceToNext > 0 &&carLoc.distance(carList.get(c)) > 0 && distanceToNext < distanceToNearest) {
                            distanceToNearest = distanceToNext;
                            nearest = c;
                        }
                    }
                }
                return nearest;

            }
            case NB -> {
                for (Car c : carList.keySet()){
                    // Only look at cars travelling the same direction
                    if (c.directionOfTravel == carDir) {
                        // Look for a car with a lower x value (which would be a car in front going WB)
                        int distanceToNext = (int)(carLoc.getY() - c.getY());
                        if (distanceToNext > 0 &&carLoc.distance(carList.get(c)) > 0 && distanceToNext < distanceToNearest) {
                            distanceToNearest = distanceToNext;
                            nearest = c;
                        }
                    }
                }
                return nearest;

            }
            case SB -> {
                for (Car c : carList.keySet()){
                    // Only look at cars travelling the same direction
                    if (c.directionOfTravel == carDir) {
                        // Look for a car with a lower x value (which would be a car in front going WB)
                        int distanceToNext = (int)(c.getY() - carLoc.getY());
                        if (distanceToNext > 0 &&carLoc.distance(carList.get(c)) > 0 && distanceToNext < distanceToNearest) {
                            distanceToNearest = distanceToNext;
                            nearest = c;
                        }
                    }
                }
                return nearest;

            }

        }
        // Return the car that the method was used on if there are no cars in front
        return null;
    }

    // method for stopping the cars travel and removing the carWorker thread
    public void deleteCar() {
        this.endSimulation = true;
        if (myActiveThread != null) {
            myActiveThread.interrupt(); // Wake thread up out of sleeps instantly
        }
        TrafficGUI.getCarList().remove(this);
    }

    // Getters
    public int getX(){
        return x;
    }

    public int getY() {
        return y;
    }

    public int getMPH(){
        return mph;
    }

    public String getCarColor(){
        return carColor;
    }

    public DirectionOfTravel getDirectionOfTravel(){
        return directionOfTravel;
    }

    public CarStatus getStatus(){
        return status;
    }

    @Override
    public void run() {
        // Spawns worker threads for each travelling car depending on direction
        switch (directionOfTravel) {
            case NB -> {
                Thread carWorker = new Thread(() -> {
                    this.myActiveThread = Thread.currentThread();
                    try {
                        travelN();
                    } catch (InterruptedException e) {
                        System.out.println("Travel N Interrupted");
                    }

                });
                carWorker.setDaemon(true);
                carWorker.start();
            }
            case SB -> {
                Thread carWorker = new Thread(() -> {
                    this.myActiveThread = Thread.currentThread();
                    try {
                        travelS();
                    } catch (InterruptedException e) {
                        System.out.println("Travel S Interrupted");
                    }

                });
                carWorker.setDaemon(true);
                carWorker.start();
            }
            case EB -> {
                Thread carWorker = new Thread(() -> {
                    this.myActiveThread = Thread.currentThread();
                    try {
                        travelE();
                    } catch (InterruptedException e) {
                        System.out.println("Travel E Interrupted");
                    }

                });
                carWorker.setDaemon(true);
                carWorker.start();
            }
            case WB -> {
                Thread carWorker = new Thread(() -> {
                    this.myActiveThread = Thread.currentThread();
                    try {
                        travelW();
                    } catch (InterruptedException e) {
                        System.out.println("Travel W Interrupted");
                    }

                });
                carWorker.setDaemon(true);
                carWorker.start();

            }
        }

    }
}
