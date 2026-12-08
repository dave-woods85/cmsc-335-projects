import javafx.geometry.Point2D;

/*
David Woods
CMSC335
7 Dec 2026
Project 3

This is the TrafficLight class. This handles the logic for the light changes. It also has a method to
return the current light color.
 */

public class TrafficLight implements Runnable{
    Point2D location;
    Thread t;
    private String name;
    private final TrafficLightLocation tlLoc;
    private TrafficLightColor tlc; // holds the current traffic light color
    private boolean stop = false; // set to true to stop the simulation
    private boolean changed = false; // true when the light has changed

    TrafficLight(TrafficLightLocation tll) {
        this.tlLoc = tll;
        tlc = TrafficLightColor.RED;
        location = tll.getColorXY("Red");
        TrafficGUI.changeLight(tlLoc, "Red");
    }

    // Start up the light.
    public void run() {
        while(!stop) {
            try {
                switch(tlc) {
                    case RED:
                        Thread.sleep(10000); // red for 10 seconds
                        break;
                    case YELLOW:
                        Thread.sleep(3000);  // yellow for 3 seconds
                        break;
                    case GREEN:
                        Thread.sleep(12000); // green for 12 seconds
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
                TrafficGUI.changeLight(tlLoc,"Green");
                break;
            case YELLOW:
                tlc = TrafficLightColor.RED;
                TrafficGUI.changeLight(tlLoc,"Red");
                break;
            case GREEN:
                tlc = TrafficLightColor.YELLOW;
                TrafficGUI.changeLight(tlLoc,"Yellow");
        }

        changed = true;
        notifyAll(); // signal that the light has changed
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


