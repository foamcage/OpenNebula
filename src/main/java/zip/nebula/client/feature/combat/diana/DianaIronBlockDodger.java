package zip.nebula.client.feature.combat.diana;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.ranges.RangesKt;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.mixins.world.MixinEntity;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
public final class DianaIronBlockDodger {
   public static final DianaIronBlockDodger INSTANCE = new DianaIronBlockDodger();
   public static Vec3 TARGET_POSITION;
   public static Set trackedSet = SetsKt.emptySet();
   public static boolean active;
   public static int counter;

   public final Vec3 getTARGET_POSITION() {
      return TARGET_POSITION;
   }

   public final DianaIronBlockDodger.DodgeResult resolveDodgeResult(LivingEntity livingEntity) {
      BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer());
      Set set = this.collectTrackedSet(pos);
      if (!set.isEmpty()) {
         Vec3 vec;
         label79: {
            trackedSet = set;
            counter = 4;
            if (TARGET_POSITION != null) {
               Vec3 vec2 = TARGET_POSITION;
               vec = !INSTANCE.canPosition(vec2, set) ? vec2 : null;
               if (vec != null) {
                  break label79;
               }
            }

            vec = this.resolvePosition(set, pos, livingEntity.position());
         }

         Vec3 vec3 = vec;
         TARGET_POSITION = vec3;
         if (!active) {
            NebulaChatLogger.logText("Diana Macro", "Dodging iron blocks, moving to " + vec3);
         }
      } else {
         if (counter <= 0) {
            if (active) {
               MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
            }

            TARGET_POSITION = null;
            trackedSet = SetsKt.emptySet();
            active = false;
            return new DianaIronBlockDodger.DodgeResult(false, CollectionsKt.emptyList());
         }

         int idx = counter;
         counter = idx + -1;
      }

