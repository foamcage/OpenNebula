package zip.nebula.client.feature.slayer.core;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapGuard;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class MoodyGrappleshotController {
   public final double distance;
   public final Function0 actionCallback;
   public final Function0 primaryActionCallback;
   public final Function1 transformCallback;
   public final double primaryDistance;
   public final boolean enabled;
   public final HotbarSwapGuard clientClass;
   public final com.github.benmanes.caffeine.cache.Cache entryCache;
   public BowWeaponHandler.TargetMotionTracker nestedState;
   public Blaze blaze;
   public RotationHandle rotationHandle;
   public MoodyGrappleshotController.PositionEntry primaryNestedState;
   public Blaze primaryBlaze;
   public int count;
   public int primaryCount;
   public boolean primaryEnabled;
   public boolean secondaryEnabled;
   public static final int COUNT = 8;

   private boolean matchesBlaze(Blaze blaze2, Vec3 vec, Vec3 vec2) {
      AABB bounds = blaze2.getBoundingBox().inflate(1.5);
      return bounds.contains(vec2) || bounds.clip(vec, vec2).isPresent();
   }

   private void processBlaze(Blaze blaze2) {
      com.github.benmanes.caffeine.cache.Cache entryCache2 = this.entryCache;
      Integer ifPresent = (Integer)this.entryCache.getIfPresent(blaze2);
      entryCache2.put(blaze2, (ifPresent != null ? ifPresent : 0) + 1);
   }

   private Entity resolveEntity(MoodyGrappleshotController.PositionEntry positionEntry, int idx) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Sequence sequence = SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(player.getBoundingBox().inflate(15.0)), ((kotlin.jvm.functions.Function1) entity -> MoodyGrappleshotController.isCount(idx, this, (Entity) entity)));
      Iterator it = sequence.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            Entity entity2 = (Entity)item;
            double distSq = entity2.distanceToSqr(player);

            do {
               Object item2 = it.next();
               Entity entity3 = (Entity)item2;
               double distSq2 = entity3.distanceToSqr(player);
               if (Double.compare(distSq, distSq2) > 0) {
                  item = item2;
                  distSq = distSq2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      obj = (Entity)obj;
      if ((Entity)obj == null) {
         return null;
      } else {
         Entity entity4 = (Entity)obj;
         positionEntry.setEntity(entity4);
         positionEntry.setSecondaryPosition(entity4.position());
         return entity4;
      }
   }

   public final void resetState() {
      this.resetStatePrimary();
      this.entryCache.invalidateAll();
      this.primaryCount = 0;
      this.secondaryEnabled = false;
   }

   public final boolean isActionCallback(Function0 action) {
      if (!this.secondaryEnabled && this.getMOODYGRAPPLESHOT() == null && SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "MOODY_GRAPPLESHOT", false, 2, null) != 0) {
         Iterable hotbar_slot_range = MoodyGrappleshotController.HotbarSlotConstants.getHOTBAR_SLOT_RANGE();
         Iterator it = hotbar_slot_range.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               int idx = ((Number)item).intValue();
               if (!MinecraftAccessor.getPlayer().getInventory().getItem(idx).isEmpty()) {
                  continue;
               }

               obj = item;
               break;
            }

         Integer intVal = (Integer)obj;
         if (intVal == null) {
            this.secondaryEnabled = true;
            NebulaChatLogger.processTextPrimary(
               "Moody Grappleshot", "There's a Moody Grappleshot in your inventory, but no free hotbar slot to use it from. Killing mobs without it."
            );
            return false;
         } else {
            NebulaChatLogger.logText("Moody Grappleshot", "Moving it from the inventory to hotbar slot " + (intVal + 1));
            obj = InventoryTaskManager.INSTANCE;
            String[] strs = new String[]{"MOODY_GRAPPLESHOT"};
            InventoryTaskManager.invokeWithDefaults(
               (InventoryTaskManager)obj,
               new InventoryTaskManager.Contract.ById(strs),
               intVal,
               0,
               false,
               ((kotlin.jvm.functions.Function1) boolVal -> MoodyGrappleshotController.resolveMoodyGrappleshotController(this, action, ((java.lang.Boolean) boolVal).booleanValue())),
               12,
               null
            );
            return true;
         }
      } else {
         return false;
      }
   }

   private void processTarget() {
      this.clientClass.releaseSlot();
      if (this.rotationHandle != null) {
         this.rotationHandle.processTarget();
      }

      this.rotationHandle = null;
      this.blaze = null;
   }

   public final boolean hasBlaze(Blaze blaze2) {
      int tickCount = MinecraftAccessor.getPlayer().tickCount;
      if (blaze2 != null) {
         this.resolveBlaze(blaze2);
      }

      if (this.primaryNestedState != null) {
         MoodyGrappleshotController.PositionEntry primaryNestedState2 = this.primaryNestedState;
         this.processTarget(primaryNestedState2, tickCount - primaryNestedState2.getCount());
      }

      if (this.clientClass.isAwaitingRelease()) {
         return true;
      } else {
         Integer activeSlot = this.clientClass.getActiveSlot();
         if (activeSlot != null) {
            int idx = activeSlot.intValue();
            return this.isNothingTo(idx, tickCount);
         } else if (this.primaryNestedState != null) {
            return true;
         } else {
            if (blaze2 != null) {
               int index = this.primaryCount - tickCount;
               if (!(1 <= index) || (index >= 23)) {
                  if (this.clientClass.canAcquireSlot() && (Boolean)this.primaryActionCallback.invoke()) {
                     Integer moodygrappleshot = this.getMOODYGRAPPLESHOT();
                     if (moodygrappleshot != null) {
                        index = moodygrappleshot;
                        if (this.isBlazeSecondary(blaze2) && this.isCount(index)) {
                           this.blaze = blaze2;
                           this.count = tickCount;
                           FireVeilController.INSTANCE.stopIfRunning();
                           PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                           this.clientClass.pushSlot(index);
                           double value = NebulaRuntime.computeDistance(this.computeDistance(blaze2), 1);
                           NebulaChatLogger.logText("Moody Grappleshot", "Taking it from slot " + index + " for a Blaze " + value + " away");
                           return true;
                        }

                        return false;
                     }

                     return false;
                  }

                  return false;
               }
            }

            return false;
         }
      }
   }

   private boolean isMoodyGrappleshot(String str) {
      NebulaChatLogger.logText("Moody Grappleshot", str + ", putting it away");
      this.processTarget();
      return true;
   }

   private BowWeaponHandler.TargetMotionTracker resolveBlaze(Blaze blaze2) {
      BowWeaponHandler.TargetMotionTracker targetMotionTracker;
      label23: {
         if (this.nestedState != null) {
            BowWeaponHandler.TargetMotionTracker nestedState2 = this.nestedState;
            targetMotionTracker = nestedState2.getEntity() == blaze2 ? nestedState2 : null;
            if (targetMotionTracker != null) {
               break label23;
            }
         }

         BowWeaponHandler.TargetMotionTracker targetMotionTracker2 = new BowWeaponHandler.TargetMotionTracker(blaze2, false, true, 2, null);
         this.nestedState = targetMotionTracker2;
         targetMotionTracker = targetMotionTracker2;
      }

      BowWeaponHandler.TargetMotionTracker targetMotionTracker3 = targetMotionTracker;
      targetMotionTracker3.update(MinecraftAccessor.getPlayer().tickCount);
      return targetMotionTracker3;
   }

   public final Integer getMOODYGRAPPLESHOT() {
      String[] strs = new String[]{"MOODY_GRAPPLESHOT"};
      return SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
   }

   private void processTarget(MoodyGrappleshotController.PositionEntry positionEntry, Entity entity, int idx) {
      Vec3 vec = entity.position();
      if (!positionEntry.isStatePrimary() && this.matchesBlaze(positionEntry.getBlaze(), positionEntry.getSecondaryPosition(), vec)) {
         positionEntry.setAlternateCount(idx);
      }

      positionEntry.setSecondaryPosition(vec);
      positionEntry.setSecondaryDistance(Math.min(positionEntry.getSecondaryDistance(), vec.distanceTo(positionEntry.getBlaze().getBoundingBox().getCenter())));
      double distance2 = positionEntry.getPosition().distanceTo(vec);
      if (distance2 > positionEntry.getPrimaryDistance()) {
         positionEntry.setPrimaryDistance(distance2);
         positionEntry.setSecondaryCount(idx);
      }

      positionEntry.getStringBuilder()
         .append(
            " "
               + idx
               + ":"
               + NebulaRuntime.computeDistance(distance2, 1)
               + "/"
               + NebulaRuntime.computeDistance(this.resolveDistance(vec, positionEntry.getPosition(), positionEntry.getPrimaryPosition()), 1)
         );
   }

   private double computeDistance(Blaze blaze2) {
      return Math.sqrt(blaze2.getBoundingBox().distanceToSqr(MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer())));
   }

   private void resetState(MoodyGrappleshotController.PositionEntry positionEntry, String str) {
      this.primaryNestedState = null;
      if (positionEntry.getEntity() == null) {
         NebulaChatLogger.logText("Moody Grappleshot", str);
      } else {
         String text = positionEntry.isState() ? ", gone at " + positionEntry.getPrimaryCount() + "t" : "";
         double value = NebulaRuntime.computeDistance(positionEntry.getDistance(), 1);
         double value2 = NebulaRuntime.computeDistance(this.computeDistance(positionEntry.getBlaze()), 1);
         double value3 = NebulaRuntime.computeDistance(positionEntry.getSecondaryDistance(), 1);
         double value4 = NebulaRuntime.computeDistance(positionEntry.getPrimaryDistance(), 1);
         int secondaryCount = positionEntry.getSecondaryCount();
         double value5 = value4;
         double value6 = value3;
         double value7 = value2;
         double value8 = value;
         NebulaChatLogger.logText(
            "Moody Grappleshot",
            str + ". It was " + value8 + " away and is " + value7 + " now, the anvil came within " + value6 + " of it, " + value5 + " out in " + secondaryCount + "t" + text
         );
         NebulaChatLogger.logText("Moody Grappleshot", "Anvil path:" + positionEntry.getStringBuilder());
      }
   }

   private boolean isNothingTo(int idx, int offset) {
      if (this.blaze == null) {
         return this.isMoodyGrappleshot("Nothing to throw at");
      } else {
         Blaze blaze2 = this.blaze;
         if (this.isBlaze(blaze2)) {
            return this.isMoodyGrappleshot("The Blaze is close or gone");
         } else {
            Integer moodygrappleshot = this.getMOODYGRAPPLESHOT();
            if (moodygrappleshot == null || moodygrappleshot != idx) {
               return this.isMoodyGrappleshot("It left slot " + idx);
            } else if (offset - this.count > 20) {
               this.primaryCount = offset + 20;
               this.processBlaze(blaze2);
               return this.isMoodyGrappleshot("No clear throw within 20t");
            } else {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               AABB bounds = this.resolveBoundingBox(blaze2);
               this.rotationHandle = RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new PositionAim(bounds.getCenter(), 0.1),
                  new AimSettings(((Number)this.actionCallback.invoke()).doubleValue()),
                  false,
                  4,
                  null
               );
               if (!this.clientClass.isSlotSelected()) {
                  return true;
               } else {
                  BowWeaponHandler.TargetMotionTracker targetMotionTracker = this.resolveBlaze(blaze2);
                  double value = (targetMotionTracker.getEstimatedVelocity().length() + targetMotionTracker.getVelocityJitter()) * this.resolveDistance(blaze2);
                  if (targetMotionTracker.getVelocityJitter() > 0.0 && value > 0.3 && offset - this.count < 8) {
                     return true;
                  } else {
                     Vec3 vec = MobHeadTextureUtil.resolveVecForPlayerAlt(player);
                     Rotation rotation = Rotation.COMPANION.resolveRotationAlt(player);
                     Vec3 vec2 = vec.add(rotation.getPosition().scale(15.0));
                     if (!new PositionAim(bounds.getCenter(), 0.25).isAimWithinTolerance(vec, rotation) || !this.matchesBoundingBox(bounds, vec, vec2)) {
                        return true;
                     } else if (Objects.equals(PlayerInteractionUtil.useItemDefault(null, 1, null), InteractionResult.FAIL)) {
                        return true;
                     } else {
                        this.primaryCount = offset + 22;
                        this.processBlaze(blaze2);
                        this.primaryBlaze = blaze2;
                        this.primaryNestedState = new MoodyGrappleshotController.PositionEntry(blaze2, offset, vec, vec2, this.computeDistance(blaze2));
                        double value2 = NebulaRuntime.computeDistance(this.computeDistance(blaze2), 1);
                        double value3 = NebulaRuntime.computeDistance(this.resolveDistance(blaze2), 1);
                        double value4 = NebulaRuntime.computeDistance(targetMotionTracker.getEstimatedVelocity().length(), 2);
                        int index = offset - this.count;
                        double value5 = value4;
                        double value6 = value3;
                        double value7 = value2;
                        NebulaChatLogger.logText(
                           "Moody Grappleshot",
                           "Threw the hook at a Blaze "
                              + value7
                              + " away, leading "
                              + value6
                              + "t at "
                              + value5
                              + " blocks per tick, "
                              + index
                              + "t after taking it"
                        );
                        this.processTarget();
                        return true;
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isBlaze(Blaze blaze2) {
      return MobHeadTextureUtil.matchesEntityPrimaryAlt(blaze2) || this.computeDistance(blaze2) <= 4.0;
   }

   public final Blaze getBlaze() {
      Blaze primaryBlaze2 = this.primaryBlaze;
      return !MobHeadTextureUtil.matchesEntityPrimaryAlt(primaryBlaze2) ? primaryBlaze2 : null;
   }

   private boolean matchesBoundingBox(AABB bounds, Vec3 vec, Vec3 vec2) {
      if (bounds.contains(vec)) {
         return true;
      } else {
         Vec3 vec3 = (Vec3)bounds.clip(vec, vec2).orElse(null);
         if (vec3 == null) {
            return false;
         } else {
            Vec3 vec4 = vec3;
            return this.enabled || AimPointSampler.canReachAimPointDefault(vec, bounds, vec4, 15.0, null, null, null, 112, null);
         }
      }
   }

   private double resolveDistance(Vec3 vec, Vec3 vec2, Vec3 vec3) {
      Vec3 vec4 = vec3.subtract(vec2);
      double value = RangesKt.coerceIn(vec.subtract(vec2).dot(vec4) / vec4.lengthSqr(), 0.0, 1.0);
      return vec.distanceTo(vec2.add(vec4.scale(value)));
   }

   private boolean isEntity(Entity entity) {
      if (entity instanceof ArmorStand) {
         Iterable ENTRIES = MoodyGrappleshotController.Holder.ENTRIES;
         boolean flag;
         if (ENTRIES instanceof Collection && ((Collection)ENTRIES).isEmpty()) {
            flag = false;
         } else {
            label51: {
               for (Object item : ENTRIES) {
                  EquipmentSlot equipmentSlot = (EquipmentSlot)item;
                  Item itemStack = ((ArmorStand)entity).getItemBySlot(equipmentSlot).getItem();
                  if ((
                     itemStack instanceof BlockItem ? (itemStack instanceof BlockItem ? (BlockItem)itemStack : null).getBlock() : null
                  ) instanceof AnvilBlock) {
                     flag = true;
                     break label51;
                  }
               }

               flag = false;
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static final boolean isBlazePrimary(Blaze blaze2) {
      return false;
   }

   private boolean isCount(int idx) {
      Integer intVal = SkyBlockItemUtils.applyWithDefaults(MinecraftAccessor.getPlayer().getInventory().getItem(idx), false, 1, null);
      if (intVal != null) {
         int index = intVal;
         if (!ActionBarStatsParser.INSTANCE.isCount(index)) {
            return true;
         } else {
            if (!this.primaryEnabled) {
               NebulaChatLogger.logText("Moody Grappleshot", "Skipped, not enough mana for " + index);
            }

            this.primaryEnabled = true;
            return false;
         }
      } else {
         return true;
      }
   }

   public static final boolean isState() {
      return true;
   }

   public MoodyGrappleshotController(
      String str, double doubleVal, Function0 action, Function0 action2, Function1 callback, double doubleVal2, boolean flag, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 8) != 0) {
         action2 = ((kotlin.jvm.functions.Function0) MoodyGrappleshotController::isState);
      }

      if ((idx & 16) != 0) {
         callback = ((kotlin.jvm.functions.Function1) blaze -> MoodyGrappleshotController.isBlazePrimary((Blaze) blaze));
      }

      if ((idx & 32) != 0) {
         doubleVal2 = 13.0;
      }

      if ((idx & 64) != 0) {
         flag = false;
      }

      this(str, doubleVal, action, action2, callback, doubleVal2, flag);
   }

   public MoodyGrappleshotController(String str, double distance2, Function0 actionCallback2, Function0 primaryActionCallback2, Function1 transformCallback2, double primaryDistance2, boolean enabled2) {
      super();
      this.distance = distance2;
      this.actionCallback = actionCallback2;
      this.primaryActionCallback = primaryActionCallback2;
      this.transformCallback = transformCallback2;
      this.primaryDistance = primaryDistance2;
      this.enabled = enabled2;
      this.clientClass = new HotbarSwapGuard(str);
      this.entryCache = Caffeine.newBuilder().weakKeys().build();
   }

   private void processTarget(MoodyGrappleshotController.PositionEntry positionEntry, int idx) {
      Entity entity = positionEntry.getEntity();
      if (entity == null) {
         entity = this.resolveEntity(positionEntry, idx);
      }

      Entity entity2 = entity;
      if (entity2 != null && !positionEntry.isState()) {
         if (entity2.isRemoved()) {
            positionEntry.setPrimaryCount(idx);
         } else {
            this.processTarget(positionEntry, entity2, idx);
         }
      }

      Blaze blaze2 = positionEntry.getBlaze();
      if (MobHeadTextureUtil.matchesEntityPrimaryAlt(blaze2)) {
         this.resetState(positionEntry, "It died with the hook out");
      } else if (positionEntry.isStatePrimary() && idx >= 30 && this.isBlaze(blaze2)) {
         this.entryCache.put(blaze2, 3);
         this.resetState(positionEntry, "Grabbed it at " + positionEntry.getAlternateCount() + "t, in at " + idx + "t");
      } else if (!(0 <= idx) || (idx >= 41)) {
         this.resetState(positionEntry, positionEntry.isStatePrimary() ? "Touched it at " + positionEntry.getAlternateCount() + "t, but it never came in" : "Missed");
      } else if (!positionEntry.isStatePrimary()) {
         if (entity2 == null) {
            if (idx >= 12) {
               this.resetState(positionEntry, "No hook seen in " + idx + "t");
            }
         } else if (positionEntry.isState() || positionEntry.getPrimaryDistance() >= this.computeDistance(blaze2) + 3.0) {
            this.resetState(positionEntry, "Missed");
         }
      }
   }

   public final void resetStatePrimary() {
      this.processTarget();
      this.clientClass.forceClear();
      this.primaryNestedState = null;
      this.primaryBlaze = null;
      this.nestedState = null;
      this.primaryEnabled = false;
   }

   public static final Unit resolveMoodyGrappleshotController(MoodyGrappleshotController moodyGrappleshotController, Function0 action, boolean flag) {
      if (!flag) {
         moodyGrappleshotController.secondaryEnabled = true;
      }

      action.invoke();
      return Unit.INSTANCE;
   }

   public static final boolean isCount(int idx, MoodyGrappleshotController moodyGrappleshotController, Entity entity) {
      return entity.tickCount <= idx && moodyGrappleshotController.isEntity(entity);
   }

   private AABB resolveBoundingBox(Blaze blaze2) {
      BowWeaponHandler.TargetMotionTracker targetMotionTracker = this.resolveBlaze(blaze2);
      return targetMotionTracker.getBoundingBoxAt(targetMotionTracker.predictPosition(this.resolveDistance(blaze2)));
   }

   public final Blaze getBlazePrimary() {
      return this.primaryNestedState != null ? this.primaryNestedState.getBlaze() : null;
   }

   private boolean isBlazeSecondary(Blaze blaze2) {
      if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(blaze2) && !blaze2.isInvisible() && !(Boolean)this.transformCallback.invoke(blaze2)) {
         Integer ifPresent = (Integer)this.entryCache.getIfPresent(blaze2);
         if ((ifPresent != null ? ifPresent : 0) < 3) {
            double distance2 = this.distance;
            double primaryDistance2 = this.primaryDistance;
            double value = this.computeDistance(blaze2);
            if (!(distance2 <= value) || (!(value <= primaryDistance2))) {
               return false;
            }

            if (this.enabled) {
               return true;
            }

            AABB bounds = this.resolveBoundingBox(blaze2);
            return AimPointSampler.canReachAimPointDefault(
               MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer()), bounds, bounds.getCenter(), 15.0, null, null, null, 112, null
            );
         }
      }

      return false;
   }

   private double resolveDistance(Blaze blaze2) {
      return 5.5 + this.computeDistance(blaze2) * 0.75;
   }

   public static final class Holder {
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(EquipmentSlot.values());
   }

   public static final class PositionEntry {
      public final Blaze blaze;
      public final int count;
      public final Vec3 position;
      public final Vec3 primaryPosition;
      public final double distance;
      public Entity entity;
      public Vec3 secondaryPosition;
      public int primaryCount;
      public double primaryDistance;
      public int secondaryCount;
      public double secondaryDistance;
      public int alternateCount;
      public final StringBuilder stringBuilder;

      public PositionEntry(Blaze blaze2, int count2, Vec3 position2, Vec3 primaryPosition2, double distance2) {
         this.blaze = blaze2;
         this.count = count2;
         this.position = position2;
         this.primaryPosition = primaryPosition2;
         this.distance = distance2;
         this.secondaryPosition = this.position;
         this.primaryCount = -1;
         this.secondaryDistance = Double.MAX_VALUE;
         this.alternateCount = -1;
         this.stringBuilder = new StringBuilder();
      }

      public final Blaze getBlaze() {
         return this.blaze;
      }

      public final int getCount() {
         return this.count;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final Vec3 getPrimaryPosition() {
         return this.primaryPosition;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final Entity getEntity() {
         return this.entity;
      }

      public final void setEntity(Entity entity2) {
         this.entity = entity2;
      }

      public final Vec3 getSecondaryPosition() {
         return this.secondaryPosition;
      }

      public final void setSecondaryPosition(Vec3 secondaryPosition2) {
         this.secondaryPosition = secondaryPosition2;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final void setPrimaryCount(int primaryCount2) {
         this.primaryCount = primaryCount2;
      }

      public final double getPrimaryDistance() {
         return this.primaryDistance;
      }

      public final void setPrimaryDistance(double primaryDistance2) {
         this.primaryDistance = primaryDistance2;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      public final void setSecondaryCount(int secondaryCount2) {
         this.secondaryCount = secondaryCount2;
      }

      public final double getSecondaryDistance() {
         return this.secondaryDistance;
      }

      public final void setSecondaryDistance(double secondaryDistance2) {
         this.secondaryDistance = secondaryDistance2;
      }

      public final int getAlternateCount() {
         return this.alternateCount;
      }

      public final void setAlternateCount(int alternateCount2) {
         this.alternateCount = alternateCount2;
      }

      public final StringBuilder getStringBuilder() {
         return this.stringBuilder;
      }

      public final boolean isState() {
         return this.primaryCount >= 0;
      }

      public final boolean isStatePrimary() {
         return this.alternateCount >= 0;
      }
   }

   public final static class HotbarSlotConstants {
      public static final IntRange HOTBAR_SLOT_RANGE = new IntRange(0, 7);

      public static final IntRange getHOTBAR_SLOT_RANGE() {
         return HOTBAR_SLOT_RANGE;
      }
   }

   public MoodyGrappleshotController(String str, double doubleVal, kotlin.jvm.functions.Function0 action) {
      this(str, doubleVal, action, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function1) null, 0.0, false, 120, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public MoodyGrappleshotController(String str, double doubleVal, kotlin.jvm.functions.Function0 action, double doubleVal2, boolean flag) {
      this(str, doubleVal, action, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function1) null, doubleVal2, flag, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public MoodyGrappleshotController(String str, double doubleVal, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, kotlin.jvm.functions.Function1 callback) {
      this(str, doubleVal, action, action2, callback, 0.0, false, 96, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
