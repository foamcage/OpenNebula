package zip.nebula.client.feature.combat.weapons;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.hunting.MobMotionTracker;
import zip.nebula.client.feature.rift.crux.CruxTeleportValidator;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.JitterRandomizer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.MovementInputTracker;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
public final class MeleeCombatStrategy extends CombatStrategy {
   public static final MeleeCombatStrategy.Companion COMPANION;
   public final MeleeCombatStrategy.MeleeWeaponSettings nestedState;
   public final InputController.CpsClicker primaryNestedState;
   public final CooldownTimer cooldownTimer;
   public LivingEntity targetEntity;
   public MobMotionTracker clientClass;
   public final MeleeCombatStrategy.MeleeHitTracker primaryClientClass;
   public final JitterRandomizer secondaryClientClass;
   public final MeleeBandEvaluator oOnQ;
   public final Function1 transformCallback;
   public final Function1 primaryTransformCallback;
   public final Function1 secondaryTransformCallback;
   public final MeleeMovementPlanner alternateClientClass;
   public final MeleeJumpAttackPlanner meleeCombat;
   public MeleeCombatStrategy.Mode secondaryNestedState;
   public int count;
   public MeleeCombatStrategy.Mode alternateNestedState;
   public boolean enabled;
   public WalkPathExecutor.Controls stateValue;
   public long timestamp;
   public boolean primaryEnabled;
   public int primaryCount;
   public int secondaryCount;
   public MeleeBandEvaluator.PositionEntry fallbackNestedState;
   public int alternateCount;
   public int fallbackCount;
   public Vec3 position;
   public int extendedCount;
   public boolean secondaryEnabled;
   public boolean alternateEnabled;
   public MobMotionTracker.MotionState extendedNestedState;
   public int internalCount;
   public int directCount;
   public int cachedCount;
   public int resolvedCount;
   public int checkedCount;
   public String text;
   public EntityAim fallbackClientClass;
   public boolean fallbackEnabled;
   public int filteredCount;
   public List items;
   public int normalizedCount;
   public static final int COUNT;
   public static final IntRange INDEX_RANGE;
   public static final IntRange PRIMARY_INDEX_RANGE;
   public static final IntRange SECONDARY_INDEX_RANGE;
   public static final IntRange ALTERNATE_INDEX_RANGE;
   public static final IntRange FALLBACK_INDEX_RANGE;
   public static boolean extendedEnabled;
   public static final Set itemSet;
   public static int boundedCount;

   boolean isCombatTarget(CombatTarget combatTarget, Vec3 vec, double doubleVal) {
      return valueWithDefaults(this, combatTarget, vec, doubleVal, 0.0, 4, null)
         || invokeWithDefaults(this, combatTarget.getTargetEntity(), doubleVal, null, 2, null) && this.isCombatTargetPrimary(combatTarget, vec, doubleVal);
   }

