import javafx.geometry.Point2D;
import java.util.Map;

// Provides position of spawn/despawn points depending on direction of travel
public enum DirectionOfTravel{
        NB(Map.of(
                "N", new Point2D(955, 760), // x = 980
                "End", new Point2D(955, 0)
        )),
        SB(Map.of(
                "S", new Point2D(875, 10), // x = 915
                "End", new Point2D(875, 775)
        )),
        EB(Map.of(
                "E", new Point2D(10, 630), // y = 650
                "End", new Point2D(1200, 630)
        )),
        WB(Map.of(
                "W", new Point2D(1190, 550), // y = 585
                "End", new Point2D(0 ,550)
        ));

    private final Map<String, Point2D> spawnPositions;

    DirectionOfTravel(Map<String, Point2D> spawnPositions) {
        this.spawnPositions = spawnPositions;
    }

    public Point2D getSpawnXY(String direction) {
        return spawnPositions.get(direction);
    }

}
