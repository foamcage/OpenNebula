package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftFailsafeGuard;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
public final class AscensionRopeExitStep extends AbstractMineshaftStep {
   public RotationHandle entry;
   public int count;
   public int secondaryCount;
   public int altCount;
   public Long timestamp;
   public long secondaryTimestamp = 10L;
   public int fallbackCount;
   public boolean enabled;
   public Long altTimestamp;
   public long fallbackTimestamp;
   public boolean secondaryEnabled;

   public AscensionRopeExitStep(MineshaftRunState mineshaftRunState) {
      super(mineshaftRunState);
   }

   @Override
   public void resetTask() {
      this.count = 0;
      this.secondaryCount = 0;
      this.altTimestamp = null;
      ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
      if (this.timestamp != null || this.getMineshaftContext().isAscensionRopeInFlight(shaftFactsAlt.getTick(), shaftFactsAlt)) {
         MineshaftFailsafeGuard.INSTANCE.setAscensionRopeActive(true);
      }
   }

   @Override
   public MineshaftStepOutcome tickTask() {
      ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
      long tick = shaftFactsAlt.getTick();
      if (this.getMineshaftContext().isAscensionRopeInFlight(tick, shaftFactsAlt)) {
         return MineshaftStepOutcome.RUNNING;
      } else if (this.timestamp == null && MineshaftFailsafeGuard.INSTANCE.isLeapOrTeleportInProgress(tick)) {
         return MineshaftStepOutcome.RUNNING;
      } else if (this.altCount > 0 && this.getMineshaftContext().getAscensionRopeUses() >= 2) {
         return this.failWithReason("the rope didn't take you out");
      } else {
         Long timestamp2 = this.timestamp;
         if (timestamp2 != null && SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "ASCENSION_ROPE", false, 2, null) < this.fallbackCount) {
            return this.resolveTimestamp(timestamp2, shaftFactsAlt);
         } else if (!InteractionChecks.isNoScreenOpen()) {
            return this.resolveAltTimestamp(tick);
         } else {
            this.altTimestamp = null;
            int idx = this.count++;
            if (this.count >= 100) {
               return this.failWithReason("couldn't use the rope");
            } else {
               if (timestamp2 != null) {
                  if (tick - timestamp2 < this.secondaryTimestamp) {
                     return MineshaftStepOutcome.RUNNING;
                  }

                  this.timestamp = null;
                  this.enabled = true;
                  MineshaftFailsafeGuard.INSTANCE.setAscensionRopeActive(false);
               }

               if ((HotbarSlotStack.INSTANCE.isENABLED() || PickaxeAbilityManager.INSTANCE.isStateSecondary()) && this.count < 20) {
                  return MineshaftStepOutcome.RUNNING;
               } else {
                  String[] strs = new String[]{"ASCENSION_ROPE"};
                  Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
                  if (intVal == null) {
                     return this.failWithReason("no rope in the hotbar");
                  } else {
                     idx = intVal;
                     if (this.enabled || !InteractionChecks.plainRightClick(MinecraftAccessor.getInstance().hitResult)) {
                        LocalPlayer player = MinecraftAccessor.getPlayer();
                        RotationHandle rotationHandle = RotationController.invokeWithDefaults(
                           RotationController.INSTANCE,
                           new BlockAim(MobHeadTextureUtil.resolveBlockPosForEntityPrimary(player), player.blockInteractionRange()),
                           new AimSettings(MineshaftVectorUtil.getRotationSpeedModifier(), true, false, null, null, null, 60, null),
                           false,
                           4,
                           null
                        );
                        this.entry = rotationHandle;
                        if (!rotationHandle.isState() && this.secondaryCount < 30) {
                           int index = this.secondaryCount++;
                           return MineshaftStepOutcome.RUNNING;
                        }
                     }

                     HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "MineshaftRope", null, 4, null);
                     if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
                        return MineshaftStepOutcome.RUNNING;
                     } else {
                        this.scheduleWaitCondition(false, ((kotlin.jvm.functions.Function1) obj -> InteractionChecks.plainRightClick(((HitResult)obj))), ((kotlin.jvm.functions.Function0) () -> AscensionRopeExitStep.resolveTimestampAlt(this, tick)));
                        return MineshaftStepOutcome.RUNNING;
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void stopTask() {
      this.cancelWaitCondition();
      if (this.entry != null) {
         this.entry.processTarget();
      }

      this.entry = null;
      HotbarSlotStack.INSTANCE.applyText("MineshaftRope");
      MineshaftFailsafeGuard.INSTANCE.setAscensionRopeActive(false);
   }

   private MineshaftStepOutcome resolveTimestamp(long longVal, ShaftFacts shaftFacts) {
      this.timestamp = null;
      int idx = this.altCount++;
      MineshaftRunState mineshaftContext = this.getMineshaftContext();
      int ascensionRopeUses = mineshaftContext.getAscensionRopeUses();
      mineshaftContext.setAscensionRopeUses(ascensionRopeUses + 1);
      this.getMineshaftContext().setLastAscensionRopeTick(longVal);
      this.count = 0;
      this.secondaryCount = 0;
      if (this.entry != null) {
         this.entry.processTarget();
      }

      this.entry = null;
      NebulaChatLogger.logText("Mineshaft", "Used an Ascension Rope (use " + this.getMineshaftContext().getAscensionRopeUses() + ") at Cold " + shaftFacts.getCold());
      return MineshaftStepOutcome.RUNNING;
   }

   private MineshaftStepOutcome resolveAltTimestamp(long longVal) {
      if (this.altTimestamp == null) {
         this.altTimestamp = longVal;
         this.fallbackTimestamp = longVal + this.jitterDelay(20L);
      }

      if (longVal >= this.fallbackTimestamp && MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen) {
         this.fallbackTimestamp = longVal + this.jitterDelay(20L);
         if (!this.shouldExitReady()) {
            return MineshaftStepOutcome.RUNNING;
         }

         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      }

      return MineshaftStepOutcome.RUNNING;
   }

   private boolean shouldExitReady() {
      AbstractContainerMenu containerMenu = MinecraftAccessor.getPlayer().containerMenu;
      if (containerMenu.getCarried().isEmpty()) {
         return true;
      } else if (SkyBlockMenuHelper.INSTANCE.isMenuReady() && containerMenu.getCarried().isEmpty()) {
         return true;
      } else if (this.getMineshaftContext().getLeaveStartTick() != null) {
         return true;
      } else {
         if (!this.secondaryEnabled) {
            this.secondaryEnabled = true;
            NebulaChatLogger.processTextPrimary("Mineshaft", "A menu is open with an item on your cursor and no free slot for it. Close it so the rope can go out.");
         }

         return false;
      }
   }

   public static final Unit resolveTimestampAlt(AscensionRopeExitStep ascensionRopeExitStep, long longVal) {
      ascensionRopeExitStep.timestamp = longVal;
      ascensionRopeExitStep.secondaryTimestamp = ascensionRopeExitStep.jitterDelay(10L);
      ascensionRopeExitStep.fallbackCount = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "ASCENSION_ROPE", false, 2, null);
      MineshaftFailsafeGuard.INSTANCE.setAscensionRopeActive(true);
      return Unit.INSTANCE;
   }


}
