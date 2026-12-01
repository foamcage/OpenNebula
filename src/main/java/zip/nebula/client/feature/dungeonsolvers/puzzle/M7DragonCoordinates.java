package zip.nebula.client.feature.dungeonsolvers.puzzle;

import java.awt.Color;
import kotlin.NoWhenBranchMatchedException;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonType;

import net.minecraft.core.BlockPos;
public final class M7DragonCoordinates {
   public static final Color createAccentColor(M7DragonType m7DragonType) {
      return new Color(m7DragonType.getCount());
   }

   public static final Vec3 createPosition(M7DragonType m7DragonType) {
      return new Vec3((double)m7DragonType.getCountPrimary(), 14.0, (double)m7DragonType.getCountSecondary());
   }

   public static final Vec3 resolvePosition(M7DragonType m7DragonType) {
      return switch (m7DragonType) {
         case RED -> new Vec3(28.5, 17.5, 58.5);
         case GREEN -> new Vec3(27.5, 17.5, 90.5);
         case BLUE -> new Vec3(84.5, 17.5, 97.5);
         default -> createPosition(m7DragonType).add(0.5, 3.5, 0.5);
      };
   }

   public static final BlockPos resolveBlockPos(M7DragonType m7DragonType) {
      return switch (m7DragonType) {
         case RED -> new BlockPos(32, 19, 59);
         case GREEN -> new BlockPos(32, 18, 94);
         case BLUE -> new BlockPos(79, 19, 94);
         case ORANGE -> new BlockPos(80, 19, 56);
         case PURPLE -> new BlockPos(56, 18, 128);
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final AABB resolveBoundingBox(M7DragonType m7DragonType) {
      return switch (m7DragonType) {
         case RED -> new AABB(14.5, 13.0, 45.5, 39.5, 28.0, 70.5);
         case GREEN -> new AABB(7.0, 8.0, 80.0, 37.0, 28.0, 110.0);
         case BLUE -> new AABB(71.5, 16.0, 82.5, 96.5, 26.0, 107.5);
         case ORANGE -> new AABB(72.0, 8.0, 47.0, 102.0, 28.0, 77.0);
         case PURPLE -> new AABB(45.5, 13.0, 113.5, 68.5, 23.0, 136.5);
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final AABB resolveBoundingBoxPrimary(M7DragonType m7DragonType) {
      return switch (m7DragonType) {
         case RED -> new AABB(13.0, 4.0, 47.0, 40.0, 20.0, 68.0);
         case GREEN -> new AABB(13.0, 5.0, 85.0, 40.0, 27.0, 103.0);
         case BLUE -> new AABB(72.0, 3.0, 85.0, 97.0, 31.0, 107.0);
         case ORANGE -> new AABB(72.0, 3.0, 47.0, 97.0, 31.0, 65.0);
         case PURPLE -> new AABB(45.0, 6.0, 111.0, 66.0, 30.0, 137.0);
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final BlockPos resolveBlockPosPrimary(M7DragonType m7DragonType) {
      return switch (m7DragonType) {
         case RED -> new BlockPos(51, 7, 42);
         case GREEN -> new BlockPos(49, 7, 44);
         case BLUE -> new BlockPos(59, 7, 44);
         case ORANGE -> new BlockPos(57, 7, 42);
         case PURPLE -> new BlockPos(54, 7, 41);
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final BlockPos resolveBlockPosSecondary(M7DragonType m7DragonType) {
      return switch (m7DragonType) {
         case RED -> new BlockPos(20, 7, 59);
         case GREEN -> new BlockPos(20, 7, 94);
         case BLUE -> new BlockPos(91, 7, 94);
         case ORANGE -> new BlockPos(26, 7, 59);
         case PURPLE -> new BlockPos(56, 9, 132);
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final Vec3 resolvePositionPrimary(M7DragonType m7DragonType) {
      return switch (m7DragonType) {
         case RED -> new Vec3(27.5, 1.0, 56.5);
         case GREEN -> new Vec3(27.5, 1.0, 92.5);
         case BLUE -> new Vec3(82.5, 1.0, 96.5);
         case ORANGE -> new Vec3(82.5, 1.0, 56.5);
         case PURPLE -> new Vec3(56.5, 1.0, 124.5);
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   
}
