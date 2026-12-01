package zip.nebula.client.feature.slayer;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.ServerTickClock;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomLaserTracker;
public final class VoidgloomSummonController {
   public static final VoidgloomSummonController INSTANCE = new VoidgloomSummonController();
   public static final List items;
   public static final List secondaryItems;
   public static final List altItems;
   public static final Regex MATCH_PATTERN = new Regex("This ability is on cooldown for (\\d+)s\\.");
   public static final Regex ALT_MATCH_PATTERN = new Regex("Ragnarock was cancelled due to (?:being hit|taking damage)!");
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
   public static final CooldownTimer ALT_TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(4, DurationUnit.SECONDS), DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
   public static long timestamp;
   public static Long secondaryTimestamp;
   public static Long altTimestamp;
   public static Long fallbackTimestamp;
   public static boolean active;
   public static Long extraTimestamp;
   public static Long auxTimestamp;
   public static boolean secondaryActive;

   public final Regex getMATCH_PATTERN() {
      return MATCH_PATTERN;
   }

   public final boolean isSlayerVoidgloom() {
      return HotbarSlotStack.INSTANCE.isText("slayer-voidgloom-summons");
   }

   public final boolean isSlayerVoidgloomSecondary() {
      return HotbarSlotStack.INSTANCE.isText("slayer-voidgloom-ragnarock");
   }

   public final boolean isSummonReady() {
      return this.isSlayerVoidgloom()
         || this.isSlayerVoidgloomSecondary()
         || HotbarSlotStack.INSTANCE.isText("slayer-voidgloom-katana")
         || HotbarSlotStack.INSTANCE.isText("slayer-voidgloom-cloak");
   }

   public final boolean isSummonReadySecondary() {
      return this.isSummonReady() || ActionLockRegistry.INSTANCE.isAnyLockActive();
   }

   public final boolean isSecondaryActive() {
      return secondaryActive;
   }

   public final boolean isExtraTimestamp() {
      Long val = extraTimestamp;
      return val != null && ServerTickClock.INSTANCE.getTimestampAlt() - val <= 40L;
   }

   public final Integer getItems() {
      return SkyBlockMenuHelper.INSTANCE.findCount(items);
   }

   public final Integer getCount() {
      return VoidgloomSlayerMacroFeature.INSTANCE.isMacroReady() ? this.getItems() : null;
   }

   public final Integer getSecondaryItems() {
      return SkyBlockMenuHelper.INSTANCE.findCount(secondaryItems);
   }

   public final Integer getRagnarockAxe() {
      String[] strs = new String[]{"RAGNAROCK_AXE"};
      return SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
   }

   public final Integer getWitherCloak() {
      String[] strs = new String[]{"WITHER_CLOAK"};
      return SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
   }

   public final boolean shouldAuxTimestamp(long longVal) {
      if (this.getWitherCloak() != null) {
         Long val = auxTimestamp;
         if (val == null || longVal >= val) {
            return true;
         }
      }

      return false;
   }

