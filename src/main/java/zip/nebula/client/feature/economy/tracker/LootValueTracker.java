package zip.nebula.client.feature.economy.tracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.SkyBlockEvents.PurseUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.network.http.SkyBlockItemApiClient;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.item.SacksChatTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemIconResolver;
import zip.nebula.client.skyblock.item.SkyblockItemIdResolver;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.economy.auction.AuctionBuyerTask;
import zip.nebula.client.feature.economy.auction.AuctionMacroFeature;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.CompactionPriceResolver;
import zip.nebula.client.feature.economy.bazaar.PriceBasisMode;
import zip.nebula.client.feature.economy.bazaar.RecipeCompressionGraph;
public final class LootValueTracker {
   public static final LootValueTracker INSTANCE = new LootValueTracker();
   public static final long TIMESTAMP = DurationKt.toDuration(2, DurationUnit.SECONDS);
   public static final Regex MATCH_PATTERN = new Regex("You caught (?:x(\\d[\\d,]*)|an?) (.+?) Shards?!");
   public static final ItemDropLedger expectingRNGDrop = new ItemDropLedger(((kotlin.jvm.functions.Function1) str -> LootValueTracker.resolveContextForLabel((java.lang.String) str)));
   public static final PurseTransactionLedger expired = new PurseTransactionLedger();
   public static final HashMap cacheMap = new HashMap();
   public static final SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
   public static double distance;
   public static boolean enabled;
   public static boolean enabledPrimary;
   public static boolean enabledSecondary;

   public static final Unit onItems(List list, String str, MacroBase macroBase) {

      for (ItemDropLedger.Gain gain : ((Iterable<ItemDropLedger.Gain>)(list))) {
         RecipeCompressionGraph.Family family = CompactionPriceResolver.INSTANCE.getRecipeGraph().resolveFamily(gain.getKey());
         double value2 = CompactionPriceResolver.INSTANCE.resolveEffectivePrice(gain.getKey());
         double value3 = (double)gain.getRootUnits() * value2;
         long rootUnits = gain.getRootUnits();
         String root = family.getRoot();
         String key = gain.getKey();
         long factor = family.getFactor();
         String text = ProfitTrackerLogger.INSTANCE.formatTextPrimary(value2);
         PriceBasisMode priceBasisMode = ProfitTrackerFeature.INSTANCE.getPriceBasisMode();
         String text2 = ProfitTrackerLogger.INSTANCE.formatText(value3);
         String text3 = CompactionPriceResolver.INSTANCE.describePricingChain(gain.getKey());
         String text4 = text2;
         PriceBasisMode priceBasisMode2 = priceBasisMode;
         String text5 = text;
         long val = factor;
         String text6 = key;
         String text7 = root;
         long val2 = rootUnits;
         ProfitTrackerLogger.INSTANCE.logProfitPrimary(
            "Valued " + val2 + " " + text7 + " as " + text6 + " (x" + val + "): " + text5 + "/root by " + priceBasisMode2 + " = " + text4 + ". Tiers: " + text3
         );
         if (value2 <= 0.0) {
            ProfitTrackerLogger.INSTANCE.logProfitPrimary("No price for any tier of " + gain.getKey() + ", gain counts 0");
         }

         INSTANCE.applyLabel(gain.getKey(), (double)gain.getRootUnits() / (double)family.getFactor(), value3, str, macroBase);
      }

      return Unit.INSTANCE;
   }

   private void handleDropped(List list, String str, MacroBase macroBase) {
      if (!list.isEmpty()) {
         if (macroBase == null) {
            ProfitTrackerLogger.INSTANCE.logProfitPrimary("Dropped " + list.size() + " gain(s) from " + str + ", no macro running");
         } else {
            CompactionPriceResolver.INSTANCE.ensurePricesLoaded(((kotlin.jvm.functions.Function0) () -> LootValueTracker.onItems(list, str, macroBase)));
         }
      }
   }

