package zip.nebula.client.feature.hunting;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.ExecutorsKt;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.auction.AuctionBuyerTask;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.item.SkyblockItemIdResolver;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AttributeMaxerFeature extends SkyblockMacroBase implements FeatureBase {
   public static final AttributeMaxerFeature INSTANCE = new AttributeMaxerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting component = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle " + INSTANCE.getMacroName(), null, ((kotlin.jvm.functions.Function1) boolVal -> AttributeMaxerFeature.handleAttributeMaxer(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final Regex DURATION_SECONDS_REGEX = new Regex("Syphon (\\d+) (?:more|shards?) to max!");
   public static final Regex MATCH_REGEX = new Regex("Source: (.+? Shard)");
   public static final NamedSettingOption targetDefault = new IslandRoute("Default", SkyBlockProfileTracker.Stage.GALATEA, CollectionsKt.emptyList());
   public static final KeyMovementController strafeTimer = new KeyMovementController();
   public static Job job;
   public static final String[] TEXT_ARRAY;
   public static final DropdownSetting selectedCategoriesDelegate;
   public static final SliderSetting maxPriceSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      1000000,
      "Max Price",
      "The maximum price to pay per shard to max it out (60 shards * 1k = 60k coins).",
      100000,
      100000000,
      -6,
      null,
      null,
      null,
      448,
      null
   );
   public static final ToggleSetting completionMaxerSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Collection Completion", "Buy 1 of each shard for david.", null, null, 24, null
   );
   public static final SliderSetting syphonBatchSizeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      10,
      "Syphon Batch Size",
      "How many shard types to buy and send to the Hunting Box before mass syphoning them all at once.",
      1,
      50,
      0,
      null,
      null,
      null,
      480,
      null
   );
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Attribute Maxer Stats", null, ((kotlin.jvm.functions.Function0) AttributeMaxerFeature::shouldAttributeMaxer), null, AttributeMaxerFeature.AttributeMaxerHudSingletons.INSTANCE.getComposableContent(), 10, null
      )
   );
   public static final CooldownTimer timeoutTimer = new CooldownTimer(
      DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
      null
   );
   public static final Regex FRACTION_REGEX = new Regex("(?:\\((\\d+)/(\\d+)\\) )?Attribute Menu");
   public static final Regex ACTIVE_FRACTION_REGEX = new Regex("(?:\\((\\d+)/(\\d+)\\) )?Hunting Box");
   public static AttributeMaxerFeature.MacroState macroState = AttributeMaxerFeature.MacroState.STARTUP_SYPHON;
   public static int counter;
   public static CooldownTimer cooldownTimer;
   public static final Set TRACKED_SET = new LinkedHashSet();
   public static List items = SnapshotStateKt.mutableStateListOf();
   public static List activeItems = SnapshotStateKt.mutableStateListOf();
   public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(null);

   public static final void handleShardItem(AttributeMaxerFeature.ShardItem shardItem) {
      String name = shardItem.getName();
      Integer price = shardItem.getPrice();
      Integer amount = shardItem.getAmount();
      String str = name;
      NebulaChatLogger.logText("Bought " + str + "x" + amount + " for " + price + " coins.");
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      INSTANCE.handleMacroState(AttributeMaxerFeature.MacroState.CLAIMING);
      timeoutTimer.reset();
   }

   private String findBestText() {
      AttributeMaxerFeature.ShardItem shardItem = (AttributeMaxerFeature.ShardItem)CollectionsKt.firstOrNull(activeItems);
      if (shardItem == null) {
         return "No attributes left to max.";
      } else {
         AttributeMaxerFeature.ShardItem shardItem2 = shardItem;
         double amount = SkyBlockProfileTracker.INSTANCE.getAmount();
         Integer price = shardItem2.getPrice();
         if (amount <= (double)(price != null ? price : 0)) {
            double amount2 = SkyBlockProfileTracker.INSTANCE.getAmount();
            Integer price2 = shardItem2.getPrice();
            double value = amount2;
            NebulaChatLogger.logText("Purse: " + value + ", item price: " + price2);
            return "Not enough coins to buy " + shardItem2.getName() + ".";
         } else {
            this.setShardItem(shardItem2);
            activeItems.remove(shardItem2);
            NebulaChatLogger.processTextAlternate("Best item to max: " + shardItem2.getName() + " for " + shardItem2.getPrice() + " coins.");
            return null;
         }
      }
   }

   public static final Number resolveAmount(AttributeMaxerFeature attributeMaxerFeature) {
      return attributeMaxerFeature.getMaxPrice();
   }

   private void updateAttributeMaxer() {
      this.setShardItem(null);
      if (counter >= this.getSyphonBatchSize().intValue()) {
         this.handleMacroState(AttributeMaxerFeature.MacroState.SYPHONING);
      } else {
         String str = this.findBestText();
         if (str == null) {
            this.handleMacroState(AttributeMaxerFeature.MacroState.BUYING);
         } else {
            String text = str;
            if (counter > 0) {
               NebulaChatLogger.logText(this.getMacroName(), "Can't buy more shards, syphoning the last " + counter + " first.");
               this.handleMacroState(AttributeMaxerFeature.MacroState.SYPHONING);
            } else {
               NebulaChatLogger.processTextAlternate(text);
               MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            }
         }
      }
   }

   public static final Unit updateAttributeMaxerNow() {
      InputController.INSTANCE.rightClick();
      return Unit.INSTANCE;
   }

   @Override
   public void onFullPause() {
      if (BazaarAutomationManager.INSTANCE.isRunning()) {
         NebulaChatLogger.processTextPrimary(this.getMacroName(), "Shard purchase interrupted. Check your inventory before restarting.");
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
      } else {
         this.resetTransientState();
      }
   }

   @Override
   public void resetTransientState() {
      if (job != null) {
         KotlinStdlib.cancelJob(job, null, 1);
      }

      job = null;
      BazaarAutomationManager.INSTANCE.stopIfRunning();
      strafeTimer.releaseMovementKeys(true);
      this.handleMacroState(AttributeMaxerFeature.MacroState.STARTUP_SYPHON);
      counter = 0;
      cooldownTimer = null;
      TRACKED_SET.clear();
      items.clear();
      activeItems.clear();
      this.setShardItem(null);
   }


   private boolean isAttributeMaxer() {
      List items2 = SkyBlockMenuHelper.INSTANCE.getItems();
      if (items2 == null) {
         return false;
      } else {
         List list = items2;
         ItemStack stack = (ItemStack)list.get(47);
         if (stack.isEmpty()) {
            return false;
         } else {
            String str = null;

            for (String text : ((Iterable<java.lang.String>)(SkyBlockItemUtils.resolveItems(stack)))) {
               if (NebulaRuntime.parseTextSecondary(text).startsWith("\u25b6")) {
                  str = AuctionBuyerTask.INSTANCE.parseText(text.substring(1));
                  break;
               }
            }

            String text2 = TEXT_ARRAY[this.getSelectedCategories()];
            if (this.getSelectedCategories() == 0) {
               text2 = "None";
            }

            if (!KotlinReflectBridge.StringsKt_equals$default(str != null ? StringsKt.trim(str).toString() : null, text2, false, 2, null)) {
               SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, 47, 0, null, 4, null);
               return false;
            } else {
               ItemStack stack2 = (ItemStack)list.get(52);
               if (stack2.isEmpty()) {
                  return false;
               } else {
                  Iterable iterable = SkyBlockItemUtils.resolveItems(stack2);
                  boolean flag;
                  if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                     flag = false;
                  } else {
                     Iterator it = iterable.iterator();

                     flag = false;
                     while (it.hasNext()) {

                        Object obj = it.next();
                        String text3 = (String)obj;
                        if (StringsKt.contains(NebulaRuntime.parseTextSecondary(text3), "Toggled: ON", true)) {
                           flag = true;
                           break;
                        }
                     }
                  }

                  boolean matched = flag;
                  if (!matched) {
                     SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, 52, 0, null, 4, null);
                     return false;
                  } else {
                     return true;
                  }
               }
            }
         }
      }
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (macroState == AttributeMaxerFeature.MacroState.STARTUP_SYPHON || macroState == AttributeMaxerFeature.MacroState.SYPHONING) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (str.startsWith("You don't have any Shards to Syphon!")) {
            NebulaChatLogger.logText("No shards to syphon");
         } else {
            if (!str.startsWith("You used Syphon")) {
               return;
            }

            NebulaChatLogger.logText("Syphoned shards");
         }

         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         timeoutTimer.reset();
         if (macroState == AttributeMaxerFeature.MacroState.STARTUP_SYPHON) {
            this.handleMacroState(AttributeMaxerFeature.MacroState.SWEEPING);
         } else {
            counter = 0;
            this.updateAttributeMaxer();
         }
      }
   }

   private void updateAttributeMaxerSafe() {
      if (this.getShardItem() != null) {
         String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         if (textAlt != null) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            timeoutTimer.reset();
         } else {
            String[] strs = new String[]{this.getShardItem().getName()};
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
            if (intVal != null) {
               int idx = intVal;
               KeyMovementController.applyKeyStatesDefault(strafeTimer, null, null, null, null, null, true, null, 95, null);
               if (MovementController.INSTANCE.isMovementLocked()) {
                  HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, ((kotlin.jvm.functions.Function0) AttributeMaxerFeature::updateAttributeMaxerNow), 2, null);
                  timeoutTimer.reset();
               }
            } else {
               counter++;
               NebulaChatLogger.logText("Claimed all shards (" + counter + "/" + this.getSyphonBatchSize().intValue() + " in the Hunting Box).");
               strafeTimer.releaseMovementKeys(true);
               timeoutTimer.reset();
               this.updateAttributeMaxer();
            }
         }
      }
   }


   private void updateAttributeMaxerDirect() {
      boolean flag = macroState == AttributeMaxerFeature.MacroState.STARTUP_SYPHON;
      if (flag) {
         CooldownTimer cooldownTimer2 = cooldownTimer;
         if (cooldownTimer == null) {
            CooldownTimer cooldownTimer3 = new CooldownTimer(DurationKt.toDuration(6, DurationUnit.SECONDS));
            cooldownTimer = cooldownTimer3;
            cooldownTimer2 = cooldownTimer3;
         }

         CooldownTimer cooldownTimer4 = cooldownTimer2;
         if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer4, false, 1, null)) {
            NebulaChatLogger.logText(this.getMacroName(), "No syphon response at startup, continuing without retrying.");
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            this.handleMacroState(AttributeMaxerFeature.MacroState.SWEEPING);
            timeoutTimer.reset();
            return;
         }
      }

      String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
      if (textAlt == null) {
         if (!flag || TRACKED_SET.isEmpty()) {
            NebulaChatLogger.valueWithDefaults("/hb", false, 2, null);
            timeoutTimer.reset();
         }
      } else {
         String str = textAlt;
         CharSequence text = str;
         if (!ACTIVE_FRACTION_REGEX.matches(text) && !StringsKt.equals(str, "Mass Syphon", true)) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            timeoutTimer.reset();
         } else {
            String[] strs = new String[]{"Mass Syphon"};
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
            if (intVal != null) {
               int idx = intVal;
               String text2 = StringsKt.equals(str, "Mass Syphon", true) ? "Mass Syphon" : "Hunting Box";
               if (!flag || TRACKED_SET.add(text2)) {
                  SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, 0, null, 4, null);
                  timeoutTimer.reset();
               }
            }
         }
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf91920} ({@code Java_zip_nebula_client_IIllIllllIIlllIllIllIlllIlIlIIIlIIIIlllllllllIIIlIlIIlllIlIlIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIllIllllIIlllIllIllIlllIlIlIIIlIIIIlllllllllIIIlIlIIlllIlIlIlll}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   private Number getMaxPrice() {
      return (Number)maxPriceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final void handleAttributeMaxerFeature(AttributeMaxerFeature attributeMaxerFeature) {
      attributeMaxerFeature.updateAttributeMaxer();
   }

   @Override
   public boolean shouldReturnBack() {
      return !BazaarAutomationManager.INSTANCE.isRunning() && macroState != AttributeMaxerFeature.MacroState.CALCULATING;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return component;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf91920} ({@code Java_zip_nebula_client_IIllIllllIIlllIllIllIlllIlIlIIIlIIIIlllllllllIIIlIlIIlllIlIlIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIllIllllIIlllIllIllIlllIlIlIIIlIIIIlllllllllIIIlIlIIlllIlIlIlll}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   public final String getText() {
      return switch (macroState) {
         case STARTUP_SYPHON -> "Syphoning leftover shards";
         case SWEEPING -> "Scanning attributes";
         case CALCULATING -> "Calculating prices";
         case BUYING -> "Buying shards";
         case CLAIMING -> "Claiming shards";
         case SYPHONING -> "Syphoning shards";
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private boolean getCompletionMaxer() {
      return (Boolean)completionMaxerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final Unit handleAttributeMaxer(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   public final List getItems() {
      return items;
   }

   private void updateAttributeMaxerFast() {
      if (!(job != null) || (!job.isActive())) {
         if (items.isEmpty()) {
            NebulaChatLogger.processTextAlternate("No unmaxed shards found.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
         } else {
            NebulaClient.INSTANCE.getLOGGER().info(items.toString());
            job = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), ExecutorsKt.from(MinecraftAccessor.getInstance()), new AttributeMaxerFeature.AsyncFetchCoroutine(null));
         }
      }
   }

   @Override
   public NamedSettingOption getTargetLocation() {
      return targetDefault;
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf91920} ({@code Java_zip_nebula_client_IIllIllllIIlllIllIllIlllIlIlIIIlIIIIlllllllllIIIlIlIIlllIlIlIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIllIllllIIlllIllIllIlllIlIlIIIlIIIIlllllllllIIIlIlIIlllIlIlIlll}
    * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
   @Override
   public native void onSchedulerBreakStart();

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }











   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   public AttributeMaxerFeature() {
      super("Attribute Maxer", HuntingModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(AttributeMaxerFeature.class, "selectedCategories", "getSelectedCategories()I", 0),
         new PropertyReference1Impl(AttributeMaxerFeature.class, "maxPrice", "getMaxPrice()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(AttributeMaxerFeature.class, "completionMaxer", "getCompletionMaxer()Z", 0),
         new PropertyReference1Impl(AttributeMaxerFeature.class, "syphonBatchSize", "getSyphonBatchSize()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(AttributeMaxerFeature.class, "showHud", "getShowHud()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      String[] strs = new String[]{"All", "Combat", "Fishing", "Farming", "Foraging", "Mining", "Taming", "Enchanting", "Hunting", "Global"};
      TEXT_ARRAY = strs;
      selectedCategoriesDelegate = FeatureBase.selectorSettingWithDefaults(INSTANCE, 0, "Category", "The category of attributes to max", TEXT_ARRAY, null, null, 48, null);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf91920}
    * JNI Export: {@code Java_zip_nebula_client_IIllIllllIIlllIllIllIlllIlIlIIIlIIIIlllllllllIIIlIlIIlllIlIlIlll__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIllIllllIIlllIllIllIlllIlIlIIIlIIIIlllllllllIIIlIlIIlllIlIlIlll}
    */
   private static native void $obliqa();

   public final AttributeMaxerFeature.ShardItem getShardItem() {
      State state = mutableState;
      return (AttributeMaxerFeature.ShardItem)state.getValue();
   }

   private void updateAttributeMaxerCached() {
      String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
      if (textAlt == null) {
         NebulaChatLogger.valueWithDefaults("/attributemenu", false, 2, null);
         timeoutTimer.reset();
      } else {
         String str = textAlt;
         CharSequence text = str;
         if (!FRACTION_REGEX.matches(text)) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            timeoutTimer.reset();
         } else if (!this.isAttributeMaxer()) {
            timeoutTimer.reset();
         } else {
            List items2 = SkyBlockMenuHelper.INSTANCE.getItems();
            if (items2 != null) {
               Iterable iterable = CollectionsKt.withIndex(items2);
               if (iterable != null) {
                  Iterable iterable2 = iterable;
                  Iterable iterable3 = CollectionsKt.dropLast(CollectionsKt.drop(iterable2, 9), 9);

                  for (IndexedValue indexed : ((Iterable<kotlin.collections.IndexedValue>)((List)iterable3))) {
                     if (indexed.getIndex() % 9 != 0
                        && (indexed.getIndex() - 8) % 9 != 0
                        && (!this.getCompletionMaxer() || ((ItemStack)indexed.getValue()).getItem() instanceof DyeItem)) {
                        Object obj = null;
                        Integer intVal = null;

                        for (String text2 : ((Iterable<java.lang.String>)(SkyBlockItemUtils.resolveItems((ItemStack)indexed.getValue())))) {
                           String text3 = StringsKt.trim(NebulaRuntime.parseTextSecondary(text2)).toString();
                           MatchResult match = KotlinStringUtils.regexFind(MATCH_REGEX, text3);
                           if (match != null) {
                              MatchResult match2 = match;
                              obj = match2.getGroupValues().get(1);
                           }

                           MatchResult match3 = KotlinStringUtils.regexFind(DURATION_SECONDS_REGEX, text3);
                           if (match3 != null) {
                              MatchResult match4 = match3;
                              intVal = Integer.parseInt((String)match4.getGroupValues().get(1));
                           }
                        }

                        if (obj != null && intVal != null) {
                           items.add(new AttributeMaxerFeature.ShardItem((String)obj, this.getCompletionMaxer() ? 1 : intVal.intValue()));
                        }
                     }
                  }

                  String[] strs = new String[]{"Next Page"};
                  Integer intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
                  if (intVal2 != null) {
                     int idx = intVal2;
                     SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, 0, null, 4, null);
                     timeoutTimer.reset();
                     return;
                  }

                  NebulaChatLogger.processTextSecondary("No more pages to go to! Calculating cheapest");
                  timeoutTimer.reset();
                  this.handleMacroState(AttributeMaxerFeature.MacroState.CALCULATING);
                  return;
               }
            }
         }
      }
   }

   public final void setShardItem(AttributeMaxerFeature.ShardItem shardItem) {
      MutableState state = mutableState;
      state.setValue(shardItem);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
         switch (macroState) {
            case STARTUP_SYPHON:
               this.updateAttributeMaxerDirect();
               break;
            case SWEEPING:
               this.updateAttributeMaxerCached();
               break;
            case CALCULATING:
               this.updateAttributeMaxerFast();
               break;
            case BUYING:
               AttributeMaxerFeature.ShardItem shardItem = this.getShardItem();
               if (shardItem == null) {
                  this.updateAttributeMaxer();
                  return;
               }

               AttributeMaxerFeature.ShardItem shardItem2 = shardItem;
               BazaarAutomationManager.INSTANCE
                  .startOrUpdate(
                     new BazaarTarget(shardItem2.getName(), BazaarOrderSide.BUY, shardItem2.getAmount()),
                     new BazaarSettings(((Runnable) () -> AttributeMaxerFeature.handleShardItem(shardItem2)), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> AttributeMaxerFeature.handleShardItem(shardItem2, (BazaarFailureReason) bazaarFailureReason)))
                  );
               break;
            case CLAIMING:
               this.updateAttributeMaxerSafe();
               break;
            case SYPHONING:
               this.updateAttributeMaxerDirect();
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   private void handleMacroState(AttributeMaxerFeature.MacroState macroState2) {
      NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + macroState2);
      macroState = macroState2;
   }

   private int getSelectedCategories() {
      return ((Number)selectedCategoriesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   private Number getSyphonBatchSize() {
      return (Number)syphonBatchSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final Unit handleShardItem(AttributeMaxerFeature.ShardItem shardItem, BazaarFailureReason bazaarFailureReason) {
      Integer amount = shardItem.getAmount();
      String name = shardItem.getName();
      NebulaChatLogger.logText("Failed to buy " + name + "x" + amount + ". Reason: " + bazaarFailureReason);
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      INSTANCE.updateAttributeMaxer();
      timeoutTimer.reset();
      return Unit.INSTANCE;
   }


   public static final boolean shouldAttributeMaxer() {
      return INSTANCE.getShowHud();
   }

   public final List getActiveItems() {
      return activeItems;
   }

   

   public static enum MacroState {
      STARTUP_SYPHON,
      SWEEPING,
      CALCULATING,
      BUYING,
      CLAIMING,
      SYPHONING;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class AsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;

      public AsyncFetchCoroutine(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
      Double value = null;
      boolean flag = false;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Object item3;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               item3 = BazaarPriceService.INSTANCE;
               Continuation continuation = this;
               this.label = 1;
               item3 = (BazaarPriceService)((BazaarPriceService)(item3)).executeAsync(continuation);
               if (item3 == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               item3 = (BazaarPriceService)obj;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         if (!(Boolean)item3) {
            NebulaChatLogger.processTextPrimary("Failed to calculate attribute prices.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(AttributeMaxerFeature.INSTANCE, MacroLifecycleManager.Mode.ERROR);
            return Unit.INSTANCE;
         } else {
            Iterable items2 = AttributeMaxerFeature.INSTANCE.getItems();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));

            for (Object item : items2) {
               AttributeMaxerFeature.ShardItem shardItem;
               String str;
               label81: {
                  shardItem = (AttributeMaxerFeature.ShardItem)item;
                  str = SkyblockItemIdResolver.INSTANCE.parseShardDisplayName(shardItem.getName());
                  if (str != null) {
                     BazaarPriceService.Helper helper = BazaarPriceService.INSTANCE.resolveEntry(str);
                     if (helper != null) {
                        double buyPrice = helper.getBuyPrice();
                        Integer amount = shardItem.getAmount();
                        value = Double.valueOf(buyPrice * (double)(amount != null ? amount : 0));
                        break label81;
                     }
                  }

                  value = null;
               }

               Double value2 = value;
               list.add(
                  AttributeMaxerFeature.ShardItem.copyWithDefaults(
                     shardItem, str, null, Integer.valueOf(value2 != null ? (int)value2.doubleValue() : 0), null, 10, null
                  )
               );
            }

            items2 = (List)list;
            List list2 = CollectionsKt.sortedWith(items2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         AttributeMaxerFeature.ShardItem cmpShardItem = (AttributeMaxerFeature.ShardItem)_cmpA1;
         Comparable cmpPrice = cmpShardItem.getPrice();
         cmpShardItem = (AttributeMaxerFeature.ShardItem)_cmpB1;
         Comparable cmpComparable = cmpPrice;
         return ComparisonsKt.compareValues(cmpComparable, cmpShardItem.getPrice());
      }));
            AttributeMaxerFeature.INSTANCE.getActiveItems().clear();
            List activeItems2 = AttributeMaxerFeature.INSTANCE.getActiveItems();
            items2 = list2;
            List list3 = activeItems2;
            list = new ArrayList();

            for (Object item2 : items2) {
               label71: {
                  AttributeMaxerFeature.ShardItem shardItem2 = (AttributeMaxerFeature.ShardItem)item2;
                  Integer price = shardItem2.getPrice();
                  if ((price != null ? price : 0) > 0) {
                     Integer price2 = shardItem2.getPrice();
                     if ((price2 != null ? price2 : 0) <= AttributeMaxerFeature.resolveAmount(AttributeMaxerFeature.INSTANCE).intValue()) {
                        flag = true;
                        break label71;
                     }
                  }

                  flag = false;
               }

               if (flag) {
                  list.add(item2);
               }
            }

            list3.addAll((List)list);
            NebulaClient.INSTANCE.getLOGGER().info("Found " + AttributeMaxerFeature.INSTANCE.getActiveItems().size() + " items.");
            NebulaClient.INSTANCE.getLOGGER().info(AttributeMaxerFeature.INSTANCE.getActiveItems().toString());
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            AttributeMaxerFeature.handleAttributeMaxerFeature(AttributeMaxerFeature.INSTANCE);
            return Unit.INSTANCE;
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new AttributeMaxerFeature.AsyncFetchCoroutine(continuation);
      }

      public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
         return ((AttributeMaxerFeature.AsyncFetchCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.resolveCoroutineScope((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class ShardItem {
      public final String id;
      public final String name;
      public final Integer price;
      public final Integer amount;

      public ShardItem(String id2, String name2, Integer price2, Integer amount2) {
         this.id = id2;
         this.name = name2;
         this.price = price2;
         this.amount = amount2;
      }

      public ShardItem(String str, String str2, Integer intVal, Integer intVal2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            str = null;
         }

         if ((idx & 4) != 0) {
            intVal = null;
         }

         if ((idx & 8) != 0) {
            intVal2 = null;
         }

         this(str, str2, intVal, intVal2);
      }

      public final String getName() {
         return this.name;
      }

      public final Integer getPrice() {
         return this.price;
      }

      public final Integer getAmount() {
         return this.amount;
      }

      public final AttributeMaxerFeature.ShardItem resolveShardItem(String str, String str2, Integer intVal, Integer intVal2) {
         return new AttributeMaxerFeature.ShardItem(str, str2, intVal, intVal2);
      }

      public static AttributeMaxerFeature.ShardItem copyWithDefaults(
         AttributeMaxerFeature.ShardItem shardItem, String str, String str2, Integer intVal, Integer intVal2, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            str = shardItem.id;
         }

         if ((idx & 2) != 0) {
            str2 = shardItem.name;
         }

         if ((idx & 4) != 0) {
            intVal = shardItem.price;
         }

         if ((idx & 8) != 0) {
            intVal2 = shardItem.amount;
         }

         return shardItem.resolveShardItem(str, str2, intVal, intVal2);
      }

      @Override
      public String toString() {
         Integer amount2 = this.amount;
         Integer price2 = this.price;
         String name2 = this.name;
         String id2 = this.id;
         return "ShardItem(id=" + id2 + ", name=" + name2 + ", price=" + price2 + ", amount=" + amount2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.id == null ? 0 : this.id.hashCode();
         idx = idx * 31 + this.name.hashCode();
         idx = idx * 31 + (this.price == null ? 0 : this.price.hashCode());
         return idx * 31 + (this.amount == null ? 0 : this.amount.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AttributeMaxerFeature.ShardItem)) {
            return false;
         } else {
            AttributeMaxerFeature.ShardItem shardItem = (AttributeMaxerFeature.ShardItem)other;
            if (!Objects.equals(this.id, shardItem.id)) {
               return false;
            } else if (!Objects.equals(this.name, shardItem.name)) {
               return false;
            } else {
               return (Objects.equals(this.price, shardItem.price)) && (Objects.equals(this.amount, shardItem.amount));
            }
         }
      }

      static {
      }



   
      public ShardItem(String str, Integer intVal) {
         this((String) null, str, (Integer) null, intVal, 5, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}


   public final static class AttributeMaxerHudSingletons {
      public static final AttributeMaxerFeature.AttributeMaxerHudSingletons INSTANCE = new AttributeMaxerFeature.AttributeMaxerHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-32163362, false, ((kotlin.jvm.functions.Function2) (composer, number) -> AttributeMaxerFeature.AttributeMaxerHudSingletons.renderMaxerHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderMaxerHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            AttributeMaxerHudOverlay.renderAttributeMaxer(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
