package zip.nebula.client.feature.dungeonutils.route;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.DungeonBatDetectedEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.event.RenderEvents.RenderTickStartEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.SecretClickedEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.SecretCollectedEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.qol.action.ZeroPingEtherwarpFeature;
import zip.nebula.client.feature.routes.engine.MovementRecordingCodec;
import zip.nebula.client.mixins.accessor.MinecraftAccessor;
import zip.nebula.client.mixins.world.MixinLocalPlayer;
import zip.nebula.client.mixins.world.MixinMultiPlayerGameMode;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockPredictionHelper;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.dungeonutils.qol.DungeonTunnelValidator;
import zip.nebula.client.feature.dungeonutils.qol.MovementPhysicsSimulator;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomTravelController;
import zip.nebula.client.feature.dungeonutils.room.DungeonSplitsFeature;
import zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerDungeonNode;
import zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerFeature;
import zip.nebula.client.feature.dungeonutils.secret.DungeonSecretKind;
import zip.nebula.client.feature.dungeonutils.secret.EtherwarpDungeonNode;
import zip.nebula.client.feature.dungeonutils.secret.SecretAuraFeature;
public final class DungeonRouteExecutor {
   public static final DungeonRouteExecutor INSTANCE = new DungeonRouteExecutor();
   public static boolean active;
   public static BlockPos blockPos;
   public static int count;
   public static boolean secondaryActive;
   public static int secondaryCount;
   public static boolean altActive;
   public static final DungeonRouteExecutor.SecretGateLatch secretGateLatch = new DungeonRouteExecutor.SecretGateLatch();
   public static boolean fallbackActive;
   public static boolean extraActive;
   public static boolean auxActive;
   public static boolean extendedActive;
   public static final Set trackedSet = new LinkedHashSet();
   public static boolean deferredActive;
   public static DungeonRouteExecutor.RouteStepScheduler routeStepScheduler;
   public static boolean pendingActive;
   public static DungeonNode dungeonNode;
   public static boolean cachedActive;
   public static MovementPhysicsSimulator movementPhysicsSimulator;
   public static double AMOUNT = Double.POSITIVE_INFINITY;
   public static int altCount;
   public static boolean latestActive;
   public static boolean previousActive;
   public static BlockPos secondaryBlockPos;
   public static Vec3 position;
   public static DungeonRouteExecutor.PositionState entry;
   public static boolean nextActive;
   public static boolean primaryActive;
   public static DungeonTunnelValidator dungeonTunnelValidator;
   public static Rotation rotation;
   public static int fallbackCount;

   public static final boolean matchesBlockPos(BlockPos pos) {
      return WorldUtils.getLoadedBlockState(pos).isAir();
   }

   private boolean canHandleEnabled(boolean flag, BlockPos pos, boolean flag2) {
      if (!this.shouldSecretGate() || !this.shouldExecutorReady()) {
         return false;
      } else if (flag && ((MinecraftAccessor)zip.nebula.client.util.player.MinecraftAccessor.getInstance()).getMissTime() > 0) {
         return false;
      } else if (!flag && zip.nebula.client.util.player.MinecraftAccessor.getInstance().gameMode.isDestroying()) {
         return false;
      } else {
         ((MinecraftAccessor)zip.nebula.client.util.player.MinecraftAccessor.getInstance()).invokePick(1.0F);
         if (zip.nebula.client.util.player.MinecraftAccessor.getInstance().hitResult == null) {
            return false;
         } else {
            if (pos != null) {
               HitResult hitResult = zip.nebula.client.util.player.MinecraftAccessor.getInstance().hitResult;
               BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null;
               if (!(hitResult instanceof BlockHitResult)) {
                  return false;
               }

               BlockHitResult blockHitResult2 = blockHitResult;
               if (blockHitResult2.getType() != HitResult.Type.BLOCK || !Objects.equals(blockHitResult2.getBlockPos(), pos)) {
                  return false;
               }
            }

            if (flag2) {
               HitResult hitResult2 = zip.nebula.client.util.player.MinecraftAccessor.getInstance().hitResult;
               BlockHitResult blockHitResult3 = hitResult2 instanceof BlockHitResult ? (BlockHitResult)hitResult2 : null;
               if (!(hitResult2 instanceof BlockHitResult)) {
                  return false;
               }

               BlockHitResult blockHitResult4 = blockHitResult3;
               if (blockHitResult4.getType() != HitResult.Type.BLOCK
                  || !SecretAuraFeature.INSTANCE.matchesBlockPos(blockHitResult4.getBlockPos(), WorldUtils.getBlockStateOrCached(blockHitResult4.getBlockPos()))) {
                  return false;
               }
            }

            secretGateLatch.updateEnabled();
            fallbackActive = true;
            if (flag) {
               InputController.INSTANCE.leftClick();
            } else {
               InputController.INSTANCE.rightClick();
            }

            return true;
         }
      }
   }

   private void updateSecretReceived() {
      NebulaChatLogger.logText("Secret Received");
      int idx = secondaryCount++;
   }