   public final void resetState() {
      snapshotStateMap.clear();
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      long nowMs = System.currentTimeMillis();
      String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
      expired.processText(str, nowMs);
      SacksChatTracker.Update update = SacksChatTracker.INSTANCE.resolveDisplayComponent(receive.getMessage());
      if (update != null && !this.isReadyPrimary()) {
         ProfitTrackerLogger profitTrackerLogger;
         String text;
         label62: {
            profitTrackerLogger = ProfitTrackerLogger.INSTANCE;
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (activeMacro != null) {
               text = activeMacro.getMacroName();
               if (text != null) {
                  break label62;
               }
            }

            text = "none";
         }

         boolean isSecondaryActive = SkyBlockProfileTracker.INSTANCE.isSecondaryActive();
         String text2 = text;
         profitTrackerLogger.logProfitPrimary("Ignored sack message, not tracking (macro " + text2 + ", on SkyBlock " + isSecondaryActive + "): \"" + str + "\"");
      } else if (this.isReadyPrimary()) {
         if (update == null) {
            MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
            if (match != null) {
               String text3 = SkyblockItemIdResolver.INSTANCE.parseShardDisplayName(match.getGroupValues().get(2) + " Shard");
               if (text3 != null) {
                  String text4 = text3;
                  Long parsedLong = StringsKt.toLongOrNull(
                     ((String)match.getGroupValues().get(1)).replace(",", "")
                  );
                  long val = parsedLong != null ? parsedLong : 1L;
                  ProfitTrackerLogger.INSTANCE.logProfitPrimary("Hunting box shard " + val + "x " + text4 + " from \"" + str + "\"");
                  processLootValueTracker(
                     this,
                     CollectionsKt.listOf(new ItemDropLedger.Gain(text4, val * CompactionPriceResolver.INSTANCE.getRecipeGraph().resolveFamily(text4).getFactor())),
                     "hunting box",
                     null,
                     4,
                     null
                  );
               }
            } else {
               LootValueTracker.RareDropChatParser.Drop drop = LootValueTracker.RareDropChatParser.INSTANCE.parseText(str);
               if (drop != null) {
                  LootValueTracker.RareDropChatParser.Drop drop2 = drop;
                  this.applyLabel(drop2.getName(), drop2.getAmount(), "RNG drop from \"" + str + "\"", nowMs);
               }
            }
         } else {
            ProfitTrackerLogger profitTrackerLogger2 = ProfitTrackerLogger.INSTANCE;
            String text5 = str;
            int count = update.getItems().size();
            CharSequence formatted = KotlinStdlib.joinToString(update.getItems(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) itemDelta -> LootValueTracker.resolveTextForTrackedItem((SacksChatTracker.ItemDelta) itemDelta)), 31);
            Object obj;
            if (formatted.length() == 0) {
               int idx = count;
               ProfitTrackerLogger profitTrackerLogger3 = profitTrackerLogger2;
               String text6 = "none, hover text missing?";
               profitTrackerLogger2 = profitTrackerLogger3;
               text5 = str;
               count = idx;
               obj = text6;
            } else {
               obj = formatted;
            }

            Object item2 = obj;
            int index = count;
            String text7 = text5;
            profitTrackerLogger2.logProfitPrimary("Sack message \"" + text7 + "\" parsed " + index + " item(s): " + item2);
            Iterable items = update.getItems();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));

            for (Object item : items) {
               SacksChatTracker.ItemDelta itemDelta2 = (SacksChatTracker.ItemDelta)item;
               list.add(itemDelta2.getName());
            }

