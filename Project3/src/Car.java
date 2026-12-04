import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Point2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.util.Duration;
import java.time.LocalTime;

public class Car extends HBox implements Runnable {
    Thread t;
    private String name;
    private int x;
    private int y;
    private int mph;
    private int distanceToLight;
    private int distanceToTraffic;
    private int distanceToDespawn;
    private String carColor;
    private DirectionOfTravel directionOfTravel;
    private CarStatus status = CarStatus.STOPPED_AT_LIGHT;

    // Constructor that spawns a car and creates an updating details row in the Details window
    Car(String carName, DirectionOfTravel direction){
        name = carName;
        t = new Thread();
        directionOfTravel = direction;
        carColor = carColor();

        this.setStyle("-fx-background-color: #c1c1c1");
        // Labels for each information display
        Label lbCarID = new Label(carName);
        lbCarID.setStyle("-fx-border-color: black; -fx-font-size: 20; -fx-pref-width: 150;" +
                "-fx-alignment: center; -fx-font-family: 'Arial Black';" + carColor +
                "-fx-background-size: contain; -fx-background-repeat: no-repeat; -fx-background-position: 10px");
        Label lbCarPos = new Label();
        lbCarPos.setStyle("-fx-border-color: black; -fx-font-size: 20; -fx-pref-width: 190;" +
                "-fx-alignment: center; -fx-font-family: 'Arial Black'");
        Label lbCarSpeed = new Label();
        lbCarSpeed.setStyle("-fx-border-color: black; -fx-font-size: 20; -fx-pref-width: 135;" +
                "-fx-alignment: center; -fx-font-family: 'Arial Black'");
        Label lbCarStatus = new Label();
        lbCarStatus.setStyle("-fx-border-color: black; -fx-font-size: 20; -fx-pref-width: 280;" +
                "-fx-alignment: center; -fx-font-family: 'Arial Black'");
        Button btnDelete = new Button("X");
        btnDelete.setStyle("-fx-border-color: black; -fx-background-color: red; -fx-text-fill: white;" +
                " -fx-pref-width: 40px; -fx-max-width: 40px; -fx-pref-height: 40px; -fx-max-height: 40px;" +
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


        // Car logic for driving and stopping at lights
        // Set initial distances
        distanceToDespawn = (int) (directionOfTravel.getSpawnXY("End").getX() - x);
            switch (directionOfTravel) {
                case NB -> {
                    break;
                }
                case SB -> {
                    break;
                }
                case EB -> {
                    Thread carWorker = new Thread(() -> {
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
                    break;
                }
            }










        // Create updating car details
        Timeline tlCarDetails = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            LocalTime currentTime = LocalTime.now();
            lbCarPos.setText("("+ x + ", " + y +") " + direction);
            lbCarSpeed.setText(mph + " mph");
            lbCarStatus.setText(status.name());
        }), new KeyFrame(Duration.seconds(1)));
        //Add all the information boxes
        this.getChildren().addAll(lbCarID, lbCarPos, lbCarSpeed, lbCarStatus, btnDelete);
        // Start the time animation and keep it running
        tlCarDetails.setCycleCount(Animation.INDEFINITE);
        tlCarDetails.play();


    }

    // Randomly chooses a .png from redcar, bluecar, or greencar
    private String carColor(){
        // Default car color to red
        String color = "-fx-background-image: url('redcar.png'); " ;
        int randomColor;
        // returns 1 2 or 3 for the random color choice
         randomColor = (int) ((Math.random() *3 ) + 1);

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

    // TODO: Create the rest of the travel methods and handle despawning
    // Begins Eastbound travel until the despawn point and then removes the Car and its threads
    void travelE() throws InterruptedException {
        int end = (int) this.directionOfTravel.getSpawnXY("End").getX();
        while(distanceToDespawn > 4) {

            try {
                distanceToDespawn = end - x;
                x += 5;
                Thread.sleep(100);
            }
            catch(InterruptedException e){
                Thread.currentThread().interrupt();
                System.out.println(this.name + " Interrupted");
            }
        }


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

    public CarStatus getStatus(){
        return status;
    }

    @Override
    public void run() {
        t.start();

    }
}
