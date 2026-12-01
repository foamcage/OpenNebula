package zip.nebula.client.util.pathfinding.etherwarp;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.qol.action.ZeroPingEtherwarpController;
import zip.nebula.client.feature.visuals.hud.LagDetectorFeature;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationTimingCalculator;
import zip.nebula.client.util.world.BlockPredictionHelper;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ZeroPingEtherwarpExecutor extends SubTaskBase {
   public static final ZeroPingEtherwarpExecutor INSTANCE = new ZeroPingEtherwarpExecutor();
   public static List items = CollectionsKt.emptyList();
   public static ZeroPingEtherwarpExecutor.Settings settings;
   public static int selectedIndex = -1;
   public static boolean active;
   public static int counter;
   public static boolean currentActive;
   public static int activeCounter;
   public static int currentCounter;
   public static int primaryCounter;
   public static boolean primaryActive;
   public static Instant lastTriggeredAt = System.INSTANCE.now();
   public static long lastTimestamp;
   public static EtherwarpTarget etherwarpTarget;
   public static int secondaryCounter;
   public static boolean secondaryActive;
   public static int activeSelectedIndex = -1;
   public static boolean cachedActive;
   public static boolean nextActive;
   public static Function1 handlerCallback;
   public static Function1 activeHandlerCallback;

   public static final Packet resolvePacket(Rotation rotation, int idx) {
      return new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, idx, rotation.getYaw(), rotation.getPitch());
   }

   @Override
   public void stopTask() {
      if (HotbarSlotStack.INSTANCE.isText("zpew-aotv")) {
         HotbarSlotStack.INSTANCE.processCount(selectedIndex, "zpew-aotv");
      }

      if (this.isRunning()) {
         this.setRunning(false);
         int idx = counter++;
         items = CollectionsKt.emptyList();
         settings = null;
         currentActive = false;
         activeCounter = 0;
         currentCounter = 0;
         primaryCounter = 0;
         primaryActive = false;
         selectedIndex = -1;
         active = false;
         etherwarpTarget = null;
         secondaryCounter = 0;
         secondaryActive = false;
         activeSelectedIndex = -1;
         cachedActive = false;
         nextActive = false;
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 79, null);
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleItems((List)obj, (ZeroPingEtherwarpExecutor.Settings)obj2);
   }

   private void handleRotation(Rotation rotation, BlockPos pos) {
      long val = settings != null ? settings.getLastTimestamp() : DurationKt.toDuration(1, DurationUnit.SECONDS);
      Function1 callback = settings != null ? settings.getPredictionFailed() : null;
      if (nextActive && callback != null) {
         ZeroPingEtherwarpController.INSTANCE
            .updateEntry(
               ZeroPingEtherwarpController.INSTANCE.resolvePosition(pos), rotation, KotlinStdlib.durationInWholeMillis(val), this.resolveHandlerCallback(callback)
            );
      } else {
         BlockPredictionHelper.sendPredictedAction(MinecraftAccessor.getLevel(), ((PredictiveAction) arg -> ZeroPingEtherwarpExecutor.resolvePacket(rotation, arg)));
      }

      int idx = currentCounter++;
   }

   private void updateEtherwarpExecutor() {
      int idx = Math.min(activeCounter + 1, items.size());

      for (int i = activeCounter; i < idx; i++) {
         this.handleRotation(((ZeroPingEtherwarpExecutor.Warp)items.get(i)).getRotation(), ((ZeroPingEtherwarpExecutor.Warp)items.get(i)).getTarget());
      }

      activeCounter = idx;
   }

   private void updateEtherwarpExecutorNow() {
      long val = (long)RotationTimingCalculator.INSTANCE.getDistance()
         + 150L
         + KotlinStdlib.durationInWholeMillis(LagDetectorFeature.INSTANCE.getTimestamp());
      if (java.lang.System.currentTimeMillis() - ActionBarStatsParser.INSTANCE.getSecondaryTimestamp() > val) {
         this.handleText("Not enough mana");
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning() && this.isEtherwarpExecutor()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (cachedActive || secondaryActive && primaryCounter > 0) {
            if (player.getAbilities().flying) {
               activeSelectedIndex++;
               if (activeSelectedIndex <= 10) {
                  EtherwarpAimHelper.INSTANCE.updateEtherwarpAim();
                  return;
               }
            }

            if (cachedActive) {
               this.updateEtherwarpExecutorDirect();
               return;
            }

            secondaryActive = false;
         }

         if (currentActive && !nextActive && ActionBarStatsParser.INSTANCE.getSecondaryTimestamp() >= lastTimestamp) {
            this.updateEtherwarpExecutorNow();
         } else if (EtherwarpAimHelper.INSTANCE.canLocalPlayerSafe(player) && MovementController.INSTANCE.isMovementLocked()) {
            if (secondaryActive) {
               this.updateEtherwarpExecutorSafe();
            } else if (activeCounter != 0) {
               if (activeCounter < items.size()) {
                  if (!nextActive || ZeroPingEtherwarpController.INSTANCE.isSecondaryEntry()) {
                     this.updateEtherwarpExecutor();
                  }
               } else if (nextActive) {
                  this.updateEtherwarpExecutorDirect();
               } else if (!primaryActive) {
                  primaryActive = true;
                  lastTriggeredAt = System.INSTANCE.now();
               } else {
                  this.updateEtherwarpExecutorSafe();
               }
            } else {
               Rotation rotation = this.resolveRotation(player);
               if (rotation != null) {
                  Rotation rotation2 = rotation;
                  rotation = EtherwarpAimHelper.INSTANCE.resolveRotation(player, rotation2, ((ZeroPingEtherwarpExecutor.Warp)CollectionsKt.first(items)).getTarget());
                  if (rotation != null) {
                     Rotation rotation3 = rotation;
                     Integer intVal = SkyBlockItemUtils.applyWithDefaults(player.getInventory().getItem(selectedIndex), false, 1, null);
                     if (intVal != null && ActionBarStatsParser.INSTANCE.isCount(intVal)) {
                        this.handleText("Not enough mana");
                        return;
                     }

                     Function1 callback = settings != null ? settings.getPredictionFailed() : null;
                     if (callback != null && ZeroPingEtherwarpController.INSTANCE.isSecondaryPending()) {
                        return;
                     }

                     nextActive = callback != null && !player.getAbilities().flying && !ZeroPingEtherwarpController.INSTANCE.checkTimestamp();
                     if (nextActive && !ZeroPingEtherwarpController.INSTANCE.isSecondaryEntry()) {
                        return;
                     }

                     secondaryActive = player.getAbilities().flying && items.size() > 1;
                     currentActive = true;
                     this.handleRotation(rotation3, ((ZeroPingEtherwarpExecutor.Warp)CollectionsKt.first(items)).getTarget());
                     activeCounter = 1;
                     lastTriggeredAt = System.INSTANCE.now();
                     lastTimestamp = java.lang.System.currentTimeMillis();
                     return;
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      if (this.isRunning() && currentActive && !nextActive) {
         if (pre.getPacket() instanceof ClientboundPlayerPositionPacket) {
            int idx = primaryCounter++;
            if (primaryCounter >= currentCounter && activeCounter >= items.size()) {
               Vec3 vec = PositionMoveRotation.calculateAbsolute(
                     PositionMoveRotation.of(MinecraftAccessor.getPlayer()),
                     ((ClientboundPlayerPositionPacket)pre.getPacket()).change(),
                     ((ClientboundPlayerPositionPacket)pre.getPacket()).relatives()
                  )
                  .position();
               BlockPos pos = WorldUtils.toBlockPos(vec);
               BlockPos target = ((ZeroPingEtherwarpExecutor.Warp)CollectionsKt.last(items)).getTarget();
               if (EtherwarpAimHelper.INSTANCE.canBlockPos(target, vec)) {
                  if (MinecraftAccessor.getPlayer().getAbilities().flying) {
                     cachedActive = true;
                     activeSelectedIndex = 0;
                  } else {
                     this.updateEtherwarpExecutorDirect();
                  }
               } else {
                  if (settings != null) {
                     Function1 landedElsewhere = settings.getLandedElsewhere();
                     if (landedElsewhere != null) {
                        Function1 callback = landedElsewhere;
                        this.stopTask();
                        callback.invoke(pos.below());
                        return;
                     }
                  }

                  this.handleText("Zpew position mismatch: expected " + target.above() + ", arrived at " + pos);
               }
            }
         }
      }
   }

   private Rotation resolveRotation(LocalPlayer player) {
      BlockPos target = ((ZeroPingEtherwarpExecutor.Warp)CollectionsKt.first(items)).getTarget();
      Rotation rotation = ((ZeroPingEtherwarpExecutor.Warp)CollectionsKt.first(items)).getRotation();
      if (EtherwarpAimHelper.canEtherwarpAimHelper(EtherwarpAimHelper.INSTANCE, player, rotation, target, 0.0F, 8, null)) {
         return rotation;
      } else {
         EtherwarpTarget etherwarpTarget2 = etherwarpTarget;
         if (etherwarpTarget == null) {
            EtherwarpTarget etherwarpTarget3 = new EtherwarpTarget(target);
            etherwarpTarget = etherwarpTarget3;
            etherwarpTarget2 = etherwarpTarget3;
         }

         EtherwarpTarget etherwarpTarget4 = etherwarpTarget2;
         Rotation rotation2 = etherwarpTarget4.resolveRotation(EtherwarpAimHelper.INSTANCE.collectPosition(player));
         Rotation rotation3;
         if (rotation2 != null) {
            Rotation rotation4 = rotation2;
            rotation3 = EtherwarpAimHelper.INSTANCE.canLocalPlayer(player, rotation4, target, etherwarpTarget4.getThreshold()) ? rotation4 : null;
         } else {
            rotation3 = null;
         }

         Rotation rotation5 = rotation3;
         if (rotation5 != null) {
            return rotation5;
         } else {
            boolean flag = player.getAbilities().flying ? EtherwarpAimHelper.INSTANCE.canLocalPlayerDirect(player) : !EtherwarpAimHelper.INSTANCE.canLocalPlayer(player);
            if (!ServerTickTracker.INSTANCE.isLaggingOverMs(250L)) {
               int idx = secondaryCounter++;
            }

            if (flag || secondaryCounter > 60) {
               this.handleText("The first warp's block is out of sight");
            }

            return null;
         }
      }
   }

   private void updateEtherwarpExecutorSafe() {
      if (settings != null) {
         long lastTimestamp2 = settings.getLastTimestamp();
         if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt), KotlinStdlib.durationPlus(lastTimestamp2, LagDetectorFeature.INSTANCE.getTimestamp()))
            > 0) {
            this.handleText("Zpew timed out: received " + primaryCounter + "/" + currentCounter + " teleports");
         }
      }
   }

   private void updateEtherwarpExecutorDirect() {
      Runnable task = settings != null ? settings.getCallback() : null;
      int idx = selectedIndex;
      boolean flag = (settings != null) && (!settings.isActive());
      boolean matched = (settings != null) && (settings.isCurrentActive());
      this.stopTask();
      if (matched) {
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null);
      }

      if (flag && idx >= 0) {
         selectedIndex = idx;
         HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "zpew-aotv", null, 4, null);
      }

      if (task != null) {
         task.run();
      }
   }

   private boolean isEtherwarpExecutor() {
      if (selectedIndex == -1) {
         String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
         if (intVal == null) {
            this.handleText("No AOTV/AOTE in hotbar");
            return false;
         }

         selectedIndex = intVal;
      }

      boolean flag = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == selectedIndex;
      if (active) {
         return flag;
      } else {
         if (!HotbarSlotStack.INSTANCE.isCount(selectedIndex, "zpew-aotv")) {
            int idx = counter;
            HotbarSlotStack.INSTANCE.processCount(selectedIndex, "zpew-aotv", ((kotlin.jvm.functions.Function0) () -> ZeroPingEtherwarpExecutor.handleEtherwarpExecutor(idx)));
         }

         return (active || HotbarSlotStack.INSTANCE.isTextPrimary("zpew-aotv")) && flag;
      }
   }

   public static final Unit handleEtherwarpExecutor(int idx) {
      if (idx == counter) {
         active = true;
      }

      return Unit.INSTANCE;
   }

   private void handleText(String str) {
      Function1 callback = settings != null ? settings.getFailCallback() : null;
      this.stopTask();
      if (callback != null) {
         callback.invoke(str);
      }
   }

   private Function1 resolveHandlerCallback(Function1 callback) {
      Function1 callback2 = handlerCallback;
      if (callback2 != null) {
         Function1 callback3 = activeHandlerCallback == callback ? callback2 : null;
         if (callback3 != null) {
            return callback3;
         }
      }

      callback2 = ((kotlin.jvm.functions.Function1) outcome -> ZeroPingEtherwarpExecutor.dispatchHandlerCallback(callback, (ZeroPingEtherwarpController.Outcome) outcome));
      activeHandlerCallback = callback;
      handlerCallback = callback2;
      return callback2;
   }

   public static final Unit dispatchHandlerCallback(Function1 callback, ZeroPingEtherwarpController.Outcome outcome) {
      if (INSTANCE.isRunning() && nextActive) {
         INSTANCE.stopTask();
      }

      callback.invoke(outcome);
      return Unit.INSTANCE;
   }

   public void handleItems(List list, ZeroPingEtherwarpExecutor.Settings settings2) {
      this.stopIfRunning();
      if (list.isEmpty()) {
         Runnable callback = settings2.getCallback();
         if (callback != null) {
            callback.run();
         }
      } else {
         items = list;
         settings = settings2;
         int idx = counter++;
         this.setRunning(true);
      }
   }

   public static final class Warp {
      public final BlockPos target;
      public final Rotation rotation;

      public Warp(BlockPos target2, Rotation rotation2) {
         this.target = target2;
         this.rotation = rotation2;
      }

      public final BlockPos getTarget() {
         return this.target;
      }

      public final Rotation getRotation() {
         return this.rotation;
      }

      @Override
      public String toString() {
         return "Warp(target=" + this.target + ", rotation=" + this.rotation + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.target.hashCode();
         return idx * 31 + this.rotation.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ZeroPingEtherwarpExecutor.Warp)) {
            return false;
         } else {
            ZeroPingEtherwarpExecutor.Warp warp = (ZeroPingEtherwarpExecutor.Warp)other;
            return (Objects.equals(this.target, warp.target)) && (Objects.equals(this.rotation, warp.rotation));
         }
      }
   }

   public static final class Settings {
      public final boolean active;
      public final boolean currentActive;
      public final long lastTimestamp;
      public final Runnable callback;
      public final Function1 failCallback;
      public final Function1 landedElsewhere;
      public final Function1 predictionFailed;

      public final boolean isCurrentActive() {
         return this.currentActive;
      }

      public final Function1 getPredictionFailed() {
         return this.predictionFailed;
      }

      public final Function1 getLandedElsewhere() {
         return this.landedElsewhere;
      }

      public final Runnable getCallback() {
         return this.callback;
      }

      public final long getLastTimestamp() {
         return this.lastTimestamp;
      }

      public Settings(boolean flag, boolean flag2, long longVal, Runnable task, Function1 callback2, Function1 callback3, Function1 callback4, DefaultConstructorMarker defaultMarker) {
         this(flag, flag2, longVal, task, callback2, callback3, callback4);
      }

      public Settings() {
         this(false, false, 0L, null, null, null, null, 127, null);
      }

      public Settings(
         boolean flag, boolean flag2, long longVal, Runnable task, Function1 callback2, Function1 callback3, Function1 callback4, int idx, DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            flag = true;
         }

         if ((idx & 2) != 0) {
            flag2 = false;
         }

         if ((idx & 4) != 0) {
            longVal = DurationKt.toDuration(1, DurationUnit.SECONDS);
         }

         if ((idx & 8) != 0) {
            task = null;
         }

         if ((idx & 16) != 0) {
            callback2 = null;
         }

         if ((idx & 32) != 0) {
            callback3 = null;
         }

         if ((idx & 64) != 0) {
            callback4 = null;
         }

         this(flag, flag2, longVal, task, callback2, callback3, callback4, null);
      }

      public Settings(boolean active2, boolean currentActive2, long lastTimestamp2, Runnable callback2, Function1 failCallback2, Function1 landedElsewhere2, Function1 predictionFailed2) {
         super();
         this.active = active2;
         this.currentActive = currentActive2;
         this.lastTimestamp = lastTimestamp2;
         this.callback = callback2;
         this.failCallback = failCallback2;
         this.landedElsewhere = landedElsewhere2;
         this.predictionFailed = predictionFailed2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ZeroPingEtherwarpExecutor.Settings)) {
            return false;
         } else {
            ZeroPingEtherwarpExecutor.Settings settings2 = (ZeroPingEtherwarpExecutor.Settings)other;
            if (this.active != settings2.active) {
               return false;
            } else if (this.currentActive != settings2.currentActive) {
               return false;
            } else if (!KotlinStdlib.durationEquals(this.lastTimestamp, settings2.lastTimestamp)) {
               return false;
            } else if (!Objects.equals(this.callback, settings2.callback)) {
               return false;
            } else if (!Objects.equals(this.failCallback, settings2.failCallback)) {
               return false;
            } else {
               return (Objects.equals(this.landedElsewhere, settings2.landedElsewhere)) && (Objects.equals(this.predictionFailed, settings2.predictionFailed));
            }
         }
      }

      @Override
      public String toString() {
         boolean active2 = this.active;
         boolean currentActive2 = this.currentActive;
         String str = KotlinStdlib.durationToString(this.lastTimestamp);
         Function1 predictionFailed2 = this.predictionFailed;
         Function1 landedElsewhere2 = this.landedElsewhere;
         Function1 failCallback2 = this.failCallback;
         Runnable callback2 = this.callback;
         String text = str;
         boolean flag = currentActive2;
         boolean matched = active2;
         return "Settings(swapBack="
            + matched
            + ", holdSneak="
            + flag
            + ", timeout="
            + text
            + ", callback="
            + callback2
            + ", failCallback="
            + failCallback2
            + ", landedElsewhere="
            + landedElsewhere2
            + ", predictionFailed="
            + predictionFailed2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.active);
         idx = idx * 31 + Boolean.hashCode(this.currentActive);
         idx = idx * 31 + KotlinReflectBridge.Duration_hashCode_impl(this.lastTimestamp);
         idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
         idx = idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
         idx = idx * 31 + (this.landedElsewhere == null ? 0 : this.landedElsewhere.hashCode());
         return idx * 31 + (this.predictionFailed == null ? 0 : this.predictionFailed.hashCode());
      }

      public final Function1 getFailCallback() {
         return this.failCallback;
      }

      public final boolean isActive() {
         return this.active;
      }
   }
}
