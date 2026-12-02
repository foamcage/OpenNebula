package zip.nebula.client.feature.dungeonsolvers.puzzle;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.mixins.world.MixinMultiPlayerGameMode;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.world.BlockPredictionHelper;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.core.BlockPos;
public abstract class ShortbowEtherwarpSolver {
   public static final ShortbowEtherwarpSolver.Companion COMPANION;
   public final LinkedHashMap pendingShots;
   public BlockPos pendingWarpBlock;
   public final HashMap shotAttempts;
   public final CooldownTimer shotCooldown;
   public final CooldownTimer warpTimeout;
   public ShortbowEtherwarpSolver.CachedPlan cachedPlan;
   public Integer savedHotbarSlot;
   public boolean controlsActive;
   public Object rotationTargetKey;
   public Rotation rotationAngles;
   public boolean rotationInFlight;
   public boolean rotationCompleted;
   public int rotationEpoch;
   public static final int STABILITY;

   private void executeEtherwarp(ShortbowEtherwarpSolver.SolverAction.EtherwarpAction etherwarpAction) {
      if (this.ensureHotbarItemSelected(((kotlin.jvm.functions.Function1) stack -> ShortbowEtherwarpSolver.isEtherwarpItemPredicate((ItemStack) stack)))) {
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null);
         if (MovementController.INSTANCE.isMovementLocked() && MinecraftAccessor.getPlayer().isShiftKeyDown()) {
            if (!this.isAutoModeEnabled() || this.ensureAimedAt(new ShortbowEtherwarpSolver.WarpKey(etherwarpAction.getTargetBlock()), etherwarpAction.getAimRotation())) {
               Rotation rotation = this.isAutoModeEnabled() ? Rotation.COMPANION.getRotationSecondary() : etherwarpAction.getAimRotation();
               Vec3 vec = MinecraftAccessor.getPlayer()
                  .position()
                  .add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer(), null, 1, null), 0.0);
               if (!RaycastUtil.canEtherwarpToBlockDefault(RaycastUtil.INSTANCE, rotation, etherwarpAction.getTargetBlock(), vec, 0.0F, 8, null)) {
                  this.cachedPlan = null;
                  this.cancelRotation();
               } else {
                  this.pendingWarpBlock = etherwarpAction.getTargetBlock();
                  this.warpTimeout.reset();
                  this.triggerUseItem(rotation);
               }
            }
         }
      }
   }

   public final void saveOriginalHotbarSlot() {
      if (this.savedHotbarSlot == null) {
         this.savedHotbarSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
      }

      this.controlsActive = true;
      BlockPos pendingWarpBlock2 = this.pendingWarpBlock;
      if (pendingWarpBlock2 != null) {
         this.preAimNextAction(this.resolveAction(WorldUtils.offsetFromCorner(pendingWarpBlock2, 0.5, 1.0, 0.5), SetsKt.emptySet()));
      } else if (this.pendingShots.isEmpty()) {
         MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
         ShortbowEtherwarpSolver.SolverAction solverAction = this.resolveAction(MinecraftAccessor.getPlayer().position(), SetsKt.emptySet());
         switch ((Object) (solverAction)) {
            case null -> {
      this.cancelRotation();
            }
            case zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver.SolverAction.ShootAction _ -> {
      this.executeShoot((ShortbowEtherwarpSolver.SolverAction.ShootAction)solverAction);
            }
            case zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver.SolverAction.EtherwarpAction _ -> {
      this.executeEtherwarp((ShortbowEtherwarpSolver.SolverAction.EtherwarpAction)solverAction);
            }
            case zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver.SolverAction.AbortAction _ -> {
      this.logDebugMessage(((ShortbowEtherwarpSolver.SolverAction.AbortAction)solverAction).getReason());
            }
            default -> {
      throw new NoWhenBranchMatchedException();
            }
         }
      } else {
         Set set = CollectionsKt.toSet(this.pendingShots.keySet());
         ShortbowEtherwarpSolver.SolverAction solverAction2 = this.resolveAction(MinecraftAccessor.getPlayer().position(), set);
         if (solverAction2 instanceof ShortbowEtherwarpSolver.SolverAction.ShootAction && this.shouldWaitBeforeShot(set, (ShortbowEtherwarpSolver.SolverAction.ShootAction)solverAction2)) {
            this.executeShoot((ShortbowEtherwarpSolver.SolverAction.ShootAction)solverAction2);
         } else {
            this.preAimNextAction(solverAction2);
         }
      }
   }

   public abstract void logDebugMessage(String str);

   private void triggerUseItem(Rotation rotation) {
      if (this.isAutoModeEnabled()) {
         InputController.INSTANCE.rightClick();
      } else {
         COMPANION.sendUseItemPacket(rotation);
      }
   }

   public static final Integer invokeMergeCounter(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   public abstract boolean isTargetValid(Object obj);

   public static final boolean isShortbowPredicate(ItemStack stack) {
      return COMPANION.isShortbow(stack);
   }

   private void executeShoot(ShortbowEtherwarpSolver.SolverAction.ShootAction shootAction) {
      if (this.ensureHotbarItemSelected(((kotlin.jvm.functions.Function1) stack -> ShortbowEtherwarpSolver.isShortbowPredicate((ItemStack) stack)))) {
         if (MinecraftAccessor.getPlayer().onGround()
            && !MovementController.INSTANCE.isMovementLocked()
            && !MinecraftAccessor.getPlayer().isShiftKeyDown()) {
            this.shotCooldown.setBaseDuration(DurationKt.toDuration(this.getSwapDelayMs(), DurationUnit.MILLISECONDS));
            if (CooldownTimer.hasElapsedWithDefaults(this.shotCooldown, false, 1, null)) {
               if (!this.isAutoModeEnabled() || this.ensureAimedAt(shootAction.getTargetKey(), shootAction.getAimRotation())) {
                  Rotation rotation = this.isAutoModeEnabled() ? Rotation.COMPANION.getRotationSecondary() : shootAction.getAimRotation();
                  if (!(Boolean)shootAction.getLineOfSightCheck().invoke(MinecraftAccessor.getPlayer().getEyePosition(), rotation)) {
                     this.cachedPlan = null;
                     this.cancelRotation();
                  } else {
                     Map pendingShots2 = this.pendingShots;
                     Object targetKey = shootAction.getTargetKey();
                     CooldownTimer cooldownTimer = new CooldownTimer(DurationKt.toDuration(shootAction.getDistance() / 2.5 * 50.0 + (double)this.getShootDelayMs(), DurationUnit.MILLISECONDS));
                     pendingShots2.put(targetKey, cooldownTimer);
                     this.shotAttempts.merge(shootAction.getTargetKey(), 1, ((java.util.function.BiFunction) (arg, obj) -> ShortbowEtherwarpSolver.invokeMergeCounter(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)));
                     this.cachedPlan = null;
                     this.shotCooldown.reset();
                     this.triggerUseItem(rotation);
                  }
               }
            }
         }
      }
   }

   public abstract boolean isAutoModeEnabled();

   public final void clearExpiredTarget() {
      if (this.pendingWarpBlock != null && CooldownTimer.hasElapsedWithDefaults(this.warpTimeout, false, 1, null)) {
         this.logDebugMessage("No etherwarp confirmation within two seconds");
      } else {
         for (Entry entry : ((Iterable<java.util.Map.Entry>)(CollectionsKt.toList(this.pendingShots.entrySet())))) {
            Object key = entry.getKey();
            CooldownTimer value = (CooldownTimer)entry.getValue();
            if (this.isTargetValid(key)) {
               this.markTargetCompleted(key);
            } else if (CooldownTimer.hasElapsedWithDefaults(value, false, 1, null)) {
               Integer intVal = (Integer)this.shotAttempts.get(key);
               if ((intVal != null ? intVal : 0) >= 3) {
                  this.logDebugMessage("No hit confirmation after 3 shots");
                  return;
               }

               this.pendingShots.remove(key);
               this.cachedPlan = null;
            }
         }
      }
   }

   public final void markTargetCompleted(Object obj) {
      if (this.pendingShots.remove(obj) != null) {
         this.shotAttempts.remove(obj);
         this.cachedPlan = null;
         this.onTargetShot(obj);
      }
   }

   private void preAimNextAction(ShortbowEtherwarpSolver.SolverAction solverAction) {
      if (this.isAutoModeEnabled()) {
         switch ((Object) (solverAction)) {
            case zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver.SolverAction.ShootAction _ -> {
      this.ensureAimedAt(((ShortbowEtherwarpSolver.SolverAction.ShootAction)solverAction).getTargetKey(), ((ShortbowEtherwarpSolver.SolverAction.ShootAction)solverAction).getAimRotation());
            }
            case zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver.SolverAction.EtherwarpAction _ -> {
      this.ensureAimedAt(
                  new ShortbowEtherwarpSolver.WarpKey(((ShortbowEtherwarpSolver.SolverAction.EtherwarpAction)solverAction).getTargetBlock()),
                  ((ShortbowEtherwarpSolver.SolverAction.EtherwarpAction)solverAction).getAimRotation()
               );
            }
            case null, default -> {}
         }
      }
   }

   public static void releaseControlsDefault(ShortbowEtherwarpSolver shortbowEtherwarpSolver, boolean flag, int idx, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: releaseControls");
      } else {
         if ((idx & 1) != 0) {
            flag = true;
         }

         shortbowEtherwarpSolver.resetSolver(flag);
      }
   }


   public static final void onRotationComplete(int idx, ShortbowEtherwarpSolver shortbowEtherwarpSolver) {
      if (idx == shortbowEtherwarpSolver.rotationEpoch) {
         shortbowEtherwarpSolver.rotationCompleted = true;
         shortbowEtherwarpSolver.rotationInFlight = false;
      }
   }

   public abstract double getAimSpeed();

   public abstract ShortbowEtherwarpSolver.SolverAction selectNextTarget(Vec3 vec, Set set);

   private void cancelRotation() {
      if (this.rotationInFlight) {
         RotationController.INSTANCE.stopTask();
      }

      this.rotationInFlight = false;
      this.rotationTargetKey = null;
      this.rotationAngles = null;
      this.rotationCompleted = false;
      int idx = this.rotationEpoch++;
   }

   public final BowStats getHeldBowType() {
      ItemStack mainHandItem = MinecraftAccessor.getPlayer().getMainHandItem();
      ItemStack stack = COMPANION.isShortbow(mainHandItem) ? mainHandItem : null;
      if (stack == null) {
         Iterable intRange = new IntRange(0, 8);
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
         Iterator it = intRange.iterator();

         while (it.hasNext()) {
            int idx = ((IntIterator)it).nextInt();
            list.add(MinecraftAccessor.getPlayer().getInventory().getItem(idx));
         }

         intRange = (List)list;
         Iterator it2 = intRange.iterator();

         stack = null;
         while (it2.hasNext()) {

            Object obj = it2.next();
            ItemStack stack2 = (ItemStack)obj;
            if (COMPANION.isShortbow(stack2)) {
               stack = (ItemStack)obj;
               break;
            }
         }

         if (stack == null) {
            return null;
         }
      }

      ItemStack stack3 = stack;
      return BowStats.COMPANION.resolveBowStatsForLabel(SkyBlockItemUtils.resolveText(stack3));
   }

   public abstract Object getCurrentTargetKey();

   public abstract int getShootDelayMs();

   public static final boolean isEtherwarpItemPredicate(ItemStack stack) {
      return COMPANION.isEtherwarpWeapon(stack);
   }

   public ShortbowEtherwarpSolver() {
      super();
      this.pendingShots = new LinkedHashMap();
      this.shotAttempts = new HashMap();
      this.shotCooldown = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
      this.warpTimeout = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
   }

   static {
      COMPANION = new ShortbowEtherwarpSolver.Companion(null);
      STABILITY = 8;
   }

   public abstract int getSwapDelayMs();

   public final void validateCurrentAim() {
      if (this.pendingWarpBlock != null) {
         BlockPos pendingWarpBlock2 = this.pendingWarpBlock;
         if (!Objects.equals(MinecraftAccessor.getPlayer().blockPosition(), pendingWarpBlock2.above())) {
            this.logDebugMessage("Etherwarp landed at an unexpected position");
         } else {
            this.pendingWarpBlock = null;
            this.cachedPlan = null;
         }
      }
   }

   private boolean ensureAimedAt(Object obj, Rotation rotation) {
      if (!Objects.equals(this.rotationTargetKey, obj)) {
         this.cancelRotation();
         this.rotationTargetKey = obj;
      } else {
         boolean flag;
         if (this.rotationAngles != null) {
            Rotation rotationAngles2 = this.rotationAngles;
            flag = rotationAngles2.computeDistance(rotation) > 0.25F;
         } else {
            flag = false;
         }

         if (flag) {
            this.rotationAngles = rotation;
            this.rotationCompleted = false;
            int idx = this.rotationEpoch++;
         }
      }

      Rotation rotationAngles3 = this.rotationAngles;
      if (this.rotationAngles == null) {
         this.rotationAngles = rotation;
         rotationAngles3 = rotation;
      }

      Rotation rotation2 = rotationAngles3;
      if (this.rotationCompleted) {
         return true;
      } else if (RotationController.INSTANCE.isRunning() && !this.rotationInFlight) {
         return false;
      } else {
         int rotationEpoch2 = this.rotationEpoch;
         this.rotationInFlight = true;
         RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ExactAim(rotation2),
            new AimSettings(this.getAimSpeed() * 0.3, false, ((Runnable) () -> ShortbowEtherwarpSolver.onRotationCancelled(rotationEpoch2, this)), ((Runnable) () -> ShortbowEtherwarpSolver.onRotationComplete(rotationEpoch2, this))),
            false,
            4,
            null
         );
         return false;
      }
   }

   public final void resetSolver(boolean flag) {
      this.cancelRotation();
      if (this.controlsActive) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         this.controlsActive = false;
      }

      Integer savedHotbarSlot2 = this.savedHotbarSlot;
      this.savedHotbarSlot = null;
      if (flag
         && savedHotbarSlot2 != null
         && MinecraftAccessor.getPlayer() != null
         && (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != savedHotbarSlot2 || DungeonSwapQueue.INSTANCE.isEntry())) {
         DungeonSwapQueue.invokeWithDefaults(DungeonSwapQueue.INSTANCE, savedHotbarSlot2, null, 2, null);
      }
   }

   public void onTargetShot(Object obj) {
   }

   private ShortbowEtherwarpSolver.SolverAction resolveAction(Vec3 vec, Set set) {
      BlockPos pos = BlockPos.containing(vec);
      Object currentTargetKey = this.getCurrentTargetKey();
      if (this.cachedPlan != null) {
         ShortbowEtherwarpSolver.CachedPlan cachedPlan2 = this.cachedPlan;
         if (Objects.equals(cachedPlan2.getPlayerBlock(), pos)
            && Objects.equals(cachedPlan2.getExcludedTargets(), set)
            && Objects.equals(cachedPlan2.getSolverState(), currentTargetKey)) {
            return cachedPlan2.getAction();
         }
      }

      ShortbowEtherwarpSolver.SolverAction solverAction = this.selectNextTarget(vec, set);
      this.cachedPlan = new ShortbowEtherwarpSolver.CachedPlan(pos, set, currentTargetKey, solverAction);
      return solverAction;
   }

   private boolean ensureHotbarItemSelected(Function1 callback) {
      if ((Boolean)callback.invoke(MinecraftAccessor.getPlayer().getInventory().getSelectedItem())) {
         return true;
      } else {
         Iterable intRange = new IntRange(0, 8);
         Iterator it = intRange.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               int idx = ((Number)item).intValue();
               if (!(Boolean)callback.invoke(MinecraftAccessor.getPlayer().getInventory().getItem(idx))) {
                  continue;
               }

               obj = item;
               break;
            }

         Integer intVal = (Integer)obj;
         if (intVal == null) {
            this.logDebugMessage("You need a shortbow and an etherwarp AOTV or AOTE in your hotbar");
            return false;
         } else {
            DungeonSwapQueue.invokeWithDefaults(DungeonSwapQueue.INSTANCE, intVal, null, 2, null);
            return false;
         }
      }
   }

   public static final void onRotationCancelled(int idx, ShortbowEtherwarpSolver shortbowEtherwarpSolver) {
      if (idx == shortbowEtherwarpSolver.rotationEpoch) {
         shortbowEtherwarpSolver.rotationInFlight = false;
         shortbowEtherwarpSolver.cancelRotation();
      }
   }

   public boolean shouldWaitBeforeShot(Set set, ShortbowEtherwarpSolver.SolverAction.ShootAction shootAction) {
      return false;
   }


   public static final class CachedPlan {
      public final BlockPos playerBlock;
      public final Set excludedTargets;
      public final Object solverState;
      public final ShortbowEtherwarpSolver.SolverAction action;

      public CachedPlan(BlockPos playerBlock2, Set excludedTargets2, Object solverState2, ShortbowEtherwarpSolver.SolverAction action2) {
         this.playerBlock = playerBlock2;
         this.excludedTargets = excludedTargets2;
         this.solverState = solverState2;
         this.action = action2;
      }

      public final BlockPos getPlayerBlock() {
         return this.playerBlock;
      }

      public final Set getExcludedTargets() {
         return this.excludedTargets;
      }

      public final Object getSolverState() {
         return this.solverState;
      }

      public final ShortbowEtherwarpSolver.SolverAction getAction() {
         return this.action;
      }
   }

   public interface SolverAction {
      public static final class EtherwarpAction implements ShortbowEtherwarpSolver.SolverAction {
         public final BlockPos targetBlock;
         public final Rotation aimRotation;
         @JvmField
         public static final int STABILITY = 8;

         public EtherwarpAction(BlockPos targetBlock2, Rotation aimRotation2) {
            this.targetBlock = targetBlock2;
            this.aimRotation = aimRotation2;
         }

         public final BlockPos getTargetBlock() {
            return this.targetBlock;
         }

         public final Rotation getAimRotation() {
            return this.aimRotation;
         }
      }

      public static final class ShootAction implements ShortbowEtherwarpSolver.SolverAction {
         public final Object targetKey;
         public final Rotation aimRotation;
         public final double distance;
         public final Function2 lineOfSightCheck;
         @JvmField
         public static final int STABILITY = 8;

         public ShootAction(Object targetKey2, Rotation aimRotation2, double distance2, Function2 lineOfSightCheck2) {
            this.targetKey = targetKey2;
            this.aimRotation = aimRotation2;
            this.distance = distance2;
            this.lineOfSightCheck = lineOfSightCheck2;
         }

         public final Object getTargetKey() {
            return this.targetKey;
         }

         public final Rotation getAimRotation() {
            return this.aimRotation;
         }

         public final double getDistance() {
            return this.distance;
         }

         public final Function2 getLineOfSightCheck() {
            return this.lineOfSightCheck;
         }
      }

      public static final class AbortAction implements ShortbowEtherwarpSolver.SolverAction {
         public final String reason;

         public AbortAction(String reason2) {
            this.reason = reason2;
         }

         public final String getReason() {
            return this.reason;
         }
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final boolean isStandingOnBlock(Vec3 vec, BlockPos pos) {
         return Objects.equals(BlockPos.containing(vec), pos.above()) && Math.abs(vec.y - ((double)pos.getY() + 1.0)) < 0.05;
      }

      public final void sendUseItemPacket(Rotation rotation) {
         ((MixinMultiPlayerGameMode)MinecraftAccessor.getInstance().gameMode).invokeEnsureHasSentCarriedItem();
         BlockPredictionHelper.sendPredictedAction(MinecraftAccessor.getLevel(), ((PredictiveAction) arg -> ShortbowEtherwarpSolver.Companion.createUseItemPacket(rotation, arg)));
      }

      public final boolean isShortbow(ItemStack stack) {
         if (!stack.isEmpty()) {
            if (Objects.equals(SkyBlockItemUtils.resolveText(stack), "TERMINATOR") || Objects.equals(SkyBlockItemUtils.resolveText(stack), "JUJU_SHORTBOW")) {
               return true;
            }

            Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  String str = (String)obj;
                  if (NebulaRuntime.parseTextSecondary(str).contains("Shortbow")) {
                     flag = true;
                     break;
                  }
               }
            }

            if (flag) {
               return true;
            }
         }

         return false;
      }

      public final boolean isEtherwarpWeapon(ItemStack stack) {
         if (!stack.isEmpty()
            && (
               Objects.equals(SkyBlockItemUtils.resolveText(stack), "ASPECT_OF_THE_VOID")
                  || Objects.equals(SkyBlockItemUtils.resolveText(stack), "ASPECT_OF_THE_END")
            )) {
            CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
            if ((compoundTag != null) && (compoundTag.getIntOr("ethermerge", 0) == 1)) {
               return true;
            }
         }

         return false;
      }

      public static final Packet createUseItemPacket(Rotation rotation, int idx) {
         return new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, idx, rotation.getYaw(), rotation.getPitch());
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public static final class WarpKey {
      public final BlockPos spot;

      public WarpKey(BlockPos spot2) {
         this.spot = spot2;
      }

      @Override
      public String toString() {
         return "WarpKey(spot=" + this.spot + ")";
      }

      @Override
      public int hashCode() {
         return this.spot.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ShortbowEtherwarpSolver.WarpKey)) {
            return false;
         } else {
            ShortbowEtherwarpSolver.WarpKey warpKey = (ShortbowEtherwarpSolver.WarpKey)other;
            return Objects.equals(this.spot, warpKey.spot);
         }
      }
   }

}
