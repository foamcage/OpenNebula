package zip.nebula.client.feature.slayer.inferno;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.slayer.BlazeSlayerInfernoSkipper;
import zip.nebula.client.feature.slayer.InfernoBossController;
import zip.nebula.client.feature.slayer.InfernoSlayerFeature;
import zip.nebula.client.feature.slayer.core.HellionShieldManager;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
public final class InfernoShieldController extends CombatStrategy {
   public static final InfernoShieldController INSTANCE = new InfernoShieldController();
   public static final InputController.CpsClicker entry = new InputController.CpsClicker(13, 16);
   public static final Runnable task = InfernoShieldController::updateInfernoShield;
   public static String text;
   public static HellionShieldManager.PrimaryMode secondaryEntry;
   public static EntityAim altEntry;

   @Override
   public void beginEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      EntityAim entityAim;
      label44: {
         LivingEntity targetEntity = combatTarget.getTargetEntity();
         entityAim = BlazeSlayerInfernoSkipper.INSTANCE.getEntityAim();
         if (entityAim != null) {
            EntityAim entityAim2 = entityAim;
            entityAim = entityAim2.getEntity() == targetEntity ? entityAim2 : null;
            if (entityAim != null) {
               break label44;
            }
         }

         if (altEntry != null) {
            EntityAim entityAim3 = altEntry;
            entityAim = entityAim3.getEntity() == targetEntity ? entityAim3 : null;
         } else {
            entityAim = null;
         }

         if (entityAim == null) {
            EntityAim entityAim4 = new EntityAim(targetEntity);
            altEntry = entityAim4;
            entityAim = entityAim4;
         }
      }

