import javafx.scene.layout.HBox;

// Set up the possible light colors
enum TrafficLightColor {
    RED, YELLOW, GREEN
}

// Set up the light locations for each intersection (Based on the red light location)
enum TrafficLightLocation{
    SOUTHBOUND_NE("Southbound NE Light", 865, 174),
    SOUTHBOUND_SE("Southbound SE Light", 865, 537),
    NORTHBOUND_NE("Northbound NE Light", 1027, 335),
    NORTHBOUND_SE("Northbound SE Light", 1030, 699),
    WESTBOUND_SW("Westbound SW Light", 394, 540),
    WESTBOUND_SE("Westbound SE Light", 1030, 540),
    EASTBOUND_SW("Eastbound SW Light", 226, 696),
    EASTBOUND_SE("Eastbound SE Light", 862, 695);

    private final String lightName;
    private final int x;
    private final int y;

    TrafficLightLocation(String lightName, int x, int y){
        this.lightName = lightName;
        this.x = x;
        this.y = y;

    }

    //Getters
    public String getLightName(){
        return lightName;
    }
    public int getLightX(){
        return x;
    }
    public int getLightY(){
        return y;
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


