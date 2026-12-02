package zip.nebula.client.util.math;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

public final class BlockBoundsUtil {
    private BlockBoundsUtil() {
    }

    public record BlockBounds(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        public boolean contains(int x, int y, int z) {
            return x >= this.minX && x <= this.maxX
                && y >= this.minY && y <= this.maxY
                && z >= this.minZ && z <= this.maxZ;
        }

        public boolean contains(BlockPos pos) {
            return pos != null && this.contains(pos.getX(), pos.getY(), pos.getZ());
        }

        public AABB toAabb() {
            return new AABB(
                this.minX,
                this.minY,
                this.minZ,
                this.maxX + 1.0,
                this.maxY + 1.0,
                this.maxZ + 1.0
            );
        }
    }

    public static BlockBounds enclosing(Collection<BlockPos> positions, int padding) {
        if (positions == null || positions.isEmpty()) {
            throw new NoSuchElementException("Cannot compute enclosing BlockBounds of empty collection");
        }
        return enclosing((Iterable<BlockPos>) positions, padding);
    }

    public static BlockBounds enclosing(Iterable<BlockPos> positions, int padding) {
        if (positions == null) {
            throw new NoSuchElementException("Cannot compute enclosing BlockBounds of null iterable");
        }
        Iterator<BlockPos> it = positions.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException("Cannot compute enclosing BlockBounds of empty iterable");
        }

        BlockPos first = it.next();
        int minX = first.getX();
        int minY = first.getY();
        int minZ = first.getZ();
        int maxX = minX;
        int maxY = minY;
        int maxZ = minZ;

        while (it.hasNext()) {
            BlockPos pos = it.next();
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();
            if (x < minX) {
                minX = x;
            } else if (x > maxX) {
                maxX = x;
            }
            if (y < minY) {
                minY = y;
            } else if (y > maxY) {
                maxY = y;
            }
            if (z < minZ) {
                minZ = z;
            } else if (z > maxZ) {
                maxZ = z;
            }
        }

        return new BlockBounds(
            minX - padding,
            minY - padding,
            minZ - padding,
            maxX + padding,
            maxY + padding,
            maxZ + padding
        );
    }
}