   @Subscribe(
      priority = 2147483646
   )
   public final void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
      this.updateExtraActive(startAttack);
   }

   private boolean canHandleDungeonNode(DungeonNode dungeonNode2) {
      if (RoutesFeature.INSTANCE.getRequireStartNode() && !dungeonNode2.isStart()) {
         RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(dungeonNode2.getPos());
         if (routesContext == null) {
            return true;
         } else {
            RoutesFeature.RoutesContext routesContext2 = routesContext;
            if (!trackedSet.contains(routesContext2.getName())) {
               Iterable worldNodesList = routesContext2.getWorldNodesList();
               boolean flag;
               if (worldNodesList instanceof Collection && ((Collection)worldNodesList).isEmpty()) {
                  flag = true;
               } else {
                  Iterator it = worldNodesList.iterator();

                  flag = true;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     DungeonNode dungeonNode3 = (DungeonNode)obj;
                     if (dungeonNode3.isStart()) {
                        flag = false;
                        break;
                     }
                  }
               }

               if (!flag) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return true;
      }
   }

   public static final void updateDungeonNode(EtherwarpDungeonNode etherwarpDungeonNode) {
      if (dungeonNode == etherwarpDungeonNode) {
         latestActive = false;
      }
   }

   public static final void updateDungeonRoutes(RotateDungeonNode rotateDungeonNode) {
      if (dungeonNode == rotateDungeonNode) {
         NebulaChatLogger.processTextSecondary("Dungeon Routes", "Can't see the target block");
         INSTANCE.updateActive();
      }
   }

   public static boolean invokeWithDefaults(DungeonRouteExecutor dungeonRouteExecutor, boolean flag, BlockPos pos, boolean flag2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         pos = null;
      }

      if ((idx & 4) != 0) {
         flag2 = false;
      }

      return dungeonRouteExecutor.canHandleEnabled(flag, pos, flag2);
   }

   private void updateWalkDungeon(WalkDungeonNode walkDungeonNode) {
      LocalPlayer player = zip.nebula.client.util.player.MinecraftAccessor.getPlayer();
      cachedActive = true;
      MovementPhysicsSimulator movementPhysicsSimulator2 = movementPhysicsSimulator;
      if (movementPhysicsSimulator == null) {
         MovementPhysicsSimulator movementPhysicsSimulator3;
         try {
            movementPhysicsSimulator3 = new MovementPhysicsSimulator(
               MovementPhysicsSimulator.COMPANION
                  .resolvePosition(WorldUtils.centerOf(walkDungeonNode.getPos()), walkDungeonNode.getDistance(), player.position(), player.getYRot(), walkDungeonNode.getDirection()),
               walkDungeonNode.getDirection(),
               WorldUtils.centerOf(walkDungeonNode.getPos())
            );
            movementPhysicsSimulator = movementPhysicsSimulator3;
            AMOUNT = Double.POSITIVE_INFINITY;
            altCount = player.tickCount;
         } catch (IllegalArgumentException ex) {
            String message = ex.getMessage();
            if (message == null) {
               message = "Invalid Walk node";
            }

            NebulaChatLogger.processTextSecondary("Dungeon Routes", message);
            this.updateActive();
            return;
         }

         movementPhysicsSimulator2 = movementPhysicsSimulator3;
      }

      MovementPhysicsSimulator movementPhysicsSimulator4 = movementPhysicsSimulator2;
      PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(zip.nebula.client.util.player.MinecraftAccessor.getLevel(), player);
      playerPhysicsSimulator.applyPlayer(player);
      MovementPhysicsSimulator.StateSnapshot stateSnapshot = new MovementPhysicsSimulator.StateSnapshot(playerPhysicsSimulator, player);
      double value = movementPhysicsSimulator4.resolveSecondaryPosition(stateSnapshot);
      if (value < AMOUNT - 0.005) {
         AMOUNT = value;
         altCount = player.tickCount;
      }

      if (movementPhysicsSimulator4.canHandleEntry(stateSnapshot)) {
         player.setSprinting(false);
         MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
         this.updateSecretGate(walkDungeonNode);
      } else if (player.tickCount - altCount > 60) {
         NebulaChatLogger.processTextSecondary("Dungeon Routes", "Walk node could not reach its distance and stop");
         this.updateActive();
      } else {
         MovementPhysicsSimulator.Input input = movementPhysicsSimulator4.resolveAltItems(stateSnapshot);
         if (input != null) {
            MovementPhysicsSimulator.Input input2 = stateSnapshot.resolveLocalPlayer(input);
            ((MixinLocalPlayer)player).nebulaClient$setSprintTriggerTime(0);
            if (!input2.isSprint()) {
               player.setSprinting(false);
            }

            MovementController.OverrideClientInput.setExclusiveInputsDefault(
               MovementController.OverrideClientInput.INSTANCE,
               input2.getForward() > 0,
               input2.getForward() < 0,
               input2.getStrafe() > 0,
               input2.getStrafe() < 0,
               false,
               input2.isSneak(),
               input2.isSprint(),
               16,
               null
            );
         }
      }
   }

   private void updateNextActive() {
      if (nextActive) {
         RotationController.INSTANCE.stopTask();
      }

      nextActive = false;
      entry = null;
   }

   private void updateDungeonNode(DungeonNode dungeonNode2, String str, boolean flag) {
      if (!DungeonRouteExecutor.WitherBladeHelper.INSTANCE.matchesEntries(zip.nebula.client.util.player.MinecraftAccessor.getPlayer().getInventory().getSelectedItem(), str)) {
         Integer intVal = DungeonRouteExecutor.WitherBladeHelper.INSTANCE.resolveCount(str);
         if (intVal == null) {
            NebulaChatLogger.processTextSecondary("Dungeon Routes", "Couldn't find \"" + str + "\" in your hotbar");
            this.updateActive();
            return;
         }

         int idx = intVal;
         if (!this.shouldSecretGate() || !DungeonSwapQueue.INSTANCE.shouldPendingQueue(idx)) {
            return;
         }
      }

      if (invokeWithDefaults(this, flag, null, dungeonNode2 instanceof RightClickItemDungeonNode && ((RightClickItemDungeonNode)dungeonNode2).isAwaitSecret() && !deferredActive, 2, null)) {
         this.updateSecretGate(dungeonNode2);
      }
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   public final void onStartAttackAlt(ClickInteractionEvent.StartAttack startAttack) {
      this.updateExtraActiveSecondary(startAttack);
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   public final void onContinueAttack(ClickInteractionEvent.ContinueAttack continueAttack) {
      this.updateExtraActiveSecondary(continueAttack);
   }

   private void updateSecretGate(DungeonNode dungeonNode2) {
      secretGateLatch.setCount(RoutesFeature.INSTANCE.getActionDelay().intValue() + dungeonNode2.getNextDelay());
      this.updateMovementPhysics();
      DungeonRoomTravelController.INSTANCE.canHandleDungeonNode(dungeonNode2);
   }

   public final boolean isActive() {
      return active;
   }

   public final boolean isExtendedActive() {
      return extendedActive && dungeonNode instanceof MovementRecorderDungeonNode;
   }

   private boolean shouldSecretGate() {
      if (!secretGateLatch.isEnabled()
         && zip.nebula.client.util.player.MinecraftAccessor.getInstance().gui.overlay() == null
         && zip.nebula.client.util.player.MinecraftAccessor.getInstance().gui.screen() == null
         && !zip.nebula.client.util.player.MinecraftAccessor.getPlayer().isHandsBusy()
         && !zip.nebula.client.util.player.MinecraftAccessor.getPlayer().isUsingItem()
         && InputController.INSTANCE.getClickCount(zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyAttack) == 0
         && InputController.INSTANCE.getClickCount(zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyUse) == 0) {
         Object[] keyHotbarSlots = zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyHotbarSlots;
         int idx = 0;

         boolean flag;
         label47: {
            for (int i = keyHotbarSlots.length; idx < i; idx++) {
               Object obj = keyHotbarSlots[idx];
               KeyMapping keyMapping = (KeyMapping)obj;
               if (InputController.INSTANCE.getClickCount(keyMapping) > 0) {
                  flag = false;
                  break label47;
               }
            }

            flag = true;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   private boolean shouldDungeonNode(BlockPos pos) {
      label204:
      if (dungeonNode == null) {
         Vec3 vec = RoutesFeature.INSTANCE.getZpew() ? ZeroPingEtherwarpFeature.INSTANCE.getPosition() : null;
         if (vec != null) {
            DungeonNode dungeonNode2 = this.resolveDungeonNode(WorldUtils.toBlockPos(vec), 0);
            if (dungeonNode2 != null && dungeonNode2 instanceof EtherwarpDungeonNode) {
               dungeonNode = dungeonNode2;
               position = vec;
               blockPos = WorldUtils.toBlockPos(vec);
               count = 1;
               break label204;
            }
         }

         dungeonNode = this.resolveDungeonNode(pos, count);
         if (dungeonNode == null) {
            if (count == 0) {
               secondaryActive = false;
            }

            if (cachedActive) {
               MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
               cachedActive = false;
            }

            return false;
         }

         int idx = count++;
      }

      extraActive = true;
      if (this.shouldDungeonNode()) {
         auxActive = true;
      }

      if (!extendedActive) {
         DungeonNode dungeonNode3 = dungeonNode;
         if (!this.canHandleDungeonNode(dungeonNode3)) {
            return false;
         }

         boolean flag = dungeonNode3.isManual()
            || dungeonNode3.isChain() && !secondaryActive
            || dungeonNode3.getSecretCounter() > secondaryCount
            || dungeonNode3.isAwaitBat() && !altActive;
         if (flag && InputController.INSTANCE.getClickCount(zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyAttack) <= 0) {
            return false;
         }

         if (flag) {
            InputController.INSTANCE.setClickCount(zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyAttack, 0);
            deferredActive = dungeonNode3 instanceof RightClickItemDungeonNode && ((RightClickItemDungeonNode)dungeonNode3).isAwaitSecret();
         }

         secondaryActive = true;
         secondaryCount = 0;
         altActive = false;
         extendedActive = true;
         if (dungeonNode3.isStart()) {
            this.updateDungeonNodeExtra(dungeonNode3);
            DungeonRoomNameUtil entryAlt = DungeonSplitsFeature.INSTANCE.getEntryAlt();
            if (entryAlt != null) {
               DungeonRoomNameUtil dungeonRoomNameUtil = entryAlt;
               DungeonRoomTravelController.INSTANCE.pruneSecondaryActive(dungeonRoomNameUtil);
            }
         }
      }

      if (dungeonNode instanceof MovementRecorderDungeonNode) {
         this.updatePendingActive((MovementRecorderDungeonNode)dungeonNode);
         return false;
      } else {
         DungeonNode dungeonNode4 = dungeonNode;
         if ((
               (dungeonNode4 instanceof RightClickItemDungeonNode) && ((dungeonNode4 instanceof RightClickItemDungeonNode ? (RightClickItemDungeonNode)dungeonNode4 : null).isAwaitSecret())
            )
            && !deferredActive
            && InputController.INSTANCE.getClickCount(zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyAttack) > 0) {
            InputController.INSTANCE.setClickCount(zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyAttack, 0);
            deferredActive = true;
         }

         if (InputController.INSTANCE.getClickCount(zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyAttack) <= 0
            && InputController.INSTANCE.getClickCount(zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyUse) <= 0) {
            DungeonNode dungeonNode5 = dungeonNode;
            switch ((Object) (dungeonNode5)) {
               case zip.nebula.client.feature.dungeonutils.secret.EtherwarpDungeonNode _ -> {
      EtherwarpDungeonNode etherwarpDungeonNode = (EtherwarpDungeonNode)dungeonNode5;
      Vec3 vec2 = position;
      if (position == null) {
                     vec2 = zip.nebula.client.util.player.MinecraftAccessor.getPlayer().position();
                  }
      this.updateSecondaryBlock(etherwarpDungeonNode, vec2);
               }
               case zip.nebula.client.feature.dungeonutils.route.RotateDungeonNode _ -> {
      this.updatePreviousActive((RotateDungeonNode)dungeonNode5);
               }
               case zip.nebula.client.feature.dungeonutils.route.LeftClickItemDungeonNode _ -> {
      this.updateDungeonNode(dungeonNode5, ((LeftClickItemDungeonNode)dungeonNode5).getItemName(), true);
               }
               case zip.nebula.client.feature.dungeonutils.route.RightClickItemDungeonNode _ -> {
      this.updateDungeonNode(dungeonNode5, ((RightClickItemDungeonNode)dungeonNode5).getItemName(), false);
               }
               case zip.nebula.client.feature.dungeonutils.route.WalkDungeonNode _ -> {
      this.updateWalkDungeon((WalkDungeonNode)dungeonNode5);
               }
               case zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerDungeonNode _ -> {
      this.updateDungeonBreaker((DungeonBreakerDungeonNode)dungeonNode5);
               }
               case zip.nebula.client.feature.dungeonutils.route.ChatDungeonNode _ -> {
      this.updateChatDungeon((ChatDungeonNode)dungeonNode5);
               }
               case zip.nebula.client.feature.dungeonutils.route.SwapItemDungeonNode _ -> {
      this.updateSwapItem((SwapItemDungeonNode)dungeonNode5);
               }
               case zip.nebula.client.feature.dungeonutils.route.MovementRecorderDungeonNode _ -> {
      this.updatePendingActive((MovementRecorderDungeonNode)dungeonNode5);
               }
               case null, default -> {
      throw new NoWhenBranchMatchedException();
               }
            }

            return dungeonNode == null && !active && !DungeonRoomTravelController.INSTANCE.isSecondaryActive();
         } else {
            return false;
         }
      }
   }

   public final boolean isDungeonNode() {
      if (this.isExtendedActive()) {
         DungeonNode dungeonNode2 = dungeonNode;
         if ((dungeonNode2 instanceof MovementRecorderDungeonNode) && ((dungeonNode2 instanceof MovementRecorderDungeonNode ? (MovementRecorderDungeonNode)dungeonNode2 : null).isRecordRotation())) {
            return true;
         }
      }

      return false;
   }

   public static final void updateDungeonNodeAlt(RotateDungeonNode rotateDungeonNode) {
      if (dungeonNode == rotateDungeonNode) {
         previousActive = true;
      }
   }

   private void updatePreviousActive(RotateDungeonNode rotateDungeonNode) {
      if (!previousActive) {
         if (!latestActive) {
            if (RotationController.INSTANCE.isStateSecondary()) {
               return;
            }

            latestActive = true;
            if (rotateDungeonNode.getRotation() == null && rotateDungeonNode.getTargetPos() == null) {
               NebulaChatLogger.processTextSecondary("Dungeon Routes", "This Rotate node has no rotation or target block");
               this.updateActive();
               return;
            }

            Rotation rotation2 = rotateDungeonNode.getRotation();
            RotationTarget rotationTarget;
            if (rotation2 != null) {
               Rotation rotation3 = rotation2;
               rotationTarget = new ExactAim(rotation3);
            } else {
               BlockPos targetPos = rotateDungeonNode.getTargetPos();
               if (Rotation.Companion.applyWithDefaults(
                     Rotation.COMPANION, targetPos, 10.0, null, false, false, false, false, false, false, false, null, 2044, null
                  )
                  == null) {
                  NebulaChatLogger.processTextSecondary("Dungeon Routes", "Can't see the target block");
                  INSTANCE.updateActive();
                  return;
               }

               rotationTarget = new BlockAim(targetPos, 10.0);
            }

            RotationTarget rotationTarget2 = rotationTarget;
            RotationController.invokeWithDefaults(
               RotationController.INSTANCE,
               rotationTarget2,
               new AimSettings(RoutesFeature.INSTANCE.getRotationDurationMultiplier().doubleValue() * 0.3, false, ((Runnable) () -> DungeonRouteExecutor.updateDungeonRoutes(rotateDungeonNode)), ((Runnable) () -> DungeonRouteExecutor.updateDungeonNodeAlt(rotateDungeonNode))),
               false,
               4,
               null
            );
         }

         if (!previousActive) {
            return;
         }
      }

      this.updateSecretGate(rotateDungeonNode);
   }

   @Subscribe(
      priority = 2147483646
   )
   public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      this.updateExtraActive(startUseItem);
   }

   @Subscribe
   public final void onSecretCollectedEvent(SecretCollectedEvent secretCollectedEvent) {
      if (DungeonBossPhaseTracker.INSTANCE.isActive() && RoutesFeature.INSTANCE.getEnabled() && secretCollectedEvent.getType() == DungeonSecretKind.ITEM) {
         LocalPlayer player = zip.nebula.client.util.player.MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            Integer collectorId = secretCollectedEvent.getCollectorId();
            int id = player2.getId();
            if (collectorId != null && collectorId == id && !(player2.position().distanceTo(secretCollectedEvent.getPos()) > 16.0)) {
               this.updateSecretReceived();
            }
         }
      }
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   public final void onSend(PacketEvent.Send send) {
      if (!send.isCancelled()) {
         Packet packet = send.getPacket();

         boolean flag = switch ((Object) (packet)) {
         case ServerboundUseItemPacket _ -> true;
         case ServerboundUseItemOnPacket _ -> true;
         case ServerboundAttackPacket _ -> true;
         case ServerboundInteractPacket _ -> true;
         case ServerboundSwingPacket _ -> true;
         case ServerboundPlayerActionPacket _ -> ((ServerboundPlayerActionPacket)packet).getAction() == Action.START_DESTROY_BLOCK;
         case null, default -> false;
      };
         if (flag) {
            secretGateLatch.updateEnabled();
         }
      }
   }

   @Subscribe
   public final void onRender2DEvent(Render2DEvent render2DEvent) {
      if (zip.nebula.client.util.player.MinecraftAccessor.getPlayer() != null
         && RoutesFeature.INSTANCE.getEnabled()
         && !DungeonRouteEditorManager.INSTANCE.isActive()
         && !DungeonRouteRecorder.INSTANCE.isEntry()
         && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
         && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.UNKNOWN
         && (!DungeonBossPhaseTracker.INSTANCE.isActive() || DungeonBossPhaseTracker.INSTANCE.getSecondaryUi() != null)) {
         if (!active) {
            ScreenTitleManager.INSTANCE.removeTitle(this);
         } else {
            RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(zip.nebula.client.util.player.MinecraftAccessor.getPlayer().blockPosition());
            if (routesContext == null) {
               ScreenTitleManager.INSTANCE.removeTitle(this);
            } else {
               RoutesFeature.RoutesContext routesContext2 = routesContext;
               Iterable worldNodesList = routesContext2.getWorldNodesList();
               Collection list = new ArrayList();

               for (Object item : worldNodesList) {
                  DungeonNode dungeonNode2 = (DungeonNode)item;
                  if (WorldUtils.distanceFromCorner(dungeonNode2.getPos(), zip.nebula.client.util.player.MinecraftAccessor.getPlayer().position()) < 5.0) {
                     list.add(item);
                  }
               }

               List list2 = (List)list;
               if (list2.isEmpty()) {
                  ScreenTitleManager.INSTANCE.removeTitle(this);
               } else {
                  ScreenTitleManager.showTitleDefault(
                     ScreenTitleManager.INSTANCE, this, "Route Distracted", ScreenTitleManager.TitlePosition.BELOW, null, 0.0F, 0, false, null, 248, null
                  );
               }
            }
         }
      } else {
         ScreenTitleManager.INSTANCE.removeTitle(this);
      }
   }

   @Subscribe
   public final void onSecretClickedEvent(SecretClickedEvent secretClickedEvent) {
      if (DungeonBossPhaseTracker.INSTANCE.isActive() && RoutesFeature.INSTANCE.getEnabled()) {
         this.updateSecretReceived();
      }
   }

   private boolean shouldExecutorReady() {
      Boolean isSneak = MovementController.OverrideClientInput.Overrides.INSTANCE.isSneak();
      boolean flag;
      if (isSneak != null) {
         boolean matched = isSneak;
         flag = matched == MovementController.INSTANCE.isMovementLocked();
      } else {
         flag = true;
      }

      return flag;
   }

   @Subscribe
   public final void onDungeonBatDetectedEvent(DungeonBatDetectedEvent dungeonBatDetectedEvent) {
      if (DungeonBossPhaseTracker.INSTANCE.isActive() && RoutesFeature.INSTANCE.getEnabled()) {
         NebulaChatLogger.logText("Bat Detected");
         altActive = true;
      }
   }

   private DungeonNode resolveDungeonNode(BlockPos pos, int idx) {
      RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
      if (routesContext == null) {
         return null;
      } else {
         RoutesFeature.RoutesContext routesContext2 = routesContext;
         Iterable worldNodesList = routesContext2.getWorldNodesList();
         Collection list = new ArrayList();

         for (Object item : worldNodesList) {
            DungeonNode dungeonNode2 = (DungeonNode)item;
            if (Objects.equals(dungeonNode2.getPos(), pos)) {
               list.add(item);
            }
         }

         return (DungeonNode)CollectionsKt.firstOrNull(CollectionsKt.drop((List)list, idx));
      }
   }

   private boolean registerEtherwarpDungeon(EtherwarpDungeonNode etherwarpDungeonNode, Vec3 vec, Rotation rotation2) {
      Vec3 vec2 = vec.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(zip.nebula.client.util.player.MinecraftAccessor.getPlayer(), vec), 0.0);
      float amount = etherwarpDungeonNode.getRotation() != null ? 0.0F : 0.04F;
      return RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation2, etherwarpDungeonNode.getTargetPos(), vec2, amount);
   }

   public static final void updateNextActive(DungeonBreakerDungeonNode dungeonBreakerDungeonNode, DungeonRouteExecutor.PositionState positionState) {
      nextActive = false;
      if (dungeonNode == dungeonBreakerDungeonNode && entry == positionState) {
         entry = null;
      }
   }

   private Rotation registerRotation(EtherwarpDungeonNode etherwarpDungeonNode, Vec3 vec) {
      Vec3 vec2 = vec.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(zip.nebula.client.util.player.MinecraftAccessor.getPlayer(), vec), 0.0);
      if (etherwarpDungeonNode.getRotation() != null) {
         return etherwarpDungeonNode.getRotation();
      } else {
         Rotation rotation2 = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, etherwarpDungeonNode.getTargetPos(), vec2, false, 0.0, 0.0F, 28, null
         );
         if (rotation2 == null) {
            rotation2 = etherwarpDungeonNode.isAwaitLOS() ? Rotation.COMPANION.resolveRotationSecondary(WorldUtils.topCenterOf(etherwarpDungeonNode.getTargetPos()), vec2) : null;
         }

         return rotation2;
      }
   }

   private void updatePendingActive(MovementRecorderDungeonNode movementRecorderDungeonNode) {
      if (!pendingActive) {
         pendingActive = true;

         try {
            MovementRecordingCodec.RecordingData text = movementRecorderDungeonNode.getText();
            if (movementRecorderDungeonNode.isRecordRotation() && !previousActive) {
               if (RotationController.INSTANCE.isStateSecondary()) {
                  return;
               }

               RotationController.INSTANCE.stopTask();
               Rotation rotationAlt = movementRecorderDungeonNode.getStartRotation().getRotationAlt();
               zip.nebula.client.util.player.MinecraftAccessor.getPlayer().setYRot(rotationAlt.getYaw());
               zip.nebula.client.util.player.MinecraftAccessor.getPlayer().setXRot(rotationAlt.getPitch());
               previousActive = true;
            }

            DungeonRouteExecutor.RouteStepScheduler routeStepScheduler2 = routeStepScheduler;
            if (routeStepScheduler == null) {
               DungeonRouteExecutor.RouteStepScheduler routeStepScheduler3 = new DungeonRouteExecutor.RouteStepScheduler(text.getFrames(), movementRecorderDungeonNode.getStartRotation());
               routeStepScheduler = routeStepScheduler3;
               routeStepScheduler2 = routeStepScheduler3;
            }

            DungeonRouteExecutor.RouteStepScheduler routeStepScheduler4 = routeStepScheduler2;
            cachedActive = true;
            if (!routeStepScheduler4.isCount()) {
               this.updateSecretGate(movementRecorderDungeonNode);
            }
         } catch (IllegalArgumentException ex) {
            String message = ex.getMessage();
            if (message == null) {
               message = "Invalid movement recording";
            }

            NebulaChatLogger.processTextSecondary("Dungeon Routes", message);
            this.updateActive();
         }
      }
   }

   public static final void updateNextActiveSecondary(DungeonBreakerDungeonNode dungeonBreakerDungeonNode, DungeonRouteExecutor.PositionState positionState) {
      nextActive = false;
      if (dungeonNode == dungeonBreakerDungeonNode && entry == positionState) {
         positionState.setEnabled(true);
      }
   }

   public static final void updateDungeonNode(DungeonBreakerDungeonNode dungeonBreakerDungeonNode, DungeonTunnelValidator dungeonTunnelValidator2) {
      if (dungeonNode == dungeonBreakerDungeonNode && dungeonTunnelValidator == dungeonTunnelValidator2) {
         nextActive = false;
         previousActive = true;
      }
   }

   public final void updateActive() {
      active = true;
      count = 0;
      secretGateLatch.updateCount();
      secondaryCount = 0;
      altActive = false;
      MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
      cachedActive = false;
      this.updateMovementPhysics();
   }

   private boolean shouldDungeonNode() {
      DungeonNode dungeonNode2 = dungeonNode;
      DungeonBreakerDungeonNode dungeonBreakerDungeonNode = dungeonNode2 instanceof DungeonBreakerDungeonNode ? (DungeonBreakerDungeonNode)dungeonNode2 : null;
      boolean flag;
      if (dungeonBreakerDungeonNode != null) {
         flag = dungeonBreakerDungeonNode.isTunnel() || RoutesFeature.INSTANCE.getLegitDungeonBreaker();
      } else {
         flag = false;
      }

      return flag;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      ScreenTitleManager.INSTANCE.removeTitle(this);
      active = false;
      blockPos = null;
      count = 0;
      secretGateLatch.updateCount();
      secretGateLatch.updateEnabledSecondary();
      fallbackActive = false;
      extraActive = false;
      auxActive = false;
      secondaryCount = 0;
      altActive = false;
      MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
      cachedActive = false;
      trackedSet.clear();
      this.updateMovementPhysics();
   }

   private void updateDungeonNodeExtra(DungeonNode dungeonNode2) {
      RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(dungeonNode2.getPos());
      if (routesContext != null) {
         RoutesFeature.RoutesContext routesContext2 = routesContext;
         trackedSet.add(routesContext2.getName());
      }
   }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      if (pre.getPacket() instanceof ClientboundPlayerPositionPacket) {
         if (RoutesFeature.INSTANCE.getEnabled()
            && !active
            && dungeonNode != null
            && dungeonNode instanceof EtherwarpDungeonNode
            && secondaryBlockPos != null) {
            PositionMoveRotation positionMoveRotation = PositionMoveRotation.of(zip.nebula.client.util.player.MinecraftAccessor.getPlayer());
            PositionMoveRotation positionMoveRotation2 = PositionMoveRotation.calculateAbsolute(
               positionMoveRotation, ((ClientboundPlayerPositionPacket)pre.getPacket()).change(), ((ClientboundPlayerPositionPacket)pre.getPacket()).relatives()
            );
            Vec3 vec = positionMoveRotation2.position();
            BlockPos pos = WorldUtils.toBlockPos(vec);
            BlockPos[] posArr = new BlockPos[]{zip.nebula.client.util.player.MinecraftAccessor.getPlayer().blockPosition(), secondaryBlockPos};
            if (!NebulaRuntime.isPayloadAlt(pos, posArr) && this.resolveDungeonNode(pos, 0) == null) {
               NebulaChatLogger.processTextSecondary("Dungeon Routes", "Etherwarp landed in the wrong spot");
               this.updateActive();
            }
         }
      }
   }

   @Subscribe(
      priority = 2147483646
   )
   public final void onContinueAttackAlt(ClickInteractionEvent.ContinueAttack continueAttack) {
      this.updateExtraActive(continueAttack);
   }

   private void updateDungeonBreaker(DungeonBreakerDungeonNode dungeonBreakerDungeonNode) {
      if (!dungeonBreakerDungeonNode.isTunnel()) {
         Iterable blocks = dungeonBreakerDungeonNode.getBlocks();
         boolean flag;
         if (blocks instanceof Collection && ((Collection)blocks).isEmpty()) {
            flag = true;
         } else {
            Iterator it = blocks.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               BlockPos pos2 = (BlockPos)obj;
               if (!WorldUtils.getLoadedBlockState(pos2).isAir()) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            this.updateSecretGate(dungeonBreakerDungeonNode);
            return;
         }
      }

      if (dungeonBreakerDungeonNode.isTunnel()) {
         cachedActive = true;
         MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
      }

      ItemStack selectedItem = zip.nebula.client.util.player.MinecraftAccessor.getPlayer().getInventory().getSelectedItem();
      if (selectedItem.isEmpty() || !Objects.equals(SkyBlockItemUtils.resolveText(selectedItem), "DUNGEONBREAKER")) {
         String[] strs = new String[]{"DUNGEONBREAKER"};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
         if (intVal == null) {
            NebulaChatLogger.processTextSecondary("Dungeon Routes", "Couldn't find a Dungeon Breaker in your hotbar");
            this.updateActive();
            return;
         }

         int idx = intVal;
         if (!this.shouldSecretGate() || !DungeonSwapQueue.INSTANCE.shouldPendingQueue(idx)) {
            return;
         }
      }

      if (dungeonBreakerDungeonNode.isTunnel()) {
         this.updateDungeonTunnel(dungeonBreakerDungeonNode);
      } else if (RoutesFeature.INSTANCE.getLegitDungeonBreaker()) {
         this.updateBlockPosAlt(dungeonBreakerDungeonNode);
      } else {
         this.updateNextActive();
         if (!primaryActive) {
            Vec3 eyePosition = zip.nebula.client.util.player.MinecraftAccessor.getPlayer().getEyePosition();
            Sequence sequence = SequencesKt.filterNot(CollectionsKt.asSequence(dungeonBreakerDungeonNode.getBlocks()), ((kotlin.jvm.functions.Function1) pos -> DungeonRouteExecutor.matchesBlockPosAlt((BlockPos) pos)));
            sequence = SequencesKt.sortedWith(sequence, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         BlockPos cmpPos = (BlockPos)_cmpA1;
         Comparable cmpComparable = WorldUtils.distanceFromCorner(cmpPos, (eyePosition));
         cmpPos = (BlockPos)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.distanceFromCorner(cmpPos, (eyePosition)));
      }));

            for (Object item : KotlinResultUtils.iterable(sequence)) {
               BlockPos pos3 = (BlockPos)item;
               DungeonBreakerFeature.INSTANCE.extractPendingQueue(pos3);
            }

            primaryActive = true;
         }
      }
   }

   private void updateExtraActive(ClickInteractionEvent clickInteractionEvent) {
      if (!this.isExtendedActive()) {
         if (RoutesFeature.INSTANCE.getEnabled() && extraActive && !clickInteractionEvent.isCancelled()) {
            if (secretGateLatch.isEnabled() && (!fallbackActive || clickInteractionEvent instanceof ClickInteractionEvent.ContinueAttack)) {
               clickInteractionEvent.cancel();
            }
         }
      }
   }

   public final boolean canHandleEntry(DungeonRoomNameUtil dungeonRoomNameUtil) {
      int idx = 0;
      LocalPlayer player = zip.nebula.client.util.player.MinecraftAccessor.getPlayer();
      if (player != null) {
         BlockPos pos = player.blockPosition();
         if (pos != null) {
            BlockPos pos2 = pos;
            RoutesFeature.INSTANCE.pruneEntriesMap(dungeonRoomNameUtil);
            List list = (List)RoutesFeature.INSTANCE.getEntriesMap().get(dungeonRoomNameUtil.getUnknown());
            if (list == null) {
               list = CollectionsKt.emptyList();
            }

            Iterable iterable = list;
            Collection list2 = new ArrayList();

            for (Object item : iterable) {
               DungeonNode dungeonNode2 = (DungeonNode)item;
               if (Objects.equals(dungeonNode2.getPos(), pos2)) {
                  list2.add(item);
               }
            }

            List list3 = (List)list2;
            int index = 0;
            Iterator it = list3.iterator();

            idx = -1;
            while (it.hasNext()) {

               Object obj = it.next();
               DungeonNode dungeonNode3 = (DungeonNode)obj;
               if (dungeonNode3.isStart()) {
                  idx = index;
                  break;
               }

               index++;
            }

            int index2 = idx;
            if (index2 < 0) {
               return false;
            }

            this.updateLatestActive();
            blockPos = pos2;
            count = index2;
            return true;
         }
      }

      return false;
   }

   private void updateDungeonTunnel(DungeonBreakerDungeonNode dungeonBreakerDungeonNode) {
      DungeonTunnelValidator dungeonTunnelValidator2 = dungeonTunnelValidator;
      if (dungeonTunnelValidator == null) {
         DungeonTunnelValidator dungeonTunnelValidator3;
         try {
            dungeonTunnelValidator3 = new DungeonTunnelValidator(dungeonBreakerDungeonNode);
            dungeonTunnelValidator = dungeonTunnelValidator3;
         } catch (IllegalArgumentException ex) {
            String message = ex.getMessage();
            if (message == null) {
               message = "Invalid Dungeon Breaker tunnel";
            }

            NebulaChatLogger.processTextSecondary("Dungeon Routes", message);
            this.updateActive();
            return;
         }

         dungeonTunnelValidator2 = dungeonTunnelValidator3;
      }

      DungeonTunnelValidator dungeonTunnelValidator4 = dungeonTunnelValidator2;
      LocalPlayer player = zip.nebula.client.util.player.MinecraftAccessor.getPlayer();
      if (dungeonTunnelValidator4.canHandlePosition(player.position())) {
         MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
         this.updateSecretGate(dungeonBreakerDungeonNode);
      } else if (!RotationController.INSTANCE.isStateSecondary()) {
         Rotation rotation2 = rotation;
         if (rotation == null) {
            Rotation rotation3 = dungeonTunnelValidator4.resolveFactor((double)player.getEyeHeight(Pose.STANDING));
            rotation = rotation3;
            rotation2 = rotation3;
         }

         Rotation rotation4 = rotation2;
         if (!previousActive) {
            if (!nextActive) {
               nextActive = true;
               RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new ExactAim(rotation4),
                  new AimSettings(RoutesFeature.INSTANCE.getRotationDurationMultiplier().doubleValue() * 0.3, false, ((Runnable) () -> DungeonRouteExecutor.updateDungeonNodeSecondary(dungeonBreakerDungeonNode, dungeonTunnelValidator4)), ((Runnable) () -> DungeonRouteExecutor.updateDungeonNode(dungeonBreakerDungeonNode, dungeonTunnelValidator4))),
                  false,
                  4,
                  null
               );
            }

            if (!previousActive) {
               return;
            }
         }

         Rotation rotationAlt = rotation4.getRotationAlt();
         player.setYRot(rotationAlt.getYaw());
         player.setXRot(rotationAlt.getPitch());
         MovementController.OverrideClientInput.INSTANCE.setOverrides(true, false, false, false, false, false, true);

         while (
            fallbackCount < dungeonTunnelValidator4.getItems().size()
               && WorldUtils.getLoadedBlockState((BlockPos)dungeonTunnelValidator4.getItems().get(fallbackCount)).isAir()
         ) {
            int idx = fallbackCount++;
         }

         BlockPos orNull = (BlockPos)CollectionsKt.getOrNull(dungeonTunnelValidator4.getItems(), fallbackCount);
         if (orNull != null) {
            BlockPos pos = orNull;
            HitResult hitResult = RaycastUtil.raycastCombinedByRotationDefault(
               RaycastUtil.INSTANCE, player.getEyePosition(), rotation4, 0.0, 0.0, null, false, false, null, 252, null
            );
            if (hitResult instanceof BlockHitResult
               && ((BlockHitResult)hitResult).getType() == HitResult.Type.BLOCK
               && Objects.equals(((BlockHitResult)hitResult).getBlockPos(), pos)) {
               invokeWithDefaults(this, true, pos, false, 4, null);
            }
         }
      }
   }

   public static final boolean matchesBlockPosSecondary(BlockPos pos) {
      return INSTANCE.shouldDungeonNode(pos);
   }

   private void updateMovementPhysics() {
      movementPhysicsSimulator = null;
      if (dungeonNode instanceof MovementRecorderDungeonNode) {
         if (latestActive) {
            RotationController.INSTANCE.stopTask();
         }

         if (routeStepScheduler != null) {
            routeStepScheduler.updateRouteScheduler();
         }

         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         cachedActive = false;
      }

      routeStepScheduler = null;
      this.updateNextActive();
      primaryActive = false;
      dungeonTunnelValidator = null;
      rotation = null;
      fallbackCount = 0;
      dungeonNode = null;
      extendedActive = false;
      deferredActive = false;
      latestActive = false;
      previousActive = false;
      secondaryBlockPos = null;
      position = null;
   }

   private void updateBlockPos(BlockPos pos) {
      if (!Objects.equals(blockPos, pos)) {
         blockPos = pos;
         count = 0;
         if (!extendedActive) {
            dungeonNode = null;
         }

         if (dungeonNode == null) {
            secondaryCount = 0;
            altActive = false;
         }
      }
   }

   @Subscribe(
      priority = -2147483646
   )
   public final void onPreAlt(MinecraftTickEvent.Pre pre) {
      if (this.isExtendedActive()) {
         if (RoutesFeature.INSTANCE.getEnabled()
            && !DungeonRouteEditorManager.INSTANCE.isActive()
            && !DungeonRouteRecorder.INSTANCE.isEntry()
            && !DungeonRoomTravelController.INSTANCE.isSecondaryActive()
            && zip.nebula.client.util.player.MinecraftAccessor.getPlayer() != null
            && zip.nebula.client.util.player.MinecraftAccessor.getPlayer().isAlive()
            && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
            && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.UNKNOWN) {
            extraActive = true;
            this.updatePendingActive((MovementRecorderDungeonNode)dungeonNode);
         } else {
            this.updateActive();
         }
      }
   }

   private void updateBlockPosAlt(DungeonBreakerDungeonNode dungeonBreakerDungeonNode) {
      BlockPos pos2 = null;
      Object obj = null;
      boolean flag;
      label113: {
         if (entry != null) {
            BlockPos blockPos2 = entry.getBlockPos();
            if (blockPos2 != null) {
               BlockState loadedBlockState = WorldUtils.getLoadedBlockState(blockPos2);
               if (loadedBlockState != null) {
                  flag = loadedBlockState.isAir();
                  break label113;
               }
            }
         }

         flag = false;
      }

      if (flag) {
         entry = null;
      }

      if (entry == null) {
         if (RotationController.INSTANCE.isStateSecondary()) {
            return;
         }

         Vec3 vec;
         label101: {
            vec = zip.nebula.client.util.player.MinecraftAccessor.getPlayer().getEyePosition();
            HitResult hitResult = RaycastUtil.raycastCombinedByRotationDefault(
               RaycastUtil.INSTANCE, vec, Rotation.COMPANION.getRotationSecondary(), 0.0, 0.0, null, false, false, null, 252, null
            );
            BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null;
            if (hitResult instanceof BlockHitResult) {
               BlockHitResult blockHitResult2 = blockHitResult;
               BlockHitResult blockHitResult3 = blockHitResult2.getType() == HitResult.Type.BLOCK ? blockHitResult2 : null;
               if (blockHitResult3 != null) {
                  pos2 = blockHitResult3.getBlockPos();
                  break label101;
               }
            }

            pos2 = null;
         }

         BlockPos pos3 = pos2;
         Sequence sequence = SequencesKt.filterNot(CollectionsKt.asSequence(dungeonBreakerDungeonNode.getBlocks()), ((kotlin.jvm.functions.Function1) pos -> DungeonRouteExecutor.matchesBlockPos((BlockPos) pos)));
         Comparator entryComparator = ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         BlockPos cmpPos = (BlockPos)_cmpA2;
         Comparable cmpComparable = !Objects.equals(cmpPos, (pos3));
         cmpPos = (BlockPos)_cmpB2;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, !Objects.equals(cmpPos, (pos3)));
      });
         Sequence sequence2 = SequencesKt.sortedWith(sequence, new DungeonRouteExecutor.SecondaryEntryComparator(entryComparator, vec));

         label94: {
            for (Object item : KotlinResultUtils.iterable(sequence2)) {
               BlockPos pos4 = (BlockPos)item;
               if (Rotation.Companion.applyWithDefaults(
                     Rotation.COMPANION, pos4, 4.5, null, false, false, false, false, false, false, false, null, 1980, null
                  )
                  != null) {
                  obj = item;
                  break label94;
               }
            }

            obj = null;
         }

         BlockPos pos5 = (BlockPos)obj;
         if ((BlockPos)obj == null) {
            return;
         }

         BlockPos pos6 = pos5;
         DungeonRouteExecutor.PositionState positionState = new DungeonRouteExecutor.PositionState(pos6);
         entry = positionState;
         nextActive = true;
         RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(pos6),
            new AimSettings(RoutesFeature.INSTANCE.getRotationDurationMultiplier().doubleValue() * 0.3, false, ((Runnable) () -> DungeonRouteExecutor.updateNextActive(dungeonBreakerDungeonNode, positionState)), ((Runnable) () -> DungeonRouteExecutor.updateNextActiveSecondary(dungeonBreakerDungeonNode, positionState))),
            false,
            4,
            null
         );
      }

      if (entry != null) {
         DungeonRouteExecutor.PositionState positionState2 = entry;
         HitResult hitResult2 = RaycastUtil.raycastCombinedByRotationDefault(
            RaycastUtil.INSTANCE,
            zip.nebula.client.util.player.MinecraftAccessor.getPlayer().getEyePosition(),
            Rotation.COMPANION.getRotationSecondary(),
            0.0,
            0.0,
            null,
            false,
            false,
            null,
            252,
            null
         );
         if (hitResult2 instanceof BlockHitResult
            && ((BlockHitResult)hitResult2).getType() == HitResult.Type.BLOCK
            && Objects.equals(((BlockHitResult)hitResult2).getBlockPos(), positionState2.getBlockPos())) {
            invokeWithDefaults(this, true, positionState2.getBlockPos(), false, 4, null);
         } else {
            if (positionState2.isEnabled() || !RotationController.INSTANCE.isRunning()) {
               nextActive = false;
               entry = null;
            }
         }
      }
   }

   private void updateSwapItem(SwapItemDungeonNode swapItemDungeonNode) {
      if (DungeonRouteExecutor.WitherBladeHelper.INSTANCE.matchesEntries(zip.nebula.client.util.player.MinecraftAccessor.getPlayer().getInventory().getSelectedItem(), swapItemDungeonNode.getItemName())) {
         this.updateSecretGate(swapItemDungeonNode);
      } else {
         Integer intVal = DungeonRouteExecutor.WitherBladeHelper.INSTANCE.resolveCount(swapItemDungeonNode.getItemName());
         if (intVal != null) {
            int idx = intVal;
            if (this.shouldSecretGate() && DungeonSwapQueue.INSTANCE.shouldPendingQueue(idx)) {
               this.updateSecretGate(swapItemDungeonNode);
            }
         } else {
            NebulaChatLogger.processTextSecondary("Dungeon Routes", "Couldn't find \"" + swapItemDungeonNode.getItemName() + "\" in your hotbar");
            this.updateActive();
         }
      }
   }

   private void updateChatDungeon(ChatDungeonNode chatDungeonNode) {
      NebulaChatLogger.valueWithDefaults(chatDungeonNode.getMessage(), false, 2, null);
      this.updateSecretGate(chatDungeonNode);
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   public final void onRenderTickStartEvent(RenderTickStartEvent renderTickStartEvent) {
      if (routeStepScheduler != null) {
         routeStepScheduler.setCount(zip.nebula.client.util.player.MinecraftAccessor.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true));
      }
   }

   public final void setActive(boolean flag) {
      active = flag;
   }

   public final void updateLatestActive() {
      if (latestActive) {
         RotationController.INSTANCE.stopTask();
      }

      this.updateMovementPhysics();
      blockPos = null;
      count = 0;
      secondaryActive = false;
      secondaryCount = 0;
      altActive = false;
      secretGateLatch.updateCount();
      fallbackActive = false;
      extraActive = false;
      auxActive = false;
      MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
      cachedActive = false;
   }

   public static final void updateDungeonNodeSecondary(DungeonBreakerDungeonNode dungeonBreakerDungeonNode, DungeonTunnelValidator dungeonTunnelValidator2) {
      if (dungeonNode == dungeonBreakerDungeonNode && dungeonTunnelValidator == dungeonTunnelValidator2) {
         nextActive = false;
      }
   }

   private void updateSecondaryBlock(EtherwarpDungeonNode etherwarpDungeonNode, Vec3 vec) {
      if (secondaryBlockPos != null) {
         if (Objects.equals(secondaryBlockPos, zip.nebula.client.util.player.MinecraftAccessor.getPlayer().blockPosition())) {
            if (this.resolveDungeonNode(zip.nebula.client.util.player.MinecraftAccessor.getPlayer().blockPosition(), count) instanceof EtherwarpDungeonNode) {
               MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
            } else {
               MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
            }

            this.updateSecretGate(etherwarpDungeonNode);
         }
      } else {
         label180: {
            cachedActive = true;
            MovementController.OverrideClientInput.INSTANCE.setOverrides(false, false, false, false, false, true, false);
            ItemStack selectedItem = zip.nebula.client.util.player.MinecraftAccessor.getPlayer().getInventory().getSelectedItem();
            if (!selectedItem.isEmpty()) {
               String str = SkyBlockItemUtils.resolveText(selectedItem);
               String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
               if (NebulaRuntime.isPayloadAlt(str, strs)) {
                  break label180;
               }
            }

            String[] strs2 = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs2);
            if (intVal == null) {
               NebulaChatLogger.processTextSecondary("Dungeon Routes", "Couldn't find an AOTV in your hotbar");
               this.updateActive();
               return;
            }

            int idx = intVal;
            if (!this.shouldSecretGate() || !DungeonSwapQueue.INSTANCE.shouldPendingQueue(idx)) {
               return;
            }
         }

         if (MovementController.INSTANCE.isMovementLocked()) {
            if (!RoutesFeature.INSTANCE.getZpew()) {
               if (!previousActive) {
                  if (!latestActive) {
                     if (RotationController.INSTANCE.isStateSecondary()) {
                        return;
                     }

                     latestActive = true;
                     Rotation rotation2 = this.registerRotation(etherwarpDungeonNode, vec);
                     if (rotation2 == null) {
                        NebulaChatLogger.processTextSecondary("Dungeon Routes", "Can't see the target block");
                        this.updateActive();
                        return;
                     }

                     Rotation rotation3 = rotation2;
                     RotationController.invokeWithDefaults(
                        RotationController.INSTANCE,
                        new ExactAim(rotation3),
                        new AimSettings(RoutesFeature.INSTANCE.getRotationDurationMultiplier().doubleValue() * 0.3, false, ((Runnable) () -> DungeonRouteExecutor.updateDungeonNode(etherwarpDungeonNode)), ((Runnable) () -> DungeonRouteExecutor.updateDungeonNodeSecondary(etherwarpDungeonNode))),
                        false,
                        4,
                        null
                     );
                  }

                  if (!previousActive) {
                     return;
                  }
               }

               if (etherwarpDungeonNode.isAwaitLOS() && !this.registerEtherwarpDungeon(etherwarpDungeonNode, vec, Rotation.COMPANION.getRotationSecondary())) {
                  if (etherwarpDungeonNode.getRotation() == null
                     && Rotation.Companion.applyWithDefaults(
                           Rotation.COMPANION,
                           etherwarpDungeonNode.getTargetPos(),
                           vec.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(zip.nebula.client.util.player.MinecraftAccessor.getPlayer(), vec), 0.0),
                           false,
                           0.0,
                           0.0F,
                           28,
                           null
                        )
                        != null) {
                     latestActive = false;
                     previousActive = false;
                  }
               } else {
                  if (invokeWithDefaults(this, false, null, false, 6, null)) {
                     secondaryBlockPos = etherwarpDungeonNode.getTargetPos().above();
                  }
               }
            } else if (this.shouldSecretGate()) {
               Rotation rotation4 = this.registerRotation(etherwarpDungeonNode, vec);
               if (rotation4 == null) {
                  NebulaChatLogger.processTextSecondary("Dungeon Routes", "Can't see the target block");
                  this.updateActive();
               } else {
                  Rotation rotation5 = rotation4;
                  if (!RoutesFeature.INSTANCE.getZpewNoRotate()) {
                     Rotation rotationAlt = rotation5.getRotationAlt();
                     zip.nebula.client.util.player.MinecraftAccessor.getPlayer().setYRot(rotationAlt.getYaw());
                     zip.nebula.client.util.player.MinecraftAccessor.getPlayer().setXRot(rotationAlt.getPitch());
                  }

                  if (!etherwarpDungeonNode.isAwaitLOS() || this.registerEtherwarpDungeon(etherwarpDungeonNode, vec, rotation5)) {
                     ((MixinMultiPlayerGameMode)zip.nebula.client.util.player.MinecraftAccessor.getInstance().gameMode).invokeEnsureHasSentCarriedItem();
                     secretGateLatch.updateEnabled();
                     BlockPredictionHelper.sendPredictedAction(zip.nebula.client.util.player.MinecraftAccessor.getLevel(), ((PredictiveAction) arg -> DungeonRouteExecutor.resolvePacket(rotation5, arg)));
                     Vec3 vec2 = WorldUtils.offsetFromCorner(etherwarpDungeonNode.getTargetPos(), 0.5, 1.05, 0.5);
                     BlockPos pos = WorldUtils.toBlockPos(vec2);
                     DungeonNode dungeonNode2 = this.resolveDungeonNode(pos, 0);
                     if (!etherwarpDungeonNode.isEnd()
                        && dungeonNode2 instanceof EtherwarpDungeonNode
                        && RoutesFeature.INSTANCE.getActionDelay().intValue() == 0
                        && etherwarpDungeonNode.getNextDelay() == 0
                        && !((EtherwarpDungeonNode)dungeonNode2).isAwaitLOS()
                        && ((EtherwarpDungeonNode)dungeonNode2).getSecretCounter() == 0
                        && !((EtherwarpDungeonNode)dungeonNode2).isAwaitBat()
                        && !((EtherwarpDungeonNode)dungeonNode2).isManual()
                        && this.canHandleDungeonNode(dungeonNode2)) {
                        this.updateMovementPhysics();
                        if (((EtherwarpDungeonNode)dungeonNode2).isStart()) {
                           this.updateDungeonNodeExtra(dungeonNode2);
                        }

                        dungeonNode = dungeonNode2;
                        extendedActive = true;
                        position = vec2;
                        blockPos = pos;
                        count = 1;
                     } else {
                        secondaryBlockPos = pos;
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   public final void onPreExtra(MinecraftTickEvent.Pre pre) {
      pendingActive = false;
      secretGateLatch.updateEnabledSecondary();
      fallbackActive = false;
      extraActive = false;
      auxActive = false;
      if (RoutesFeature.INSTANCE.getEnabled() && zip.nebula.client.util.player.MinecraftAccessor.getPlayer() != null) {
         this.updateBlockPos(zip.nebula.client.util.player.MinecraftAccessor.getPlayer().blockPosition());
      }
   }

   public static final void updateDungeonNodeSecondary(EtherwarpDungeonNode etherwarpDungeonNode) {
      if (dungeonNode == etherwarpDungeonNode) {
         previousActive = true;
      }
   }

   private void updateExtraActiveSecondary(ClickInteractionEvent clickInteractionEvent) {
      if (!this.isExtendedActive()) {
         if (RoutesFeature.INSTANCE.getEnabled() && extraActive) {
            if (!clickInteractionEvent.isCancelled() || ZeroPingEtherwarpFeature.INSTANCE.shouldEntry(clickInteractionEvent)) {
               if (fallbackActive && !(clickInteractionEvent instanceof ClickInteractionEvent.ContinueAttack)) {
                  fallbackActive = false;
               } else if (secretGateLatch.isEnabled()) {
                  clickInteractionEvent.cancel();
               } else {
                  secretGateLatch.updateEnabled();
               }
            }
         }
      }
   }

   public static final Packet resolvePacket(Rotation rotation2, int idx) {
      return new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, idx, rotation2.getYaw(), rotation2.getPitch());
   }

   public final boolean isExtraActive() {
      return !this.isExtendedActive()
         && !DungeonRouteRecorder.INSTANCE.isEntry()
         && (!extraActive || !auxActive && !secretGateLatch.isEnabled() && this.shouldExecutorReady());
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   public final void onStartUseItemAlt(ClickInteractionEvent.StartUseItem startUseItem) {
      this.updateExtraActiveSecondary(startUseItem);
   }

   @Subscribe(
      priority = -2147483647
   )
   public final void onPreSecondary(HandleKeybindsEvent.Pre pre) {
      if (!RoutesFeature.INSTANCE.getEnabled()
         || DungeonRouteEditorManager.INSTANCE.isActive()
         || DungeonRouteRecorder.INSTANCE.isEntry()
         || DungeonRouteEditorManager.INSTANCE.isAltActive()
         || DungeonRoomTravelController.INSTANCE.isSecondaryActive()
         || !SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
         || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.UNKNOWN
         || DungeonBossPhaseTracker.INSTANCE.isActive() && DungeonBossPhaseTracker.INSTANCE.getSecondaryUi() == null) {
         if (extendedActive) {
            if (!(dungeonNode instanceof WalkDungeonNode)) {
               DungeonNode dungeonNode2 = dungeonNode;
               if (!(dungeonNode2 instanceof DungeonBreakerDungeonNode) || (!(dungeonNode2 instanceof DungeonBreakerDungeonNode ? (DungeonBreakerDungeonNode)dungeonNode2 : null).isTunnel())) {
                  return;
               }
            }

            this.updateActive();
         }
      } else {
         BlockPos pos = zip.nebula.client.util.player.MinecraftAccessor.getPlayer().blockPosition();
         this.updateBlockPos(pos);
         if (!active) {
            extraActive = dungeonNode != null;
            auxActive = this.shouldDungeonNode();
            if (this.isExtendedActive()) {
               this.updatePendingActive((MovementRecorderDungeonNode)dungeonNode);
            } else {
               secretGateLatch.setSecondaryEnabled(((kotlin.jvm.functions.Function0) () -> DungeonRouteExecutor.matchesBlockPosSecondary(pos)));
            }
         }
      }
   }

   public static final boolean matchesBlockPosAlt(BlockPos pos) {
      return WorldUtils.getLoadedBlockState(pos).isAir();
   }

   public static final class PositionState {
      public final BlockPos blockPos;
      public boolean enabled;

      public final boolean isEnabled() {
         return this.enabled;
      }

      public PositionState(BlockPos blockPos2, boolean enabled2) {
         this.blockPos = blockPos2;
         this.enabled = enabled2;
      }

      public PositionState(BlockPos pos, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            flag = false;
         }

         this(pos, flag);
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }

      public final BlockPos getBlockPos() {
         return this.blockPos;
      }
   
      public PositionState(BlockPos pos) {
         this(pos, false, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}


   public static final class SecondaryEntryComparator implements Comparator {
      public final Comparator comparator;
      public final Vec3 position;

      public SecondaryEntryComparator(Comparator comparator2, Vec3 position2) {
         this.comparator = comparator2;
         this.position = position2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            BlockPos pos = (BlockPos)obj;
            Comparable comparable = WorldUtils.distanceFromCorner(pos, this.position);
            pos = (BlockPos)obj2;
            Comparable comparable2 = comparable;
            index = ComparisonsKt.compareValues(comparable2, WorldUtils.distanceFromCorner(pos, this.position));
         }

         return index;
      }
   }


   public final static class RouteStepScheduler {
      public final List items;
      public final Rotation rotation;
      public int count;

      public RouteStepScheduler(List items2, Rotation rotation2) {
         this.items = items2;
         this.rotation = rotation2;
         this.count = -1;
      }

      public final boolean isCount() {
         int idx = this.count++;
         MovementRecordingCodec.RecordedFrame orNull = (MovementRecordingCodec.RecordedFrame)CollectionsKt.getOrNull(this.items, this.count);
         if (orNull == null) {
            return false;
         } else {
            MovementRecordingCodec.RecordedFrame recordedFrame = orNull;
            MovementController.OverrideClientInput.INSTANCE
               .setExclusiveInputs(
                  recordedFrame.isKeyHeld(1),
                  recordedFrame.isKeyHeld(2),
                  recordedFrame.isKeyHeld(4),
                  recordedFrame.isKeyHeld(8),
                  recordedFrame.isKeyHeld(16),
                  recordedFrame.isKeyHeld(32),
                  recordedFrame.isKeyHeld(64)
               );
            this.updateRotation(this.resolveRotation(this.count));
            zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyAttack.setDown(recordedFrame.isKeyHeld(128));
            zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyUse.setDown(recordedFrame.isKeyHeld(256));
            InputController.INSTANCE.setClickCount(zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyAttack, recordedFrame.getAttackPresses());
            InputController.INSTANCE.setClickCount(zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyUse, recordedFrame.getUsePresses());
            ((MinecraftAccessor)zip.nebula.client.util.player.MinecraftAccessor.getInstance()).invokePick(1.0F);
            return true;
         }
      }

      public final void setCount(float floatVal) {
         Rotation rotation2 = this.resolveRotation(this.count);
         if (rotation2 != null) {
            Rotation rotation3 = rotation2;
            rotation2 = this.resolveRotation(RangesKt.coerceAtMost(this.count + 1, CollectionsKt.getLastIndex(this.items)));
            if (rotation2 != null) {
               Rotation rotation4 = rotation2;
               float amount = RangesKt.coerceIn(floatVal, 0.0F, 1.0F);
               this.updateRotation(
                  new Rotation(
                     rotation3.getYaw() + Rotation.COMPANION.resolveFactorAlt(rotation4.getYaw() - rotation3.getYaw()) * amount,
                     rotation3.getPitch() + (rotation4.getPitch() - rotation3.getPitch()) * amount
                  )
               );
            }
         }
      }

      private Rotation resolveRotation(int idx) {
         if (this.rotation == null) {
            return null;
         } else {
            Rotation rotation2 = this.rotation;
            MovementRecordingCodec.RecordedFrame orNull = (MovementRecordingCodec.RecordedFrame)CollectionsKt.getOrNull(this.items, idx);
            if (orNull != null) {
               Rotation rotation3 = orNull.getRotation();
               if (rotation3 != null) {
                  Rotation rotation4 = rotation3;
                  return new Rotation(rotation2.getYaw() + rotation4.getYaw(), RangesKt.coerceIn(rotation2.getPitch() + rotation4.getPitch(), -90.0F, 90.0F));
               }
            }

            return null;
         }
      }

      private void updateRotation(Rotation rotation2) {
         if (rotation2 != null) {
            LocalPlayer player = zip.nebula.client.util.player.MinecraftAccessor.getPlayer();
            if (player != null) {
               LocalPlayer player2 = player;
               Rotation rotationAlt = new Rotation(
                     player2.getYRot() + Rotation.COMPANION.resolveFactorAlt(rotation2.getYaw() - player2.getYRot()), rotation2.getPitch()
                  )
                  .getRotationAlt();
               player2.setYRot(rotationAlt.getYaw());
               player2.setXRot(rotationAlt.getPitch());
            }
         }
      }

      public final void updateRouteScheduler() {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyAttack.setDown(false);
         zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyUse.setDown(false);
         InputController.INSTANCE.setClickCount(zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyAttack, 0);
         InputController.INSTANCE.setClickCount(zip.nebula.client.util.player.MinecraftAccessor.getInstance().options.keyUse, 0);
      }
   }

   public final static class SecretGateLatch {
      public boolean enabled;
      public int count;
      public boolean secondaryEnabled;
      public boolean altEnabled;

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final void setSecondaryEnabled(Function0 action) {
         if (!this.secondaryEnabled) {
            this.secondaryEnabled = true;
            this.altEnabled = this.count > 0;
            if (this.altEnabled) {
               int count2 = this.count;
               this.count = count2 + -1;
            }
         }

         if (!this.altEnabled) {
            byte sizeDp = 64;

            for (int i = 0; i < sizeDp; i++) {
               if (this.enabled || this.count > 0 || !(Boolean)action.invoke()) {
                  return;
               }
            }
         }
      }

      public final void updateEnabled() {
         this.enabled = true;
      }

      public final void updateCount() {
         this.count = 0;
         this.altEnabled = false;
      }

      public final void updateEnabledSecondary() {
         this.enabled = false;
         this.secondaryEnabled = false;
         this.altEnabled = false;
      }

      public final void setCount(int idx) {
         this.count = RangesKt.coerceAtLeast(idx, 0);
      }
   }

   public final static class WitherBladeHelper {
      public static final DungeonRouteExecutor.WitherBladeHelper INSTANCE = new DungeonRouteExecutor.WitherBladeHelper();
      public static final List items;
      public static final Set entries;

      public final boolean matchesEntries(ItemStack stack, String str) {
         if (stack.isEmpty()) {
            return false;
         } else {
            return this.shouldItems(str)
               ? entries.contains(SkyBlockItemUtils.resolveText(stack))
               : StringsKt.contains(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), str, true);
         }
      }

      public final Integer resolveCount(String str) {
         Iterable intRange = new IntRange(0, 8);
         Iterator it = intRange.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               int idx = ((Number)item).intValue();
               if (!INSTANCE.matchesEntries(zip.nebula.client.util.player.MinecraftAccessor.getPlayer().getInventory().getItem(idx), str)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (Integer)obj;
      }

      private boolean shouldItems(String str) {
         Iterable iterable = items;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               String text = (String)obj;
               if (StringsKt.contains(str, text, true)) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      }

      static {
         String[] strs = new String[]{"Wither Blade", "Hyperion", "Astraea", "Valkyrie", "Scylla"};
         items = CollectionsKt.listOf(strs);
         strs = new String[]{"WITHER_BLADE", "HYPERION", "ASTRAEA", "VALKYRIE", "SCYLLA"};
         entries = SetsKt.setOf(strs);
      }
   }
}
