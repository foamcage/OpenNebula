package zip.nebula.client.feature.slayer.bloodfiend;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import java.awt.Color;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.rift.vampire.VampireSlayerAutoImpelFeature;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.entity.SkullTextureResolver;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BloodfiendIchorTracker {
   public final LinkedHashMap entriesMap = new LinkedHashMap();
   public BloodfiendIchorTracker.TrackedIchor entry;
   public LivingEntity livingEntity;
   public int count;
   public int secondaryCount;
   public Vec3 position;
   public Vec3 secondaryPosition;
   public Vec3 altPosition;
   public int altCount = -1;
   public boolean enabled;
   public static final int fallbackCount;
   public static final Color color;
   public static final Color secondaryColor;
   public static final long timestamp;
   public static final long secondaryTimestamp;
   public static final long altTimestamp;
   public static final Direction[] directionArray;

   private void updateLivingEntity(LivingEntity livingEntity2, Vec3 vec) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         ClientLevel level2 = level;
         AABB bounds = new AABB(vec, vec).inflate(15.0);

         for (ArmorStand armorStand : level2.getEntitiesOfClass(ArmorStand.class, bounds)) {
            BloodfiendIchorTracker.TrackedIchor trackedIchor = (BloodfiendIchorTracker.TrackedIchor)this.entriesMap.get(armorStand.getId());
            if ((trackedIchor != null ? trackedIchor.getEntity() : null) != armorStand
               && !(armorStand.position().distanceToSqr(vec) > 225.0)
               && SkullTextureResolver.INSTANCE.canHandleEntity(armorStand)
               && this.canHandlePosition(armorStand.position(), livingEntity2)) {
               this.updateEntriesMap(armorStand);
            }
         }
      }
   }

   public static final Unit resolveEntry(BloodfiendIchorTracker bloodfiendIchorTracker, int idx, Vec3 vec, String str) {
      boolean flag;
      label33: {
         if (bloodfiendIchorTracker.entry != null) {
            ArmorStand entity = bloodfiendIchorTracker.entry.getEntity();
            if (entity != null) {
               flag = entity.getId() == idx;
               break label33;
            }
         }

         flag = false;
      }

      if (flag && Objects.equals(bloodfiendIchorTracker.position, vec)) {
         bloodfiendIchorTracker.enabled = false;
         bloodfiendIchorTracker.secondaryPosition = vec;
         bloodfiendIchorTracker.position = null;
         if (bloodfiendIchorTracker.entry != null) {
            BloodfiendIchorTracker.TrackedIchor entry2 = bloodfiendIchorTracker.entry;
            bloodfiendIchorTracker.updateEntry(entry2);
         }

         return Unit.INSTANCE;
      } else {
         return Unit.INSTANCE;
      }
   }

   public final boolean isEntry() {
      return this.entry != null;
   }

   private void updateCount(LivingEntity livingEntity2) {
      this.count += -1;
      if (this.count <= 0 || VampireSlayerAutoImpelFeature.INSTANCE.shouldIchor()) {
         this.updateLivingEntity(livingEntity2, livingEntity2.position());
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            this.updateLivingEntity(livingEntity2, player2.position());
         }

         this.count = 5;
      }
   }

   public final void updateEnabled() {
      if (this.enabled) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      this.enabled = false;
   }

   private void processInnerArray(BloodfiendIchorTracker.AlignmentCandidate[] alignmentCandidates, BloodfiendIchorTracker.AlignmentCandidate alignmentCandidate, int idx, int offset) {

      for (int i = idx; i < offset; i++) {
         boolean flag;
         label72: {
            BloodfiendIchorTracker.AlignmentCandidate alignmentCandidate2 = alignmentCandidates[i];
            if (alignmentCandidate2 != null) {
               Vec3 position2 = alignmentCandidate2.getPosition();
               if (position2 != null) {
                  double distSq = position2.distanceToSqr(alignmentCandidate.getPosition());
                  flag = distSq <= 0.01;
                  break label72;
               }
            }

            flag = false;
         }

         if (flag) {
            return;
         }
      }

      int index = offset;

      for (int j = idx; j < offset; j++) {
         BloodfiendIchorTracker.AlignmentCandidate alignmentCandidate3 = alignmentCandidates[j];
         if (alignmentCandidate3 == null || alignmentCandidate.shouldIdealDistance(alignmentCandidate3)) {
            index = j;
            break;
         }
      }

      if (index != offset) {
         int index2 = offset - 1;
         int index3 = index + 1;
         for (; index2 >= index3; index2--) {
               alignmentCandidates[index2] = alignmentCandidates[index2 - 1];
                        }

         alignmentCandidates[index] = alignmentCandidate;
      }
   }

   private void processBloodfiendIchor() {
      Instant instant = System.INSTANCE.now();

      for (BloodfiendIchorTracker.TrackedIchor trackedIchor : ((Iterable<BloodfiendIchorTracker.TrackedIchor>)(this.entriesMap.values()))) {
         if (!trackedIchor.isDeadlineReported()
            && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, trackedIchor.getFirstObserved()), secondaryTimestamp) >= 0) {
            trackedIchor.setDeadlineReported(true);
            NebulaChatLogger.processTextSecondary(
               "Bloodfiend Slayer",
               "Blood Ichor remained after its " + KotlinStdlib.durationInWholeSeconds(secondaryTimestamp) + "-second deadline."
            );
         }
      }
   }


   private void updateEntry(BloodfiendIchorTracker.TrackedIchor trackedIchor) {
      if (!trackedIchor.isUnreachableReported()) {
         trackedIchor.setUnreachableReported(true);
         double y = trackedIchor.getEntity().getY();
         LocalPlayer player = MinecraftAccessor.getPlayer();
         double value = y - (player != null ? player.getY() : trackedIchor.getEntity().getY());
         if (value < 4.0) {
            NebulaChatLogger.processTextSecondary("Bloodfiend Slayer", "No reachable Blood Ichor alignment position yet, continuing the search.");
         } else {
            String str = "Blood Ichor spawned " + (int)value + " blocks above you in an unreachable spot. The boss may fail.";
            NebulaChatLogger.processTextSecondary("Bloodfiend Slayer", str);
            DesktopNotificationService.INSTANCE.processText("Bloodfiend Slayer", str);
         }
      }
   }

   private boolean canHandleEntry(BloodfiendIchorTracker.TrackedIchor trackedIchor, Instant instant) {
      return !trackedIchor.isDeadlineReported()
         && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, trackedIchor.getFirstObserved()), KotlinStdlib.durationMinus(secondaryTimestamp, altTimestamp))
            > 0;
   }

   private Vec3 resolvePosition(BlockPos pos, double doubleVal, double doubleVal2) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return null;
      } else {
         ClientLevel level2 = level;
         if (!level2.isLoaded(pos)) {
            return null;
         } else {
            BlockState blockState = level2.getBlockState(pos);
            VoxelShape collisionShape = blockState.getCollisionShape(level2, pos);
            if (!collisionShape.isEmpty() && blockState.getFluidState().isEmpty()) {
               Vec3 vec = new Vec3(doubleVal, (double)pos.getY() + collisionShape.max(Axis.Y), doubleVal2);
               return level2.getFluidState(BlockPos.containing(vec)).isEmpty() && PathGeometryHelper.INSTANCE.hasStandingClearance(vec)
                  ? vec
                  : null;
            } else {
               return null;
            }
         }
      }
   }

   private boolean canHandlePosition(Vec3 vec) {
      BlockPos pos = BlockPos.containing(vec.x, vec.y - 0.05, vec.z);
      Vec3 vec2 = this.resolvePosition(pos, vec.x, vec.z);
      if (vec2 == null) {
         return false;
      } else {
         Vec3 vec3 = vec2;
         return vec3.distanceToSqr(vec) <= 0.01 && !this.canHandlePositionSecondary(vec);
      }
   }

   private double resolveAmount(LivingEntity livingEntity2, LivingEntity livingEntity3, Vec3 vec) {
      double value = livingEntity3.getX() - livingEntity2.getX();
      double value2 = livingEntity3.getZ() - livingEntity2.getZ();
      double value3 = vec.x - livingEntity2.getX();
      double value4 = vec.z - livingEntity2.getZ();
      double value5 = 0.5 * Math.sqrt(value3 * value3 + value4 * value4) - Math.abs(value3 * value2 - value4 * value);
      return RangesKt.coerceIn(value5 / (Math.sqrt(value * value + value2 * value2) + 0.5), 0.01, 0.35);
   }

   public final boolean isEntrySecondary() {
      return (this.entry != null) && (this.canHandleEntry(this.entry, System.INSTANCE.now()));
   }


   private boolean canHandlePositionSecondary(Vec3 vec) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return true;
      } else {
         ClientLevel level2 = level;
         BlockPos pos = BlockPos.containing(vec);
         Direction[] directions = directionArray;
         int idx = 0;

         for (int i = directions.length; idx < i; idx++) {
            Direction direction = directions[idx];
            BlockPos pos2 = pos.relative(direction);
            boolean flag = false;

            for (int j = 0; j < 6; j++) {
               BlockPos pos3 = pos2.below(j);
               if (!level2.isLoaded(pos3)) {
                  return true;
               }

               if (!level2.getBlockState(pos3).getCollisionShape(level2, pos3).isEmpty()) {
                  flag = true;
                  break;
               }
            }

            if (!flag) {
               return true;
            }
         }

         return false;
      }
   }

   public final double resolveLivingEntity(Vec3 vec) {
      if (this.livingEntity == null) {
         return Double.POSITIVE_INFINITY;
      } else {
         LivingEntity livingEntity2 = this.livingEntity;
         if (this.entry != null) {
            ArmorStand entity = this.entry.getEntity();
            if (entity != null) {
               ArmorStand armorStand = entity;
               entity = MobHeadTextureUtil.matchesEntityAlt(armorStand) ? armorStand : null;
               if (entity != null) {
                  ArmorStand armorStand2 = entity;
                  LocalPlayer player = MinecraftAccessor.getPlayer();
                  if (player != null) {
                     Vec3 vec2 = player.position();
                     if (vec2 != null) {
                        Vec3 vec3 = vec2;
                        double value = this.resolveAmountSecondary(livingEntity2.position(), armorStand2.position(), vec);
                        if (Math.abs(value) <= Double.MAX_VALUE && !(value > 0.5) && this.canHandleLivingEntity(livingEntity2, armorStand2)) {
                           return vec.distanceToSqr(vec3);
                        }

                        return Double.POSITIVE_INFINITY;
                     }
                  }

                  return Double.POSITIVE_INFINITY;
               }
            }
         }

         return Double.POSITIVE_INFINITY;
      }
   }

   private void processBloodfiendIchorSecondary() {
      Instant instant = System.INSTANCE.now();
      BloodfiendIchorTracker.TrackedIchor trackedIchor = null;

      for (BloodfiendIchorTracker.TrackedIchor trackedIchor2 : ((Iterable<BloodfiendIchorTracker.TrackedIchor>)(this.entriesMap.values()))) {
         boolean flag = (trackedIchor != null) && (this.canHandleEntry(trackedIchor, instant));
         boolean matched = this.canHandleEntry(trackedIchor2, instant);
         boolean matched2 = (trackedIchor == null) || ((
               trackedIchor.isDeadlineReported() != trackedIchor2.isDeadlineReported()
                  ? trackedIchor.isDeadlineReported()
                  : (
                     flag != matched
                        ? matched
                        : (trackedIchor.isUnreachableReported() != trackedIchor2.isUnreachableReported() ? trackedIchor.isUnreachableReported() : trackedIchor2.getFirstObserved().compareTo(trackedIchor.getFirstObserved()) < 0)
                  )
            ));
         if (matched2) {
            trackedIchor = trackedIchor2;
         }
      }

      if (trackedIchor != this.entry) {
         this.updateEnabled();
         this.entry = trackedIchor;
         this.updatePosition();
      }
   }

   public final void processEntry(Render3DEvent render3DEvent) {

      for (BloodfiendIchorTracker.TrackedIchor trackedIchor : ((Iterable<BloodfiendIchorTracker.TrackedIchor>)(this.entriesMap.values()))) {
         ArmorStand entity = trackedIchor.getEntity();
         if (MobHeadTextureUtil.matchesEntityAlt(entity) && entity.isAlive()) {
            Vec3 vec = MobHeadTextureUtil.resolveVecForEntity(entity, render3DEvent.getTickDelta());
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               new AABB(vec.x - 0.5, vec.y + 1.5, vec.z - 0.5, vec.x + 0.5, vec.y + 2.5, vec.z + 0.5),
               color,
               secondaryColor,
               0.0,
               false,
               false,
               8,
               null
            );
            if (trackedIchor == this.entry) {
               WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, vec.add(0.0, 2.0, 0.0), secondaryColor, 0.0, false, 12, null);
            }
         }
      }
   }

   private double resolveAmountAlt(Vec3 vec, Vec3 vec2, Vec3 vec3) {
      double value = vec3.x - vec2.x;
      double value2 = vec3.z - vec2.z;
      return value * value + value2 * value2 > 6.25 ? Double.POSITIVE_INFINITY : this.resolveAmountSecondary(vec, vec2, vec3);
   }

   static {

      fallbackCount = 8;
      color = ColorUtil.withAlpha(Color.MAGENTA, 60);
      secondaryColor = ColorUtil.withAlpha(Color.MAGENTA, 200);
      timestamp = DurationKt.toDuration(25, DurationUnit.MILLISECONDS);
      secondaryTimestamp = DurationKt.toDuration(30, DurationUnit.SECONDS);
      altTimestamp = DurationKt.toDuration(10, DurationUnit.SECONDS);
      Direction[] directions = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
      directionArray = directions;
   }

   private boolean canHandleLivingEntity(LivingEntity livingEntity2, LivingEntity livingEntity3) {
      if (MinecraftAccessor.getLevel() == null) {
         return false;
      } else {
         double value = livingEntity3.getY() + 2.0;
         Vec3 vec = new Vec3(livingEntity2.getX(), value, livingEntity2.getZ());
         Vec3 vec2 = new Vec3(livingEntity3.getX(), value, livingEntity3.getZ());
         return RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, vec2, true, false, false, false, null, 120, null).getType()
            == HitResult.Type.MISS;
      }
   }

   private void processEntriesMap() {
      Iterator it = this.entriesMap.values().iterator();

      while (it.hasNext()) {
         BloodfiendIchorTracker.TrackedIchor trackedIchor = (BloodfiendIchorTracker.TrackedIchor)it.next();
         ArmorStand entity = trackedIchor.getEntity();
         if (!SkullTextureResolver.INSTANCE.canHandleEntity(entity)) {
            it.remove();
         }
      }
   }

   public static Vec3 applyWithDefaults(BloodfiendIchorTracker bloodfiendIchorTracker, BlockPos pos, double doubleVal, double doubleVal2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         doubleVal = (double)pos.getX() + 0.5;
      }

      if ((idx & 4) != 0) {
         doubleVal2 = (double)pos.getZ() + 0.5;
      }

      return bloodfiendIchorTracker.resolvePosition(pos, doubleVal, doubleVal2);
   }

   public static void invokeWithDefaults(
      BloodfiendIchorTracker bloodfiendIchorTracker, BloodfiendIchorTracker.AlignmentCandidate[] alignmentCandidates, BloodfiendIchorTracker.AlignmentCandidate alignmentCandidate, int idx, int index, int offset, Object obj
   ) {
      if ((offset & 4) != 0) {
         idx = 0;
      }

      if ((offset & 8) != 0) {
         index = alignmentCandidates.length;
      }

      bloodfiendIchorTracker.processInnerArray(alignmentCandidates, alignmentCandidate, idx, index);
   }

   public final Vec3 getEntry() {
      if (this.entry != null) {
         ArmorStand entity = this.entry.getEntity();
         if (entity != null) {
            ArmorStand armorStand = entity;
            entity = MobHeadTextureUtil.matchesEntityAlt(armorStand) ? armorStand : null;
            if (entity != null) {
               return entity.position();
            }
         }
      }

      return null;
   }

   private boolean shouldAltCount(LivingEntity livingEntity2, BloodfiendIchorTracker.TrackedIchor trackedIchor) {
      boolean flag;
      boolean matched;
      label173: {
         flag = this.altCount != trackedIchor.getEntity().getId();
         if (!flag) {
            this.secondaryCount += -1;
            if (this.secondaryCount > 0) {
               matched = false;
               break label173;
            }
         }

         matched = true;
      }

      boolean matched2 = matched;
      Vec3 position2 = this.position;
      if (position2 == null && !matched2) {
         return true;
      } else {
         Vec3 vec;
         Vec3 vec2;
         boolean matched3;
         label187: {
            vec = trackedIchor.getEntity().position();
            vec2 = livingEntity2.position();
            matched3 = position2 != null && this.canHandleLivingEntity(livingEntity2, trackedIchor.getEntity());
            label152:
            if (position2 != null && !flag) {
               if (matched2) {
                  if (!this.canHandlePosition(position2)) {
                     break label152;
                  }

                  if (!this.enabled || !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                     if (this.altPosition != null) {
                        double distSq = this.altPosition.distanceToSqr(vec);
                        matched = !(distSq >= 0.01);
                     } else {
                        matched = false;
                     }

                     if (!matched || !matched3 || this.resolveAmountSecondary(vec2, vec, position2) > 0.5) {
                        break label152;
                     }
                  }
               }

               matched = false;
               break label187;
            }

            matched = true;
         }

         boolean matched4 = matched;
         if (matched4) {
            this.updateEnabled();
            this.secondaryCount = 5;
            this.altCount = trackedIchor.getEntity().getId();
            this.altPosition = vec;
            this.position = null;
            if ((position2 != null ? !matched3 : !this.canHandleLivingEntity(livingEntity2, trackedIchor.getEntity())) || vec.distanceToSqr(livingEntity2.getX(), vec.y, livingEntity2.getZ()) <= 1.0E-8) {
               return true;
            }

            this.position = this.resolvePositionAlt(livingEntity2, trackedIchor.getEntity(), true);
            if (this.position == null) {
               this.position = this.resolvePositionAlt(livingEntity2, trackedIchor.getEntity(), false);
            }

            if (this.position == null) {
               this.position = this.resolvePosition(livingEntity2, trackedIchor.getEntity());
            }

            if (this.position == null) {
               this.updateEntry(trackedIchor);
               return true;
            }

            matched3 = true;
         }

         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Vec3 vec3 = player.position();
            if (vec3 != null) {
               Vec3 vec4 = vec3;
               if (matched3 && vec4.distanceToSqr(this.position) <= 0.12249999999999998 && this.resolveAmountSecondary(vec2, vec, vec4) <= 0.5) {
                  this.updateEnabled();
                  return true;
               }

               if (!this.enabled || !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                  this.updateEnabled(livingEntity2, this.position, trackedIchor);
               }

               return true;
            }
         }

         return true;
      }
   }

   public final boolean shouldEntry(LivingEntity livingEntity2, VampireSlayerAutoImpelFeature.Snapshot snapshot) {
      if (this.entry == null) {
         this.updateEnabled();
         this.updatePosition();
         return false;
      } else {
         BloodfiendIchorTracker.TrackedIchor entry2 = this.entry;
         if (!snapshot.isInMania() && !snapshot.isInStonewrath() && !snapshot.isInSpectral() && !(livingEntity2.getRootVehicle() instanceof Bat)) {
            return this.shouldAltCount(livingEntity2, entry2);
         } else {
            this.updateEnabled();
            this.updatePosition();
            return false;
         }
      }
   }

   private Vec3 resolvePositionAlt(LivingEntity livingEntity2, LivingEntity livingEntity3, boolean flag) {
      int idx = flag ? 2 : 6;
      Vec3 vec = livingEntity2.position();
      Vec3 vec2 = livingEntity3.position();
      double value = vec2.x - vec.x;
      double value2 = vec2.z - vec.z;
      double value3 = Math.sqrt(value * value + value2 * value2);
      double value4 = Math.min(1.0, value3 * 0.5);
      double value5 = vec2.x - value4 * value / value3;
      double value6 = vec2.z - value4 * value2 / value3;
      int index = (int)Math.floor(vec2.y) - 1;
      int index2 = (int)Math.floor(value5);
      int index3 = (int)Math.floor(value6);
      BloodfiendIchorTracker.AlignmentCandidate[] alignmentCandidates = new BloodfiendIchorTracker.AlignmentCandidate[3];
      Vec3 secondaryPosition2 = this.secondaryPosition;
      if (flag) {
         for (int i = -2; i < 3; i++) {
            Vec3 vec3 = this.resolvePosition(new BlockPos(index2, index + i, index3), value5, value6);
            if (vec3 != null) {
               Vec3 vec4 = vec3;
               if (secondaryPosition2 == null || !(vec4.distanceToSqr(secondaryPosition2) <= 0.01)) {
                  double value7 = this.resolveAmountAlt(vec, vec2, vec4);
                  if (Math.abs(value7) <= Double.MAX_VALUE && !(value7 > 0.5) && !this.canHandlePositionSecondary(vec4)) {
                     invokeWithDefaults(this, alignmentCandidates, new BloodfiendIchorTracker.AlignmentCandidate(vec4, vec4.distanceToSqr(value5, vec2.y, value6)), 0, 0, 12, null);
                  }
               }
            }
         }
      }

      int index4 = -idx;
      for (; index4 <= idx; index4++) {
            int index5 = -idx;
            for (; index5 <= idx; index5++) {
                  if (flag || Math.abs(index4) > 2 || Math.abs(index5) > 2) {
                     for (int j = -2; j < 3; j++) {
                        Vec3 vec5 = applyWithDefaults(this, new BlockPos(index2 + index4, index + j, index3 + index5), 0.0, 0.0, 6, null);
                        if (vec5 != null) {
                           Vec3 vec6 = vec5;
                           if (secondaryPosition2 == null || !(vec6.distanceToSqr(secondaryPosition2) <= 0.01)) {
                              double value8 = flag ? this.resolveAmountAlt(vec, vec2, vec6) : this.resolveAmountSecondary(vec, vec2, vec6);
                              if (Math.abs(value8) <= Double.MAX_VALUE && !(value8 > 0.5) && !this.canHandlePositionSecondary(vec6)) {
                                 invokeWithDefaults(this, alignmentCandidates, new BloodfiendIchorTracker.AlignmentCandidate(vec6, vec6.distanceToSqr(value5, vec2.y, value6)), 0, 0, 12, null);
                              }
                           }
                        }
                     }
                  }

                              }

                  }

      if (MinecraftAccessor.getPlayer() != null) {
         Vec3 snappedStartPos = PathGeometryHelper.INSTANCE.getSnappedStartPos();
         if (snappedStartPos != null) {
            Vec3 vec7 = snappedStartPos;
            int index6 = 0;

            for (int k = alignmentCandidates.length; index6 < k; index6++) {
               BloodfiendIchorTracker.AlignmentCandidate alignmentCandidate = alignmentCandidates[index6];
               if (alignmentCandidate != null
                  && PathfindingEngine.resolveWalkRoute(PathfindingEngine.INSTANCE, vec7, alignmentCandidate.getPosition(), timestamp, null, null, false, false, 88, null) != null
                  )
                {
                  return alignmentCandidate.getPosition();
               }
            }

            return null;
         }
      }

      return null;
   }

   public final void setLivingEntity(LivingEntity livingEntity2) {
      this.livingEntity = livingEntity2;
      if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         this.enabled = false;
      }

      this.processEntriesMap();
      this.updateCount(livingEntity2);
      this.processBloodfiendIchor();
      this.processBloodfiendIchorSecondary();
   }

   public static final void updateEntry(BloodfiendIchorTracker bloodfiendIchorTracker, int idx, Vec3 vec) {
      boolean flag;
      label28: {
         if (bloodfiendIchorTracker.entry != null) {
            ArmorStand entity = bloodfiendIchorTracker.entry.getEntity();
            if (entity != null) {
               flag = entity.getId() == idx;
               break label28;
            }
         }

         flag = false;
      }

      if (flag && Objects.equals(bloodfiendIchorTracker.position, vec)) {
         bloodfiendIchorTracker.enabled = false;
      }
   }

   private Vec3 resolvePosition(LivingEntity livingEntity2, LivingEntity livingEntity3) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = player;
         Vec3 vec = livingEntity2.position();
         Vec3 vec2 = livingEntity3.position();
         double value = vec2.x - vec.x;
         double value2 = vec2.z - vec.z;
         double value3 = Math.sqrt(value * value + value2 * value2);
         Vec3 vec3 = player2.position();
         if (this.resolveAmountSecondary(vec, vec2, vec3) <= 0.5 && this.canHandlePosition(vec3)) {
            return vec3;
         } else {
            BloodfiendIchorTracker.AlignmentCandidate[] alignmentCandidates = new BloodfiendIchorTracker.AlignmentCandidate[6];
            int idx = (int)Math.floor(vec3.y) - 1;
            Vec3 secondaryPosition2 = this.secondaryPosition;
            double value4 = value / value3;
            double value5 = value2 / value3;

            for (int i = -16; i < 17; i++) {
               if (i != 0) {
                  double value6 = vec.x + (double)i * value4;
                  double value7 = vec.z + (double)i * value5;
                  int index = (int)Math.floor(value6);
                  int index2 = (int)Math.floor(value7);
                  int index3 = i > 0 ? 0 : 3;

                  for (int j = -2; j < 3; j++) {
                     Vec3 vec4 = this.resolvePosition(new BlockPos(index, idx + j, index2), value6, value7);
                     if (vec4 != null) {
                        Vec3 vec5 = vec4;
                        if ((secondaryPosition2 == null || !(vec5.distanceToSqr(secondaryPosition2) <= 0.01)) && !this.canHandlePositionSecondary(vec5)) {
                           this.processInnerArray(alignmentCandidates, new BloodfiendIchorTracker.AlignmentCandidate(vec5, vec5.distanceToSqr(vec3)), index3, index3 + 3);
                        }
                     }
                  }
               }
            }

            Vec3 snappedStartPos = PathGeometryHelper.INSTANCE.getSnappedStartPos();
            int index4 = 0;
            int index5 = 3;

            BloodfiendIchorTracker.AlignmentCandidate alignmentCandidate;
            do {
               BloodfiendIchorTracker.AlignmentCandidate alignmentCandidate2 = index4 < 3 ? alignmentCandidates[index4] : null;
               BloodfiendIchorTracker.AlignmentCandidate alignmentCandidate3 = index5 < alignmentCandidates.length ? alignmentCandidates[index5] : null;
               BloodfiendIchorTracker.AlignmentCandidate alignmentCandidate4;
               if (alignmentCandidate3 == null || alignmentCandidate2 != null && alignmentCandidate2.shouldIdealDistance(alignmentCandidate3)) {
                  index4++;
                  alignmentCandidate4 = alignmentCandidate2;
                  if (alignmentCandidate2 == null) {
                     return null;
                  }
               } else {
                  index5++;
                  alignmentCandidate4 = alignmentCandidate3;
               }

               alignmentCandidate = alignmentCandidate4;
            } while (PathfindingEngine.resolveWalkRoute(PathfindingEngine.INSTANCE, snappedStartPos, alignmentCandidate.getPosition(), timestamp, null, null, false, false, 88, null) == null);

            return alignmentCandidate.getPosition();
         }
      }
   }

   public final void clearState() {
      this.updateEnabled();
      this.entriesMap.clear();
      this.entry = null;
      this.livingEntity = null;
      this.count = 0;
      this.updatePosition();
   }

   private boolean canHandlePosition(Vec3 vec, LivingEntity livingEntity2) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return false;
      } else {
         ClientLevel level2 = level;
         double distSq = livingEntity2.position().distanceToSqr(vec);
         AABB bounds = new AABB(vec, vec).inflate(Math.max(15.0, Math.sqrt(distSq)));

         for (LivingEntity livingEntity3 : level2.getEntitiesOfClass(LivingEntity.class, bounds)) {
            if (livingEntity3 != livingEntity2 && SkullTextureResolver.INSTANCE.canHandleEntityFallback(livingEntity3) && livingEntity3.position().distanceToSqr(vec) < distSq) {
               return false;
            }
         }

         return true;
      }
   }

   private void updateEnabled(LivingEntity livingEntity2, Vec3 vec, BloodfiendIchorTracker.TrackedIchor trackedIchor) {
      int id = trackedIchor.getEntity().getId();
      this.enabled = true;
      SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec);
      double value = this.resolveAmount(livingEntity2, trackedIchor.getEntity(), vec);
      WalkSettings walkSettings = new WalkSettings(null, false, null, false, false, true, null, null, false, 0.0, null, 1999, null);
      Runnable task = () -> BloodfiendIchorTracker.updateEntry(this, id, vec);
      PathfindingEngine.handlePathfindingEngineAlt(
         PathfindingEngine.INSTANCE,
         spatialTarget,
         null,
         new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> BloodfiendIchorTracker.resolveEntry(this, id, vec, (java.lang.String) str)), value, walkSettings),
         null,
         10,
         null
      );
   }

   private void updatePosition() {
      this.position = null;
      this.secondaryPosition = null;
      this.altPosition = null;
      this.altCount = -1;
   }

   private void updateEntriesMap(ArmorStand armorStand) {
      BloodfiendIchorTracker.TrackedIchor trackedIchor = (BloodfiendIchorTracker.TrackedIchor)this.entriesMap.get(armorStand.getId());
      if ((trackedIchor != null ? trackedIchor.getEntity() : null) != armorStand) {
         this.entriesMap.put(armorStand.getId(), new BloodfiendIchorTracker.TrackedIchor(armorStand, System.INSTANCE.now()));
      }
   }

   private double resolveAmountSecondary(Vec3 vec, Vec3 vec2, Vec3 vec3) {
      double value = vec2.x - vec.x;
      double value2 = vec2.z - vec.z;
      double value3 = vec3.x - vec.x;
      double value4 = vec3.z - vec.z;
      double value5 = Math.sqrt(value3 * value3 + value4 * value4);
      return !(value5 <= 1.0E-4) && !(value * value + value2 * value2 <= 1.0E-8) ? Math.abs(value3 * value2 - value4 * value) / value5 : Double.POSITIVE_INFINITY;
   }

   public static final class AlignmentCandidate {
      public final Vec3 position;
      public final double idealDistanceSqr;

      public AlignmentCandidate(Vec3 position2, double idealDistanceSqr2) {
         this.position = position2;
         this.idealDistanceSqr = idealDistanceSqr2;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final boolean shouldIdealDistance(BloodfiendIchorTracker.AlignmentCandidate alignmentCandidate) {
         return this.idealDistanceSqr < alignmentCandidate.idealDistanceSqr;
      }

      @Override
      public String toString() {
         double idealDistanceSqr2 = this.idealDistanceSqr;
         Vec3 position2 = this.position;
         return "AlignmentCandidate(position=" + position2 + ", idealDistanceSqr=" + idealDistanceSqr2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.position.hashCode();
         return idx * 31 + Double.hashCode(this.idealDistanceSqr);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof BloodfiendIchorTracker.AlignmentCandidate)) {
            return false;
         } else {
            BloodfiendIchorTracker.AlignmentCandidate alignmentCandidate = (BloodfiendIchorTracker.AlignmentCandidate)other;
            return (Objects.equals(this.position, alignmentCandidate.position)) && (Double.compare(this.idealDistanceSqr, alignmentCandidate.idealDistanceSqr) == 0);
         }
      }
   }


   public static final class TrackedIchor {
      public final ArmorStand entity;
      public final Instant firstObserved;
      public boolean unreachableReported;
      public boolean deadlineReported;

      public TrackedIchor(ArmorStand entity2, Instant firstObserved2, boolean unreachableReported2, boolean deadlineReported2) {
         this.entity = entity2;
         this.firstObserved = firstObserved2;
         this.unreachableReported = unreachableReported2;
         this.deadlineReported = deadlineReported2;
      }

      public TrackedIchor(ArmorStand armorStand, Instant instant, boolean flag, boolean flag2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 4) != 0) {
            flag = false;
         }

         if ((idx & 8) != 0) {
            flag2 = false;
         }

         this(armorStand, instant, flag, flag2);
      }

      public final ArmorStand getEntity() {
         return this.entity;
      }

      public final Instant getFirstObserved() {
         return this.firstObserved;
      }

      public final boolean isUnreachableReported() {
         return this.unreachableReported;
      }

      public final void setUnreachableReported(boolean unreachableReported2) {
         this.unreachableReported = unreachableReported2;
      }

      public final boolean isDeadlineReported() {
         return this.deadlineReported;
      }

      public final void setDeadlineReported(boolean deadlineReported2) {
         this.deadlineReported = deadlineReported2;
      }

      @Override
      public String toString() {
         boolean deadlineReported2 = this.deadlineReported;
         boolean unreachableReported2 = this.unreachableReported;
         Instant firstObserved2 = this.firstObserved;
         ArmorStand entity2 = this.entity;
         return "TrackedIchor(entity=" + entity2 + ", firstObserved=" + firstObserved2 + ", unreachableReported=" + unreachableReported2 + ", deadlineReported=" + deadlineReported2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.entity.hashCode();
         idx = idx * 31 + this.firstObserved.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.unreachableReported);
         return idx * 31 + Boolean.hashCode(this.deadlineReported);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof BloodfiendIchorTracker.TrackedIchor)) {
            return false;
         } else {
            BloodfiendIchorTracker.TrackedIchor trackedIchor = (BloodfiendIchorTracker.TrackedIchor)other;
            if (!Objects.equals(this.entity, trackedIchor.entity)) {
               return false;
            } else if (!Objects.equals(this.firstObserved, trackedIchor.firstObserved)) {
               return false;
            } else {
               return !(this.unreachableReported != trackedIchor.unreachableReported) && (this.deadlineReported == trackedIchor.deadlineReported);
            }
         }
      }
   
      public TrackedIchor(ArmorStand armorStand, kotlin.time.Instant instant) {
         this(armorStand, instant, false, false, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
