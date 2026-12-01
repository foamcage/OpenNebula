package zip.nebula.client.feature.slayer.hud;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.entity.SkullTextureResolver;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
public final class BloodEffigyTracker {
   public static final BloodEffigyTracker INSTANCE = new BloodEffigyTracker();
   public static final BloodEffigyTracker.PositionState[] innerArray;
   public static final Set trackedSet = new LinkedHashSet();
   public static BloodEffigyTracker.PositionState entry;
   public static PlayerPhysicsSimulator position;
   public static boolean active;
   public static BlockPos blockPos;
   public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(1000L, DurationUnit.MILLISECONDS));
   public static boolean secondaryActive;
   public static final CooldownTimer ALT_TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(5000L, DurationUnit.MILLISECONDS));
   public static TabListStateTracker.Sidebar secondaryEntry;
   public static int count;

   public final boolean isEffigyReady() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      ClientLevel level = MinecraftAccessor.getLevel();
      if (player != null && level != null) {
         if (entry != null) {
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 111, null);
         }

         int idx = this.resolveCount();
         if (entry != null) {
            BloodEffigyTracker.PositionState positionState = entry;
            if ((idx & positionState.getCount()) == 0) {
               INSTANCE.updateEntry();
            }
         }

         BloodEffigyTracker.PositionState positionState2 = entry;
         if (entry == null) {
            positionState2 = this.resolveInnerArray(idx, player.position());
            if (positionState2 != null) {
               BloodEffigyTracker.PositionState positionState3 = positionState2;
               FireVeilController.INSTANCE.stopIfRunning();
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               RotationController.INSTANCE.stopIfRunning();
               entry = positionState3;
               positionState2 = positionState3;
            } else {
               positionState2 = null;
            }

            if (positionState2 == null) {
               return false;
            }
         }

         BloodEffigyTracker.PositionState positionState4 = positionState2;
         BlockPos pos = this.resolveBlockPos(positionState4.getBlockPos());
         if (pos == null && Objects.equals(level.getBlockState(positionState4.getBlockPos()).getBlock(), Blocks.BEDROCK)) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
         } else if (pos == null || !this.canHandleLocalPlayer(player, pos)) {
            if (pos == null || !active || !player.onGround()) {
               this.updateEntry(positionState4);
            } else if (!this.canHandleLocalPlayerSecondary(player, pos)) {
               this.recordTrackedSet(positionState4, "its redstone can't be hit from beside it");
            }
         }

         return true;
      } else {
         this.updateEntry();
         return false;
      }
   }

   private BloodEffigyTracker.PositionState resolveInnerArray(int idx, Vec3 vec) {
      BloodEffigyTracker.PositionState[] positionStates = innerArray;
      BloodEffigyTracker.PositionState[] positionStates2 = positionStates;
      Collection list = new ArrayList();
      int index = 0;

      for (int i = positionStates.length; index < i; index++) {
         BloodEffigyTracker.PositionState positionState = positionStates2[index];
         if (!trackedSet.contains(positionState) && (idx & positionState.getCount()) != 0) {
            list.add(positionState);
         }
      }

      Iterable iterable = (List)list;
      Iterator it = iterable.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            BloodEffigyTracker.PositionState positionState2 = (BloodEffigyTracker.PositionState)item;
            Vec3 vec2 = positionState2.getPosition().subtract(vec);
            double value = vec2.horizontalDistance() + Math.abs(vec2.y) * 2.0;

            do {
               Object item2 = it.next();
               BloodEffigyTracker.PositionState positionState3 = (BloodEffigyTracker.PositionState)item2;
               Vec3 vec3 = positionState3.getPosition().subtract(vec);
               double value2 = vec3.horizontalDistance() + Math.abs(vec3.y) * 2.0;
               if (Double.compare(value, value2) > 0) {
                  item = item2;
                  value = value2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (BloodEffigyTracker.PositionState)obj;
   }

   public final void updateEntry() {
      if (entry != null) {
         InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
         this.updateBloodEffigy();
      }
   }

   public final void clearState() {
      this.updateEntry();
      trackedSet.clear();
      secondaryEntry = null;
      count = 0;
      position = null;
      active = false;
   }

   private int resolveCount() {
      TabListStateTracker.Sidebar nestedState = TabListStateTracker.INSTANCE.getNestedState();
      if (nestedState != secondaryEntry) {
         TabListStateTracker.SidebarLine sidebarLine;
         label40: {
            secondaryEntry = nestedState;
            if (nestedState != null) {
               List lines = nestedState.getLines();
               if (lines != null) {
                  Iterable iterable = lines;
                  Iterator it = iterable.iterator();

                  sidebarLine = null;
                  while (it.hasNext()) {
                        Object obj = it.next();
                        TabListStateTracker.SidebarLine sidebarLine2 = (TabListStateTracker.SidebarLine)obj;
                        if (!sidebarLine2.getName().getString().contains("Effigies:")) {
                           continue;
                        }

                        sidebarLine = (TabListStateTracker.SidebarLine)obj;
                        break;
                     }

                  break label40;
               }
            }

            sidebarLine = null;
         }

         TabListStateTracker.SidebarLine sidebarLine3 = sidebarLine;
         int idx;
         if (sidebarLine3 != null) {
            idx = INSTANCE.resolveEffigies(NebulaChatLogger.formatText(sidebarLine3.getName()));
         } else {
            idx = 0;
         }

         count = idx;
      }

      return count;
   }

   private int resolveEffigies(String str) {
      int idx = KotlinReflectBridge.StringsKt_indexOf$default_2(str, "Effigies:", 0, false, 6, null);
      if (idx == -1) {
         return 0;
      } else {
         int index = 0;
         char ch = 'r';
         int index2 = 0;
         int index3 = 0;

         while (index < str.length()) {
            switch (str.charAt(index++)) {
               case '\u00a7':
                  if (index < str.length()) {
                     char ch2 = Character.toLowerCase(str.charAt(index++));
                     if (!('k' <= ch2) || (ch2 >= 'p')) {
                        ch = ch2;
                     }
                  }
                  break;
               case '\u29ef':
                  if (index > idx) {
                     if (index2 == innerArray.length || ch != '7' && ch != 'c') {
                        return 0;
                     }

                     if (ch == '7') {
                        index3 |= 1 << index2;
                     }

                     index2++;
                  }
            }
         }

         return index2 == innerArray.length ? index3 : 0;
      }
   }

   private BlockPos resolveBlockPos(BlockPos pos) {
      Object level = MinecraftAccessor.getLevel();
      if (level == null) {
         return null;
      } else {
         ClientLevel level2 = ((ClientLevel) level);
         Iterable iterable = RangesKt.step(RangesKt.downTo(6, 2), 2);
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
         Iterator it = iterable.iterator();

         while (it.hasNext()) {
            int idx = ((IntIterator)it).nextInt();
            list.add(pos.above(idx));
         }

         iterable = (List)list;
         Iterator it2 = iterable.iterator();

         level = null;
         while (it2.hasNext()) {
               Object obj = it2.next();
               BlockPos pos2 = (BlockPos)obj;
               if (!Objects.equals(level2.getBlockState(pos2).getBlock(), Blocks.REDSTONE_BLOCK)) {
                  continue;
               }

               level = obj;
               break;
            }

         return (BlockPos)(level);
      }
   }

   private boolean canHandleLocalPlayer(LocalPlayer player, BlockPos pos) {
      if (PathfindingEngine.INSTANCE.shouldPathfindingEngineSafe()) {
         return false;
      } else {
         BlockPos pos2;
         label59: {
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            if (hitResult instanceof BlockHitResult) {
               BlockHitResult blockHitResult = (hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null);
               BlockHitResult blockHitResult2 = blockHitResult.getType() == HitResult.Type.BLOCK ? blockHitResult : null;
               if (blockHitResult2 != null) {
                  pos2 = blockHitResult2.getBlockPos();
                  break label59;
               }
            }

            pos2 = null;
         }

         boolean flag = Objects.equals(pos2, pos);
         if (!flag) {
            double value = player.blockInteractionRange();
            Rotation rotation = Rotation.Companion.applyWithDefaults(
               Rotation.COMPANION, pos, value, null, true, false, false, false, false, false, false, null, 1972, null
            );
            Rotation rotation2 = rotation;
            if (rotation == null) {
               rotation2 = this.resolveRotation(player, pos, value, false);
               if (rotation2 == null) {
                  return false;
               }
            }

            Rotation rotation3 = rotation2;
            secondaryActive = false;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
            if (rotation == null) {
               MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, player.onGround(), null, null, 111, null);
            }

            RotationController.INSTANCE.processTargetAlt(rotation3, new RotationSettings(0.0, false, false, null, null, null, null, 127, null));
            return true;
         } else {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
            if (Objects.equals(blockPos, pos) && !CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)) {
               return true;
            } else {
               blockPos = pos;
               TIMEOUT_DURATION.reset();
               InputController.INSTANCE.leftClick();
               return true;
            }
         }
      }
   }

   private boolean shouldInnerArray(LocalPlayer player, BlockPos pos, double doubleVal) {
      return Rotation.Companion.applyWithDefaults(
               Rotation.COMPANION, pos, doubleVal, null, true, false, false, false, false, false, false, null, 2036, null
            )
            != null
         || this.resolveRotation(player, pos, doubleVal, true) != null;
   }

   private boolean canHandleLocalPlayerSecondary(LocalPlayer player, BlockPos pos) {
      if (!this.shouldInnerArray(player, pos, player.blockInteractionRange())) {
         return false;
      } else {
         if (!secondaryActive) {
            secondaryActive = true;
            ALT_TIMEOUT_DURATION.reset();
         }

         if (CooldownTimer.hasElapsedWithDefaults(ALT_TIMEOUT_DURATION, false, 1, null)) {
            return false;
         } else {
            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
            return true;
         }
      }
   }

   private Rotation resolveRotation(LocalPlayer player, BlockPos pos, double doubleVal, boolean flag) {
      Vec3 eyePosition = player.getEyePosition();
      double value = eyePosition.x - RangesKt.coerceIn(eyePosition.x, (double)pos.getX(), (double)pos.getX() + 1.0);
      double value2 = eyePosition.z - RangesKt.coerceIn(eyePosition.z, (double)pos.getZ(), (double)pos.getZ() + 1.0);
      if (value * value + value2 * value2 > doubleVal * doubleVal) {
         return null;
      } else {
         PlayerPhysicsSimulator playerPhysicsSimulator = position;
         if (position == null) {
            PlayerPhysicsSimulator playerPhysicsSimulator2 = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), player);
            position = playerPhysicsSimulator2;
            playerPhysicsSimulator = playerPhysicsSimulator2;
         }

         PlayerPhysicsSimulator playerPhysicsSimulator3 = playerPhysicsSimulator;
         playerPhysicsSimulator3.applyPlayer(player);
         playerPhysicsSimulator3.setSecondaryFactor(0.0F);
         playerPhysicsSimulator3.setAlternateFactor(0.0F);
         playerPhysicsSimulator3.setInternalEnabled(false);
         playerPhysicsSimulator3.setExtendedEnabled(playerPhysicsSimulator3.isEnabled());
         byte sizeDp = 20;

         for (int i = 0; i < sizeDp; i++) {
            playerPhysicsSimulator3.processTargetExtended();
            playerPhysicsSimulator3.setExtendedEnabled(false);
            Vec3 vec = playerPhysicsSimulator3.getPosition().add(0.0, (double)playerPhysicsSimulator3.getFactor(), 0.0);
            Rotation rotation = Rotation.Companion.applyWithDefaults(
               Rotation.COMPANION, pos, doubleVal, vec, true, false, false, flag, false, false, false, null, 1968, null
            );
            if (rotation != null) {
               Rotation rotation2 = rotation;
               return rotation2;
            }

            if (playerPhysicsSimulator3.isEnabled() || playerPhysicsSimulator3.getSecondaryPosition().y <= 0.0) {
               return null;
            }
         }

         return null;
      }
   }

   private void updateEntry(BloodEffigyTracker.PositionState positionState) {
      if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         RotationController.INSTANCE.stopIfRunning();
         MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
         SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(positionState.getPosition());
         Vec3 position2 = positionState.getPosition();
         WalkSettings walkSettings = new WalkSettings(true);
         Runnable task = BloodEffigyTracker::updateActive;
         PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            null,
            new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> BloodEffigyTracker.resolveCannotReach(positionState, (java.lang.String) str)), 1.5, position2, walkSettings),
            null,
            10,
            null
         );
      }
   }

   private void recordTrackedSet(BloodEffigyTracker.PositionState positionState, String str) {
      trackedSet.add(positionState);
      Vec3 position2 = positionState.getPosition();
      double z = position2.z;
      double y = position2.y;
      double x = position2.x;
      NebulaChatLogger.processTextPrimary("Blood Effigies", "Skipping +2 Rift Damage effigy at " + x + ", " + y + ", " + z + ": " + str + ".");
      if (entry == positionState) {
         this.updateBloodEffigy();
      }
   }

   private void updateBloodEffigy() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopIfRunning();
      MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
      entry = null;
      active = false;
      secondaryActive = false;
      blockPos = null;
   }

   public static final void updateActive() {
      active = true;
   }

   public static final Unit resolveCannotReach(BloodEffigyTracker.PositionState positionState, String str) {
      INSTANCE.recordTrackedSet(positionState, "cannot reach the effigy");
      return Unit.INSTANCE;
   }

   static {
      BloodEffigyTracker.PositionState[] positionStates = new BloodEffigyTracker.PositionState[]{
         new BloodEffigyTracker.PositionState(new Vec3(240.5, 123.0, 118.5), 5),
         new BloodEffigyTracker.PositionState(new Vec3(235.5, 104.0, 147.5), 2),
         new BloodEffigyTracker.PositionState(new Vec3(262.5, 93.0, 94.5), 4),
         new BloodEffigyTracker.PositionState(new Vec3(293.5, 90.0, 134.5), 3),
         new BloodEffigyTracker.PositionState(new Vec3(193.5, 87.0, 119.5), 1),
         new BloodEffigyTracker.PositionState(new Vec3(150.5, 73.0, 95.5), 0)
      };
      innerArray = positionStates;
   }

   public static final class PositionState {
      public final Vec3 position;
      public final int count;
      public final BlockPos blockPos;

      public PositionState(Vec3 position2, int idx) {
         this.position = position2;
         this.count = 1 << idx;
         this.blockPos = BlockPos.containing(this.position);
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final int getCount() {
         return this.count;
      }

      public final BlockPos getBlockPos() {
         return this.blockPos;
      }
   }
}
