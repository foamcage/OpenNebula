package zip.nebula.client.feature.rift;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.awt.Color;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.AutoItemUseEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.rift.bacte.AutonullCombatHandler;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZone;
import zip.nebula.client.feature.rift.snake.LivingCaveFloorNavigator;
import zip.nebula.client.feature.rift.snake.LivingCaveZoneCache;
import zip.nebula.client.feature.rift.snake.LivingMetalZone;
import zip.nebula.client.feature.rift.snake.LivingSnakeHudView;
import zip.nebula.client.feature.rift.snake.LivingSnakeSessionCoordinator;
import zip.nebula.client.feature.rift.snake.LivingSnakeStrategy;
import zip.nebula.client.feature.rift.snake.LivingSnakeTools;
import zip.nebula.client.feature.rift.snake.SnakeDuoLinkClient;
import zip.nebula.client.feature.rift.snake.SnakeMessage;
import zip.nebula.client.feature.rift.snake.SnakePartnerWarpManager;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.network.ws.BackendConnectionManager;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class LivingMetalSnakeMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final LivingMetalSnakeMacroFeature INSTANCE = new LivingMetalSnakeMacroFeature();

    public static final KProperty<?>[] DELEGATED_PROPERTIES = new KProperty<?>[]{
        new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "modeSetting", "getModeSetting()I", 0),
        new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "roleSetting", "getRoleSetting()I", 0),
        new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "partnerSetting", "getPartnerSetting()Ljava/lang/String;", 0),
        new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "partyWarp", "getPartyWarp()Z", 0),
        new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "partnerTimeout", "getPartnerTimeout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "stillness", "getStillness()Z", 0),
        new PropertyReference1Impl(LivingMetalSnakeMacroFeature.class, "showHud", "getShowHud()Z", 0)
    };

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );

    public static final KeybindSetting toggleLivingMetalSnakeMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Living Metal Snake Macro",
        null,
        (Function1<Object, Object>) boolVal -> LivingMetalSnakeMacroFeature.handleSnakeMacro((Boolean) boolVal),
        null,
        null,
        52,
        null
    );

    public static final DropdownSetting modeSettingDelegate;
    public static final DropdownSetting roleSettingDelegate;

    public static final TextSetting partnerSettingSetting = FeatureBase.textSettingWithDefaults(
        INSTANCE,
        "",
        "Partner",
        "Minecraft name of your partner. They need Nebula and this macro in the other role.",
        16,
        (Function0<Object>) LivingMetalSnakeMacroFeature::shouldSnakeMacroDirect,
        null,
        32,
        null
    );

    public static final ToggleSetting partyWarpSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Party Warp",
        "Pull your partner into your lobby with /p warp when you lead the party.",
        (Function0<Object>) LivingMetalSnakeMacroFeature::shouldSnakeMacroNow,
        null,
        16,
        null
    );

    public static final SliderSetting partnerTimeoutSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        2,
        "Partner Timeout",
        "How long to wait for a missing partner when you can't go on alone.",
        1,
        30,
        0,
        DurationUnit.MINUTES,
        (Function0<Object>) LivingMetalSnakeMacroFeature::shouldSnakeMacroActive,
        null,
        288,
        null
    );

    public static final ToggleSetting stillnessSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Living Stillness",
        "Also work the snakes in the Living Stillness under the cave, down through the hole in the cave's floor and back up by the launch pad under it. Frostbite there drains Rift Time unless your armor has Living Metal applied. In Duo, both of you need it on.",
        null,
        null,
        24,
        null
    );

    public static final MacroStatsTracker.NamedEntry snakesStat = INSTANCE.getSessionStats().getText("Snakes");
    public static final MacroStatsTracker.NamedEntry heartsStat = INSTANCE.getSessionStats().getText("Hearts");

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

    public static final List<?> LIVING_METAL_SNAKE_STATS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Living Metal Snake Stats",
            null,
            (Function0<Object>) LivingMetalSnakeMacroFeature::shouldSnakeMacro,
            null,
            SnakeHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );

    public static final AreaRequirement livingCave = new AreaRequirement(
        "Living Cave",
        (Function0<Object>) INSTANCE::shouldSnakeMacroFast
    );

    public static final List<Object> ITEMS;
    public static MacroState macroState = MacroState.Start;
    public static SnakeMacroMode soloForNow = SnakeMacroMode.SOLO;
    public static LivingSnakeStrategy livingSnakeStrategy;
    public static boolean active;
    public static TimeMark lastMarkedAt;
    public static TimeMark activeLastMarkedAt;
    public static TimeMark currentLastMarkedAt;
    public static int selectedIndex = -1;
    public static final Regex IDENTIFIER_REGEX = new Regex("[A-Za-z0-9_]{1,16}");
    public static final List<String> ACTIVE_ITEMS;
    public static final Color HIGHLIGHT_COLOR = new Color(0x3E6BFF);
    public static final Color ACTIVE_HIGHLIGHT_COLOR = new Color(0x2EE6C6);
    public static final long TIMEOUT_DURATION = LivingSnakeSessionCoordinator.PARTNER_GRACE_DURATION;
    public static final long ACTIVE_TIMEOUT_DURATION = LivingSnakeSessionCoordinator.PARTNER_SOLO_BUSY_TIMEOUT;

    static {
        String[] modes = {"Solo", "Duo"};
        modeSettingDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Mode",
            "Solo calms and breaks every snake alone. Duo splits the work with another Nebula user: one breaks, one calms, and both get a heart per snake.",
            modes,
            null,
            null,
            48,
            null
        );
        String[] roles = {"Miner", "Sleeper"};
        roleSettingDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Role",
            "Miner breaks calmed snakes with a Rift pickaxe. Sleeper calms them with the Frozen Water Pungi.",
            roles,
            (Function0<Object>) LivingMetalSnakeMacroFeature::shouldSnakeMacroSafe,
            null,
            32,
            null
        );
        Collection<Object> baseSubscribers = INSTANCE.getBaseEventSubscribers();
        ITEMS = CollectionsKt.plus(baseSubscribers, List.of(SnakeDuoLinkClient.INSTANCE, SnakePartnerWarpManager.INSTANCE));
        ACTIVE_ITEMS = List.of("snake", "heart", "living metal", "pungi", "calm", "tail", "wrong");
    }

    public LivingMetalSnakeMacroFeature() {
        super("Living Metal Snake Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    public static final boolean shouldSnakeMacro() {
        return INSTANCE.getShowHud();
    }

    public static final boolean shouldSnakeMacroNow() {
        return !INSTANCE.isSnakeMacro();
    }

    public static final boolean shouldSnakeMacroSafe() {
        return !INSTANCE.isSnakeMacro();
    }

    public static final boolean shouldSnakeMacroDirect() {
        return !INSTANCE.isSnakeMacro();
    }

    public static final boolean shouldSnakeMacroActive() {
        return !INSTANCE.isSnakeMacro();
    }

    public static final boolean canText(String itemId, ItemStack stack) {
        return Objects.equals(SkyBlockItemUtils.resolveText(stack), itemId);
    }

    public static final Unit handleSnakeMacro(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit handlePartnerConfigBinding(PartnerConfigBinding binding, IntRef remaining, boolean movedOk) {
        if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE) || macroState != MacroState.Preparing) {
            return Unit.INSTANCE;
        }
        if (!movedOk) {
            if (binding.isActive()) {
                NebulaChatLogger.processTextSecondary(
                    INSTANCE.getMacroName(),
                    "Couldn't move the " + binding.getLabel() + " to the hotbar."
                );
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
                return Unit.INSTANCE;
            }
            active = false;
        }
        remaining.element -= 1;
        if (remaining.element == 0) {
            INSTANCE.transitionToState(MacroState.Working);
        }
        return Unit.INSTANCE;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleLivingMetalSnakeMacroSetting;
    }

    @Override
    public List<?> getFeatureSettings() {
        return LIVING_METAL_SNAKE_STATS;
    }

    @Override
    public List<Object> getEventSubscribers() {
        return ITEMS;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return this.getLivingCaveTravelHandler();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return livingCave;
    }

    public LivingCaveTravelHandler getLivingCaveTravelHandler() {
        return new LivingCaveTravelHandler();
    }

    public final boolean getStillness() {
        return (Boolean) stillnessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public final boolean getPartyWarp() {
        return (Boolean) partyWarpSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public final boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public final MacroStatsTracker.NamedEntry getHeartsStat() {
        return heartsStat;
    }

    public final MacroStatsTracker.NamedEntry getSnakesStat() {
        return snakesStat;
    }

    public final boolean isSnakeMacro() {
        return this.getModeSetting() == 1;
    }

    public final SnakeDuoRole getSnakeDuoRole() {
        return this.getRoleSetting() == 0 ? SnakeDuoRole.MINER : SnakeDuoRole.SLEEPER;
    }

    public final String getSolo() {
        if (!this.isSnakeMacro()) {
            return "Solo";
        }
        if (soloForNow == SnakeMacroMode.SOLO) {
            return "Solo for now (" + this.getSnakeDuoRole().getActiveLabel() + ")";
        }
        return "Duo, " + this.getSnakeDuoRole().getActiveLabel();
    }

    public final String getText() {
        return SnakeDuoLinkClient.INSTANCE.getLabel() + ": " + SnakeDuoLinkClient.INSTANCE.getText();
    }

    public final String getTextNow() {
        if (macroState != MacroState.Working) {
            return "Getting the items ready";
        }
        if (soloForNow == SnakeMacroMode.WAIT) {
            String partnerLabel = SnakeDuoLinkClient.INSTANCE.getLabel();
            return lastMarkedAt != null ? "Waiting for " + partnerLabel : "Waiting for " + partnerLabel + "'s snake";
        }
        if (livingSnakeStrategy != null) {
            String status = livingSnakeStrategy.getStatusText();
            if (status != null) {
                return status;
            }
        }
        return "Starting";
    }

    public final boolean shouldSnakeMacroFast() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            return false;
        }
        RiftZone currentZone = RiftModule.INSTANCE.getRiftZone();
        if (currentZone == RiftZone.LivingCave || (this.getStillness() && currentZone == RiftZone.LivingStillness)) {
            return true;
        }
        if (LivingCaveZoneCache.INSTANCE.isPlayerStandingInZone(LivingMetalZone.CAVE)) {
            return true;
        }
        return this.getStillness() && LivingCaveZoneCache.INSTANCE.isPlayerStandingInZone(LivingMetalZone.STILLNESS);
    }

    public final boolean shouldSnakeMacroCached() {
        return Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), this)
            && !this.isPaused()
            && !this.isTravelling()
            && macroState == MacroState.Working
            && this.shouldSnakeMacroFast();
    }

    public final void updateSnakeMacroSafe() {
        snakesStat.applyDistance(1.0);
    }

    public final void setNo(String toolName) {
        NebulaChatLogger.processTextSecondary(this.getMacroName(), "No " + toolName + " in the hotbar.");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }

    public final Player getPlayer() {
        UUID partnerUuid = SnakeDuoLinkClient.INSTANCE.getUuidSerializer();
        if (partnerUuid == null) {
            return null;
        }
        ClientLevel level = MinecraftAccessor.getLevel();
        return level != null ? level.getPlayerByUUID(partnerUuid) : null;
    }

    public final SnakeMessage getUiState() {
        return LivingSnakeSessionCoordinator.buildUiState(this, soloForNow, livingSnakeStrategy);
    }

    public final void enterPreparingState() {
        this.transitionToState(MacroState.Preparing);
    }

    @Override
    public boolean isBusy() {
        if (!this.isSnakeMacro()) {
            return true;
        }
        String partnerName = StringsKt.trim(this.getPartnerSetting()).toString();
        if (!IDENTIFIER_REGEX.matches(partnerName)) {
            NebulaChatLogger.processTextSecondary(
                this.getMacroName(),
                "Set your partner's Minecraft name in the " + this.getMacroName() + " settings."
            );
            return false;
        }
        if (StringsKt.equals(partnerName, MinecraftAccessor.getInstance().getUser().getName(), true)) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Your partner has to be another player.");
            return false;
        }
        return true;
    }

    @Override
    public boolean onEnable() {
        String pickaxeId = LivingSnakeTools.INSTANCE.getText();
        boolean hasPungi = LivingSnakeTools.INSTANCE.shouldSnakeTools();
        if (!LivingSnakeSessionCoordinator.validateEnableRequirements(this, pickaxeId, hasPungi)) {
            return false;
        }
        active = hasPungi && LivingSnakeTools.INSTANCE.hasText(pickaxeId);
        this.resetTransientState();
        SnakePartnerWarpManager.INSTANCE.updatePartnerWarp();
        if (this.isSnakeMacro()) {
            SnakeDuoLinkClient.INSTANCE.setText(StringsKt.trim(this.getPartnerSetting()).toString());
            if (!BackendConnectionManager.INSTANCE.isBackendConnected()) {
                NebulaChatLogger.processTextPrimary(
                    this.getMacroName(),
                    "Not connected to the Nebula backend, so your partner can't be reached."
                );
            }
        }
        return true;
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
        SnakeDuoLinkClient.INSTANCE.updateBye();
        SnakePartnerWarpManager.INSTANCE.updatePartnerWarp();
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public boolean onFailsafeResume() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void resetTransientState() {
        this.clearRuntimeState();
        AutonullCombatHandler.INSTANCE.resetAutonullCombat();
        this.transitionToState(MacroState.Start);
        soloForNow = this.isSnakeMacro() ? SnakeMacroMode.WAIT : SnakeMacroMode.SOLO;
        lastMarkedAt = null;
        activeLastMarkedAt = null;
        currentLastMarkedAt = null;
        selectedIndex = -1;
    }

    @Override
    public void clearRuntimeState() {
        AutonullCombatHandler.INSTANCE.updateAutonullCombat();
        LivingSnakeSessionCoordinator.stopStrategyAndInputs();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.shouldSnakeMacroFast()) {
            String message = this.getStillness()
                ? "Not in the Living Cave or the Living Stillness."
                : "Not in the Living Cave.";
            this.returnOrStop(message);
            return;
        }
        switch (macroState) {
            case Start -> this.prepareHotbarToolsForSession();
            case Preparing -> {
            }
            case Working -> LivingSnakeSessionCoordinator.tickWorkingSession(this, this.getPartnerTimeout().intValue());
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private void prepareHotbarToolsForSession() {
        List<PartnerConfigBinding> bindings = LivingSnakeSessionCoordinator.collectMissingHotbarBindings(this, active);
        List<Integer> freeSlots = LivingSnakeSessionCoordinator.findFreeHotbarSlots();
        boolean[] soloCapableBox = {active};
        LivingSnakeSessionCoordinator.dispatchHotbarPreparation(
            this,
            bindings,
            freeSlots,
            soloCapableBox,
            () -> this.transitionToState(MacroState.Working)
        );
        active = soloCapableBox[0];
    }

    private void transitionToState(MacroState nextState) {
        if (macroState != nextState) {
            NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + nextState);
        }
        macroState = nextState;
    }

    private void logOverlayComponent(String prefix, Component component) {
        String plain = StringsKt.trim(NebulaRuntime.parseTextSecondary(component.getString())).toString();
        if (!plain.isEmpty()) {
            NebulaChatLogger.logText(this.getMacroName(), prefix + ": " + plain);
        }
    }

    private int getModeSetting() {
        return ((Number) modeSettingDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    private int getRoleSetting() {
        return ((Number) roleSettingDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
    }

    private String getPartnerSetting() {
        return (String) partnerSettingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private Number getPartnerTimeout() {
        return (Number) partnerTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String plain = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        for (String keyword : ACTIVE_ITEMS) {
            if (StringsKt.contains(plain, keyword, true)) {
                NebulaChatLogger.logText(this.getMacroName(), "Chat: " + plain);
                break;
            }
        }
        if (Objects.equals(plain, "SNAKES! Start with the tail of the snake!") && livingSnakeStrategy != null) {
            livingSnakeStrategy.onBlockBroken();
        }
    }

    @Subscribe
    public final void onTitle(OverlayTitleEvent.Title title) {
        this.logOverlayComponent("Title", title.getText());
    }

    @Subscribe
    public final void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
        this.logOverlayComponent("Subtitle", subTitle.getText());
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        AutonullCombatHandler.INSTANCE.setPacket(post.getPacket());
    }

    @Subscribe
    public final void onAutoItemUseEvent(AutoItemUseEvent event) {
        if (event.getSource() != AutoItemUseEvent.Source.AUTO_TUBA || !this.shouldSnakeMacroCached()) {
            return;
        }
        boolean engaged = (livingSnakeStrategy != null && livingSnakeStrategy.isEngaged())
            || AutonullCombatHandler.INSTANCE.hasAutonullCombat();
        if (engaged) {
            event.cancel();
            NebulaChatLogger.logText(this.getMacroName(), "Put off " + event.getSource().getDisplayName());
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent event) {
        LivingSnakeSessionCoordinator.renderActiveSnake(event, HIGHLIGHT_COLOR, ACTIVE_HIGHLIGHT_COLOR);
    }

    public enum MacroState {
        Start,
        Preparing,
        Working;

        public static final EnumEntries<MacroState> ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public record PartnerConfigBinding(String label, boolean active, Function1<Object, Object> handlerCallback) {
        public String getLabel() {
            return this.label;
        }

        public boolean isActive() {
            return this.active;
        }

        public Function1<Object, Object> getHandlerCallback() {
            return this.handlerCallback;
        }
    }

    public static final class SnakeHudSingletons {
        public static final SnakeHudSingletons INSTANCE = new SnakeHudSingletons();

        @SuppressWarnings({"rawtypes", "unchecked"})
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            52298535,
            false,
            (Function2<Composer, Integer, Unit>) (composer, changed) -> SnakeHudSingletons.renderSnakeHud(composer, changed.intValue())
        );

        @SuppressWarnings("rawtypes")
        public final Function2 getComposableContent() {
            return composableContent;
        }

        public static final Unit renderSnakeHud(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                LivingSnakeHudOverlay.renderLivingSnake(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }

    public static final class LivingCaveTravelHandler implements MacroTravelTask {
        public final RiftReturnAction riftTravelHelper = new RiftReturnAction(
            RiftWarpDestination.THE_BABA_YAGA,
            "Living Cave",
            true,
            (Function0<Object>) INSTANCE::shouldSnakeMacroFast
        );

        public final LivingCaveFloorNavigator livingCaveHelper = new LivingCaveFloorNavigator(INSTANCE.getMacroName());
        public boolean active;

        @Override
        @SuppressWarnings("rawtypes")
        public void start(Function0 action, Function1 callback) {
            LivingSnakeSessionCoordinator.startLivingCaveTravel(this, action, callback);
        }

        @Override
        public void cancel() {
            this.active = false;
            this.livingCaveHelper.processTarget();
            this.riftTravelHelper.cancel();
        }

        public static final boolean canLivingCaveTravelHandler(LivingCaveTravelHandler handler) {
            return handler.active;
        }

        @SuppressWarnings("rawtypes")
        public static final Unit handleLivingCaveTravelHandler(
            LivingCaveTravelHandler handler,
            Function0 action,
            Function1 callback
        ) {
            return LivingSnakeSessionCoordinator.tickLivingCaveTravel(handler, action, callback);
        }
    }

    public static final class LivingSnakeHudOverlay {
        public static final long LAST_TIMESTAMP = LivingSnakeHudView.ACCENT_COLOR;

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final void renderLivingSnake(Composer composer, int changed) {
            LivingSnakeHudView.renderLivingSnake(composer, changed);
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderLivingSnake(
            LivingMetalSnakeMacroFeature feature,
            ColumnScope columnScope,
            Composer composer,
            int changed
        ) {
            return LivingSnakeHudView.renderLivingSnakeBody(feature, columnScope, composer, changed);
        }

        public static final Unit renderLivingSnake(int originalFlags, Composer composer, int changed) {
            LivingSnakeHudView.renderLivingSnake(composer, RecomposeScopeImplKt.updateChangedFlags(originalFlags | 1));
            return Unit.INSTANCE;
        }
    }

    public enum SnakeDuoRole {
        MINER("miner", "Miner"),
        SLEEPER("sleeper", "Sleeper");

        public final String label;
        public final String activeLabel;
        public static final EnumEntries<SnakeDuoRole> ENTRIES = EnumEntriesKt.enumEntries(values());

        SnakeDuoRole(String label, String activeLabel) {
            this.label = label;
            this.activeLabel = activeLabel;
        }

        public final String getLabel() {
            return this.label;
        }

        public final String getActiveLabel() {
            return this.activeLabel;
        }

        public final SnakeDuoRole getSnakeDuoRole() {
            return this == MINER ? SLEEPER : MINER;
        }
    }

    public enum SnakeMacroMode {
        DUO("duo"),
        SOLO("solo"),
        WAIT("wait");

        public final String label;
        public static final EnumEntries<SnakeMacroMode> ENTRIES = EnumEntriesKt.enumEntries(values());

        SnakeMacroMode(String label) {
            this.label = label;
        }

        public final String getLabel() {
            return this.label;
        }
    }
}