            this.applyItemSet(CollectionsKt.toSet((List)list), ((kotlin.jvm.functions.Function1) map -> LootValueTracker.onContext(update, nowMs, (java.util.Map) map)));
         }
      }
   }

   private String resolveNone() {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro == null) {
         return "none";
      } else {
         MacroBase macroBase = activeMacro;
         MacroStatsTracker.NamedEntry text = macroBase.getSessionStats().getText("Profit");
         return ProfitTrackerLogger.INSTANCE.formatText(text.getDistance()) + " (" + ProfitTrackerLogger.INSTANCE.formatText(text.getDistancePrimary()) + "/h)";
      }
   }

   public static final CharSequence resolveTextForTrackedItem(SacksChatTracker.ItemDelta itemDelta) {
      return itemDelta.getName() + " " + itemDelta.getAmount();
   }

   public static final Unit resolveExpectedDrop(String str, int idx, String str2, long longVal, Map map) {
      String value = (String)MapsKt.getValue(map, str);
      ProfitTrackerLogger.INSTANCE.logProfitPrimary("Expected drop " + idx + "x " + str + " (" + value + "), " + str2);
      if (!INSTANCE.canHandleLabel(value)) {
         expectingRNGDrop.registerText(value, idx, longVal);
      }

      return Unit.INSTANCE;
   }

   private boolean canHandleLabel(String str) {
      return Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), MiningMacroFeature.INSTANCE)
         && MiningMacroFeature.INSTANCE.getMiningTarget() == 6
         && str.endsWith("_GEM");
   }

   public static void processLootValueTracker(LootValueTracker lootValueTracker, String str, double doubleVal, double doubleVal2, String str2, MacroBase macroBase, int idx, Object obj) {
      if ((idx & 16) != 0) {
         macroBase = MacroLifecycleManager.INSTANCE.getActiveMacro();
      }

      lootValueTracker.applyLabel(str, doubleVal, doubleVal2, str2, macroBase);
   }

   public static final Unit onContext(SacksChatTracker.Update update, long longVal, Map map) {
      HashMap map2 = new HashMap();

      for (SacksChatTracker.ItemDelta itemDelta : ((Iterable<SacksChatTracker.ItemDelta>)(update.getItems()))) {
         String value = (String)MapsKt.getValue(map, itemDelta.getName());
         if (INSTANCE.canHandleLabel(value)) {
            int amount = itemDelta.getAmount();
            String name = itemDelta.getName();
            ProfitTrackerLogger.INSTANCE.logProfitPrimary("Skipped sack " + name + " " + amount + " (" + value + "), counted by the gemstone tracker");
         } else {
            map2.merge(value, itemDelta.getAmount(), ((java.util.function.BiFunction) (arg, obj) -> LootValueTracker.resolveIndexForFunction(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)));
         }
      }

      processLootValueTracker(INSTANCE, expectingRNGDrop.resolveItemsAlt(map2, longVal), "sacks", null, 4, null);
      return Unit.INSTANCE;
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      long nowMs = System.currentTimeMillis();
      Screen screen = MinecraftAccessor.getInstance().gui.screen();
      if (screen instanceof AbstractContainerScreen) {
         expired.applyTimestamp(nowMs + 1000L);
      }

      String str;
      boolean flag;
      label58: {
         flag = screen instanceof AbstractContainerScreen;
         if (screen != null) {
            Component title = screen.getTitle();
            if (title != null) {
               str = title.getString();
               break label58;
            }
         }

         str = null;
      }

      this.applyEnabled(flag, str);
      double value2 = expired.resolveDistance(nowMs);
      if (value2 > 0.0) {
         processLootValueTracker(this, "COINS", value2, value2, "purse", null, 16, null);
      }

      if (!this.isReadyPrimary()) {
         LootValueTracker.InventoryBaselineTracker.invokeWithDefaults(LootValueTracker.InventoryBaselineTracker.INSTANCE, "not tracking", 0L, 2, null);
      } else {
         if (BazaarAutomationManager.INSTANCE.isRunning() || AuctionBuyerTask.INSTANCE.isRunning() || AuctionMacroFeature.INSTANCE.getCurrentState() == AuctionMacroFeature.AuctionMacroState.Buying) {
            LootValueTracker.InventoryBaselineTracker.INSTANCE.processText("bazaar or auction purchase", TIMESTAMP);
         } else if (this.isReady()) {
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(LootValueTracker.InventoryBaselineTracker.INSTANCE.getLookupMap().entrySet()))) {
               String key = (String)entry.getKey();
               int idx = ((Number)entry.getValue()).intValue();
               if (this.canHandleLabel(key)) {
                  ProfitTrackerLogger.INSTANCE.logProfitPrimary("Skipped inventory " + key + " " + idx + ", counted by the gemstone tracker");
               } else {
                  expectingRNGDrop.registerTextPrimary(key, idx, nowMs);
               }
            }
         } else {
            LootValueTracker.InventoryBaselineTracker.invokeWithDefaults(LootValueTracker.InventoryBaselineTracker.INSTANCE, "macro paused", 0L, 2, null);
         }

         processLootValueTracker(this, expectingRNGDrop.resolveItemsPrimary(nowMs), "inventory or RNG", null, 4, null);
      }
   }

   public final boolean isReady() {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      return ((activeMacro != null) && (!activeMacro.isPaused())) && SkyBlockProfileTracker.INSTANCE.isSecondaryActive();
   }

   private boolean isReadyPrimary() {
      return MacroLifecycleManager.INSTANCE.getActiveMacro() != null && SkyBlockProfileTracker.INSTANCE.isSecondaryActive();
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      ProfitTrackerLogger.INSTANCE.logProfitPrimary("World changed, purse increases blocked for 5000ms");
      LootValueTracker.InventoryBaselineTracker.INSTANCE.applyText("world changed");
      expired.applyTimestamp(System.currentTimeMillis() + 5000L);
   }

   private void applyEnabled(boolean flag, String str) {
      if (this.isReadyPrimary() != enabled) {
         String text;
         ProfitTrackerLogger profitTrackerLogger;
         String text2;
         label55: {
            profitTrackerLogger = ProfitTrackerLogger.INSTANCE;
            text2 = this.isReadyPrimary() ? "started" : "stopped";
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (activeMacro != null) {
               text = activeMacro.getMacroName();
               if (text != null) {
                  break label55;
               }
            }

            text = "none";
         }

         SkyBlockProfileTracker.Stage entry = SkyBlockProfileTracker.INSTANCE.getEntry();
         boolean isSecondaryActive = SkyBlockProfileTracker.INSTANCE.isSecondaryActive();
         String text3 = text;
         String text4 = text2;
         profitTrackerLogger.logProfitPrimary("Tracking " + text4 + " (macro " + text3 + ", on SkyBlock " + isSecondaryActive + ", location " + entry + ")");
      }

      if (this.isReady() != enabledPrimary) {
         String text5 = this.isReady() ? "on" : "off";
         MacroBase activeMacro2 = MacroLifecycleManager.INSTANCE.getActiveMacro();
         ProfitTrackerLogger.INSTANCE.logProfitPrimary("Active " + text5 + " (paused " + (activeMacro2 != null ? activeMacro2.isPaused() : null) + ")");
      }

      if (flag != enabledSecondary) {
         ProfitTrackerLogger.INSTANCE
            .logProfitPrimary(
               flag
                  ? "Container \"" + (str != null ? NebulaRuntime.parseTextSecondary(str) : null) + "\" opened, purse increases blocked while open"
                  : "Container closed, purse increases blocked for 1000ms more"
            );
      }

      enabled = this.isReadyPrimary();
      enabledPrimary = this.isReady();
      enabledSecondary = flag;
   }

   @Subscribe
   public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
      ProfitTrackerLogger.INSTANCE.logProfitPrimary("Macro stopped, session profit " + this.resolveNone() + ", unsent analytics " + ProfitTrackerLogger.INSTANCE.formatText(distance));
      this.handleDropped(expectingRNGDrop.resolveItems(System.currentTimeMillis()), "macro stop", stopped.getMacro());
      expired.processTarget();
      LootValueTracker.InventoryBaselineTracker.invokeWithDefaults(LootValueTracker.InventoryBaselineTracker.INSTANCE, "macro stopped", 0L, 2, null);
   }

   public final double getDistance() {
      double value2;
      String str;
      ProfitTrackerLogger profitTrackerLogger;
      String text;
      label14: {
         value2 = distance;
         distance = 0.0;
         profitTrackerLogger = ProfitTrackerLogger.INSTANCE;
         text = ProfitTrackerLogger.INSTANCE.formatText(value2);
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            str = activeMacro.getMacroName();
            if (str != null) {
               break label14;
            }
         }

         str = "no macro";
      }

      String text2 = this.resolveNone();
      String text3 = str;
      String text4 = text;
      profitTrackerLogger.logProfitPrimary("Sending " + text4 + " profit to the backend (" + text3 + ", session total " + text2 + ")");
      return value2;
   }

   public static final HashMap getCacheMap() {
      return cacheMap;
   }

   public final void handleExternalTracker(double doubleVal) {
      processLootValueTracker(this, null, 0.0, doubleVal, "external tracker", null, 16, null);
   }

   public static final Integer resolveIndexForFunction(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   static {
      CompactionPriceResolver.INSTANCE.fetchRecipesAsync();
   }

   public final void applyLabel(String str, int idx, String str2) {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         MacroBase macroBase = activeMacro;
         CompactionPriceResolver.INSTANCE.ensurePricesLoaded(((kotlin.jvm.functions.Function0) () -> LootValueTracker.onLabel(str, idx, str2, macroBase)));
      }
   }

   public static final CharSequence resolveTextForTrackedItemAlt(LootValueTracker.TrackedItem trackedItem) {
      return trackedItem.getLabel() + " " + ProfitTrackerLogger.INSTANCE.formatText(trackedItem.getValue());
   }

   public static void processLootValueTracker(LootValueTracker lootValueTracker, List list, String str, MacroBase macroBase, int idx, Object obj) {
      if ((idx & 4) != 0) {
         macroBase = MacroLifecycleManager.INSTANCE.getActiveMacro();
      }

      lootValueTracker.handleDropped(list, str, macroBase);
   }

   private void applyItemSet(Set set, Function1 callback) {
      if (!cacheMap.keySet().containsAll(set)) {
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new LootValueTracker.ResolvedItemTask(set, callback, null));
      } else {
         Iterable iterable = set;
         HashMap map = cacheMap;
         LinkedHashMap map2 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
         Map map3 = map2;

         for (Object item : iterable) {
            String str = (String)item;
            String value = (String)MapsKt.getValue(map, str);
            map3.put(item, value);
         }

         callback.invoke(map3);
      }
   }

   private void applyLabel(String str, double doubleVal, double doubleVal2, String str2, MacroBase macroBase) {
      if (macroBase == null) {
         String text = ProfitTrackerLogger.INSTANCE.formatText(doubleVal2);
         String text2 = str;
         if (str == null) {
            text2 = str2;
         }

         ProfitTrackerLogger.INSTANCE.logProfitPrimary("Dropped " + text + " from " + text2 + ", no macro running");
      } else if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && Math.abs(doubleVal2) <= Double.MAX_VALUE && !(doubleVal2 <= 0.0)) {
         macroBase.getSessionStats().getText("Profit").applyDistance(doubleVal2);
         boolean flag = macroBase.getParentModule().getRequiredRole().compareTo(Role.Premium) <= 0;
         if (flag) {
            distance += doubleVal2;
         }

         if (str != null) {
            Map map;
            LootValueTracker.TrackedItem trackedItem;
            label94: {
               LootValueTracker.TrackedItem trackedItem2 = (LootValueTracker.TrackedItem)snapshotStateMap.get(str);
               map = snapshotStateMap;
               if (trackedItem2 != null) {
                  trackedItem = LootValueTracker.TrackedItem.copyWithDefaults(trackedItem2, null, trackedItem2.getAmount() + doubleVal, trackedItem2.getValue() + doubleVal2, 1, null);
                  if (trackedItem != null) {
                     break label94;
                  }
               }

               trackedItem = new LootValueTracker.TrackedItem(str, doubleVal, doubleVal2);
            }

            LootValueTracker.TrackedItem trackedItem3 = trackedItem;
            map.put(str, trackedItem3);
         }

         ProfitTrackerLogger profitTrackerLogger = ProfitTrackerLogger.INSTANCE;
         String text3 = ProfitTrackerLogger.INSTANCE.formatText(doubleVal2);
         String text4 = str;
         if (str == null) {
            text4 = "external";
         }

         String text5 = ProfitTrackerLogger.INSTANCE.formatTextPrimary(doubleVal);
         String macroName = macroBase.getMacroName();
         String text6 = this.resolveNone();
         String text7 = flag ? ProfitTrackerLogger.INSTANCE.formatText(distance) : "n/a";
         String text8 = text6;
         String text9 = macroName;
         String text10 = text5;
         String text11 = text4;
         String text12 = text3;
         profitTrackerLogger.logProfitPrimary(
            "Counted +"
               + text12
               + " from "
               + text11
               + " via "
               + str2
               + " ("
               + text10
               + " items) for "
               + text9
               + ", session total "
               + text8
               + ", unsent analytics "
               + text7
         );
         if (doubleVal2 >= 5.0E7) {
            profitTrackerLogger = ProfitTrackerLogger.INSTANCE;
            text3 = ProfitTrackerLogger.INSTANCE.formatText(doubleVal2);
            text4 = str;
            if (str == null) {
               text4 = str2;
            }

            String text13 = this.getLabel().replace("\n", " | ");
            String text14 = text4;
            String text15 = text3;
            profitTrackerLogger.logProfit("Large count of " + text15 + " from " + text14 + " via " + str2 + ". Tracker state: " + text13);
         }
      } else {
         if (doubleVal2 != 0.0) {
            String text16 = ProfitTrackerLogger.INSTANCE.formatText(doubleVal2);
            String text17 = str;
            if (str == null) {
               text17 = str2;
            }

            boolean isSecondaryActive = SkyBlockProfileTracker.INSTANCE.isSecondaryActive();
            boolean matched = Math.abs(doubleVal2) <= Double.MAX_VALUE;
            boolean matched2 = isSecondaryActive;
            String text18 = text17;
            String text19 = text16;
            ProfitTrackerLogger.INSTANCE.logProfitPrimary("Dropped " + text19 + " from " + text18 + " (on SkyBlock " + matched2 + ", finite " + matched + ")");
         }
      }
   }

   public final List resolveItemsForCount(int idx) {
      Iterable values = snapshotStateMap.values();
      return CollectionsKt.take(CollectionsKt.sortedWith(values, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         LootValueTracker.TrackedItem cmpTrackedItem = (LootValueTracker.TrackedItem)_cmpB1;
         Comparable cmpValue = cmpTrackedItem.getValue();
         cmpTrackedItem = (LootValueTracker.TrackedItem)_cmpA1;
         Comparable cmpComparable = cmpValue;
         return ComparisonsKt.compareValues(cmpComparable, cmpTrackedItem.getValue());
      })), idx);
   }

   private void applyLabel(String str, int idx, String str2, long longVal) {
      this.applyItemSet(SetsKt.setOf(str), ((kotlin.jvm.functions.Function1) map -> LootValueTracker.resolveExpectedDrop(str, idx, str2, longVal, (java.util.Map) map)));
   }

   public static final RecipeCompressionGraph.Family resolveContextForLabel(String str) {
      return CompactionPriceResolver.INSTANCE.getRecipeGraph().resolveFamily(str);
   }

   public final void applyLabelPrimary(String str, int idx, String str2) {
      if (this.isReadyPrimary()) {
         this.applyLabel(str, idx, str2, System.currentTimeMillis());
      }
   }

   @Subscribe
   public final void onPurseUpdateEvent(PurseUpdateEvent purseUpdateEvent) {
      double value2;
      String str;
      ProfitTrackerLogger profitTrackerLogger;
      String text;
      String text2;
      String text3;
      label14: {
         value2 = purseUpdateEvent.getNewPurse() - purseUpdateEvent.getOldPurse();
         profitTrackerLogger = ProfitTrackerLogger.INSTANCE;
         text = ProfitTrackerLogger.INSTANCE.formatText(purseUpdateEvent.getOldPurse());
         text2 = ProfitTrackerLogger.INSTANCE.formatText(purseUpdateEvent.getNewPurse());
         text3 = ProfitTrackerLogger.INSTANCE.resolveText(value2);
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            str = activeMacro.getMacroName();
            if (str != null) {
               break label14;
            }
         }

         str = "none";
      }

      boolean isReady = this.isReady();
      String text4 = str;
      String text5 = text3;
      String text6 = text2;
      String text7 = text;
      profitTrackerLogger.logProfitPrimary("Purse " + text7 + " -> " + text6 + " (" + text5 + "), macro " + text4 + ", active " + isReady);
      expired.resolveDistance(value2, this.isReady(), System.currentTimeMillis());
   }

   public final String getLabel() {
      StringBuilder stringBuilder;
      long val;
      Object str;
      label26: {
         stringBuilder = new StringBuilder();
         val = System.currentTimeMillis();
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            str = activeMacro.getMacroName();
            if (str != null) {
               break label26;
            }
         }

         str = "none";
      }

      boolean isReadyPrimary = INSTANCE.isReadyPrimary();
      boolean isReady = INSTANCE.isReady();
      String text = ProfitTrackerLogger.INSTANCE.formatText(SkyBlockProfileTracker.INSTANCE.getAmount());
      boolean isSecondaryActive = SkyBlockProfileTracker.INSTANCE.isSecondaryActive();
      boolean flag = isReady;
      boolean matched = isReadyPrimary;
      String text2 = ((String) str);
      stringBuilder.append("Macro: " + text2 + ", tracking: " + matched + ", active: " + flag + ", on SkyBlock: " + isSecondaryActive + ", purse: " + text).append('\n');
      stringBuilder.append("Session profit: " + INSTANCE.resolveNone() + ", unsent analytics profit: " + ProfitTrackerLogger.INSTANCE.formatText(distance)).append('\n');
      PriceBasisMode priceBasisMode = ProfitTrackerFeature.INSTANCE.getPriceBasisMode();
      isReady = ProfitTrackerFeature.INSTANCE.isBasisIndex();
      int recipeCount = CompactionPriceResolver.INSTANCE.getRecipeGraph().getRecipeCount();
      boolean matched2 = isReady;
      PriceBasisMode priceBasisMode2 = priceBasisMode;
      stringBuilder.append("Price basis: " + priceBasisMode2 + ", sell offer prices: " + matched2 + ", recipes: " + recipeCount).append('\n');
      Iterable values = snapshotStateMap.values();
      Object formatted = KotlinStdlib.joinToString(CollectionsKt.sortedWith(values, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         LootValueTracker.TrackedItem cmpTrackedItem = (LootValueTracker.TrackedItem)_cmpB2;
         Comparable cmpValue = cmpTrackedItem.getValue();
         cmpTrackedItem = (LootValueTracker.TrackedItem)_cmpA2;
         Comparable cmpComparable = cmpValue;
         return ComparisonsKt.compareValues(cmpComparable, cmpTrackedItem.getValue());
      })), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) trackedItem -> LootValueTracker.resolveTextForTrackedItemAlt((LootValueTracker.TrackedItem) trackedItem)), 31);
      if (((CharSequence) formatted).length() == 0) {
         str = "none";
      } else {
         str = ((formatted));
      }

      String text3 = "Session items: " + str;
      stringBuilder.append(text3).append('\n');
      stringBuilder.append(expired.resolvePurse(val)).append('\n');
      stringBuilder.append(expectingRNGDrop.formatText(val));
      return stringBuilder.toString();
   }

   @Subscribe
   public final void onStarted(MacroLifecycleEvent.Started started) {
      ProfitTrackerLogger.INSTANCE.logProfitPrimary("Macro timer reset, clearing the item breakdown of " + snapshotStateMap.size() + " item(s)");
      this.resetState();
   }

   public static final Unit onLabel(String str, int idx, String str2, MacroBase macroBase) {
      Double value2;
      label33: {
         BazaarPriceService.Helper helper = BazaarPriceService.INSTANCE.resolveEntry(str);
         if (helper != null) {
            Double buyPrice = helper.getBuyPrice();
            double value3 = buyPrice.doubleValue();
            value2 = value3 > 0.0 ? buyPrice : null;
            if ((value3 > 0.0 ? buyPrice : null) != null) {
               break label33;
            }
         }

         Long val = BazaarPriceService.INSTANCE.resolveSecondaryEntry(str);
         value2 = val != null ? (double)val.longValue() : null;
      }

      Double value4 = value2;
      if (value4 == null) {
         ProfitTrackerLogger.INSTANCE.logProfitPrimary("No price for " + str + ", the cost of " + idx + "x from " + str2 + " counts 0");
         return Unit.INSTANCE;
      } else {
         macroBase.getSessionStats().getText("Profit").applyDistance(-value4 * (double)idx);
         String text = ProfitTrackerLogger.INSTANCE.formatText(value4 * (double)idx);
         String macroName = macroBase.getMacroName();
         String text2 = INSTANCE.resolveNone();
         String text3 = macroName;
         String text4 = text;
         ProfitTrackerLogger.INSTANCE.logProfitPrimary("Counted -" + text4 + " for " + idx + "x " + str + " via " + str2 + " for " + text3 + ", session total " + text2);
         return Unit.INSTANCE;
      }
   }

   public static final class TrackedItem {
      public final String key;
      public final double amount;
      public final double value;

      public final double getAmount() {
         return this.amount;
      }

      public final double getValue() {
         return this.value;
      }

      public TrackedItem(String key2, double amount2, double value2) {
         this.key = key2;
         this.amount = amount2;
         this.value = value2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof LootValueTracker.TrackedItem)) {
            return false;
         } else {
            LootValueTracker.TrackedItem trackedItem = (LootValueTracker.TrackedItem)other;
            if (!Objects.equals(this.key, trackedItem.key)) {
               return false;
            } else {
               return !(Double.compare(this.amount, trackedItem.amount) != 0) && (Double.compare(this.value, trackedItem.value) == 0);
            }
         }
      }

      @Override
      public String toString() {
         double value2 = this.value;
         double amount2 = this.amount;
         String key2 = this.key;
         return "TrackedItem(key=" + key2 + ", amount=" + amount2 + ", value=" + value2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.key.hashCode();
         idx = idx * 31 + Double.hashCode(this.amount);
         return idx * 31 + Double.hashCode(this.value);
      }

      public final String getKey() {
         return this.key;
      }

      public static LootValueTracker.TrackedItem copyWithDefaults(LootValueTracker.TrackedItem trackedItem, String str, double doubleVal, double doubleVal2, int idx, Object obj) {
         if ((idx & 1) != 0) {
            str = trackedItem.key;
         }

         if ((idx & 2) != 0) {
            doubleVal = trackedItem.amount;
         }

         if ((idx & 4) != 0) {
            doubleVal2 = trackedItem.value;
         }

         return trackedItem.resolveTrackedItemForLabel(str, doubleVal, doubleVal2);
      }

      public final LootValueTracker.TrackedItem resolveTrackedItemForLabel(String str, double doubleVal, double doubleVal2) {
         return new LootValueTracker.TrackedItem(str, doubleVal, doubleVal2);
      }

      public final String getLabel() {
         return LootValueTracker.ItemDisplayNameResolver.INSTANCE.resolveDisplayName(this.key);
      }
   }


   public static final class ResolvedItemTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final Set itemSet;
      public final Function1 function;

      public ResolvedItemTask(Set itemSet2, Function1 function2, Continuation continuation) {
         super(2, continuation);
         this.itemSet = itemSet2;
         this.function = function2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               Iterable itemSet2 = this.itemSet;
               SkyblockItemIdResolver skyblockItemIdResolver = SkyblockItemIdResolver.INSTANCE;
               boolean flag = false;
               LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(itemSet2, 10)), 16));
               Map map2 = map;
               boolean matched = false;

               for (Object item : itemSet2) {
                  String str = (String)item;
                  String text = skyblockItemIdResolver.resolveIdFromDisplayName(str);
                  map2.put(item, text);
               }

               NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> LootValueTracker.ResolvedItemTask.processLookupMap(map2, this.function)));
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new LootValueTracker.ResolvedItemTask(this.itemSet, this.function, continuation);
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((LootValueTracker.ResolvedItemTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final CharSequence resolveTextForEntry(Entry entry) {
         return "\"" + entry.getKey() + "\" -> " + entry.getValue();
      }

      public static final void processLookupMap(Map map, Function1 callback) {
         LinkedHashMap map2 = new LinkedHashMap();

         for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            String key = (String)entry2.getKey();
            if (!LootValueTracker.getCacheMap().containsKey(key)) {
               map2.put(entry2.getKey(), entry2.getValue());
            }
         }

         Map map3 = map2;
         ProfitTrackerLogger.INSTANCE
            .logProfitPrimary(
               "Resolved item names: "
                  + KotlinStdlib.joinToString(map3.entrySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> LootValueTracker.ResolvedItemTask.resolveTextForEntry((java.util.Map.Entry) entry)), 31)
            );
         LootValueTracker.getCacheMap().putAll(map);
         callback.invoke(map);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public final static class ItemDisplayNameResolver {
      public static final LootValueTracker.ItemDisplayNameResolver INSTANCE = new LootValueTracker.ItemDisplayNameResolver();
      public static final HashMap displayNameCache = new HashMap();

      public final String resolveDisplayName(String str) {
         String text = (String)displayNameCache.get(str);
         if (text != null) {
            return text;
         } else {
            String text2;
            if (Objects.equals(str, "COINS")) {
               text2 = "Coins";
            } else {
               text2 = SkyblockItemIdResolver.INSTANCE.formatEnchantmentId(str);
               if (text2 == null) {
                  text2 = SkyblockItemIdResolver.INSTANCE.formatPetId(str);
                  if (text2 == null) {
                     text2 = SkyblockItemIdResolver.INSTANCE.formatShardId(str);
                     label45:
                     if (text2 == null) {
                        SkyBlockItemApiClient.ApiItem apiItem = SkyBlockItemApiClient.INSTANCE.resolveEntries(str);
                        if (apiItem != null) {
                           text2 = apiItem.getName();
                           if (text2 != null) {
                              text2 = NebulaRuntime.parseTextSecondary(text2);
                              break label45;
                           }
                        }

                        text2 = null;
                     }
                  }
               }
            }

            text = text2;
            if (text != null) {
               displayNameCache.put(str, text);
            }

            text2 = text;
            if (text == null) {
               text2 = NebulaRuntime.resolveTextAlt(str);
            }

            return text2;
         }
      }
   }

   public final static class InventoryBaselineTracker {
      public static final LootValueTracker.InventoryBaselineTracker INSTANCE = new LootValueTracker.InventoryBaselineTracker();
      public static final long TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);
      public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(1, DurationUnit.SECONDS);
      public static Map lookupMap;
      public static SkyBlockProfileTracker.Stage nestedState = SkyBlockProfileTracker.Stage.UNKNOWN;
      public static final CooldownTimer cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());

      public final Map getLookupMap() {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         Inventory inventory = player != null ? player.getInventory() : null;
         if (SkyBlockProfileTracker.INSTANCE.getEntry() != nestedState) {
            this.applyText("island changed from " + nestedState + " to " + SkyBlockProfileTracker.INSTANCE.getEntry());
            nestedState = SkyBlockProfileTracker.INSTANCE.getEntry();
            return MapsKt.emptyMap();
         } else if (inventory == null) {
            invokeWithDefaults(this, "no player", 0L, 2, null);
            return MapsKt.emptyMap();
         } else {
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            if (screen != null) {
               invokeWithDefaults(this, "screen open (" + screen.getClass().getSimpleName() + ")", 0L, 2, null);
               return MapsKt.emptyMap();
            } else if (!CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
               return MapsKt.emptyMap();
            } else {
               HashMap map = new HashMap();
               int idx = 0;

               for (int i = inventory.getContainerSize(); idx < i; idx++) {
                  if (idx != 8) {
                     ItemStack itemStack = inventory.getItem(idx);
                     if (!itemStack.isEmpty()) {
                        String str = SkyblockItemIdResolver.INSTANCE.resolveItemId(itemStack);
                        if (str != null) {
                           String text = str;
                           SkyBlockItemIconResolver.INSTANCE.processText(text, itemStack);
                           map.merge(text, itemStack.getCount(), ((java.util.function.BiFunction) (arg, obj) -> LootValueTracker.InventoryBaselineTracker.resolveIndex(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)));
                        }
                     }
                  }
               }

               Map map2 = lookupMap;
               lookupMap = map;
               if (map2 == null) {
                  ProfitTrackerLogger.INSTANCE.logProfitPrimary("Inventory baseline taken: " + map.size() + " item types, " + CollectionsKt.sumOfInt(map.values()) + " items");
                  return MapsKt.emptyMap();
               } else {
                  Iterable iterable = SetsKt.plus(map2.keySet(), map.keySet());
                  LinkedHashMap map3 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
                  Map map4 = map3;
                  int index = 0;

                  for (Object item : iterable) {
                     String text2 = (String)item;
                     Integer intVal = (Integer)map.get(text2);
                     int index2 = intVal != null ? intVal : 0;
                     Integer intVal2 = (Integer)map2.get(text2);
                     Integer intVal3 = index2 - (intVal2 != null ? intVal2 : 0);
                     map4.put(item, intVal3);
                  }

                  map3 = new LinkedHashMap();

                  for (Entry entry : ((Iterable<java.util.Map.Entry>)(map4.entrySet()))) {
                     index = ((Number)entry.getValue()).intValue();
                     if (index != 0) {
                        map3.put(entry.getKey(), entry.getValue());
                     }
                  }

                  return map3;
               }
            }
         }
      }

      public final void processText(String str, long longVal) {
         boolean flag = !CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null);
         if (lookupMap != null || KotlinStdlib.durationCompare(longVal, PRIMARY_TIMEOUT_DURATION) > 0 && !flag) {
            ProfitTrackerLogger.INSTANCE.logProfitPrimary("Inventory baseline dropped: " + str + ", next one in " + KotlinStdlib.durationToString(longVal));
         }

         lookupMap = null;
         if (KotlinStdlib.durationCompare(longVal, cooldownTimer.getRemainingDuration()) > 0) {
            cooldownTimer.setBaseDuration(longVal);
            cooldownTimer.reset();
         }
      }

      public static final Integer resolveIndex(Function2 block, Object obj, Object obj2) {
         return (Integer)block.invoke(obj, obj2);
      }

      public static void invokeWithDefaults(LootValueTracker.InventoryBaselineTracker inventoryBaselineTracker, String str, long longVal, int idx, Object obj) {
         if ((idx & 2) != 0) {
            longVal = PRIMARY_TIMEOUT_DURATION;
         }

         inventoryBaselineTracker.processText(str, longVal);
      }

      public final void applyText(String str) {
         this.processText(str, TIMEOUT_DURATION);
      }

   }



   public final static class RareDropChatParser {
      public static final LootValueTracker.RareDropChatParser INSTANCE = new LootValueTracker.RareDropChatParser();
      public static final Regex MATCH_PATTERN = new Regex(
         "^(?:RARE DROP!|VERY RARE DROP!|CRAZY RARE DROP!|INSANE DROP!|PRAY TO RNGESUS DROP!|RNGESUS INCARNATE!)\\s+(.+)$"
      );
      public static final Regex MATCH_PATTERN_PRIMARY = new Regex("\\s*\\(\\+[\\d,.]+%?[^)]*?Magic Find!?\\)$");
      public static final Regex MATCH_PATTERN_SECONDARY = new Regex("^(\\d[\\d,]*)x\\s+(.+)$");
      public static final Regex MATCH_PATTERN_FALLBACK = new Regex("^(.+?)\\s+x(\\d[\\d,]*)$");

      public final LootValueTracker.RareDropChatParser.Drop parseText(String str) {
         MatchResult match = MATCH_PATTERN.matchEntire(StringsKt.trim(str).toString());
         if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
               String text = (String)groups.get(1);
               if (text != null) {
                  String text2 = text;
                  CharSequence text3 = text2;
                  Regex regex = MATCH_PATTERN_PRIMARY;
                  String text4 = "";
                  text2 = StringsKt.trim(regex.replace(text3, text4)).toString();
                  if (text2.startsWith("You dug out ")) {
                     text2 = StringsKt.removeSuffix(StringsKt.removePrefix(text2, "You dug out "), "!");
                     text2 = StringsKt.removePrefix(StringsKt.removePrefix(text2, "an "), "a ");
                  }

                  if (text2.startsWith("(")
                     && text2.endsWith(")")) {
                     text2 = text2.substring(1, text2.length() - 1);
                  }

                  text2 = StringsKt.trim(StringsKt.removePrefix(text2, "\u25c6")).toString();
                  MatchResult match2 = MATCH_PATTERN_SECONDARY.matchEntire(text2);
                  if (match2 != null) {
                     return INSTANCE.resolveDropForLabel((String)match2.getGroupValues().get(2), (String)match2.getGroupValues().get(1));
                  }

                  MatchResult match3 = MATCH_PATTERN_FALLBACK.matchEntire(text2);
                  if (match3 != null) {
                     return INSTANCE.resolveDropForLabel((String)match3.getGroupValues().get(1), (String)match3.getGroupValues().get(2));
                  }

                  String text5 = text2.length() > 0 ? text2 : null;
                  LootValueTracker.RareDropChatParser.Drop drop;
                  if (text5 != null) {
                     text4 = text5;
                     drop = new LootValueTracker.RareDropChatParser.Drop(text4, 1);
                  } else {
                     drop = null;
                  }

                  return drop;
               }
            }
         }

         return null;
      }

      private LootValueTracker.RareDropChatParser.Drop resolveDropForLabel(String str, String str2) {
         String text = StringsKt.trim(str).toString();
         Integer parsedInt = StringsKt.toIntOrNull(str2.replace(",", ""));
         return new LootValueTracker.RareDropChatParser.Drop(text, parsedInt != null ? parsedInt : 1);
      }

      public static final class Drop {
         public final String name;
         public final int amount;

         public Drop(String name2, int amount2) {
            this.name = name2;
            this.amount = amount2;
         }

         public final String getName() {
            return this.name;
         }

         public final int getAmount() {
            return this.amount;
         }

         @Override
         public String toString() {
            return "Drop(name=" + this.name + ", amount=" + this.amount + ")";
         }

         @Override
         public int hashCode() {
            int idx = this.name.hashCode();
            return idx * 31 + Integer.hashCode(this.amount);
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof LootValueTracker.RareDropChatParser.Drop)) {
               return false;
            } else {
               LootValueTracker.RareDropChatParser.Drop drop = (LootValueTracker.RareDropChatParser.Drop)other;
               return (Objects.equals(this.name, drop.name)) && (this.amount == drop.amount);
            }
         }
      }
   }
}
