package zip.nebula.client.feature.inventoryqol.search;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.AnimationSpecKt;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.State;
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
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.DrawTransform;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextRangeKt;
import androidx.compose.ui.text.input.TextFieldValue;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.Slot;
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
import zip.nebula.client.event.InventoryEvents.ContainerKeyEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.InventoryQolModule;
import zip.nebula.client.ui.compose.runtime.ContainerComposeOverlay;
import zip.nebula.client.ui.compose.runtime.ContainerOverlayRegistry;
import zip.nebula.client.ui.compose.runtime.InventoryPanelModifiers;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayView;
public final class InventorySearchFeature extends ContainerComposeOverlay implements FeatureBase {

    public static final InventorySearchFeature INSTANCE = new InventorySearchFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory inventorySearchCategory = ConfigManager.getOrCreateCategoryWithDefaults(InventoryQolModule.INSTANCE.getConfigManager(), "Inventory Search", null, 2, null);

    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(false);

    public static final MutableState uiStatePrimary = ComposeStateUtils.mutableStateOf(false);

    public static final MutableIntState countState = SnapshotIntStateKt.mutableIntStateOf(0);

    public static final MutableState uiStateSecondary = ComposeStateUtils.mutableStateOf(KotlinReflectBridge.newSynthetic(TextFieldValue.class, "(Landroidx/compose/ui/text/AnnotatedString;JLandroidx/compose/ui/text/TextRange;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", "", 0L, null, 6, null));

    public static final MutableIntState countStatePrimary = SnapshotIntStateKt.mutableIntStateOf(0);

    public static int COUNT;

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Inventory Search", "Ctrl+F in your inventory or a menu opens a search bar under it, which dims the slots whose items don't match.", null, ((kotlin.jvm.functions.Function1) boolVal -> InventorySearchFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())), 8, null);

    public static final boolean ENABLED = true;

    @JvmStatic
    public static final void processAbstractContainerScreen(AbstractContainerScreen abstractContainerScreen, GuiGraphicsExtractor graphics) {
        int idx = COUNT;
        if (INSTANCE.isUiStatePrimary() && idx != 0 && INSTANCE.canHandleAbstractContainerScreen(abstractContainerScreen)) {
            String str = InventorySearchMatcher.INSTANCE.transformLabel(INSTANCE.getUiStateSecondary().getText());
            if (str.length() != 0) {
                for (Slot slot : abstractContainerScreen.getMenu().slots) {
                    if (slot.isActive() && !CustomInventoryFeature.matchesAbstractContainerScreen(abstractContainerScreen, slot) && !InventorySearchMatcher.INSTANCE.canHandleItemStack(slot.getItem(), str)) {
                        graphics.fill(slot.x - 1, slot.y - 1, slot.x + 17, slot.y + 17, idx);
                    }
                }
            }
        }
    }

    private boolean isReady() {
        return this.getEnabled() && !this.hasRequiredRole();
    }

    private void setUiStateSecondary(TextFieldValue textFieldValue) {
        MutableState state = uiStateSecondary;
        state.setValue(textFieldValue);
    }

    public static final void processInventorySearchFeature(InventorySearchFeature inventorySearchFeature, boolean flag) {
        inventorySearchFeature.setUiStatePrimary(flag);
    }

    private int getCountState() {
        IntState intState = countState;
        return intState.getIntValue();
    }

