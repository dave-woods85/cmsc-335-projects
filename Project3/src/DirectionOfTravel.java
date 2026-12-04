import javafx.geometry.Point2D;
import java.util.Map;

// Provides position of spawn/despawn points depending on direction of travel
public enum DirectionOfTravel{
        NB(Map.of(
                "N", new Point2D(980, 760),
                "End", new Point2D(980, 0)
        )),
        SB(Map.of(
                "S", new Point2D(915, 10),
                "End", new Point2D(915, 775)
        )),
        EB(Map.of(
                "E", new Point2D(10, 650),
                "End", new Point2D(1200, 650)
        )),
        WB(Map.of(
                "W", new Point2D(1190, 585),
                "End", new Point2D(0 ,585)
        ));

    private final Map<String, Point2D> spawnPositions;

    DirectionOfTravel(Map<String, Point2D> spawnPositions) {
        this.spawnPositions = spawnPositions;
    }

    public Point2D getSpawnXY(String direction) {
        return spawnPositions.get(direction);
    }

}
