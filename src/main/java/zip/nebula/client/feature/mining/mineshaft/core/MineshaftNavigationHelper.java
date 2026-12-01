package zip.nebula.client.feature.mining.mineshaft.core;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftFailsafeGuard;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftLeapPlanner;
public final class MineshaftNavigationHelper {
   public final MineshaftLeapPlanner mineshaftLeapPlanner;
   public Vec3 vec;
   public String label;
   public int tickCounter;
   public boolean enabled;
   public boolean enabledPrimary;
   public long timestamp;
   public double distance;
   public Vec3 vecPrimary;
   public Vec3 vecSecondary;
   public Vec3 vecFallback;
   public boolean enabledSecondary;
   public boolean enabledFallback;
   public boolean enabledExtra;
   public boolean enabledAux;
   public final ArrayDeque queue;
   public Long elapsedMs;
   public boolean enabledNext;

   public MineshaftNavigationHelper(MineshaftLeapPlanner mineshaftLeapPlanner2) {
      this.mineshaftLeapPlanner = mineshaftLeapPlanner2;
      this.label = "";
      this.queue = new ArrayDeque();
   }

   public MineshaftNavigationHelper(MineshaftLeapPlanner mineshaftLeapPlanner2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         mineshaftLeapPlanner2 = null;
      }