      if (TARGET_POSITION != null) {
         Vec3 vec4 = TARGET_POSITION;
         if (WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), vec4) < 0.5
            && Math.abs(MinecraftAccessor.getPlayer().getY() - vec4.y) < 0.5) {
            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
         } else {
            MovementController.moveAlongYawDefault(
               MovementController.INSTANCE,
               Rotation.COMPANION.resolveRotationSecondary(vec4, MinecraftAccessor.getPlayer().position()).getYaw(),
               MinecraftAccessor.getPlayer().getYRot(),
               vec4.y > MinecraftAccessor.getPlayer().getY() + 0.25,
               false,
               false,
               24,
               null
            );
         }
      } else {
         MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
      }

      active = true;
      Iterable iterable = trackedSet;
      boolean flag = true;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         BlockPos pos2 = (BlockPos)item;
         list.add(SpatialRegion.FACTORY.boxBetweenBlocks(pos2.offset(-1, 0, -1), pos2.offset(1, 2, 1)));
      }

      List list2 = (List)list;
      return new DianaIronBlockDodger.DodgeResult(flag, list2);
   }

   public final void updateBlockDodger() {
      if (active) {
         MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
      }

      TARGET_POSITION = null;
      trackedSet = SetsKt.emptySet();
      active = false;
      counter = 0;
   }

   private Set collectTrackedSet(BlockPos pos) {
      HashSet set = new HashSet();
      ArrayDeque arrayDeque = new ArrayDeque();

      for (BlockPos pos2 : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
         BlockPos pos3 = pos2.immutable();
         if (Objects.equals(WorldUtils.getBlockStateOrCached(pos3).getBlock(), Blocks.IRON_BLOCK) && set.add(pos3)) {
            arrayDeque.add(pos3);
         }
      }

      while (!arrayDeque.isEmpty()) {
         BlockPos pos4 = (BlockPos)arrayDeque.removeFirst();

         for (BlockPos pos5 : BlockPos.betweenClosed(pos4.offset(-1, -1, -1), pos4.offset(1, 1, 1))) {
            BlockPos pos6 = pos5.immutable();
            if (Objects.equals(WorldUtils.getBlockStateOrCached(pos6).getBlock(), Blocks.IRON_BLOCK) && set.add(pos6)) {
               arrayDeque.add(pos6);
            }
         }
      }

      return set;
   }

   private Vec3 resolvePosition(Set set, BlockPos pos, Vec3 vec) {
      Set set2 = new LinkedHashSet();

      for (int i = -4; i < 5; i++) {
         for (int j = -4; j < 5; j++) {
            for (int k = -2; k < 2; k++) {
               BlockPos pos2 = pos.offset(i, k, j);
               VoxelShape collisionShape = WorldUtils.getBlockStateOrCached(pos2).getCollisionShape(MinecraftAccessor.getLevel(), pos2);
               if (!collisionShape.isEmpty()) {
                  Vec3 vec2 = new Vec3((double)pos2.getX() + 0.5, (double)pos2.getY() + collisionShape.max(Axis.Y), (double)pos2.getZ() + 0.5);
                  if (PathGeometryHelper.INSTANCE.hasStandingClearance(vec2) && !this.canPosition(vec2, set)) {
                     set2.add(vec2);
                  }
               }
            }
         }
      }

      Iterable iterable = set2;
      Iterator it = iterable.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            Vec3 vec3 = (Vec3)item;
            double horizDist = WorldUtils.horizontalDistance(vec3, vec);
            double value = WorldUtils.horizontalDistance(vec3, MinecraftAccessor.getPlayer().position())
               + RangesKt.coerceAtLeast(vec3.y - MinecraftAccessor.getPlayer().getY(), 0.0) * 8.0
               + RangesKt.coerceAtLeast(MinecraftAccessor.getPlayer().getY() - vec3.y, 0.0) * 0.5
               + RangesKt.coerceAtLeast(horizDist - 2.0, 0.0) * 2.0
               + RangesKt.coerceAtLeast(2.0 - horizDist, 0.0) * 6.0;

            do {
               Object item2 = it.next();
               Vec3 vec4 = (Vec3)item2;
               double horizDist2 = WorldUtils.horizontalDistance(vec4, vec);
               double value2 = WorldUtils.horizontalDistance(vec4, MinecraftAccessor.getPlayer().position())
                  + RangesKt.coerceAtLeast(vec4.y - MinecraftAccessor.getPlayer().getY(), 0.0) * 8.0
                  + RangesKt.coerceAtLeast(MinecraftAccessor.getPlayer().getY() - vec4.y, 0.0) * 0.5
                  + RangesKt.coerceAtLeast(horizDist2 - 2.0, 0.0) * 2.0
                  + RangesKt.coerceAtLeast(2.0 - horizDist2, 0.0) * 6.0;
               if (Double.compare(value, value2) > 0) {
                  item = item2;
                  value = value2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (Vec3)obj;
   }

   private boolean canPosition(Vec3 vec, Set set) {
      Iterable iterable = set;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            BlockPos pos = (BlockPos)obj;
            if (((MixinEntity)MinecraftAccessor.getPlayer())
               .nebulaClient$getDimensions()
               .makeBoundingBox(vec)
               .inflate(0.25, 0.05, 0.25)
               .intersects(new AABB(pos))) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   public static final class DodgeResult {
      public final boolean isDodging;
      public final List blacklistedAreas;

      public DodgeResult(boolean isDodging2, List blacklistedAreas2) {
         this.isDodging = isDodging2;
         this.blacklistedAreas = blacklistedAreas2;
      }

      public final boolean isDodging() {
         return this.isDodging;
      }

      public final List getBlacklistedAreas() {
         return this.blacklistedAreas;
      }

      @Override
      public String toString() {
         return "DodgeResult(isDodging=" + this.isDodging + ", blacklistedAreas=" + this.blacklistedAreas + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.isDodging);
         return idx * 31 + this.blacklistedAreas.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DianaIronBlockDodger.DodgeResult)) {
            return false;
         } else {
            DianaIronBlockDodger.DodgeResult dodgeResult = (DianaIronBlockDodger.DodgeResult)other;
            return !(this.isDodging != dodgeResult.isDodging) && (Objects.equals(this.blacklistedAreas, dodgeResult.blacklistedAreas));
         }
      }
   }
}
