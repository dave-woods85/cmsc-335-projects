import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/*
David Woods
CMSC335
7 Dec 2026
Project 3

This is the TimeDisplay class. It handles the display and update of the Local Time clock on the top right
of the Traffic GUI. This clock does not pause when the cars do. Should stay on local time.
 */

public class TimeDisplay extends VBox implements Runnable{
    String name;
    Thread t;
    // Set up the format as HH:MM:SS
    static DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss");

    TimeDisplay(String threadName) {
        name = threadName;
        t = new Thread(this, name);

        // Create a title label and a label for the clock to sit in
        Label lbLocalTime = new Label("Local Time");
        Label clockDisplay = new Label();

        // Set the font, background, position for the label and the clock
        lbLocalTime.setFont(new Font("Arial", 21));
        lbLocalTime.setStyle(
                "-fx-background-color: black; -fx-text-fill: white; -fx-border-color: white;"
        );
        clockDisplay.setFont(new Font("Arial Black", 26));
        clockDisplay.setStyle(
                "-fx-background-color: black; -fx-text-fill: #39FF14; -fx-border-color: white;"
        );
        lbLocalTime.setPrefWidth(150);
        lbLocalTime.setAlignment(Pos.CENTER);
        clockDisplay.setPrefWidth(150);
        clockDisplay.setAlignment(Pos.CENTER);
        this.setLayoutX(1030);
        this.setLayoutY(15);

    // Create clock animation and repeatedly set the label text
        Platform.runLater(() -> {
            Timeline clock = new Timeline(new KeyFrame(Duration.ZERO, e -> {
                LocalTime currentTime = LocalTime.now();
                clockDisplay.setText(currentTime.format(timeFormat));
            }), new KeyFrame(Duration.seconds(1)));

            // Start the time animation and keep it running
            clock.setCycleCount(Animation.INDEFINITE);
            clock.play();
        });

        // Add the labels to the TimeDisplay
        this.getChildren().addAll(lbLocalTime,clockDisplay);
    }

    // Returns the local time in format HH:MM:SS
    public static String timeStamp(){
        return LocalTime.now().format(timeFormat);
    }


    @Override
    public void run() {
        // Spawn the thread
        t.start();

    }
}
