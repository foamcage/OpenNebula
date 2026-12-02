package zip.nebula.client.util.pathfinding.hyperlane.world;

import java.util.Collections;
import java.util.List;
import net.minecraft.world.phys.AABB;

public final class HyperlaneBlockEntry {
    public static final int FLAG_AIR = 1;
    public static final int FLAG_WATER = 2;
    public static final int FLAG_LAVA = 4;
    public static final int FLAG_CLIMBABLE = 8;
    public static final int FLAG_BUBBLE_UP = 16;
    public static final int FLAG_BUBBLE_DOWN = 32;
    public static final int FLAG_FENCE_OR_WALL = 64;
    public static final int FLAG_CARPET = 128;
    public static final int FLAG_SNOW_LAYER = 256;
    public static final int FLAG_STAIR = 512;
    public static final int FLAG_TRAPDOOR = 1024;
    public static final int FLAG_LILYPAD = 2048;
    public static final int FLAG_HAZARD = 4096;
    public static final int FLAG_FULL_TOP = 8192;
    public static final int FLAG_DYNAMIC_SHAPE = 16384;
    public static final int FLAG_PASSABLE_DECORATION = 32768;
    public static final int FLAG_SMALL_SOLID = 65536;
    public static final int FLAG_TALL_BARRIER = 131072;
    public static final int FLAG_NON_SUPPORTING = 262144;
    public static final int FLAG_HALF_SLAB = 524288;
    public static final int FLAG_SPECIAL_CLIMB_OR_PAD = 1048576;
    public static final int FLAG_INTERACTABLE = 2097152;
    public static final int FLAG_SLIME = 4194304;
    public static final int FLAG_DAMAGE_HAZARD = 8388608;
    public static final int FLAG_HONEY = 16777216;

    public static final HyperlaneBlockEntry AIR_ENTRY = new HyperlaneBlockEntry(
        0,
        FLAG_AIR | FLAG_PASSABLE_DECORATION | FLAG_NON_SUPPORTING,
        0,
        0,
        0,
        0,
        0.0F,
        0,
        0.0F,
        0.0F,
        0.6F,
        1.0F,
        1.0F,
        0.0F,
        "Block{minecraft:air}",
        Collections.emptyList()
    );

    public final int stateId;
    public final int flags;
    public final int walkabilityClass;
    public final int stepHeightSixteenths;
    public final int shapeIndex;
    public final int stairMetadata;
    public final float fluidHeight;
    public final int offsetType;
    public final float maxHorizontalOffset;
    public final float maxVerticalOffset;
    public final float friction;
    public final float speedFactor;
    public final float jumpFactor;
    public final float bounceRestitution;
    public final String name;
    public final List<AABB> collisionBoxes;
    private final double computedTopHeight;

    public HyperlaneBlockEntry(
        int stateId,
        int flags,
        int walkabilityClass,
        int stepHeightSixteenths,
        int shapeIndex,
        int stairMetadata,
        float fluidHeight,
        int offsetType,
        float maxHorizontalOffset,
        float maxVerticalOffset,
        float friction,
        float speedFactor,
        float jumpFactor,
        float bounceRestitution,
        String name,
        List<AABB> collisionBoxes
    ) {
        this.stateId = stateId;
        this.flags = flags;
        this.walkabilityClass = walkabilityClass;
        this.stepHeightSixteenths = stepHeightSixteenths;
        this.shapeIndex = shapeIndex;
        this.stairMetadata = stairMetadata;
        this.fluidHeight = fluidHeight;
        this.offsetType = offsetType;
        this.maxHorizontalOffset = maxHorizontalOffset;
        this.maxVerticalOffset = maxVerticalOffset;
        this.friction = friction;
        this.speedFactor = speedFactor;
        this.jumpFactor = jumpFactor;
        this.bounceRestitution = bounceRestitution;
        this.name = name != null ? name : "";
        this.collisionBoxes = collisionBoxes != null ? collisionBoxes : Collections.emptyList();
        this.computedTopHeight = computeTopHeightInternal(stepHeightSixteenths, flags, this.collisionBoxes);
    }

    private static double computeTopHeightInternal(int stepHeightSixteenths, int flags, List<AABB> boxes) {
        if ((flags & FLAG_TALL_BARRIER) != 0 || (flags & FLAG_FENCE_OR_WALL) != 0) {
            if (stepHeightSixteenths > 0) {
                return stepHeightSixteenths / 16.0;
            }
            return boxes.isEmpty() ? 0.0 : 1.5;
        }
        if (!boxes.isEmpty()) {
            double maxY = 0.0;
            for (int i = 0, n = boxes.size(); i < n; i++) {
                double boxMax = boxes.get(i).maxY;
                if (boxMax > maxY) {
                    maxY = boxMax;
                }
            }
            if (maxY > 0.0) {
                return maxY;
            }
        }
        return stepHeightSixteenths > 0 ? (stepHeightSixteenths / 16.0) : 0.0;
    }

    public boolean isAir() {
        return (this.flags & FLAG_AIR) != 0;
    }

    public boolean isWater() {
        return (this.flags & FLAG_WATER) != 0;
    }

    public boolean isLava() {
        return (this.flags & FLAG_LAVA) != 0;
    }

    public boolean isLiquid() {
        return (this.flags & (FLAG_WATER | FLAG_LAVA)) != 0;
    }

    public boolean isClimbable() {
        return (this.flags & FLAG_CLIMBABLE) != 0;
    }

    public boolean isBubbleUp() {
        return (this.flags & FLAG_BUBBLE_UP) != 0;
    }

    public boolean isBubbleDown() {
        return (this.flags & FLAG_BUBBLE_DOWN) != 0;
    }

    public boolean isFenceOrWall() {
        return (this.flags & (FLAG_FENCE_OR_WALL | FLAG_TALL_BARRIER)) != 0;
    }

    public boolean isCarpet() {
        return (this.flags & FLAG_CARPET) != 0;
    }

    public boolean isSnowLayer() {
        return (this.flags & FLAG_SNOW_LAYER) != 0;
    }

    public boolean isStair() {
        return (this.flags & FLAG_STAIR) != 0;
    }

    public boolean isTrapdoor() {
        return (this.flags & FLAG_TRAPDOOR) != 0;
    }

    public boolean isLilyPad() {
        return (this.flags & FLAG_LILYPAD) != 0;
    }

    public boolean isHazard() {
        return (this.flags & FLAG_HAZARD) != 0;
    }

    public boolean isDamageHazard() {
        return (this.flags & FLAG_DAMAGE_HAZARD) != 0;
    }

    public boolean hasFullTopFace() {
        return (this.flags & FLAG_FULL_TOP) != 0;
    }

    public boolean isHalfSlab() {
        return (this.flags & FLAG_HALF_SLAB) != 0;
    }

    public boolean isSlime() {
        return (this.flags & FLAG_SLIME) != 0;
    }

    public boolean isHoney() {
        return (this.flags & FLAG_HONEY) != 0;
    }

    public boolean isPassableDecoration() {
        return (this.flags & FLAG_PASSABLE_DECORATION) != 0;
    }

    public boolean isNonSupporting() {
        return (this.flags & FLAG_NON_SUPPORTING) != 0;
    }

    public boolean isSolidStandable() {
        return this.walkabilityClass == 1 && this.stepHeightSixteenths > 0 && (this.flags & FLAG_NON_SUPPORTING) == 0;
    }

    public double getTopHeight() {
        return this.computedTopHeight;
    }
}
