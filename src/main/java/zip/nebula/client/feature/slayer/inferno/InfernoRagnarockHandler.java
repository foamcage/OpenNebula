package zip.nebula.client.feature.slayer.inferno;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import net.minecraft.world.InteractionResult;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.slayer.BlazeSlayerInfernoSkipper;
import zip.nebula.client.feature.slayer.InfernoBossController;
import zip.nebula.client.feature.slayer.InfernoSlayerFeature;
public final class InfernoRagnarockHandler {
   public static final InfernoRagnarockHandler INSTANCE = new InfernoRagnarockHandler();
   public static final Regex MATCH_PATTERN = new Regex("Ragnarock was cancelled due to (?:being hit|taking damage)!");
   public static final Regex ALT_MATCH_PATTERN = new Regex("This ability is on cooldown for (\\d+)s\\.");
   public static boolean active;
   public static boolean secondaryActive;
   public static long timestamp;
   public static Long secondaryTimestamp;
   public static long altTimestamp;
   public static boolean altActive;

   public final boolean isSlayerInferno() {
      return HotbarSlotStack.INSTANCE.isText("slayer-inferno-ragnarock");
   }

   private boolean shouldRagnarockReady() {
      return !ActionLockRegistry.INSTANCE.isAnyLockActive()
         && !HotbarSwapManager.INSTANCE.isState()
         && HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().isEmpty()
         && HotbarSlotStack.INSTANCE.getTaskQueue().size() <= 1;
   }

   public final Integer getRagnarockAxe() {
      String[] strs = new String[]{"RAGNAROCK_AXE"};
      return SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
   }

   public final void updateActive() {
      if (InfernoBossController.INSTANCE.getEntryAlt() == InfernoBossController.NoneKind.BOSS) {
         active = false;
      }

      if (this.isSlayerInferno()) {
         if (secondaryActive) {
            secondaryActive = false;
            HotbarSlotStack.INSTANCE.applyText("slayer-inferno-ragnarock");
         } else if (this.getRagnarockAxe() == null) {
            this.updateSlayerInferno("the axe left the hotbar");
         } else {
            if (InfernoBossController.INSTANCE.getTimestamp() - timestamp > 100L) {
               this.updateSlayerInferno("no CASTING 100t after taking the axe");
            }
         }
      }
   }

   public final void updateActiveSecondary() {
      if (InfernoSlayerFeature.INSTANCE.getUseRagnarock()
         && !active
         && !this.isSlayerInferno()
         && InfernoBossController.INSTANCE.getEntryAlt() == InfernoBossController.NoneKind.SPLIT
         && !InfernoBossController.INSTANCE.getSecondaryEntries().isEmpty()
         && InfernoBossController.INSTANCE.getTimestampAlt() >= 5L) {
         Integer ragnarockAxe = this.getRagnarockAxe();
         if (ragnarockAxe != null) {
            int idx = ragnarockAxe;
            if (InfernoBossController.INSTANCE.getTimestamp() >= altTimestamp && this.shouldRagnarockReady() && !BlazeSlayerInfernoSkipper.INSTANCE.isReadyPrimary()) {
               Integer intVal = SkyBlockItemUtils.applyWithDefaults(MinecraftAccessor.getPlayer().getInventory().getItem(idx), false, 1, null);
               if (intVal != null && ActionBarStatsParser.INSTANCE.isCount(intVal)) {
                  if (!altActive) {
                     NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "Ragnarock skipped, not enough mana for " + intVal);
                  }

                  altActive = true;
               } else {
                  active = true;
                  timestamp = InfernoBossController.INSTANCE.getTimestamp();
                  HotbarSlotStack.INSTANCE.processCount(idx, "slayer-inferno-ragnarock", ((kotlin.jvm.functions.Function0) InfernoRagnarockHandler::resolveInfernoRagnarock));
                  NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "Ragnarock: taking the axe from slot " + idx);
               }
            }
         }
      }
   }

   public final void setSecondaryTimestamp(String str) {
      if (secondaryTimestamp != null) {
         long val = secondaryTimestamp;
         if (str.endsWith("CASTING")) {
            secondaryTimestamp = null;
            secondaryActive = true;
            NebulaChatLogger.logText(
               InfernoSlayerFeature.INSTANCE.getMacroName(), "Ragnarock active after " + (InfernoBossController.INSTANCE.getTimestamp() - val) + "t"
            );
         }
      }
   }

   public final void extractSecondaryTimestamp(String str) {
      if (secondaryTimestamp != null) {
         long val = secondaryTimestamp;
         if (MATCH_PATTERN.matches(str)) {
            this.updateSlayerInferno("cancelled by damage, the cooldown is spent");
         } else {
            MatchResult match = ALT_MATCH_PATTERN.matchEntire(str);
            if (match != null) {
               List groups = match.getGroupValues();
               if (groups != null) {
                  String text = (String)groups.get(1);
                  if (text != null) {
                     long val2 = Long.parseLong(text);
                     if (InfernoBossController.INSTANCE.getTimestamp() - val > 20L) {
                        return;
                     }

                     altTimestamp = InfernoBossController.INSTANCE.getTimestamp() + val2 * 20L;
                     this.updateSlayerInferno("on cooldown for " + val2 + "s");
                     return;
                  }
               }
            }
         }
      }
   }

   public final void updateActiveAlt() {
      active = false;
      secondaryActive = false;
      secondaryTimestamp = null;
      altActive = false;
      if (this.isSlayerInferno()) {
         HotbarSlotStack.INSTANCE.applyText("slayer-inferno-ragnarock");
      }
   }

   private void updateInfernoRagnarock() {
      if (Objects.equals(PlayerInteractionUtil.useItemDefault(null, 1, null), InteractionResult.FAIL)) {
         this.updateSlayerInferno("couldn't use the axe");
      } else {
         secondaryTimestamp = InfernoBossController.INSTANCE.getTimestamp();
         altTimestamp = InfernoBossController.INSTANCE.getTimestamp() + 400L;
         NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "Ragnarock: channel started");
      }
   }

   private void updateSlayerInferno(String str) {
      secondaryTimestamp = null;
      HotbarSlotStack.INSTANCE.applyText("slayer-inferno-ragnarock");
      NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "Ragnarock: gave up, " + str);
   }

   public static final Unit resolveInfernoRagnarock() {
      if (INSTANCE.isSlayerInferno()) {
         INSTANCE.updateInfernoRagnarock();
      }

      return Unit.INSTANCE;
   }
}
