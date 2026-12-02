package zip.nebula.client.feature.hunting;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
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
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.ExecutorsKt;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.hunting.shard.AttributeMaxerHelper;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AttributeMaxerFeature extends SkyblockMacroBase implements FeatureBase {

    public static final AttributeMaxerFeature INSTANCE = new AttributeMaxerFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(
            AttributeMaxerFeature.class,
            "selectedCategories",
            "getSelectedCategories()I",
            0
        ),
        new PropertyReference1Impl(
            AttributeMaxerFeature.class,
            "maxPrice",
            "getMaxPrice()Ljava/lang/Number;",
            0
        ),
        new PropertyReference1Impl(AttributeMaxerFeature.class, "completionMaxer", "getCompletionMaxer()Z", 0),
        new PropertyReference1Impl(
            AttributeMaxerFeature.class,
            "syphonBatchSize",
            "getSyphonBatchSize()Ljava/lang/Number;",
            0
        ),
        new PropertyReference1Impl(AttributeMaxerFeature.class, "showHud", "getShowHud()Z", 0)
    };
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
    public static final KeybindSetting component = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle " + INSTANCE.getMacroName(),
        null,
        (Function1) boolVal -> handleAttributeMaxer(((Boolean) boolVal).booleanValue()),
        null,
        null,
        52,
        null
    );
    public static final Regex DURATION_SECONDS_REGEX = AttributeMaxerHelper.SYPHON_REMAINING_REGEX;
    public static final Regex MATCH_REGEX = AttributeMaxerHelper.SOURCE_SHARD_REGEX;
    public static final NamedSettingOption targetDefault = new IslandRoute(
        "Default",
        SkyBlockProfileTracker.Stage.GALATEA,
        CollectionsKt.emptyList()
    );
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
        INSTANCE,
        false,
        "Collection Completion",
        "Buy 1 of each shard for david.",
        null,
        null,
        24,
        null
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
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Show Stats HUD",
        null,
        null,
        null,
        28,
        null
    );
    public static final List ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Attribute Maxer Stats",
            null,
            (Function0) AttributeMaxerFeature::shouldAttributeMaxer,
            null,
            AttributeMaxerHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );
    public static final CooldownTimer timeoutTimer = new CooldownTimer(
        DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
        null
    );
    public static final Regex FRACTION_REGEX = AttributeMaxerHelper.ATTRIBUTE_MENU_REGEX;
    public static final Regex ACTIVE_FRACTION_REGEX = AttributeMaxerHelper.HUNTING_BOX_REGEX;
    public static MacroState macroState = MacroState.STARTUP_SYPHON;
    public static int counter;
    public static CooldownTimer cooldownTimer;
    public static final Set<String> TRACKED_SET = new LinkedHashSet<>();
    public static List<ShardItem> items = SnapshotStateKt.mutableStateListOf();
    public static List<ShardItem> activeItems = SnapshotStateKt.mutableStateListOf();
    public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(null);

    static {
        TEXT_ARRAY = new String[] {
            "All",
            "Combat",
            "Fishing",
            "Farming",
            "Foraging",
            "Mining",
            "Taming",
            "Enchanting",
            "Hunting",
            "Global"
        };
        selectedCategoriesDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Category",
            "The category of attributes to max",
            TEXT_ARRAY,
            null,
            null,
            48,
            null
        );
    }

    public AttributeMaxerFeature() {
        super("Attribute Maxer", HuntingModule.INSTANCE, null, 0L, 12, null);
    }

    public static final void handleShardItem(ShardItem shardItem) {
        NebulaChatLogger.logText(
            "Bought " + shardItem.getName() + "x" + shardItem.getAmount() + " for " + shardItem.getPrice() + " coins."
        );
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        INSTANCE.transitionToState(MacroState.CLAIMING);
        timeoutTimer.reset();
    }

    public static final Unit handleShardItem(ShardItem shardItem, BazaarFailureReason failureReason) {
        NebulaChatLogger.logText(
            "Failed to buy " + shardItem.getName() + "x" + shardItem.getAmount() + ". Reason: " + failureReason
        );
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        INSTANCE.advancePurchaseQueue();
        timeoutTimer.reset();
        return Unit.INSTANCE;
    }

    public static final Number resolveAmount(AttributeMaxerFeature feature) {
        return feature.getMaxPrice();
    }

    public static final Unit updateAttributeMaxerNow() {
        return AttributeMaxerHelper.rightClickItem();
    }

    public static final void handleAttributeMaxerFeature(AttributeMaxerFeature feature) {
        feature.advancePurchaseQueue();
    }

    public static final Unit handleAttributeMaxer(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final boolean shouldAttributeMaxer() {
        return INSTANCE.getShowHud();
    }

    public final void transitionToState(MacroState nextState) {
        NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + nextState);
        macroState = nextState;
    }

    public final CooldownTimer getOrCreateStartupTimer(long duration) {
        if (cooldownTimer == null) {
            cooldownTimer = new CooldownTimer(duration);
        }
        return cooldownTimer;
    }

    public final int incrementClaimedCounter() {
        counter++;
        return counter;
    }

    private void advancePurchaseQueue() {
        this.setShardItem(null);
        if (counter >= this.getSyphonBatchSize().intValue()) {
            this.transitionToState(MacroState.SYPHONING);
            return;
        }
        String failureMessage = AttributeMaxerHelper.selectNextAffordableTarget(this);
        if (failureMessage == null) {
            this.transitionToState(MacroState.BUYING);
            return;
        }
        if (counter > 0) {
            NebulaChatLogger.logText(
                this.getMacroName(),
                "Can't buy more shards, syphoning the last " + counter + " first."
            );
            this.transitionToState(MacroState.SYPHONING);
            return;
        }
        NebulaChatLogger.processTextAlternate(failureMessage);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (macroState != MacroState.STARTUP_SYPHON && macroState != MacroState.SYPHONING) {
            return;
        }
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (message.startsWith("You don't have any Shards to Syphon!")) {
            NebulaChatLogger.logText("No shards to syphon");
        } else if (message.startsWith("You used Syphon")) {
            NebulaChatLogger.logText("Syphoned shards");
        } else {
            return;
        }
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        timeoutTimer.reset();
        if (macroState == MacroState.STARTUP_SYPHON) {
            this.transitionToState(MacroState.SWEEPING);
        } else {
            counter = 0;
            this.advancePurchaseQueue();
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            return;
        }
        switch (macroState) {
            case STARTUP_SYPHON -> AttributeMaxerHelper.tickSyphonMenu(this, true, TRACKED_SET, timeoutTimer);
            case SWEEPING -> AttributeMaxerHelper.tickAttributeSweep(
                this,
                this.resolveExpectedCategoryLabel(),
                this.getCompletionMaxer(),
                timeoutTimer
            );
            case CALCULATING -> this.startPriceCalculation();
            case BUYING -> this.tickBuyingState();
            case CLAIMING -> AttributeMaxerHelper.tickClaimShards(
                this,
                strafeTimer,
                timeoutTimer,
                this.getSyphonBatchSize().intValue()
            );
            case SYPHONING -> AttributeMaxerHelper.tickSyphonMenu(this, false, TRACKED_SET, timeoutTimer);
        }
    }

    private String resolveExpectedCategoryLabel() {
        int index = this.getSelectedCategories();
        return index == 0 ? "None" : TEXT_ARRAY[index];
    }

    private void startPriceCalculation() {
        if (job != null && job.isActive()) {
            return;
        }
        if (items.isEmpty()) {
            NebulaChatLogger.processTextAlternate("No unmaxed shards found.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        NebulaClient.INSTANCE.getLOGGER().info(items.toString());
        job = CoroutineUtils.launch(
            NebulaRuntime.getCLIENT_SCOPE(),
            ExecutorsKt.from(MinecraftAccessor.getInstance()),
            new AsyncFetchCoroutine(null)
        );
    }

    private void tickBuyingState() {
        ShardItem currentItem = this.getShardItem();
        if (currentItem == null) {
            this.advancePurchaseQueue();
            return;
        }
        BazaarAutomationManager.INSTANCE.startOrUpdate(
            new BazaarTarget(currentItem.getName(), BazaarOrderSide.BUY, currentItem.getAmount()),
            new BazaarSettings(
                () -> handleShardItem(currentItem),
                (Function1) reason -> handleShardItem(currentItem, (BazaarFailureReason) reason)
            )
        );
    }

    @Override
    public void onFullPause() {
        if (BazaarAutomationManager.INSTANCE.isRunning()) {
            NebulaChatLogger.processTextPrimary(
                this.getMacroName(),
                "Shard purchase interrupted. Check your inventory before restarting."
            );
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
            return;
        }
        this.resetTransientState();
    }

    @Override
    public void resetTransientState() {
        if (job != null) {
            KotlinStdlib.cancelJob(job, null, 1);
        }
        job = null;
        BazaarAutomationManager.INSTANCE.stopIfRunning();
        strafeTimer.releaseMovementKeys(true);
        this.transitionToState(MacroState.STARTUP_SYPHON);
        counter = 0;
        cooldownTimer = null;
        TRACKED_SET.clear();
        items.clear();
        activeItems.clear();
        this.setShardItem(null);
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
    }

    @Override
    public boolean shouldReturnBack() {
        return !BazaarAutomationManager.INSTANCE.isRunning() && macroState != MacroState.CALCULATING;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return component;
    }

    @Override
    public boolean onEnable() {
        if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            NebulaChatLogger.processTextPrimary("You need to have a booster cookie to use this macro!");
            return false;
        }
        if (!AttributeMaxerHelper.isHotbarCompletelyEmpty()) {
            NebulaChatLogger.processTextPrimary("You must have an empty hotbar to use this macro!");
            return false;
        }
        NebulaChatLogger.processTextPrimary(
            this.getMacroName(),
            "Attribute Maxer Macro is experimental and may not work as expected."
        );
        this.resetTransientState();
        return true;
    }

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

    public final List<ShardItem> getItems() {
        return items;
    }

    public final List<ShardItem> getActiveItems() {
        return activeItems;
    }

    public final ShardItem getShardItem() {
        State state = mutableState;
        return (ShardItem) state.getValue();
    }

    public final void setShardItem(ShardItem shardItem) {
        mutableState.setValue(shardItem);
    }

    private int getSelectedCategories() {
        return ((Number) selectedCategoriesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    private Number getMaxPrice() {
        return (Number) maxPriceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean getCompletionMaxer() {
        return (Boolean) completionMaxerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private Number getSyphonBatchSize() {
        return (Number) syphonBatchSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return targetDefault;
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    public enum MacroState {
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
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object item3;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    item3 = BazaarPriceService.INSTANCE;
                    Continuation continuation = this;
                    this.label = 1;
                    item3 = ((BazaarPriceService) item3).executeAsync(continuation);
                    if (item3 == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    item3 = obj;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            if (!(Boolean) item3) {
                NebulaChatLogger.processTextPrimary("Failed to calculate attribute prices.");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(
                    AttributeMaxerFeature.INSTANCE,
                    MacroLifecycleManager.Mode.ERROR
                );
                return Unit.INSTANCE;
            }
            AttributeMaxerHelper.populateAffordableTargets(AttributeMaxerFeature.INSTANCE);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncFetchCoroutine(continuation);
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((AsyncFetchCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCoroutineScope((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ShardItem {

        public final String id;
        public final String name;
        public final Integer price;
        public final Integer amount;

        public ShardItem(String id, String name, Integer price, Integer amount) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.amount = amount;
        }

        public ShardItem(
            String id,
            String name,
            Integer price,
            Integer amount,
            int mask,
            DefaultConstructorMarker defaultMarker
        ) {
            this(
                (mask & 1) != 0 ? null : id,
                name,
                (mask & 4) != 0 ? null : price,
                (mask & 8) != 0 ? null : amount
            );
        }

        public ShardItem(String name, Integer amount) {
            this(null, name, null, amount, 5, null);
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

        public final ShardItem resolveShardItem(String id, String name, Integer price, Integer amount) {
            return new ShardItem(id, name, price, amount);
        }

        public static ShardItem copyWithDefaults(
            ShardItem shardItem,
            String id,
            String name,
            Integer price,
            Integer amount,
            int mask,
            Object obj
        ) {
            return shardItem.resolveShardItem(
                (mask & 1) != 0 ? shardItem.id : id,
                (mask & 2) != 0 ? shardItem.name : name,
                (mask & 4) != 0 ? shardItem.price : price,
                (mask & 8) != 0 ? shardItem.amount : amount
            );
        }

        @Override
        public String toString() {
            return "ShardItem(id=" + this.id
                + ", name=" + this.name
                + ", price=" + this.price
                + ", amount=" + this.amount + ")";
        }

        @Override
        public int hashCode() {
            int hash = this.id == null ? 0 : this.id.hashCode();
            hash = hash * 31 + this.name.hashCode();
            hash = hash * 31 + (this.price == null ? 0 : this.price.hashCode());
            return hash * 31 + (this.amount == null ? 0 : this.amount.hashCode());
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ShardItem that)) {
                return false;
            }
            return Objects.equals(this.id, that.id)
                && Objects.equals(this.name, that.name)
                && Objects.equals(this.price, that.price)
                && Objects.equals(this.amount, that.amount);
        }
    }

    public static final class AttributeMaxerHudSingletons {

        public static final AttributeMaxerHudSingletons INSTANCE = new AttributeMaxerHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -32163362,
            false,
            (Function2) (composer, number) -> renderMaxerHud(
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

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