   public final List resolveItems(LivingEntity livingEntity) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return CollectionsKt.emptyList();
      } else {
         LocalPlayer player2 = player;
         double value = SkyBlockItemUtils.resolveEntries(player2.getInventory().getSelectedItem());
         MeleeMovementPlanner.DistanceBand distanceBand = invokeWithDefaults(this, livingEntity, value, false, false, 0.0, 16, null);
         EntityCombatTarget entityCombatTarget = CombatTargetExtensions.asCombatTarget(livingEntity);
         Vec3 vec = livingEntity.position();
         MeleeBandEvaluator.PositionEntry positionEntry = this.oOnQ
            .resolveItems(
               invokeWithDefaults(this, livingEntity, entityCombatTarget, vec, distanceBand, value, 0.0, 32, null),
               null,
               MobHeadTextureUtil.resolveVecForEntity(player2),
               vec,
               distanceBand.getIdealDistance(),
               this.secondaryClientClass.getSignedBias(),
               this.secondaryClientClass.getSessionSeed(),
               this.resolveItems(vec, entityCombatTarget)
            );
         Iterable items2 = this.oOnQ.getItems();
         items2 = CollectionsKt.sortedWith(items2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         MeleeBandEvaluator.PositionEntry cmpPositionEntry = (MeleeBandEvaluator.PositionEntry)_cmpA1;
         Comparable cmpPrimaryDistance = cmpPositionEntry.getPrimaryDistance();
         cmpPositionEntry = (MeleeBandEvaluator.PositionEntry)_cmpB1;
         Comparable cmpComparable = cmpPrimaryDistance;
         return ComparisonsKt.compareValues(cmpComparable, cmpPositionEntry.getPrimaryDistance());
      }));
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));

         for (Object item : items2) {
            MeleeBandEvaluator.PositionEntry positionEntry2 = (MeleeBandEvaluator.PositionEntry)item;
            String str = NebulaRuntime.resolveTextEntry(positionEntry2.getPosition());
            double value2 = NebulaRuntime.computeDistance(positionEntry2.getDistance(), 1);
            double value3 = NebulaRuntime.computeDistance(positionEntry2.getPrimaryDistance(), 2);
            String text2 = positionEntry2.isEnabled() ? " jump" : "";
            String text3 = ((positionEntry != null) && (positionEntry2.getCount() == positionEntry.getCount())) ? " <- picked" : "";
            String text4 = text2;
            double value4 = value3;
            double value5 = value2;
            list.add(str + " ring " + value5 + " score " + value4 + text4 + text3);
         }

         List list2 = (List)list;
         double value6 = NebulaRuntime.computeDistance(distanceBand.getMinDistance(), 1);
         double value7 = NebulaRuntime.computeDistance(distanceBand.getMaxDistance(), 1);
         double value8 = NebulaRuntime.computeDistance(distanceBand.getIdealDistance(), 1);
         double value9 = NebulaRuntime.computeDistance(value, 1);
         int count2 = list2.size();
         double value10 = value9;
         double value11 = value8;
         double value12 = value7;
         double value13 = value6;
         return CollectionsKt.plus(
            CollectionsKt.listOf("Band " + value13 + "-" + value12 + ", centre " + value11 + ", reach " + value10 + ", " + count2 + " spots"), list2
         );
      }
   }

   public static final void setExtendedEnabled(boolean flag) {
      extendedEnabled = flag;
   }

   public static void setBoundedCount(int idx) {
      boundedCount = idx;
   }

   public final MeleeCombatStrategy.MeleeWeaponSettings getNestedState() {
      return this.nestedState;
   }

   public static final boolean isTargetEntity(LivingEntity livingEntity, Vec3 vec) {
      return WorldUtils.horizontalDistance(vec, livingEntity.position()) >= 0.75;
   }

   boolean isState(WalkPathExecutor.Controls controls, Vec3 vec, boolean flag) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return false;
      } else {
         ClientLevel level2 = level;
         PlayerPhysicsSimulator position2 = SlayerFootworkController.COMPANION.getPosition();
         PlayerPhysicsSimulator positionPrimary = position2.getPositionPrimary();
         double value = flag ? 3.0 : 1.5;
         boolean matched = !JumpTrajectorySimulator.INSTANCE.isWorldLevel(level2, position2.getBoundingBox());
         byte sizeDp = 6;

         for (int i = 0; i < sizeDp; i++) {
            controls.applyPlayerPhysicsSimulator(positionPrimary);
            positionPrimary.processTargetExtended();
            if (positionPrimary.isPrimaryEnabled()
               || position2.getDistanceAlternate() - positionPrimary.getDistanceAlternate() > value
               || !position2.isStatePrimary() && positionPrimary.isStatePrimary()
               || !(Boolean)this.secondaryTransformCallback.invoke(positionPrimary.getPosition())
               || matched && JumpTrajectorySimulator.INSTANCE.isWorldLevel(level2, positionPrimary.getBoundingBox())) {
               return false;
            }

            if (WorldUtils.horizontalDistance(positionPrimary.getPosition(), vec) <= 1.2) {
               return true;
            }
         }

         return true;
      }
   }

   void processTarget() {
      this.clearPositionBlacklist();
      this.oOnQ.resetState();
      this.alternateClientClass.reset();
      this.primaryClientClass.processTarget();
      this.secondaryClientClass.reseed();
      this.meleeCombat.resetState();
      this.clientClass = null;
      this.secondaryNestedState = null;
      this.count = 0;
      this.alternateNestedState = null;
      this.primaryEnabled = false;
      this.primaryCount = 0;
      this.secondaryCount = this.secondaryClientClass.nextIntInRange(PRIMARY_INDEX_RANGE);
      this.fallbackNestedState = null;
      this.alternateCount = 0;
      this.fallbackCount = 0;
      this.position = null;
      this.extendedCount = 0;
      this.secondaryEnabled = false;
      this.alternateEnabled = false;
      this.extendedNestedState = null;
      this.fallbackClientClass = null;
      this.fallbackEnabled = false;
      this.filteredCount = 0;
      this.normalizedCount = 0;
      this.cachedCount = 0;
      this.resolvedCount = 0;
      this.checkedCount = this.secondaryClientClass.nextIntInRange(FALLBACK_INDEX_RANGE);
      this.internalCount = 0;
      this.directCount = RangesKt.random(INDEX_RANGE, Random.Default);
      this.processTargetSecondary();
   }

   boolean isTargetEntityAlt(LivingEntity livingEntity, boolean flag) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      return player.isInLiquid() && livingEntity.getY() > player.getY() && (flag || player.isEyeInFluid(FluidTags.LAVA) || player.isEyeInFluid(FluidTags.WATER));
   }

   void processTarget(WalkPathExecutor.Controls controls, LivingEntity livingEntity, FireVeilController.CombatSettings combatSettings) {
      this.processNone(MeleeCombatStrategy.Mode.JUMP, WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), livingEntity.position()));
      this.processTargetAlt(controls);
      this.fallbackEnabled = true;
      FireVeilController.invokeWithDefaults(
         FireVeilController.INSTANCE,
         new EntityAim(livingEntity, this.meleeCombat.getDistance(), 30.0, this.transformCallback),
         combatSettings.resolveRotationSettings(0.5),
         false,
         4,
         null
      );
   }

   List resolveItems(Vec3 vec, CombatTarget combatTarget) {
      double value = 6.0;
      AABB bounds = new AABB(
         vec.x - value - (double)1,
         vec.y - value - (double)1,
         vec.z - value - (double)1,
         vec.x + value + (double)1,
         vec.y + value + (double)1,
         vec.z + value + (double)1
      );
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      return SequencesKt.toList(
         SequencesKt.map(
            SequencesKt.filter(
               SequencesKt.filter(SequencesKt.filter(sequence, MeleeCombatStrategy.Holder.INSTANCE), new MeleeCombatStrategy.SecondaryPositionEntry(vec, value)),
               ((kotlin.jvm.functions.Function1) livingEntity -> MeleeCombatStrategy.isMeleeStrategy(this, combatTarget, (LivingEntity) livingEntity))
            ),
            ((kotlin.jvm.functions.Function1) livingEntity -> MeleeCombatStrategy.resolvePositionSecondary((LivingEntity) livingEntity))
         )
      );
   }

   WalkPathExecutor.Controls resolveTargetEntity(LivingEntity livingEntity, MobMotionTracker mobMotionTracker) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 vec = mobMotionTracker.predictPosition(2.0);
      Pair pair = SlayerFootworkController.COMPANION
         .resolvePair(player.getYRot(), vec.x - player.getX(), vec.z - player.getZ(), new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null));
      int idx = ((Number)pair.component1()).intValue();
      int index = ((Number)pair.component2()).intValue();
      WalkPathExecutor.Controls controls = new WalkPathExecutor.Controls(idx, index, idx > 0);
      return this.isState(controls, vec, livingEntity.getY() < player.getY() - 1.0) ? controls : null;
   }

   boolean isPosition(Vec3 vec, Vec3 vec2) {
      Iterable items2 = this.items;
      boolean flag;
      if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
         flag = false;
      } else {
         Iterator it = items2.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            SpatialRegion spatialRegion = (SpatialRegion)obj;
            if (this.isStateAlt(spatialRegion, vec) && (vec2 == null || !this.isStateAlt(spatialRegion, vec2))) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   public static final boolean hasMeleeStrategy(MeleeCombatStrategy meleeCombatStrategy, Vec3 vec) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      return !meleeCombatStrategy.isPosition(vec, player != null ? player.position() : null);
   }

   public static final boolean isMeleeStrategy(MeleeCombatStrategy meleeCombatStrategy, Vec3 vec) {
      return !meleeCombatStrategy.isPositionBlacklisted(vec) && (Boolean)meleeCombatStrategy.secondaryTransformCallback.invoke(vec);
   }

   public static final boolean isState(MeleeCombatStrategy.PositionEntry positionEntry, Vec3 vec) {
      return positionEntry.isPositionPrimary(vec);
   }

   boolean isTargetEntity(LivingEntity livingEntity) {
      Iterable iterable = itemSet;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            Class classVal = (Class)obj;
            if (classVal.isInstance(livingEntity)) {
               flag = true;
               break;
            }
         }
      }

      return (flag) || (livingEntity instanceof RemotePlayer && !MobHeadTextureUtil.matchesPlayerPrimary((Player)livingEntity));
   }

   public static boolean invokeWithDefaults(MeleeCombatStrategy meleeCombatStrategy, LivingEntity livingEntity, double doubleVal, Vec3 vec, int idx, Object obj) {
      if ((idx & 2) != 0) {
         vec = meleeCombatStrategy.resolvePositionAlt(livingEntity);
      }

      return meleeCombatStrategy.isTargetEntity(livingEntity, doubleVal, vec);
   }

   public static final boolean isMeleeStrategyAlt(MeleeCombatStrategy meleeCombatStrategy, Entity entity) {
      return (Boolean)meleeCombatStrategy.nestedState.getHitsInTheWay().invoke(entity) || meleeCombatStrategy.isEntity(entity);
   }

   public static final void processEnabled(boolean flag, boolean flag2, MeleeBandEvaluator.PositionEntry positionEntry, MeleeCombatStrategy meleeCombatStrategy, Vec3 vec, FireVeilController.CombatSettings combatSettings, double doubleVal) {
      if (!flag && !flag2 && !positionEntry.isEnabled()) {
         meleeCombatStrategy.blacklistPosition(vec);
         meleeCombatStrategy.oOnQ.registerPosition(vec);
         meleeCombatStrategy.fallbackNestedState = null;
         meleeCombatStrategy.position = null;
      } else {
         Runnable callback = combatSettings.getPathfindingSettings().getCallback();
         if (callback != null) {
            callback.run();
         }

         meleeCombatStrategy.processTargetAlt(MeleeCombatStrategy.Mode.FOOTWORK, "arrived", doubleVal);
      }
   }

   public static final Vec3 resolvePositionAlt(MeleeCombatStrategy meleeCombatStrategy, Vec3 vec) {
      return meleeCombatStrategy.resolveStandPosition(vec);
   }

   @Override
   public void renderDebugOverlay(Render3DEvent render3DEvent) {
      if (extendedEnabled) {
         this.oOnQ.processWorldRenderer(render3DEvent, this.fallbackNestedState);
         if (this.position != null) {
            Vec3 position2 = this.position;
            WorldRender3D.INSTANCE
               .handleRenderDEvent(
                  render3DEvent,
                  WorldUtils.boxAround(position2.add(0.0, 0.05, 0.0), 0.3, 0.05, 0.3),
                  ColorUtil.withAlpha(Color.CYAN, 40),
                  ColorUtil.withAlpha(Color.CYAN, 220),
                  1.0,
                  false,
                  false
               );
         }
      }
   }

   public static final Vec3 createPosition(double doubleVal, double doubleVal2, LivingEntity livingEntity, double doubleVal3, Vec3 vec, int idx) {
      double value = doubleVal * (double)idx + doubleVal2;
      return new Vec3(livingEntity.position().x + doubleVal3 * Math.cos(value), vec.y, livingEntity.position().z + doubleVal3 * Math.sin(value));
   }

   boolean isStateAlt(SpatialRegion spatialRegion, Vec3 vec) {
      BlockPos pos = BlockPos.containing(vec.x, vec.y, vec.z);
      BlockPos pos2 = pos.below();
      double value = 0.3;
      BlockPos[] posArr = new BlockPos[]{
         BlockPos.containing(vec.x - value, vec.y, vec.z - value),
         BlockPos.containing(vec.x + value, vec.y, vec.z - value),
         BlockPos.containing(vec.x - value, vec.y, vec.z + value),
         BlockPos.containing(vec.x + value, vec.y, vec.z + value)
      };
      if (!spatialRegion.containsBlock(pos) && !spatialRegion.containsBlock(pos2) && !spatialRegion.containsPoint(vec)) {
         BlockPos[] posArr2 = posArr;
         int idx = 0;
         int length = posArr.length;

         boolean flag;
         flag = false;
         for (; idx < length; idx++) {

            BlockPos pos3 = posArr2[idx];
            if (spatialRegion.containsBlock(pos3) || spatialRegion.containsBlock(pos3.below())) {
               flag = true;
               break;
            }

            }

         if (!flag) {
            return false;
         }
      }

      return true;
   }

   boolean isEntity(Entity entity) {
      return entity instanceof LivingEntity
         && ((LivingEntity)entity).isAlive()
         && !(entity instanceof ArmorStand)
         && !(entity instanceof Player)
         && !MobHeadTextureUtil.matchesEntity((LivingEntity)entity);
   }

   public static final boolean isStatePrimary(MeleeCombatStrategy.PositionEntry positionEntry, Vec3 vec) {
      return positionEntry.isPosition(vec);
   }

   public static final boolean isMeleeStrategyPrimary(MeleeCombatStrategy meleeCombatStrategy, Entity entity) {
      return meleeCombatStrategy.isEntity(entity);
   }

   boolean isCombatTargetPrimary(CombatTarget combatTarget, Vec3 vec, double doubleVal) {
      return this.isCombatTarget(combatTarget, vec.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer()) + 1.0, 0.0), doubleVal, 1.62);
   }

   void processTargetAlt(MeleeCombatStrategy.Mode secondaryNestedState2, String str, double doubleVal) {
      if (secondaryNestedState2 == MeleeCombatStrategy.Mode.FOOTWORK) {
         this.alternateClientClass.reset();
         this.primaryEnabled = false;
      }

      this.secondaryNestedState = secondaryNestedState2;
      this.count = 0;
      this.secondaryCount = this.secondaryClientClass.nextIntInRange(PRIMARY_INDEX_RANGE);
      Object alternateNestedState2 = this.alternateNestedState;
      if (this.alternateNestedState == null) {
         alternateNestedState2 = "none";
      }

      double value = NebulaRuntime.computeDistance(doubleVal, 1);
      String text2 = this.text;
      double value2 = value;
      Object obj = alternateNestedState2;
      NebulaChatLogger.logText("Melee Combat", "Phase " + obj + " -> " + secondaryNestedState2 + " (d=" + value2 + ", " + str + ", " + text2 + ")");
      this.alternateNestedState = secondaryNestedState2;
   }

   @Override
   public void beginEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
        MeleeCombatStrategyTasks.beginEngagement(this, combatTarget, combatSettings);
    }

   WalkPathExecutor.Controls resolveTargetEntity(LivingEntity livingEntity, CombatTarget combatTarget, double doubleVal, Function0 action) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      LivingEntity livingEntity2;
      if (action != null) {
         livingEntity2 = (LivingEntity)action.invoke();
         if (livingEntity2 != null) {
            LivingEntity livingEntity3 = livingEntity2;
            livingEntity2 = livingEntity3 != livingEntity && livingEntity3.isAlive() ? livingEntity3 : null;
         } else {
            livingEntity2 = null;
         }
      } else {
         livingEntity2 = this.resolveTargetEntityAlt(livingEntity, combatTarget);
      }

      if (livingEntity2 == null) {
         return null;
      } else {
         LivingEntity livingEntity4 = livingEntity2;
         Vec3 vec = livingEntity4.position();
         Pair pair = SlayerFootworkController.COMPANION
            .resolvePair(player.getYRot(), vec.x - player.getX(), vec.z - player.getZ(), new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null));
         int idx = ((Number)pair.component1()).intValue();
         int index = ((Number)pair.component2()).intValue();
         WalkPathExecutor.Controls controls = new WalkPathExecutor.Controls(idx, index, idx > 0);
         if (!this.isState(controls, vec, livingEntity4.getY() < player.getY() - 1.0)) {
            return null;
         } else {
            PlayerPhysicsSimulator position2 = SlayerFootworkController.COMPANION.getPosition();
            byte sizeDp = 3;

            for (int i = 0; i < sizeDp; i++) {
               controls.applyPlayerPhysicsSimulator(position2);
               position2.processTargetExtended();
            }

            boolean flag = livingEntity.getBoundingBox().distanceToSqr(position2.getPosition().add(0.0, (double)position2.getFactor(), 0.0)) <= (doubleVal - 0.3) * (doubleVal - 0.3);
            return flag ? controls : new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
         }
      }
   }


   @Override
   public boolean tickEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
        return MeleeCombatStrategyTasks.tickEngagement(this, combatTarget, combatSettings);
    }

   public final Vec3 resolvePosition(LivingEntity livingEntity, double doubleVal, double doubleVal2, CombatTarget combatTarget) {
      Object player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = ((LocalPlayer) player);
         MeleeCombatStrategy.PositionEntry positionEntry = new MeleeCombatStrategy.PositionEntry(this, livingEntity, doubleVal2, combatTarget);
         Vec3 position2 = positionEntry.getPosition();
         Vec3 vec2 = positionEntry.resolvePosition(position2);
         Vec3 vec3;
         if (vec2 != null) {
            Vec3 vec4 = vec2;
            vec3 = positionEntry.isPosition(vec4) && positionEntry.isPositionPrimary(vec4) ? vec4 : null;
         } else {
            vec3 = null;
         }

         Vec3 vec5 = vec3;
         if (!(livingEntity.position().y - position2.y > doubleVal) || vec5 == null && positionEntry.isPrimaryEnabled()) {
            Vec3 vec6 = MobHeadTextureUtil.resolveVecForEntity(player2);
            byte sizeDp = 44;
            double value = (Math.PI * 2) / (double)sizeDp;
            double value2 = (double)Math.abs(livingEntity.getId() % sizeDp) / (double)sizeDp * value;
            double value3 = RangesKt.coerceAtLeast(doubleVal, 0.7);
            Sequence sequence = SequencesKt.filter(
               SequencesKt.filter(
                  SequencesKt.filter(
                     SequencesKt.mapNotNull(
                        SequencesKt.map(
                           CollectionsKt.asSequence(RangesKt.until(0, sizeDp)), ((kotlin.jvm.functions.Function1) number -> MeleeCombatStrategy.createPosition(value, value2, livingEntity, value3, position2, KotlinReflectBridge.unboxInt(number)))
                        ),
                        ((kotlin.jvm.functions.Function1) vec -> MeleeCombatStrategy.resolvePositionExtra(positionEntry, (Vec3) vec))
                     ),
                     ((kotlin.jvm.functions.Function1) vec -> MeleeCombatStrategy.isStatePrimary(positionEntry, (Vec3) vec))
                  ),
                  ((kotlin.jvm.functions.Function1) vec -> MeleeCombatStrategy.isTargetEntity(livingEntity, (Vec3) vec))
               ),
               ((kotlin.jvm.functions.Function1) vec -> MeleeCombatStrategy.isState(positionEntry, (Vec3) vec))
            );
            Iterator it = sequence.iterator();
            if (!it.hasNext()) {
               player = null;
            } else {
               Object obj = it.next();
               if (!it.hasNext()) {
                  player = obj;
               } else {
                  Vec3 vec7 = (Vec3)obj;
                  double distance2 = vec7.distanceTo(livingEntity.position());
                  double distance3 = vec7.distanceTo(vec6);
                  double value4 = Math.abs(vec7.y - vec6.y) * 3.0;
                  double value5 = RangesKt.coerceAtLeast(1.0 - WorldUtils.horizontalDistance(vec7, livingEntity.position()), 0.0) * 6.0;
                  double value6 = distance3 * 0.6 + distance2 * 1.5 + value4 + value5;

                  do {
                     Object item = it.next();
                     Vec3 vec8 = (Vec3)item;
                     distance3 = vec8.distanceTo(livingEntity.position());
                     value4 = vec8.distanceTo(vec6);
                     value5 = Math.abs(vec8.y - vec6.y) * 3.0;
                     double value7 = RangesKt.coerceAtLeast(1.0 - WorldUtils.horizontalDistance(vec8, livingEntity.position()), 0.0) * 6.0;
                     double value8 = value4 * 0.6 + distance3 * 1.5 + value5 + value7;
                     if (Double.compare(value6, value8) > 0) {
                        obj = item;
                        value6 = value8;
                     }
                  } while (it.hasNext());

                  player = obj;
               }
            }

            Object vec9 = (player);
            if ((Vec3)(player) == null) {
               vec9 = vec5;
            }

            return ((Vec3) vec9);
         } else {
            return vec5;
         }
      }
   }

   public static final boolean isMeleeStrategy(MeleeCombatStrategy meleeCombatStrategy, CombatTarget combatTarget, LivingEntity livingEntity) {
      return meleeCombatStrategy.isEntity(livingEntity) && !combatTarget.matchesEntity(livingEntity);
   }

   public static final boolean isMeleeStrategy(MeleeCombatStrategy meleeCombatStrategy, CombatTarget combatTarget, Vec3 vec, double doubleVal) {
      return meleeCombatStrategy.isCombatTargetPrimary(combatTarget, vec, doubleVal);
   }

   MeleeMovementPlanner.DistanceBand resolveTargetEntity(LivingEntity livingEntity, double doubleVal, boolean flag, boolean flag2, double doubleVal2) {
      Vec3 vec = this.resolvePositionAlt(livingEntity);
      double value = this.isTargetEntity(livingEntity, doubleVal, vec) ? MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer()) : doubleVal2;
      return this.computeTargetEntity(livingEntity, doubleVal, flag, flag2, (Boolean)this.nestedState.getBackUp().invoke(), vec.y + value + 1.62);
   }

   public static final boolean isMeleeStrategyAlt(MeleeCombatStrategy meleeCombatStrategy, LivingEntity livingEntity, double doubleVal, Vec3 vec) {
      return meleeCombatStrategy.isTargetEntity(livingEntity, doubleVal, vec);
   }

   void processTarget(MobMotionTracker mobMotionTracker) {
      if (mobMotionTracker.getBehaviorState() != this.extendedNestedState) {
         this.extendedNestedState = mobMotionTracker.getBehaviorState();
         MobMotionTracker.MotionState behaviorState = mobMotionTracker.getBehaviorState();
         double value = NebulaRuntime.computeDistance(mobMotionTracker.getHorizontalSpeed(), 2);
         double value2 = NebulaRuntime.computeDistance(mobMotionTracker.getRadialSpeed(), 2);
         String text2 = this.text;
         double value3 = value2;
         double value4 = value;
         MobMotionTracker.MotionState motionState = behaviorState;
         NebulaChatLogger.logText("Melee Combat", "Motion " + motionState + " speed " + value4 + ", radial " + value3 + ", " + text2);
      }
   }

   MeleeBandEvaluator.PositionEntry resolveTargetEntity(LivingEntity livingEntity, CombatTarget combatTarget, MobMotionTracker mobMotionTracker, double doubleVal, boolean flag, boolean flag2, double doubleVal2) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      MeleeMovementPlanner.DistanceBand distanceBand = this.resolveTargetEntity(livingEntity, doubleVal, flag, flag2, doubleVal2);
      Object vec;
      if (mobMotionTracker.getBehaviorState() == MobMotionTracker.MotionState.TELEPORTED || !(Boolean)this.nestedState.getUsePredictedLookVec().invoke()) {
         vec = null;
      } else if (flag2) {
         Double value = mobMotionTracker.estimateInterceptTicks(player.position(), MovementInputTracker.INSTANCE.getDistance(), distanceBand.getIdealDistance());
         vec = mobMotionTracker.predictLinearPosition(value != null ? value : 20.0);
      } else {
         vec = mobMotionTracker.predictPosition(6.0);
      }

      Vec3 vec2 = ((Vec3) vec);
      if (vec2 != null) {
         vec = new Vec3(vec2.x, livingEntity.getY(), vec2.z);
      } else {
         vec = null;
      }

      Vec3 vec3 = ((Vec3) vec);
      List list;
      if (vec3 != null) {
         list = this.resolveItems(livingEntity, combatTarget, vec3, distanceBand, doubleVal, doubleVal2);
      } else {
         list = null;
      }

      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      List list2;
      label64: {
         list2 = list;
         if (vec3 != null) {
            vec = !list2.isEmpty() ? vec3 : null;
            if (vec != null) {
               break label64;
            }
         }

         vec = livingEntity.position();
      }

      Vec3 vec4 = ((Vec3) vec);
      Object collection = list2;
      if (((Collection) collection).isEmpty()) {
         vec = ((this.resolveItems(livingEntity, combatTarget, vec4, distanceBand, doubleVal, doubleVal2)));
      } else {
         vec = ((collection));
      }

      List list3 = (List)vec;
      return this.oOnQ
         .resolveItems(
            list3,
            this.fallbackNestedState,
            MobHeadTextureUtil.resolveVecForEntity(player),
            vec4,
            distanceBand.getIdealDistance(),
            this.secondaryClientClass.getSignedBias(),
            this.secondaryClientClass.getSessionSeed(),
            this.resolveItems(vec4, combatTarget)
         );
   }

   public static final Vec3 resolvePositionExtra(MeleeCombatStrategy.PositionEntry positionEntry, Vec3 vec) {
      return positionEntry.resolvePosition(vec);
   }

   public static int getBoundedCount() {
      return boundedCount;
   }

   public MeleeCombatStrategy() {
      this(null, 1, null);
   }

   public MeleeCombatStrategy(MeleeCombatStrategy.MeleeWeaponSettings nestedState2) {
      this.nestedState = nestedState2;
      this.primaryNestedState = new InputController.CpsClicker(7, 10);
      this.cooldownTimer = new CooldownTimer(DurationKt.toDuration(120, DurationUnit.SECONDS));
      this.primaryClientClass = new MeleeCombatStrategy.MeleeHitTracker();
      this.secondaryClientClass = new JitterRandomizer();
      this.oOnQ = new MeleeBandEvaluator();
      this.transformCallback = ((kotlin.jvm.functions.Function1) entity -> MeleeCombatStrategy.isMeleeStrategyPrimary(this, (Entity) entity));
      this.primaryTransformCallback = ((kotlin.jvm.functions.Function1) entity -> MeleeCombatStrategy.isMeleeStrategyAlt(this, (Entity) entity));
      this.secondaryTransformCallback = ((kotlin.jvm.functions.Function1) vec -> MeleeCombatStrategy.hasMeleeStrategy(this, (Vec3) vec));
      this.alternateClientClass = new MeleeMovementPlanner(this.secondaryTransformCallback, ((kotlin.jvm.functions.Function0) () -> MeleeCombatStrategy.resolveCount(this)));
      this.meleeCombat = new MeleeJumpAttackPlanner(this.transformCallback, this.secondaryTransformCallback);
      this.timestamp = -4611686018427387904L;
      this.secondaryCount = this.secondaryClientClass.nextIntInRange(PRIMARY_INDEX_RANGE);
      this.directCount = RangesKt.random(INDEX_RANGE, Random.Default);
      this.checkedCount = this.secondaryClientClass.nextIntInRange(FALLBACK_INDEX_RANGE);
      this.text = "";
      this.items = CollectionsKt.emptyList();
   }

   public MeleeCombatStrategy(MeleeCombatStrategy.MeleeWeaponSettings meleeWeaponSettings, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         meleeWeaponSettings = new MeleeCombatStrategy.MeleeWeaponSettings(false, 0.0, null, null, null, false, false, null, false, 511, null);
      }

      this(meleeWeaponSettings);
   }

   static {
      if (getBoundedCount() != 0) {
         setBoundedCount(42);
      }

      COMPANION = new MeleeCombatStrategy.Companion(null);
      COUNT = 8;
      INDEX_RANGE = new IntRange(40, 60);
      PRIMARY_INDEX_RANGE = new IntRange(8, 12);
      SECONDARY_INDEX_RANGE = new IntRange(8, 20);
      ALTERNATE_INDEX_RANGE = new IntRange(4, 9);
      FALLBACK_INDEX_RANGE = new IntRange(4, 7);
      Class[] classVals = new Class[]{
         Bat.class, Bee.class, Blaze.class, Ghast.class, Phantom.class, Vex.class, Allay.class, Breeze.class, WitherBoss.class, RemotePlayer.class
      };
      itemSet = SetsKt.setOf(classVals);
   }

   LivingEntity resolveTargetEntityAlt(LivingEntity livingEntity2, CombatTarget combatTarget) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 vec = player.position();
      double value = 16.0;
      AABB bounds = new AABB(
         vec.x - value - (double)1,
         vec.y - value - (double)1,
         vec.z - value - (double)1,
         vec.x + value + (double)1,
         vec.y + value + (double)1,
         vec.z + value + (double)1
      );
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Sequence sequence2 = SequencesKt.filter(
         SequencesKt.filter(SequencesKt.filter(sequence, MeleeCombatStrategy.PrimaryHolder.INSTANCE), new MeleeCombatStrategy.PrimaryPositionEntry(vec, value)),
         ((kotlin.jvm.functions.Function1) livingEntity -> MeleeCombatStrategy.isTargetEntity(livingEntity2, combatTarget, player, (LivingEntity) livingEntity))
      );
      Iterator it = sequence2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            LivingEntity livingEntity3 = (LivingEntity)item;
            double value2 = WorldUtils.horizontalDistance(livingEntity3.position(), vec)
               + (double)Math.abs(
                     Rotation.COMPANION
                        .getRotationSecondary()
                        .resolveRotationSecondary(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity3.getEyePosition(), null, 2, null))
                        .getYaw()
                  )
                  / 6.0;

            do {
               Object item2 = it.next();
               LivingEntity livingEntity4 = (LivingEntity)item2;
               double value3 = WorldUtils.horizontalDistance(livingEntity4.position(), vec)
                  + (double)Math.abs(
                        Rotation.COMPANION
                           .getRotationSecondary()
                           .resolveRotationSecondary(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity4.getEyePosition(), null, 2, null))
                           .getYaw()
                     )
                     / 6.0;
               if (Double.compare(value2, value3) > 0) {
                  item = item2;
                  value2 = value3;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (LivingEntity)obj;
   }

   void processTargetPrimary() {
      this.alternateClientClass.reset();
      this.secondaryNestedState = null;
      this.count = 0;
      this.primaryCount = 0;
      this.primaryEnabled = false;
   }

   void processTargetAlt(WalkPathExecutor.Controls stateValue2) {
      stateValue2.processTarget();
      this.enabled = true;
      this.stateValue = stateValue2;
   }

   @Override
   public void resetStrategy() {
      this.primaryNestedState.reset();
      this.items = CollectionsKt.emptyList();
      this.processTarget();
      this.targetEntity = null;
   }

   public static boolean invokeWithDefaults(MeleeCombatStrategy meleeCombatStrategy, Vec3 vec, Vec3 vec2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         vec2 = null;
      }

      return meleeCombatStrategy.isPosition(vec, vec2);
   }

   boolean isTargetEntity(LivingEntity livingEntity, double doubleVal, Vec3 vec) {
      return (this.isTargetEntity(livingEntity) || this.normalizedCount >= 15) && livingEntity.getY() - (vec.y + 1.62) > doubleVal;
   }

   Vec3 resolvePosition(Vec3 vec) {
      Vec3 vec2 = MobHeadTextureUtil.transformVec(vec);
      double value = vec.y - vec2.y;
      return !(value < 2.0) && !(value > 5.0) ? this.resolveStandPosition(vec2) : null;
   }

   List resolveItems(LivingEntity livingEntity, CombatTarget combatTarget, Vec3 vec, MeleeMovementPlanner.DistanceBand distanceBand, double doubleVal, double doubleVal2) {
      MeleeCombatStrategy.PositionEntry positionEntry;
      Vec3 vec2;
      boolean flag;
      Vec3 vec3;
      MeleeBandEvaluator.PrimaryPositionEntry primaryPositionEntry;
      label79: {
         positionEntry = new MeleeCombatStrategy.PositionEntry(this, livingEntity, doubleVal, combatTarget);
         vec2 = new Vec3(vec.x - livingEntity.getX(), 0.0, vec.z - livingEntity.getZ());
         flag = vec2.length() > 2.0;
         vec3 = positionEntry.getPosition().add(vec2);
         Vec3 vec4 = positionEntry.resolvePosition(vec3);
         if (vec4 != null) {
            Vec3 vec5 = vec4;
            Vec3 vec6 = positionEntry.isPosition(vec5) ? vec5 : null;
            if (vec6 != null) {
               Vec3 vec7 = vec6;
               Boolean boolVal = resolveActive(flag, vec2, this, combatTarget, doubleVal, doubleVal2, positionEntry, livingEntity, vec7);
               if (boolVal != null) {
                  boolean matched = boolVal;
                  primaryPositionEntry = new MeleeBandEvaluator.PrimaryPositionEntry(-1, vec7, 0.0, matched);
               } else {
                  primaryPositionEntry = null;
               }
               break label79;
            }
         }

         primaryPositionEntry = null;
      }

      MeleeBandEvaluator.PrimaryPositionEntry primaryPositionEntry2 = primaryPositionEntry;
      double value = Math.max(0.0, (double)livingEntity.getBbWidth() / 2.0 - 0.3);
      Pair[] pairs = new Pair[]{
         TuplesKt.to(distanceBand.getIdealDistance() - 0.5, 16), TuplesKt.to(distanceBand.getIdealDistance(), 24), TuplesKt.to(Math.min(distanceBand.getIdealDistance() + 0.6, doubleVal - 0.3), 24)
      };
      List list = CollectionsKt.listOf(pairs);
      List listBuilder = CollectionsKt.createListBuilder();
      List list2 = listBuilder;
      Iterable iterable = list;
      int idx = 0;

      for (Object item : iterable) {
         int index = idx++;
         if (index < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         Pair pair = (Pair)item;
         int index2 = index;
         double value2 = ((Number)pair.component1()).doubleValue();
         int index3 = ((Number)pair.component2()).intValue();
         double value3 = RangesKt.coerceAtLeast(value2, 0.7) + value;
         double value4 = (Math.PI * 2) / (double)index3;
         double value5 = (double)Math.abs(livingEntity.getId() % index3) / (double)index3 * value4;

         for (int i = 0; i < index3; i++) {
            double value6 = value4 * (double)i + value5;
            Vec3 vec8 = new Vec3(vec.x + value3 * Math.cos(value6), vec3.y, vec.z + value3 * Math.sin(value6));
            Vec3 vec9 = positionEntry.resolvePosition(vec8);
            if (vec9 == null) {
               vec9 = this.resolvePosition(vec8);
               if (vec9 == null) {
                  continue;
               }
            }

            Vec3 vec10 = vec9;
            if (positionEntry.isPosition(vec10) && !this.oOnQ.hasPosition(vec10) && !(WorldUtils.horizontalDistance(vec10, vec) < 0.75)) {
               Boolean boolVal2 = resolveActive(flag, vec2, this, combatTarget, doubleVal, doubleVal2, positionEntry, livingEntity, vec10);
               if (boolVal2 != null) {
                  boolean matched2 = boolVal2;
                  list2.add(new MeleeBandEvaluator.PrimaryPositionEntry(index2 * 100 + i, vec10, value3, matched2));
               }
            }
         }
      }

      List list3 = CollectionsKt.build(listBuilder);
      return CollectionsKt.plus(list3, CollectionsKt.listOfNotNull(primaryPositionEntry2));
   }

   static final Boolean resolveActive(
      boolean flag, Vec3 vec, MeleeCombatStrategy meleeCombatStrategy, CombatTarget combatTarget, double doubleVal, double doubleVal2, MeleeCombatStrategy.PositionEntry positionEntry, LivingEntity livingEntity, Vec3 vec2
   ) {
      if (flag) {
         return false;
      } else {
         Vec3 vec3 = vec2.subtract(vec);
         if (meleeCombatStrategy.isCombatTarget(combatTarget, vec3, doubleVal, (double)MinecraftAccessor.getPlayer().getEyeHeight() + doubleVal2)) {
            return false;
         } else {
            boolean matched = positionEntry.isPrimaryEnabled() || livingEntity.getY() - vec2.y > 1.0;
            return matched && meleeCombatStrategy.isCombatTargetPrimary(combatTarget, vec3, doubleVal) ? true : null;
         }
      }
   }

   public static final int resolveCount(MeleeCombatStrategy meleeCombatStrategy) {
      return meleeCombatStrategy.secondaryClientClass.nextIntInRange(SECONDARY_INDEX_RANGE);
   }

   public static boolean valueWithDefaults(MeleeCombatStrategy meleeCombatStrategy, CombatTarget combatTarget, Vec3 vec, double doubleVal, double doubleVal2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         doubleVal2 = (double)MinecraftAccessor.getPlayer().getEyeHeight();
      }

      return meleeCombatStrategy.isCombatTarget(combatTarget, vec, doubleVal, doubleVal2);
   }

   Vec3 resolvePositionAlt(LivingEntity livingEntity) {
      return this.isTargetEntity(livingEntity) && !livingEntity.isInLiquid() ? MobHeadTextureUtil.transformVec(livingEntity.position()) : MobHeadTextureUtil.resolveVecForEntity(livingEntity);
   }

   boolean isEntity(Entity entity, CombatTarget combatTarget, Vec3 vec, double doubleVal, Rotation rotation) {
      return this.isEntity(entity)
         && CruxTeleportValidator.canCruxTeleportValidator(CruxTeleportValidator.INSTANCE, vec, combatTarget, doubleVal, rotation, null, this.transformCallback, 8, null)
         && AimPointSampler.findBestVisiblePointDefault(combatTarget.getTargetEntity().getBoundingBox(), vec, doubleVal, rotation.getPosition(), combatTarget.getTargetEntity(), null, 32, null)
            == null;
   }

   Vec3 resolvePositionPrimary(LivingEntity livingEntity) {
      return livingEntity.position().add(0.0, (double)livingEntity.getBbHeight() / 2.0, 0.0);
   }

   public static List invokeWithDefaults(
      MeleeCombatStrategy meleeCombatStrategy, LivingEntity livingEntity, CombatTarget combatTarget, Vec3 vec, MeleeMovementPlanner.DistanceBand distanceBand, double doubleVal, double doubleVal2, int idx, Object obj
   ) {
      if ((idx & 32) != 0) {
         doubleVal2 = 0.0;
      }

      return meleeCombatStrategy.resolveItems(livingEntity, combatTarget, vec, distanceBand, doubleVal, doubleVal2);
   }

   public static final boolean isExtendedEnabled() {
      return extendedEnabled;
   }

   public static final Vec3 resolvePositionSecondary(MeleeCombatStrategy meleeCombatStrategy, LivingEntity livingEntity) {
      return meleeCombatStrategy.resolvePositionAlt(livingEntity);
   }

   void processNone(MeleeCombatStrategy.Mode mode, double doubleVal) {
      if (mode != this.alternateNestedState) {
         Object alternateNestedState2 = this.alternateNestedState;
         if (this.alternateNestedState == null) {
            alternateNestedState2 = "none";
         }

         double value = NebulaRuntime.computeDistance(doubleVal, 1);
         String text2 = this.text;
         double value2 = value;
         Object obj = alternateNestedState2;
         NebulaChatLogger.logText("Melee Combat", "Phase " + obj + " -> " + mode + " (d=" + value2 + ", " + text2 + ")");
         this.alternateNestedState = mode;
      }
   }

   MeleeMovementPlanner.DistanceBand computeTargetEntity(LivingEntity livingEntity, double doubleVal, boolean flag, boolean flag2, boolean flag3, double doubleVal2) {
      double optimalRange = this.nestedState.getOptimalRange();
      AABB boundingBox = livingEntity.getBoundingBox();
      double value = Math.max(Math.max(boundingBox.minY - doubleVal2, doubleVal2 - boundingBox.maxY), 0.0);
      double value2 = Math.sqrt(Math.max((doubleVal - 0.3) * (doubleVal - 0.3) - value * value, 0.0)) + 0.3;
      double value3 = 0.0;
      double value4 = 0.0;
      double value5 = 0.0;
      double value6 = 0.0;
      if (this.nestedState.isFarEnd()) {
         value3 = value2 - 0.4;
         value4 = value2;
         value5 = value2 - 0.15;
         value6 = value2 - 0.8;
      } else if (flag2) {
         value3 = 0.8;
         value4 = doubleVal - 0.5;
         value5 = 1.6;
         value6 = 0.6;
      } else if (flag) {
         value3 = 1.5;
         value4 = Math.min(doubleVal - 0.3, 2.5);
         value5 = 2.0;
         value6 = 1.1;
      } else {
         value3 = Math.max(1.0, optimalRange - 0.6);
         value4 = Math.min(doubleVal - 0.35, optimalRange + 0.4);
         value5 = optimalRange;
         value6 = 0.8;
      }

      double value7 = RangesKt.coerceAtLeast(Math.min(value4, value2), 0.5);
      if (!flag3) {
         return new MeleeMovementPlanner.DistanceBand(0.0, value7, RangesKt.coerceIn(value5, 0.0, value7), 0.0);
      } else {
         double value8 = RangesKt.coerceAtLeast(Math.min(value3, value7 - 0.3), 0.0);
         return new MeleeMovementPlanner.DistanceBand(value8, value7, RangesKt.coerceIn(value5, value8, value7), Math.min(value6, value8));
      }
   }

   public static final Unit resolveMeleeStrategy(MeleeCombatStrategy meleeCombatStrategy, Vec3 vec, CombatTarget combatTarget, double doubleVal, double doubleVal2, FireVeilController.CombatSettings combatSettings, String str) {
      meleeCombatStrategy.blacklistPosition(vec);
      meleeCombatStrategy.oOnQ.registerPosition(vec);
      meleeCombatStrategy.fallbackNestedState = null;
      meleeCombatStrategy.position = null;
      if (meleeCombatStrategy.isCombatTarget(combatTarget, MinecraftAccessor.getPlayer().position(), doubleVal)) {
         meleeCombatStrategy.processTargetAlt(MeleeCombatStrategy.Mode.FOOTWORK, "walk failed, target in reach", doubleVal2);
      } else {
         Function1 handlerCallback = combatSettings.getPathfindingSettings().getHandlerCallback();
         if (handlerCallback != null) {
            handlerCallback.invoke(str);
         }

         Runnable pathFailCallback = combatSettings.getPathFailCallback();
         if (pathFailCallback != null) {
            pathFailCallback.run();
         }
      }

      return Unit.INSTANCE;
   }

   public static final boolean isTargetEntity(LivingEntity livingEntity, CombatTarget combatTarget, LocalPlayer player, LivingEntity livingEntity2) {
      return livingEntity2 != livingEntity
         && Objects.equals(livingEntity2.getClass(), livingEntity.getClass())
         && !combatTarget.matchesEntity(livingEntity2)
         && livingEntity2.isAlive()
         && !livingEntity2.isInvisible()
         && livingEntity2.tickCount >= 10
         && (!(livingEntity2 instanceof RemotePlayer) || !MobHeadTextureUtil.matchesPlayerPrimary((Player)livingEntity2))
         && Math.abs(livingEntity2.getY() - player.getY()) < 4.0;
   }

   public static MeleeMovementPlanner.DistanceBand invokeWithDefaults(
      MeleeCombatStrategy meleeCombatStrategy, LivingEntity livingEntity, double doubleVal, boolean flag, boolean flag2, double doubleVal2, int idx, Object obj
   ) {
      if ((idx & 16) != 0) {
         doubleVal2 = 0.0;
      }

      return meleeCombatStrategy.resolveTargetEntity(livingEntity, doubleVal, flag, flag2, doubleVal2);
   }

   boolean isCombatTarget(CombatTarget combatTarget, Vec3 vec, double doubleVal, double doubleVal2) {
      Vec3 vec2 = vec.add(0.0, doubleVal2, 0.0);
      AABB boundingBox = combatTarget.getTargetEntity().getBoundingBox();
      return AimPointSampler.findBestVisiblePoint(boundingBox, vec2, doubleVal - 0.1, boundingBox.getCenter().subtract(vec2).normalize(), combatTarget.getTargetEntity(), this.transformCallback)
         != null;
   }

   public static final Vec3 resolvePositionSecondary(LivingEntity livingEntity) {
      return livingEntity.position();
   }

   void processTargetSecondary() {
      if (this.enabled) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         this.enabled = false;
         this.stateValue = null;
      }
   }

   public static enum Mode {
      TRAVEL,
      FOOTWORK,
      JUMP,
      SWIM,
      WAIT;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class Holder implements Function1 {
      public static final MeleeCombatStrategy.Holder INSTANCE = new MeleeCombatStrategy.Holder();

      public final Boolean resolveActive(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive(obj);
      }
   }

   public final class PositionEntry {
      public final LivingEntity targetEntity;
      public final double distance;
      public final CombatTarget jFXB;
      public final LocalPlayer player;
      public final Level worldLevel;
      public final Vec3 position;
      public final boolean enabled;
      public final boolean primaryEnabled;
      public final MeleeCombatStrategy this$0;

      public PositionEntry(MeleeCombatStrategy this0, LivingEntity targetEntity2, double distance2, CombatTarget jFXB2) {
         this.this$0 = this0;
         this.targetEntity = targetEntity2;
         this.distance = distance2;
         this.jFXB = jFXB2;
         this.player = MinecraftAccessor.getPlayer();
         this.worldLevel = this.targetEntity.level();
         this.position = MeleeCombatStrategy.resolvePositionSecondary(this.this$0, this.targetEntity);
         this.enabled = this.targetEntity.isInWater()
            || WorldUtils.getLoadedBlockState(WorldUtils.toBlockPos(this.position)).getFluidState().is(FluidTags.WATER);
         this.primaryEnabled = MeleeCombatStrategy.isMeleeStrategyAlt(this.this$0, this.targetEntity, this.distance, this.position);
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final boolean isPrimaryEnabled() {
         return this.primaryEnabled;
      }

      public final boolean isPosition(Vec3 vec) {
         if (!this.this$0.isPositionBlacklisted(vec) && !MeleeCombatStrategy.invokeWithDefaults(this.this$0, vec, null, 2, null)) {
            AABB bounds = this.player.getBoundingBox().move(vec.subtract(this.player.position())).inflate(0.03, 0.0, 0.03);
            return this.worldLevel.noCollision(this.player, bounds)
               && (this.enabled || !this.worldLevel.containsAnyLiquid(bounds))
               && this.worldLevel.getBlockStatesIfLoaded(bounds).noneMatch(((java.util.function.Predicate) arg -> MeleeCombatStrategy.PositionEntry.isTransformCallback(((kotlin.jvm.functions.Function1) blockState -> MeleeCombatStrategy.PositionEntry.isBlockState((BlockState) blockState)), arg)));
         } else {
            return false;
         }
      }

      public final Vec3 resolvePosition(Vec3 vec) {
         Vec3 vec2 = MeleeCombatStrategy.resolvePositionAlt(this.this$0, vec);
         if (vec2 != null) {
            return vec2;
         } else if (!this.enabled) {
            return null;
         } else {
            BlockPos pos = WorldUtils.toBlockPos(vec);
            int idx = pos.getY() + 3;
            int index = pos.getY() - 4;
            for (; idx >= index; idx--) {
                  BlockPos pos2 = BlockPos.containing(vec.x, (double)idx, vec.z);
                  BlockState loadedBlockState = WorldUtils.getLoadedBlockState(pos2);
                  if (!loadedBlockState.getFluidState().isEmpty() && WorldUtils.getLoadedBlockState(pos2.above()).getFluidState().isEmpty()) {
                     return new Vec3(vec.x, (double)pos2.getY() + (double)loadedBlockState.getFluidState().getHeight(this.worldLevel, pos2), vec.z);
                  }

                              }

            return null;
         }
      }

      public final boolean isPositionPrimary(Vec3 vec) {
         return MeleeCombatStrategy.valueWithDefaults(this.this$0, this.jFXB, vec, this.distance, 0.0, 4, null)
            || this.primaryEnabled && MeleeCombatStrategy.isMeleeStrategy(this.this$0, this.jFXB, vec, this.distance);
      }

      public static final boolean isBlockState(BlockState blockState) {
         return blockState.getFluidState().is(FluidTags.LAVA);
      }

      public static final boolean isTransformCallback(Function1 callback, Object obj) {
         return (Boolean)callback.invoke(obj);
      }
   }

   public static final class PrimaryPositionEntry implements Function1 {
      public final Vec3 position;
      public final double distance;

      public PrimaryPositionEntry(Vec3 position2, double distance2) {
         this.position = position2;
         this.distance = distance2;
      }

      public final Boolean resolveActive(Entity entity) {
         return entity.position().distanceTo(this.position) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive((Entity)obj);
      }
   }

   public static final class MeleeWeaponSettings {
      public final boolean useGemstoneGauntletAbility;
      public final double optimalRange;
      public final Function0 backUp;
      public final Function0 sneakNear;
      public final Function0 usePredictedLookVec;
      public final boolean useRightClick;
      public final boolean useLeftClick;
      public final Function1 hitsInTheWay;
      public final boolean farEnd;

      public final boolean isUseLeftClick() {
         return this.useLeftClick;
      }

      public final double getOptimalRange() {
         return this.optimalRange;
      }

      public static final boolean isState() {
         return true;
      }

      public static final boolean isStatePrimary() {
         return true;
      }

      public final boolean isUseRightClick() {
         return this.useRightClick;
      }

      public final boolean isFarEnd() {
         return this.farEnd;
      }

      public static final boolean isStateSecondary() {
         return true;
      }

      public MeleeWeaponSettings() {
         this(false, 0.0, null, null, null, false, false, null, false, 511, null);
      }

      public MeleeWeaponSettings(
         boolean flag,
         double doubleVal,
         Function0 action,
         Function0 action2,
         Function0 action3,
         boolean flag2,
         boolean flag3,
         Function1 callback,
         boolean flag4,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            flag = false;
         }

         if ((idx & 2) != 0) {
            doubleVal = 2.0;
         }

         if ((idx & 4) != 0) {
            action = ((kotlin.jvm.functions.Function0) MeleeCombatStrategy.MeleeWeaponSettings::isStateSecondary);
         }

         if ((idx & 8) != 0) {
            action2 = ((kotlin.jvm.functions.Function0) MeleeCombatStrategy.MeleeWeaponSettings::isState);
         }

         if ((idx & 16) != 0) {
            action3 = ((kotlin.jvm.functions.Function0) MeleeCombatStrategy.MeleeWeaponSettings::isStatePrimary);
         }

         if ((idx & 32) != 0) {
            flag2 = false;
         }

         if ((idx & 64) != 0) {
            flag3 = true;
         }

         if ((idx & 128) != 0) {
            callback = ((kotlin.jvm.functions.Function1) entity -> MeleeCombatStrategy.MeleeWeaponSettings.isEntity((Entity) entity));
         }

         if ((idx & 256) != 0) {
            flag4 = false;
         }

         this(flag, doubleVal, action, action2, action3, flag2, flag3, callback, flag4);
      }

      public MeleeWeaponSettings(boolean useGemstoneGauntletAbility2, double optimalRange2, Function0 backUp2, Function0 sneakNear2, Function0 usePredictedLookVec2, boolean useRightClick2, boolean useLeftClick2, Function1 hitsInTheWay2, boolean farEnd2) {
         super();
         this.useGemstoneGauntletAbility = useGemstoneGauntletAbility2;
         this.optimalRange = optimalRange2;
         this.backUp = backUp2;
         this.sneakNear = sneakNear2;
         this.usePredictedLookVec = usePredictedLookVec2;
         this.useRightClick = useRightClick2;
         this.useLeftClick = useLeftClick2;
         this.hitsInTheWay = hitsInTheWay2;
         this.farEnd = farEnd2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MeleeCombatStrategy.MeleeWeaponSettings)) {
            return false;
         } else {
            MeleeCombatStrategy.MeleeWeaponSettings meleeWeaponSettings = (MeleeCombatStrategy.MeleeWeaponSettings)other;
            if (this.useGemstoneGauntletAbility != meleeWeaponSettings.useGemstoneGauntletAbility) {
               return false;
            } else if (Double.compare(this.optimalRange, meleeWeaponSettings.optimalRange) != 0) {
               return false;
            } else if (!Objects.equals(this.backUp, meleeWeaponSettings.backUp)) {
               return false;
            } else if (!Objects.equals(this.sneakNear, meleeWeaponSettings.sneakNear)) {
               return false;
            } else if (!Objects.equals(this.usePredictedLookVec, meleeWeaponSettings.usePredictedLookVec)) {
               return false;
            } else if (this.useRightClick != meleeWeaponSettings.useRightClick) {
               return false;
            } else if (this.useLeftClick != meleeWeaponSettings.useLeftClick) {
               return false;
            } else {
               return (Objects.equals(this.hitsInTheWay, meleeWeaponSettings.hitsInTheWay)) && (this.farEnd == meleeWeaponSettings.farEnd);
            }
         }
      }

      @Override
      public String toString() {
         boolean farEnd2 = this.farEnd;
         Function1 hitsInTheWay2 = this.hitsInTheWay;
         boolean useLeftClick2 = this.useLeftClick;
         boolean useRightClick2 = this.useRightClick;
         Function0 usePredictedLookVec2 = this.usePredictedLookVec;
         Function0 sneakNear2 = this.sneakNear;
         Function0 backUp2 = this.backUp;
         double optimalRange2 = this.optimalRange;
         boolean useGemstoneGauntletAbility2 = this.useGemstoneGauntletAbility;
         return "MeleeWeaponSettings(useGemstoneGauntletAbility="
            + useGemstoneGauntletAbility2
            + ", optimalRange="
            + optimalRange2
            + ", backUp="
            + backUp2
            + ", sneakNear="
            + sneakNear2
            + ", usePredictedLookVec="
            + usePredictedLookVec2
            + ", useRightClick="
            + useRightClick2
            + ", useLeftClick="
            + useLeftClick2
            + ", hitsInTheWay="
            + hitsInTheWay2
            + ", farEnd="
            + farEnd2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.useGemstoneGauntletAbility);
         idx = idx * 31 + Double.hashCode(this.optimalRange);
         idx = idx * 31 + this.backUp.hashCode();
         idx = idx * 31 + this.sneakNear.hashCode();
         idx = idx * 31 + this.usePredictedLookVec.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.useRightClick);
         idx = idx * 31 + Boolean.hashCode(this.useLeftClick);
         idx = idx * 31 + this.hitsInTheWay.hashCode();
         return idx * 31 + Boolean.hashCode(this.farEnd);
      }

      public final boolean isUseGemstoneGauntletAbility() {
         return this.useGemstoneGauntletAbility;
      }

      public static final boolean isEntity(Entity entity) {
         return false;
      }

      public final Function0 getBackUp() {
         return this.backUp;
      }

      public final Function0 getSneakNear() {
         return this.sneakNear;
      }

      public final Function1 getHitsInTheWay() {
         return this.hitsInTheWay;
      }

      public final Function0 getUsePredictedLookVec() {
         return this.usePredictedLookVec;
      }
   
      public MeleeWeaponSettings(double doubleVal, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, kotlin.jvm.functions.Function1 callback) {
         this(false, doubleVal, action, action2, (kotlin.jvm.functions.Function0) null, false, false, callback, false, 369, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MeleeWeaponSettings(double doubleVal) {
         this(false, doubleVal, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, false, false, (kotlin.jvm.functions.Function1) null, false, 509, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MeleeWeaponSettings(boolean flag, boolean flag2) {
         this(false, 0.0, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, flag, flag2, (kotlin.jvm.functions.Function1) null, false, 415, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MeleeWeaponSettings(kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, boolean flag) {
         this(false, 0.0, action, action2, (kotlin.jvm.functions.Function0) null, false, flag, (kotlin.jvm.functions.Function1) null, false, 435, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MeleeWeaponSettings(kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function1 callback, boolean flag) {
         this(false, 0.0, action, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, false, false, callback, flag, 123, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MeleeWeaponSettings(double doubleVal, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2) {
         this(false, doubleVal, (kotlin.jvm.functions.Function0) null, action, action2, false, false, (kotlin.jvm.functions.Function1) null, false, 485, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MeleeWeaponSettings(double doubleVal, kotlin.jvm.functions.Function0 action) {
         this(false, doubleVal, (kotlin.jvm.functions.Function0) null, action, (kotlin.jvm.functions.Function0) null, false, false, (kotlin.jvm.functions.Function1) null, false, 501, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class SecondaryPositionEntry implements Function1 {
      public final Vec3 position;
      public final double distance;

      public SecondaryPositionEntry(Vec3 position2, double distance2) {
         this.position = position2;
         this.distance = distance2;
      }

      public final Boolean resolveActive(Entity entity) {
         return entity.position().distanceTo(this.position) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive((Entity)obj);
      }
   }

   public static final class PrimaryHolder implements Function1 {
      public static final MeleeCombatStrategy.PrimaryHolder INSTANCE = new MeleeCombatStrategy.PrimaryHolder();

      public final Boolean resolveActive(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive(obj);
      }
   }

   public static final class Companion {
      public final void applyEnabled(boolean flag) {
         MeleeCombatStrategy.setExtendedEnabled(flag);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }

      public final boolean isState() {
         return MeleeCombatStrategy.isExtendedEnabled();
      }
   }

   public final static class MeleeHitTracker {
      public MeleeCombatStrategy.MeleeHitTracker.Mode nestedState = MeleeCombatStrategy.MeleeHitTracker.Mode.UNKNOWN;
      public int count;
      public int primaryCount;
      public int secondaryCount;
      public float factor = Float.NaN;
      public float primaryFactor = Float.NaN;
      public int alternateCount = Integer.MIN_VALUE;
      public int fallbackCount;
      public int extendedCount;
      public static final int COUNT = 8;

      public final void processTarget() {
         this.nestedState = MeleeCombatStrategy.MeleeHitTracker.Mode.UNKNOWN;
         this.count = 0;
         this.primaryCount = 0;
         this.secondaryCount = 0;
         this.factor = Float.NaN;
         this.primaryFactor = Float.NaN;
         this.alternateCount = Integer.MIN_VALUE;
         this.fallbackCount = 0;
         this.extendedCount = 0;
      }

      public final void processTargetPrimary() {
         if (this.fallbackCount == 0) {
            this.extendedCount = this.primaryCount;
         }

         int idx = this.fallbackCount++;
      }

      public final void processTargetEntity(LivingEntity livingEntity, boolean flag) {
         int idx = this.primaryCount++;
         float health = livingEntity.getHealth();
         if (health != this.factor) {
            this.fallbackCount = 0;
         }

         if (livingEntity.hurtTime > this.secondaryCount) {
            int index = this.count++;
            this.alternateCount = this.primaryCount;
            this.primaryFactor = Float.isNaN(this.factor) ? health : Math.max(this.factor, health);
         }

         this.secondaryCount = livingEntity.hurtTime;
         this.factor = health;
         if (flag) {
            this.nestedState = MeleeCombatStrategy.MeleeHitTracker.Mode.ONE_HIT;
         } else if (this.nestedState != MeleeCombatStrategy.MeleeHitTracker.Mode.TANKY && livingEntity.isAlive()) {
            int index2 = this.primaryCount - this.alternateCount;
            double value = MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity);
            double value2 = value > 0.0 && health > 0.0F ? (double)(this.primaryFactor - health) / value : 0.0;
            String str;
            if (this.count >= 1 && index2 == 8 && value2 > 0.0 && value2 < 0.35) {
               int count2 = this.count;
               double value3 = NebulaRuntime.computeDistance(value2 * 100.0, 0);
               int index3 = count2;
               str = "hit " + index3 + " took " + value3 + "%";
            } else if (this.count >= 2 && index2 >= 12) {
               str = "alive after " + this.count + " hits";
            } else {
               if (this.fallbackCount < 5 || this.primaryCount - this.extendedCount < 10) {
                  return;
               }

               str = MobHeadTextureUtil.matchesEntity(livingEntity) ? "held at 1 HP" : this.fallbackCount + " clicks changed no health";
            }

            String text2 = str;
            this.nestedState = MeleeCombatStrategy.MeleeHitTracker.Mode.TANKY;
            NebulaChatLogger.logText("Melee Combat", "Profile TANKY (" + text2 + ")");
         }
      }

      public final MeleeCombatStrategy.MeleeHitTracker.Mode getNestedState() {
         return this.nestedState;
      }


      public static enum Mode {
         UNKNOWN,
         ONE_HIT,
         TANKY;

         public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      }
   }

}
