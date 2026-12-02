package zip.nebula.client.feature.dungeonsolvers.terminal.solver;

public enum ShootTargetsWallDirection {
    EAST(67, 68),
    WEST(65, 64);

    private final int gapX;
    private final int targetX;

    ShootTargetsWallDirection(int gapX, int targetX) {
        this.gapX = gapX;
        this.targetX = targetX;
    }

    public int getGapX() {
        return this.gapX;
    }

    public int getTargetX() {
        return this.targetX;
    }

    public ShootTargetsWallDirection opposite() {
        return this == EAST ? WEST : EAST;
    }
}
