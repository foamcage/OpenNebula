package zip.nebula.client.feature.combat.core;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.hunting.MobMotionTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.JitterRandomizer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.aotv.NoTeleportZoneRegistry;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.rotation.core.RotationTimingCalculator;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.MeleeBandEvaluator;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.WitherImpactTargeter;
public final class WitherImpactController extends CombatStrategy {
   public static final WitherImpactController.Companion COMPANION = new WitherImpactController.Companion(null);
   public final WitherImpactController.WitherImpactWeaponSettings entry;
   public final int count;
   public WitherImpactController.TravelKind secondaryEntry;
   public WitherImpactController.TravelKind altEntry;
   public boolean enabled;
   public final InputController.CpsClicker fallbackEntry;
   public final CooldownTimer cooldownTimer;
   public Vec3 position;
   public Vec3 secondaryPosition;
   public String text;
   public long timestamp;
   public boolean secondaryEnabled;
   public boolean altEnabled;
   public int secondaryCount;
   public boolean fallbackEnabled;
   public LivingEntity livingEntity;
   public MobMotionTracker extraEntry;
   public WitherImpactTargeter.SecondaryPositionState auxEntry;
   public List items;
   public final WitherImpactTargeter witherImpactTargeter;
   public final JitterRandomizer extendedEntry;
   public final MeleeBandEvaluator oOn;
   public boolean extraEnabled;
   public long secondaryTimestamp;
   public int altCount;
   public int fallbackCount;
   public MeleeBandEvaluator.PositionEntry deferredEntry;
   public int extraCount;
   public Vec3 altPosition;
   public EntityFollowGoal pendingEntry;
   public Vec3 fallbackPosition;
   public Vec3 extraPosition;
   public final Function1 handler;
   public final Function1 secondaryHandler;
   public final CombatStrategy gbErSb;
   public static final IntRange intRange = new IntRange(6, 10);
   public static boolean active;

   @Override
   public boolean isEngagementActive() {
      return this.secondaryEntry != WitherImpactController.TravelKind.REGEN;
   }

   private boolean shouldPosition() {
      if (this.position == null) {
         return false;
      } else {
         Vec3 position2 = this.position;
         double distance = MobHeadTextureUtil.resolveVecForPlayer(MinecraftAccessor.getPlayer()).distanceTo(position2);
         if (distance > 1.0 && !CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
            return true;
         } else {
            if (distance > 1.0 && System.currentTimeMillis() - this.timestamp < 500L) {
               Double value;
               if (this.secondaryPosition != null) {
                  Vec3 secondaryPosition2 = this.secondaryPosition;
                  value = NebulaRuntime.computeDistance(MobHeadTextureUtil.resolveVecForPlayer(MinecraftAccessor.getPlayer()).distanceTo(secondaryPosition2), 1);
               } else {
                  value = null;
               }

               Double value2 = value;
               String str = this.secondaryEnabled ? "hop" : "cast";
               String text3 = NebulaRuntime.resolveTextEntry(position2);
               double value3 = NebulaRuntime.computeDistance(distance, 1);
               String text2 = this.text;
               double value4 = value3;
               String text4 = text3;
               String text5 = str;
               NebulaChatLogger.logText(
                  "Wither Impact",
                  "No answer to the "
                     + text5
                     + ", expected the landing at "
                     + text4
                     + ", "
                     + value4
                     + " from here, "
                     + value2
                     + " from where it was cast ("
                     + text2
                     + ")"
               );
            }

            this.position = null;
            if (this.secondaryEnabled) {
               this.secondaryEnabled = false;
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            }

            return false;
         }
      }
   }

   private RotationTarget resolveEntry(LivingEntity livingEntity2) {
      return new EntityAim(livingEntity2, 0.85, 64.0);
   }

   public static final boolean shouldFallbackPosition(WitherImpactController witherImpactController, Rotation rotation) {
      Vec3 fallbackPosition2 = witherImpactController.fallbackPosition;
      if (witherImpactController.fallbackPosition == null) {
         fallbackPosition2 = MobHeadTextureUtil.resolveVecForPlayer(MinecraftAccessor.getPlayer());
      }

      return witherImpactController.witherImpactTargeter.shouldSecondaryEntry(rotation, WitherImpactTargeter.ImpactKind.IMPACT, fallbackPosition2);
   }

   public static final boolean isActive() {
      return active;
   }

   public final Integer getCount() {
      Integer count2 = this.count;
      int idx = count2.intValue();
      return this.enabled ? count2 : null;
   }

   public static final boolean shouldFallbackPositionSecondary(WitherImpactController witherImpactController, Rotation rotation) {
      Vec3 fallbackPosition2 = witherImpactController.fallbackPosition;
      if (witherImpactController.fallbackPosition == null) {
         fallbackPosition2 = MobHeadTextureUtil.resolveVecForPlayer(MinecraftAccessor.getPlayer());
      }

      return witherImpactController.witherImpactTargeter.shouldSecondaryEntry(rotation, WitherImpactTargeter.ImpactKind.HOP, fallbackPosition2);
   }

   private void updateWitherImpact(MeleeBandEvaluator.PositionEntry positionEntry) {
      NebulaChatLogger.logText("Wither Impact", "No cast from the spot at " + NebulaRuntime.resolveTextEntry(positionEntry.getPosition()) + ", picking another");
      this.blacklistPosition(positionEntry.getPosition());
      this.oOn.registerPosition(positionEntry.getPosition());
      this.deferredEntry = null;
      this.altPosition = null;
   }

   private void updateWitherImpact() {
      this.witherImpactTargeter.updateSecondaryEntry();
      this.auxEntry = null;
      this.secondaryEntry = null;
      this.altCount = 0;
   }

