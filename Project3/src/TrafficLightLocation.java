import javafx.geometry.Point2D;
import java.util.Map;

/*
David Woods
CMSC335
7 Dec 2026
Project 3

This is the TrafficLightLocation Enumeration class. It holds the locations for each of the indicator lights
for the traffic light images. There is a getter method for returning the color Position2D.
 */

// Set up the light color positions for each intersection
public enum TrafficLightLocation {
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

    public Point2D getColorXY(String colorName) {
        return colorPositions.get(colorName);
    }
}