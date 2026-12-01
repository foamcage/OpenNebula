package zip.nebula.client.feature.fishing.tasks;

import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.combat.CombatWeaponHelper;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.feature.fishing.FishingTargetScanner;
public final class FishingFlarePlacerTask extends SubTaskBase {
   public static final FishingFlarePlacerTask INSTANCE = new FishingFlarePlacerTask();
   public static FishingFlarePlacerTask.DeployableKind deployableKind = FishingFlarePlacerTask.DeployableKind.TOTEM_OF_CORRUPTION;
   public static FishingMacroFeature.MacroState component = FishingMacroFeature.MacroState.STARTING;
   public static Instant lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   public static Instant activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   public static Instant currentLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   public static Instant primaryLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   public static Instant secondaryLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   public static Instant cachedLastTriggeredAt = Instant.Companion.getDISTANT_PAST();

   public static final void updateFlarePlacer() {
      InputController.INSTANCE.rightClick();
      INSTANCE.updateFlarePlacerNow();
      FishingMacroFeature.INSTANCE.executeFishingMacroNativeAlt(component, 150L);
      INSTANCE.stopTask();
   }

   @Override
   public void stopTask() {
      this.setRunning(false);
      deployableKind = FishingFlarePlacerTask.DeployableKind.TOTEM_OF_CORRUPTION;
      component = FishingMacroFeature.MacroState.STARTING;
      super.stopTask();
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleDeployableKindNow((FishingFlarePlacerTask.DeployableKind)obj, (FishingMacroFeature.MacroState)obj2);
   }

