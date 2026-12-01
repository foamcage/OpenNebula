package zip.nebula.client.feature.slayer.voidgloom;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.NoWhenBranchMatchedException;
import net.minecraft.world.entity.monster.EnderMan;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.TerrainClearanceAnalyzer;

import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
import zip.nebula.client.feature.slayer.VoidgloomSummonController;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
public final class VoidgloomGlyphController {
   public static final VoidgloomGlyphController INSTANCE = new VoidgloomGlyphController();
   public static WitherImpactController witherImpactController = new WitherImpactController(null, 0, 3, null);
   public static boolean active;

   public final void updateWitherImpact() {
      witherImpactController = new WitherImpactController(SlayerMainFeature.INSTANCE.getKillingBossOutOfManaWeaponSlot().intValue() - 1);
   }

   public final boolean isGlyphReady() {
      return VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption() == VoidgloomBossTracker.UnknownOption.DAMAGE
         && !VoidgloomSummonController.INSTANCE.isSummonReady()
         && VoidgloomBossTracker.INSTANCE.getItemsSecondary().isEmpty();
   }

   public final void updateVoidgloomGlyph() {
      VoidgloomBossTracker.INSTANCE.updateState();
      VoidgloomSoulcryPlanner.INSTANCE.updateState();
      this.updateVoidgloomGlyphExtra();
      if (VoidgloomSummonController.INSTANCE.isSlayerKillingbossweapon()) {
         this.updateVoidgloomGlyphAuxiliary();
      }
   }

   public final void updateVoidgloomGlyphSecondary() {
      if (VoidgloomSlayerMacroFeature.INSTANCE.isMacroReady() && !VoidgloomSummonController.INSTANCE.isSummonReadySecondary()) {
         if (!VoidgloomSummonController.INSTANCE.isSummonReadyExtra()) {
            VoidgloomSummonController.INSTANCE.isSummonReadyFallback();
         }
      }
   }

   public final int getCount() {
      VoidgloomBossTracker.UnknownOption currentUnknownOption = VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption();
      boolean flag = currentUnknownOption == VoidgloomBossTracker.UnknownOption.UNKNOWN;
      VoidgloomBossTracker.UnknownOption unknownOption = !flag ? currentUnknownOption : null;
      if ((!flag ? currentUnknownOption : null) == null) {
         unknownOption = VoidgloomBossTracker.UnknownOption.SHIELD;
      }

      return this.resolveWitherImpact(unknownOption);
   }

   public final void updateVoidgloomGlyphAlt() {
      VoidgloomBossTracker.INSTANCE.updateState();
      VoidgloomLaserTracker.INSTANCE.processTarget();
      VoidgloomNukekubiTracker.INSTANCE.updateEntriesList();
      VoidgloomSoulcryPlanner.INSTANCE.updateState();
      VoidgloomSummonController.INSTANCE.updateVoidgloomSummonSecondary();
      VoidgloomGlyphCloakPlanner.INSTANCE.updateCloakPlanner();
      VoidgloomBossTracker.BlockPosHolder entry = VoidgloomGlyphCloakPlanner.INSTANCE.getEntry();
      if (entry != null) {
         this.updateText("glyph");
         VoidgloomSightTracker.INSTANCE.updateActiveSecondary();
         VoidgloomGlyphCloakPlanner.INSTANCE.setEntry(entry);
      } else {
         VoidgloomGlyphCloakPlanner.INSTANCE.updateExtraEntry();
         if (VoidgloomSummonController.INSTANCE.isSlayerKillingbossweapon()) {
            this.updateVoidgloomGlyphAuxiliary();
         }

         EnderMan enderMan = VoidgloomBossTracker.INSTANCE.getEnderMan();
         if (enderMan == null) {
            this.updateVoidgloomGlyphExtra();
         } else {
            EnderMan enderMan2 = enderMan;
            int idx = this.resolveWitherImpact(VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption());
            VoidgloomSummonController.INSTANCE.setSlayerKillingbossweapon(idx);
            if (VoidgloomSoulcryPlanner.INSTANCE.isReady()) {
               this.updateEnderMan(enderMan2, idx);
            } else {
               VoidgloomBeamController.ShieldBowKind switchMappings = VoidgloomSoulcryPlanner.INSTANCE.getSwitchMappings();
               VoidgloomSightTracker.INSTANCE.updateVoidgloomSight();
               if (switchMappings == null) {
                  this.updateText("phase unknown");
               } else if (VoidgloomSightTracker.INSTANCE.isActive()) {
                  this.updateText("trip");
               } else {
                  this.updateEnderMan(enderMan2, switchMappings, idx);
               }

               VoidgloomSightTracker.INSTANCE.updateActive();
            }
         }
      }
   }

