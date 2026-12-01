package zip.nebula.client.feature.slayer.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.slayer.RevenantSlayerSettingsFeature;
public final class WolfSlayerNavigation {
   public static final WolfSlayerNavigation INSTANCE = new WolfSlayerNavigation();
   public static final List items;
   public static Vec3 position;
   public static WolfSlayerNavigation.SneakKind entry = WolfSlayerNavigation.SneakKind.WALK;
   public static WalkPathExecutor.Controls secondaryEntry = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
   public static long timestamp;
   public static long secondaryTimestamp;

   public final boolean canHandleLivingEntity(LivingEntity livingEntity) {
      long timestamp2 = WolfSlayerCaveZones.INSTANCE.getTimestamp();
      if (position != null) {
         Vec3 vec = position;
         String str = invokeWithDefaults(INSTANCE, vec, entry, livingEntity, 0, 8, null);
         if (str != null) {
            INSTANCE.updatePosition("dropped (" + str + ")");
         } else {
            if (!MinecraftAccessor.getPlayer().onGround()
               || !(WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), vec) <= 0.6)) {
               return INSTANCE.shouldSecondaryEntry(vec);
            }

            INSTANCE.updatePosition("arrived");
         }
      }

      if (timestamp2 >= secondaryTimestamp && Objects.equals(invokeWithDefaults(this, null, this.resolveEntry(), livingEntity, 0, 8, null), "blast")) {
         WolfSlayerNavigation.PositionState positionState = this.resolveEntry(livingEntity);
         if (positionState == null) {
            secondaryTimestamp = timestamp2 + 2L;
         } else if (!positionState.isEnabled()) {
            return this.shouldPosition(positionState);
         }
      }

      return timestamp2 < timestamp && this.shouldSecondaryEntry();
   }

   public final void updatePosition() {
      RevenantSlayerSettingsFeature.INSTANCE.getFootworkTookThe().processTarget();
      position = null;
      entry = WolfSlayerNavigation.SneakKind.WALK;
      secondaryEntry = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
      timestamp = 0L;
      secondaryTimestamp = 0L;
      WolfSlayerCaveZones.INSTANCE.clearState();
   }

   private WolfSlayerNavigation.PositionState resolveEntry(LivingEntity livingEntity) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      long timestamp2 = WolfSlayerCaveZones.INSTANCE.getTimestamp();
      double value = SkyBlockItemUtils.resolveEntries(player.getMainHandItem()) - 0.3;
      Iterable iterable = items;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         double value2 = ((Number)item).doubleValue();
         Iterable iterable2 = RangesKt.until(0, 16);
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
         Iterator it = iterable2.iterator();

         while (it.hasNext()) {
            int idx = ((IntIterator)it).nextInt();
            double value3 = (Math.PI * 2) * (double)idx / (double)16;
            list2.add(new Vec3(player.getX() + Math.cos(value3) * value2, player.getY(), player.getZ() + Math.sin(value3) * value2));
         }

         Iterable iterable3 = (List)list2;
         CollectionsKt.addAll(list, iterable3);
      }

      iterable = (List)list;
      list = new ArrayList();

      for (Object item2 : iterable) {
         Vec3 vec = (Vec3)item2;
         if (!WolfSlayerCaveZones.INSTANCE.shouldSecondaryItemsSecondary(INSTANCE.resolveBounds(vec), timestamp2)) {
            list.add(item2);
         }
      }

      Iterable iterable4 = (List)list;
      Comparator secondaryEntryComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Vec3 cmpVec = (Vec3)_cmpA1;
         Comparable cmpComparable = WolfSlayerNavigation.canHandleWolfSlayer(WolfSlayerNavigation.INSTANCE, cmpVec, (livingEntity), (value)) ? 0 : 1;
         cmpVec = (Vec3)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, WolfSlayerNavigation.canHandleWolfSlayer(WolfSlayerNavigation.INSTANCE, cmpVec, (livingEntity), (value)) ? 0 : 1);
      });
      List list3 = CollectionsKt.sortedWith(iterable4, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         int cmpIdx = (secondaryEntryComparator).compare(_cmpA2, _cmpB2);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            Vec3 cmpVec2 = (Vec3)_cmpA2;
            Comparable cmpComparable3 = WorldUtils.horizontalDistance(cmpVec2, (player).position());
            cmpVec2 = (Vec3)_cmpB2;
            Comparable cmpComparable22 = cmpComparable3;
            cmpIdx2 = ComparisonsKt.compareValues(cmpComparable22, WorldUtils.horizontalDistance(cmpVec2, (player).position()));
         }

         return cmpIdx2;
      }));
      List list4;
      if (player.isShiftKeyDown()) {
         list4 = WolfSlayerNavigation.SneakKind.getEntries();
      } else {
         WolfSlayerNavigation.SneakKind[] sneakKinds = new WolfSlayerNavigation.SneakKind[]{WolfSlayerNavigation.SneakKind.WALK, WolfSlayerNavigation.SneakKind.SPRINT};
         list4 = CollectionsKt.listOf(sneakKinds);
      }

      for (WolfSlayerNavigation.SneakKind sneakKind : ((Iterable<WolfSlayerNavigation.SneakKind>)(list4))) {
         ArrayList list5 = new ArrayList();

         for (Vec3 vec2 : ((Iterable<Vec3>)(list3))) {
            String str = invokeWithDefaults(this, vec2, sneakKind, livingEntity, 0, 8, null);
            if (str == null) {
               return new WolfSlayerNavigation.PositionState(vec2, sneakKind, this.resolveItems(vec2, sneakKind, livingEntity, 5) == null);
            }

            String text = str;
            switch (text.hashCode()) {
               case 3641802:
                  if (!text.equals("wall")) {
                     continue;
                  }
                  break;
               case 93819384:
                  if (!text.equals("blast")) {
                     continue;
                  }
                  break;
               case 109776284:
                  if (!text.equals("stuck")) {
                     continue;
                  }
                  break;
               default:
                  continue;
            }

            list5.add(vec2);
         }

         list3 = list5;
      }

      return null;
   }

   private boolean shouldPosition(WolfSlayerNavigation.PositionState positionState) {
      position = positionState.getPosition();
      entry = positionState.getEntry();
      long val = timestamp;
      Long val2 = WolfSlayerCaveZones.INSTANCE.resolveSecondaryItems(MinecraftAccessor.getPlayer().getBoundingBox());
      long val3 = (val2 != null ? val2 : 0L) + (long)35;
      timestamp = Math.max(val, val3);
      double value = NebulaRuntime.computeDistance(positionState.getPosition().x, 1);
      double value2 = NebulaRuntime.computeDistance(positionState.getPosition().z, 1);
      double value3 = value;
      NebulaChatLogger.logText("Revenant Dodge", "Dodging to " + value3 + ", " + value2);
      return this.shouldSecondaryEntry(positionState.getPosition());
   }

   private boolean shouldSecondaryEntry(Vec3 vec) {
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      secondaryEntry = this.computeDistance(SlayerFootworkController.COMPANION.getPosition(), vec, secondaryEntry, entry);
      RevenantSlayerSettingsFeature.INSTANCE.getFootworkTookThe().setStateValue(secondaryEntry);
      return true;
   }

   private boolean shouldSecondaryEntry() {
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      secondaryEntry = new WalkPathExecutor.Controls(entry.isEnabled())
         .resolvePlayerPhysicsSimulator(SlayerFootworkController.COMPANION.getPosition());
      RevenantSlayerSettingsFeature.INSTANCE.getFootworkTookThe().setStateValue(secondaryEntry);
      return true;
   }

   private void updatePosition(String str) {
      position = null;
      secondaryEntry = new WalkPathExecutor.Controls(entry.isEnabled());
      NebulaChatLogger.logText("Revenant Dodge", "Dodge ended: " + str);
   }

   private WolfSlayerNavigation.SneakKind resolveEntry() {
      return MinecraftAccessor.getPlayer().isShiftKeyDown() ? WolfSlayerNavigation.SneakKind.SNEAK : WolfSlayerNavigation.SneakKind.WALK;
   }

   private String resolveItems(Vec3 vec, WolfSlayerNavigation.SneakKind sneakKind, LivingEntity livingEntity, int idx) {
      PlayerPhysicsSimulator position2 = SlayerFootworkController.COMPANION.getPosition();
      ClientLevel level = MinecraftAccessor.getLevel();
      long timestamp2 = WolfSlayerCaveZones.INSTANCE.getTimestamp();
      double value;
      if (position2.isEnabled()) {
         value = position2.getDistanceAlternate();
      } else {
         Vec3 positionAlt = position2.getPositionAlt();
         value = positionAlt != null ? positionAlt.y : position2.getDistanceAlternate();
      }

      double value2 = value;
      boolean isStatePrimary = position2.isStatePrimary();
      boolean isWorldLevel = JumpTrajectorySimulator.INSTANCE.isWorldLevel(level, position2.getBoundingBox());
      Vec3 center = livingEntity.getBoundingBox().getCenter();
      WalkPathExecutor.Controls controls = secondaryEntry;
      int index = 0;
      int index2 = 1;
      int index3 = idx + 30 + 12;
      for (; index2 <= index3; index2++) {
            position2.setFactor(
               Mth.approachDegrees(
                  position2.getFactorAlt(),
                  Rotation.COMPANION.resolveRotationSecondary(center, position2.getPosition().add(0.0, (double)position2.getFactor(), 0.0)).getYaw(),
                  20.0F
               )
            );
            WalkPathExecutor.Controls controls2 = vec != null && index2 > idx
               ? this.computeDistance(position2, vec, controls, sneakKind)
               : new WalkPathExecutor.Controls(sneakKind.isEnabled());
            boolean flag = controls2.getForward() != 0 || controls2.getStrafe() != 0;
            if (flag && index2 > idx + 30) {
               return "stuck";
            }

            controls = controls2;
            controls2.applyPlayerPhysicsSimulator(position2);
            position2.processTargetExtended();
            if (!(Math.abs(position2.getPosition().x) <= Double.MAX_VALUE)
               || !(Math.abs(position2.getPosition().y) <= Double.MAX_VALUE)
               || !(Math.abs(position2.getPosition().z) <= Double.MAX_VALUE)
               || !level.isLoaded(BlockPos.containing(position2.getPosition()))) {
               return "unloaded";
            }

            if (position2.isStatePrimary() && !isStatePrimary) {
               return "fluid";
            }

            if (value2 - position2.getDistanceAlternate() > 1.5) {
               return "drop";
            }

            if (!isWorldLevel && JumpTrajectorySimulator.INSTANCE.isWorldLevel(level, position2.getBoundingBox())) {
               return "hazard";
            }

            if (WolfSlayerCaveZones.INSTANCE.shouldSecondaryItems(position2.getBoundingBox(), timestamp2 + (long)index2)) {
               return "blast";
            }

            index = flag
                  && position2.isEnabled()
                  && Math.hypot(position2.getPosition().x - position2.getPrimaryPosition().x, position2.getPosition().z - position2.getPrimaryPosition().z) < 0.03
               ? index + 1
               : 0;
            if (index >= 6) {
               return "wall";
            }

            if (index2 > idx && !flag && position2.isEnabled() && Math.hypot(position2.getSecondaryPosition().x, position2.getSecondaryPosition().z) < 0.01) {
               return WolfSlayerCaveZones.INSTANCE.shouldSecondaryItemsSecondary(position2.getBoundingBox(), timestamp2 + (long)index2) ? "blast" : null;
            }

      }

      return "stuck";
   }

   public static String invokeWithDefaults(WolfSlayerNavigation wolfSlayerNavigation, Vec3 vec, WolfSlayerNavigation.SneakKind sneakKind, LivingEntity livingEntity, int idx, int index, Object obj) {
      if ((index & 8) != 0) {
         idx = 0;
      }

      return wolfSlayerNavigation.resolveItems(vec, sneakKind, livingEntity, idx);
   }

   private WalkPathExecutor.Controls computeDistance(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, WalkPathExecutor.Controls controls, WolfSlayerNavigation.SneakKind sneakKind) {
      double value = vec.x - playerPhysicsSimulator.getDistanceSecondary();
      double value2 = vec.z - playerPhysicsSimulator.getDistanceInternal();
      if (Math.hypot(value, value2) <= 0.6) {
         return new WalkPathExecutor.Controls(sneakKind.isEnabled()).resolvePlayerPhysicsSimulator(playerPhysicsSimulator);
      } else {
         Pair pair = SlayerFootworkController.COMPANION.resolvePair(playerPhysicsSimulator.getFactorAlt(), value, value2, controls);
         int idx = ((Number)pair.component1()).intValue();
         int index = ((Number)pair.component2()).intValue();
         return new WalkPathExecutor.Controls(idx, index, false, sneakKind.isEnabled(), sneakKind.isSecondaryEnabled() && idx > 0 && index == 0, false, 36, null);
      }
   }

   private boolean registerPosition(Vec3 vec, LivingEntity livingEntity, double doubleVal) {
      Vec3 vec2 = vec.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayerPrimary(MinecraftAccessor.getPlayer()), 0.0);
      AABB boundingBox = livingEntity.getBoundingBox();
      return AimPointSampler.findBestVisiblePointDefault(boundingBox, vec2, doubleVal, boundingBox.getCenter().subtract(vec2).normalize(), null, null, 48, null) != null;
   }

   private AABB resolveBounds(Vec3 vec) {
      return MinecraftAccessor.getPlayer().getBoundingBox().move(vec.subtract(MinecraftAccessor.getPlayer().position()));
   }

   public static final boolean canHandleWolfSlayer(WolfSlayerNavigation wolfSlayerNavigation, Vec3 vec, LivingEntity livingEntity, double doubleVal) {
      return wolfSlayerNavigation.registerPosition(vec, livingEntity, doubleVal);
   }

   static {
      Double[] doubleVals = new Double[]{1.5, 2.5, 3.5};
      items = CollectionsKt.listOf(doubleVals);
   }

   public static enum SneakKind {
      SNEAK(true, false),
      WALK(false, false),
      SPRINT(false, true);

      public final boolean enabled;
      public final boolean secondaryEnabled;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private SneakKind(boolean enabled2, boolean secondaryEnabled2) {
         this.enabled = enabled2;
         this.secondaryEnabled = secondaryEnabled2;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final boolean isSecondaryEnabled() {
         return this.secondaryEnabled;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

   }



   public static final class PositionState {
      public final Vec3 position;
      public final WolfSlayerNavigation.SneakKind entry;
      public final boolean enabled;

      public PositionState(Vec3 position2, WolfSlayerNavigation.SneakKind entry2, boolean enabled2) {
         this.position = position2;
         this.entry = entry2;
         this.enabled = enabled2;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final WolfSlayerNavigation.SneakKind getEntry() {
         return this.entry;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }
   }
}
