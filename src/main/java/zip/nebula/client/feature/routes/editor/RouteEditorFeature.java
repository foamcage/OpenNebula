package zip.nebula.client.feature.routes.editor;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.scene.ComposeScene;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.InputEvents.KeyPressedEvent;
import zip.nebula.client.event.InputEvents.KeyStateEvent;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.routes.RouteRegistry;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.module.misc.RoutesModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.input.ComposeInputBridge;
import zip.nebula.client.ui.compose.runtime.ComposeOverlayWidget;
import zip.nebula.client.ui.hud.core.HudOverlayRenderer;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class RouteEditorFeature implements FeatureBase, SettingsOwner {
    public static final RouteEditorFeature INSTANCE = new RouteEditorFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(
            RouteEditorFeature.class,
            "panelKey",
            "getPanelKey()Lzip/nebula/client/config/setting/Keybind;",
            0
        ),
        new MutablePropertyReference1Impl(RouteEditorFeature.class, "showShortcuts", "getShowShortcuts()Z", 0)
    };
    public static final Color accentColor = new Color(255, 85, 85);
    public static final SettingCategory routeEditorCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        RoutesModule.INSTANCE.getConfigManager(), "Route Editor", null, 2, null
    );
    public static final KeybindSetting panelKeySetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(342),
        "Panel Key",
        "Hold it to use the editor's panel with the mouse, or tap it to keep the panel open.",
        (Function1) boolVal -> resolveEnabled((Boolean) boolVal),
        null, null, 48, null
    );
    public static final ToggleSetting showShortcutsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Show Shortcuts", null, (Function0) RouteEditorFeature::isStateAlternate, null, 20, null
    );
    public static final HudPanelEntry hudPanel = new HudPanelEntry(
        "Route Editor",
        (Function0) RouteEditorFeature::isStatePrimary,
        (Function0) RouteEditorFeature::hasStatePrimary,
        RouteEditorRootComposable.INSTANCE.getComposableLambda()
    );
    public static final List items = CollectionsKt.listOf(hudPanel);
    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);
    public static final MutableIntState counterState = SnapshotIntStateKt.mutableIntStateOf(-1);
    public static final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(Mode.Walk);
    public static final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(null);
    public static final MutableState alternateUiState = ComposeStateUtils.mutableStateOf(MapsKt.emptyMap());
    public static final MutableState fallbackUiState = ComposeStateUtils.mutableStateOf(false);
    public static boolean enabled;
    public static final MutableIntState primaryCounterState = SnapshotIntStateKt.mutableIntStateOf(0);
    public static Aim nestedState;
    public static final MutableState extendedUiState = ComposeStateUtils.mutableStateOf(null);
    public static String activeRouteName;
    public static Function1 transformCallback;
    public static final ArrayDeque pendingQueue = new ArrayDeque();
    public static final ArrayDeque primaryPendingQueue = new ArrayDeque();
    public static String statusOverlayText;
    public static long timestamp;
    public static long primaryTimestamp;
    public static RouteDraft builderSession;
    public static int count;
    public static final HashMap entryMap = new HashMap();
    public static boolean primaryEnabled;
    public static boolean secondaryEnabled;

    public final Mode getState() {
        return (Mode) primaryUiState.getValue();
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        RouteEditorTasks.onRender3DEvent(this, render3DEvent);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        RouteEditorTargetResolver.onTickStart(this);
    }

    @Subscribe
    public final void onKeyPressedEvent(KeyPressedEvent keyPressedEvent) {
        RouteEditorInputHandler.onKeyPressed(this, keyPressedEvent);
    }

    @Subscribe
    public final void onRender2DEvent(Render2DEvent render2DEvent) {
        RouteEditorTargetResolver.onRender2D(this, render2DEvent);
    }

    @Subscribe
    public final void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
        RouteEditorInputHandler.onStartAttack(this, startAttack);
    }

    @Subscribe
    public final void onKeyStateEvent(KeyStateEvent keyStateEvent) {
        RouteEditorInputHandler.onKeyState(this, keyStateEvent);
    }

    @Subscribe
    public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
        RouteEditorInputHandler.onStartUseItem(this, startUseItem);
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End end) {
        RouteEditorInputHandler.onTickEnd();
    }

    @Subscribe
    public final void onPickBlock(ClickInteractionEvent.PickBlock pickBlock) {
        RouteEditorInputHandler.onPickBlock(this, pickBlock);
    }

    @Subscribe
    public final void onContinueAttack(ClickInteractionEvent.ContinueAttack continueAttack) {
        RouteEditorInputHandler.onContinueAttack(this, continueAttack);
    }
    public final void processCount(int idx, RouteWaypoint routeWaypoint) {
        RouteEditorHistoryManager.insertWaypoint(this, idx, routeWaypoint);
    }
    public final void resetState() {
        RouteEditorInputHandler.openPanelScreenIfReady(this);
    }
    Boolean resolveActive(BlockPos pos, BlockPos pos2) {
        return RouteEditorTargetResolver.canReachEtherwarp(this, pos, pos2);
    }

    public final void applyTarget(Mode mode) {
        if (this.getItems().contains(mode)) {
            this.updateState(mode);
        }
    }
    public final void processCountAlt(int idx, BlockPos pos) {
        RouteEditorHistoryManager.removeAnchor(this, idx, pos);
    }
    public final void applyTargetAlt(SkyBlockProfileTracker.Stage stage) {
        RouteEditorHistoryManager.setIsland(this, stage);
    }
    Vec3 resolvePosition(BlockPos pos) {
        return RouteEditorTargetResolver.resolveStandEyePosition(pos);
    }
    void clickFactor(float pitch) {
        MinecraftAccessor.getPlayer().playSound((SoundEvent) SoundEvents.UI_BUTTON_CLICK.value(), 0.25F, pitch);
    }
    Keybind getPanelKey() {
        return (Keybind) panelKeySetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }
    Pair resolvePair() {
        return RouteEditorTasks.resolvePair(this);
    }
    public final void applyCount(int idx) {
        RouteEditorHistoryManager.moveWaypointUp(this, idx);
    }
    public final HudPanelEntry getHudPanel() {
        return hudPanel;
    }
    public final boolean isText(String str) {
        return RouteEditorHistoryManager.renameRoute(this, str);
    }
    public static void invokeWithDefaults(RouteEditorFeature feature, String str, long durationMs, int mask, Object marker) {
        feature.processText(str, (mask & 2) != 0 ? 1200L : durationMs);
    }
    public final void applyText(String str) {
        RouteEditorHistoryManager.setWarpCommand(this, str);
    }
    public final boolean isState() {
        return !Objects.equals(this.getBuilderSession(), this.resolveBuilderSession());
    }
    void updateBuilderSession(RouteDraft routeDraft) {
        uiState.setValue(routeDraft);
    }
    public final String getText() {
        return (String) secondaryUiState.getValue();
    }
    public static void invokeWithDefaults(RouteEditorFeature feature, int idx, int mask, Object marker) {
        feature.applyCountFallback((mask & 1) != 0 ? -1 : idx);
    }
    public final Color resolveAccentColor(Mode mode) {
        return RouteEditorTargetResolver.resolveModeAccentColor(mode);
    }
    public static boolean isStatePrimary() {
        return true;
    }
    void processCount(int idx) {
        counterState.setIntValue(idx);
    }
    void updateState(Mode mode) {
        primaryUiState.setValue(mode);
    }
    public final void processRedo() {
        this.processPendingQueue(primaryPendingQueue, pendingQueue, "Redo");
    }
    void updateText(String str) {
        secondaryUiState.setValue(str);
    }
    public final void applyEnabled(boolean forward) {
        RouteEditorInputHandler.cycleMode(this, forward);
    }
    public final boolean getShowShortcuts() {
        return (Boolean) showShortcutsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }
    boolean hasBlockPos(BlockPos pos) {
        return RouteEditorTasks.hasBlockPos(this, pos);
    }

    @JvmStatic
    public static boolean isCount(int keyCode, int action) {
        return RouteEditorInputHandler.handleEscapeKey(keyCode, action);
    }
    public final boolean isStateSecondary() {
        return (Boolean) fallbackUiState.getValue();
    }
    public final List resolveItems(RouteBuilderCommand.PrimaryMode primaryMode) {
        return RouteEditorTargetResolver.resolveAvailableModes(primaryMode);
    }
    public final void setShowShortcuts(boolean show) {
        showShortcutsSetting.setValueDelegate(this, DELEGATED_PROPERTIES[1], show);
    }

    public final void applyCountPrimary(int idx) {
        Mode mode = (Mode) CollectionsKt.getOrNull(this.getItems(), idx);
        if (mode != null) {
            this.updateState(mode);
        }
    }
    void processBlockPos(BlockPos pos) {
        RouteEditorTasks.processBlockPos(this, pos);
    }
    public final void processUndo() {
        this.processPendingQueue(pendingQueue, primaryPendingQueue, "Undo");
    }
    public final Map getLookupMap() {
        return (Map) alternateUiState.getValue();
    }

    public final void applyCountSecondary(int idx) {
        RouteDraft session = this.getBuilderSession();
        if (session != null) {
            this.processCount(RangesKt.coerceIn(idx, -1, CollectionsKt.getLastIndex(session.getWaypoints())));
        }
    }
    public final void applyCountAlternate(int idx) {
        RouteEditorHistoryManager.moveWaypointDown(this, idx);
    }
    void processBuilderSession(RouteDraft routeDraft, String label, int idx) {
        RouteEditorHistoryManager.pushDraftChange(this, routeDraft, label, idx);
    }
    public final void processCountPrimary(int idx, BlockPos pos) {
        RouteEditorHistoryManager.addAnchor(this, idx, pos);
    }

    void processText(String str, long durationMs) {
        statusOverlayText = str;
        timestamp = System.currentTimeMillis() + durationMs;
    }
    public final boolean isCount(int keyCode) {
        return RouteEditorInputHandler.handleShortcutKey(this, keyCode);
    }
    public final void applyCountFallback(int idx) {
        RouteEditorHistoryManager.togglePreviewRun(this, idx);
    }
    void processTarget() {
        RouteEditorHistoryManager.removeSelectedWaypoint(this);
    }

    public final List getItems() {
        RouteDraft session = this.getBuilderSession();
        return this.resolveItems(session != null ? session.getType() : null);
    }
    public static void invokeWithDefaults(RouteEditorFeature feature, RouteDraft draft, String label, int idx, int mask, Object marker) {
        feature.processBuilderSession(draft, label, (mask & 4) != 0 ? feature.getCount() : idx);
    }
    public static boolean isStateAlternate() {
        return true;
    }

    void processTargetPrimary() {
        Step step = (Step) pendingQueue.lastOrNull();
        this.updateText(step != null ? step.getLabel() : null);
    }
    Integer resolveIndex(BlockPos pos) {
        return RouteEditorTargetResolver.findTreeCenterIndex(this, pos);
    }
    void updateBuilderSessionPrimary(RouteDraft routeDraft) {
        extendedUiState.setValue(routeDraft);
    }
    void updateLookupMap(Map map) {
        alternateUiState.setValue(map);
    }
    boolean hasState() {
        return RouteExecutor.INSTANCE.isRunning() || MacroLifecycleManager.INSTANCE.getActiveMacro() != null;
    }
    public final void logRouteEditor(RouteBuilderCommand.PrimaryMode primaryMode, String name) {
        RouteEditorHistoryManager.createNewRoute(this, primaryMode, name);
    }
    Aim resolveTarget() {
        return RouteEditorTargetResolver.resolveAimTarget(this);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return routeEditorCategory;
    }
    public final boolean isType(Type type, int keyCode) {
        return this.getPanelKey().getKey().getType() == type && this.getPanelKey().getKey().getValue() == keyCode;
    }

    @Override
    public List getFeatureSettings() {
        return items;
    }
    public final void processTargetSecondary() {
        RouteEditorHistoryManager.clearWaypoints(this);
    }
    RouteDraft resolveBuilderSession() {
        return (RouteDraft) extendedUiState.getValue();
    }
    void processPendingQueue(ArrayDeque sourceQueue, ArrayDeque targetQueue, String actionName) {
        RouteEditorHistoryManager.applyQueueStep(this, sourceQueue, targetQueue, actionName);
    }
    public final void processCountSecondary(int idx, BlockPos pos) {
        RouteEditorHistoryManager.setTreeCenter(this, idx, pos);
    }
    public final void applyCountExtended(int idx) {
        RouteEditorHistoryManager.removeWaypointAt(this, idx);
    }
    public final boolean isStateFallback() {
        return RouteEditorInputHandler.isPanelKeyHeld(this);
    }
    public static boolean hasStatePrimary() {
        return INSTANCE.getBuilderSession() != null;
    }
    public final void processBuilderSession(RouteDraft routeDraft, Function1 callback) {
        RouteEditorHistoryManager.openSession(this, routeDraft, null, callback);
    }
    public final RouteWaypoint resolveWaypointNode(RouteBuilderCommand.Mode mode, BlockPos pos) {
        return RouteEditorTargetResolver.createDefaultWaypoint(mode, pos);
    }

    public final BlockPos getBlockPos() {
        Aim aim = this.resolveTarget();
        return aim != null ? aim.getPos() : null;
    }
    Integer resolveIndexPrimary(BlockPos pos) {
        return RouteEditorTargetResolver.findWaypointIndexAtPos(this, pos);
    }
    public final void openTarget() {
        RouteEditorHistoryManager.closeSession(this);
    }
    public final void applyEnabledPrimary(boolean open) {
        fallbackUiState.setValue(open);
    }
    public final void logRouteEditor(NamedSettingOption option) {
        RouteEditorHistoryManager.editExistingRoute(this, option);
    }
    public final void processTargetAlternate() {
        RouteEditorTasks.processTargetAlternate(this);
    }
    public final void applyWaypointNode(RouteWaypoint routeWaypoint) {
        this.processCount(this.getCount() + 1, routeWaypoint);
    }
    public final int getCount() {
        return counterState.getIntValue();
    }
    public final String getTextPrimary() {
        return this.getPanelKey().getText();
    }
    void processCountPrimary(int idx) {
        primaryCounterState.setIntValue(idx);
    }
    public final void applyTimestamp(long packedOffset) {
        RouteEditorInputHandler.updateHudPanelPosition(packedOffset);
    }
    boolean isInt(int... keyCodes) {
        return RouteEditorInputHandler.isAnyKeyDown(keyCodes);
    }
    public final void setEnabled(boolean flag) {
        enabled = flag;
    }
    public final void processCountPrimaryAlt(int idx, RouteWaypoint routeWaypoint) {
        RouteEditorHistoryManager.replaceWaypoint(this, idx, routeWaypoint);
    }
    public final boolean hasStateSecondary() {
        return transformCallback != null;
    }
    public final void applyTargetExtra(RouteBuilderCommand.PrimaryMode primaryMode) {
        RouteEditorHistoryManager.setRouteType(this, primaryMode);
    }
    Integer resolveIndexSecondary(BlockPos pos) {
        return RouteEditorTargetResolver.findAnchorWaypointIndex(this, pos);
    }
    public final boolean isEnabled() {
        return enabled;
    }
    Map resolveLookupMap(RouteDraft routeDraft) {
        return RouteEditorTasks.resolveLookupMap(this, routeDraft);
    }

    public final void processTargetFallback() {
        enabled = false;
        this.processCountPrimary(this.getCountPrimary() + 1);
    }
    public final RouteDraft getBuilderSession() {
        return (RouteDraft) uiState.getValue();
    }
    public final void applyCountInternal(int idx) {
        RouteEditorHistoryManager.clearAnchors(this, idx);
    }
    public final int getCountPrimary() {
        return primaryCounterState.getIntValue();
    }

    public static Unit resolveEnabled(boolean pressed) {
        if (pressed) {
            INSTANCE.resetState();
        }
        return Unit.INSTANCE;
    }

    boolean isTextPrimary(String name) {
        NamedSettingOption existing = RouteRegistry.INSTANCE.getText(name);
        return existing != null && !Objects.equals(existing.getDisplayName(), activeRouteName);
    }
    public final boolean isDistance(double mouseX, double mouseY) {
        return RouteEditorInputHandler.isCursorInsideHudPanel(mouseX, mouseY);
    }

    public record Aim(BlockPos pos, Boolean canLand) {
        public BlockPos getPos() {
            return this.pos;
        }
    }

    public static final class StateData {
        public static final int[] COUNT_ARRAY = createInputTypeMapping();
        public static final int[] PRIMARY_COUNT_ARRAY = createModeMapping();
        public static final int[] SECONDARY_COUNT_ARRAY = createBuilderModeMapping();

        private static int[] createInputTypeMapping() {
            int[] mapping = new int[Type.values().length];
            mapping[Type.KEYSYM.ordinal()] = 1;
            mapping[Type.MOUSE.ordinal()] = 2;
            return mapping;
        }

        private static int[] createModeMapping() {
            int[] mapping = new int[Mode.values().length];
            mapping[Mode.Anchor.ordinal()] = 1;
            mapping[Mode.TreeCenter.ordinal()] = 2;
            return mapping;
        }

        private static int[] createBuilderModeMapping() {
            int[] mapping = new int[RouteBuilderCommand.Mode.values().length];
            mapping[RouteBuilderCommand.Mode.Walk.ordinal()] = 1;
            mapping[RouteBuilderCommand.Mode.Aotv.ordinal()] = 2;
            mapping[RouteBuilderCommand.Mode.Etherwarp.ordinal()] = 3;
            mapping[RouteBuilderCommand.Mode.WaitTime.ordinal()] = 4;
            mapping[RouteBuilderCommand.Mode.WaitForPosition.ordinal()] = 5;
            mapping[RouteBuilderCommand.Mode.ItemPlace.ordinal()] = 6;
            return mapping;
        }
    }

    public enum Mode {
        Walk("Walk", RouteBuilderCommand.Mode.Walk),
        Aotv("AOTV", RouteBuilderCommand.Mode.Aotv),
        Etherwarp("Etherwarp", RouteBuilderCommand.Mode.Etherwarp),
        ItemPlace("Item", RouteBuilderCommand.Mode.ItemPlace),
        WaitTime("Wait", RouteBuilderCommand.Mode.WaitTime),
        WaitForPosition("Wait Pos", RouteBuilderCommand.Mode.WaitForPosition),
        Anchor("Anchor", null),
        TreeCenter("Tree", null);

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        public final String text;
        public final RouteBuilderCommand.Mode nestedState;

        Mode(String text, RouteBuilderCommand.Mode nestedState) {
            this.text = text;
            this.nestedState = nestedState;
        }

        public static EnumEntries getEntries() {
            return ENTRIES;
        }

        public final String getText() {
            return this.text;
        }

        public final RouteBuilderCommand.Mode getNestedState() {
            return this.nestedState;
        }
    }

    public record Step(RouteDraft draft, int selected, String label) {
        public RouteDraft getDraft() {
            return this.draft;
        }

        public int getSelected() {
            return this.selected;
        }

        public String getLabel() {
            return this.label;
        }
    }

    public static final class RouteEditorRootComposable {
        public static final RouteEditorRootComposable INSTANCE = new RouteEditorRootComposable();
        public static Function2 composableLambda = ComposableLambdaKt.composableLambdaInstance(
            -1547955963,
            false,
            (Function2) (composer, number) -> renderContent((Composer) composer, ((Number) number).intValue())
        );

        public final Function2 getComposableLambda() {
            return composableLambda;
        }

        public static Unit renderContent(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                RouteEditorOverlayUi.renderSection(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }

    public static final class RouteEditorScreen extends Screen {
        public final long timestamp = System.currentTimeMillis();
        public boolean enabled = INSTANCE.isStateFallback();
        public final ComposeOverlayWidget composeWidget = new ComposeOverlayWidget(
            this.title,
            (Function0) RouteEditorScreen::resolveComposeScene,
            (Function2) (mouseX, mouseY) -> INSTANCE.isDistance(
                KotlinReflectBridge.unboxDouble(mouseX),
                KotlinReflectBridge.unboxDouble(mouseY)
            )
        );
        public final ComposeInputBridge editorState = new ComposeInputBridge(
            (Function0) RouteEditorScreen::resolveComposeScenePrimary
        );

        public RouteEditorScreen() {
            super(Component.literal("Route Editor"));
        }

        @Override
        public void init() {
            this.addRenderableWidget(this.composeWidget);
        }

        @Override
        public void added() {
            super.added();
            INSTANCE.applyEnabledPrimary(true);
        }

        @Override
        public void removed() {
            this.composeWidget.closeComposeScene();
            INSTANCE.processTargetFallback();
            INSTANCE.applyEnabledPrimary(false);
            super.removed();
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean doubleClick) {
            if (INSTANCE.isType(Type.MOUSE, mouseButtonEvent.button())) {
                return RouteEditorInputHandler.closeScreenIfNotHeld(this);
            }
            if (super.mouseClicked(mouseButtonEvent, doubleClick)) {
                return true;
            }
            INSTANCE.processTargetFallback();
            return true;
        }

        @Override
        public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
            if (INSTANCE.isType(Type.MOUSE, mouseButtonEvent.button()) && this.enabled) {
                return RouteEditorInputHandler.releaseScreenHoldClose(this);
            }
            return super.mouseReleased(mouseButtonEvent);
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
            if (super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
                return true;
            }
            INSTANCE.applyEnabled(scrollY < 0.0);
            return true;
        }

        @Override
        public boolean keyPressed(KeyEvent keyEvent) {
            Boolean handled = RouteEditorInputHandler.handleScreenKeyPressed(this, keyEvent);
            return handled != null ? handled : super.keyPressed(keyEvent);
        }

        @Override
        public boolean keyReleased(KeyEvent keyEvent) {
            return RouteEditorInputHandler.handleScreenKeyReleased(this, keyEvent);
        }

        @Override
        public boolean charTyped(CharacterEvent characterEvent) {
            if (INSTANCE.isEnabled()) {
                this.editorState.onCharTyped(characterEvent);
            }
            return true;
        }

        public static ComposeScene resolveComposeScene() {
            return HudOverlayRenderer.INSTANCE.getOrCreateScene();
        }

        public static ComposeScene resolveComposeScenePrimary() {
            return HudOverlayRenderer.INSTANCE.getOrCreateScene();
        }
    }
}
