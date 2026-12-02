package zip.nebula.client.feature.miningqol.forge;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSeller;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.misc.general.AutoSellFeature;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.network.http.SkyBlockItemApiClient;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.item.SkyblockItemIdResolver;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.menu.TradesMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.miningqol.core.MineshaftStateTracker;
public final class AutoForgeFeature implements FeatureBase {

    public static final AutoForgeFeature INSTANCE = new AutoForgeFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] { new PropertyReference1Impl(AutoForgeFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(AutoForgeFeature.class, "setup", "getSetup()Lzip/nebula/client/feature/mining/ForgeSetup;", 0), new PropertyReference1Impl(AutoForgeFeature.class, "buyMissing", "getBuyMissing()Z", 0) };

    public static final long SESSION_DURATION = DurationKt.toDuration(2, DurationUnit.MINUTES);

    public static final long ACTIVE_SESSION_DURATION = DurationKt.toDuration(3, DurationUnit.MINUTES);

    public static final long CURRENT_SESSION_DURATION = DurationKt.toDuration(15, DurationUnit.MINUTES);

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(8, DurationUnit.SECONDS);

    public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);

    public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);

    public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

    public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);

    public static final Regex DURATION_SECONDS_REGEX = new Regex("^Moved ([\\d,]+) (.+) from your Sacks to your inventory\\.$");

    public static final Regex MATCH_REGEX = new Regex("^You have no (.+) in your Sacks!$");

    public static final Regex ACTIVE_DURATION_SECONDS_REGEX = new Regex("(\\d+)([dhms])");

    public static final Regex NUMERIC_REGEX = new Regex("^(\\d)\\) .+: Ready!$");

    public static final Regex FRACTION_REGEX = new Regex("^\\(\\d+/\\d+\\) ");

    public static final Set TRACKED_SET;

    public static final String LABEL = "Fred isn't in your Abiphone contacts, add him to use Auto Forge.";

    public static final Map ENTRIES_BY_KEY;

    public static final Map ACTIVE_ENTRIES_BY_KEY = new LinkedHashMap();

    public static final Set ACTIVE_TRACKED_SET = new LinkedHashSet();

    public static final SettingCategory autoForgeCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiningQolModule.INSTANCE.getConfigManager(), "Auto Forge", null, 2, null);

    public static final Role role = Role.Beta;

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Auto Forge", "Claims finished forge items and starts new ones over the Abiphone while a macro runs.", null, ((kotlin.jvm.functions.Function1) boolVal -> AutoForgeFeature.handleDisabled(((java.lang.Boolean) boolVal).booleanValue())), 8, null);

    public static final ItemFilterSetting setupSetting = FeatureBase.forgeSetupSettingWithDefaults(INSTANCE, new ForgeSetup(false, null, null, 7, null), "Forge Slots", "What each forge slot makes.", null, ((kotlin.jvm.functions.Function1) forgeSetup -> AutoForgeFeature.handleForgeSetup((ForgeSetup) forgeSetup)), 8, null);

    public static final ToggleSetting buyMissingSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Buy Missing Materials", "Buys what a slot is short of on the Bazaar when it costs less than the item is worth, then starts it in a second call. Needs a Booster Cookie.", null, null, 24, null);

    public static boolean active;

    public static AutoForgeFeature.ForgeState forgeState = AutoForgeFeature.ForgeState.CALLING;

    public static final CooldownTimer cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(250, DurationUnit.MILLISECONDS), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), DurationKt.toDuration(250, DurationUnit.MILLISECONDS), null);

    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(20, DurationUnit.SECONDS));

    public static long lastTimestamp = KotlinStdlib.monotonicMarkNow();

    public static ValueTimeMark valueTimeMark;

    public static int counter;

    public static int activeCounter;

    public static boolean currentActive;

    public static MacroBase statusTracker;

    public static ScreenSyncTracker.NamedEntry ingredientQuote;

    public static String label = "";

    public static int currentCounter;

    public static int primaryCounter;

    public static ForgeRecipe forgeRecipe;

    public static final List ITEMS = new ArrayList();

    public static final List ACTIVE_ITEMS = new ArrayList();

    public static boolean primaryActive;

    public static final ArrayDeque queue = new ArrayDeque();

    public static AutoForgeFeature.RecipeCraftPlan recipeCraftPlan;

    public static final List CURRENT_ITEMS = new ArrayList();

    public static final Map CURRENT_ENTRIES_BY_KEY = new LinkedHashMap();

    public static double threshold;

    public static boolean secondaryActive;

    public static int secondaryCounter;

    public static BazaarTarget bazaarTarget;

    public static Function0 actionCallback;

    public static Long timestamp;

    public static boolean cachedActive;

    public static String activeLabel;

    public static long activeLastTimestamp;

    public static long currentLastTimestamp;

    public static Pair pairValue;

    public static String currentLabel;

    public static final Integer dispatchComposeContent(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    void updateAutoForge() {
        if (this.isAutoForge()) {
            BazaarAutomationManager.INSTANCE.stopTask();
        }
        bazaarTarget = null;
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
    }

    public static final void handleBazaarTarget(BazaarTarget bazaarTarget2, AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2) {
        if (bazaarTarget == bazaarTarget2) {
            actionCallback = ((kotlin.jvm.functions.Function0) () -> AutoForgeFeature.handleRecipeCraftPlan(recipeCraftPlan2));
        }
    }

    long resolveAutoForge() {
        long nowMs = System.currentTimeMillis();
        Pair pair = this.resolvePairValue(nowMs);
        long val = ((Number) pair.component1()).longValue();
        String str = (String) pair.component2();
        long val2 = Math.max(val, Math.max(activeLastTimestamp + KotlinStdlib.durationInWholeMillis(SESSION_DURATION), currentLastTimestamp));
        if (!Objects.equals(pairValue, TuplesKt.to(val2, str))) {
            pairValue = TuplesKt.to(val2, str);
            String text = val2 == Long.MAX_VALUE ? "No check planned" : (val2 <= nowMs ? "Due now" : "Next check in " + this.formatTextAlt(DurationKt.toDuration(val2 - nowMs, DurationUnit.MILLISECONDS)));
            String text2 = val2 > nowMs && val2 != val ? (val2 == currentLastTimestamp ? ", held by the give-up backoff" : ", held by the 2 minute call spacing") : "";
            NebulaChatLogger.logText("Auto Forge", text + ": " + str + text2);
        }
        return val2;
    }

    String formatText() {
        return "Select Process (Slot #" + (primaryCounter + 1) + ")";
    }

    public static final Unit handleForgeSetup(ForgeSetup forgeSetup) {
        ACTIVE_ENTRIES_BY_KEY.clear();
        return Unit.INSTANCE;
    }

    public static void handleAutoForgeFeature(AutoForgeFeature autoForgeFeature, String str, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = false;
        }
        autoForgeFeature.handleTextAlt(str, flag);
    }

    public final void updateAutoForgeNow() {
        if (active) {
            NebulaChatLogger.processText("Auto Forge", "Already checking the forge.");
        } else {
            cachedActive = true;
            activeLabel = null;
            currentLabel = null;
            ACTIVE_TRACKED_SET.clear();
            ACTIVE_ENTRIES_BY_KEY.clear();
            NebulaChatLogger.logText("Auto Forge", "Check forced by command");
            NebulaChatLogger.processText("Auto Forge", "Checking the forge.");
        }
    }

    public static final Unit handleRecipeCraftPlan(AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2) {
        INSTANCE.handleRecipeCraftPlanNow(recipeCraftPlan2);
        return Unit.INSTANCE;
    }

    void recordAutoForge(String str, String str2) {
        if (ACTIVE_TRACKED_SET.add(str)) {
            NebulaChatLogger.processTextPrimary("Auto Forge", str2);
        }
    }

    String formatText(ForgeSlot forgeSlot, long longVal) {
        return switch(forgeSlot.getState()) {
            case IDLE ->
                "idle";
            case UNAVAILABLE ->
                "unavailable";
            case FINISHED ->
                this.formatText(forgeSlot.getItem()) + " finished";
            case RUNNING ->
                this.formatText(forgeSlot.getItem()) + " ends in " + this.formatTextAlt(DurationKt.toDuration(forgeSlot.getEndsAt() - longVal, DurationUnit.MILLISECONDS));
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    @Subscribe
    public final void onInventoryUpdated(InventoryEvent.InventoryUpdated inventoryUpdated) {
        if (active && forgeState == AutoForgeFeature.ForgeState.CLAIMING && inventoryUpdated.getInventory() == ingredientQuote) {
            this.updateAutoForgeSafe();
        }
    }

    @Subscribe
    public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
        ScreenSyncTracker.NamedEntry oldInventory = inventoryClosed.getOldInventory();
        if (oldInventory == ingredientQuote) {
            ingredientQuote = null;
            label = oldInventory.getText() + " to reopen";
        } else if (!active && Objects.equals(oldInventory.getText(), "The Forge")) {
            this.resolveForgeState(oldInventory, "closed by the player");
        }
    }

    boolean isAutoForge() {
        return BazaarAutomationManager.INSTANCE.isRunning() && BazaarAutomationManager.INSTANCE.getActiveTarget() == bazaarTarget;
    }

    void handleAutoForge(String str) {
        NebulaChatLogger.logText("Auto Forge", "Claiming stops: " + str);
        currentActive = true;
        this.recordAutoForge("full", "Your inventory is full, finished forge items stay in the forge.");
    }

    public static final CharSequence formatCharSequence(long longVal, IndexedValue indexed) {
        return indexed.getIndex() + 1 + " " + INSTANCE.formatText((ForgeSlot) indexed.getValue(), longVal);
    }

    Integer resolveForgeState(zip.nebula.client.feature.mining.commissions.ForgeState forgeState2) {
        long nowMs = System.currentTimeMillis();
        int idx = currentCounter;
        for (; idx < 7; idx++) {
            Object forgeRecipe2 = this.resolveForgeRecipe(idx);
            if (forgeRecipe2 != null) {
                ForgeRecipe forgeRecipe3 = ((ForgeRecipe) forgeRecipe2);
                if (((ForgeSlot) forgeState2.getSlots().get(idx)).getState() == ForgeSlotState.IDLE && this.resolveAutoForge(idx) <= nowMs) {
                    Iterable iterable = ACTIVE_ITEMS;
                    label43: {
                        for (Object item : iterable) {
                            Pair pair = (Pair) item;
                            if (((AutoForgeFeature.RecipeProfitEntry) pair.getSecond()).getForgeRecipe() == forgeRecipe3) {
                                forgeRecipe2 = item;
                                break label43;
                            }
                        }
                        forgeRecipe2 = null;
                    }
                    Object pair2 = (forgeRecipe2);
                    if ((kotlin.Pair)(forgeRecipe2) == null) {
                        return idx;
                    }
                    AutoForgeFeature.RecipeProfitEntry second = (AutoForgeFeature.RecipeProfitEntry) ((Pair) pair2).getSecond();
                    if (second == null) {
                        return idx;
                    }
                    AutoForgeFeature.RecipeProfitEntry recipeProfitEntry = second;
                    this.handleForgeRecipe(idx, forgeRecipe3, recipeProfitEntry.getLabel());
                }
            }
        }
        return null;
    }

    void updateAutoForgeSafe() {
        long nowMs = System.currentTimeMillis();
        ForgeSlot forgeSlot = this.resolveForgeSlot((ItemStack) ingredientQuote.getLookupMap().get(10 + primaryCounter), nowMs);
        if (forgeSlot.getState() != ForgeSlotState.FINISHED) {
            int idx = activeCounter++;
            int index = primaryCounter + 1;
            String str = this.formatTextNow(cooldownTimer.getElapsedDuration());
            String text = this.formatText(forgeSlot, nowMs);
            String text2 = str;
            int index2 = index;
            NebulaChatLogger.logText("Auto Forge", "Claimed slot " + index2 + " after " + text2 + ", it is now " + text);
            this.handleForgeState(AutoForgeFeature.ForgeState.MENU);
        }
    }

    void handleRecipeCraftPlan(AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2, long longVal) {
        if (secondaryActive) {
            if (KotlinStdlib.durationCompare(longVal, PRIMARY_TIMEOUT_DURATION) > 0) {
                NebulaChatLogger.logText("Auto Forge", "/gfs for " + ((AutoForgeFeature.IngredientQuote) recipeCraftPlan2.getActiveItems().get(recipeCraftPlan2.getCounter())).getForgeIngredient().getLabel() + " not answered after " + this.formatTextNow(longVal) + ", counting the inventory only");
                this.handleRecipeCraftPlanDirect(recipeCraftPlan2);
            }
        } else if (MinecraftAccessor.getPlayer().containerMenu != MinecraftAccessor.getPlayer().inventoryMenu) {
            if (KotlinStdlib.durationCompare(longVal, TIMEOUT_DURATION) > 0) {
                this.handleTextAlt(this.formatTextSafe() + ", " + SkyBlockMenuHelper.INSTANCE.getTextAlt() + " stayed open for " + this.formatTextNow(longVal) + " while buying", true);
            }
        } else if (KotlinStdlib.durationCompare(longVal, CURRENT_TIMEOUT_DURATION) >= 0) {
            AutoForgeFeature.IngredientQuote orNull = (AutoForgeFeature.IngredientQuote) CollectionsKt.getOrNull(recipeCraftPlan2.getActiveItems(), recipeCraftPlan2.getCounter());
            if (orNull == null) {
                this.handleRecipeCraftPlanCached(recipeCraftPlan2);
            } else {
                AutoForgeFeature.IngredientQuote ingredientQuote2 = orNull;
                int idx = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, ingredientQuote2.getLabel(), false, 2, null);
                int index = ingredientQuote2.getForgeIngredient().getCounter() * recipeCraftPlan2.getItems().size() + this.resolveText(ingredientQuote2.getLabel()) - idx;
                int index2 = SkyBlockMenuHelper.invokeWithDefaultsAlt(SkyBlockMenuHelper.INSTANCE, ingredientQuote2.getLabel(), ingredientQuote2.getForgeIngredient().getLabel(), 0, 4, null);
                int index3 = Math.min(index, index2);
                if (index3 <= 0) {
                    NebulaChatLogger.logText("Auto Forge", "No /gfs for " + ingredientQuote2.getForgeIngredient().getLabel() + ": " + (index <= 0 ? "the inventory holds " + idx : "no inventory room"));
                    int counter2 = recipeCraftPlan2.getCounter();
                    recipeCraftPlan2.setCounter(counter2 + 1);
                } else {
                    secondaryActive = true;
                    cooldownTimer.reset();
                    NebulaChatLogger.valueWithDefaults("/gfs " + ingredientQuote2.getLabel().toLowerCase(Locale.ROOT) + " " + index3, false, 2, null);
                    String str = ingredientQuote2.getLabel().toLowerCase(Locale.ROOT);
                    NebulaChatLogger.logText("Auto Forge", "Sent /gfs " + str + " " + index3 + ": short " + index + ", inventory " + idx + ", room " + index2);
                }
            }
        }
    }

    String formatSlot(List list) {
        return (list.size() == 1 ? "slot " : "slots ") + KotlinStdlib.joinToString(list, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) number -> AutoForgeFeature.formatCharSequence(KotlinReflectBridge.unboxInt(number))), 31);
    }

    void handleNamedEntry(ScreenSyncTracker.NamedEntry namedEntry) {
        zip.nebula.client.feature.mining.commissions.ForgeState forgeState2 = resolveForgeState(this, namedEntry, null, 2, null);
        ForgeRecipe forgeRecipe2 = forgeRecipe;
        if (forgeState == AutoForgeFeature.ForgeState.CONFIRMED && forgeRecipe2 != null) {
            ForgeSlot forgeSlot = (ForgeSlot) forgeState2.getSlots().get(primaryCounter);
            if (forgeSlot.getState() == ForgeSlotState.IDLE) {
                ACTIVE_ENTRIES_BY_KEY.put(primaryCounter, new AutoForgeFeature.RecipeProfitEntry(forgeRecipe2, "still idle after confirming", forgeState2.getReadAt()));
                int idx = primaryCounter + 1;
                String activeLabel2 = forgeRecipe2.getActiveLabel();
                String str = KotlinStdlib.durationToString(CURRENT_SESSION_DURATION);
                String text = activeLabel2;
                int index = idx;
                NebulaChatLogger.logText("Auto Forge", "Slot " + index + " is still idle after confirming " + text + ", retried in at least " + str);
            } else {
                ITEMS.add(TuplesKt.to(primaryCounter, forgeRecipe2));
                String activeLabel3 = forgeRecipe2.getActiveLabel();
                int index2 = primaryCounter + 1;
                String text2 = this.formatText(forgeSlot, forgeState2.getReadAt());
                int index3 = index2;
                String text3 = activeLabel3;
                NebulaChatLogger.logText("Auto Forge", "Started " + text3 + " in slot " + index3 + ", " + text2);
            }
        }
        forgeState = AutoForgeFeature.ForgeState.MENU;
        forgeRecipe = null;
        Integer intVal = this.resolveForgeStateNow(forgeState2);
        if (intVal != null) {
            int index4 = intVal.intValue();
            INSTANCE.handleAutoForgeAlt(index4);
        } else {
            intVal = this.resolveForgeState(forgeState2);
            if (intVal != null) {
                int index5 = intVal;
                ForgeRecipe forgeRecipe3 = this.resolveForgeRecipe(index5);
                primaryCounter = index5;
                currentCounter = index5 + 1;
                forgeRecipe = forgeRecipe3;
                NebulaChatLogger.logText("Auto Forge", "Starting " + forgeRecipe3.getActiveLabel() + " in slot " + (index5 + 1));
                this.handleText(10 + index5, this.formatText());
            } else {
                handleAutoForgeFeature(this, null, 1, null);
            }
        }
    }

    void handleText(int idx, String str) {
        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, ClickAction.PRIMARY, null, 4, null);
        ingredientQuote = null;
        label = str;
        cooldownTimer.reset();
    }

    String formatText(String str) {
        ForgeRecipe forgeRecipe2 = ForgeRecipeCatalog.INSTANCE.resolveForgeRecipe(str);
        if (forgeRecipe2 != null) {
            String activeLabel2 = forgeRecipe2.getActiveLabel();
            if (activeLabel2 != null) {
                return activeLabel2;
            }
        }
        String text = str;
        if (str == null) {
            text = "";
        }
        return text;
    }

    void handleRecipeCraftPlanNow(AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2) {
        AutoForgeFeature.IngredientQuote ingredientQuote2 = (AutoForgeFeature.IngredientQuote) recipeCraftPlan2.getActiveItems().get(recipeCraftPlan2.getCounter());
        long val = timestamp != null ? timestamp : (long) ((double) ingredientQuote2.getCounter() * ingredientQuote2.getThreshold());
        int counter2 = ingredientQuote2.getCounter();
        String label2 = ingredientQuote2.getForgeIngredient().getLabel();
        String str = this.formatTextNow(cooldownTimer.getElapsedDuration());
        String text = NebulaRuntime.computeText((double) val);
        String text2 = timestamp == null ? ", no Bought line, counted at the listed price" : "";
        String text3 = text;
        String text4 = str;
        String text5 = label2;
        int idx = counter2;
        NebulaChatLogger.logText("Auto Forge", "Bought " + idx + " " + text5 + " after " + text4 + " for " + text3 + text2);
        recipeCraftPlan2.setLastTimestamp(recipeCraftPlan2.getLastTimestamp() + val);
        recipeCraftPlan2.getCurrentItems().add(ingredientQuote2.getCounter() + " " + ingredientQuote2.getForgeIngredient().getLabel());
        threshold -= (double) val;
        bazaarTarget = null;
        int counter3 = recipeCraftPlan2.getCounter();
        recipeCraftPlan2.setCounter(counter3 + 1);
        cooldownTimer.reset();
    }


    void handleNamedEntry(ScreenSyncTracker.NamedEntry namedEntry, ForgeRecipe forgeRecipe2) {
        Iterable entries = namedEntry.getLookupMap().entrySet();
        Iterator it = entries.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                Entry entry = (Entry) item;
                if (!Objects.equals(SkyblockItemIdResolver.INSTANCE.resolveItemId((ItemStack) entry.getValue()), forgeRecipe2.getLabel())) {
                    continue;
                }
                obj = (Entry) item;
                break;
            }
        Integer intVal = (Entry) obj != null ? (Integer) ((Entry) obj).getKey() : null;
        if (intVal != null) {
            this.handleText(intVal, "Confirm Process");
        } else {
            label38: {
                obj = (ItemStack) namedEntry.getLookupMap().get(53);
                if (obj != null) {
                    Component hoverName = ((ItemStack) obj).getHoverName();
                    if (hoverName != null) {
                        String text = hoverName.getString();
                        if (text != null) {
                            obj = NebulaRuntime.parseTextSecondary(text);
                            break label38;
                        }
                    }
                }
                obj = null;
            }
            if (Objects.equals(obj, "Next Page")) {
                this.handleText(53, "the next " + forgeRecipe2.getForgeCategory().getLabel() + " page");
            } else {
                this.handleForgeRecipe(forgeRecipe2, "not unlocked or not found");
            }
        }
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        ScreenSyncTracker.NamedEntry inventory = inventoryOpened.getInventory();
        if (!active) {
            if (Objects.equals(inventory.getText(), "The Forge")) {
                boolean flag;
                if (valueTimeMark != null) {
                    long val = KotlinStdlib.valueTimeMarkUnbox(valueTimeMark);
                    flag = KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(val), KotlinReflectBridge.Duration_times_UwyO8pc_2(TIMEOUT_DURATION, 2)) < 0;
                } else {
                    flag = false;
                }
                if (flag) {
                    this.resolveForgeState(inventory, "late answer to a stopped call");
                    valueTimeMark = null;
                    ingredientQuote = inventory;
                    SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                }
            }
        } else if (forgeState == AutoForgeFeature.ForgeState.CALLING || forgeState == AutoForgeFeature.ForgeState.REDIAL) {
            if (Objects.equals(inventory.getText(), "The Forge")) {
                NebulaChatLogger.logText("Auto Forge", "Call " + counter + " answered after " + this.formatTextNow(KotlinStdlib.valueTimeMarkElapsedNow(KotlinStdlib.valueTimeMarkUnbox(valueTimeMark))));
                valueTimeMark = null;
                this.resolveForgeState(inventory, "answered call");
                ingredientQuote = inventory;
                currentCounter = 0;
                this.handleForgeState(AutoForgeFeature.ForgeState.MENU);
            }
        } else if (forgeState == AutoForgeFeature.ForgeState.CLAIMING) {
            if (Objects.equals(inventory.getText(), "The Forge")) {
                ingredientQuote = inventory;
                this.updateAutoForgeSafe();
            }
        } else if (forgeState == AutoForgeFeature.ForgeState.MENU || forgeState == AutoForgeFeature.ForgeState.CONFIRMED || forgeState == AutoForgeFeature.ForgeState.BACKING) {
            ingredientQuote = inventory;
            this.handleForgeState(forgeState);
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (active) {
            String text = receive.getMessage().getString();
            String str = NebulaRuntime.parseTextSecondary(text);
            switch(forgeState) {
                case CALLING:
                    String text2 = (String) ENTRIES_BY_KEY.get(str);
                    if (text2 != null) {
                        activeLabel = text2;
                        NebulaChatLogger.processTextSecondary("Auto Forge", text2);
                        handleAutoForgeFeature(this, "stopped by \"" + str + "\"", false, 2, null);
                    } else if (str.startsWith("[NPC] Fred: \u2706 ") && text.contains("\u00a7k")) {
                        this.handleAutoForgeNow("scrambled answer after " + this.formatTextNow(cooldownTimer.getElapsedDuration()));
                    }
                case REDIAL:
                default:
                    break;
                case SACKS:
                    this.handleText(str);
                    break;
                case BAZAAR:
                    if (bazaarTarget != null) {
                        Triple triple = MineshaftStateTracker.INSTANCE.parseTextExtra(str);
                        if (triple != null) {
                            Triple triple2 = triple;
                            timestamp = (Long) triple2.getThird();
                        }
                    }
                    break;
                case CLAIMING:
                    if (Objects.equals(str, "Your inventory is full!")) {
                        this.handleAutoForge("inventory full while claiming slot " + (primaryCounter + 1));
                        this.handleForgeState(AutoForgeFeature.ForgeState.MENU);
                    }
            }
        }
    }

    void handleRecipeCraftPlanSafe(AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2) {
        List list = CollectionsKt.take(recipeCraftPlan2.getItems(), recipeCraftPlan2.getActiveCounter());
        this.handleRecipeCraftPlanFast(recipeCraftPlan2);
        Iterable activeItems = recipeCraftPlan2.getActiveItems();
        for (Object item : activeItems) {
            AutoForgeFeature.IngredientQuote ingredientQuote2 = (AutoForgeFeature.IngredientQuote) item;
            CURRENT_ENTRIES_BY_KEY.merge(ingredientQuote2.getLabel(), ingredientQuote2.getForgeIngredient().getCounter() * recipeCraftPlan2.getActiveCounter(), ((java.util.function.BiFunction) (arg, obj) -> AutoForgeFeature.dispatchComposeContent(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)));
        }
        threshold = threshold - (double) (recipeCraftPlan2.getForgeRecipe().getActiveLastTimestamp() * (long) recipeCraftPlan2.getActiveCounter());
        CURRENT_ITEMS.addAll(list);
        NebulaChatLogger.logText("Auto Forge", recipeCraftPlan2.getForgeRecipe().getActiveLabel() + " ready for " + this.formatSlot(list) + ", paid " + NebulaRuntime.computeText((double) recipeCraftPlan2.getLastTimestamp()));
        Pair pairValue2 = recipeCraftPlan2.getPairValue();
        if (pairValue2 != null) {
            Pair pair = pairValue2;
            INSTANCE.resolveResult(recipeCraftPlan2.getForgeRecipe(), CollectionsKt.drop(recipeCraftPlan2.getItems(), recipeCraftPlan2.getActiveCounter()), (String) pair.getFirst(), (String) pair.getSecond());
        }
        this.updateAutoForgeDirect();
    }

    public static final Unit handleDisabled(boolean flag) {
        activeLabel = null;
        if (!flag) {
            handleAutoForgeFeatureNow(INSTANCE, "disabled", false, 2, null);
        }
        return Unit.INSTANCE;
    }

    ForgeSetup getSetup() {
        return (ForgeSetup) setupSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    String formatTextNow() {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        return !cachedActive && activeLabel != null ? activeLabel : (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive() || !SkyBlockProfileTracker.INSTANCE.isAltActive() || !SkyBlockProfileTracker.INSTANCE.isFallbackActive() ? "SkyBlock not loaded" : (SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT().length() == 0 ? "Profile ID not known yet" : (!CooldownTimer.hasElapsedWithDefaults(activeTimeoutTimer, false, 1, null) ? "world changed less than 20s ago" : (TRACKED_SET.contains(SkyBlockProfileTracker.INSTANCE.getEntry()) ? "in " + SkyBlockProfileTracker.INSTANCE.getEntry().getSecondaryText() : (!SkyBlockProfileTracker.INSTANCE.isExtendedActive() ? "no Cookie Buff" : (SkyBlockMenuHelper.INSTANCE.resolveCount("ABIPHONE", true) == 0 ? "no Abiphone in the inventory" : (MinecraftAccessor.getPlayer().containerMenu != MinecraftAccessor.getPlayer().inventoryMenu ? "a menu is open" : (AutoSellFeature.INSTANCE.isActive() || BazaarAutomationManager.INSTANCE.isRunning() || BazaarInstantSeller.INSTANCE.isRunning() || TradesMenuHelper.INSTANCE.isRunning() || WardrobeSwapperTask.INSTANCE.isRunning() || LoadoutSwapperTask.INSTANCE.isRunning() ? "another service is running" : (activeMacro == null ? (cachedActive ? null : "no macro running") : (activeMacro.shouldReturnBack() && !activeMacro.isPaused() && !activeMacro.isTravelling() ? (!cachedActive && KotlinStdlib.durationCompare(MacroLifecycleManager.INSTANCE.getTimestamp(), DurationKt.toDuration(5, DurationUnit.SECONDS)) < 0 ? activeMacro.getMacroName() + " started less than 5s ago" : null) : activeMacro.getMacroName() + " can't be paused now"))))))))));
    }



    boolean shouldAutoForge() {
        return SkyBlockMenuHelper.INSTANCE.getCountSecondary() > 0;
    }


    int resolveText(String str) {
        Integer intVal = (Integer) CURRENT_ENTRIES_BY_KEY.get(str);
        return intVal != null ? intVal : 0;
    }

    Pair resolvePairValue(long longVal) {
        return AutoForgeTasks.resolvePairValue(this, longVal);
    }

    void updateAutoForgeDirect() {
        AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2 = (AutoForgeFeature.RecipeCraftPlan) queue.removeFirstOrNull();
        if (recipeCraftPlan2 == null) {
            this.updateAutoForgeFallback();
        } else {
            recipeCraftPlan = recipeCraftPlan2;
            this.handleForgeState(AutoForgeFeature.ForgeState.SACKS);
        }
    }

    String formatTextAlt(long longVal) {
        return KotlinStdlib.durationToString(DurationKt.toDuration(KotlinStdlib.durationInWholeSeconds(longVal), DurationUnit.SECONDS));
    }

    void resetText(String str, boolean flag) {
        if (active) {
            this.handleTextAlt("reset, " + str, flag && forgeState != AutoForgeFeature.ForgeState.CALLING && forgeState != AutoForgeFeature.ForgeState.REDIAL);
        }
    }

    void handleText(String str) {
        if (secondaryActive) {
            boolean flag = str.startsWith("Command Failed: This command is on cooldown!");
            if (flag || DURATION_SECONDS_REGEX.matches(str) || MATCH_REGEX.matches(str)) {
                NebulaChatLogger.logText("Auto Forge", "/gfs answered after " + this.formatTextNow(cooldownTimer.getElapsedDuration()) + ": \"" + str + "\"");
                if (!flag) {
                    this.handleRecipeCraftPlanDirect(recipeCraftPlan);
                } else {
                    secondaryActive = false;
                    cooldownTimer.reset();
                    secondaryCounter++;
                    if (secondaryCounter >= 3) {
                        NebulaChatLogger.logText("Auto Forge", "/gfs on cooldown " + secondaryCounter + " times, counting the inventory only");
                        this.handleRecipeCraftPlanDirect(recipeCraftPlan);
                    }
                }
            }
        }
    }

    void handleTextAlt(String str, boolean flag) {
        AutoForgeTasks.handleTextAlt(this, str, flag);
    }

    void handleRecipeCraftPlanDirect(AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2) {
        secondaryActive = false;
        secondaryCounter = 0;
        int counter2 = recipeCraftPlan2.getCounter();
        recipeCraftPlan2.setCounter(counter2 + 1);
        cooldownTimer.reset();
    }

    public static final CharSequence formatCharSequence(List list, List list2, int idx) {
        return list.get(idx) + " " + ((AutoForgeFeature.IngredientQuote) list2.get(idx)).getForgeIngredient().getLabel() + " (" + INSTANCE.resolveText(((AutoForgeFeature.IngredientQuote) list2.get(idx)).getLabel()) + " kept for other slots)";
    }

    String formatTextSafe() {
        int idx = activeCounter;
        int count = ITEMS.size();
        int count2 = ACTIVE_ITEMS.size();
        int index = count;
        int index2 = idx;
        return "claimed " + index2 + ", started " + index + ", skipped " + count2;
    }

    void updateAutoForgeFast() {
        ScreenSyncTracker.NamedEntry namedEntry = ingredientQuote;
        String text = namedEntry.getText();
        if (MinecraftAccessor.getPlayer().containerMenu.containerId != namedEntry.getCount()) {
            handleAutoForgeFeature(this, this.formatTextSafe() + ", " + text + " isn't the open menu", false, 2, null);
        } else if (Objects.equals(text, "The Forge")) {
            this.handleNamedEntry(namedEntry);
        } else {
            ForgeRecipe forgeRecipe2 = forgeRecipe;
            label50: if (forgeRecipe2 != null && forgeState != AutoForgeFeature.ForgeState.CONFIRMED) {
                if (!Objects.equals(text, this.formatText()) && !Objects.equals(text, "Confirm Process")) {
                    CharSequence str = text;
                    Regex regex = FRACTION_REGEX;
                    String text2 = "";
                    if (!Objects.equals(regex.replace(str, text2), forgeRecipe2.getForgeCategory().getLabel())) {
                        break label50;
                    }
                }
                if (forgeState == AutoForgeFeature.ForgeState.BACKING) {
                    this.updateThePrevious();
                } else if (Objects.equals(text, this.formatText())) {
                    this.handleText(forgeRecipe2.getForgeCategory().getCounter(), "the " + forgeRecipe2.getForgeCategory().getLabel() + " page");
                } else if (Objects.equals(text, "Confirm Process")) {
                    this.handleNamedEntryNow(namedEntry, forgeRecipe2);
                } else {
                    this.handleNamedEntry(namedEntry, forgeRecipe2);
                }
                return;
            }
            this.handleTextNow("unexpected menu " + text);
        }
    }


    void updateAutoForgeCached() {
        long elapsedDuration = cooldownTimer.getElapsedDuration();
        switch(forgeState) {
            case CALLING:
                if (KotlinStdlib.durationCompare(elapsedDuration, TIMEOUT_DURATION) > 0) {
                    this.handleAutoForgeNow("no menu after " + this.formatTextNow(elapsedDuration));
                }
                break;
            case REDIAL:
                if (KotlinStdlib.durationCompare(elapsedDuration, DurationKt.toDuration(1, DurationUnit.SECONDS)) > 0) {
                    this.updateAutoForgeNext();
                }
                break;
            case SACKS:
                this.handleRecipeCraftPlan(recipeCraftPlan, elapsedDuration);
                break;
            case BAZAAR:
                this.dispatchRecipeCraftPlan(recipeCraftPlan, elapsedDuration);
                break;
            default:
                if (MinecraftAccessor.getPlayer().containerMenu == MinecraftAccessor.getPlayer().inventoryMenu) {
                    handleAutoForgeFeature(this, this.formatTextSafe() + ", the menu closed" + (forgeState == AutoForgeFeature.ForgeState.CONFIRMED ? " after confirming slot " + (primaryCounter + 1) + ", the next call reads it" : ""), false, 2, null);
                } else if (forgeState == AutoForgeFeature.ForgeState.CLAIMING) {
                    if (KotlinStdlib.durationCompare(elapsedDuration, ACTIVE_TIMEOUT_DURATION) > 0) {
                        this.handleTextNow("claim of slot " + (primaryCounter + 1) + " not confirmed after " + this.formatTextNow(elapsedDuration));
                    }
                } else if (ingredientQuote == null) {
                    if (KotlinStdlib.durationCompare(elapsedDuration, ACTIVE_TIMEOUT_DURATION) > 0) {
                        this.handleTextNow("timed out after " + this.formatTextNow(elapsedDuration) + " waiting for " + label);
                    }
                } else if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                    this.updateAutoForgeFast();
                }
        }
    }

    void handleForgeRecipe(ForgeRecipe forgeRecipe2, String str) {
        this.handleForgeRecipe(primaryCounter, forgeRecipe2, str);
        zip.nebula.client.feature.mining.commissions.ForgeState forgeState2 = ForgeStateStorage.INSTANCE.getForgeState();
        if (forgeState2 == null || this.resolveForgeStateNow(forgeState2) == null && this.resolveForgeState(forgeState2) == null) {
            NebulaChatLogger.logText("Auto Forge", "Nothing else to do in The Forge, closing " + (ingredientQuote != null ? ingredientQuote.getText() : null));
            handleAutoForgeFeature(this, null, 1, null);
        } else {
            forgeState = AutoForgeFeature.ForgeState.BACKING;
            this.updateThePrevious();
        }
    }

    public static void handleAutoForgeFeatureNow(AutoForgeFeature autoForgeFeature, String str, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = true;
        }
        autoForgeFeature.resetText(str, flag);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return autoForgeCategory;
    }


    public static final CharSequence formatCharSequenceNow(List list, List list2, int idx) {
        return list.get(idx) + " " + ((AutoForgeFeature.IngredientQuote) list2.get(idx)).getForgeIngredient().getLabel();
    }



    Void resolveResult(ForgeRecipe forgeRecipe2, List list, String str, String str2) {
        String activeLabel2 = forgeRecipe2.getActiveLabel();
        String text = this.formatSlot(list);
        String text2 = activeLabel2;
        NebulaChatLogger.logText("Auto Forge", "Not buying for " + text2 + " in " + text + ": " + str2);
        AutoForgeFeature autoForgeFeature = this;
        String text3 = "buy/" + forgeRecipe2.getLabel() + "/" + str;
        activeLabel2 = forgeRecipe2.getActiveLabel();
        String text4 = str2;
        String text5 = this.formatSlot(list);
        String text6;
        if (text5.length() > 0) {
            StringBuilder sb = new StringBuilder();
            char ch = text5.charAt(0);
            StringBuilder stringBuilder = sb;
            String text7 = activeLabel2;
            String text8 = text3;
            byte sizeDp = 0;
            CharSequence text9 = String.valueOf(ch).toUpperCase(Locale.ROOT);
            autoForgeFeature = this;
            text3 = text8;
            activeLabel2 = text7;
            text4 = str2;
            StringBuilder stringBuilder2 = stringBuilder.append((Object) text9);
            sizeDp = 1;
            text6 = stringBuilder2.append(text5.substring(sizeDp)).toString();
        } else {
            text6 = text5;
        }
        String text10 = list.size() == 1 ? "stays" : "stay";
        String text11 = text6;
        String text12 = text4;
        String text13 = activeLabel2;
        autoForgeFeature.recordAutoForge(text3, "Can't buy the materials for " + text13 + ", " + text12 + ". " + text11 + " " + text10 + " empty.");
        return null;
    }


    @Override
    public Role getRequiredRole() {
        return role;
    }




    public static final Unit handleBazaarTarget(BazaarTarget bazaarTarget2, AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2, BazaarFailureReason bazaarFailureReason) {
        if (bazaarTarget == bazaarTarget2) {
            actionCallback = ((kotlin.jvm.functions.Function0) () -> AutoForgeFeature.handleRecipeCraftPlanExtra(recipeCraftPlan2, bazaarFailureReason));
        }
        return Unit.INSTANCE;
    }

    void updateAutoForgeActive() {
        active = true;
        cachedActive = false;
        currentLabel = null;
        counter = 0;
        activeCounter = 0;
        currentActive = false;
        ITEMS.clear();
        ACTIVE_ITEMS.clear();
        primaryActive = false;
        if (this.getBuyMissing()) {
            SkyBlockItemApiClient.INSTANCE.updateActiveSecondary();
            BazaarPriceService.INSTANCE.updateEntry();
        }
        lastTimestamp = KotlinStdlib.monotonicMarkNow();
        activeLastTimestamp = System.currentTimeMillis();
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        statusTracker = activeMacro;
        if (activeMacro != null) {
            activeMacro.pause(MacroInterruptType.AUTO_FORGE);
        }
        NebulaChatLogger.logText("Auto Forge", activeMacro == null ? "Starting without a macro" : "Starting, paused " + activeMacro.getMacroName());
        this.updateAutoForgeNext();
    }



    void handleForgeRecipe(int idx, ForgeRecipe forgeRecipe2, String str) {
        AutoForgeFeature.RecipeProfitEntry recipeProfitEntry = new AutoForgeFeature.RecipeProfitEntry(forgeRecipe2, str, System.currentTimeMillis());
        ACTIVE_ENTRIES_BY_KEY.put(idx, recipeProfitEntry);
        ACTIVE_ITEMS.add(TuplesKt.to(idx, recipeProfitEntry));
        int index = idx + 1;
        String activeLabel2 = forgeRecipe2.getActiveLabel();
        String text = KotlinStdlib.durationToString(CURRENT_SESSION_DURATION);
        String text2 = activeLabel2;
        int index2 = index;
        NebulaChatLogger.logText("Auto Forge", "Skipped slot " + index2 + " (" + text2 + "): " + str + ", retried in at least " + text);
    }

    public static final CharSequence formatCharSequence(int idx) {
        return String.valueOf(idx + 1);
    }

    ForgeSlot resolveForgeSlot(ItemStack stack, long longVal) {
        return AutoForgeTasks.resolveForgeSlot(this, stack, longVal);
    }

    static {
SkyBlockProfileTracker.Stage[] stages = new SkyBlockProfileTracker.Stage[] { SkyBlockProfileTracker.Stage.THE_RIFT, SkyBlockProfileTracker.Stage.DUNGEON, SkyBlockProfileTracker.Stage.KUUDRAS_HOLLOW };
        TRACKED_SET = SetsKt.setOf(stages);
        Pair[] pairs = new Pair[] { TuplesKt.to("You must have an Abiphone in your inventory to use this command!", "Auto Forge needs an Abiphone in your inventory."), TuplesKt.to("You have not added this Contact to your Abiphone!", LABEL), TuplesKt.to("Unknown Abiphone Contact!", LABEL) };
        ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
    }

    void updateThePrevious() {
        this.handleText(48, "the previous menu");
    }

    int resolveIngredientQuote(AutoForgeFeature.IngredientQuote ingredientQuote2, int idx) {
        int index = SkyBlockMenuHelper.invokeWithDefaultsAlt(SkyBlockMenuHelper.INSTANCE, ingredientQuote2.getLabel(), ingredientQuote2.getForgeIngredient().getLabel(), 0, 4, null) - 64 * SkyBlockMenuHelper.INSTANCE.getCountSecondary();
        return (RangesKt.coerceAtLeast(idx - index, 0) + 63) / 64;
    }

    void handleRecipeCraftPlanAlt(AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2, String str) {
        AutoForgeFeature.IngredientQuote ingredientQuote2 = (AutoForgeFeature.IngredientQuote) recipeCraftPlan2.getActiveItems().get(recipeCraftPlan2.getCounter());
        int counter2 = ingredientQuote2.getCounter();
        String label2 = ingredientQuote2.getForgeIngredient().getLabel();
        String text = this.formatTextNow(cooldownTimer.getElapsedDuration());
        String text2 = label2;
        int idx = counter2;
        NebulaChatLogger.logText("Auto Forge", "Buying " + idx + " " + text2 + " stopped after " + text + ": " + str);
        this.updateAutoForge();
        this.handleRecipeCraftPlanFast(recipeCraftPlan2);
        this.resolveResult(recipeCraftPlan2.getForgeRecipe(), recipeCraftPlan2.getItems(), "buy", "buying " + ingredientQuote2.getForgeIngredient().getLabel() + " failed, " + str);
        this.updateAutoForgeDirect();
    }

    public static final Unit handleRecipeCraftPlanExtra(AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2, BazaarFailureReason bazaarFailureReason) {
        INSTANCE.handleRecipeCraftPlanAlt(recipeCraftPlan2, "the Bazaar failed (" + bazaarFailureReason.name().toLowerCase(Locale.ROOT) + ")");
        return Unit.INSTANCE;
    }

    void updateAutoForgeNext() {
        int idx = counter++;
        valueTimeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        NebulaChatLogger.valueWithDefaults("/call forge", false, 2, null);
        this.handleForgeState(AutoForgeFeature.ForgeState.CALLING);
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        activeTimeoutTimer.reset();
        ingredientQuote = null;
        this.resetText("world changed", false);
    }

    void dispatchRecipeCraftPlan(AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2, long longVal) {
        if (bazaarTarget != null) {
            Function0 action = actionCallback;
            if (action != null) {
                action.invoke();
            } else if (!this.isAutoForge()) {
                this.handleRecipeCraftPlanAlt(recipeCraftPlan2, "the Bazaar stopped without an answer");
            } else if (KotlinStdlib.durationCompare(longVal, SECONDARY_TIMEOUT_DURATION) > 0) {
                this.handleRecipeCraftPlanAlt(recipeCraftPlan2, "no answer from the Bazaar in " + this.formatTextNow(longVal));
            }
        } else {
            List activeItems = recipeCraftPlan2.getActiveItems();
            while (recipeCraftPlan2.getCounter() < activeItems.size() && ((AutoForgeFeature.IngredientQuote) activeItems.get(recipeCraftPlan2.getCounter())).getCounter() == 0) {
                int counter2 = recipeCraftPlan2.getCounter();
                recipeCraftPlan2.setCounter(counter2 + 1);
            }
            AutoForgeFeature.IngredientQuote orNull = (AutoForgeFeature.IngredientQuote) CollectionsKt.getOrNull(activeItems, recipeCraftPlan2.getCounter());
            if (orNull == null) {
                this.handleRecipeCraftPlanSafe(recipeCraftPlan2);
            } else {
                AutoForgeFeature.IngredientQuote ingredientQuote2 = orNull;
                Iterable iterable = CollectionsKt.drop(activeItems, recipeCraftPlan2.getCounter());
                double value = 0.0;
                for (Object item : iterable) {
                    AutoForgeFeature.IngredientQuote ingredientQuote3 = (AutoForgeFeature.IngredientQuote) item;
                    double value2 = (double) ingredientQuote3.getCounter() * ingredientQuote3.getThreshold();
                    value += value2;
                }
                double value3 = value + (double) (recipeCraftPlan2.getForgeRecipe().getActiveLastTimestamp() * (long) recipeCraftPlan2.getActiveCounter());
                double value4 = recipeCraftPlan2.getThreshold() * (double) recipeCraftPlan2.getActiveCounter();
                if ((double) recipeCraftPlan2.getLastTimestamp() + value3 > value4) {
                    String str = NebulaRuntime.computeText((double) recipeCraftPlan2.getLastTimestamp());
                    String text = NebulaRuntime.computeText(value4);
                    String text2 = this.formatTextAlt(recipeCraftPlan2.getForgeRecipe(), recipeCraftPlan2.getActiveCounter());
                    String text3 = text;
                    String text4 = str;
                    this.handleRecipeCraftPlanAlt(recipeCraftPlan2, "the Bazaar charged " + text4 + " so far, with the rest that is more than the " + text3 + " " + text2);
                } else if (value3 > threshold) {
                    this.handleRecipeCraftPlanAlt(recipeCraftPlan2, "your purse has " + NebulaRuntime.computeText(threshold) + " left");
                } else if (BazaarAutomationManager.INSTANCE.isRunning()) {
                    this.handleRecipeCraftPlanAlt(recipeCraftPlan2, "the Bazaar is busy with another feature");
                } else {
                    BazaarTarget bazaarTarget2 = new BazaarTarget(ingredientQuote2.getForgeIngredient().getLabel(), BazaarOrderSide.BUY, ingredientQuote2.getCounter());
                    bazaarTarget = bazaarTarget2;
                    actionCallback = null;
                    timestamp = null;
                    cooldownTimer.reset();
                    int counter3 = ingredientQuote2.getCounter();
                    String text5 = NebulaRuntime.computeText((double) ingredientQuote2.getCounter() * ingredientQuote2.getThreshold());
                    String label2 = ingredientQuote2.getForgeIngredient().getLabel();
                    int idx = counter3;
                    NebulaChatLogger.logText("Auto Forge", "Buying " + idx + " " + label2 + " for about " + text5);
                    BazaarAutomationManager.INSTANCE.start(bazaarTarget2, new BazaarSettings(((Runnable) () -> AutoForgeFeature.handleBazaarTarget(bazaarTarget2, recipeCraftPlan2)), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> AutoForgeFeature.handleBazaarTarget(bazaarTarget2, recipeCraftPlan2, (BazaarFailureReason) bazaarFailureReason))));
                }
            }
        }
    }

    static final List collectItems(List list, ForgeSlotState forgeSlotState) {
        Iterable indices = CollectionsKt.getIndices(list);
        Collection list2 = new ArrayList();
        for (Object item : indices) {
            int idx = ((Number) item).intValue();
            if (((ForgeSlot) list.get(idx)).getState() == forgeSlotState) {
                list2.add(item);
            }
        }
        return (List) list2;
    }

    public final boolean isActive() {
        return active;
    }

    Integer resolveForgeStateNow(zip.nebula.client.feature.mining.commissions.ForgeState forgeState2) {
        if (currentActive) {
            return null;
        } else {
            List slots = forgeState2.getSlots();
            int idx = 0;
            Iterator it = slots.iterator();
            int index;
            index = -1;
            while (it.hasNext()) {
                Object obj = it.next();
                ForgeSlot forgeSlot = (ForgeSlot) obj;
                if (forgeSlot.getState() == ForgeSlotState.FINISHED) {
                    index = idx;
                    break;
                }
                idx++;
            }
            int index2 = index;
            if (index2 < 0) {
                return null;
            } else if (this.shouldAutoForge()) {
                return index2;
            } else {
                this.handleAutoForge("no empty inventory slot for " + this.formatText(((ForgeSlot) forgeState2.getSlots().get(index2)).getItem()) + " in slot " + (index2 + 1));
                return null;
            }
        }
    }

    @Subscribe
    public final void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
        if (pauseChanged.getPreviousReason() == MacroInterruptType.AUTO_FORGE) {
            handleAutoForgeFeatureNow(this, "pause interrupted by " + pauseChanged.getNewReason().name(), false, 2, null);
        }
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        if (stopped.getMacro() == statusTracker) {
            statusTracker = null;
            handleAutoForgeFeatureNow(this, stopped.getMacro().getMacroName() + " stopped", false, 2, null);
        }
    }

    void handleNamedEntryNow(ScreenSyncTracker.NamedEntry namedEntry, ForgeRecipe forgeRecipe2) {
        ItemStack stack = (ItemStack) namedEntry.getLookupMap().get(31);
        if ((stack != null) && (stack.is(Items.DYED_TERRACOTTA.lime()))) {
            this.handleText(31, "The Forge after confirming slot " + (primaryCounter + 1));
            forgeState = AutoForgeFeature.ForgeState.CONFIRMED;
        } else if ((stack != null) && (stack.is(Items.DYED_TERRACOTTA.red()))) {
            this.handleForgeRecipe(forgeRecipe2, "missing materials");
        } else {
            String str;
            label42: {
                if (stack != null) {
                    Component hoverName = stack.getHoverName();
                    if (hoverName != null) {
                        str = hoverName.getString();
                        break label42;
                    }
                }
                str = null;
            }
            this.handleTextNow("Confirm Process shows " + str + " in slot 31");
        }
    }

    public static final CharSequence formatCharSequenceAlt(Entry entry) {
        return ((ForgeRecipe) entry.getKey()).getActiveLabel() + " in " + INSTANCE.formatSlot((List) entry.getValue());
    }

    void updateAutoForgeFallback() {
        recipeCraftPlan = null;
        CollectionsKt.removeAll(ACTIVE_ITEMS, ((kotlin.jvm.functions.Function1) pair -> AutoForgeFeature.canMissingMaterials((kotlin.Pair) pair)));
        if (CURRENT_ITEMS.isEmpty()) {
            this.handleTextAlt(this.formatTextSafe() + ", bought nothing to start", true);
        } else {
            Iterable iterable = CURRENT_ITEMS;
            for (Object item : iterable) {
                int idx = ((Number) item).intValue();
                ACTIVE_ENTRIES_BY_KEY.remove(idx);
            }
            NebulaChatLogger.logText("Auto Forge", "Buying done, calling again for " + this.formatSlot(CURRENT_ITEMS));
            counter = 0;
            this.updateAutoForgeNext();
        }
    }

    @Subscribe
    public final void onResumed(MacroLifecycleEvent.Resumed resumed) {
        activeLabel = null;
        ACTIVE_TRACKED_SET.clear();
    }

    public static final CharSequence formatCharSequenceExtra(AutoForgeFeature.IngredientQuote ingredientQuote2) {
        int counter2 = ingredientQuote2.getForgeIngredient().getCounter();
        String label2 = ingredientQuote2.getForgeIngredient().getLabel();
        String str = NebulaRuntime.computeText(ingredientQuote2.getThreshold());
        String label3 = ingredientQuote2.getLabel();
        String text = label2;
        return counter2 + " " + text + " (" + label3 + ") at " + str;
    }

    boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    ForgeRecipe resolveForgeRecipe(int idx) {
        return ForgeRecipeCatalog.INSTANCE.resolveForgeRecipe(this.getSetup().isSameForAll() ? this.getSetup().getAll() : (String) this.getSetup().getSlots().get(idx));
    }

    void handleRecipeCraftPlanFast(AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2) {
        if (!recipeCraftPlan2.getCurrentItems().isEmpty()) {
            String str = KotlinStdlib.joinToString(CollectionsKt.dropLast(recipeCraftPlan2.getCurrentItems(), 1), null, null, null, 0, null, null, 63);
            String text = str.length() == 0 ? (String) CollectionsKt.last(recipeCraftPlan2.getCurrentItems()) : str + " and " + CollectionsKt.last(recipeCraftPlan2.getCurrentItems());
            String text2 = NebulaRuntime.computeText((double) recipeCraftPlan2.getLastTimestamp());
            String text3 = this.formatSlot(CollectionsKt.take(recipeCraftPlan2.getItems(), recipeCraftPlan2.getActiveCounter()));
            String text4 = text2;
            NebulaChatLogger.processText("Auto Forge", "Bought " + text + " for " + text4 + " coins for " + text3 + ".");
        }
    }

    boolean getBuyMissing() {
        return (Boolean) buyMissingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (active) {
            this.updateAutoForgeCached();
        } else if (this.getEnabled() || cachedActive) {
            if (cachedActive || this.resolveAutoForge() <= System.currentTimeMillis()) {
                String str = this.formatTextNow();
                if (str == null) {
                    this.updateAutoForgeActive();
                } else {
                    String text = str;
                    if (!Objects.equals(text, currentLabel)) {
                        currentLabel = text;
                        NebulaChatLogger.logText("Auto Forge", "Due, waiting: " + text);
                    }
                    if (cachedActive || Objects.equals(text, "no Cookie Buff") || Objects.equals(text, "no Abiphone in the inventory")) {
                        this.recordAutoForge("wait/" + text, "Waiting: " + text + ".");
                    }
                }
            }
        }
    }

    long resolveAutoForge(int idx) {
        AutoForgeFeature.RecipeProfitEntry recipeProfitEntry = (AutoForgeFeature.RecipeProfitEntry) ACTIVE_ENTRIES_BY_KEY.get(idx);
        long val;
        if (recipeProfitEntry != null) {
            AutoForgeFeature.RecipeProfitEntry recipeProfitEntry2 = recipeProfitEntry;
            val = recipeProfitEntry2.getLastTimestamp() + KotlinStdlib.durationInWholeMillis(CURRENT_SESSION_DURATION);
        } else {
            val = 0L;
        }
        return val;
    }

    zip.nebula.client.feature.mining.commissions.ForgeState resolveForgeState(ScreenSyncTracker.NamedEntry namedEntry, String str) {
        long nowMs = System.currentTimeMillis();
        byte sizeDp = 7;
        ArrayList list = new ArrayList(sizeDp);
        for (int i = 0; i < sizeDp; i++) {
            list.add(INSTANCE.resolveForgeSlot((ItemStack) namedEntry.getLookupMap().get(10 + i), nowMs));
        }
        List list2 = list;
        Double score = MiningStatsFetcher.INSTANCE.getScore();
        double value;
        if (score != null) {
            value = score;
        } else {
            zip.nebula.client.feature.mining.commissions.ForgeState forgeState2 = ForgeStateStorage.INSTANCE.getForgeState();
            Double value2 = forgeState2 != null ? forgeState2.getQuickForge() : null;
            value = value2 != null ? value2 : 0.0;
        }
        double value3 = value;
        List list3 = list2;
        zip.nebula.client.feature.mining.commissions.ForgeState forgeState3 = new zip.nebula.client.feature.mining.commissions.ForgeState(list3, nowMs, value3);
        ForgeStateStorage.INSTANCE.recordForgeState(forgeState3);
        if (str != null) {
            NebulaChatLogger.logText("Auto Forge", "Slots read (" + str + "): " + KotlinStdlib.joinToString(CollectionsKt.withIndex(forgeState3.getSlots()), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) indexed -> AutoForgeFeature.formatCharSequence(nowMs, (kotlin.collections.IndexedValue) indexed)), 31));
        }
        return forgeState3;
    }

    AutoForgeFeature.RecipeCraftPlan resolveRecipeCraftPlan(ForgeRecipe forgeRecipe2, List list) {
        return AutoForgeTasks.resolveRecipeCraftPlan(this, forgeRecipe2, list);
    }

    String formatTextAlt(ForgeRecipe forgeRecipe2, int idx) {
        return idx == 1 ? forgeRecipe2.getActiveLabel() + " is worth" : idx + " " + forgeRecipe2.getActiveLabel() + " are worth";
    }

    public static final CharSequence formatSlot(List list, int idx) {
        return "slot " + (idx + 1) + " " + INSTANCE.formatText(((ForgeSlot) list.get(idx)).getItem());
    }

    void handleTextNow(String str) {
        if (str == null && this.getBuyMissing() && !primaryActive) {
            Iterable iterable = ACTIVE_ITEMS;
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = false;
            } else {
                Iterator it = iterable.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    Pair pair = (Pair) obj;
                    if (Objects.equals(((AutoForgeFeature.RecipeProfitEntry) pair.getSecond()).getLabel(), "missing materials")) {
                        flag = true;
                        break;
                    }
                }
            }
            if (flag) {
                this.updateAutoForgeInternal();
                return;
            }
        }
        String[] strs = new String[] { this.formatTextSafe(), str };
        this.handleTextAlt(KotlinStringUtils.joinToString(CollectionsKt.listOfNotNull(strs), ", "), true);
    }

    public static final boolean canMissingMaterials(Pair pair) {
        return Objects.equals(((AutoForgeFeature.RecipeProfitEntry) pair.getSecond()).getLabel(), "missing materials");
    }

    public static zip.nebula.client.feature.mining.commissions.ForgeState resolveForgeState(AutoForgeFeature autoForgeFeature, ScreenSyncTracker.NamedEntry namedEntry, String str, int idx, Object obj) {
        if ((idx & 2) != 0) {
            str = null;
        }
        return autoForgeFeature.resolveForgeState(namedEntry, str);
    }

    public static final CharSequence formatSlotAlt(int idx) {
        return "slot " + (idx + 1) + " skipped for " + ((AutoForgeFeature.RecipeProfitEntry) MapsKt.getValue(ACTIVE_ENTRIES_BY_KEY, Integer.valueOf(idx))).getLabel();
    }

    String formatTextNow(long longVal) {
        return KotlinReflectBridge.Duration_toString_impl_2(longVal, DurationUnit.SECONDS, 1);
    }


    void handleAutoForgeAlt(int idx) {
        primaryCounter = idx;
        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 10 + idx, ClickAction.PRIMARY, null, 4, null);
        this.handleForgeState(AutoForgeFeature.ForgeState.CLAIMING);
    }

    void handleRecipeCraftPlanCached(AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2) {
        AutoForgeTasks.handleRecipeCraftPlanCached(this, recipeCraftPlan2);
    }

    void handleForgeState(AutoForgeFeature.ForgeState forgeState2) {
        forgeState = forgeState2;
        cooldownTimer.reset();
        timeoutTimer.reset();
    }

    void updateAutoForgeInternal() {
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        primaryActive = true;
        threshold = SkyBlockProfileTracker.INSTANCE.getAmount();
        secondaryActive = false;
        secondaryCounter = 0;
        CURRENT_ITEMS.clear();
        CURRENT_ENTRIES_BY_KEY.clear();
        queue.clear();
        Iterable iterable = ACTIVE_ITEMS;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            Pair pair = (Pair) item;
            if (Objects.equals(((AutoForgeFeature.RecipeProfitEntry) pair.getSecond()).getLabel(), "missing materials")) {
                list.add(item);
            }
        }
        iterable = (List) list;
        Map map = new LinkedHashMap();
        for (Object item2 : iterable) {
            Pair pair2 = (Pair) item2;
            ForgeRecipe forgeRecipe2 = ((AutoForgeFeature.RecipeProfitEntry) pair2.getSecond()).getForgeRecipe();
            Object obj = map.get(forgeRecipe2);
            Object item3;
            if (obj == null) {
                List list2 = new ArrayList();
                map.put(forgeRecipe2, list2);
                item3 = list2;
            } else {
                item3 = obj;
            }
            List list3 = (List) item3;
            Pair pair3 = (Pair) item2;
            list3.add(((Number) pair3.getFirst()).intValue());
        }
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            ForgeRecipe key = (ForgeRecipe) entry.getKey();
            List value = (List) entry.getValue();
            AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2 = INSTANCE.resolveRecipeCraftPlan(key, value);
            if (recipeCraftPlan2 != null) {
                AutoForgeFeature.RecipeCraftPlan recipeCraftPlan3 = recipeCraftPlan2;
                ArrayDeque arrayDeque = queue;
                arrayDeque.add(recipeCraftPlan3);
            }
        }
        NebulaChatLogger.logText("Auto Forge", "Buying for " + queue.size() + " recipes, purse " + NebulaRuntime.computeText(threshold));
        this.updateAutoForgeDirect();
    }

    public static void handleAutoForgeFeature(AutoForgeFeature autoForgeFeature, String str, int idx, Object obj) {
        if ((idx & 1) != 0) {
            str = null;
        }
        autoForgeFeature.handleTextNow(str);
    }

    void handleAutoForgeNow(String str) {
        NebulaChatLogger.logText("Auto Forge", "Call " + counter + " not answered: " + str);
        if (counter < 5) {
            this.handleForgeState(AutoForgeFeature.ForgeState.REDIAL);
        } else {
            currentLastTimestamp = System.currentTimeMillis() + KotlinStdlib.durationInWholeMillis(ACTIVE_SESSION_DURATION);
            handleAutoForgeFeature(this, "gave up after " + counter + " unanswered calls, next try in at least " + KotlinStdlib.durationToString(ACTIVE_SESSION_DURATION), false, 2, null);
        }
    }

    Set collectTrackedSet() {
        Integer intVal = null;
        Iterable strippedLines = TabListManager.INSTANCE.getStrippedLines();
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(strippedLines, 10));
        for (Object item : strippedLines) {
            String str = (String) item;
            list.add(StringsKt.trim(str).toString());
        }
        List list2 = (List) list;
        int idx = 0;
        Iterator it = list2.iterator();
        int index;
        index = -1;
        while (it.hasNext()) {
            Object obj = it.next();
            String text = (String) obj;
            if (text.contains("Forges:")) {
                index = idx;
                break;
            }
            idx++;
        }
        int index2 = index;
        if (index2 < 0) {
            return SetsKt.emptySet();
        } else {
            Iterable iterable = CollectionsKt.drop(list2, index2 + 1);
            ArrayList list3 = new ArrayList();
            for (Object item2 : iterable) {
                String text2 = (String) item2;
                if (text2.length() <= 0) {
                    break;
                }
                list3.add(item2);
            }
            Iterable iterable2 = list3;
            Collection list4 = new ArrayList();
            for (Object item3 : iterable2) {
                label58: {
                    String text3 = (String) item3;
                    MatchResult match = NUMERIC_REGEX.matchEntire(text3);
                    if (match != null) {
                        List groups = match.getGroupValues();
                        if (groups != null) {
                            String text4 = (String) groups.get(1);
                            if (text4 != null) {
                                intVal = Integer.parseInt(text4);
                                break label58;
                            }
                        }
                    }
                    intVal = null;
                }
                if (intVal != null) {
                    Integer intVal2 = intVal;
                    list4.add(intVal2);
                }
            }
            return CollectionsKt.toSet((List) list4);
        }
    }

    public static final class IngredientQuote {

        public final ForgeIngredient forgeIngredient;

        public final String label;

        public final double threshold;

        public int counter;

        public IngredientQuote(ForgeIngredient forgeIngredient2, String label2, double threshold2) {
            this.forgeIngredient = forgeIngredient2;
            this.label = label2;
            this.threshold = threshold2;
        }

        public final ForgeIngredient getForgeIngredient() {
            return this.forgeIngredient;
        }

        public final String getLabel() {
            return this.label;
        }

        public final double getThreshold() {
            return this.threshold;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final void setCounter(int counter2) {
            this.counter = counter2;
        }
    }

    public static final class RecipeProfitEntry {

        public final ForgeRecipe forgeRecipe;

        public final String label;

        public final long lastTimestamp;

        public RecipeProfitEntry(ForgeRecipe forgeRecipe2, String label2, long lastTimestamp2) {
            this.forgeRecipe = forgeRecipe2;
            this.label = label2;
            this.lastTimestamp = lastTimestamp2;
        }

        public final ForgeRecipe getForgeRecipe() {
            return this.forgeRecipe;
        }

        public final String getLabel() {
            return this.label;
        }

        public final long getLastTimestamp() {
            return this.lastTimestamp;
        }
    }

    public static enum ForgeState {

        CALLING,
        REDIAL,
        MENU,
        CLAIMING,
        CONFIRMED,
        BACKING,
        SACKS,
        BAZAAR;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class RecipeCraftPlan {

        public final ForgeRecipe forgeRecipe;

        public final List items;

        public final List activeItems;

        public final double threshold;

        public int counter;

        public int activeCounter;

        public Pair pairValue;

        public long lastTimestamp;

        public final List currentItems;

        public RecipeCraftPlan(ForgeRecipe forgeRecipe2, List items2, List activeItems2, double threshold2) {
            this.forgeRecipe = forgeRecipe2;
            this.items = items2;
            this.activeItems = activeItems2;
            this.threshold = threshold2;
            this.currentItems = new ArrayList();
        }

        public final ForgeRecipe getForgeRecipe() {
            return this.forgeRecipe;
        }

        public final List getItems() {
            return this.items;
        }

        public final List getActiveItems() {
            return this.activeItems;
        }

        public final double getThreshold() {
            return this.threshold;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final void setCounter(int counter2) {
            this.counter = counter2;
        }

        public final int getActiveCounter() {
            return this.activeCounter;
        }

        public final void setActiveCounter(int activeCounter2) {
            this.activeCounter = activeCounter2;
        }

        public final Pair getPairValue() {
            return this.pairValue;
        }

        public final void setPairValue(Pair pairValue2) {
            this.pairValue = pairValue2;
        }

        public final long getLastTimestamp() {
            return this.lastTimestamp;
        }

        public final void setLastTimestamp(long lastTimestamp2) {
            this.lastTimestamp = lastTimestamp2;
        }

        public final List getCurrentItems() {
            return this.currentItems;
        }
    }


}
