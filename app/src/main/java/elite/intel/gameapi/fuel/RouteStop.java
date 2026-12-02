package elite.intel.gameapi.fuel;

/**
 * A star system on the ship's route, where it is.
 */
public record RouteStop(String systemName, double x, double y, double z) {

    public RouteStop {
        if (systemName == null || systemName.isBlank()) {
            throw new IllegalArgumentException("A route stop needs a system name");
        }
    }

    public double distanceLy(RouteStop other) {
        double dx = x - other.x;
        double dy = y - other.y;
        double dz = z - other.z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
