package zip.nebula.client.feature.mining;

import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.SortedSet;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.failsafes.detector.GuiOpenFailsafeFeature;
import zip.nebula.client.feature.failsafes.RotationFailsafeFeature;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockPredictionHelper;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
public final class BlockMiningController extends SubTaskBase {
   public static final BlockMiningController INSTANCE = new BlockMiningController();
   public static BlockPos blockPos;
   public static RotationHandle context;
   public static BlockMiningController.MiningSettings miningSettings;
   public static BlockPos blockPosPrimary;
   public static Instant startedAt;
   public static Block block;
   public static BlockPos blockPosSecondary;
   public static int tickCounter;
   public static boolean enabled;
   public static Vec3 vec;
   public static boolean enabledPrimary;
   public static boolean enabledSecondary;
   public static BlockPos blockPosFallback;
   public static boolean enabledFallback;
   public static boolean enabledExtra;
   public static float ratio = -1.0F;
   public static Instant startedAtPrimary = Instant.Companion.getDISTANT_PAST();
   public static int count;
   public static int tickCounterPrimary;
   public static int tickCounterSecondary;
   public static Instant startedAtSecondary;

   @Subscribe
   private void onPre(HandleKeybindsEvent.Pre pre) {
      if (this.isRunning()) {
         if (count > 0) {
            int idx = count;
            count = idx + -1;
         } else if (this.isReadyFallback()) {
            int index = tickCounter++;
            enabledFallback = true;
         } else {
            tickCounter = 0;
         }
      }
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         if (enabledSecondary) {
            blockPosPrimary = blockPos;
            startedAt = System.INSTANCE.now();
         }

         this.setRunning(false);
         block = null;
         tickCounter = 0;
         enabled = false;
         vec = null;
         enabledPrimary = false;
         enabledSecondary = false;
         blockPosFallback = blockPos;
         count = 0;
         tickCounterPrimary = 0;
         tickCounterSecondary = 0;
         ratio = -1.0F;
         enabledExtra = false;
         miningSettings = null;
         if (context != null) {
            context.processTarget();
         }

         context = null;
         super.stopTask();
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd5d20} ({@code Java_zip_nebula_client_lllIlIlllIIlllIlIIIIlIlIlIIIIIlIIIIIIllllIlIllIIllIIlIIIlllIlllI__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIlIlllIIlllIlIIIIlIlIlIIIIIlIIIIIIllllIlIllIIllIIlIIIlllIlllI}
    * @jniSymbol {@code IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII}
    */
   @Override
   public native void startTask(Object obj, Object obj2);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd5d20} ({@code Java_zip_nebula_client_lllIlIlllIIlllIlIIIIlIlIlIIIIIlIIIIIIllllIlIllIIllIIlIIIlllIlllI__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIlIlllIIlllIlIIIIlIlIlIIIIIlIIIIIIllllIlIllIIllIIlIIIlllIlllI}
    * @jniSymbol {@code IIllIlIIllllIlIIIlIIIlllIllllIlIlIlllllIIIllIllllIIIIllllIIIllIl}
    */
   public native void executeNativeBlockPos(BlockPos pos, BlockMiningController.MiningSettings miningSettings2);

   @Subscribe
   private void onPreAlt(PacketProcessEvent.Pre pre) {
      if (this.isRunning()
         && MiningStatsFetcher.INSTANCE.isEnabledNext()
         && pre.getPacket() instanceof ClientboundLevelParticlesPacket
         && Objects.equals(((ClientboundLevelParticlesPacket)pre.getPacket()).getParticle().getType(), ParticleTypes.CRIT.getType())) {
         Vec3 vec2 = new Vec3(
            ((ClientboundLevelParticlesPacket)pre.getPacket()).getX(),
            ((ClientboundLevelParticlesPacket)pre.getPacket()).getY(),
            ((ClientboundLevelParticlesPacket)pre.getPacket()).getZ()
         );
         if (!(WorldUtils.distanceFromBlockCenter(blockPos, vec2) > 0.71)) {
            Vec3[] vecs = new Vec3[]{
               vec2,
               vec2.add(-0.05, 0.0, 0.0),
               vec2.add(0.0, 0.0, -0.05),
               vec2.add(0.05, 0.0, 0.0),
               vec2.add(0.0, 0.0, 0.05),
               vec2.add(-0.05, 0.0, -0.05),
               vec2.add(-0.05, 0.0, 0.05),
               vec2.add(0.05, 0.0, -0.05),
               vec2.add(0.05, 0.0, 0.05)
            };
            Iterable iterable = CollectionsKt.listOf(vecs);
            Collection list = new ArrayList();

            for (Object item : iterable) {
               Vec3 vec3 = (Vec3)item;
               Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(vec3, MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer()));
               BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
                  RaycastUtil.INSTANCE,
                  MinecraftAccessor.getPlayer().getEyePosition(),
                  rotation,
                  miningSettings.getReach(),
                  false,
                  false,
                  false,
                  false,
                  null,
                  240,
                  null
               );
               Vec3 vec4 = RaycastUtil.INSTANCE.didHitBlock(blockHitResult, blockPos) ? blockHitResult.getLocation() : null;
               if (vec4 != null) {
                  Vec3 vec5 = vec4;
                  list.add(vec5);
               }
            }

            Iterable iterable2 = (List)list;
            list = new ArrayList();

            for (Object item2 : iterable2) {
               Vec3 vec6 = (Vec3)item2;
               if (this.canHandleVec(vec6)) {
                  list.add(item2);
               }
            }

            Iterable iterable3 = (List)list;
            Iterator it = iterable3.iterator();
            Object obj;
            if (!it.hasNext()) {
               obj = null;
            } else {
               Object item3 = it.next();
               if (!it.hasNext()) {
                  obj = item3;
               } else {
                  Vec3 vec7 = (Vec3)item3;
                  double distance = vec7.distanceTo(WorldUtils.centerOf(blockPos));

                  do {
                     Object item4 = it.next();
                     Vec3 vec8 = (Vec3)item4;
                     double distance2 = vec8.distanceTo(WorldUtils.centerOf(blockPos));
                     if (Double.compare(distance, distance2) > 0) {
                        item3 = item4;
                        distance = distance2;
                     }
                  } while (it.hasNext());

                  obj = item3;
               }
            }

            Vec3 vec9 = (Vec3)obj;
            if (vec9 != null && !enabledPrimary) {
               vec = vec9;
               enabledPrimary = true;
            }
         }
      }
   }

   private boolean canHandleBlockPos(BlockPos pos) {
      if (miningSettings.isInstaMine() && enabled) {
         return true;
      } else {
         BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos);
         if (!blockStateOrCached.isAir() && Objects.equals(blockStateOrCached.getBlock(), block)) {
            if (miningSettings.isMovement() && tickCounter > 0) {
               Rotation rotation = Rotation.Companion.applyWithDefaults(
                  Rotation.COMPANION,
                  pos,
                  miningSettings.getReach(),
                  null,
                  miningSettings.isClosestRotation(),
                  false,
                  false,
                  false,
                  false,
                  false,
                  false,
                  null,
                  2020,
                  null
               );
               if (rotation == null) {
                  NebulaChatLogger.logText("Target no longer reachable (movement drift)");
                  this.updateStatePrimary();
                  Runnable failCallback = miningSettings.getFailCallback();
                  if (failCallback != null) {
                     failCallback.run();
                  }

                  this.stopTask();
                  return false;
               }
            }

            SortedSet sortedSet = (SortedSet)MinecraftAccessor.getLevel().destructionProgress().get(pos.asLong());
            BlockDestructionProgress blockDestructionProgress = sortedSet != null ? (BlockDestructionProgress)CollectionsKt.lastOrNull(sortedSet) : null;
            float amount = blockDestructionProgress != null ? (float)blockDestructionProgress.getProgress() : -1.0F;
            if (amount != ratio) {
               ratio = amount;
               startedAtPrimary = System.INSTANCE.now();
            } else if (tickCounter > 10
               && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), startedAtPrimary), DurationKt.toDuration(3, DurationUnit.SECONDS))
                  > 0) {
               NebulaChatLogger.logText("Mining stuck, restarting");
               if (!miningSettings.isPacketMining()
                  || startedAtSecondary != null
                     && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), startedAtSecondary), DurationKt.toDuration(30, DurationUnit.SECONDS))
                        < 0) {
                  InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
               } else {
                  this.updateStatePrimary();
               }

               tickCounter = 0;
               ratio = -1.0F;
               startedAtPrimary = System.INSTANCE.now();
               count = 5;
            }

            return false;
         } else {
            if (!blockStateOrCached.isAir()) {
               blockPosSecondary = pos;
            }

            return true;
         }
      }
   }


   private boolean isReady() {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      Rotation rotationSecondary = Rotation.COMPANION.getRotationSecondary();
      BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
         RaycastUtil.INSTANCE, eyePosition, rotationSecondary, miningSettings.getReach(), false, false, false, false, null, 240, null
      );
      return (RaycastUtil.INSTANCE.didHitBlock(blockHitResult, blockPos)) && (RaycastUtil.raycastEntityByRotationDefault(RaycastUtil.INSTANCE, eyePosition, rotationSecondary, eyePosition.distanceTo(blockHitResult.getLocation()), null, 8, null) != null);
   }

   private boolean canHandleVec(Vec3 vec2) {
      return this.canHandleBlockPos(blockPos, vec2, miningSettings.getReach());
   }

   private boolean canHandleEnabled(boolean flag) {
      PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
      playerPhysicsSimulator.applyPlayer(MinecraftAccessor.getPlayer());
      playerPhysicsSimulator.setFactor(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null).getYaw());
      playerPhysicsSimulator.setInternalEnabled(!miningSettings.isSneak());
      playerPhysicsSimulator.setDirectEnabled(miningSettings.isSneak());
      playerPhysicsSimulator.setExtendedEnabled(false);
      float amount = flag ? 0.3F : -0.3F;
      byte sizeDp = 2;

      for (int i = 0; i < sizeDp; i++) {
         playerPhysicsSimulator.setSecondaryFactor(amount);
         playerPhysicsSimulator.setAlternateFactor(0.0F);
         playerPhysicsSimulator.processTargetExtended();
         if (playerPhysicsSimulator.getPosition().distanceTo(playerPhysicsSimulator.getPrimaryPosition()) <= 0.01) {
            return false;
         }

         if (!playerPhysicsSimulator.isEnabled()) {
            return false;
         }

         if (playerPhysicsSimulator.isPrimaryEnabled()) {
            return false;
         }
      }

      return true;
   }

   public final void applyHitResult(HitResult hitResult) {
      this.updateState();
      if (this.isRunning()
         && (
            (hitResult instanceof BlockHitResult) && (RaycastUtil.INSTANCE.didHitBlock(hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null, blockPos))
         )) {
         Runnable failCallback = miningSettings.getFailCallback();
         if (failCallback != null) {
            failCallback.run();
         }

         this.stopTask();
      }
   }

   public final boolean canHandleBlockPos(BlockPos pos, Vec3 vec2, double doubleVal) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      Rotation rotationAlt = Rotation.COMPANION.resolveRotationSecondary(vec2, eyePosition).getRotationAlt();
      return RaycastUtil.INSTANCE
         .didHitBlock(RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, eyePosition, rotationAlt, doubleVal, false, false, false, false, null, 240, null), pos);
   }

   public final void applyEnabled(boolean flag) {
      MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 124, null);
      if (flag) {
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null);
      }
   }

   public static final boolean matchesVec(Vec3 vec2, BlockPos pos, double doubleVal, Rotation rotation) {
      BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
         RaycastUtil.INSTANCE, vec2, rotation, miningSettings.getReach(), false, false, false, false, null, 240, null
      );
      Vec3 vec3 = blockHitResult.getLocation().subtract((double)pos.getX(), (double)pos.getY(), (double)pos.getZ());

      Pair pair = switch (blockHitResult.getDirection().getAxis()) {
         case X -> TuplesKt.to(vec3.y, vec3.z);
         case Y -> TuplesKt.to(vec3.x, vec3.z);
         default -> TuplesKt.to(vec3.x, vec3.y);
      };
      double value = ((Number)pair.component1()).doubleValue();
      double value2 = ((Number)pair.component2()).doubleValue();
      if (RaycastUtil.INSTANCE.didHitBlock(blockHitResult, pos)) {
         double[] doubleVals = new double[]{1.0 - value, value2, 1.0 - value2};
         if (ComparisonsKt.minOf(value, doubleVals) >= doubleVal) {
            return true;
         }
      }

      return false;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         if (this.canHandleBlockPos(blockPos)) {
            Runnable callback = miningSettings.getCallback();
            if (callback != null) {
               callback.run();
            }

            this.stopTask();
         }
      }
   }

   @Subscribe
   private void onStopped(MacroLifecycleEvent.Stopped stopped) {
      this.updateStatePrimary();
      enabledFallback = false;
      startedAtSecondary = null;
   }

   public final boolean isReadyPrimary() {
      if (enabledSecondary) {
         return true;
      } else {
         if (blockPosPrimary != null) {
            BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(blockPosPrimary);
            if (blockStateOrCached != null) {
               BlockState blockState = blockStateOrCached;
               if (startedAt == null) {
                  return false;
               }

               Instant instant = startedAt;
               if (!blockState.isAir()
                  && !Objects.equals(blockState.getBlock(), Blocks.BEDROCK)
                  && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), instant), DurationKt.toDuration(3, DurationUnit.SECONDS))
                     <= 0) {
                  return true;
               }

               blockPosPrimary = null;
               startedAt = null;
               return false;
            }
         }

         return false;
      }
   }


   public final boolean isEnabledFallback() {
      return enabledFallback;
   }

   private boolean isReadySecondary() {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      Vec3 vec2 = vec;
      if (vec2 != null && RaycastUtil.raycastEntityDefault(RaycastUtil.INSTANCE, eyePosition, vec2, null, 4, null) == null) {
         return true;
      } else {
         Rotation rotation = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            blockPos,
            miningSettings.getReach(),
            null,
            miningSettings.isClosestRotation(),
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            1956,
            null
         );
         if (rotation == null) {
            return false;
         } else {
            Rotation rotation2 = rotation;
            vec = RaycastUtil.raycastBlockByRotationDefault(
                  RaycastUtil.INSTANCE, eyePosition, rotation2, miningSettings.getReach(), false, false, false, false, null, 240, null
               )
               .getLocation();
            enabledPrimary = false;
            return true;
         }
      }
   }

   public final void updateState() {
      if (this.isRunning() || enabledFallback) {
         InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
         this.updateStatePrimary();
         enabledFallback = false;
      }
   }

   public static BlockAim computeBlockAim(
      BlockMiningController blockMiningController, BlockPos pos, Vec3 vec2, double doubleVal, Double doubleVal2, int idx, Object obj
   ) {
      if ((idx & 8) != 0) {
         doubleVal2 = null;
      }

      return blockMiningController.resolveBlockAimForBlockPos(pos, vec2, doubleVal, doubleVal2);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   private boolean canHandleRotation(Rotation rotation) {
      BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
         RaycastUtil.INSTANCE,
         MinecraftAccessor.getPlayer().getEyePosition(),
         rotation,
         RangesKt.coerceAtMost(miningSettings.getReach(), 4.5),
         false,
         false,
         false,
         false,
         null,
         248,
         null
      );
      if (!enabledSecondary && blockHitResult.getType() != HitResult.Type.BLOCK) {
         return false;
      } else if (enabledSecondary) {
         MinecraftAccessor.getLevel().addBreakingBlockEffect(blockHitResult.getBlockPos(), blockHitResult.getDirection());
         MinecraftAccessor.getPlayer().swing(InteractionHand.MAIN_HAND);
         return true;
      } else {
         float amount = Rotation.COMPANION.getRotationSecondary().computeDistance(rotation);
         if (amount <= miningSettings.getRotationDistanceThreshold()) {
            BlockPredictionHelper.sendPredictedAction(MinecraftAccessor.getLevel(), ((PredictiveAction) arg -> BlockMiningController.computePacket(blockHitResult, arg)));
            MinecraftAccessor.getLevel().addBreakingBlockEffect(blockHitResult.getBlockPos(), blockHitResult.getDirection());
            MinecraftAccessor.getPlayer().swing(InteractionHand.MAIN_HAND);
            enabledSecondary = true;
            return true;
         } else {
            return false;
         }
      }
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfd5d20}
    * JNI Export: {@code Java_zip_nebula_client_lllIlIlllIIlllIlIIIIlIlIlIIIIIlIIIIIIllllIlIllIIllIIlIIIlllIlllI__00024obliqa}
    * Original Class: {@code zip/nebula/client/lllIlIlllIIlllIlIIIIlIlIlIIIIIlIIIIIIllllIlIllIIllIIlIIIlllIlllI}
    */
   private static native void $obliqa();

   private Rotation getRotation() {
      if (!miningSettings.isPanePost()) {
         return null;
      } else {
         BlockPos pos = blockPos;
         if (!(WorldUtils.getBlockStateOrCached(pos).getBlock() instanceof IronBarsBlock)) {
            return null;
         } else {
            Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
            AABB bounds = new AABB(
               (double)pos.getX() + 0.4375,
               (double)pos.getY(),
               (double)pos.getZ() + 0.4375,
               (double)pos.getX() + 0.5625,
               (double)pos.getY() + 1.0,
               (double)pos.getZ() + 0.5625
            );
            AABB bounds2 = bounds.inflate(1.0E-4);
            Function1 callback = rotation -> BlockMiningController.matchesVecAlt(eyePosition, pos, bounds2, (Rotation) rotation);
            MouseGcdGrid mouseGcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
            if (mouseGcdGrid == null) {
               return null;
            } else {
               MouseGcdGrid mouseGcdGrid2 = mouseGcdGrid;
               return miningSettings.isClosestRotation()
                  ? MouseGcdGrid.searchBoxGridDefault(mouseGcdGrid2, bounds, eyePosition, Rotation.COMPANION.getRotationSecondary(), new HashSet(), 0, callback, 16, null)
                  : mouseGcdGrid2.sampleInteriorRotation(bounds, eyePosition, callback);
            }
         }
      }
   }

   public static final boolean matchesVecAlt(Vec3 vec2, BlockPos pos, AABB bounds, Rotation rotation) {
      BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
         RaycastUtil.INSTANCE, vec2, rotation, miningSettings.getReach(), false, false, false, false, null, 240, null
      );
      return RaycastUtil.INSTANCE.didHitBlock(blockHitResult, pos) && bounds.contains(blockHitResult.getLocation());
   }

   public static final Packet computePacket(BlockHitResult blockHitResult, int idx) {
      return new ServerboundPlayerActionPacket(Action.START_DESTROY_BLOCK, blockHitResult.getBlockPos(), blockHitResult.getDirection(), idx);
   }

   public final BlockPos getBlockPos() {
      return blockPos;
   }

   private Rotation getRotationPrimary() {
      Double inset = miningSettings.getInset();
      if (inset != null) {
         double value = inset;
         BlockPos pos = blockPos;
         Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
         Function1 callback = rotation -> BlockMiningController.matchesVec(eyePosition, pos, value, (Rotation) rotation);
         MouseGcdGrid mouseGcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
         return mouseGcdGrid != null
            ? MouseGcdGrid.searchBoxGridDefault(mouseGcdGrid, new AABB(pos), eyePosition, Rotation.COMPANION.getRotationSecondary(), new HashSet(), 0, callback, 16, null)
            : null;
      } else {
         return null;
      }
   }

   public void applyBlockPos(BlockPos pos, BlockMiningController.MiningSettings miningSettings2) {
      if (this.isRunning() && Objects.equals(pos, blockPos)) {
         miningSettings = miningSettings2;
      } else {
         this.executeNativeBlockPos(pos, miningSettings2);
      }
   }

   private void updateStatePrimary() {
      if (enabledSecondary) {
         ClientPacketListener connection = MinecraftAccessor.getInstance().getConnection();
         if (connection != null) {
            connection.send(new ServerboundPlayerActionPacket(Action.ABORT_DESTROY_BLOCK, blockPos, Direction.DOWN));
         }

         enabledSecondary = false;
      }
   }

   public static void processBlockMiningController(BlockMiningController blockMiningController, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      blockMiningController.applyEnabled(flag);
   }

   private boolean isReadyFallback() {
      boolean flag = false;
      if (vec == null) {
         Vec3 point = miningSettings.getPoint();
         if (point != null) {
            Vec3 vec2 = point;
            point = this.canHandleVec(vec2) ? vec2 : null;
         } else {
            point = null;
         }

         vec = point;
      } else if (!this.canHandleVec(vec)) {
         NebulaChatLogger.logText("Changing corner");
         vec = null;
         enabledPrimary = false;
      }

      Rotation rotation;
      label303: {
         if (vec != null) {
            Vec3 vec3 = vec;
            rotation = Rotation.Companion.invokeWithDefaults(Rotation.COMPANION, vec3, null, 2, null).getRotationAlt();
            if (rotation != null) {
               break label303;
            }
         }

         rotation = this.getRotation();
         if (rotation == null) {
            rotation = this.getRotationPrimary();
            if (rotation == null) {
               rotation = Rotation.Companion.applyWithDefaults(
                  Rotation.COMPANION,
                  blockPos,
                  miningSettings.getReach(),
                  null,
                  miningSettings.isClosestRotation(),
                  false,
                  false,
                  false,
                  false,
                  !miningSettings.isClosestRotation(),
                  false,
                  null,
                  1764,
                  null
               );
            }
         }

         Rotation rotation2 = rotation;
         if (rotation2 != null) {
            vec = RaycastUtil.raycastBlockByRotationDefault(
                  RaycastUtil.INSTANCE,
                  MinecraftAccessor.getPlayer().getEyePosition(),
                  rotation2,
                  miningSettings.getReach(),
                  false,
                  false,
                  false,
                  false,
                  null,
                  240,
                  null
               )
               .getLocation();
            rotation = rotation2;
         } else {
            if (!miningSettings.isForceRotation()) {
               NebulaChatLogger.logText("No rotation found");
               Runnable failCallback = miningSettings.getFailCallback();
               if (failCallback != null) {
                  failCallback.run();
               }

               this.stopTask();
               return true;
            }

            rotation = Rotation.Companion.invokeWithDefaults(
               Rotation.COMPANION, WorldUtils.centerOf(blockPos), null, 2, null
            );
         }
      }

      Rotation rotation3 = rotation;
      if (!RaycastUtil.INSTANCE
         .didHitBlock(
            RaycastUtil.raycastBlockByRotationDefault(
               RaycastUtil.INSTANCE,
               MinecraftAccessor.getPlayer().getEyePosition(),
               rotation3,
               miningSettings.getReach(),
               false,
               false,
               false,
               false,
               null,
               240,
               null
            ),
            blockPos
         )) {
         NebulaChatLogger.logText("Can't reach");
         Runnable failCallback2 = miningSettings.getFailCallback();
         if (failCallback2 != null) {
            failCallback2.run();
         }

         this.stopTask();
         return true;
      } else {
         boolean matched = miningSettings.isPacketMining()
            && (
               startedAtSecondary == null
                  || KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), startedAtSecondary), DurationKt.toDuration(30, DurationUnit.SECONDS))
                     >= 0
            );
         if (MinecraftAccessor.getInstance().hitResult instanceof EntityHitResult) {
            Entity entity = ((EntityHitResult)MinecraftAccessor.getInstance().hitResult).getEntity();
            if (entity instanceof LivingEntity && HypixelMobTracker.isTrackableMobDefault(HypixelMobTracker.INSTANCE, (LivingEntity)entity, null, 1, null)) {
               NebulaChatLogger.logText("Entity on the way");
               this.updateState();
               if (!enabledExtra) {
                  InputController.INSTANCE.clickKey(MinecraftAccessor.getInstance().options.keyAttack);
               }

               enabledExtra = !enabledExtra;
               return false;
            }
         }

         if (!matched && this.isReady() && !this.isReadySecondary()) {
            tickCounterSecondary++;
            if (tickCounterSecondary >= 5) {
               NebulaChatLogger.logText("Entity out of reach in the way, skipping block");
               this.updateState();
               Runnable failCallback3 = miningSettings.getFailCallback();
               if (failCallback3 != null) {
                  failCallback3.run();
               }

               this.stopTask();
               return true;
            }
         } else {
            tickCounterSecondary = 0;
         }

         if (blockPosFallback != null) {
            BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(blockPosFallback);
            if (blockStateOrCached.isAir() || Objects.equals(blockStateOrCached.getBlock(), Blocks.BEDROCK)) {
               blockPosFallback = null;
            }
         }

         boolean matched2;
         label269: {
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            matched2 = ((hitResult instanceof BlockHitResult) && (RaycastUtil.INSTANCE.didHitBlock(hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null, blockPos)));
            if (blockPosFallback != null) {
               HitResult hitResult2 = MinecraftAccessor.getInstance().hitResult;
               if ((hitResult2 instanceof BlockHitResult) && (RaycastUtil.INSTANCE.didHitBlock(hitResult2 instanceof BlockHitResult ? (BlockHitResult)hitResult2 : null, blockPosFallback))) {
                  flag = true;
                  break label269;
               }
            }

            flag = false;
         }

         boolean matched3 = flag;
         boolean matched4 = matched2 || matched3;
         context = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            this.resolveBlockAimForBlockPos(blockPos, vec, miningSettings.getReach(), enabledPrimary ? 0.05 : null),
            new AimSettings(miningSettings.getRotationDurationModifier()),
            false,
            4,
            null
         );
         boolean matched5 = matched ? this.canHandleRotation(rotation3) : this.canHandleEnabledPrimary(matched4);
         Boolean boolVal = miningSettings.isMovement() ? this.getFlag() : false;
         if (boolVal == null) {
            return false;
         } else {
            MovementController.OverrideClientInput.setOverridesDefault(
               MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, miningSettings.isSneak(), null, 95, null
            );
            if (!boolVal
               && !RaycastUtil.INSTANCE
                  .didHitBlock(
                     RaycastUtil.raycastBlockByRotationDefault(
                        RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), rotation3, 4.5, false, false, false, false, null, 240, null
                     ),
                     blockPos
                  )) {
               NebulaChatLogger.logText("Changing corner because can't reach");
               tickCounterPrimary++;
               if (tickCounterPrimary >= 40) {
                  NebulaChatLogger.logText("Target unreachable for too long");
                  Runnable failCallback4 = miningSettings.getFailCallback();
                  if (failCallback4 != null) {
                     failCallback4.run();
                  }

                  this.stopTask();
                  return true;
               }

               vec = null;
               enabledPrimary = false;
            } else {
               tickCounterPrimary = 0;
            }

            if (boolVal && MinecraftAccessor.getPlayer().horizontalCollision) {
               Rotation rotation4 = Rotation.Companion.applyWithDefaults(
                  Rotation.COMPANION,
                  blockPos,
                  miningSettings.getReach(),
                  null,
                  miningSettings.isClosestRotation(),
                  false,
                  false,
                  false,
                  false,
                  false,
                  false,
                  null,
                  2020,
                  null
               );
               if (rotation4 == null) {
                  NebulaChatLogger.logText("Target unreachable after collision");
                  this.updateStatePrimary();
                  Runnable failCallback5 = miningSettings.getFailCallback();
                  if (failCallback5 != null) {
                     failCallback5.run();
                  }

                  this.stopTask();
                  return true;
               }

               if (vec != null && !this.canHandleVec(vec)) {
                  NebulaChatLogger.logText("Changing corner after collision");
                  vec = null;
                  enabledPrimary = false;
               }
            }

            return matched5;
         }
      }
   }

   private Boolean getFlag() {
      double distance = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec);
      double value = RangesKt.coerceAtMost(miningSettings.getReach(), 4.5);
      boolean flag = false;
      if (distance > value - 0.2) {
         boolean matched = this.canHandleEnabled(true);
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, matched, false, null, null, null, null, null, 124, null);
         if (matched) {
            flag = true;
         }
      } else if (distance < 1.0) {
         boolean matched2 = this.canHandleEnabled(false);
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, false, matched2, null, null, null, null, null, 124, null);
         if (matched2) {
            flag = true;
         }
      } else {
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, false, false, null, null, null, null, null, 124, null);
      }

      if (!flag && distance > value) {
         NebulaChatLogger.logText("Can't reach");
         Runnable failCallback = miningSettings.getFailCallback();
         if (failCallback != null) {
            failCallback.run();
         }

         this.stopTask();
         return null;
      } else {
         return flag;
      }
   }

   public final BlockAim resolveBlockAimForBlockPos(BlockPos pos, Vec3 vec2, double doubleVal, Double doubleVal2) {
      return new BlockAim(pos, vec2, doubleVal, doubleVal2);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.isRunning() && vec != null) {
         WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            render3DEvent,
            AABB.ofSize(vec, 0.05, 0.05, 0.05),
            ColorUtil.withAlpha(Color.red, 55),
            ColorUtil.withAlpha(Color.red, 120),
            0.0,
            false,
            false,
            24,
            null
         );
      }
   }

   @Subscribe
   private void onFailsafeTriggerEvent(FailsafeTriggerEvent failsafeTriggerEvent) {
      if ((this.isRunning() || enabledFallback) && MacroLifecycleManager.INSTANCE.hasState()) {
         if (failsafeTriggerEvent.getDetector() instanceof RotationFailsafeFeature || failsafeTriggerEvent.getDetector() instanceof GuiOpenFailsafeFeature) {
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> BlockMiningController.processContext(failsafeTriggerEvent)));
         }
      }
   }

   private boolean canHandleEnabledPrimary(boolean flag) {
      boolean matched;
      if (flag) {
         InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
         matched = true;
      } else {
         InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
         matched = false;
      }

      return matched;
   }

   @Subscribe
   private void onSend(PacketEvent.Send send) {
      Packet packet = send.getPacket();
      if (packet instanceof ServerboundPlayerActionPacket) {
         ServerboundPlayerActionPacket serverboundPlayerActionPacket = (packet instanceof ServerboundPlayerActionPacket ? (ServerboundPlayerActionPacket)packet : null);
         if (this.isRunning() && !send.isCancelled() && serverboundPlayerActionPacket.getAction() == Action.START_DESTROY_BLOCK && Objects.equals(serverboundPlayerActionPacket.getPos(), blockPos)) {
            enabled = true;
         }
      }
   }

   public static final void processContext(FailsafeTriggerEvent failsafeTriggerEvent) {
      if (!failsafeTriggerEvent.isCancelled() && MacroLifecycleManager.INSTANCE.hasState()) {
         NebulaChatLogger.processTextSecondary("Disabling packet mining due to failsafe.");
         INSTANCE.stopTask();
         INSTANCE.updateState();
         startedAtSecondary = System.INSTANCE.now();
      }
   }

   public static final class MiningSettings {
      public final boolean instaMine;
      public final double reach;
      public final boolean movement;
      public final boolean sneak;
      public final boolean packetMining;
      public final float rotationDistanceThreshold;
      public final boolean forceRotation;
      public final boolean closestRotation;
      public final double rotationDurationModifier;
      public final Runnable callback;
      public final Runnable failCallback;
      public final boolean panePost;
      public final Vec3 point;
      public final Double inset;
      public static final int COUNT = 8;

      public final boolean isPacketMining() {
         return this.packetMining;
      }

      public final boolean isMovement() {
         return this.movement;
      }

      public final double getReach() {
         return this.reach;
      }

      public final Double getInset() {
         return this.inset;
      }

      public final Runnable getCallback() {
         return this.callback;
      }

      public final boolean isSneak() {
         return this.sneak;
      }

      public final boolean isPanePost() {
         return this.panePost;
      }

      public final BlockMiningController.MiningSettings computeMiningSettings(
         boolean flag,
         double doubleVal,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         float floatVal,
         boolean flag5,
         boolean flag6,
         double doubleVal2,
         Runnable task,
         Runnable task2,
         boolean flag7,
         Vec3 vec2,
         Double doubleVal3
      ) {
         return new BlockMiningController.MiningSettings(flag, doubleVal, flag2, flag3, flag4, floatVal, flag5, flag6, doubleVal2, task, task2, flag7, vec2, doubleVal3);
      }

      public final Runnable getFailCallback() {
         return this.failCallback;
      }

      public final float getRotationDistanceThreshold() {
         return this.rotationDistanceThreshold;
      }

      public MiningSettings(
         boolean instaMine2,
         double reach2,
         boolean movement2,
         boolean sneak2,
         boolean packetMining2,
         float rotationDistanceThreshold2,
         boolean forceRotation2,
         boolean closestRotation2,
         double rotationDurationModifier2,
         Runnable callback2,
         Runnable failCallback2,
         boolean panePost2,
         Vec3 point2,
         Double inset2
      ) {
         this.instaMine = instaMine2;
         this.reach = reach2;
         this.movement = movement2;
         this.sneak = sneak2;
         this.packetMining = packetMining2;
         this.rotationDistanceThreshold = rotationDistanceThreshold2;
         this.forceRotation = forceRotation2;
         this.closestRotation = closestRotation2;
         this.rotationDurationModifier = rotationDurationModifier2;
         this.callback = callback2;
         this.failCallback = failCallback2;
         this.panePost = panePost2;
         this.point = point2;
         this.inset = inset2;
      }

      public MiningSettings(
         boolean flag,
         double doubleVal,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         float floatVal,
         boolean flag5,
         boolean flag6,
         double doubleVal2,
         Runnable task,
         Runnable task2,
         boolean flag7,
         Vec3 vec2,
         Double doubleVal3,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            flag = false;
         }

         if ((idx & 2) != 0) {
            doubleVal = 4.5;
         }

         if ((idx & 4) != 0) {
            flag2 = false;
         }

         if ((idx & 8) != 0) {
            flag3 = false;
         }

         if ((idx & 16) != 0) {
            flag4 = false;
         }

         if ((idx & 32) != 0) {
            floatVal = 10.0F;
         }

         if ((idx & 64) != 0) {
            flag5 = false;
         }

         if ((idx & 128) != 0) {
            flag6 = false;
         }

         if ((idx & 256) != 0) {
            doubleVal2 = 1.0;
         }

         if ((idx & 512) != 0) {
            task = null;
         }

         if ((idx & 1024) != 0) {
            task2 = null;
         }

         if ((idx & 2048) != 0) {
            flag7 = false;
         }

         if ((idx & 4096) != 0) {
            vec2 = null;
         }

         if ((idx & 8192) != 0) {
            doubleVal3 = null;
         }

         this(flag, doubleVal, flag2, flag3, flag4, floatVal, flag5, flag6, doubleVal2, task, task2, flag7, vec2, doubleVal3);
      }

      public MiningSettings() {
         this(false, 0.0, false, false, false, 0.0F, false, false, 0.0, null, null, false, null, null, 16383, null);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof BlockMiningController.MiningSettings)) {
            return false;
         } else {
            BlockMiningController.MiningSettings miningSettings2 = (BlockMiningController.MiningSettings)other;
            if (this.instaMine != miningSettings2.instaMine) {
               return false;
            } else if (Double.compare(this.reach, miningSettings2.reach) != 0) {
               return false;
            } else if (this.movement != miningSettings2.movement) {
               return false;
            } else if (this.sneak != miningSettings2.sneak) {
               return false;
            } else if (this.packetMining != miningSettings2.packetMining) {
               return false;
            } else if (Float.compare(this.rotationDistanceThreshold, miningSettings2.rotationDistanceThreshold) != 0) {
               return false;
            } else if (this.forceRotation != miningSettings2.forceRotation) {
               return false;
            } else if (this.closestRotation != miningSettings2.closestRotation) {
               return false;
            } else if (Double.compare(this.rotationDurationModifier, miningSettings2.rotationDurationModifier) != 0) {
               return false;
            } else if (!Objects.equals(this.callback, miningSettings2.callback)) {
               return false;
            } else if (!Objects.equals(this.failCallback, miningSettings2.failCallback)) {
               return false;
            } else if (this.panePost != miningSettings2.panePost) {
               return false;
            } else {
               return (Objects.equals(this.point, miningSettings2.point)) && (Intrinsics.areEqual(this.inset, miningSettings2.inset));
            }
         }
      }

      @Override
      public String toString() {
         Double inset2 = this.inset;
         Vec3 point2 = this.point;
         boolean panePost2 = this.panePost;
         Runnable failCallback2 = this.failCallback;
         Runnable callback2 = this.callback;
         double rotationDurationModifier2 = this.rotationDurationModifier;
         boolean closestRotation2 = this.closestRotation;
         boolean forceRotation2 = this.forceRotation;
         float rotationDistanceThreshold2 = this.rotationDistanceThreshold;
         boolean packetMining2 = this.packetMining;
         boolean sneak2 = this.sneak;
         boolean movement2 = this.movement;
         double reach2 = this.reach;
         boolean instaMine2 = this.instaMine;
         return "MiningSettings(instaMine="
            + instaMine2
            + ", reach="
            + reach2
            + ", movement="
            + movement2
            + ", sneak="
            + sneak2
            + ", packetMining="
            + packetMining2
            + ", rotationDistanceThreshold="
            + rotationDistanceThreshold2
            + ", forceRotation="
            + forceRotation2
            + ", closestRotation="
            + closestRotation2
            + ", rotationDurationModifier="
            + rotationDurationModifier2
            + ", callback="
            + callback2
            + ", failCallback="
            + failCallback2
            + ", panePost="
            + panePost2
            + ", point="
            + point2
            + ", inset="
            + inset2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.instaMine);
         idx = idx * 31 + Double.hashCode(this.reach);
         idx = idx * 31 + Boolean.hashCode(this.movement);
         idx = idx * 31 + Boolean.hashCode(this.sneak);
         idx = idx * 31 + Boolean.hashCode(this.packetMining);
         idx = idx * 31 + Float.hashCode(this.rotationDistanceThreshold);
         idx = idx * 31 + Boolean.hashCode(this.forceRotation);
         idx = idx * 31 + Boolean.hashCode(this.closestRotation);
         idx = idx * 31 + Double.hashCode(this.rotationDurationModifier);
         idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
         idx = idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
         idx = idx * 31 + Boolean.hashCode(this.panePost);
         idx = idx * 31 + (this.point == null ? 0 : this.point.hashCode());
         return idx * 31 + (this.inset == null ? 0 : this.inset.hashCode());
      }

      public final boolean isClosestRotation() {
         return this.closestRotation;
      }

      public final double getRotationDurationModifier() {
         return this.rotationDurationModifier;
      }

      public final Vec3 getPoint() {
         return this.point;
      }

      public static BlockMiningController.MiningSettings copyWithDefaults(
         BlockMiningController.MiningSettings miningSettings2,
         boolean flag,
         double doubleVal,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         float floatVal,
         boolean flag5,
         boolean flag6,
         double doubleVal2,
         Runnable task,
         Runnable task2,
         boolean flag7,
         Vec3 vec2,
         Double doubleVal3,
         int idx,
         Object obj
      ) {
         if ((idx & 1) != 0) {
            flag = miningSettings2.instaMine;
         }

         if ((idx & 2) != 0) {
            doubleVal = miningSettings2.reach;
         }

         if ((idx & 4) != 0) {
            flag2 = miningSettings2.movement;
         }

         if ((idx & 8) != 0) {
            flag3 = miningSettings2.sneak;
         }

         if ((idx & 16) != 0) {
            flag4 = miningSettings2.packetMining;
         }

         if ((idx & 32) != 0) {
            floatVal = miningSettings2.rotationDistanceThreshold;
         }

         if ((idx & 64) != 0) {
            flag5 = miningSettings2.forceRotation;
         }

         if ((idx & 128) != 0) {
            flag6 = miningSettings2.closestRotation;
         }

         if ((idx & 256) != 0) {
            doubleVal2 = miningSettings2.rotationDurationModifier;
         }

         if ((idx & 512) != 0) {
            task = miningSettings2.callback;
         }

         if ((idx & 1024) != 0) {
            task2 = miningSettings2.failCallback;
         }

         if ((idx & 2048) != 0) {
            flag7 = miningSettings2.panePost;
         }

         if ((idx & 4096) != 0) {
            vec2 = miningSettings2.point;
         }

         if ((idx & 8192) != 0) {
            doubleVal3 = miningSettings2.inset;
         }

         return miningSettings2.computeMiningSettings(flag, doubleVal, flag2, flag3, flag4, floatVal, flag5, flag6, doubleVal2, task, task2, flag7, vec2, doubleVal3);
      }

      public final boolean isInstaMine() {
         return this.instaMine;
      }

      public final boolean isForceRotation() {
         return this.forceRotation;
      }
   
      public MiningSettings(Runnable task, Runnable task2) {
         this(false, 0.0, false, false, false, 0.0F, false, false, 0.0, task, task2, false, (Vec3) null, (Double) null, 14847, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MiningSettings(double doubleVal, boolean flag, boolean flag2, boolean flag3, float floatVal, boolean flag4, double doubleVal2) {
         this(false, doubleVal, flag, flag2, flag3, floatVal, false, flag4, doubleVal2, (Runnable) null, (Runnable) null, false, (Vec3) null, (Double) null, 15937, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MiningSettings(boolean flag, double doubleVal, double doubleVal2, Runnable task, Runnable task2) {
         this(flag, doubleVal, false, false, false, 0.0F, false, false, doubleVal2, task, task2, false, (Vec3) null, (Double) null, 14588, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MiningSettings(double doubleVal, boolean flag, double doubleVal2, Runnable task, Runnable task2) {
         this(false, doubleVal, false, false, false, 0.0F, false, flag, doubleVal2, task, task2, false, (Vec3) null, (Double) null, 14461, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MiningSettings(double doubleVal, boolean flag) {
         this(false, doubleVal, false, false, flag, 0.0F, false, false, 0.0, (Runnable) null, (Runnable) null, false, (Vec3) null, (Double) null, 16365, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MiningSettings(boolean flag, double doubleVal, Runnable task, Runnable task2) {
         this(false, 0.0, false, false, false, 0.0F, false, flag, doubleVal, task, task2, false, (Vec3) null, (Double) null, 14463, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MiningSettings(double doubleVal, double doubleVal2) {
         this(false, doubleVal, false, false, false, 0.0F, false, false, doubleVal2, (Runnable) null, (Runnable) null, false, (Vec3) null, (Double) null, 16125, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MiningSettings(double doubleVal, double doubleVal2, Runnable task, Runnable task2) {
         this(false, doubleVal, false, false, false, 0.0F, false, false, doubleVal2, task, task2, false, (Vec3) null, (Double) null, 14589, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MiningSettings(double doubleVal, boolean flag, double doubleVal2, boolean flag2) {
         this(false, doubleVal, false, flag, false, 0.0F, false, false, doubleVal2, (Runnable) null, (Runnable) null, flag2, (Vec3) null, (Double) null, 14069, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MiningSettings(double doubleVal) {
         this(false, doubleVal, false, false, false, 0.0F, false, false, 0.0, (Runnable) null, (Runnable) null, false, (Vec3) null, (Double) null, 16381, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   
}
