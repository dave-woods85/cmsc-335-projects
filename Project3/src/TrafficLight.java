import javafx.geometry.Point2D;
import javafx.scene.layout.HBox;
import java.util.Map;

// Set up the possible light colors
enum TrafficLightColor {
    RED, YELLOW, GREEN
}

// Set up the light color locations for each intersection
enum TrafficLightLocation {
    SOUTHBOUND_NE(Map.of(
            "Red", new Point2D(865, 174),
            "Yellow", new Point2D(865, 156),
            "Green", new Point2D(865, 139)
    )),
    SOUTHBOUND_SE(Map.of(
            "Red", new Point2D(865, 537),
            "Yellow", new Point2D(865, 519),
            "Green", new Point2D(865, 501)
    )),
    NORTHBOUND_NE(Map.of(
            "Red", new Point2D(1027, 335),
            "Yellow", new Point2D(1027, 354),
            "Green", new Point2D(1027, 371)
    )),
    NORTHBOUND_SE(Map.of(
            "Red", new Point2D(1030, 699),
            "Yellow", new Point2D(1030, 717),
            "Green", new Point2D(1030, 734)
    )),
    WESTBOUND_SW(Map.of(
            "Red", new Point2D(394, 540),
            "Yellow", new Point2D(412, 540),
            "Green", new Point2D(430, 540)
    )),
    WESTBOUND_SE(Map.of(
            "Red", new Point2D(1030, 540),
            "Yellow", new Point2D(1048, 540),
            "Green", new Point2D(1067, 540)
    )),
    EASTBOUND_SW(Map.of(
            "Red", new Point2D(226, 696),
            "Yellow", new Point2D(208, 696),
            "Green", new Point2D(190, 696)
    )),
    EASTBOUND_SE(Map.of(
            "Red", new Point2D(862, 695),
            "Yellow", new Point2D(843, 695),
            "Green", new Point2D(825, 695)
    ));

    private final Map<String, Point2D> colorPositions;

    TrafficLightLocation(Map<String, Point2D> colorPositions) {
        this.colorPositions = colorPositions;
    }

    public Point2D getCoordinateOf(String colorName) {
        return colorPositions.get(colorName);
    }
}



public class TrafficLight extends HBox implements Runnable{
    String location;
    Thread t;
    private TrafficLightColor tlc; // holds the current traffic light color
    private boolean stop = false; // set to true to stop the simulation
    private boolean changed = false; // true when the light has changed

    TrafficLight() {
        tlc = TrafficLightColor.RED;
    }

    //Constructor for a specific light at an intersection
    //
    TrafficLight(String lightLoc, TrafficLightColor init) {
        location = lightLoc;
        tlc = init;
        t = new Thread(this, location);
    }




    // Start up the light.
    public void run() {
        while(!stop) {
            try {
                switch(tlc) {
                    case GREEN:
                        Thread.sleep(10000); // green for 10 seconds
                        break;
                    case YELLOW:
                        Thread.sleep(2000);  // yellow for 2 seconds
                        break;
                    case RED:
                        Thread.sleep(12000); // red for 12 seconds
                        break;
                }
            } catch(InterruptedException exc) {
                System.out.println(exc);
            }
            changeColor();
        }
    }

    // Change color.
    synchronized void changeColor() {
        switch(tlc) {
            case RED:
                tlc = TrafficLightColor.GREEN;
                break;
            case YELLOW:
                tlc = TrafficLightColor.RED;
                break;
            case GREEN:
                tlc = TrafficLightColor.YELLOW;
        }

        changed = true;
        notify(); // signal that the light has changed
    }

    // Wait until a light change occurs.
    synchronized void waitForChange() {
        try {
            while(!changed)
                wait(); // wait for light to change
            changed = false;
        } catch(InterruptedException exc) {
            System.out.println(exc);
        }
    }

    // Return current color.
    synchronized TrafficLightColor getColor() {
        return tlc;
    }

    // Stop the traffic light.
    synchronized void cancel() {
        stop = true;
    }
}