   private void updateEntry(WitherImpactTargeter.SecondaryPositionState secondaryPositionState, FireVeilController.CombatSettings combatSettings) {
      if (secondaryPositionState.isSecondaryEnabled()) {
         FireVeilController.invokeWithDefaults(
            FireVeilController.INSTANCE, new ViewAim(secondaryPositionState.getRotation(), 1.5F, 5.0F), combatSettings.resolveRotationSettings(0.35), false, 4, null
         );
      } else {
         FireVeilController.invokeWithDefaults(
            FireVeilController.INSTANCE, new ViewAim(secondaryPositionState.getRotation(), 3.5F, 5.0F, this.handler), combatSettings.resolveRotationSettings(0.5), false, 4, null
         );
      }
   }

   @Override
   public void renderDebugOverlay(Render3DEvent render3DEvent) {
      if (active) {
         this.oOn.processWorldRenderer(render3DEvent, this.deferredEntry);
         if (this.altPosition != null) {
            Vec3 altPosition2 = this.altPosition;
            WorldRender3D.INSTANCE
               .handleRenderDEvent(
                  render3DEvent,
                  WorldUtils.boxAround(altPosition2.add(0.0, 0.05, 0.0), 0.3, 0.05, 0.3),
                  ColorUtil.withAlpha(Color.CYAN, 40),
                  ColorUtil.withAlpha(Color.CYAN, 220),
                  1.0,
                  false,
                  false
               );
         }

         if (this.extraPosition != null) {
            Vec3 extraPosition2 = this.extraPosition;
            WorldRender3D.INSTANCE
               .handleRenderDEvent(
                  render3DEvent,
                  WorldUtils.boxAround(extraPosition2.add(0.0, 0.05, 0.0), 0.2, 0.05, 0.2),
                  ColorUtil.withAlpha(Color.WHITE, 40),
                  ColorUtil.withAlpha(Color.WHITE, 220),
                  1.0,
                  false,
                  false
               );
         }

         if (this.auxEntry != null) {
            WitherImpactTargeter.SecondaryPositionState auxEntry2 = this.auxEntry;
            WitherImpactTargeter.SecondaryPositionState secondaryPositionState = auxEntry2.isEnabled() ? auxEntry2 : null;
            if (secondaryPositionState != null) {
               WitherImpactTargeter.SecondaryPositionState secondaryPositionState2 = secondaryPositionState;
               Color color = secondaryPositionState2.getEntry() == WitherImpactTargeter.ImpactKind.HOP ? Color.MAGENTA : Color.ORANGE;
               WorldRender3D.INSTANCE
                  .handleRenderDEvent(
                     render3DEvent,
                     WorldUtils.boxAround(secondaryPositionState2.getPosition().add(0.0, 0.9, 0.0), 0.3, 0.9, 0.3),
                     ColorUtil.withAlpha(color, 40),
                     ColorUtil.withAlpha(color, 220),
                     1.0,
                     false,
                     false
                  );
            }
         }
      }
   }