   public final void updateVoidgloomGlyphFallback() {
      VoidgloomSightTracker.INSTANCE.updateActiveSecondary();
      VoidgloomGlyphCloakPlanner.INSTANCE.updatePair();
      VoidgloomSummonController.INSTANCE.updateAltTimestamp();
      VoidgloomBossTracker.INSTANCE.updateStatePrimary();
      VoidgloomLaserTracker.INSTANCE.resetState();
      VoidgloomNukekubiTracker.INSTANCE.clearState();
      TerrainClearanceAnalyzer.INSTANCE.clearCaches();
      VoidgloomSoulcryPlanner.INSTANCE.resetState();
      active = false;
   }

   private void updateVoidgloomGlyphExtra() {
      if (VoidgloomSoulcryPlanner.INSTANCE.isSpawn()) {
         int idx = this.resolveWitherImpact(VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption());
         Integer count = VoidgloomSummonController.INSTANCE.getCount();
         boolean flag = count != null && idx == count;
         if (!flag || !VoidgloomSummonController.INSTANCE.isSummonReadyExtra()) {
            if (!flag || !VoidgloomSoulcryPlanner.INSTANCE.isEnabled() || VoidgloomSummonController.INSTANCE.isSummonReadySecondary() || !VoidgloomSummonController.INSTANCE.isSummonReadyFallback()) {
               VoidgloomSummonController.INSTANCE.setSlayerKillingbossweapon(idx);
               if (flag && VoidgloomSummonController.invokeWithDefaults(VoidgloomSummonController.INSTANCE, idx, null, 2, null)) {
                  VoidgloomBeamController.INSTANCE.updateEntry();
               }
            }
         }
      }
   }

   private void updateEnderMan(EnderMan enderMan, VoidgloomBeamController.ShieldBowKind shieldBowKind, int idx) {
      VoidgloomBeamController.INSTANCE.setAuxEntry(shieldBowKind);
      VoidgloomBeamController.INSTANCE.setCount(idx);
      this.updateEnderManAlt(enderMan, VoidgloomBeamController.INSTANCE, true);
      if (VoidgloomSoulcryPlanner.INSTANCE.isEnabled()) {
         VoidgloomSummonController.INSTANCE.isSummonReadyExtra();
      }
   }

   private void updateEnderMan(EnderMan enderMan, int idx) {
      boolean flag;
      label37: {
         label36: {
            VoidgloomSightTracker.INSTANCE.updateActiveSecondary();
            if (!VoidgloomSummonController.INSTANCE.isSummonReadySecondary()) {
               if (FireVeilController.INSTANCE.isRunning()) {
                  FireVeilController.CombatSettings entry = FireVeilController.INSTANCE.getEntry();
                  if ((entry != null ? entry.getWeapon() : null) == witherImpactController) {
                     break label36;
                  }
               }

               if (VoidgloomSummonController.invokeWithDefaults(VoidgloomSummonController.INSTANCE, idx, null, 2, null)) {
                  break label36;
               }
            }

            flag = false;
            break label37;
         }

         flag = true;
      }

      boolean matched = flag;
      if (matched) {
         this.updateEnderManAlt(enderMan, witherImpactController, false);
      } else {
         this.updateText("waiting for the Wither Impact slot");
      }
   }