      this(mineshaftLeapPlanner2);
   }

   public final String getLabel() {
      return this.label;
   }

   public final boolean isReady() {
      return (this.mineshaftLeapPlanner != null) && (this.mineshaftLeapPlanner.isReady());
   }

   public final String resolveNoLeaps() {
      return this.mineshaftLeapPlanner == null ? "no leaps" : this.mineshaftLeapPlanner.getLabel();
   }

   public final boolean isEnabledNext() {
      return this.enabledNext;
   }

   public final boolean isReadyPrimary() {
      return ((this.mineshaftLeapPlanner != null) && (this.mineshaftLeapPlanner.isReadySecondary()))
         || MineshaftFailsafeGuard.INSTANCE.isLeapOrTeleportInProgress(MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick());
   }

   public final MineshaftNavigationHelper.Phase resolvePhaseForVec(Vec3 vec2, double doubleVal, Vec3 vec3, long longVal) {
      if (!Objects.equals(vec2, this.vec) || this.enabledFallback) {
         boolean flag = !this.enabledFallback && ((this.mineshaftLeapPlanner != null) && (this.mineshaftLeapPlanner.canHandleVec(vec2)));
         this.vec = vec2;
         this.distance = doubleVal;
         this.vecPrimary = vec3;
         MineshaftNavigationHelper mineshaftNavigationHelper = this;
         Vec3 vec4;
         if (vec3 != null) {
            boolean matched = this.canHandleVec(vec3);
            mineshaftNavigationHelper = this;
            vec4 = matched ? vec3 : null;
         } else {
            vec4 = null;
         }

         mineshaftNavigationHelper.vecSecondary = vec4;
         this.enabledFallback = false;
         this.enabled = false;
         this.enabledPrimary = false;
         this.timestamp = longVal + 300L + (long)(30.0 * MinecraftAccessor.getPlayer().position().distanceTo(vec2));
         if (!flag) {
            this.enabledExtra = false;
            this.enabledAux = false;
            if (this.mineshaftLeapPlanner != null) {
               this.mineshaftLeapPlanner.applyVec(vec2, doubleVal, MineshaftLeapPlanner.ShortcutOption.SHORTCUT, longVal);
            }
         }

         if ((!flag || !this.enabledSecondary) && !MineshaftFailsafeGuard.INSTANCE.isLeapOrTeleportInProgress(longVal)) {
            this.updateStateFallback();
         }
      }

      if (this.enabledExtra) {
         return this.resolvePhaseForTimestamp(longVal);
      } else {
         if (this.mineshaftLeapPlanner != null) {
            MineshaftNavigationHelper.Phase phase = this.resolvePhaseForContext(this.mineshaftLeapPlanner.resolveContextForTimestamp(longVal), longVal);
            if (phase != null) {
               return phase;
            }
         }

         if (MineshaftFailsafeGuard.INSTANCE.isLeapOrTeleportInProgress(longVal)) {
            return this.resolvePhaseForTimestampSecondary(longVal);
         } else if (this.enabledPrimary) {
            return MineshaftNavigationHelper.Phase.FAILED;
         } else if (this.enabled) {
            return MineshaftNavigationHelper.Phase.ARRIVED;
         } else if (longVal >= this.timestamp) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.label = "the walk took too long";
            this.enabledPrimary = true;
            return MineshaftNavigationHelper.Phase.FAILED;
         } else {
            if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
               this.updateStateFallback();
            }

            this.updateState();
            if (!this.canHandleTimestamp(longVal)) {
               return this.resolvePhaseForTimestampPrimary(longVal);
            } else {
               if (this.mineshaftLeapPlanner != null) {
                  this.mineshaftLeapPlanner.applyTimestamp(longVal);
               }

               return MineshaftNavigationHelper.Phase.WALKING;
            }
         }
      }
   }

   public final MineshaftNavigationHelper.Phase resolveNoLeaps(Vec3 vec2, double doubleVal, long longVal) {
      if (this.mineshaftLeapPlanner == null) {
         return this.resolvePhaseForLabel("no leaps");
      } else {
         MineshaftLeapPlanner mineshaftLeapPlanner2 = this.mineshaftLeapPlanner;
         if (!Objects.equals(vec2, this.vec) || !this.enabledFallback) {
            this.updateStatePrimary();
            this.vec = vec2;
            this.distance = doubleVal;
            this.enabledFallback = true;
            mineshaftLeapPlanner2.applyVec(vec2, doubleVal, MineshaftLeapPlanner.ShortcutOption.ONLY, longVal);
         }

         if (this.enabledPrimary) {
            return MineshaftNavigationHelper.Phase.FAILED;
         } else if (this.enabled) {
            return MineshaftNavigationHelper.Phase.ARRIVED;
         } else if (!mineshaftLeapPlanner2.isReadyPrimary() && MineshaftFailsafeGuard.INSTANCE.isLeapOrTeleportInProgress(longVal)) {
            return this.resolvePhaseForTimestampSecondary(longVal);
         } else {
            MineshaftMovementCommand mineshaftMovementCommand = mineshaftLeapPlanner2.resolveContextForTimestamp(longVal);
            if (mineshaftMovementCommand instanceof MineshaftMovementCommand.Walk) {
               this.applyVec(((MineshaftMovementCommand.Walk)mineshaftMovementCommand).getFeet(), ((MineshaftMovementCommand.Walk)mineshaftMovementCommand).getLook(), longVal);
            } else {
               if (!Objects.equals(mineshaftMovementCommand, MineshaftMovementCommand.Hold.INSTANCE)) {
                  if (Objects.equals(mineshaftMovementCommand, MineshaftMovementCommand.Done.INSTANCE)) {
                     this.updateStateSecondary();
                     this.enabled = true;
                     return MineshaftNavigationHelper.Phase.ARRIVED;
                  }

                  if (mineshaftMovementCommand instanceof MineshaftMovementCommand.Failed) {
                     this.enabledNext = ((MineshaftMovementCommand.Failed)mineshaftMovementCommand).isBlocked();
                     return this.resolvePhaseForLabel(((MineshaftMovementCommand.Failed)mineshaftMovementCommand).getWhy());
                  }

                  if (Objects.equals(mineshaftMovementCommand, MineshaftMovementCommand.Off.INSTANCE)) {
                     MineshaftNavigationHelper mineshaftNavigationHelper = this;
                     CharSequence labelPrimary = mineshaftLeapPlanner2.getLabelPrimary();
                     Object obj;
                     if (labelPrimary.length() == 0) {
                        obj = "no leap";
                        mineshaftNavigationHelper = this;
                     } else {
                        obj = labelPrimary;
                     }

                     return mineshaftNavigationHelper.resolvePhaseForLabel((String)obj);
                  }

                  throw new NoWhenBranchMatchedException();
               }

               this.applyTimestamp(longVal);
            }

            return MineshaftNavigationHelper.Phase.WALKING;
         }
      }
   }

   public final void setVecPrimary(Vec3 vec2) {
      if (this.vecPrimary != null) {
         this.vecPrimary = vec2;
      }
   }

   private void updateState() {
      if (this.vecPrimary != null) {
         Vec3 vecPrimary2 = this.vecPrimary;
         if (!this.enabledSecondary) {
            boolean flag;
            if (this.vecSecondary != null) {
               Vec3 vecSecondary2 = this.vecSecondary;
               flag = vecSecondary2.distanceTo(vecPrimary2) < 0.3;
            } else {
               flag = false;
            }

            if (!flag && this.canHandleVec(vecPrimary2)) {
               this.vecSecondary = vecPrimary2;
               PathfindingEngine.handlePathfindingEngineAlt(
                  PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(this.vec), null, this.resolveContextForCount(this.tickCounter), null, 10, null
               );
               return;
            }
         }
      }
   }

   private boolean canHandleVec(Vec3 vec2) {
      BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(
         RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), vec2, false, false, false, false, null, 124, null
      );
      return blockHitResult.getType() == HitResult.Type.MISS
         || Objects.equals(blockHitResult.getBlockPos(), BlockPos.containing(vec2));
   }

   public final void updateStatePrimary() {
      if (this.vec != null && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      if (this.mineshaftLeapPlanner != null) {
         this.mineshaftLeapPlanner.resetState();
      }

      this.vec = null;
      int idx = this.tickCounter++;
      this.enabled = false;
      this.enabledPrimary = false;
      this.vecFallback = null;
      this.enabledSecondary = false;
      this.enabledFallback = false;
      this.enabledExtra = false;
      this.enabledAux = false;
      this.enabledNext = false;
      this.queue.clear();
   }

   private MineshaftNavigationHelper.Phase resolvePhaseForContext(MineshaftMovementCommand mineshaftMovementCommand, long longVal) {
      if (!Objects.equals(mineshaftMovementCommand, MineshaftMovementCommand.Off.INSTANCE)
         && !Objects.equals(mineshaftMovementCommand, MineshaftMovementCommand.Done.INSTANCE)
         && !(mineshaftMovementCommand instanceof MineshaftMovementCommand.Failed)) {
         if (mineshaftMovementCommand instanceof MineshaftMovementCommand.Walk) {
            this.applyVec(((MineshaftMovementCommand.Walk)mineshaftMovementCommand).getFeet(), ((MineshaftMovementCommand.Walk)mineshaftMovementCommand).getLook(), longVal);
            return MineshaftNavigationHelper.Phase.WALKING;
         } else if (Objects.equals(mineshaftMovementCommand, MineshaftMovementCommand.Hold.INSTANCE)) {
            this.applyTimestamp(longVal);
            return MineshaftNavigationHelper.Phase.WALKING;
         } else {
            throw new NoWhenBranchMatchedException();
         }
      } else {
         if (this.enabledSecondary) {
            this.applyTimestampPrimary(longVal);
         }

         return null;
      }
   }

   private MineshaftNavigationHelper.Phase resolvePhaseForTimestamp(long longVal) {
      MineshaftLeapPlanner mineshaftLeapPlanner2 = this.mineshaftLeapPlanner;
      if (!mineshaftLeapPlanner2.isReadyPrimary() && MineshaftFailsafeGuard.INSTANCE.isLeapOrTeleportInProgress(longVal)) {
         return this.resolvePhaseForTimestampSecondary(longVal);
      } else {
         MineshaftMovementCommand mineshaftMovementCommand = mineshaftLeapPlanner2.resolveContextForTimestamp(longVal);
         if (mineshaftMovementCommand instanceof MineshaftMovementCommand.Walk) {
            this.applyVec(((MineshaftMovementCommand.Walk)mineshaftMovementCommand).getFeet(), ((MineshaftMovementCommand.Walk)mineshaftMovementCommand).getLook(), longVal);
         } else if (Objects.equals(mineshaftMovementCommand, MineshaftMovementCommand.Hold.INSTANCE)) {
            this.applyTimestamp(longVal);
         } else {
            if (!Objects.equals(mineshaftMovementCommand, MineshaftMovementCommand.Done.INSTANCE)) {
               if (!(mineshaftMovementCommand instanceof MineshaftMovementCommand.Failed) && !Objects.equals(mineshaftMovementCommand, MineshaftMovementCommand.Off.INSTANCE)) {
                  throw new NoWhenBranchMatchedException();
               }

               this.enabledExtra = false;
               return this.resolvePhaseForLabel("no progress");
            }

            this.enabledExtra = false;
            this.applyTimestampPrimary(longVal);
         }

         return MineshaftNavigationHelper.Phase.WALKING;
      }
   }

   private MineshaftNavigationHelper.Phase resolvePhaseForTimestampPrimary(long longVal) {
      this.queue.clear();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      MineshaftLeapPlanner mineshaftLeapPlanner2 = this.mineshaftLeapPlanner;
      boolean flag = mineshaftLeapPlanner2 != null && mineshaftLeapPlanner2.isReady() && !this.enabledAux;
      String str = MinecraftAccessor.getPlayer().blockPosition().toShortString();
      String text = flag ? ", planning a leap from here" : "";
      String text2 = str;
      NebulaChatLogger.logText("Mineshaft", "Walk: no progress for 100 ticks at " + text2 + text);
      if (mineshaftLeapPlanner2 != null && flag) {
         this.enabledAux = true;
         this.enabledExtra = true;
         mineshaftLeapPlanner2.applyVec(this.vec, this.distance, MineshaftLeapPlanner.ShortcutOption.ONLY, longVal);
         return MineshaftNavigationHelper.Phase.WALKING;
      } else {
         return this.resolvePhaseForLabel("no progress");
      }
   }

   private boolean canHandleTimestamp(long elapsedMs2) {
      Vec3 vec2 = MinecraftAccessor.getPlayer().position();
      Long elapsedMs3 = this.elapsedMs;
      if (!(elapsedMs3 != null) || (elapsedMs2 != elapsedMs3 + 1L)) {
         this.queue.clear();
      }

      this.elapsedMs = elapsedMs2;
      this.queue.addLast(vec2);
      return (this.queue.size() <= 100) || (vec2.distanceTo((Vec3)this.queue.removeFirst()) >= 1.0);
   }

   private void applyVec(Vec3 vec2, Vec3 vec3, long longVal) {
      this.enabledSecondary = true;
      if (!this.canHandleTimestamp(longVal)) {
         this.queue.clear();
         if (this.mineshaftLeapPlanner != null) {
            this.mineshaftLeapPlanner.setFlag(false);
         }
      }

      if (!Objects.equals(vec2, this.vecFallback) || !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         this.vecFallback = vec2;
         this.tickCounter++;
         int tickCounter2 = this.tickCounter;
         SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec2);
         WalkSettings walkSettings = new WalkSettings(null, true, null, false, false, false, null, null, false, 0.0, null, 2045, null);
         Runnable task = () -> MineshaftNavigationHelper.processCount(tickCounter2, this);
         PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            null,
            new PathfindingEngine.Settings(
               task,
               ((kotlin.jvm.functions.Function1) str -> MineshaftNavigationHelper.onCount(tickCounter2, this, (java.lang.String) str)),
               null,
               0.3,
               null,
               vec3,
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
               130516,
               null
            ),
            null,
            10,
            null
         );
      }
   }

   private void applyTimestamp(long longVal) {
      this.enabledSecondary = true;
      this.vecFallback = null;
      this.resolvePhaseForTimestampSecondary(longVal);
   }

   private MineshaftNavigationHelper.Phase resolvePhaseForTimestampSecondary(long longVal) {
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      this.timestamp = Math.max(this.timestamp, longVal + 300L);
      return MineshaftNavigationHelper.Phase.WALKING;
   }

   private void applyTimestampPrimary(long longVal) {
      this.updateStateSecondary();
      this.enabled = false;
      this.enabledPrimary = false;
      this.timestamp = longVal + 300L + (long)(30.0 * MinecraftAccessor.getPlayer().position().distanceTo(this.vec));
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }
   }

   private void updateStateSecondary() {
      this.enabledSecondary = false;
      this.vecFallback = null;
   }

   private MineshaftNavigationHelper.Phase resolvePhaseForLabel(String label2) {
      this.updateStateSecondary();
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      this.label = label2;
      this.enabledPrimary = true;
      return MineshaftNavigationHelper.Phase.FAILED;
   }

   private void updateStateFallback() {
      SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(this.vec);
      this.tickCounter++;
      PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, this.resolveContextForCount(this.tickCounter), null, 10, null);
   }

   private PathfindingEngine.Settings resolveContextForCount(int idx) {
      double distance2 = this.distance;
      Vec3 vecSecondary2 = this.vecSecondary;
      Runnable task = () -> MineshaftNavigationHelper.processCountPrimary(idx, this);
      return new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> MineshaftNavigationHelper.onCountPrimary(idx, this, (java.lang.String) str)), ((kotlin.jvm.functions.Function1) pathPlan -> MineshaftNavigationHelper.onCountAlt(idx, this, (PathPlan) pathPlan)), distance2, vecSecondary2);
   }

   public MineshaftNavigationHelper() {
      this(null, 1, null);
   }

   public static final void processCount(int idx, MineshaftNavigationHelper mineshaftNavigationHelper) {
      if (idx == mineshaftNavigationHelper.tickCounter) {
         if (mineshaftNavigationHelper.mineshaftLeapPlanner != null) {
            mineshaftNavigationHelper.mineshaftLeapPlanner.setFlag(true);
         }
      }
   }

   public static final Unit onCount(int idx, MineshaftNavigationHelper mineshaftNavigationHelper, String str) {
      if (idx == mineshaftNavigationHelper.tickCounter) {
         if (mineshaftNavigationHelper.mineshaftLeapPlanner != null) {
            mineshaftNavigationHelper.mineshaftLeapPlanner.setFlag(false);
         }
      }

      return Unit.INSTANCE;
   }

   public static final void processCountPrimary(int idx, MineshaftNavigationHelper mineshaftNavigationHelper) {
      if (idx == mineshaftNavigationHelper.tickCounter) {
         mineshaftNavigationHelper.enabled = true;
      }
   }

   public static final Unit onCountPrimary(int idx, MineshaftNavigationHelper mineshaftNavigationHelper, String str) {
      if (idx == mineshaftNavigationHelper.tickCounter) {
         mineshaftNavigationHelper.label = str;
         mineshaftNavigationHelper.enabledPrimary = true;
      }

      return Unit.INSTANCE;
   }

   public static final Unit onCountAlt(int idx, MineshaftNavigationHelper mineshaftNavigationHelper, PathPlan pathPlan) {
      if (idx == mineshaftNavigationHelper.tickCounter) {
         Object mineshaftLeapPlanner2 = mineshaftNavigationHelper.mineshaftLeapPlanner;
         if (mineshaftNavigationHelper.mineshaftLeapPlanner != null) {
            Iterable segments = pathPlan.getSegments();
            MineshaftLeapPlanner mineshaftLeapPlanner3 = ((MineshaftLeapPlanner) mineshaftLeapPlanner2);
            Collection list = new ArrayList();

            for (Object item : segments) {
               if (item instanceof PathSegment.Walk) {
                  list.add(item);
               }
            }

            segments = (List)list;
            list = new ArrayList();

            for (Object item2 : segments) {
               PathSegment.Walk walk = (PathSegment.Walk)item2;
               Object raw = walk.getRaw();
               if (((Collection) raw).isEmpty()) {
                  mineshaftLeapPlanner2 = ((walk.getPoints()));
               } else {
                  mineshaftLeapPlanner2 = ((raw));
               }

               Object iterable = (mineshaftLeapPlanner2);
               CollectionsKt.addAll(list, ((Iterable) iterable));
            }

            mineshaftLeapPlanner3.applyItems((List)list);
         }
      }

      return Unit.INSTANCE;
   }


   public static enum Phase {
      WALKING,
      ARRIVED,
      FAILED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
