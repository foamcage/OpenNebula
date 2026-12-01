package zip.nebula.client.feature.fishing.mechanics;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Ref.ObjectRef;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
public final class FishingSpotFinder {
   public static final FishingSpotFinder INSTANCE = new FishingSpotFinder();

   public final boolean isSpotFinder() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE
         && MinecraftAccessor.getPlayer() != null
         && SpatialRegion.FACTORY
            .boxBetweenBlocks(new BlockPos(-365, 80, -421), new BlockPos(-357, 77, -458))
            .containsBlock(MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer()));
   }

   public final BlockPos getBlockPos() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = player;
         if (!(player2.getXRot() > 80.0F) || !player2.isInWater() && !player2.isInLava()) {
            BlockPos pos = resolveBlockPos(this, null, 1, null);
            if (pos == null) {
               return null;
            } else {
               BlockPos pos2 = pos;
               List list = CollectionsKt.toMutableList(this.collectTrackedSet(pos2));
               return this.resolveBlockPos(list);
            }
         } else {
            return MobHeadTextureUtil.resolveBlockPosForEntity(player2);
         }
      }
   }

   private BlockPos resolveBlockPos(List list) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = player;
         byte sizeDp = 5;
         int idx = 180 / sizeDp;
         byte sizeDp2 = 15;

         for (int i = 0; i < idx; i++) {
            float amount = player2.getYRot() - (float)(i * sizeDp);
            float amount2 = player2.getYRot() + (float)(i * sizeDp);
            BlockPos pos = resolveBlockPosAlt(sizeDp2, player2, list, amount);
            if (pos != null) {
               return pos;
            }

            pos = resolveBlockPosAlt(sizeDp2, player2, list, amount2);
            if (pos != null) {
               return pos;
            }
         }

         return null;
      }
   }

   public static BlockPos resolveBlockPos(FishingSpotFinder fishingSpotFinder, List list, int idx, Object obj) {
      if ((idx & 1) != 0) {
         list = CollectionsKt.emptyList();
      }

      return fishingSpotFinder.resolveBlockPos(list);
   }

   private Set collectTrackedSet(BlockPos pos) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return SetsKt.emptySet();
      } else {
         ClientLevel level2 = level;
         HashSet set = new HashSet();
         Queue list = new LinkedList();
         ObjectRef objectRef = new ObjectRef();
         objectRef.element = new HashSet();
         list.add(pos);
         set.add(pos);
         Fluid type = level2.getBlockState(pos).getFluidState().getType();

         while (!list.isEmpty()) {
            BlockPos pos2 = (BlockPos)list.poll();
            if (!(pos2.distSqr(pos) > 900.0)) {
               for (Direction direction : ((Iterable<Direction>)(FishingSpotFinder.AreaEntriesCache.ENUM_ENTRIES))) {
                  BlockPos pos3 = pos2.relative(direction);
                  if (!set.contains(pos3) && Objects.equals(level2.getBlockState(pos3).getFluidState().getType(), type)) {
                     list.add(pos3);
                     set.add(pos3);
                  }
               }

               if (level2.getBlockState(pos2.above()).isAir()) {
                  ((HashSet)objectRef.element).add(pos2);
               }
            }
         }

         int idx = FishingMacroFeature.INSTANCE.getPondEdgeThreshold().intValue();
         if (idx != 0) {
            for (int i = 0; i < idx; i++) {
               Iterable element = (Iterable)objectRef.element;
               Collection list2 = new ArrayList();

               for (Object item : element) {
                  BlockPos pos4 = (BlockPos)item;
                  Iterable HORIZONTAL = Plane.HORIZONTAL;
                  boolean flag;
                  if (HORIZONTAL instanceof Collection && ((Collection)HORIZONTAL).isEmpty()) {
                     flag = true;
                  } else {
                     Iterator it = HORIZONTAL.iterator();

                     flag = true;
                     while (it.hasNext()) {

                        Object obj = it.next();
                        Direction direction2 = (Direction)obj;
                        if (!((HashSet)objectRef.element).contains(pos4.relative(direction2))) {
                           flag = false;
                           break;
                        }
                     }
                  }

                  if (flag) {
                     list2.add(item);
                  }
               }

               objectRef.element = CollectionsKt.toHashSet((List)list2);
            }
         }

         Iterable element2 = (Iterable)objectRef.element;
         Collection list3 = new ArrayList();

         for (Object item2 : element2) {
            BlockPos pos5 = (BlockPos)item2;
            if (INSTANCE.isBlockPos(pos5)) {
               list3.add(item2);
            }
         }

         objectRef.element = CollectionsKt.toHashSet((List)list3);
         return (Set)objectRef.element;
      }
   }

   private boolean isBlockPos(BlockPos pos) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         Vec3 eyePosition = player2.getEyePosition();
         Vec3 vec = new Vec3((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5);
         BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, eyePosition, vec, true, false, false, false, null, 112, null);
         return Objects.equals(blockHitResult.getBlockPos(), pos) || blockHitResult.getType() == HitResult.Type.MISS;
      }
   }

   private static final BlockPos resolveBlockPosAlt(int idx, LocalPlayer player, List list, float floatVal) {
      double value = Math.toRadians((double)floatVal);
      int index = 1;
      for (; index <= idx; index++) {
            for (int i = 2; -21 < i; i--) {
               double value2 = player.getX() - Math.sin(value) * (double)index;
               double value3 = player.getY() + (double)i;
               double value4 = player.getZ() + Math.cos(value) * (double)index;
               BlockPos pos = BlockPos.containing(value2, value3, value4);
               BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos);
               if (blockStateOrCached.isRedstoneConductor(MinecraftAccessor.getLevel(), pos)) {
                  break;
               }

               if (!blockStateOrCached.isAir() || !blockStateOrCached.getFluidState().isEmpty()) {
                  boolean flag = !blockStateOrCached.getFluidState().isEmpty();
                  if (list.isEmpty() && flag || list.contains(pos)) {
                     return pos;
                  }
               }
            }

                  }

      return null;
   }

   public static final class AreaEntriesCache {
      public static final EnumEntries ENUM_ENTRIES = EnumEntriesKt.enumEntries(Direction.values());
   }
}