      EntityAim entityAim5 = entityAim;
      FireVeilController.invokeWithDefaults(
         FireVeilController.INSTANCE,
         entityAim5,
         AimSettings.copyWithDefaults(FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null), 0.0, false, false, null, task, null, 47, null),
         false,
         4,
         null
      );
   }

   @Override
   public boolean tickEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      secondaryEntry = null;
      String str = this.resolveRagnarock(combatTarget.getTargetEntity());
      if (!Objects.equals(str, text)) {
         text = str;
         if (str != null) {
            NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "Clicks paused: " + str);
         }
      }

      if (str != null) {
         return true;
      } else if (!this.canHandleFB(combatTarget)) {
         return true;
      } else {
         if (entry.tickLeftClick()) {
            FireVeilController.INSTANCE.setCount(combatSettings);
         }

         return true;
      }
   }

   @Override
   public void resetStrategy() {
      entry.reset();
      text = null;
      secondaryEntry = null;
      altEntry = null;
   }

   public final void setEntry(HellionShieldManager.PrimaryMode primaryMode) {
      if (!ActionLockRegistry.INSTANCE.isAnyLockActive() && !InfernoRagnarockHandler.INSTANCE.isSlayerInferno()) {
         HellionShieldManager.Contract contract = HellionShieldManager.invokeWithDefaults(HellionShieldManager.INSTANCE, primaryMode, false, null, 6, null);
         if (contract != null) {
            HellionShieldManager.Contract contract2 = contract;
            if (!Objects.equals(contract2, HellionShieldManager.Contract.Ready.INSTANCE) && primaryMode != secondaryEntry) {
               secondaryEntry = primaryMode;
               NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "Readying the dagger for the boss's " + primaryMode + " shield");
            }

            this.resolveTogglePending(contract2);
         }
      }
   }

   private boolean canHandleFB(CombatTarget combatTarget) {
      HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
      if (hitResult == null) {
         return false;
      } else {
         HitResult hitResult2 = hitResult;
         if (hitResult2.getType() == HitResult.Type.BLOCK) {
            return false;
         } else if (combatTarget.matchesEntity(
            hitResult2 instanceof EntityHitResult
               ? (hitResult2 instanceof EntityHitResult ? (EntityHitResult)hitResult2 : null).getEntity()
               : null
         )) {
            return true;
         } else if (combatTarget.getTargetEntity() == BlazeSlayerInfernoSkipper.INSTANCE.getEntitySecondary()) {
            return false;
         } else {
            Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
            AABB boundingBox = combatTarget.getTargetEntity().getBoundingBox();
            Vec3 vec = (Vec3)boundingBox.clip(eyePosition, eyePosition.add(MinecraftAccessor.getPlayer().getViewVector(1.0F).scale(4.5))).orElse(null);
            if (vec == null) {
               return false;
            } else {
               Vec3 vec2 = vec;
               return AimPointSampler.canReachAimPointDefault(eyePosition, boundingBox, vec2, 4.5, null, null, null, 112, null);
            }
         }
      }
   }

   private String resolveRagnarock(LivingEntity livingEntity) {
      if (InfernoRagnarockHandler.INSTANCE.isSlayerInferno()) {
         return "Ragnarock";
      } else if (MinecraftAccessor.getPlayer().isSprinting()) {
         return "sprinting";
      } else {
         LivingEntity livingEntity2 = BlazeSlayerInfernoSkipper.INSTANCE.transformEntity(livingEntity);
         String str = this.resolveTogglePending(
            livingEntity == BlazeSlayerInfernoSkipper.INSTANCE.getEntitySecondary() ? this.resolveEntry(livingEntity2) : HellionShieldManager.INSTANCE.resolveEntitySecondary(livingEntity2)
         );
         if (str != null) {
            return str;
         } else if (BlazeSlayerInfernoSkipper.INSTANCE.canHandleEntity(livingEntity)) {
            return "holding the demon skip strike";
         } else {
            return !Objects.equals(livingEntity2, InfernoBossController.INSTANCE.getLivingEntity()) && !InfernoBossController.INSTANCE.shouldSecondaryLiving(livingEntity2)
               ? "waiting for it to be hittable"
               : null;
         }
      }
   }

   private HellionShieldManager.Contract resolveEntry(LivingEntity livingEntity) {
      if (HellionShieldManager.INSTANCE.getState(HellionShieldManager.Mode.DARK) == null) {
         return HellionShieldManager.INSTANCE.resolveEntitySecondary(livingEntity);
      } else {
         HellionShieldManager.PrimaryMode primaryMode;
         HellionShieldManager.PrimaryMode primaryMode2;
         label30: {
            HellionShieldManager.Tag tag = HellionShieldManager.INSTANCE.resolveEntityPrimary(livingEntity);
            primaryMode = tag != null ? tag.getAttunement() : null;
            if (primaryMode != null) {
               primaryMode2 = primaryMode.getNestedState() == HellionShieldManager.Mode.DARK ? primaryMode : null;
               if (primaryMode2 != null) {
                  break label30;
               }
            }

            primaryMode2 = HellionShieldManager.PrimaryMode.SPIRIT;
         }

         HellionShieldManager.PrimaryMode primaryMode3 = primaryMode2;
         return HellionShieldManager.INSTANCE.resolveTarget(primaryMode3, false, primaryMode);
      }
   }

   private String resolveTogglePending(HellionShieldManager.Contract contract) {
      if (Objects.equals(contract, HellionShieldManager.Contract.Wait.INSTANCE)) {
         return "toggle pending";
      } else {
         int idx = switch ((Object) (contract)) {
         case null -> SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1;
         case zip.nebula.client.feature.slayer.core.HellionShieldManager.Contract.Swap _ -> ((HellionShieldManager.Contract.Swap)contract).getSlot();
         default -> MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
      };
         if (contract instanceof HellionShieldManager.Contract.Swap && ((HellionShieldManager.Contract.Swap)contract).isLeaveToggle() && HellionShieldManager.INSTANCE.isState()) {
            return "toggling before the swap";
         } else if (!this.shouldSlayerKillingbossweapon(idx)) {
            this.updateSlayerKillingbossweapon(idx);
            return "taking slot " + idx;
         } else if (!Objects.equals(contract, HellionShieldManager.Contract.Toggle.INSTANCE)) {
            return null;
         } else {
            return HellionShieldManager.INSTANCE.isState() ? "toggling" : "can't toggle yet";
         }
      }
   }

   private void updateSlayerKillingbossweapon(int idx) {
      if (!HotbarSlotStack.INSTANCE.isCount(idx, "slayer-killingbossweapon")) {
         HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "slayer-killingbossweapon", null, 4, null);
         String macroName = InfernoSlayerFeature.INSTANCE.getMacroName();
         int index = idx;
         CharSequence str = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx));
         Object obj;
         if (str.length() == 0) {
            String text2 = macroName;
            String text3 = "-";
            macroName = text2;
            index = idx;
            obj = text3;
         } else {
            obj = str;
         }

         NebulaChatLogger.logText(macroName, "Base slot -> " + index + " (" + obj + ")");
      }
   }

   private boolean shouldSlayerKillingbossweapon(int idx) {
      return HotbarSlotStack.INSTANCE.isCount(idx, "slayer-killingbossweapon")
         && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == idx
         && !HotbarSwapManager.INSTANCE.isState();
   }

   public static final void updateInfernoShield() {
      NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "View could not settle on the target");
   }
}