   private void updateFlarePlacerNow() {
      cachedLastTriggeredAt = System.INSTANCE.now();
      switch (deployableKind) {
         case TOTEM_OF_CORRUPTION:
            lastTriggeredAt = System.INSTANCE.now();
            break;
         case FLARE:
            activeLastTriggeredAt = System.INSTANCE.now();
            break;
         case UMBERELLA:
            currentLastTriggeredAt = System.INSTANCE.now();
            break;
         case POWER_ORB:
            primaryLastTriggeredAt = System.INSTANCE.now();
            break;
         case BLACK_HOLE:
            secondaryLastTriggeredAt = System.INSTANCE.now();
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   public final void updateFlarePlacerSafe() {
      lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
      activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
      currentLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
      primaryLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
      secondaryLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
      cachedLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   }

   public final FishingFlarePlacerTask.DeployableKind resolveDeployableKind(boolean flag) {
      Instant instant = System.INSTANCE.now();
      return BlackHoleTracker.INSTANCE.shouldRecastBlackHole(secondaryLastTriggeredAt)
         ? FishingFlarePlacerTask.DeployableKind.BLACK_HOLE
         : (
            KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, lastTriggeredAt), DurationKt.toDuration(120, DurationUnit.SECONDS))
                     > 0
                  && CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.TOTEM, false)
                  && !FishingTargetScanner.INSTANCE.isStateAlternate()
               ? FishingFlarePlacerTask.DeployableKind.TOTEM_OF_CORRUPTION
               : (
                  KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, activeLastTriggeredAt), DurationKt.toDuration(180, DurationUnit.SECONDS))
                           > 0
                        && CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.FLARE, false)
                        && !FishingTargetScanner.INSTANCE.isState()
                     ? FishingFlarePlacerTask.DeployableKind.FLARE
                     : (
                        (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.TROPHY) || flag)
                              && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, currentLastTriggeredAt), DurationKt.toDuration(300, DurationUnit.SECONDS))
                                 > 0
                              && CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.UMBERELLA, false)
                              && !FishingTargetScanner.INSTANCE.isStatePrimary()
                           ? FishingFlarePlacerTask.DeployableKind.UMBERELLA
                           : null
                     )
               )
         );
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString().startsWith("Your flare disappeared because you were too far away!")) {
         activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
      }
   }

   public final boolean shouldFlarePlacer() {
      return this.isRunning()
         || KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), cachedLastTriggeredAt), DurationKt.toDuration(750, DurationUnit.MILLISECONDS))
            < 0;
   }

   private void updateNoFree() {
      NebulaChatLogger.processTextPrimary(FishingMacroFeature.INSTANCE.getMacroName(), "No free space for " + deployableKind.getLabel() + "!");
      this.updateFlarePlacerNow();
      FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, component, null, 2, null);
      this.stopTask();
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         if (!MacroLifecycleManager.INSTANCE.hasState()
            || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
            || FishingMacroFeature.INSTANCE.isPaused()) {
            this.stopTask();
         } else if (!RotationController.INSTANCE.isRunning()) {
            if (!CombatWeaponHelper.INSTANCE.canHandleEntry(deployableKind.getComponent(), true)) {
               NebulaChatLogger.processTextPrimary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to find " + deployableKind.getLabel() + "!");
               FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, component, null, 2, null);
               this.stopTask();
            } else if (deployableKind != FishingFlarePlacerTask.DeployableKind.BLACK_HOLE
               || FishingMacroFeature.INSTANCE.getCounter() <= 0 && !MinecraftAccessor.getInstance().options.keyShift.isDown()) {
               if (deployableKind != FishingFlarePlacerTask.DeployableKind.FLARE) {
                  Vec3 vec = FishingTargetScanner.INSTANCE
                     .computeFishingCastPoint(
                        FishingMacroFeature.INSTANCE.getTargetPos(), FishingMacroFeature.INSTANCE.getActiveTargetPos(), deployableKind.isActive()
                     );
                  if (vec == null) {
                     this.updateNoFree();
                  } else {
                     Vec3 vec2 = vec;
                     BlockPos pos = BlockPos.containing(vec2.x, vec2.y - 0.5, vec2.z);
                     RotationTarget blockAim = new BlockAim(pos, vec2);
                     Runnable task = FishingFlarePlacerTask::updateFlarePlacer;
                     Runnable task2 = FishingFlarePlacerTask::updateFlarePlacerDirect;
                     RotationController.invokeWithDefaults(RotationController.INSTANCE, blockAim, new AimSettings(0.7, false, task2, task), false, 4, null);
                  }
               } else if (!HotbarSwapManager.INSTANCE.isState()) {
                  InputController.INSTANCE.rightClick();
                  this.updateFlarePlacerNow();
                  FishingMacroFeature.INSTANCE.executeFishingMacroNativeAlt(component, 150L);
                  this.stopTask();
               }
            } else {
               FishingMacroFeature.INSTANCE.setCounter(0);
               InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyShift);
            }
         }
      }
   }

   public void handleDeployableKind(FishingFlarePlacerTask.DeployableKind deployableKind2, FishingMacroFeature.MacroState macroState) {
      if (!this.isRunning()) {
         this.handleDeployableKindNow(deployableKind2, macroState);
      }
   }

   public void handleDeployableKindNow(FishingFlarePlacerTask.DeployableKind deployableKind2, FishingMacroFeature.MacroState macroState) {
      this.setRunning(true);
      deployableKind = deployableKind2;
      component = macroState;
   }

   public static final void updateFlarePlacerDirect() {
      if (INSTANCE.isRunning()) {
         INSTANCE.updateNoFree();
      }
   }

   public final boolean canFlarePlacer(float floatVal) {
      return FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.NORMAL)
         && !FishingMacroFeature.INSTANCE.getDisablePowerOrbAfterReelingIn()
         && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), primaryLastTriggeredAt), DurationKt.toDuration(30, DurationUnit.SECONDS))
            > 0
         && CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.POWER_ORB, false)
         && !FishingTargetScanner.INSTANCE.isStateExtended()
         && !FishingTargetScanner.INSTANCE.isState()
         && floatVal >= FishingMacroFeature.INSTANCE.getDontPutPowerOrbIfMobHasLowerHP().floatValue();
   }

   public final boolean shouldFlarePlacerNow() {
      return (
            FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.NORMAL)
               || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)
               || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.BARN)
         )
         && !FishingMacroFeature.INSTANCE.getDisablePowerOrbOnBossSpawn()
         && CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.POWER_ORB, false)
         && !FishingTargetScanner.INSTANCE.isStateExtended()
         && !FishingTargetScanner.INSTANCE.isState();
   }

   public static enum DeployableKind {
      TOTEM_OF_CORRUPTION(FishingMacroFeature.FishingGearSlot.TOTEM, "Totem of Corruption", false),
      FLARE(FishingMacroFeature.FishingGearSlot.FLARE, "Flare", true),
      UMBERELLA(FishingMacroFeature.FishingGearSlot.UMBERELLA, "Umberella", true),
      POWER_ORB(FishingMacroFeature.FishingGearSlot.POWER_ORB, "Power Orb", true),
      BLACK_HOLE(FishingMacroFeature.FishingGearSlot.BLACK_HOLE, "Black Hole", true);

      public final FishingMacroFeature.FishingGearSlot component;
      public final String label;
      public final boolean active;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public final boolean isActive() {
         return this.active;
      }


      private DeployableKind(FishingMacroFeature.FishingGearSlot component2, String label2, boolean active2) {
         this.component = component2;
         this.label = label2;
         this.active = active2;
      }

      public final FishingMacroFeature.FishingGearSlot getComponent() {
         return this.component;
      }

      public final String getLabel() {
         return this.label;
      }
   }

   
}