   public final void setSlayerKillingbossweapon(int idx) {
      if (!this.isSummonReadySecondary() && !HotbarSlotStack.INSTANCE.isCount(idx, "slayer-killingbossweapon")) {
         if (HotbarSlotStack.INSTANCE.getTaskQueue().isEmpty() || HotbarSlotStack.INSTANCE.isTextPrimary("slayer-killingbossweapon")) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "slayer-killingbossweapon", null, 4, null);
            String macroName = VoidgloomSlayerMacroFeature.INSTANCE.getMacroName();
            int index = idx;
            CharSequence str = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx));
            Object obj;
            if (str.length() == 0) {
               String text = macroName;
               String text2 = "-";
               macroName = text;
               index = idx;
               obj = text2;
            } else {
               obj = str;
            }

            NebulaChatLogger.logText(macroName, "Base slot -> " + index + " (" + obj + ")");
         }
      }
   }

   public final void updateSlayerKillingmobsweapon() {
      if (HotbarSlotStack.INSTANCE.isText("slayer-killingmobsweapon")) {
         HotbarSlotStack.INSTANCE.applyText("slayer-killingmobsweapon");
      }
   }

   public final boolean canHandleCount(int idx, String str) {
      return HotbarSlotStack.INSTANCE.isCount(idx, str)
         && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == idx
         && !HotbarSwapManager.INSTANCE.isState();
   }

   public static boolean invokeWithDefaults(VoidgloomSummonController voidgloomSummonController, int idx, String str, int index, Object obj) {
      if ((index & 2) != 0) {
         str = "slayer-killingbossweapon";
      }

      return voidgloomSummonController.canHandleCount(idx, str);
   }

   public final boolean isSlayerKillingbossweapon() {
      return !this.isSummonReadySecondary() && HotbarSlotStack.INSTANCE.isTextPrimary("slayer-killingbossweapon");
   }

   public final boolean isSummonReadyAlt() {
      Integer secondaryItems2 = this.getSecondaryItems();
      if (secondaryItems2 != null) {
         int idx = secondaryItems2;
         if (!VoidgloomBossTracker.INSTANCE.isEnabled() && ServerTickClock.INSTANCE.getTimestampAlt() >= timestamp) {
            Integer intVal = SkyBlockItemUtils.applyWithDefaults(MinecraftAccessor.getPlayer().getInventory().getItem(idx), false, 1, null);
            if (intVal != null && ActionBarStatsParser.INSTANCE.isCount(intVal)) {
               timestamp = ServerTickClock.INSTANCE.getTimestampAlt() + 100L;
               NebulaChatLogger.logText(
                  VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Summons on hold: " + ActionBarStatsParser.INSTANCE.getCountPrimary() + " mana for a cost of " + intVal
               );
               return false;
            } else {
               NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Summoning with slot " + idx);
               this.updateCount(idx, "slayer-voidgloom-summons", ((kotlin.jvm.functions.Function0) VoidgloomSummonController::resolveVoidgloomSummon));
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public final boolean isSummonReadyFallback() {
      Integer intVal = this.resolveAltItems();
      if (intVal != null) {
         int idx = intVal;
         if (CooldownTimer.hasElapsedWithDefaults(ALT_TIMEOUT_DURATION, false, 1, null) && !JumpTrajectorySimulator.INSTANCE.isStatePrimary()) {
            this.updateCount(idx, "slayer-voidgloom-katana", ((kotlin.jvm.functions.Function0) VoidgloomSummonController::resolveVoidgloomSummonSecondary));
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public final boolean isSummonReadyExtra() {
      if (this.isSummonReadySecondary()) {
         return false;
      } else {
         Integer intVal = this.resolveAltItems();
         int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
         return (intVal != null && intVal == selectedSlot && CooldownTimer.hasElapsedWithDefaults(ALT_TIMEOUT_DURATION, false, 1, null)) && (this.shouldAltTimeout());
      }
   }

   public final boolean isSummonReadyAuxiliary() {
      Integer ragnarockAxe = this.getRagnarockAxe();
      if (ragnarockAxe != null) {
         int idx = ragnarockAxe;
         Long timestamp2 = VoidgloomLaserTracker.INSTANCE.getTimestamp();
         if (timestamp2 == null) {
            return false;
         } else {
            long val = timestamp2;
            Long val2 = fallbackTimestamp;
            if ((val2 == null || ServerTickClock.INSTANCE.getTimestampAlt() >= val2) && val >= 80L) {
               Integer intVal = SkyBlockItemUtils.applyWithDefaults(MinecraftAccessor.getPlayer().getInventory().getItem(idx), false, 1, null);
               if (intVal != null && ActionBarStatsParser.INSTANCE.isCount(intVal)) {
                  if (!active) {
                     NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Ragnarock skipped, not enough mana for " + intVal);
                  }

                  active = true;
                  return false;
               } else {
                  HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "slayer-voidgloom-ragnarock", null, 4, null);
                  NebulaChatLogger.logText(
                     VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
                     "Ragnarock: taking the axe from slot " + idx + " (" + val + "t until it must be active)"
                  );
                  return true;
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public final void updateVoidgloomSummon() {
      Integer witherCloak = this.getWitherCloak();
      if (witherCloak != null) {
         int idx = witherCloak;
         if (!this.isExtraTimestamp() && !ActionLockRegistry.INSTANCE.isAnyLockActive() && (!this.isSummonReady() || this.isSlayerVoidgloomSecondary())) {
            if (this.isSlayerVoidgloomSecondary()) {
               this.updateSlayerVoidgloom("the hand is needed for the cloak");
            }

            NebulaChatLogger.logText(
               VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), secondaryActive ? "Cloak: turning Creeper Veil off" : "Cloak: casting Creeper Veil"
            );
            this.updateCount(idx, "slayer-voidgloom-cloak", ((kotlin.jvm.functions.Function0) VoidgloomSummonController::resolveExtraTimestamp));
         }
      }
   }

   public final void updateVoidgloomSummonSecondary() {
      if (this.isSlayerVoidgloomSecondary()) {
         Long timestamp2 = VoidgloomLaserTracker.INSTANCE.getTimestamp();
         Integer ragnarockAxe = this.getRagnarockAxe();
         boolean flag = ragnarockAxe != null && this.canHandleCount(ragnarockAxe, "slayer-voidgloom-ragnarock");
         if (altTimestamp != null && !flag) {
            altTimestamp = null;
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Ragnarock: the axe was put away mid-channel");
         }

         if (timestamp2 == null) {
            this.updateSlayerVoidgloom("the lasers ended before it was active");
         } else if (ragnarockAxe == null) {
            this.updateSlayerVoidgloom("the axe left the hotbar");
         } else if (altTimestamp == null) {
            if (timestamp2 < 80L) {
               this.updateSlayerVoidgloom("too little laser time left for a channel");
            } else if (flag) {
               this.updateAltTimestamp(timestamp2);
            }
         }
      }
   }

   public final void setAltTimestamp(String str) {
      if (altTimestamp != null) {
         long val = altTimestamp;
         if (str.endsWith("CASTING")) {
            long timestampAlt = ServerTickClock.INSTANCE.getTimestampAlt();
            altTimestamp = null;
            fallbackTimestamp = timestampAlt + 400L;
            HotbarSlotStack.INSTANCE.applyText("slayer-voidgloom-ragnarock");
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Ragnarock active after " + (timestampAlt - val) + "t");
         }
      }
   }

   public final void extractAltMatch(String str) {
      if (ALT_MATCH_PATTERN.matches(str)) {
         this.updateAltTimestampSecondary();
      } else if (!Objects.equals(str, "Creeper Veil Activated!")
         && !str.endsWith("Creeper Veil De-activated!")) {
         long timestampAlt = ServerTickClock.INSTANCE.getTimestampAlt();
         if (str.startsWith("Not enough mana to summon")) {
            timestamp = timestampAlt + 100L;
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Summons on hold: not enough mana");
         } else {
            MatchResult match = MATCH_PATTERN.matchEntire(str);
            if (match != null) {
               List groups = match.getGroupValues();
               if (groups != null) {
                  String text = (String)groups.get(1);
                  if (text != null) {
                     int idx = Integer.parseInt(text);
                     this.triggerVoidgloomSummons(idx, timestampAlt);
                     return;
                  }
               }
            }
         }
      } else {
         this.updateSecondaryActive(str);
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfb3f60} ({@code Java_zip_nebula_client_lIIIllIIIIIIIIllIIIllIllllIlllIIllIlIIllIlIlIlIIlIlIIIIIIIIlIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIIIllIIIIIIIIllIIIllIllllIlllIIllIlIIllIlIlIlIIlIlIIIIIIIIlIlll}
    * @jniSymbol {@code IIlllIIlIIllIIIlIIIIIllllllllIllIIIllIllIlIlIIlllllllIIIIIlIlIll}
    */
   private final native void triggerVoidgloomSummons(int idx, long longVal);

   public final void setEntry(ClickInteractionEvent.StartUseItem startUseItem) {
      if (this.isSummonReady()) {
         HitResult hitResult = startUseItem.getHitResult();
         if ((
            hitResult instanceof EntityHitResult
               ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
               : null
         ) instanceof RemotePlayer) {
            startUseItem.cancel();
            MinecraftAccessor.getInstance().gameMode.useItem(MinecraftAccessor.getPlayer(), InteractionHand.MAIN_HAND);
            return;
         }
      }
   }

   public final void updateAltTimestamp() {
      altTimestamp = null;
      active = false;
      secondaryActive = false;
      extraTimestamp = null;
      HotbarSlotStack.INSTANCE.applyText("slayer-voidgloom-");
   }

   private boolean shouldAltTimeout() {
      if (JumpTrajectorySimulator.INSTANCE.isStatePrimary()) {
         return false;
      } else {
         ALT_TIMEOUT_DURATION.reset();
         secondaryTimestamp = ServerTickClock.INSTANCE.getTimestampAlt();
         InputController.INSTANCE.rightClick();
         return true;
      }
   }

   private Integer resolveAltItems() {
      return SkyBlockMenuHelper.INSTANCE.findCount(altItems);
   }

   private void updateCount(int idx, String str, Function0 action) {
      HotbarSlotStack.INSTANCE.processCount(idx, str, ((kotlin.jvm.functions.Function0) () -> VoidgloomSummonController.resolveText(str, action, idx)));
   }

   private void updateSecondaryActive(String str) {
      secondaryActive = Objects.equals(str, "Creeper Veil Activated!");
      extraTimestamp = null;
      if (secondaryActive) {
         auxTimestamp = ServerTickClock.INSTANCE.getTimestampAlt() + 200L;
      }

      NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Cloak: " + str);
   }

   private void updateAltTimestamp(long longVal) {
      altTimestamp = ServerTickClock.INSTANCE.getTimestampAlt();
      InputController.INSTANCE.rightClick();
      NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Ragnarock: channel started (" + longVal + "t until it must be active)");
   }

   private void updateAltTimestampSecondary() {
      if (altTimestamp != null) {
         altTimestamp = null;
         NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Ragnarock cancelled by damage, recasting if the lasers allow");
      }
   }

   private void updateSlayerVoidgloom(String str) {
      altTimestamp = null;
      HotbarSlotStack.INSTANCE.applyText("slayer-voidgloom-ragnarock");
      NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Ragnarock: gave up, " + str);
   }

   private static final boolean canHandleTimestamp(long longVal, Long longVal2) {
      return longVal2 != null && longVal - longVal2 <= 20L;
   }

   public static final Unit resolveVoidgloomSummon() {
      if (MovementController.INSTANCE.isMovementLocked()) {
         NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Summon skipped, still sneaking");
         return Unit.INSTANCE;
      } else {
         timestamp = ServerTickClock.INSTANCE.getTimestampAlt() + 40L;
         InputController.INSTANCE.rightClick();
         return Unit.INSTANCE;
      }
   }

   public static final Unit resolveVoidgloomSummonSecondary() {
      INSTANCE.shouldAltTimeout();
      return Unit.INSTANCE;
   }

   public static final Unit resolveExtraTimestamp() {
      extraTimestamp = ServerTickClock.INSTANCE.getTimestampAlt();
      InputController.INSTANCE.rightClick();
      return Unit.INSTANCE;
   }

   public static final Unit resolveText(String str, Function0 action, int idx) {
      if (HotbarSlotStack.INSTANCE.isText(str)) {
         action.invoke();
      }

      HotbarSlotStack.INSTANCE.processCount(idx, str);
      return Unit.INSTANCE;
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      String[] strs = new String[]{"TERMINATOR", "JUJU_SHORTBOW"};
      items = CollectionsKt.listOf(strs);
      strs = new String[]{"SUMMONING_RING", "NECROMANCER_SWORD", "REAPER_SCYTHE"};
      secondaryItems = CollectionsKt.listOf(strs);
      strs = new String[]{"VORPAL_KATANA", "VOIDEDGE_KATANA", "ATOMSPLIT_KATANA"};
      altItems = CollectionsKt.listOf(strs);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfb3f60}
    * JNI Export: {@code Java_zip_nebula_client_lIIIllIIIIIIIIllIIIllIllllIlllIIllIlIIllIlIlIlIIlIlIIIIIIIIlIlll__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIIIllIIIIIIIIllIIIllIllllIlllIIllIlIIllIlIlIlIIlIlIIIIIIIIlIlll}
    */
   private static native void $obliqa();
}