   private void updateEnderManAlt(EnderMan enderMan, CombatStrategy combatStrategy, boolean flag) {
      if (FireVeilController.INSTANCE.isRunning()) {
         FireVeilController.CombatSettings entry = FireVeilController.INSTANCE.getEntry();
         if ((entry != null ? entry.getWeapon() : null) != combatStrategy) {
            FireVeilController.INSTANCE.stopTask();
         }
      }

      if (!FireVeilController.INSTANCE.isRunning()) {
         NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Attack with " + combatStrategy.getClass().getSimpleName());
      }

      FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(enderMan), this.resolveEntry(combatStrategy, flag));
   }

   private void updateText(String str) {
      if (FireVeilController.INSTANCE.isRunning()) {
         NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Attack stopped (" + str + ")");
         FireVeilController.INSTANCE.stopTask();
      }
   }

   private void updateVoidgloomGlyphAuxiliary() {
      if (!VoidgloomSlayerMacroFeature.INSTANCE.getUseRagnarock() || !VoidgloomSoulcryPlanner.INSTANCE.isReadySecondary() || !VoidgloomSummonController.INSTANCE.isSummonReadyAuxiliary()) {
         if (VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption() != VoidgloomBossTracker.UnknownOption.SHIELD
            || !VoidgloomSlayerMacroFeature.INSTANCE.getUseSummons()
            || !VoidgloomSummonController.INSTANCE.isSummonReadyAlt()) {
            if (VoidgloomSoulcryPlanner.INSTANCE.isEnabled() && this.shouldGlyphReady() && VoidgloomSlayerMacroFeature.INSTANCE.isMacroReady()) {
               VoidgloomSummonController.INSTANCE.isSummonReadyFallback();
            }
         }
      }
   }

   private boolean shouldGlyphReady() {
      return VoidgloomBossTracker.INSTANCE.getIndex() != null && VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption() == VoidgloomBossTracker.UnknownOption.BEAMS;
   }

   private int resolveWitherImpact(VoidgloomBossTracker.UnknownOption unknownOption) {
      return switch (unknownOption) {
         case SHIELD -> VoidgloomSoulcryPlanner.INSTANCE.getCurrentPhase() == VoidgloomSoulcryPlanner.Phase.FINISH ? this.resolveCountSecondary() : this.resolveCount();
         case BEAMS -> this.resolveWitherImpact(VoidgloomSoulcryPlanner.INSTANCE.getSwitchMappingsPrimaryAlt());
         case DAMAGE, WINDOW, UNKNOWN -> this.resolveCountSecondary();
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private int resolveCount() {
      Integer count = VoidgloomSummonController.INSTANCE.getCount();
      if (count != null) {
         return count;
      } else {
         if (VoidgloomSlayerMacroFeature.INSTANCE.isMacroReady() && !active) {
            active = true;
            NebulaChatLogger.logText(
               VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "No Terminator or Juju Shortbow in the hotbar, breaking the shield in melee"
            );
         }

         return SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1;
      }
   }

   private int resolveCountSecondary() {
      int idx = SlayerMainFeature.INSTANCE.getMagicFindWeaponSlot().intValue();
      boolean flag = SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt() < (double)SlayerMainFeature.INSTANCE.getMagicFindHealthThreshold().intValue();
      return idx > 0 && flag ? idx - 1 : SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1;
   }

   private boolean shouldGlyphReadySecondary() {
      if (VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption() != VoidgloomBossTracker.UnknownOption.WINDOW
         && VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption() != VoidgloomBossTracker.UnknownOption.SHIELD) {
         VoidgloomBossTracker.TimestampHolderPrimary timestampHolderPrimary = VoidgloomBossTracker.INSTANCE.getTimestampHolderPrimary();
         if (!(timestampHolderPrimary != null) || (!timestampHolderPrimary.isEnabled())) {
            return true;
         }
      }

      return false;
   }

   private FireVeilController.CombatSettings resolveEntry(CombatStrategy combatStrategy, boolean flag) {
      return new FireVeilController.CombatSettings(combatStrategy, SlayerMainFeature.INSTANCE.getFireVeilUsage() && this.shouldGlyphReadySecondary(), SlayerMainFeature.INSTANCE.getFireVeilNearMobs(), flag, VoidgloomSlayerMacroFeature.INSTANCE.isFinalDestination(), new RotationSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(), true, false, null, null, null, null, 124, null), new PathfindingEngine.Settings(
            null,
            null,
            null,
            0.0,
            null,
            null,
            0.0,
            false,
            0L,
            new WalkSettings(null, false, null, false, true, false, null, null, false, 0.0, null, 2031, null),
            null,
            null,
            null,
            null,
            null,
            null,
            false,
            130559,
            null
         ), ((Runnable) VoidgloomGlyphController::updateVoidgloomGlyphExtended));
   }

   public static final void updateVoidgloomGlyphExtended() {
      NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Combat gave up on the boss");
   }

   
}
