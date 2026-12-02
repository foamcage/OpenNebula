package zip.nebula.client.feature.visuals.hud;

import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.FloatState;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.LongState;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.PrimitiveSnapshotStateKt;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotLongStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.scene.ComposeScene;
import androidx.compose.ui.util.MathHelpersKt;
import com.mojang.blaze3d.platform.Window;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.chat.GuiMessage.Line;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.lwjgl.glfw.GLFW;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.visuals.hud.scoreboard.CustomChatMessageHelper;
import zip.nebula.client.mixins.hud.MixinChatComponent;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.bridge.ComposeSceneCache;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.font.FontRenderStyle;
import zip.nebula.client.ui.hud.overlay.CustomChatOverlayUi;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class CustomChatFeature implements FeatureBase {
    public static final CustomChatFeature INSTANCE = new CustomChatFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(CustomChatFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(CustomChatFeature.class, "font", "getFont()I", 0),
        new PropertyReference1Impl(CustomChatFeature.class, "blur", "getBlur()Z", 0),
        new PropertyReference1Impl(CustomChatFeature.class, "backgroundOpacity", "getBackgroundOpacity()Ljava/lang/Number;", 0),
        new MutablePropertyReference1Impl(CustomChatFeature.class, "filterIndex", "getFilterIndex()I", 0)
    };
    public static final SettingCategory customChatCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        VisualsModule.INSTANCE.getConfigManager(), "Custom Chat", null, 2, null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Custom Chat", "Nebula's chat: a frosted panel, smooth scrolling and Nebula's font.", null, null, 24, null
    );
    public static final DropdownSetting fontDelegate = FeatureBase.selectorSettingWithDefaults(
        INSTANCE, 1, "Font", "Nebula's font, or Minecraft's as vanilla draws it.",
        new String[]{"Nebula", "Minecraft"}, (Function0) CustomChatFeature::isInactiveFallback, null, 32, null
    );
    public static final ToggleSetting blurSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Background Blur", "Blurs what's behind the chat.", (Function0) CustomChatFeature::isInactive, null, 16, null
    );
    public static final SliderSetting backgroundOpacitySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 60, "Background Opacity", "How opaque the chat's background is.", 0, 100, 0, null,
        (Function0) CustomChatFeature::isInactivePrimary, null, 352, null
    );
    public static final DropdownSetting filterIndexDelegate = FeatureBase.selectorSettingWithDefaults(
        INSTANCE, 0, "Filter",
        "Which messages the chat shows: all of them, or one of Hypixel's channels. The button above the open chat picks it too.",
        CustomChatMessageHelper.collectChannelLabels(), (Function0) CustomChatFeature::isInactiveSecondary, null, 32, null
    );

    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(
        new ChatLook(FontRenderStyle.Nebula, true, 0.55F, 1.0F, 9, 1, 1.0F)
    );
    public static final MutableState uiStatePrimary = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
    public static final MutableState uiStateSecondary = ComposeStateUtils.mutableStateOf(ChatChannelTab.All);
    public static final MutableIntState countState = SnapshotIntStateKt.mutableIntStateOf(0);
    public static final MutableState uiStateFallback = ComposeStateUtils.mutableStateOf(false);
    public static final MutableState uiStateExtra = ComposeStateUtils.mutableStateOf(false);
    public static final MutableFloatState progressState = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
    public static final MutableFloatState progressStatePrimary = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
    public static final MutableFloatState progressStateSecondary = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
    public static final MutableFloatState progressStateFallback = PrimitiveSnapshotStateKt.mutableFloatStateOf(1.0F);
    public static final MutableFloatState progressStateExtra = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
    public static final MutableFloatState progressStateAux = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
    public static final MutableFloatState progressStateNext = PrimitiveSnapshotStateKt.mutableFloatStateOf(2.0F);
    public static final MutableFloatState progressStateAlt = PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F);
    public static final MutableState uiStateAux = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
    public static final MutableLongState mutableLongState = SnapshotLongStateKt.mutableLongStateOf(0L);
    public static final MutableState uiStateNext = ComposeStateUtils.mutableStateOf(false);
    public static final MutableState uiStateAlt = ComposeStateUtils.mutableStateOf(false);
    public static final MutableState uiStateActive = ComposeStateUtils.mutableStateOf(false);
    public static final MutableFloatState progressStateActive = PrimitiveSnapshotStateKt.mutableFloatStateOf(1.0F);
    public static float ratio;
    public static final LazyListState lazyListState = KotlinReflectBridge.newSynthetic(
        LazyListState.class, "(IIILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, 0, 3, null
    );
    public static LayoutCoordinates layoutCoords;
    public static LayoutCoordinates layoutCoordsPrimary;
    public static final MutableState uiStateCached = ComposeStateUtils.mutableStateOf(Rect.Companion.getZero());
    public static float ratioPrimary = 1.0F;
    public static boolean ENABLED;
    public static List items = CollectionsKt.emptyList();
    public static Line line;
    public static int count = -1;
    public static FontRenderStyle nebulaEnum;
    public static int countPrimary;
    public static float ratioSecondary;
    public static float RATIO;
    public static long timestamp;
    public static float ratioFallback;
    public static float ratioExtra;
    public static float ratioAux;
    public static Float factor;
    public static final Lazy lazyValue = LazyKt.lazy((Function0) CustomChatFeature::getChatMessageEntryPrimary);
    public static ChatMessageEntry chatMessageEntry;
    public static long timestampPrimary;
    public static final Function2 function = CustomChatFeature.CustomChatComposables.INSTANCE.getFunctionPrimary();

    @Override
    public SettingCategory getSettingCategory() {
        return customChatCategory;
    }

    private boolean getEnabled() { return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]); }
    private int getFont() { return ((Number) fontDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue(); }
    private boolean getBlur() { return (Boolean) blurSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]); }
    private Number getBackgroundOpacity() { return (Number) backgroundOpacitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]); }
    private int getFilterIndex() { return ((Number) filterIndexDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue(); }
    private void setFilterIndex(int idx) { filterIndexDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[4], Integer.valueOf(idx)); }

    public static final boolean isInactive() { return !INSTANCE.getEnabled(); }
    public static final boolean isInactivePrimary() { return !INSTANCE.getEnabled(); }
    public static final boolean isInactiveSecondary() { return !INSTANCE.getEnabled(); }
    public static final boolean isInactiveFallback() { return !INSTANCE.getEnabled(); }

    public final ChatLook getUiState() { return (ChatLook) ((State) uiState).getValue(); }
    private void setUiState(ChatLook val) { uiState.setValue(val); }
    public final List getUiStatePrimary() { return (List) ((State) uiStatePrimary).getValue(); }
    private void setUiStatePrimary(List val) { uiStatePrimary.setValue(val); }
    public final ChatChannelTab getUiStateSecondary() { return (ChatChannelTab) ((State) uiStateSecondary).getValue(); }
    private void setUiStateSecondary(ChatChannelTab val) { uiStateSecondary.setValue(val); }
    public final int getCountState() { return ((IntState) countState).getIntValue(); }
    private void setCountState(int val) { countState.setIntValue(val); }
    public final boolean isUiStateFallback() { return (Boolean) ((State) uiStateFallback).getValue(); }
    private void setUiStateFallback(boolean val) { uiStateFallback.setValue(Boolean.valueOf(val)); }
    public final boolean isUiStateExtra() { return (Boolean) ((State) uiStateExtra).getValue(); }
    private void setUiStateExtra(boolean val) { uiStateExtra.setValue(Boolean.valueOf(val)); }
    public final float getProgressState() { return ((FloatState) progressState).getFloatValue(); }
    private void setProgressState(float val) { progressState.setFloatValue(val); }
    public final float getProgressStatePrimary() { return ((FloatState) progressStatePrimary).getFloatValue(); }
    private void setProgressStatePrimary(float val) { progressStatePrimary.setFloatValue(val); }
    public final float getProgressStateSecondary() { return ((FloatState) progressStateSecondary).getFloatValue(); }
    private void setProgressStateSecondary(float val) { progressStateSecondary.setFloatValue(val); }
    public final float getProgressStateFallback() { return ((FloatState) progressStateFallback).getFloatValue(); }
    private void setProgressStateFallback(float val) { progressStateFallback.setFloatValue(val); }
    public final float getProgressStateExtra() { return ((FloatState) progressStateExtra).getFloatValue(); }
    private void setProgressStateExtra(float val) { progressStateExtra.setFloatValue(val); }
    public final float getProgressStateAux() { return ((FloatState) progressStateAux).getFloatValue(); }
    private void setProgressStateAux(float val) { progressStateAux.setFloatValue(val); }
    public final float getProgressStateNext() { return ((FloatState) progressStateNext).getFloatValue(); }
    private void setProgressStateNext(float val) { progressStateNext.setFloatValue(val); }
    public final float getProgressStateAlt() { return ((FloatState) progressStateAlt).getFloatValue(); }
    private void setProgressStateAlt(float val) { progressStateAlt.setFloatValue(val); }
    public final List getUiStateAux() { return (List) ((State) uiStateAux).getValue(); }
    private void setUiStateAux(List val) { uiStateAux.setValue(val); }
    public final long getMutableLongState() { return ((LongState) mutableLongState).getLongValue(); }
    private void applyTimestamp(long val) { mutableLongState.setLongValue(val); }
    public final boolean isUiStateNext() { return (Boolean) ((State) uiStateNext).getValue(); }
    private void setUiStateNext(boolean val) { uiStateNext.setValue(Boolean.valueOf(val)); }
    public final boolean isUiStateAlt() { return (Boolean) ((State) uiStateAlt).getValue(); }
    private void setUiStateAlt(boolean val) { uiStateAlt.setValue(Boolean.valueOf(val)); }
    public final boolean isUiStateActive() { return (Boolean) ((State) uiStateActive).getValue(); }
    private void setUiStateActive(boolean val) { uiStateActive.setValue(Boolean.valueOf(val)); }
    public final float getProgressStateActive() { return ((FloatState) progressStateActive).getFloatValue(); }
    private void setProgressStateActive(float val) { progressStateActive.setFloatValue(val); }
    public final Rect getUiStateCached() { return (Rect) ((State) uiStateCached).getValue(); }
    public final void setUiStateCached(Rect val) { uiStateCached.setValue(val); }
    public final float getRatio() { return ratio; }
    public final LazyListState getLazyListState() { return lazyListState; }
    public final void setLayoutCoords(LayoutCoordinates coords) { layoutCoords = coords; }
    public final void setLayoutCoordsPrimary(LayoutCoordinates coords) { layoutCoordsPrimary = coords; }

    public final ComposeScene getComposeScene() {
        return ComposeSceneCache.INSTANCE.getOrCreateScene(INSTANCE, true, function);
    }

    public static final ChatMessageEntry getChatMessageEntryPrimary() {
        return CustomChatMessageHelper.createSystemMessageEntry(MixinChatComponent.nebulaClient$getRestrictedChatMessage());
    }

    @JvmStatic
    public static final boolean isReady() {
        return INSTANCE.getEnabled() && !INSTANCE.hasRequiredRole();
    }

    @JvmStatic
    public static final boolean matchesCount(int scrollLines) {
        if (!isReady()) {
            return false;
        }
        RATIO += (float) (scrollLines * INSTANCE.getUiState().getLineHeight()) * ratioPrimary;
        return true;
    }

    @JvmStatic
    public static final void updateState() {
        RATIO = 0.0F;
        INSTANCE.setUiStateNext(false);
        ComposeUiReflectBridge.LazyListState_requestScrollToItem$default(lazyListState, 0, 0, 2, null);
    }

    @JvmStatic
    public static final boolean matchesEditBox(EditBox editBox) {
        if (!isReady()) {
            return false;
        }
        return CustomChatMessageHelper.layoutChatEditBox(editBox, INSTANCE.getUiStateCached(), ratioExtra, ratioAux);
    }

    @JvmStatic
    public static final Style resolveStyleForDistance(double mouseX, double mouseY) {
        Style hit = INSTANCE.resolveStyleAt(mouseX, mouseY);
        if (hit != null && (hit.getClickEvent() != null || hit.getInsertion() != null)) {
            return hit;
        }
        return null;
    }

    @JvmStatic
    @SuppressWarnings("unchecked")
    public static final boolean matchesChatComponent(
        ChatComponent chatComponent, GuiGraphicsExtractor graphics, int tickCount, ChatComponent.DisplayMode displayMode
    ) {
        if (!isReady()) {
            ENABLED = false;
            ratioFallback = 0.0F;
            return false;
        }
        float dtSeconds = INSTANCE.nextFrameDeltaSeconds();
        float openEased = INSTANCE.stepOpenTransition(displayMode.foreground, dtSeconds);
        boolean chatExpanded = INSTANCE.isUiStateFallback() || ratioFallback > 0.0F;

        ChatChannelTab selectedTab = (ChatChannelTab) ChatChannelTab.getEntries().get(INSTANCE.getFilterIndex());
        INSTANCE.syncMessagesFromHud(chatComponent, selectedTab);
        if (INSTANCE.getProgressStateActive() < 1.0F) {
            INSTANCE.setProgressStateActive(Math.min(1.0F, INSTANCE.getProgressStateActive() + dtSeconds * 1000.0F / 160.0F));
        }

        float partialTicks = (float) tickCount + MinecraftAccessor.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
        List<ChatMessageEntry> visibleList = INSTANCE.getUiStatePrimary();
        int activeCount = CustomChatMessageHelper.findFirstExpiredIndex(visibleList, partialTicks);
        List<ChatMessageEntry> promptEntries = INSTANCE.resolvePromptItems(displayMode);

        Options options = MinecraftAccessor.getInstance().options;
        float chatScale = (float) ((Number) options.chatScale().get()).doubleValue();
        float panelWidth = CustomChatMessageHelper.computeChatPanelWidth(chatScale, graphics.guiWidth());
        float panelBottomY = computePanelBottomY(graphics, chatScale, panelWidth, openEased);
        if (!chatExpanded && activeCount == 0 && promptEntries.isEmpty()) {
            ENABLED = false;
            return true;
        }

        INSTANCE.updateRenderSnapshot(
            options, chatScale, panelWidth, openEased, chatExpanded, visibleList, activeCount, promptEntries, partialTicks, dtSeconds
        );
        INSTANCE.renderAndHandleOverlayInput(graphics, chatScale, panelWidth, panelBottomY);
        return true;
    }

    private float stepOpenTransition(boolean foreground, float dtSeconds) {
        boolean wasForeground = this.isUiStateFallback();
        this.setUiStateFallback(foreground);
        if (!foreground) {
            factor = null;
        }
        if (wasForeground && !foreground) {
            this.setUiStateActive(false);
            ChatFilterTab.INSTANCE.closeComposeScene();
        }
        ratioFallback = foreground
            ? Math.min(1.0F, ratioFallback + dtSeconds * 1000.0F / 150.0F)
            : Math.max(0.0F, ratioFallback - dtSeconds * 1000.0F / 120.0F);
        return EasingKt.getFastOutSlowInEasing().transform(ratioFallback);
    }

    private static float computePanelBottomY(
        GuiGraphicsExtractor graphics, float chatScale, float panelWidth, float openEased
    ) {
        float fullBottom = (float) (graphics.guiHeight() - 2);
        float marginScaled = 2.0F * chatScale;
        boolean clearsHotbar = 2.0F + panelWidth * chatScale + 2.0F <= (float) (graphics.guiWidth() / 2 - 119);
        float closedBottom = clearsHotbar ? fullBottom - 12.0F - 2.0F * marginScaled : (float) (graphics.guiHeight() - 40);
        float panelBottom = MathHelpersKt.lerp(closedBottom, fullBottom, openEased);
        ratioExtra = panelBottom - marginScaled * openEased;
        ratioAux = openEased;
        return panelBottom;
    }

    @SuppressWarnings("unchecked")
    private void updateRenderSnapshot(
        Options options, float chatScale, float panelWidth, float openEased, boolean chatExpanded,
        List<ChatMessageEntry> visibleList, int activeCount, List<ChatMessageEntry> promptEntries,
        float partialTicks, float dtSeconds
    ) {
        ChatLook chatLook = CustomChatMessageHelper.createChatLook(
            this.getFont(), this.getBlur(), this.getBackgroundOpacity().floatValue(), chatScale
        );
        ratioPrimary = (float) MinecraftAccessor.getInstance().getWindow().getGuiScale() * chatScale;
        resetMeasuredHeightsIfChanged(chatLook, panelWidth * ratioPrimary);

        float unfocusedMaxH = (float) ChatComponent.getHeight(((Number) options.chatHeightUnfocused().get()).doubleValue()) / chatScale + 4.0F;
        float focusedMaxH = (float) ChatComponent.getHeight(((Number) options.chatHeightFocused().get()).doubleValue()) / chatScale + 4.0F;
        float bgFade = !promptEntries.isEmpty()
            ? 1.0F
            : CustomChatMessageHelper.computeMaxMessageOpacity(visibleList, activeCount, partialTicks);

        this.setUiState(chatLook);
        this.setUiStateExtra(chatExpanded);
        this.setProgressState(openEased);
        this.setCountState(chatExpanded ? visibleList.size() : activeCount);
        this.setUiStateAux(promptEntries);
        this.setProgressStateSecondary(partialTicks);
        this.applyTimestamp(System.currentTimeMillis());
        this.setProgressStateFallback(MathHelpersKt.lerp(bgFade, 1.0F, openEased));
        this.setProgressStateExtra(panelWidth);
        this.setProgressStateAux(chatExpanded ? focusedMaxH : unfocusedMaxH);
        this.setProgressStateNext(chatExpanded ? 2.0F : 2.0F * bgFade);
        this.setProgressStatePrimary(CustomChatMessageHelper.computeUnfocusedContentHeight(
            visibleList, activeCount, partialTicks, bgFade, ratioPrimary, unfocusedMaxH * ratioPrimary
        ));
        this.setProgressStateAlt(12.0F / chatScale);
        this.applySmoothScroll(dtSeconds);
        if (lazyListState.getFirstVisibleItemIndex() == 0 && lazyListState.getFirstVisibleItemScrollOffset() == 0) {
            this.setUiStateNext(false);
        }
    }

    @SuppressWarnings("unchecked")
    private static void resetMeasuredHeightsIfChanged(ChatLook chatLook, float scaledPixelWidth) {
        if (chatLook.getFont() != nebulaEnum || chatLook.getLineHeight() != countPrimary || scaledPixelWidth != ratioSecondary) {
            nebulaEnum = chatLook.getFont();
            countPrimary = chatLook.getLineHeight();
            ratioSecondary = scaledPixelWidth;
            for (ChatMessageEntry entry : (Iterable<ChatMessageEntry>) items) {
                entry.setCountPrimary(0);
            }
        }
    }

    private void renderAndHandleOverlayInput(
        GuiGraphicsExtractor graphics, float chatScale, float panelWidth, float panelBottomY
    ) {
        Window window = MinecraftAccessor.getInstance().getWindow();
        double mouseX = MinecraftAccessor.getInstance().mouseHandler.getScaledXPos(window);
        double mouseY = MinecraftAccessor.getInstance().mouseHandler.getScaledYPos(window);
        if (factor != null) {
            if (GLFW.glfwGetMouseButton(window.handle(), 0) == 1) {
                this.applyDistance(mouseY);
            } else {
                this.updateStatePrimary();
            }
        }
        this.setUiStateAlt(this.isUiStateFallback() && (factor != null || this.canHandleDistance(mouseX, mouseY)));
        Snapshot.Companion.sendApplyNotifications();
        ComposeGuiBridge.processGuiGraphics(
            graphics, INSTANCE, 2.0F, 0.0F, panelWidth * chatScale, panelBottomY,
            ComposeTextUnitReflectBridge.DensityKt_Density$default(ratioPrimary, 0.0F, 2, null), true, function
        );
        ENABLED = true;
        if (this.isUiStateFallback()) {
            CustomChatMessageHelper.applyStyleToGraphics(graphics, this.resolveStyleAt(mouseX, mouseY));
        }
    }

    @SuppressWarnings("unchecked")
    private void syncMessagesFromHud(ChatComponent chatComponent, ChatChannelTab targetTab) {
        List<Line> trimmed = ((MixinChatComponent) chatComponent).nebulaClient$getTrimmedMessages();
        Line headLine = (Line) CollectionsKt.firstOrNull(trimmed);
        boolean messagesChanged = headLine != line || trimmed.size() != count;
        boolean tabChanged = targetTab != this.getUiStateSecondary();
        if (!messagesChanged && !tabChanged) {
            return;
        }
        boolean hasNewMatching = false;
        if (messagesChanged) {
            boolean historyCleared = !CustomChatMessageHelper.containsLineReference(trimmed, line);
            line = headLine;
            count = trimmed.size();
            CustomChatMessageHelper.RebuildResult rebuilt = CustomChatMessageHelper.rebuildAllEntries(
                trimmed, items, historyCleared, targetTab
            );
            items = rebuilt.entries();
            hasNewMatching = rebuilt.hasNewMatchingMessage();
        }

        List<ChatMessageEntry> filtered = CustomChatMessageHelper.filterEntriesByTab(items, targetTab);
        boolean atBottom = lazyListState.getFirstVisibleItemIndex() == 0 && lazyListState.getFirstVisibleItemScrollOffset() == 0;
        ChatMessageEntry.COMPANION.applyItems(filtered);
        this.setUiStatePrimary(filtered);
        this.setUiStateSecondary(targetTab);

        if (tabChanged) {
            ratio = CustomChatMessageHelper.readAttachedLayoutHeight(layoutCoords);
            this.setProgressStateActive(0.0F);
            this.setUiStateNext(false);
            ComposeUiReflectBridge.LazyListState_requestScrollToItem$default(lazyListState, 0, 0, 2, null);
        } else if (atBottom) {
            ComposeUiReflectBridge.LazyListState_requestScrollToItem$default(lazyListState, 0, 0, 2, null);
        } else if (hasNewMatching) {
            this.setUiStateNext(true);
        }
    }

    private List<ChatMessageEntry> resolvePromptItems(ChatComponent.DisplayMode displayMode) {
        long queueSize = MinecraftAccessor.getInstance().gui.chatListener().queueSize();
        if (queueSize != timestampPrimary) {
            timestampPrimary = queueSize;
            Style queueStyle = MixinChatComponent.nebulaClient$getQueueExpandTextStyle();
            chatMessageEntry = queueSize > 0L
                ? CustomChatMessageHelper.createSystemMessageEntry(Component.translatable("chat.queue", queueSize).setStyle(queueStyle))
                : null;
        }
        return CustomChatMessageHelper.buildPromptEntries(
            displayMode, (ChatMessageEntry) lazyValue.getValue(), chatMessageEntry
        );
    }

    @SuppressWarnings("unchecked")
    public final ChatBoundsMetrics computeChatBoundsMetrics(float trackHeight) {
        if (!this.isUiStateExtra()) {
            return null;
        }
        return CustomChatMessageHelper.computeScrollbarMetrics(
            this.getUiStatePrimary(), lazyListState, this.getUiState().getLineHeight(), ratioPrimary, trackHeight
        );
    }

    public final boolean canHandleDistance(double mouseX, double mouseY) {
        if (!ENABLED) {
            return false;
        }
        Rect bounds = CustomChatOverlayUi.resolveBoundsRect(layoutCoords);
        long scaledOffset = CustomChatMessageHelper.toScaledOffset(mouseX, mouseY);
        if (!CustomChatMessageHelper.isPointInScrollbarStrip(bounds, scaledOffset, ratioPrimary)) {
            return false;
        }
        return this.computeChatBoundsMetrics(bounds.getBottom() - bounds.getTop()) != null;
    }

    public final boolean canHandleDistancePrimary(double mouseX, double mouseY) {
        return ENABLED && this.isUiStateFallback() && (this.isUiStateActive() || this.canHandleDistanceSecondary(mouseX, mouseY));
    }

    public final boolean canHandleDistanceSecondary(double mouseX, double mouseY) {
        if (!ENABLED || !this.isUiStateFallback()) {
            return false;
        }
        long scaledOffset = CustomChatMessageHelper.toScaledOffset(mouseX, mouseY);
        return ComposeUnits.rectContains(this.getUiStateCached(), scaledOffset)
            || (this.isUiStateActive() && ComposeUnits.rectContains(CustomChatOverlayUi.resolveBoundsRect(layoutCoordsPrimary), scaledOffset));
    }

    public final void applyDistancePrimary(double mouseY) {
        Rect bounds = CustomChatOverlayUi.resolveBoundsRect(layoutCoords);
        ChatBoundsMetrics metrics = this.computeChatBoundsMetrics(bounds.getBottom() - bounds.getTop());
        if (metrics == null) {
            return;
        }
        float relY = CustomChatMessageHelper.toRelativeTrackY(mouseY, bounds);
        boolean insideThumb = relY >= metrics.getRatio() && relY < metrics.getRatio() + metrics.getRatioPrimary();
        factor = Float.valueOf(insideThumb ? relY - metrics.getRatio() : metrics.getRatioPrimary() / 2.0F);
        this.applyDistance(mouseY);
    }

    public final void applyDistance(double mouseY) {
        if (factor == null) {
            return;
        }
        Rect bounds = CustomChatOverlayUi.resolveBoundsRect(layoutCoords);
        ChatBoundsMetrics metrics = this.computeChatBoundsMetrics(bounds.getBottom() - bounds.getTop());
        if (metrics == null || metrics.getRatioSecondary() <= 0.0F) {
            return;
        }
        float relY = CustomChatMessageHelper.toRelativeTrackY(mouseY, bounds);
        float targetOffset = (1.0F - (relY - factor.floatValue() - 3.0F * ratioPrimary) / metrics.getRatioSecondary()) * metrics.getRatioExtra();
        RATIO = 0.0F;
        lazyListState.dispatchRawDelta(RangesKt.coerceIn(targetOffset, 0.0F, metrics.getRatioExtra()) - metrics.getRatioFallback());
    }

    public final void updateStatePrimary() { factor = null; }
    public final void updateStateSecondary() { this.setUiStateActive(false); }
    public final void updateStateFallback() { this.setUiStateActive(!this.isUiStateActive()); }

    public final void applyChatChannelTab(ChatChannelTab tab) {
        this.setUiStateActive(false);
        if (this.getFilterIndex() != tab.ordinal()) {
            this.setFilterIndex(tab.ordinal());
            VisualsModule.INSTANCE.getConfigManager().saveConfig();
        }
    }

    public final Rect getRect() {
        float pad = 2.0F * this.getUiState().getScale();
        return new Rect(
            2.0F + pad, 0.0F,
            2.0F + this.getProgressStateExtra() * this.getUiState().getScale() - pad,
            ratioExtra - 12.0F - pad
        );
    }

    private Style resolveStyleAt(double mouseX, double mouseY) {
        if (!ENABLED || !this.isUiStateFallback() || factor != null || this.isUiStateActive()) {
            return null;
        }
        return CustomChatMessageHelper.findStyleAtCursor(this, layoutCoords, ratioPrimary, mouseX, mouseY);
    }

    private float nextFrameDeltaSeconds() {
        long nowNanos = System.nanoTime();
        double clamped = RangesKt.coerceIn((double) (nowNanos - timestamp) / 1.0E9, 0.0, 0.1);
        timestamp = nowNanos;
        return (float) clamped;
    }

    private void applySmoothScroll(float dtSeconds) {
        if (RATIO != 0.0F) {
            float delta = Math.abs(RATIO) < 1.0F ? RATIO : RATIO * (float) (1.0 - Math.exp(-18.0 * (double) dtSeconds));
            float consumed = lazyListState.dispatchRawDelta(delta);
            RATIO = Math.abs(consumed - delta) > 0.01F ? 0.0F : RATIO - delta;
        }
    }

    public static final class CustomChatComposables {
        public static final CustomChatFeature.CustomChatComposables INSTANCE = new CustomChatFeature.CustomChatComposables();
        public static Function2 function = ComposableLambdaKt.composableLambdaInstance(
            -1066073313,
            false,
            (Function2) (composer, number) -> CustomChatFeature.CustomChatComposables.composeContent(
                (Composer) composer, ((Number) number).intValue()
            )
        );
        public static Function2 functionPrimary = ComposableLambdaKt.composableLambdaInstance(
            947365411,
            false,
            (Function2) (composer, number) -> CustomChatFeature.CustomChatComposables.composeContentPrimary(
                (Composer) composer, ((Number) number).intValue()
            )
        );

        public static final Unit composeContent(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                CustomChatOverlayUi.renderSection(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static final Unit composeContentPrimary(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                NebulaTheme.provideTheme(null, null, null, function, composer, 3072, 7);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public final Function2 getFunctionPrimary() {
            return functionPrimary;
        }
    }
}