    public static final Unit onAnimatable(Animatable animatable, long longVal, ContentDrawScope contentDrawScope) {
        COUNT = ((Number) animatable.getValue()).floatValue() > 0.0F ? ComposeGraphicsReflectBridge.ColorKt_toArgb_8_81llA(ComposeGraphics.colorWithAlpha(longVal, ComposeGraphics.colorAlpha(longVal) * ((Number) animatable.getValue()).floatValue())) : 0;
        DrawScope drawScope = contentDrawScope;
        long val = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
        int idx = (int) (val >> 32);
        float amount = -Float.intBitsToFloat(idx);
        float amount2 = 0.0F;
        long val2 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
        int index = 0;
        int index2 = (int) (val2 >> 32);
        int index3 = 0;
        float amount3 = Float.intBitsToFloat(index2) * (float) 2;
        long val3 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
        index3 = (int) (val3 & 4294967295L);
        float amount4 = Float.intBitsToFloat(index3) * (float) 4;
        index = ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion);
        DrawContext drawContext = drawScope.getDrawContext();
        long val4 = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(drawContext);
        drawContext.getCanvas().save();
        try {
            DrawTransform transform = drawContext.getTransform();
            ComposeGraphicsReflectBridge.DrawTransform_clipRect_N_I0leg(transform, amount, amount2, amount3, amount4, index);
            contentDrawScope.drawContent();
        } finally {
            drawContext.getCanvas().restore();
            ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(drawContext, val4);
        }
        return Unit.INSTANCE;
    }

    public static final boolean matchesInventorySearchFeature(InventorySearchFeature inventorySearchFeature) {
        return inventorySearchFeature.isUiState();
    }

    public static final Unit onEnabled(boolean flag) {
        if (!flag) {
            INSTANCE.updateState();
        }
        return Unit.INSTANCE;
    }

    private void setCountState(int idx) {
        MutableIntState intState = countState;
        intState.setIntValue(idx);
    }

    @Override
    public boolean shouldInterceptSlotClicks(AbstractContainerScreen abstractContainerScreen) {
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
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventorySearchFeature.composeContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Override
    public boolean isVisibleForScreen(AbstractContainerScreen abstractContainerScreen) {
        return this.isUiStatePrimary() && this.canHandleAbstractContainerScreen(abstractContainerScreen);
    }

    private boolean canHandleAbstractContainerScreen(AbstractContainerScreen abstractContainerScreen) {
        return this.isReady() && !(abstractContainerScreen instanceof CreativeModeInventoryScreen) && ContainerOverlayRegistry.findActiveOverlay(abstractContainerScreen) == null;
    }

    public static final Unit composeContent(InventorySearchFeature inventorySearchFeature, int idx, Composer composer, int changed) {
        inventorySearchFeature.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Override
    public void renderFooter(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-163225658);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(this) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if (!this.isUiStatePrimary()) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventorySearchFeature.composeContentPrimary(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            composer2.startMovableGroup(2053934560, this.getCountState());
            INSTANCE.renderSection(composer2, 6);
            composer2.endMovableGroup();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventorySearchFeature.composeContentFallback(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Override
    public boolean shouldRenderForScreen(AbstractContainerScreen abstractContainerScreen) {
        return this.isVisibleForScreen(abstractContainerScreen);
    }

    private void updateState() {
        this.setUiState(false);
        this.setUiStatePrimary(false);
        COUNT = 0;
    }


    private boolean isUiStatePrimary() {
        State state = uiStatePrimary;
        return (Boolean) state.getValue();
    }



    public static final int computeCount(InventorySearchFeature inventorySearchFeature) {
        return inventorySearchFeature.getCountStatePrimary();
    }


    public static final Unit onTextFieldValue(TextFieldValue textFieldValue) {
        INSTANCE.setUiStateSecondary(textFieldValue);
        return Unit.INSTANCE;
    }

    private void setUiStatePrimary(boolean flag) {
        MutableState state = uiStatePrimary;
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    @Override
    public boolean shouldShowAboveSlots() {
        return ENABLED;
    }

    public static final Unit composeContentPrimary(InventorySearchFeature inventorySearchFeature, int idx, Composer composer, int changed) {
        inventorySearchFeature.renderFooter(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Subscribe
    private void onContainerKeyEvent(ContainerKeyEvent containerKeyEvent) {
        if (this.canHandleKeyEvent(containerKeyEvent.getInput()) && this.canHandleAbstractContainerScreen(containerKeyEvent.getScreen())) {
            containerKeyEvent.cancel();
            if (this.isUiState()) {
                int countStatePrimary2 = this.getCountStatePrimary();
                this.setCountStatePrimary(countStatePrimary2 + 1);
            } else {
                if (!this.isUiStatePrimary()) {
                    int countState2 = this.getCountState();
                    this.setCountState(countState2 + 1);
                }
                this.setUiState(true);
                this.setUiStatePrimary(true);
                this.setUiStateSecondary(ComposeTextUnitReflectBridge.TextFieldValue_copy_3r_uNRQ$default(this.getUiStateSecondary(), null, TextRangeKt.TextRange(this.getUiStateSecondary().getText().length()), null, 5, null));
                int countStatePrimary3 = this.getCountStatePrimary();
                this.setCountStatePrimary(countStatePrimary3 + 1);
            }
        }
    }

    private boolean isUiState() {
        State state = uiState;
        return (Boolean) state.getValue();
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Override
    public boolean onFocusedKeyPressed(AbstractContainerScreen abstractContainerScreen, KeyEvent keyEvent) {
        if (!this.canHandleKeyEvent(keyEvent)) {
            return false;
        } else {
            this.setUiState(false);
            this.requestFocusRefresh();
            return true;
        }
    }

    public static final void processInventorySearchFeatureAlt(InventorySearchFeature inventorySearchFeature, int idx) {
        inventorySearchFeature.setCountStatePrimary(idx);
    }


    public static final void processInventorySearchFeatureExtra(InventorySearchFeature inventorySearchFeature, TextFieldValue textFieldValue) {
        inventorySearchFeature.setUiStateSecondary(textFieldValue);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return inventorySearchCategory;
    }


    public static final Unit composeContent(FocusRequester focusRequester, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            TextFieldValue uiStateSecondary2 = INSTANCE.getUiStateSecondary();
            Object remembered = ComposeStateUtils.remember(composer, () -> ((kotlin.jvm.functions.Function1) textFieldValue -> InventorySearchFeature.onTextFieldValue((androidx.compose.ui.text.input.TextFieldValue) textFieldValue)));
            remembered = (Function1) remembered;
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            NebulaUiPrimitives.renderSectionAlt(uiStateSecondary2, (Function1) remembered, INSTANCE.trackFocusModifier(InventoryPanelModifiers.inventoryPanelBackground(modifier, ComposeUnits.dp((float) sizeDp), composer, 54), "search"), "Search items", "search", false, false, null, 0, null, null, focusRequester, InventorySearchFeature.SearchClearButton.INSTANCE.getFunction(), null, composer, 27696, 432, 10208);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final TextFieldValue computeTextFieldValue(InventorySearchFeature inventorySearchFeature) {
        return inventorySearchFeature.getUiStateSecondary();
    }










    private void setUiState(boolean flag) {
        MutableState state = uiState;
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(InventorySearchFeature.class, "enabled", "getEnabled()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        ContainerOverlayRegistry.INSTANCE.getOverlays().add(INSTANCE);
    }

    public static final Unit onAnimatable(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        long val = ComposeGraphicsReflectBridge.GraphicsLayerScope_getSize_NH_jbRc(graphicsLayerScope);
        int idx = (int) (val & 4294967295L);
        graphicsLayerScope.setTranslationY(-Float.intBitsToFloat(idx) * (1.0F - ((Number) animatable.getValue()).floatValue()));
        return Unit.INSTANCE;
    }


    @Subscribe
    private void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
        this.requestFocusRefresh();
        this.clearFocusState();
        if (!(screenOpenEvent.getScreen() instanceof AbstractContainerScreen)) {
            this.updateState();
        }
    }

    private void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(12037650);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(this) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            boolean flag = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeInteraction.animatable(0.0F, 0.0F, 2));
            Animatable animatable2 = (Animatable) remembered;
            flag = false;
            Object cachedValue = composer2.rememberedValue();
            int index2 = 0;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Animatable animatable3 = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(animatable3);
                remembered = animatable3;
            } else {
                remembered = cachedValue;
            }
            Animatable animatable4 = (Animatable) remembered;
            remembered = this.isUiState();
            flag = composer2.changedInstance(animatable2) | composer2.changedInstance(animatable4);
            Object cachedValue2 = composer2.rememberedValue();
            index2 = 0;
            Object item;
            if (!flag && cachedValue2 != Composer.Companion.getEmpty()) {
                item = cachedValue2;
            } else {
                Boolean boolVal = (Boolean) remembered;
                item = new InventorySearchFeature.AnimatableTask(animatable2, animatable4, null);
                remembered = boolVal;
                Function2 block = (Function2) item;
                composer2.updateRememberedValue(block);
                item = block;
            }
            EffectsKt.LaunchedEffect(remembered, (Function2) item, composer2, 0);
            remembered = ComposeStateUtils.remember(composer2, () -> new FocusRequester());
            FocusRequester focusRequester2 = (FocusRequester) remembered;
            remembered = this.getCountStatePrimary();
            item = ComposeStateUtils.remember(composer2, () -> new InventorySearchFeature.FocusRequesterTask(focusRequester2, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) item, composer2, 0);
            long val = InventorySearchMatcher.INSTANCE.resolveTimestampForComposer(composer2, 6);
            index2 = this.getOverlayBounds().getWidth();
            float dpSize = ComposeUnits.dp((float) index2);
            float factor = NebulaUiPrimitives.getFACTOR();
            float amount = 0.5F;
            boolean matched = false;
            float dpSize2 = ComposeUnits.dp(factor * amount + 0.0F);
            remembered = ComposeLayout.height(ComposeLayout.width(Modifier.Companion, dpSize), dpSize2);
            boolean matched2 = composer2.changedInstance(animatable4) | composer2.changed(val);
            matched = false;
            Object cachedValue3 = composer2.rememberedValue();
            byte sizeDp = 0;
            if (!matched2 && cachedValue3 != Composer.Companion.getEmpty()) {
                item = cachedValue3;
            } else {
                Modifier modifier = (Modifier) remembered;
                item = ((kotlin.jvm.functions.Function1) contentDrawScope -> InventorySearchFeature.onAnimatable(animatable4, val, (androidx.compose.ui.graphics.drawscope.ContentDrawScope) contentDrawScope));
                remembered = modifier;
                Function1 callback = (Function1) item;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            Modifier modifier2 = DrawModifierKt.drawWithContent((Modifier) remembered, (Function1) item);
            Alignment topCenter = Alignment.Companion.getTopCenter();
            sizeDp = 48;
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topCenter, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            remembered = Modifier.Companion;
            boolean changed = composer2.changedInstance(animatable2);
            boolean matched3 = false;
            Object cachedValue4 = composer2.rememberedValue();
            byte sizeDp2 = 0;
            if (!changed && cachedValue4 != Composer.Companion.getEmpty()) {
                item = cachedValue4;
            } else {
                Modifier modifier4 = (Modifier) remembered;
                item = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> InventorySearchFeature.onAnimatable(animatable2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                remembered = modifier4;
                Function1 callback2 = (Function1) item;
                composer2.updateRememberedValue(callback2);
                item = callback2;
            }
            remembered = GraphicsLayerModifierKt.graphicsLayer((Modifier) remembered, (Function1) item);
            float dpSize3 = ComposeUnits.dp(dpSize - dpSize2 + 0.0F);
            float amount2 = ((Number) animatable4.getValue()).floatValue();
            float dpSize4 = ComposeUnits.dp(dpSize3 * amount2 + 0.0F);
            matched3 = false;
            Modifier modifier5 = ComposeLayout.height(ComposeLayout.width((Modifier) remembered, ComposeUnits.dp(dpSize2 + dpSize4 + 0.0F)), dpSize2);
            sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched3 = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(2064743205, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventorySearchFeature.composeContent(focusRequester2, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventorySearchFeature.composeContentSecondary(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private boolean canHandleKeyEvent(KeyEvent keyEvent) {
        return keyEvent.key() == 70 && keyEvent.hasControlDown();
    }

    public static final Unit composeContentSecondary(InventorySearchFeature inventorySearchFeature, int idx, Composer composer, int changed) {
        inventorySearchFeature.renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private TextFieldValue getUiStateSecondary() {
        State state = uiStateSecondary;
        return (TextFieldValue) state.getValue();
    }

    private int getCountStatePrimary() {
        IntState intState = countStatePrimary;
        return intState.getIntValue();
    }

    public static final Unit composeContentFallback(InventorySearchFeature inventorySearchFeature, int idx, Composer composer, int changed) {
        inventorySearchFeature.renderFooter(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private void setCountStatePrimary(int idx) {
        MutableIntState intState = countStatePrimary;
        intState.setIntValue(idx);
    }

    public static final class FocusRequesterTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final FocusRequester focusRequester;

        public FocusRequesterTask(FocusRequester focusRequester2, Continuation continuation) {
            super(2, continuation);
            this.focusRequester = focusRequester2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Function1 callback = number -> InventorySearchFeature.FocusRequesterTask.onTimestamp(((java.lang.Number) number).longValue());
                    Continuation continuation = this;
                    this.label = 1;
                    if (MonotonicFrameClockKt.withFrameNanos(callback, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new InventorySearchFeature.FocusRequesterTask(this.focusRequester, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((InventorySearchFeature.FocusRequesterTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit onTimestamp(long longVal) {
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class AnimatableTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Animatable animatable;

        public final Animatable animatablePrimary;

        public AnimatableTask(Animatable animatable2, Animatable animatablePrimary2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
            this.animatablePrimary = animatablePrimary2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Function2 animatableTaskPrimary = new InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary(this.animatable, this.animatablePrimary, null);
                    Continuation continuation = this;
                    this.label = 1;
                    if (CoroutineScopeKt.coroutineScope(animatableTaskPrimary, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            if (!InventorySearchFeature.matchesInventorySearchFeature(InventorySearchFeature.INSTANCE)) {
                InventorySearchFeature.processInventorySearchFeature(InventorySearchFeature.INSTANCE, false);
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new InventorySearchFeature.AnimatableTask(this.animatable, this.animatablePrimary, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((InventorySearchFeature.AnimatableTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public static final class AnimatableTaskPrimary extends SuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final Animatable animatable;

            public final Animatable animatablePrimary;

            public AnimatableTaskPrimary(Animatable animatable2, Animatable animatablePrimary2, Continuation continuation) {
                super(2, continuation);
                this.animatable = animatable2;
                this.animatablePrimary = animatablePrimary2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                CoroutineScope receiver2 = (CoroutineScope) this.receiver;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        Job job;
                        if (InventorySearchFeature.matchesInventorySearchFeature(InventorySearchFeature.INSTANCE)) {
                            CoroutineUtils.launch(receiver2, new InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary.AnimatableTaskAlt(this.animatable, null));
                            job = CoroutineUtils.launch(receiver2, new InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary.AnimatableTaskFallback(this.animatablePrimary, null));
                        } else {
                            CoroutineUtils.launch(receiver2, new InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary.AnimatableTaskSecondary(this.animatablePrimary, null));
                            job = CoroutineUtils.launch(receiver2, new InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary.AnimatableTaskExtra(this.animatable, null));
                        }
                        return job;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary animatableTaskPrimary = new InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary(this.animatable, this.animatablePrimary, continuation);
                animatableTaskPrimary.receiver = obj;
                return animatableTaskPrimary;
            }

            public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }

            public static final class AnimatableTaskAlt extends SuspendLambda implements Function2<Object, Object, Object> {

                public int label;

                public final Animatable animatable;

                public AnimatableTaskAlt(Animatable animatable2, Continuation continuation) {
                    super(2, continuation);
                    this.animatable = animatable2;
                }

                @Override
                public final Object invokeSuspend(Object obj) {
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch(this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            Animatable animatable2 = this.animatable;
                            Float amount = Float.valueOf(1.0F);
                            AnimationSpec animationSpec = ComposeInteraction.tween(110, 0, EasingKt.getFastOutSlowInEasing(), 2);
                            Continuation continuation = this;
                            this.label = 1;
                            if (ComposeInteraction.animateTo(animatable2, amount, animationSpec, null, null, 12, continuation) == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            ResultKt.throwOnFailure(obj);
                            break;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    return Unit.INSTANCE;
                }

                @Override
                public final Continuation create(Object obj, Continuation continuation) {
                    return new InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary.AnimatableTaskAlt(this.animatable, continuation);
                }

                public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
                    return ((InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary.AnimatableTaskAlt) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
                }

                @Override
                public Object invoke(Object obj, Object obj2) {
                    return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
                }
            }

            public static final class AnimatableTaskSecondary extends SuspendLambda implements Function2<Object, Object, Object> {

                public int label;

                public final Animatable animatable;

                public AnimatableTaskSecondary(Animatable animatable2, Continuation continuation) {
                    super(2, continuation);
                    this.animatable = animatable2;
                }

                @Override
                public final Object invokeSuspend(Object obj) {
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch(this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            Animatable animatable2 = this.animatable;
                            Float amount = Float.valueOf(0.0F);
                            AnimationSpec animationSpec = ComposeInteraction.tween(120, 0, EasingKt.getFastOutSlowInEasing(), 2);
                            Continuation continuation = this;
                            this.label = 1;
                            if (ComposeInteraction.animateTo(animatable2, amount, animationSpec, null, null, 12, continuation) == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            ResultKt.throwOnFailure(obj);
                            break;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    return Unit.INSTANCE;
                }

                @Override
                public final Continuation create(Object obj, Continuation continuation) {
                    return new InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary.AnimatableTaskSecondary(this.animatable, continuation);
                }

                public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
                    return ((InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary.AnimatableTaskSecondary) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
                }

                @Override
                public Object invoke(Object obj, Object obj2) {
                    return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
                }
            }

            public static final class AnimatableTaskFallback extends SuspendLambda implements Function2<Object, Object, Object> {

                public int label;

                public final Animatable animatable;

                public AnimatableTaskFallback(Animatable animatable2, Continuation continuation) {
                    super(2, continuation);
                    this.animatable = animatable2;
                }

                @Override
                public final Object invokeSuspend(Object obj) {
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch(this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            Animatable animatable2 = this.animatable;
                            Float amount = Float.valueOf(1.0F);
                            AnimationSpec animationSpec = AnimationSpecKt.tween(170, 60, EasingKt.getFastOutSlowInEasing());
                            Continuation continuation = this;
                            this.label = 1;
                            if (ComposeInteraction.animateTo(animatable2, amount, animationSpec, null, null, 12, continuation) == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            ResultKt.throwOnFailure(obj);
                            break;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    return Unit.INSTANCE;
                }

                @Override
                public final Continuation create(Object obj, Continuation continuation) {
                    return new InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary.AnimatableTaskFallback(this.animatable, continuation);
                }

                public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
                    return ((InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary.AnimatableTaskFallback) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
                }

                @Override
                public Object invoke(Object obj, Object obj2) {
                    return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
                }
            }

            public static final class AnimatableTaskExtra extends SuspendLambda implements Function2<Object, Object, Object> {

                public int label;

                public final Animatable animatable;

                public AnimatableTaskExtra(Animatable animatable2, Continuation continuation) {
                    super(2, continuation);
                    this.animatable = animatable2;
                }

                @Override
                public final Object invokeSuspend(Object obj) {
                    Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                    switch(this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            Animatable animatable2 = this.animatable;
                            Float amount = Float.valueOf(0.0F);
                            AnimationSpec animationSpec = AnimationSpecKt.tween(110, 70, EasingKt.getFastOutSlowInEasing());
                            Continuation continuation = this;
                            this.label = 1;
                            if (ComposeInteraction.animateTo(animatable2, amount, animationSpec, null, null, 12, continuation) == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            ResultKt.throwOnFailure(obj);
                            break;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    return Unit.INSTANCE;
                }

                @Override
                public final Continuation create(Object obj, Continuation continuation) {
                    return new InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary.AnimatableTaskExtra(this.animatable, continuation);
                }

                public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
                    return ((InventorySearchFeature.AnimatableTask.AnimatableTaskPrimary.AnimatableTaskExtra) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
                }

                @Override
                public Object invoke(Object obj, Object obj2) {
                    return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
                }
            }
        }
    }

   public final static class SearchClearButton {
      public static final InventorySearchFeature.SearchClearButton INSTANCE = new InventorySearchFeature.SearchClearButton();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(658234255, false, ((kotlin.jvm.functions.Function2) (composer, number) -> InventorySearchFeature.SearchClearButton.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getFunction() {
         return function;
      }

      public static final Unit runCallback() {
         InventorySearchFeature.processInventorySearchFeatureExtra(InventorySearchFeature.INSTANCE, KotlinReflectBridge.newSynthetic(TextFieldValue.class, "(Landroidx/compose/ui/text/AnnotatedString;JLandroidx/compose/ui/text/TextRange;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", "", 0L, null, 6, null));
         int idx = InventorySearchFeature.computeCount(InventorySearchFeature.INSTANCE);
         InventorySearchFeature.processInventorySearchFeatureAlt(InventorySearchFeature.INSTANCE, idx + 1);
         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit composeContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            if (InventorySearchFeature.computeTextFieldValue(InventorySearchFeature.INSTANCE).getText().length() > 0) {
               composer.startReplaceGroup(-1363880095);
               byte sizeDp = 20;
               byte sizeDp2 = 0;
               float dpSize = ComposeUnits.dp((float)sizeDp);
               sizeDp2 = 10;
               float dpSize2 = ComposeUnits.dp((float)sizeDp2);
               String str = "x";
               String text = "Clear";
               Object obj = composer.rememberedValue();
               Object item;
               if (obj == Composer.Companion.getEmpty()) {
                  String text2 = "Clear";
                  String text3 = "x";
                  Function0 action = InventorySearchFeature.SearchClearButton::runCallback;
                  str = text3;
                  text = text2;
                  composer.updateRememberedValue(action);
                  item = action;
               } else {
                  item = obj;
               }

               NebulaUiPrimitives.renderSectionAlt(str, text, (Function0)item, null, false, false, false, dpSize, dpSize2, composer, 113246646, 120);
               composer.endReplaceGroup();
            } else {
               composer.startReplaceGroup(-1363494765);
               composer.endReplaceGroup();
            }
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
