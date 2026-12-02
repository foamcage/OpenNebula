package zip.nebula.client.feature.inventoryqol.search;

import androidx.compose.animation.core.Animatable;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawContext;
import androidx.compose.ui.graphics.drawscope.DrawTransform;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextRangeKt;
import androidx.compose.ui.text.input.TextFieldValue;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.Slot;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.InventoryEvents.ContainerKeyEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayView;
import zip.nebula.client.module.general.InventoryQolModule;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.ContainerComposeOverlay;
import zip.nebula.client.ui.compose.runtime.ContainerOverlayRegistry;
import zip.nebula.client.ui.compose.runtime.InventoryPanelModifiers;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class InventorySearchFeature extends ContainerComposeOverlay implements FeatureBase {

    public static final InventorySearchFeature INSTANCE = new InventorySearchFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
            new PropertyReference1Impl(InventorySearchFeature.class, "enabled", "getEnabled()Z", 0)
    };
    public static final SettingCategory inventorySearchCategory = ConfigManager.getOrCreateCategoryWithDefaults(
            InventoryQolModule.INSTANCE.getConfigManager(), "Inventory Search", null, 2, null
    );
    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(false);
    public static final MutableState uiStatePrimary = ComposeStateUtils.mutableStateOf(false);
    public static final MutableIntState countState = SnapshotIntStateKt.mutableIntStateOf(0);
    public static final MutableState uiStateSecondary = ComposeStateUtils.mutableStateOf(
            KotlinReflectBridge.newSynthetic(
                    TextFieldValue.class,
                    "(Landroidx/compose/ui/text/AnnotatedString;JLandroidx/compose/ui/text/TextRange;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                    "", 0L, null, 6, null
            )
    );
    public static final MutableIntState countStatePrimary = SnapshotIntStateKt.mutableIntStateOf(0);
    public static int COUNT;
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
            INSTANCE,
            true,
            "Inventory Search",
            "Ctrl+F in your inventory or a menu opens a search bar under it, which dims the slots whose items don't match.",
            null,
            boolVal -> InventorySearchFeature.onEnabled(((Boolean) boolVal).booleanValue()),
            8,
            null
    );
    public static final boolean ENABLED = true;

    static {
        ContainerOverlayRegistry.INSTANCE.getOverlays().add(INSTANCE);
    }

    @JvmStatic
    public static final void processAbstractContainerScreen(AbstractContainerScreen screen, GuiGraphicsExtractor graphics) {
        int dimColor = COUNT;
        if (!INSTANCE.isUiStatePrimary() || dimColor == 0 || !INSTANCE.canHandleAbstractContainerScreen(screen)) {
            return;
        }
        String query = InventorySearchMatcher.INSTANCE.transformLabel(INSTANCE.getUiStateSecondary().getText());
        if (query.isEmpty()) {
            return;
        }
        for (Slot slot : screen.getMenu().slots) {
            if (slot.isActive()
                    && !CustomInventoryFeature.matchesAbstractContainerScreen(screen, slot)
                    && !InventorySearchMatcher.INSTANCE.canHandleItemStack(slot.getItem(), query)) {
                graphics.fill(slot.x - 1, slot.y - 1, slot.x + 17, slot.y + 17, dimColor);
            }
        }
    }

    private boolean isReady() {
        return this.getEnabled() && !this.hasRequiredRole();
    }

    private void setUiStateSecondary(TextFieldValue textFieldValue) {
        uiStateSecondary.setValue(textFieldValue);
    }

    public static final void processInventorySearchFeature(InventorySearchFeature feature, boolean visible) {
        feature.setUiStatePrimary(visible);
    }

    private int getCountState() {
        return countState.getIntValue();
    }

    public static final Unit onAnimatable(Animatable animatable, long baseColor, ContentDrawScope contentDrawScope) {
        float progress = ((Number) animatable.getValue()).floatValue();
        COUNT = progress > 0.0F
                ? ComposeGraphicsReflectBridge.ColorKt_toArgb_8_81llA(
                        ComposeGraphics.colorWithAlpha(baseColor, ComposeGraphics.colorAlpha(baseColor) * progress)
                )
                : 0;
        long scopeSize = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
        float width = Float.intBitsToFloat((int) (scopeSize >> 32));
        float height = Float.intBitsToFloat((int) (scopeSize & 4294967295L));
        int intersectOp = ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion);
        DrawContext drawContext = contentDrawScope.getDrawContext();
        long previousSize = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(drawContext);
        drawContext.getCanvas().save();
        try {
            DrawTransform transform = drawContext.getTransform();
            ComposeGraphicsReflectBridge.DrawTransform_clipRect_N_I0leg(transform, -width, 0.0F, width * 2.0F, height * 4.0F, intersectOp);
            contentDrawScope.drawContent();
        } finally {
            drawContext.getCanvas().restore();
            ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(drawContext, previousSize);
        }
        return Unit.INSTANCE;
    }

    public static final boolean matchesInventorySearchFeature(InventorySearchFeature feature) {
        return feature.isUiState();
    }

    public static final Unit onEnabled(boolean enabled) {
        if (!enabled) {
            INSTANCE.updateState();
        }
        return Unit.INSTANCE;
    }

    private void setCountState(int count) {
        countState.setIntValue(count);
    }

    @Override
    public boolean shouldInterceptSlotClicks(AbstractContainerScreen screen) {
        return false;
    }

    @Override
    public void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1631114872);
        if (!composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventorySearchFeature.composeContent(
                    this, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Override
    public boolean isVisibleForScreen(AbstractContainerScreen screen) {
        return this.isUiStatePrimary() && this.canHandleAbstractContainerScreen(screen);
    }

    private boolean canHandleAbstractContainerScreen(AbstractContainerScreen screen) {
        return this.isReady()
                && !(screen instanceof CreativeModeInventoryScreen)
                && ContainerOverlayRegistry.findActiveOverlay(screen) == null;
    }

    public static final Unit composeContent(InventorySearchFeature feature, int idx, Composer composer, int changed) {
        feature.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Override
    public void renderFooter(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-163225658);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(this) ? 4 : 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            if (!this.isUiStatePrimary()) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope((composer, number) -> InventorySearchFeature.composeContentPrimary(
                            this, idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }
            composer2.startMovableGroup(2053934560, this.getCountState());
            INSTANCE.renderSection(composer2, 6);
            composer2.endMovableGroup();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventorySearchFeature.composeContentFallback(
                    this, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Override
    public boolean shouldRenderForScreen(AbstractContainerScreen screen) {
        return this.isVisibleForScreen(screen);
    }

    private void updateState() {
        this.setUiState(false);
        this.setUiStatePrimary(false);
        COUNT = 0;
    }

    private boolean isUiStatePrimary() {
        return (Boolean) uiStatePrimary.getValue();
    }

    public static final int computeCount(InventorySearchFeature feature) {
        return feature.getCountStatePrimary();
    }

    public static final Unit onTextFieldValue(TextFieldValue textFieldValue) {
        INSTANCE.setUiStateSecondary(textFieldValue);
        return Unit.INSTANCE;
    }

    private void setUiStatePrimary(boolean visible) {
        uiStatePrimary.setValue(visible);
    }

    @Override
    public boolean shouldShowAboveSlots() {
        return ENABLED;
    }

    public static final Unit composeContentPrimary(InventorySearchFeature feature, int idx, Composer composer, int changed) {
        feature.renderFooter(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onContainerKeyEvent(ContainerKeyEvent event) {
        if (!this.canHandleKeyEvent(event.getInput()) || !this.canHandleAbstractContainerScreen(event.getScreen())) {
            return;
        }
        event.cancel();
        if (this.isUiState()) {
            this.setCountStatePrimary(this.getCountStatePrimary() + 1);
            return;
        }
        if (!this.isUiStatePrimary()) {
            this.setCountState(this.getCountState() + 1);
        }
        this.setUiState(true);
        this.setUiStatePrimary(true);
        TextFieldValue current = this.getUiStateSecondary();
        this.setUiStateSecondary(ComposeTextUnitReflectBridge.TextFieldValue_copy_3r_uNRQ$default(
                current, null, TextRangeKt.TextRange(current.getText().length()), null, 5, null
        ));
        this.setCountStatePrimary(this.getCountStatePrimary() + 1);
    }

    private boolean isUiState() {
        return (Boolean) uiState.getValue();
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Override
    public boolean onFocusedKeyPressed(AbstractContainerScreen screen, KeyEvent keyEvent) {
        if (!this.canHandleKeyEvent(keyEvent)) {
            return false;
        }
        this.setUiState(false);
        this.requestFocusRefresh();
        return true;
    }

    public static final void processInventorySearchFeatureAlt(InventorySearchFeature feature, int count) {
        feature.setCountStatePrimary(count);
    }

    public static final void processInventorySearchFeatureExtra(InventorySearchFeature feature, TextFieldValue textFieldValue) {
        feature.setUiStateSecondary(textFieldValue);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return inventorySearchCategory;
    }

    public static final Unit composeContent(FocusRequester focusRequester, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            TextFieldValue value = INSTANCE.getUiStateSecondary();
            Function1 onValueChange = (Function1) ComposeStateUtils.remember(
                    composer, () -> (Function1) tfv -> InventorySearchFeature.onTextFieldValue((TextFieldValue) tfv)
            );
            Modifier bgMod = InventoryPanelModifiers.inventoryPanelBackground(
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(6.0F), composer, 54
            );
            NebulaUiPrimitives.renderSectionAlt(
                    value,
                    onValueChange,
                    INSTANCE.trackFocusModifier(bgMod, "search"),
                    "Search items",
                    "search",
                    false,
                    false,
                    null,
                    0,
                    null,
                    null,
                    focusRequester,
                    InventorySearchClearButton.INSTANCE.getFunction(),
                    null,
                    composer,
                    27696,
                    432,
                    10208
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final TextFieldValue computeTextFieldValue(InventorySearchFeature feature) {
        return feature.getUiStateSecondary();
    }

    private void setUiState(boolean open) {
        uiState.setValue(open);
    }

    public static final Unit onAnimatable(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        long layerSize = ComposeGraphicsReflectBridge.GraphicsLayerScope_getSize_NH_jbRc(graphicsLayerScope);
        float height = Float.intBitsToFloat((int) (layerSize & 4294967295L));
        float progress = ((Number) animatable.getValue()).floatValue();
        graphicsLayerScope.setTranslationY(-height * (1.0F - progress));
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onScreenOpenEvent(ScreenOpenEvent event) {
        this.requestFocusRefresh();
        this.clearFocusState();
        if (!(event.getScreen() instanceof AbstractContainerScreen)) {
            this.updateState();
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(12037650);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(this) ? 4 : 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            Animatable slideAnim = (Animatable) ComposeStateUtils.remember(composer2, () -> ComposeInteraction.animatable(0.0F, 0.0F, 2));
            Object cachedExpandAnim = composer2.rememberedValue();
            if (cachedExpandAnim == Composer.Companion.getEmpty()) {
                cachedExpandAnim = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(cachedExpandAnim);
            }
            Animatable expandAnim = (Animatable) cachedExpandAnim;

            Boolean isOpenBoxed = this.isUiState();
            boolean animsChanged = composer2.changedInstance(slideAnim) | composer2.changedInstance(expandAnim);
            Object cachedAnimTask = composer2.rememberedValue();
            if (animsChanged || cachedAnimTask == Composer.Companion.getEmpty()) {
                cachedAnimTask = new InventorySearchTasks.AnimatableTask(slideAnim, expandAnim, null);
                composer2.updateRememberedValue(cachedAnimTask);
            }
            EffectsKt.LaunchedEffect(isOpenBoxed, (Function2) cachedAnimTask, composer2, 0);

            FocusRequester focusRequester = (FocusRequester) ComposeStateUtils.remember(composer2, FocusRequester::new);
            Function2 focusTask = (Function2) ComposeStateUtils.remember(
                    composer2, () -> new InventorySearchTasks.FocusRequesterTask(focusRequester, null)
            );
            EffectsKt.LaunchedEffect(this.getCountStatePrimary(), focusTask, composer2, 0);

            long dimThemeColor = InventorySearchMatcher.INSTANCE.resolveTimestampForComposer(composer2, 6);
            float maxWidthDp = ComposeUnits.dp((float) this.getOverlayBounds().getWidth());
            float barHeightDp = ComposeUnits.dp(NebulaUiPrimitives.getFACTOR() * 0.5F);
            Modifier outerSizeMod = ComposeLayout.height(ComposeLayout.width(Modifier.Companion, maxWidthDp), barHeightDp);

            boolean drawInputsChanged = composer2.changedInstance(expandAnim) | composer2.changed(dimThemeColor);
            Object cachedDrawCallback = composer2.rememberedValue();
            if (drawInputsChanged || cachedDrawCallback == Composer.Companion.getEmpty()) {
                cachedDrawCallback = (Function1) scope -> InventorySearchFeature.onAnimatable(
                        expandAnim, dimThemeColor, (ContentDrawScope) scope
                );
                composer2.updateRememberedValue(cachedDrawCallback);
            }
            Modifier outerDrawMod = DrawModifierKt.drawWithContent(outerSizeMod, (Function1) cachedDrawCallback);
            MeasurePolicy outerPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerPolicy, outerDrawMod);

            boolean slideChanged = composer2.changedInstance(slideAnim);
            Object cachedLayerCallback = composer2.rememberedValue();
            if (slideChanged || cachedLayerCallback == Composer.Companion.getEmpty()) {
                cachedLayerCallback = (Function1) scope -> InventorySearchFeature.onAnimatable(slideAnim, (GraphicsLayerScope) scope);
                composer2.updateRememberedValue(cachedLayerCallback);
            }
            Modifier layerMod = GraphicsLayerModifierKt.graphicsLayer(Modifier.Companion, (Function1) cachedLayerCallback);
            float expandableWidth = ComposeUnits.dp(maxWidthDp - barHeightDp);
            float expandedExtra = ComposeUnits.dp(expandableWidth * ((Number) expandAnim.getValue()).floatValue());
            Modifier innerSizeMod = ComposeLayout.height(
                    ComposeLayout.width(layerMod, ComposeUnits.dp(barHeightDp + expandedExtra)), barHeightDp
            );
            MeasurePolicy innerPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, innerPolicy, innerSizeMod);
            StorageOverlayView.renderSection(
                    ComposableLambdaKt.rememberComposableLambda(
                            2064743205,
                            true,
                            (Function2) (composer, number) -> InventorySearchFeature.composeContent(
                                    focusRequester, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    6
            );
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventorySearchFeature.composeContentSecondary(
                    this, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private boolean canHandleKeyEvent(KeyEvent keyEvent) {
        return keyEvent.key() == 70 && keyEvent.hasControlDown();
    }

    public static final Unit composeContentSecondary(InventorySearchFeature feature, int idx, Composer composer, int changed) {
        feature.renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private TextFieldValue getUiStateSecondary() {
        return (TextFieldValue) uiStateSecondary.getValue();
    }

    private int getCountStatePrimary() {
        return countStatePrimary.getIntValue();
    }

    public static final Unit composeContentFallback(InventorySearchFeature feature, int idx, Composer composer, int changed) {
        feature.renderFooter(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private void setCountStatePrimary(int count) {
        countStatePrimary.setIntValue(count);
    }
}
