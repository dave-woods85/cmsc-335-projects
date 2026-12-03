import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.util.Duration;
import java.time.LocalTime;

public class Car extends HBox implements Runnable {
    Thread t;
    private String name;
    private int x = 5;
    private int y= 5;
    private int mph = 45;
    private String status = "Stopped";

    enum Status{
        DRIVING, STOPPED_AT_LIGHT, PAUSED
    }

    // Constructor that spawns a car and creates an updating details row in the Details window
    Car(String carName){
        name = carName;
        t = new Thread();

        this.setStyle("-fx-background-color: #c1c1c1");
        // Labels for each information display
        Label lbCarID = new Label(carName);
        lbCarID.setStyle("-fx-border-color: black; -fx-font-size: 20; -fx-pref-width: 150;" +
                "-fx-alignment: center; -fx-font-family: 'Arial Black'; -fx-background-image: url('redcar.png');" +
                "-fx-background-size: contain; -fx-background-repeat: no-repeat; -fx-background-position: 10px");
        Label lbCarPos = new Label();
        lbCarPos.setStyle("-fx-border-color: black; -fx-font-size: 20; -fx-pref-width: 150;" +
                "-fx-alignment: center; -fx-font-family: 'Arial Black'");
        Label lbCarSpeed = new Label();
        lbCarSpeed.setStyle("-fx-border-color: black; -fx-font-size: 20; -fx-pref-width: 150;" +
                "-fx-alignment: center; -fx-font-family: 'Arial Black'");
        Label lbCarStatus = new Label();
        lbCarStatus.setStyle("-fx-border-color: black; -fx-font-size: 20; -fx-pref-width: 300;" +
                "-fx-alignment: center; -fx-font-family: 'Arial Black'");
        Button btnDelete = new Button("X");
        btnDelete.setStyle("-fx-border-color: black; -fx-background-color: red; -fx-text-fill: white;" +
                " -fx-pref-width: 40px; -fx-max-width: 40px; -fx-pref-height: 40px; -fx-max-height: 40px;" +
                " -fx-font-size: 20; -fx-font-family: 'Arial Black'; -fx-padding: 0;");

        // Create updating car details
        Timeline tlCarDetails = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            LocalTime currentTime = LocalTime.now();
            lbCarPos.setText(x + ", " + y);
            lbCarSpeed.setText(mph + "");
            lbCarStatus.setText(status);
        }), new KeyFrame(Duration.seconds(1)));
        //Add all the information boxes
        this.getChildren().addAll(lbCarID, lbCarPos, lbCarSpeed, lbCarStatus, btnDelete);
        // Start the time animation and keep it running
        tlCarDetails.setCycleCount(Animation.INDEFINITE);
        tlCarDetails.play();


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

    public String getStatus(){
        return status;
    }

    @Override
    public void run() {
        t.start();

    }
}