   private Rotation resolveRotation() {
      Rotation rotationSecondary = Rotation.COMPANION.getRotationSecondary();
      HitResult hitResult = RaycastUtil.raycastCombinedByRotationDefault(
         RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), rotationSecondary, 0.0, 0.0, null, false, false, null, 252, null
      );
      return hitResult.getType() == HitResult.Type.BLOCK ? Rotation.COMPANION.getRotationAlt() : rotationSecondary;
   }

   private List resolveItems(LivingEntity livingEntity2, Vec3 vec, double doubleVal) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      ClientLevel level = MinecraftAccessor.getLevel();
      double y = MobHeadTextureUtil.resolveVecForEntity(livingEntity2).y;
      double value = this.entry.getCloseRangeThreshold() - 1.0;
      Pair[] pairs = new Pair[]{TuplesKt.to(value, 16), TuplesKt.to(this.entry.getCloseRangeThreshold() + this.entry.getTeleportDistance() / 2.0, 16), TuplesKt.to(doubleVal, 24)};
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
         double value3 = (Math.PI * 2) / (double)index3;
         double value4 = (double)Math.abs(livingEntity2.getId() % index3) / (double)index3 * value3;

         for (int i = 0; i < index3; i++) {
            double value5 = value3 * (double)i + value4;
            Vec3 vec2 = this.resolveStandPosition(new Vec3(vec.x + value2 * Math.cos(value5), y, vec.z + value2 * Math.sin(value5)));
            if (vec2 != null) {
               Vec3 vec3 = vec2;
               if (!this.isPositionBlacklisted(vec3) && !this.oOn.hasPosition(vec3)) {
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
                        if (spatialRegion.containsPoint(vec3)) {
                           flag = true;
                           break;
                        }
                     }
                  }

                  if (!flag) {
                     AABB bounds = player.getBoundingBox().move(vec3.subtract(player.position())).inflate(0.03, 0.0, 0.03);
                     if (level.noCollision(player, bounds) && !level.containsAnyLiquid(bounds) && (index2 <= 0 || this.witherImpactTargeter.computeDistance(vec3, livingEntity2, vec))) {
                        list2.add(new MeleeBandEvaluator.PrimaryPositionEntry(index2 * 100 + i, vec3, value2, false));
                     }
                  }
               }
            }
         }
      }

      return CollectionsKt.build(listBuilder);
   }

   public static final boolean canHandleLivingEntity(LivingEntity livingEntity2, Entity entity) {
      return entity == livingEntity2;
   }

   @Override
   public void beginEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      Vec3 vec = null;
      Vec3 vec2 = null;
      EntityFollowGoal entityFollowGoal = null;
      this.updateWitherImpactSecondary();
      if (this.secondaryEntry == WitherImpactController.TravelKind.REGEN) {
         this.gbErSb
            .beginEngagement(
               combatTarget,
               FireVeilController.CombatSettings.copyWithDefaults(
                  combatSettings, null, false, false, false, false, false, false, null, null, null, null, null, null, null, null, null, null, 131069, null
               )
            );
      } else {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         LivingEntity targetEntity = combatTarget.getTargetEntity();
         if (this.livingEntity != null && this.livingEntity != targetEntity) {
            this.updateWitherImpactAlt();
         }

         this.livingEntity = targetEntity;
         int tickCount = player.tickCount;
         if ((long)tickCount - this.secondaryTimestamp > 2L) {
            this.updateWitherImpact();
         }

         MobMotionTracker mobMotionTracker;
         label246: {
            this.secondaryTimestamp = (long)tickCount;
            this.items = combatSettings.getBlacklistedAreas();
            if (this.extraEntry != null) {
               MobMotionTracker extraEntry2 = this.extraEntry;
               mobMotionTracker = extraEntry2.getEntity() == targetEntity ? extraEntry2 : null;
               if (mobMotionTracker != null) {
                  break label246;
               }
            }

            MobMotionTracker mobMotionTracker2 = new MobMotionTracker(targetEntity);
            this.extraEntry = mobMotionTracker2;
            mobMotionTracker = mobMotionTracker2;
         }

         MobMotionTracker mobMotionTracker3;
         boolean flag;
         label240: {
            mobMotionTracker3 = mobMotionTracker;
            mobMotionTracker3.update(tickCount, player.position());
            flag = this.shouldPosition();
            if (this.position != null) {
               Vec3 position2 = this.position;
               vec = flag ? position2 : null;
               if ((flag ? position2 : null) != null) {
                  break label240;
               }
            }

            vec = MobHeadTextureUtil.resolveVecForPlayer(player);
         }

         Vec3 vec3 = vec;
         this.fallbackPosition = vec3;
         Vec3 vec4 = vec3.add(0.0, 1.62, 0.0);
         Vec3 vec5 = mobMotionTracker3.getBehaviorState() == MobMotionTracker.MotionState.TELEPORTED
            ? mobMotionTracker3.getPosition()
            : mobMotionTracker3.predictPosition((double)RotationTimingCalculator.INSTANCE.getFactor());
         this.extraPosition = vec5;
         double distance = vec3.distanceTo(vec5);
         WitherImpactTargeter.SecondaryPositionState secondaryPositionState = this.witherImpactTargeter
            .computeSecondaryEntry(new WitherImpactTargeter.PositionState(mobMotionTracker3, vec3, vec5, combatSettings.isNoWalking(), this.resolveCount(combatSettings, flag), this.resolveEntry(targetEntity, vec5, combatSettings)));
         this.auxEntry = secondaryPositionState;
         if (combatSettings.isNoWalking()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
            this.extraEnabled = false;
            this.secondaryEntry = null;
            this.pendingEntry = null;
            this.altPosition = null;
            if (secondaryPositionState != null) {
               this.updateEntry(secondaryPositionState, combatSettings);
            } else {
               FireVeilController.invokeWithDefaults(
                  FireVeilController.INSTANCE, this.resolveEntry(targetEntity), FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null), false, 4, null
               );
            }
         } else {
            boolean matched = (secondaryPositionState != null ? secondaryPositionState.getEntry() : null) == WitherImpactTargeter.ImpactKind.IMPACT;
            this.altCount = matched ? 0 : this.altCount + 1;
            boolean matched2 = this.secondaryEntry == WitherImpactController.TravelKind.CAST
               && secondaryPositionState == null
               && this.altCount < this.fallbackCount
               && distance <= this.entry.getCloseRangeThreshold() + this.entry.getTeleportDistance() + 1.0;
            if (!matched && !matched2) {
               if (this.secondaryEntry != WitherImpactController.TravelKind.TRAVEL) {
                  this.updateSecondaryEntry(WitherImpactController.TravelKind.TRAVEL, secondaryPositionState != null ? "hop" : "no cast", distance);
               }

               boolean matched3;
               label210: {
                  this.updateExtraEnabled();
                  matched3 = secondaryPositionState != null;
                  this.updateAltEntry(matched3 ? WitherImpactController.TravelKind.HOP : WitherImpactController.TravelKind.TRAVEL, distance);
                  if (this.deferredEntry != null) {
                     this.extraCount += -1;
                     if (this.extraCount > 0) {
                        break label210;
                     }
                  }

                  this.extraCount = 4;
                  this.updateLivingEntity(targetEntity, mobMotionTracker3, vec5);
               }

               MeleeBandEvaluator.PositionEntry deferredEntry2 = this.deferredEntry;
               boolean matched4 = this.canHandleLivingEntity(targetEntity, vec4, vec4.distanceTo(targetEntity.getEyePosition()) + 1.0);
               PathfindingEngine.Settings pathfindingSettings = combatSettings.getPathfindingSettings();
               WalkSettings walkSettings = WalkSettings.copyWithDefaults(
                  combatSettings.getPathfindingSettings().getWalk(), null, false, null, false, false, matched4 || matched3, null, null, false, 0.0, null, 2015, null
               );
               double value = deferredEntry2 != null ? 0.75 : 1.5;
               Runnable task = () -> WitherImpactController.updateEntry(deferredEntry2, this, combatSettings);
               PathfindingEngine.Settings settings = PathfindingEngine.Settings.copyWithDefaults(
                  pathfindingSettings,
                  task,
                  ((kotlin.jvm.functions.Function1) str -> WitherImpactController.resolvePendingEntry(deferredEntry2, this, combatSettings, (java.lang.String) str)),
                  null,
                  value,
                  null,
                  null,
                  0.0,
                  false,
                  0L,
                  walkSettings,
                  null,
                  null,
                  null,
                  null,
                  null,
                  null,
                  false,
                  130548,
                  null
               );
               if (deferredEntry2 != null) {
                  label197: {
                     this.pendingEntry = null;
                     if (this.altPosition != null) {
                        Vec3 altPosition2 = this.altPosition;
                        vec2 = altPosition2.distanceTo(deferredEntry2.getPosition()) <= 0.75 ? altPosition2 : null;
                        if (vec2 != null) {
                           break label197;
                        }
                     }

                     Vec3 position3 = deferredEntry2.getPosition();
                     this.altPosition = position3;
                     vec2 = position3;
                  }

                  Vec3 vec6 = vec2;
                  PathfindingEngine.handlePathfindingEngine(PathfindingEngine.INSTANCE, new VecPathTarget(vec6), null, settings, 2, null);
               } else {
                  label191: {
                     this.altPosition = null;
                     if (this.pendingEntry != null) {
                        EntityFollowGoal pendingEntry2 = this.pendingEntry;
                        entityFollowGoal = Objects.equals(pendingEntry2.getEntity(), targetEntity) ? pendingEntry2 : null;
                        if (entityFollowGoal != null) {
                           break label191;
                        }
                     }

                     EntityFollowGoal entityFollowGoal2 = this.createEntityFollowGoal(targetEntity, ((kotlin.jvm.functions.Function1) livingEntity -> WitherImpactController.resolvePosition((LivingEntity) livingEntity)));
                     this.pendingEntry = entityFollowGoal2;
                     entityFollowGoal = entityFollowGoal2;
                  }

                  EntityFollowGoal entityFollowGoal3 = entityFollowGoal;
                  PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, entityFollowGoal3, null, settings, null, 10, null);
               }

               if (secondaryPositionState != null) {
                  FireVeilController.invokeWithDefaults(
                     FireVeilController.INSTANCE, new ViewAim(secondaryPositionState.getRotation(), 3.5F, 5.0F, this.secondaryHandler), combatSettings.resolveRotationSettings(0.5), false, 4, null
                  );
               } else if (matched4) {
                  FireVeilController.invokeWithDefaults(
                     FireVeilController.INSTANCE, this.resolveEntry(targetEntity), FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null), false, 4, null
                  );
               }
            } else {
               if (this.secondaryEntry != WitherImpactController.TravelKind.CAST) {
                  String text2;
                  label220: {
                     if (secondaryPositionState != null) {
                        text2 = secondaryPositionState.getText();
                        if (text2 != null) {
                           break label220;
                        }
                     }

                     text2 = "waiting";
                  }

                  this.updateSecondaryEntry(WitherImpactController.TravelKind.CAST, text2, distance);
               }

               if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               }

               this.pendingEntry = null;
               this.altPosition = null;
               this.deferredEntry = null;
               this.updateExtraEnabled(new WalkPathExecutor.Controls(combatSettings.isForceSneaking()));
               if (secondaryPositionState != null) {
                  this.updateEntry(secondaryPositionState, combatSettings);
               } else {
                  FireVeilController.invokeWithDefaults(
                     FireVeilController.INSTANCE, this.resolveEntry(targetEntity), FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null), false, 4, null
                  );
               }
            }
         }
      }
   }

   private String resolveTeleportArea(Vec3 vec, Vec3 vec2) {
      if (NoTeleportZoneRegistry.INSTANCE.canPosition(vec2)) {
         return "no teleport area";
      } else {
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
               if (spatialRegion.containsPoint(vec2) && !spatialRegion.containsPoint(vec)) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return "area";
         } else {
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level == null) {
               return "no world";
            } else {
               ClientLevel level2 = level;
               AABB bounds = AABB.ofSize(vec2.add(0.0, 0.9, 0.0), 0.6, 1.8, 0.6);
               if (JumpTrajectorySimulator.INSTANCE.isWorldLevel(level2, bounds) && !JumpTrajectorySimulator.INSTANCE.isWorldLevel(level2, bounds.move(vec.subtract(vec2)))) {
                  return "hazard";
               } else {
                  return JumpTrajectorySimulator.INSTANCE.isWorldLevelPrimary(level2, AABB.ofSize(vec2.add(0.0, 0.9, 0.0), 0.1, 1.8, 0.1)) ? "void" : null;
               }
            }
         }
      }
   }

   @Override
   public boolean tickEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      if (this.secondaryEntry == WitherImpactController.TravelKind.REGEN) {
         return this.gbErSb.tickEngagement(combatTarget, combatSettings);
      } else {
         WitherImpactTargeter.SecondaryPositionState auxEntry2 = this.auxEntry;
         if (auxEntry2 == null) {
            this.fallbackEntry.reset();
            return false;
         } else if (auxEntry2.getEntry() == WitherImpactTargeter.ImpactKind.HOP) {
            this.fallbackEntry.reset();
            return this.shouldImpactReady();
         } else if (ActionBarStatsParser.INSTANCE.getFallbackCount() >= 0 && ActionBarStatsParser.INSTANCE.getFallbackCount() < this.entry.getManaCost()) {
            return false;
         } else if (!HotbarSlotStack.INSTANCE.isState()) {
            this.fallbackEntry.chargeAccumulator();
            return false;
         } else {
            Vec3 vec = MobHeadTextureUtil.resolveVecForPlayer(MinecraftAccessor.getPlayer());
            Rotation rotation = this.resolveRotation();
            if (!this.witherImpactTargeter.shouldSecondaryEntry(rotation, WitherImpactTargeter.ImpactKind.IMPACT, vec)) {
               this.fallbackEntry.chargeAccumulator();
               return false;
            } else {
               Vec3 vec2 = this.witherImpactTargeter.resolveSecondaryEntry(rotation, WitherImpactTargeter.ImpactKind.IMPACT, vec);
               if (this.shouldPosition() || FireVeilController.INSTANCE.isActive()) {
                  this.fallbackEntry.chargeAccumulator();
                  return false;
               } else if (!this.fallbackEntry.tickRightClick()) {
                  return false;
               } else {
                  if (vec2.distanceTo(vec) > 1.5) {
                     this.updatePosition(vec2, false);
                  }

                  if (combatSettings.isOneTap()) {
                     FireVeilController.INSTANCE.setCount(combatSettings);
                     Runnable onKillCallback = combatSettings.getOnKillCallback();
                     if (onKillCallback != null) {
                        onKillCallback.run();
                     }

                     FireVeilController.INSTANCE.stopTask();
                     return true;
                  } else {
                     FireVeilController.INSTANCE.setCount(combatSettings);
                     return true;
                  }
               }
            }
         }
      }
   }

   private void updateAltEnabled() {
      if (this.altEnabled) {
         int secondaryCount2 = this.secondaryCount;
         if ((0 <= secondaryCount2) && (secondaryCount2 < 9)) {
            HotbarSlotStack.INSTANCE.processCount(this.secondaryCount, "combat-witherimpact-hop");
         }
      }

      this.altEnabled = false;
   }

   private void updateAltEntry(WitherImpactController.TravelKind travelKind, double doubleVal) {
      if (travelKind != this.altEntry) {
         Object altEntry2 = this.altEntry;
         if (this.altEntry == null) {
            altEntry2 = "none";
         }

         double value = NebulaRuntime.computeDistance(doubleVal, 1);
         Object obj = altEntry2;
         NebulaChatLogger.logText("Wither Impact", "Phase " + obj + " -> " + travelKind + " (d=" + value + ")");
         this.altEntry = travelKind;
      }
   }

   private void updateExtraEnabled(WalkPathExecutor.Controls controls) {
      controls.processTarget();
      this.extraEnabled = true;
   }

   public static final Unit resolvePendingEntry(MeleeBandEvaluator.PositionEntry positionEntry, WitherImpactController witherImpactController, FireVeilController.CombatSettings combatSettings, String str) {
      if (positionEntry != null) {
         witherImpactController.updateWitherImpact(positionEntry);
      } else {
         witherImpactController.pendingEntry = null;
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

   private void updateWitherImpactSecondary() {
      int fallbackCount2 = ActionBarStatsParser.INSTANCE.getFallbackCount();
      if (fallbackCount2 >= 0) {
         int idx = Math.max(
            (int)(this.entry.getRegenManaPercent() * (double)(ActionBarStatsParser.INSTANCE.getExtendedCount() + ActionBarStatsParser.INSTANCE.getResolvedCount())), this.entry.getRegenManaMinimum()
         );
         if (this.secondaryEntry != WitherImpactController.TravelKind.REGEN) {
            if (fallbackCount2 >= this.entry.getManaCost()) {
               return;
            }

            this.updateExtraEnabled();
            this.updateAltEnabled();
            this.witherImpactTargeter.updateSecondaryEntry();
            this.auxEntry = null;
            this.pendingEntry = null;
            this.deferredEntry = null;
            this.altPosition = null;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            int count2 = this.count;
            if (((0 <= count2) && (count2 < 9)) && !this.enabled) {
               HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, this.count, "combat-witherimpact-outofmana", null, 4, null);
               this.enabled = true;
            }

            this.updateSecondaryEntry(WitherImpactController.TravelKind.REGEN, "mana " + fallbackCount2, null);
         } else if (fallbackCount2 >= idx) {
            if (this.enabled) {
               int count3 = this.count;
               if ((0 <= count3) && (count3 < 9)) {
                  HotbarSlotStack.INSTANCE.processCount(this.count, "combat-witherimpact-outofmana");
               }
            }

            this.enabled = false;
            this.gbErSb.resetStrategy();
            this.secondaryEntry = null;
         }
      }
   }

   public static final Vec3 resolvePosition(LivingEntity livingEntity2) {
      return MobHeadTextureUtil.resolveVecForEntity(livingEntity2);
   }

   public WitherImpactController(WitherImpactController.WitherImpactWeaponSettings entry2, int count2) {
      this.entry = entry2;
      this.count = count2;
      this.fallbackEntry = new InputController.CpsClicker(this.entry.getCps().getFirst(), this.entry.getCps().getLast());
      this.cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
      this.text = "";
      this.secondaryCount = -1;
      this.items = CollectionsKt.emptyList();
      this.witherImpactTargeter = new WitherImpactTargeter(this.entry, ((kotlin.jvm.functions.Function2) (vec, vec2) -> WitherImpactController.resolveText(this, (Vec3) vec, (Vec3) vec2)));
      this.extendedEntry = new JitterRandomizer();
      this.oOn = new MeleeBandEvaluator();
      this.secondaryTimestamp = -4611686018427387904L;
      this.fallbackCount = this.extendedEntry.nextIntInRange(intRange);
      this.handler = ((kotlin.jvm.functions.Function1) rotation -> WitherImpactController.shouldFallbackPosition(this, (Rotation) rotation));
      this.secondaryHandler = ((kotlin.jvm.functions.Function1) rotation -> WitherImpactController.shouldFallbackPositionSecondary(this, (Rotation) rotation));
      this.gbErSb = new MeleeCombatStrategy(new MeleeCombatStrategy.MeleeWeaponSettings(this.entry.getMeleeRange()));
   }

   public WitherImpactController() {
      this(null, 0, 3, null);
   }

   public WitherImpactController(WitherImpactController.WitherImpactWeaponSettings witherImpactWeaponSettings, int idx, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 1) != 0) {
         witherImpactWeaponSettings = new WitherImpactController.WitherImpactWeaponSettings(0.0, 0.0, 0.0, 0, 0.0, 0, null, 0.0, 0.0, 511, null);
      }

      if ((index & 2) != 0) {
         idx = -1;
      }

      this(witherImpactWeaponSettings, idx);
   }

   private boolean canHandleLivingEntity(LivingEntity livingEntity2, Vec3 vec, double doubleVal) {
      HitResult hitResult = RaycastUtil.raycastCombinedDefault(
         RaycastUtil.INSTANCE, vec, livingEntity2.getEyePosition(), doubleVal, doubleVal, ((java.util.function.Predicate) entity -> WitherImpactController.canHandleLivingEntity(livingEntity2, (Entity) entity)), true, false, null, 192, null
      );
      return hitResult instanceof EntityHitResult && ((EntityHitResult)hitResult).getEntity() == livingEntity2;
   }

   private Integer resolveCount(FireVeilController.CombatSettings combatSettings, boolean flag) {
      Object obj = null;
      boolean matched = false;
      if (combatSettings.isUseAotvAbility() && !combatSettings.isNoWalking() && !combatSettings.isForceSneaking() && !flag) {
         String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
         if (intVal == null) {
            return null;
         } else {
            int idx;
            ItemStack stack;
            label47: {
               idx = intVal;
               stack = MinecraftAccessor.getPlayer().getInventory().getItem(idx);
               obj = ActionBarStatsParser.INSTANCE.getFallbackCount();
               if (((Number)(obj)).intValue() >= 0) {
                  Integer intVal2 = SkyBlockItemUtils.resolveCount(stack, true);
                  if (((Number)(obj)).intValue() < (intVal2 != null ? intVal2 : 50) + this.entry.getManaCost()) {
                     matched = true;
                     break label47;
                  }
               }

               matched = false;
            }

            boolean matched2 = matched;
            if (matched2 && !this.fallbackEnabled) {
               NebulaChatLogger.logText("Wither Impact", "No hop: mana " + obj + " doesn't pay for it and the cast after it");
            }

            this.fallbackEnabled = matched2;
            if (matched2) {
               return null;
            } else {
               this.secondaryCount = idx;
               return SkyBlockItemUtils.findCount(stack);
            }
         }
      } else {
         return null;
      }
   }

   @Override
   public void resetStrategy() {
      this.updateWitherImpactAlt();
      this.livingEntity = null;
      this.secondaryEntry = null;
      this.altEntry = null;
      this.items = CollectionsKt.emptyList();
      this.fallbackEntry.reset();
      this.gbErSb.resetStrategy();
      if (this.enabled) {
         int count2 = this.count;
         if ((0 <= count2) && (count2 < 9)) {
            HotbarSlotStack.INSTANCE.processCount(this.count, "combat-witherimpact-outofmana");
         }
      }

      this.enabled = false;
   }

   public static final String resolveText(WitherImpactController witherImpactController, Vec3 vec, Vec3 vec2) {
      return witherImpactController.resolveTeleportArea(vec, vec2);
   }

   private List resolveEntry(LivingEntity livingEntity2, Vec3 vec, FireVeilController.CombatSettings combatSettings) {
      List list;
      label60: {
         double value = this.entry.getExplosionRadius() + this.entry.getTeleportDistance() + 2.0;
         Function0 alsoFought = combatSettings.getAlsoFought();
         if (alsoFought != null) {
            list = (List)alsoFought.invoke();
            if (list != null) {
               Iterable iterable = list;
               Collection list2 = new ArrayList();

               for (Object item : iterable) {
                  LivingEntity livingEntity3 = (LivingEntity)item;
                  if (livingEntity3.position().distanceToSqr(vec) <= value * value) {
                     list2.add(item);
                  }
               }

               list = (List)list2;
               break label60;
            }
         }

         list = MinecraftAccessor.getLevel()
            .getEntitiesOfClass(livingEntity2.getClass(), AABB.ofSize(vec, value * (double)2, value * (double)2, value * (double)2));
      }

      List list3 = list;
      Iterable iterable2 = list3;
      Collection list4 = new ArrayList();

      for (Object item2 : iterable2) {
         LivingEntity livingEntity4 = (LivingEntity)item2;
         if (livingEntity4 != livingEntity2 && !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity4) && livingEntity4.isAlive()) {
            list4.add(item2);
         }
      }

      iterable2 = (List)list4;
      return CollectionsKt.sortedWith(iterable2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         LivingEntity cmpLivingEntity2 = (LivingEntity)_cmpA1;
         Comparable cmpComparable = cmpLivingEntity2.position().distanceToSqr((vec));
         cmpLivingEntity2 = (LivingEntity)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpLivingEntity2.position().distanceToSqr((vec)));
      }));
   }

   public static final void updateEntry(MeleeBandEvaluator.PositionEntry positionEntry, WitherImpactController witherImpactController, FireVeilController.CombatSettings combatSettings) {
      if (positionEntry != null) {
         witherImpactController.updateWitherImpact(positionEntry);
      } else {
         Runnable callback = combatSettings.getPathfindingSettings().getCallback();
         if (callback != null) {
            callback.run();
         }
      }
   }

   private void updateSecondaryEntry(WitherImpactController.TravelKind secondaryEntry2, String str, Double doubleVal) {
      this.secondaryEntry = secondaryEntry2;
      this.fallbackCount = this.extendedEntry.nextIntInRange(intRange);
      String text2 = "Wither Impact";
      Object altEntry2 = this.altEntry;
      if (this.altEntry == null) {
         altEntry2 = "none";
      }

      WitherImpactController.TravelKind travelKind;
      String text3;
      label17: {
         travelKind = secondaryEntry2;
         if (doubleVal != null) {
            double value = doubleVal.doubleValue();
            Object obj = altEntry2;
            String text4 = "Wither Impact";
            String text5 = "d=" + NebulaRuntime.computeDistance(value, 1) + ", ";
            text2 = text4;
            altEntry2 = obj;
            travelKind = secondaryEntry2;
            text3 = text5;
            if (text5 != null) {
               break label17;
            }
         }

         text3 = "";
      }

      String text6 = text3;
      WitherImpactController.TravelKind travelKind2 = travelKind;
      Object item = altEntry2;
      NebulaChatLogger.logText(text2, "Phase " + item + " -> " + travelKind2 + " (" + text6 + str + ")");
      this.altEntry = secondaryEntry2;
   }

   public static final void setActive(boolean flag) {
      active = flag;
   }

   private void updateLivingEntity(LivingEntity livingEntity2, MobMotionTracker mobMotionTracker, Vec3 vec) {
      double value = 0.0;
      Vec3 vec2 = mobMotionTracker.getBehaviorState() == MobMotionTracker.MotionState.TELEPORTED ? vec : mobMotionTracker.predictPosition(6.0);
      double value2 = this.entry.getCloseRangeThreshold() + this.entry.getTeleportDistance() - 1.5;
      MeleeBandEvaluator.PositionEntry positionEntry = this.oOn
         .resolveItems(
            this.resolveItems(livingEntity2, vec2, value2),
            this.deferredEntry,
            MobHeadTextureUtil.resolveVecForEntity(MinecraftAccessor.getPlayer()),
            vec2,
            value2,
            0.0,
            this.extendedEntry.getSessionSeed(),
            CollectionsKt.emptyList()
         );
      if (!Objects.equals(positionEntry != null ? positionEntry.getCount() : null, this.deferredEntry != null ? this.deferredEntry.getCount() : null)) {
         String str = "Wither Impact";
         String text2;
         if (positionEntry == null) {
            text2 = "No spot to cast from, walking to the target";
         } else {
            double value3;
            String text3;
            label40: {
               value = NebulaRuntime.computeDistance(positionEntry.getDistance(), 1);
               value3 = NebulaRuntime.computeDistance(positionEntry.getPrimaryDistance(), 1);
               if (this.deferredEntry != null) {
                  MeleeBandEvaluator.PositionEntry deferredEntry2 = this.deferredEntry;
                  double value4 = value3;
                  double value5 = value;
                  String text4 = "Wither Impact";
                  String text5 = " (was ring " + NebulaRuntime.computeDistance(deferredEntry2.getDistance(), 1) + ")";
                  str = text4;
                  value = value5;
                  value3 = value4;
                  text3 = text5;
                  if (text5 != null) {
                     break label40;
                  }
               }

               text3 = "";
            }

            String text6 = text3;
            double value6 = value3;
            double value7 = value;
            text2 = "Spot ring " + value7 + " score " + value6 + text6;
         }

         NebulaChatLogger.logText(str, text2);
      }

      this.deferredEntry = positionEntry;
   }

   private void updateExtraEnabled() {
      if (this.extraEnabled) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         this.extraEnabled = false;
      }
   }

   private void updateWitherImpactAlt() {
      this.clearPositionBlacklist();
      this.witherImpactTargeter.updateSecondaryEntry();
      this.oOn.resetState();
      this.extendedEntry.reseed();
      this.extraEntry = null;
      this.auxEntry = null;
      this.fallbackPosition = null;
      this.extraPosition = null;
      this.pendingEntry = null;
      this.deferredEntry = null;
      this.extraCount = 0;
      this.altPosition = null;
      this.altCount = 0;
      this.fallbackCount = this.extendedEntry.nextIntInRange(intRange);
      this.fallbackEnabled = false;
      this.updateAltEnabled();
      if (this.secondaryEntry != WitherImpactController.TravelKind.REGEN) {
         this.secondaryEntry = null;
         this.altEntry = null;
      }

      this.updateExtraEnabled();
   }

   public static final Unit resolveAltEnabled(WitherImpactController witherImpactController, int idx) {
      witherImpactController.altEnabled = false;
      Vec3 vec = MobHeadTextureUtil.resolveVecForPlayer(MinecraftAccessor.getPlayer());
      Rotation rotation = witherImpactController.resolveRotation();
      if (!MinecraftAccessor.getPlayer().isShiftKeyDown() && witherImpactController.witherImpactTargeter.shouldSecondaryEntry(rotation, WitherImpactTargeter.ImpactKind.HOP, vec)) {
         InputController.INSTANCE.rightClick();
         witherImpactController.updatePosition(witherImpactController.witherImpactTargeter.resolveSecondaryEntry(rotation, WitherImpactTargeter.ImpactKind.HOP, vec), true);
      }

      HotbarSlotStack.INSTANCE.processCount(idx, "combat-witherimpact-hop");
      return Unit.INSTANCE;
   }

   private void updatePosition(Vec3 position2, boolean secondaryEnabled2) {
      this.position = position2;
      this.secondaryPosition = MobHeadTextureUtil.resolveVecForPlayer(MinecraftAccessor.getPlayer());
      this.text = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getSelectedItem())
         + " in slot "
         + MinecraftAccessor.getPlayer().getInventory().getSelectedSlot()
         + ", mana "
         + ActionBarStatsParser.INSTANCE.getFallbackCount();
      this.secondaryEnabled = secondaryEnabled2;
      double value = RotationTimingCalculator.INSTANCE.getDistance() + 300.0;
      this.timestamp = System.currentTimeMillis() + (long)value;
      this.cooldownTimer.setBaseDuration(DurationKt.toDuration(value, DurationUnit.MILLISECONDS));
      this.cooldownTimer.reset();
   }

   private boolean shouldImpactReady() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      int secondaryCount2 = this.secondaryCount;
      if (!this.altEnabled
         && ((0 <= secondaryCount2) && (secondaryCount2 < 9))
         && !player.isShiftKeyDown()
         && HotbarSlotStack.INSTANCE.isState()
         && !this.shouldPosition()
         && !FireVeilController.INSTANCE.isActive()) {
         if (!this.witherImpactTargeter.shouldSecondaryEntry(this.resolveRotation(), WitherImpactTargeter.ImpactKind.HOP, MobHeadTextureUtil.resolveVecForPlayer(player))) {
            return false;
         } else {
            this.altEnabled = true;
            HotbarSlotStack.INSTANCE.processCount(secondaryCount2, "combat-witherimpact-hop", ((kotlin.jvm.functions.Function0) () -> WitherImpactController.resolveAltEnabled(this, secondaryCount2)));
            return true;
         }
      } else {
         return false;
      }
   }

   public static final class Companion {
      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }

      public final void setEnabled(boolean flag) {
         WitherImpactController.setActive(flag);
      }

      public final boolean isCompanionReady() {
         return WitherImpactController.isActive();
      }
   }

   public static final class WitherImpactWeaponSettings {
      public final double explosionRadius;
      public final double teleportDistance;
      public final double closeRangeThreshold;
      public final int manaCost;
      public final double regenManaPercent;
      public final int regenManaMinimum;
      public final IntRange cps;
      public final double downPitch;
      public final double meleeRange;

      public final int getRegenManaMinimum() {
         return this.regenManaMinimum;
      }

      public final IntRange getCps() {
         return this.cps;
      }

      public final double getTeleportDistance() {
         return this.teleportDistance;
      }

      public final double getDownPitch() {
         return this.downPitch;
      }

      public final double getRegenManaPercent() {
         return this.regenManaPercent;
      }

      public WitherImpactWeaponSettings(double explosionRadius2, double teleportDistance2, double closeRangeThreshold2, int manaCost2, double regenManaPercent2, int regenManaMinimum2, IntRange cps2, double downPitch2, double meleeRange2) {
         this.explosionRadius = explosionRadius2;
         this.teleportDistance = teleportDistance2;
         this.closeRangeThreshold = closeRangeThreshold2;
         this.manaCost = manaCost2;
         this.regenManaPercent = regenManaPercent2;
         this.regenManaMinimum = regenManaMinimum2;
         this.cps = cps2;
         this.downPitch = downPitch2;
         this.meleeRange = meleeRange2;
      }

      public WitherImpactWeaponSettings() {
         this(0.0, 0.0, 0.0, 0, 0.0, 0, null, 0.0, 0.0, 511, null);
      }

      public WitherImpactWeaponSettings(
         double doubleVal,
         double doubleVal2,
         double doubleVal3,
         int idx,
         double doubleVal4,
         int index,
         IntRange intRange2,
         double doubleVal5,
         double doubleVal6,
         int offset,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((offset & 1) != 0) {
            doubleVal = 6.0;
         }

         if ((offset & 2) != 0) {
            doubleVal2 = 10.0;
         }

         if ((offset & 4) != 0) {
            doubleVal3 = 5.0;
         }

         if ((offset & 8) != 0) {
            idx = 300;
         }

         if ((offset & 16) != 0) {
            doubleVal4 = 0.3;
         }

         if ((offset & 32) != 0) {
            index = 600;
         }

         if ((offset & 64) != 0) {
            intRange2 = new IntRange(6, 9);
         }

         if ((offset & 128) != 0) {
            doubleVal5 = 85.0;
         }

         if ((offset & 256) != 0) {
            doubleVal6 = 3.0;
         }

         this(doubleVal, doubleVal2, doubleVal3, idx, doubleVal4, index, intRange2, doubleVal5, doubleVal6);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WitherImpactController.WitherImpactWeaponSettings)) {
            return false;
         } else {
            WitherImpactController.WitherImpactWeaponSettings witherImpactWeaponSettings = (WitherImpactController.WitherImpactWeaponSettings)other;
            if (Double.compare(this.explosionRadius, witherImpactWeaponSettings.explosionRadius) != 0) {
               return false;
            } else if (Double.compare(this.teleportDistance, witherImpactWeaponSettings.teleportDistance) != 0) {
               return false;
            } else if (Double.compare(this.closeRangeThreshold, witherImpactWeaponSettings.closeRangeThreshold) != 0) {
               return false;
            } else if (this.manaCost != witherImpactWeaponSettings.manaCost) {
               return false;
            } else if (Double.compare(this.regenManaPercent, witherImpactWeaponSettings.regenManaPercent) != 0) {
               return false;
            } else if (this.regenManaMinimum != witherImpactWeaponSettings.regenManaMinimum) {
               return false;
            } else if (!Objects.equals(this.cps, witherImpactWeaponSettings.cps)) {
               return false;
            } else {
               return !(Double.compare(this.downPitch, witherImpactWeaponSettings.downPitch) != 0) && (Double.compare(this.meleeRange, witherImpactWeaponSettings.meleeRange) == 0);
            }
         }
      }

      @Override
      public String toString() {
         double meleeRange2 = this.meleeRange;
         double downPitch2 = this.downPitch;
         IntRange cps2 = this.cps;
         int regenManaMinimum2 = this.regenManaMinimum;
         double regenManaPercent2 = this.regenManaPercent;
         int manaCost2 = this.manaCost;
         double closeRangeThreshold2 = this.closeRangeThreshold;
         double teleportDistance2 = this.teleportDistance;
         double explosionRadius2 = this.explosionRadius;
         return "WitherImpactWeaponSettings(explosionRadius="
            + explosionRadius2
            + ", teleportDistance="
            + teleportDistance2
            + ", closeRangeThreshold="
            + closeRangeThreshold2
            + ", manaCost="
            + manaCost2
            + ", regenManaPercent="
            + regenManaPercent2
            + ", regenManaMinimum="
            + regenManaMinimum2
            + ", cps="
            + cps2
            + ", downPitch="
            + downPitch2
            + ", meleeRange="
            + meleeRange2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.explosionRadius);
         idx = idx * 31 + Double.hashCode(this.teleportDistance);
         idx = idx * 31 + Double.hashCode(this.closeRangeThreshold);
         idx = idx * 31 + Integer.hashCode(this.manaCost);
         idx = idx * 31 + Double.hashCode(this.regenManaPercent);
         idx = idx * 31 + Integer.hashCode(this.regenManaMinimum);
         idx = idx * 31 + this.cps.hashCode();
         idx = idx * 31 + Double.hashCode(this.downPitch);
         return idx * 31 + Double.hashCode(this.meleeRange);
      }

      public final int getManaCost() {
         return this.manaCost;
      }

      public final double getExplosionRadius() {
         return this.explosionRadius;
      }

      public final double getMeleeRange() {
         return this.meleeRange;
      }

      public final double getCloseRangeThreshold() {
         return this.closeRangeThreshold;
      }
   }


   public static enum TravelKind {
      TRAVEL,
      CAST,
      HOP,
      REGEN;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public WitherImpactController(int idx) {
      this((WitherImpactController.WitherImpactWeaponSettings) null, idx, 1, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
