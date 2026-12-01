package zip.nebula.client.feature.slayer.core;

import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.inventory.ClickAction;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class TwilightArrowPoisonManager extends SlayerConsumableRestocker {
   public static final TwilightArrowPoisonManager INSTANCE = new TwilightArrowPoisonManager();
   public static final long EMPTY_SACK_COOLDOWN = DurationKt.toDuration(2, DurationUnit.MINUTES);
   public static final long GFS_RESPONSE_TIMEOUT = DurationKt.toDuration(5, DurationUnit.SECONDS);
   public static final long GFS_COMMAND_COOLDOWN = DurationKt.toDuration(2, DurationUnit.SECONDS);
   public static final long SACK_GUI_TIMEOUT = DurationKt.toDuration(5, DurationUnit.SECONDS);
   public static final long INSERT_SETTLE_DELAY = DurationKt.toDuration(1300, DurationUnit.MILLISECONDS);
   public static Instant sackEmptyUntil = Instant.Companion.getDISTANT_PAST();
   public static boolean allowAutoBuy;
   public static Instant pendingGfsSentAt;
   public static Instant nextGfsAllowedAt = Instant.Companion.getDISTANT_PAST();
   public static int consecutiveGfsMisses;
   public static boolean inventoryFullWarned;
   public static TwilightArrowPoisonManager.StashStage stashStage;
   public static boolean expectedMenuOpen;
   public static final CooldownTimer stageTimer = new CooldownTimer(KotlinStdlib.durationZero());
   public static final CooldownTimer clickDelayTimer = new CooldownTimer(
      DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
      null
   );

   private void markSacksEmpty(String str) {
      pendingGfsSentAt = null;
      consecutiveGfsMisses = 0;
      sackEmptyUntil = KotlinStdlib.instantPlus(System.INSTANCE.now(), EMPTY_SACK_COOLDOWN);
      NebulaChatLogger.processTextPrimary(
         this.getLogTag(),
         str
            + ", "
            + (
               allowAutoBuy && !this.isRestockDisabled()
                  ? "buying more between mobs"
                  : "trying again in " + KotlinReflectBridge.Duration_getInWholeMinutes_impl(EMPTY_SACK_COOLDOWN) + " minutes"
            )
      );
   }

   private void transitionStashStage(TwilightArrowPoisonManager.StashStage stashStage2) {
      stashStage = stashStage2;
      expectedMenuOpen = false;
      stageTimer.reset();
   }

   @Override
   public void onRestockReset() {
      stashStage = null;
      expectedMenuOpen = false;
   }

   public final boolean needsRestockPurchase() {
      return this.canAttemptRestock() && this.isOnEmptySackCooldown() && this.countInventoryStock() == 0;
   }

   public final void requestFromSacks(boolean flag) {
      Instant instant = System.INSTANCE.now();
      if (pendingGfsSentAt == null && !this.isRunning() && !this.isOnEmptySackCooldown() && instant.compareTo(nextGfsAllowedAt) >= 0) {
         if (SkyBlockMenuHelper.INSTANCE.getCountSecondary() == 0) {
            if (!inventoryFullWarned) {
               NebulaChatLogger.logText(this.getLogTag(), "No free inventory slot to take a " + this.getBazaarItemId() + " from your sacks");
            }

            inventoryFullWarned = true;
         } else {
            inventoryFullWarned = false;
            allowAutoBuy = flag;
            pendingGfsSentAt = instant;
            nextGfsAllowedAt = KotlinStdlib.instantPlus(instant, GFS_COMMAND_COOLDOWN);
            NebulaChatLogger.valueWithDefaults("/gfs twilight_arrow_poison 1", false, 2, null);
            NebulaChatLogger.logText(this.getLogTag(), "Taking a " + this.getBazaarItemId() + " from your sacks");
         }
      }
   }

   @Subscribe
   public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
      sackEmptyUntil = Instant.Companion.getDISTANT_PAST();
      pendingGfsSentAt = null;
      nextGfsAllowedAt = Instant.Companion.getDISTANT_PAST();
      consecutiveGfsMisses = 0;
   }

   private void handleGfsTimeout() {
      pendingGfsSentAt = null;
      int idx = consecutiveGfsMisses;
      consecutiveGfsMisses = idx + 1;
      if (consecutiveGfsMisses >= 3) {
         this.markSacksEmpty("No " + this.getBazaarItemId() + " came from your sacks 3 times in a row");
      } else {
         String logTag = this.getLogTag();
         String bazaarItemId = this.getBazaarItemId();
         long val = KotlinStdlib.durationInWholeSeconds(GFS_RESPONSE_TIMEOUT);
         String str = bazaarItemId;
         NebulaChatLogger.logText(logTag, "No " + str + " came from your sacks within " + val + "s, asking again");
      }
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(inventoryOpened.getInventory().getText())).toString();

      expectedMenuOpen = switch (stashStage) {
         case SACK_OF_SACKS -> Objects.equals(str, "Sack of Sacks");
         case SLAYER_SACK -> str.contains("Slayer Sack");
         case null, default -> false;
      };
      if (expectedMenuOpen) {
         clickDelayTimer.reset();
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (MinecraftAccessor.getPlayer() != null) {
         if (pendingGfsSentAt != null) {
            Instant instant = pendingGfsSentAt;
            if (INSTANCE.countInventoryStock() > 0) {
               String logTag = INSTANCE.getLogTag();
               String bazaarItemId = INSTANCE.getBazaarItemId();
               long val = KotlinStdlib.durationInWholeMillis(KotlinStdlib.instantMinus(System.INSTANCE.now(), instant));
               String str = bazaarItemId;
               NebulaChatLogger.logText(logTag, "Took a " + str + " from your sacks after " + val + "ms");
               pendingGfsSentAt = null;
               consecutiveGfsMisses = 0;
            } else if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), instant), GFS_RESPONSE_TIMEOUT) > 0
               )
             {
               INSTANCE.handleGfsTimeout();
            }
         }

         if (this.isRunning()) {
            if (stashStage != null) {
               TwilightArrowPoisonManager.StashStage stashStage2 = stashStage;
               this.tickStashStage(stashStage2);
            }
         }
      }
   }

   private void abortStash(String str) {
      NebulaChatLogger.processTextPrimary(
         this.getLogTag(), str + ". The " + this.getBazaarItemId() + " stay in your inventory, where every arrow you shoot uses one."
      );
      this.finishRestockAndResume();
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      if (pendingGfsSentAt != null && Objects.equals(str, "You have no Twilight Arrow Poison in your Sacks!")) {
         this.markSacksEmpty("No " + this.getBazaarItemId() + " left in your sacks");
      }

      if (pendingGfsSentAt != null && str.startsWith("Command Failed: This command is on cooldown!")) {
         NebulaChatLogger.logText(
            this.getLogTag(), "/gfs is on cooldown, asking again in " + KotlinStdlib.durationInWholeSeconds(GFS_COMMAND_COOLDOWN) + "s"
         );
         pendingGfsSentAt = null;
         nextGfsAllowedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), GFS_COMMAND_COOLDOWN);
      }

      if (stashStage == TwilightArrowPoisonManager.StashStage.SACK_OF_SACKS
         && str.startsWith("You do not have the Sack of Sacks unlocked!")) {
         this.abortStash("You don't have the Sack of Sacks");
      }
   }

   private boolean isOnEmptySackCooldown() {
      return System.INSTANCE.now().compareTo(sackEmptyUntil) < 0;
   }

   public TwilightArrowPoisonManager() {
      super("TAP", "TWILIGHT_ARROW_POISON", "Twilight Arrow Poison", "Twilight Arrow Poison", "TAP", MacroInterruptType.TAP);
   }

   @Override
   public void onRestockMenuReady() {
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      sackEmptyUntil = Instant.Companion.getDISTANT_PAST();
      this.transitionStashStage(TwilightArrowPoisonManager.StashStage.SACK_OF_SACKS);
      NebulaChatLogger.valueWithDefaults("/sacks", false, 2, null);
   }

   private void tickStashStage(TwilightArrowPoisonManager.StashStage stashStage2) {
      if (stashStage2 == TwilightArrowPoisonManager.StashStage.INSERTED) {
         if (KotlinStdlib.durationCompare(stageTimer.getElapsedDuration(), INSERT_SETTLE_DELAY) >= 0) {
            if (this.countInventoryStock() > 0) {
               this.abortStash("Your Slayer Sack didn't take them, it may be full");
            } else {
               NebulaChatLogger.logText(this.getLogTag(), "Put the " + this.getBazaarItemId() + " into your Slayer Sack");
               this.finishRestockAndResume();
            }
         }
      } else if (KotlinStdlib.durationCompare(stageTimer.getElapsedDuration(), SACK_GUI_TIMEOUT) > 0) {
         this.abortStash("Your " + (stashStage2 == TwilightArrowPoisonManager.StashStage.SACK_OF_SACKS ? "Sack of Sacks" : "Slayer Sack") + " didn't open");
      } else if (expectedMenuOpen && CooldownTimer.hasElapsedWithDefaults(clickDelayTimer, false, 1, null)) {
         if (stashStage2 == TwilightArrowPoisonManager.StashStage.SACK_OF_SACKS) {
            String[] strs = new String[]{"SLAYER_SACK"};
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountSecondary(strs);
            if (intVal != null) {
               int idx = intVal;
               SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, ClickAction.SECONDARY, null, 4, null);
               this.transitionStashStage(TwilightArrowPoisonManager.StashStage.SLAYER_SACK);
            } else {
               this.abortStash("No Slayer Sack in your Sack of Sacks");
            }
         } else {
            String[] strs2 = new String[]{"Insert inventory"};
            Integer intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountAuxiliary(strs2);
            if (intVal2 != null) {
               int index = intVal2;
               SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index, ClickAction.PRIMARY, null, 4, null);
               this.transitionStashStage(TwilightArrowPoisonManager.StashStage.INSERTED);
            } else {
               this.abortStash("No Insert inventory button in your Slayer Sack");
            }
         }
      }
   }

   

   public static enum StashStage {
      SACK_OF_SACKS,
      SLAYER_SACK,
      INSERTED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
