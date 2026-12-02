package zip.nebula.client.ui.screen.settings;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.TransformOriginKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.VisualTransformation;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.util.Util;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.ui.compose.runtime.BooleanSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.DurationSettingDescriptor;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.NumberInputWidget;
import zip.nebula.client.ui.widget.core.StringSettingState;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.screen.core.MainMenuOverlayUi;
public final class CustomBackgroundSettingsUi {

    public static final RoundedCornerShape CORNER_SHAPE;

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1774159561);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            boolean matched = false;
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                item = state;
            } else {
                item = obj;
            }
            MutableState state2 = (MutableState) item;
            item = Unit.INSTANCE;
            matched = false;
            obj = composer2.rememberedValue();
            sizeDp = 0;
            Object item2;
            if (obj == Composer.Companion.getEmpty()) {
                Unit unit = (Unit) item;
                item2 = ((kotlin.jvm.functions.Function1) disposableEffectScope -> CustomBackgroundSettingsUi.createDisposableEffectResult(state2, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope));
                item = unit;
                Function1 callback = (Function1) item2;
                composer2.updateRememberedValue(callback);
                item2 = callback;
            } else {
                item2 = obj;
            }
            EffectsKt.DisposableEffect(item, (Function1) item2, composer2, 54);
            Modifier modifier2 = ComposeLayout.fillMaxSize(modifier, 0.0F, 1);
            sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            if (isUiState(state2)) {
                composer2.startReplaceGroup(1132002750);
                item = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                Object cachedValue = composer2.rememberedValue();
                if (cachedValue == Composer.Companion.getEmpty()) {
                    Modifier modifier4 = (Modifier) item;
                    item2 = InteractionSourceKt.MutableInteractionSource();
                    item = modifier4;
                    MutableInteractionSource mutableInteractionSource = (MutableInteractionSource) item2;
                    composer2.updateRememberedValue(mutableInteractionSource);
                    item2 = mutableInteractionSource;
                } else {
                    item2 = cachedValue;
                }
                item2 = (MutableInteractionSource) item2;
                Object item3 = null;
                boolean matched2 = false;
                Object item4 = null;
                Object item5 = null;
                cachedValue = composer2.rememberedValue();
                Object item6;
                if (cachedValue == Composer.Companion.getEmpty()) {
                    Object item7 = null;
                    Object item8 = null;
                    boolean matched3 = false;
                    Object item9 = null;
                    MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item2;
                    Modifier modifier5 = (Modifier) item;
                    Function0 action = () -> CustomBackgroundSettingsUi.resolveUiStatePrimary(state2);
                    item = modifier5;
                    item2 = mutableInteractionSource2;
                    item3 = item9;
                    matched2 = matched3;
                    item4 = item8;
                    item5 = item7;
                    composer2.updateRememberedValue(action);
                    item6 = action;
                } else {
                    item6 = cachedValue;
                }
                BoxKt.Box(ComposeInteraction.clickable((Modifier) item, (MutableInteractionSource) item2, (Indication) item3, matched2, (String) item4, (Role) item5, (Function0) item6, 28), composer2, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1132390033);
                composer2.endReplaceGroup();
            }
            item = boxScope.align(Modifier.Companion, Alignment.Companion.getTopEnd());
            byte sizeDp2 = 16;
            Modifier modifier6 = ComposeLayout.paddingAll((Modifier) item, ComposeUnits.dp((float) sizeDp2));
            Horizontal end = Alignment.Companion.getEnd();
            byte sizeDp3 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            Vertical vertical = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, end, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier6);
            int index2 = 6 | 112 & mask >> 6;
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            androidx.compose.ui.Alignment.Vertical rowCenter = Alignment.Companion.getCenterVertically();
            androidx.compose.foundation.layout.Arrangement.Horizontal rowSpacing = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            MeasurePolicy topBtnRowPolicy = RowKt.rowMeasurePolicy(rowSpacing, rowCenter, composer2, 54);
            ComposeLayoutHelpers.beginLayoutNode(composer2, topBtnRowPolicy, Modifier.Companion);
            Alignment topEnd = Alignment.Companion.getTopEnd();
            byte sizeDp4 = 20;
            float dpSize = ComposeUnits.dp((float) sizeDp4);
            Object cachedNebulaAction = composer2.rememberedValue();
            Object nebulaAction;
            if (cachedNebulaAction == Composer.Companion.getEmpty()) {
                Function0 openNebulaGui = () -> CustomBackgroundSettingsUi.openNebulaSettings(state2);
                composer2.updateRememberedValue(openNebulaGui);
                nebulaAction = openNebulaGui;
            } else {
                nebulaAction = cachedNebulaAction;
            }
            MainMenuOverlayUi.renderSection("layout-grid", "Open Nebula settings", (Function0) nebulaAction, null, "Nebula Settings", topEnd, false, dpSize, 0.0F, composer2, 12779958, 328);
            String str = isUiState(state2) ? "x" : "image";
            String text = isUiState(state2) ? "Close custom background settings" : "Open custom background settings";
            String text2 = isUiState(state2) ? null : "Custom Background";
            item = str;
            item2 = text;
            Object cachedValue2 = composer2.rememberedValue();
            Object item10;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Function0 action2 = () -> CustomBackgroundSettingsUi.resolveUiStateSecondary(state2);
                item = str;
                item2 = text;
                composer2.updateRememberedValue(action2);
                item10 = action2;
            } else {
                item10 = cachedValue2;
            }
            MainMenuOverlayUi.renderSection((String) item, (String) item2, (Function0) item10, null, text2, topEnd, false, dpSize, 0.0F, composer2, 12779904, 328);
            composer2.endNode();
            AnimatedVisibilityKt.AnimatedVisibility(columnScope, isUiState(state2), null, ComposeInteraction.fadeIn(ComposeInteraction.tween(160, 0, null, 6), 0.0F, 2).plus(ComposeUiReflectBridge.EnterExitTransitionKt_scaleIn_L8ZKh_E(ComposeInteraction.tween(200, 0, EasingKt.getFastOutSlowInEasing(), 2), 0.92F, TransformOriginKt.TransformOrigin(1.0F, 0.0F))), ComposeInteraction.fadeOut(ComposeInteraction.tween(120, 0, null, 6), 0.0F, 2).plus(ComposeUiReflectBridge.EnterExitTransitionKt_scaleOut_L8ZKh_E(ComposeInteraction.tween(120, 0, null, 6), 0.95F, TransformOriginKt.TransformOrigin(1.0F, 0.0F))), null, CustomBackgroundSettingsUi.OverlayComposableSlot.INSTANCE.getOverlayContentSlot(), composer2, 1572864 | 14 & index2, 18);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomBackgroundSettingsUi.renderContent(captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(876711233);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                BooleanSettingState booleanSettingState = new BooleanSettingState(ClientGeneralSettings.INSTANCE.getCustomBackgroundEnabled());
                composer2.updateRememberedValue(booleanSettingState);
                item = booleanSettingState;
            } else {
                item = obj;
            }
            BooleanSettingState booleanSettingState2 = (BooleanSettingState) item;
            item = ComposeStateUtils.remember(composer2, () -> new StringSettingState(ClientGeneralSettings.INSTANCE.getCustomBackgroundSource2()));
            StringSettingState stringSettingState2 = (StringSettingState) item;
            item = ComposeStateUtils.remember(composer2, () -> new BooleanSettingState(ClientGeneralSettings.INSTANCE.getCustomBackgroundBlur()));
            BooleanSettingState booleanSettingState4 = (BooleanSettingState) item;
            item = ComposeStateUtils.remember(composer2, () -> new DurationSettingDescriptor(ClientGeneralSettings.INSTANCE.getCustomBackgroundDim2()));
            DurationSettingDescriptor durationSettingDescriptor2 = (DurationSettingDescriptor) item;
            obj = booleanSettingState2.observeAsState(composer2, BooleanSettingState.COMPOSE_STABILITY);
            androidx.compose.runtime.State state = stringSettingState2.observeAsState(composer2, StringSettingState.COMPOSE_STABILITY);
            androidx.compose.runtime.State state2 = booleanSettingState4.observeAsState(composer2, BooleanSettingState.COMPOSE_STABILITY);
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            short mask = 0;
            byte sizeDp = 0;
            Object item2 = composer2.consume(localFocusManager);
            FocusManager focusManager = (FocusManager) item2;
            mask = 0;
            sizeDp = 0;
            item2 = composer2.rememberedValue();
            if (item2 == Composer.Companion.getEmpty()) {
                MutableState state3 = ComposeStateUtils.mutableStateOf(getText(state));
                composer2.updateRememberedValue(state3);
                item = state3;
            } else {
                item = item2;
            }
            MutableState state4 = (MutableState) item;
            item = getText(state);
            mask = ((composer2.changed(state)) ? (short) 1 : (short) 0);
            sizeDp = 0;
            item2 = composer2.rememberedValue();
            Object item3;
            if (((mask) == 0) && item2 != Composer.Companion.getEmpty()) {
                item3 = item2;
            } else {
                String str = (String) item;
                item3 = new CustomBackgroundSettingsUi.AsyncTask(state, state4, null);
                item = str;
                Function2 block = (Function2) item3;
                composer2.updateRememberedValue(block);
                item3 = block;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item3, composer2, 0);
            boolean matched = Objects.equals(StringsKt.trim(resolveText(state4)).toString(), getText(state));
            item = Modifier.Companion;
            mask = 360;
            sizeDp = 0;
            item = ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) mask));
            item3 = CORNER_SHAPE;
            sizeDp = 20;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            byte sizeDp2 = 4;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            long color = ThemeColors.INSTANCE.scrim(composer2, 6);
            byte sizeDp3 = 0;
            byte sizeDp4 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp3);
            sizeDp4 = 4;
            float dpSize4 = ComposeUnits.dp((float) sizeDp4);
            long val = (long) Float.floatToRawIntBits(dpSize3);
            long val2 = (long) Float.floatToRawIntBits(dpSize4);
            long val3 = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(val << 32 | val2 & 4294967295L);
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ShadowKt.dropShadow((Modifier) item, (Shape) item3, KotlinReflectBridge.newSynthetic(Shadow.class, "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V", dpSize, color, dpSize2, val3, 0.35F, 0, 32, null)), CORNER_SHAPE), ThemeColors.INSTANCE.background(composer2, 6), null, 2);
            byte sizeDp5 = 1;
            item = ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp5), ThemeColors.INSTANCE.divider(composer2, 6), CORNER_SHAPE);
            item3 = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            item3 = (MutableInteractionSource) item3;
            Object item4 = null;
            boolean matched2 = false;
            Object item5 = null;
            Object item6 = null;
            Object cachedValue = composer2.rememberedValue();
            Object item7;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item8 = null;
                Object item9 = null;
                boolean matched3 = false;
                Object item10 = null;
                MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item3;
                Modifier modifier2 = (Modifier) item;
                Function0 action = CustomBackgroundSettingsUi::resolveTarget;
                item = modifier2;
                item3 = mutableInteractionSource2;
                item4 = item10;
                matched2 = matched3;
                item5 = item9;
                item6 = item8;
                composer2.updateRememberedValue(action);
                item7 = action;
            } else {
                item7 = cachedValue;
            }
            Modifier modifier3 = ComposeInteraction.clickable((Modifier) item, (MutableInteractionSource) item3, (Indication) item4, matched2, (String) item5, (Role) item6, (Function0) item7, 28);
            byte sizeDp6 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            item2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, (Horizontal) item2, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            int index = 6 | 112 & sizeDp6 >> 6;
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            Modifier modifier5 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp7 = 16;
            byte sizeDp8 = 0;
            float dpSize5 = ComposeUnits.dp((float) sizeDp7);
            sizeDp8 = 14;
            byte sizeDp9 = 0;
            float dpSize6 = ComposeUnits.dp((float) sizeDp8);
            sizeDp9 = 14;
            byte sizeDp10 = 0;
            float dpSize7 = ComposeUnits.dp((float) sizeDp9);
            sizeDp10 = 12;
            short mask2 = 0;
            float dpSize8 = ComposeUnits.dp((float) sizeDp10);
            Modifier modifier6 = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(modifier5, dpSize5, dpSize7, dpSize6, dpSize8);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp7 = 12;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            mask2 = 432;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier6);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier8 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp11 = 2;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp11));
            byte sizeDp12 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp12 >> 3 | 112 & sizeDp12 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier8);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(14);
            long sp2 = TextUnitKt.getSp(18);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Custom Background", null, color2, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24582, 48, 129002);
            body_medium_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            sp = TextUnitKt.getSp(11);
            sp2 = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Replace the animated menu background with your own image or GIF.", null, color2, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24582, 48, 129002);
            composer2.endNode();
            boolean isStateHolder = isStateHolder((androidx.compose.runtime.State) obj);
            boolean changed = composer2.changedInstance(booleanSettingState2);
            item3 = ComposeStateUtils.remember(composer2, changed, () -> (Function1) (boolVal -> CustomBackgroundSettingsUi.resolveTarget(booleanSettingState2, ((java.lang.Boolean) boolVal).booleanValue())));
            NebulaUiPrimitives.renderSection(isStateHolder, (Function1) item3, null, false, composer2, 0, 12);
            composer2.endNode();
            AnimatedVisibilityKt.AnimatedVisibility(columnScope, isStateHolder((androidx.compose.runtime.State) obj), null, ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(null, Alignment.Companion.getTop(), false, null, 13, null).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)), ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(null, Alignment.Companion.getTop(), false, null, 13, null).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)), null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(1214572815, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> CustomBackgroundSettingsUi.renderContent(state, stringSettingState2, focusManager, matched, state4, booleanSettingState4, state2, durationSettingDescriptor2, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1600512 | 14 & index, 18);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomBackgroundSettingsUi.renderContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(CustomBackgroundManager.Contract contract, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1512119934);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(contract) : composer2.changedInstance(contract)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            CustomBackgroundManager.Contract.Failed failed = contract instanceof CustomBackgroundManager.Contract.Failed ? (CustomBackgroundManager.Contract.Failed) contract : null;
            CustomBackgroundManager.Contract contract2;
            if (contract instanceof CustomBackgroundManager.Contract.Failed) {
                contract2 = failed;
            } else {
                contract2 = Objects.equals(contract, CustomBackgroundManager.Contract.Loading.INSTANCE) ? contract : null;
            }
            CustomBackgroundManager.Contract contract3 = contract2;
            AnimatedVisibilityKt.AnimatedVisibility(contract3 != null, null, ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(null, null, false, null, 15, null).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)), ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(null, null, false, null, 15, null).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)), null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-1280930650, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> CustomBackgroundSettingsUi.renderContentAlt(contract3, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 200064, 18);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomBackgroundSettingsUi.renderContentExtra(contract, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    private static final void renderSection(String str, String str2, Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-208641608);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(block) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 16;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 10;
            Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 12;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            renderSection(str, str2, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 14 & index | 112 & index, 0);
            block.invoke(composer2, 14 & index >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomBackgroundSettingsUi.renderContent(str, str2, block, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(String str, String str2, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(335434500);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            byte sizeDp = 1;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            int index2 = 48 | 14 & index >> 6;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(17);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index, 48, 129002);
            body_medium_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            sp = TextUnitKt.getSp(11);
            sp2 = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index >> 3, 48, 129002);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomBackgroundSettingsUi.renderContent(str, str2, captured2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final boolean isUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    private static final void resetUiState(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final String getText(androidx.compose.runtime.State state) {
        return (String) state.getValue();
    }

    private static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    private static final void resetUiStateAlt(MutableState state, String str) {
        state.setValue(str);
    }

    private static final void processTarget(StringSettingState stringSettingState, FocusManager focusManager, MutableState state, androidx.compose.runtime.State state2) {
        String str = StringsKt.trim(resolveText(state)).toString();
        if (!Objects.equals(str, getText(state2))) {
            stringSettingState.updateValue(str);
        } else {
            ClientGeneralSettings.INSTANCE.updateState();
        }
        ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
    }

    private static final CustomBackgroundManager.Contract resolveUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (CustomBackgroundManager.Contract) state2.getValue();
    }

    private static final void resetUiStateExtra(MutableState state, CustomBackgroundManager.Contract contract) {
        state.setValue(contract);
    }

    private static final float getFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final DisposableEffectResult createDisposableEffectResult(MutableState state, DisposableEffectScope disposableEffectScope) {
        return new CustomBackgroundSettingsUi.Holder(state);
    }

    public static final Unit resolveUiStatePrimary(MutableState state) {
        resetUiState(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateSecondary(MutableState state) {
        resetUiState(state, !isUiState(state));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget() {
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget(BooleanSettingState booleanSettingState, boolean flag) {
        booleanSettingState.updateValue(Boolean.valueOf(flag));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        resetUiStateAlt(state, StringsKt.take(str, ClientGeneralSettings.INSTANCE.getCustomBackgroundSource2().getMaxLength()));
        return Unit.INSTANCE;
    }

    public static final Unit openNebulaSettings(MutableState state) {
        resetUiState(state, false);
        zip.nebula.client.util.player.MinecraftAccessor.getInstance().gui.setScreen(zip.nebula.client.ui.screen.ClientGuiScreen.INSTANCE);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimary() {
        java.io.File dir = NebulaClient.INSTANCE.getConfigDir();
        if (dir != null && !dir.exists()) {
            dir.mkdirs();
        }
        try {
            if (Util.getPlatform() == Util.OS.LINUX && dir != null) {
                new ProcessBuilder("xdg-open", dir.getAbsolutePath()).start();
            } else {
                Util.getPlatform().openFile(dir);
            }
        } catch (Throwable t) {
            try {
                Util.getPlatform().openFile(dir);
            } catch (Throwable ignored) {
                NebulaClient.LOGGER.warn("Failed to open Nebula config directory {}", dir, t);
            }
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimary(BooleanSettingState booleanSettingState, boolean flag) {
        booleanSettingState.updateValue(Boolean.valueOf(flag));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(BooleanSettingState booleanSettingState, androidx.compose.runtime.State state, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean isStateHolderPrimary = isStateHolderPrimary(state);
            boolean flag = composer.changedInstance(booleanSettingState);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> (Function1) (boolVal -> CustomBackgroundSettingsUi.resolveTargetPrimary(booleanSettingState, ((java.lang.Boolean) boolVal).booleanValue())));
            NebulaUiPrimitives.renderSection(isStateHolderPrimary, (Function1) remembered, null, false, composer, 0, 12);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(androidx.compose.runtime.State state, StringSettingState stringSettingState, FocusManager focusManager, boolean flag, MutableState state2, BooleanSettingState booleanSettingState, androidx.compose.runtime.State state3, DurationSettingDescriptor durationSettingDescriptor, AnimatedVisibilityScope animatedVisibilityScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            byte sizeDp = 0;
            Modifier Companion = Modifier.Companion;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp2 = 16;
            byte sizeDp3 = 0;
            Modifier modifier2 = ComposeLayout.paddingAll(Companion2, ComposeUnits.dp((float) sizeDp2));
            sizeDp3 = 12;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 54;
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            int index = 112 & sizeDp4 << 3;
            int index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier2);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            byte sizeDp5 = 6;
            Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            byte sizeDp6 = 48;
            Modifier Companion3 = Modifier.Companion;
            Horizontal start3 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical2, start3, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion3);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp7 = 6;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
            short mask = 432;
            Modifier Companion4 = Modifier.Companion;
            MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            int index3 = 112 & mask << 3;
            int index4 = 896 & index3 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, Companion4);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String text = resolveText(state2);
            Modifier modifier6 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            String text2 = text;
            boolean matched = false;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                item = ((kotlin.jvm.functions.Function1) str -> CustomBackgroundSettingsUi.resolveUiState(state2, (java.lang.String) str));
                text2 = text;
                Function1 callback = (Function1) item;
                composer2.updateRememberedValue(callback);
                item = callback;
            } else {
                item = obj;
            }
            item = (Function1) item;
            Object modifier7 = modifier6;
            String text3 = "Image URL or file path";
            String text4 = "image";
            boolean matched2 = false;
            boolean matched3 = false;
            Object item2 = null;
            byte sizeDp8 = 0;
            Object item3 = null;
            Object item4 = null;
            Object item5 = null;
            Object item6 = null;
            matched = composer2.changed(state) | composer2.changedInstance(stringSettingState) | composer2.changedInstance(focusManager);
            obj = composer2.rememberedValue();
            Object item7;
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item7 = obj;
            } else {
                Object item8 = null;
                Object item9 = null;
                Object item10 = null;
                Object item11 = null;
                byte sizeDp9 = 0;
                Object item12 = null;
                boolean matched4 = false;
                boolean matched5 = false;
                String text5 = "image";
                String text6 = "Image URL or file path";
                Function1 callback2 = (Function1) item;
                String text7 = text2;
                KFunction applySourceRef2 = new CustomBackgroundSettingsUi.ApplySourceRef2(stringSettingState, focusManager, state2, state);
                text2 = text7;
                item = callback2;
                modifier7 = modifier6;
                text3 = text6;
                text4 = text5;
                matched2 = matched5;
                matched3 = matched4;
                item2 = item12;
                sizeDp8 = sizeDp9;
                item3 = item11;
                item4 = item10;
                item5 = item9;
                item6 = item8;
                composer2.updateRememberedValue(applySourceRef2);
                item7 = applySourceRef2;
            }
            NebulaUiPrimitives.renderSection(text2, (Function1) item, ((Modifier) modifier7), text3, text4, matched2, matched3, (TextStyle) item2, sizeDp8, (KeyboardOptions) item3, (VisualTransformation) item4, (FocusRequester) item5, (Function2) item6, (Function0) item7, composer2, 27696, 0, 8160);
            text = flag ? "refresh-cw" : "check";
            String text8 = flag ? "Reload background" : "Apply source";
            boolean matched6 = !flag;
            matched = !StringsKt.isBlank(resolveText(state2));
            String text9 = text;
            item = text8;
            boolean matched7 = composer2.changed(state) | composer2.changedInstance(stringSettingState) | composer2.changedInstance(focusManager);
            Object cachedValue = composer2.rememberedValue();
            if (!matched7 && cachedValue != Composer.Companion.getEmpty()) {
                modifier7 = cachedValue;
            } else {
                Object applySourceRef = new CustomBackgroundSettingsUi.ApplySourceRef(stringSettingState, focusManager, state2, state);
                text9 = text;
                item = text8;
                composer2.updateRememberedValue(applySourceRef);
                modifier7 = ((applySourceRef));
            }
            NebulaUiPrimitives.renderSectionAlt(text9, (String) item, (Function0) modifier7, null, matched, false, matched6, 0.0F, 0.0F, composer2, 0, 424);
            composer2.endNode();
            centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp7 = 8;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
            mask = 432;
            Modifier Companion5 = Modifier.Companion;
            measurePolicy4 = RowKt.rowMeasurePolicy(horizontal2, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            index3 = 112 & mask << 3;
            index4 = 896 & index3 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, Companion5);
            rowScope = RowScopeInstance.INSTANCE;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            long sp = TextUnitKt.getSp(11);
            long sp2 = TextUnitKt.getSp(14);
            Modifier modifier8 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("A URL, an absolute path, or a file in .minecraft/Nebula.", modifier8, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_style, composer2, 24582, 48, 129000);
            ButtonStyleVariant Ghost = ButtonStyleVariant.Ghost;
            String text10 = "Open folder";
            Object cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                String text11 = "Open folder";
                item = ((kotlin.jvm.functions.Function0) CustomBackgroundSettingsUi::resolveTargetPrimary);
                text10 = text11;
                Function0 action = (Function0) item;
                composer2.updateRememberedValue(action);
                item = action;
            } else {
                item = cachedValue2;
            }
            NebulaUiPrimitives.renderSection(text10, (Function0) item, null, "folder-open", Ghost, false, composer2, 27702, 36);
            composer2.endNode();
            renderSection(CustomBackgroundManager.INSTANCE.getStatePrimary(), composer2, 0);
            composer2.endNode();
            composer2.endNode();
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            renderSection("Blur", "Soften the image behind menus", ComposableLambdaKt.rememberComposableLambda(-523119939, true, ((kotlin.jvm.functions.Function2) (composer, number) -> CustomBackgroundSettingsUi.renderContent(booleanSettingState, state3, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 438);
            sizeDp2 = 16;
            byte sizeDp10 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 16;
            sizeDp10 = 0;
            NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float) sizeDp2), composer2, 54, 0);
            Companion2 = Modifier.Companion;
            sizeDp2 = 16;
            sizeDp10 = 0;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 10;
            sizeDp10 = 0;
            Modifier modifier9 = ComposeLayout.paddingHV(Companion2, dpSize2, ComposeUnits.dp((float) sizeDp2));
            sizeDp10 = 6;
            Vertical vertical3 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp10));
            sizeDp4 = 54;
            Horizontal start4 = Alignment.Companion.getStart();
            measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical3, start4, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            index = 112 & sizeDp4 << 3;
            index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier9);
            columnScope = ColumnScopeInstance.INSTANCE;
            renderSection("Dim", "Darken the image for readability", null, composer2, 54, 4);
            NumberInputWidget.renderSection(durationSettingDescriptor, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), composer2, 48 | DurationSettingDescriptor.STABILITY_FLAGS, 0);
            composer2.endNode();
            Companion2 = Modifier.Companion;
            sizeDp2 = 4;
            SpacerKt.Spacer(ComposeLayout.height(Companion2, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveFactor(float floatVal, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(floatVal);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(CustomBackgroundManager.Contract contract, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Object remembered = ComposeStateUtils.remember(composer, () -> ComposeStateUtils.mutableStateOf(contract));
            MutableState state2 = (MutableState) remembered;
            if (contract != null) {
                resetUiStateExtra(state2, contract);
            }
            CustomBackgroundManager.Contract contract2 = resolveUiState(state2);
            CustomBackgroundManager.Contract.Failed failed = contract2 instanceof CustomBackgroundManager.Contract.Failed ? (CustomBackgroundManager.Contract.Failed) contract2 : null;
            long val;
            if (failed != null) {
                composer.startReplaceGroup(1681267916);
                long color = ThemeColors.INSTANCE.error(composer, 6);
                composer.endReplaceGroup();
                val = color;
            } else {
                composer.startReplaceGroup(1681268691);
                long color2 = ThemeColors.INSTANCE.onSurface(composer, 6);
                composer.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            float amount;
            if (failed == null) {
                composer.startReplaceGroup(579781174);
                InfiniteTransition infiniteTransition = InfiniteTransitionKt.rememberInfiniteTransition(null, composer, 0, 1);
                androidx.compose.runtime.State state3 = InfiniteTransitionKt.animateFloat(infiniteTransition, 1.0F, 0.4F, ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(ComposeInteraction.tween(600, 0, null, 6), RepeatMode.Reverse, 0L, 4, null), null, composer, 432 | InfiniteTransition.$stable | InfiniteRepeatableSpec.$stable << 9, 8);
                float factor = getFactor(state3);
                composer.endReplaceGroup();
                amount = factor;
            } else {
                composer.startReplaceGroup(1645330680);
                composer.endReplaceGroup();
                amount = 1.0F;
            }
            float amount2 = amount;
            remembered = Modifier.Companion;
            boolean flag = composer.changed(amount2);
            byte sizeDp = 0;
            Object cachedValue = composer.rememberedValue();
            Object item;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Modifier modifier = (Modifier) remembered;
                item = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> CustomBackgroundSettingsUi.resolveFactor(amount2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                remembered = modifier;
                Function1 callback = (Function1) item;
                composer.updateRememberedValue(callback);
                item = callback;
            }
            Modifier modifier2 = GraphicsLayerModifierKt.graphicsLayer((Modifier) remembered, (Function1) item);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp = 6;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            cachedValue = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy((androidx.compose.foundation.layout.Arrangement.Horizontal) cachedValue, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            label53: {
                Painter painter = ComposeImageResources.rememberIconPainter(failed != null ? "alert-triangle" : "refresh-cw", composer, 0);
                remembered = Modifier.Companion;
                byte sizeDp2 = 12;
                Modifier modifier4 = ComposeLayout.size((Modifier) remembered, ComposeUnits.dp((float) sizeDp2));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier4, val2, composer, 432 | Painter.$stable, 0);
                if (failed != null) {
                    remembered = failed.getMessage();
                    if (remembered != null) {
                        break label53;
                    }
                }
                remembered = "Loading background...";
            }
            String str = (String) remembered;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(11);
            long sp2 = TextUnitKt.getSp(14);
            int index = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val2, null, sp, null, null, null, 0L, null, null, sp2, index, false, 2, 0, null, body_style, composer, 24576, 25008, 108522);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(CustomBackgroundManager.Contract contract, int idx, Composer composer, int changed) {
        renderSection(contract, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String str, String str2, Function2 block, int idx, Composer composer, int changed) {
        renderSection(str, str2, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String str, String str2, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(str, str2, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final void renderSectionPrimary(Composer composer, int idx) {
        renderSection(composer, idx);
    }

    public static final void processUiState(MutableState state, String str) {
        resetUiStateAlt(state, str);
    }

    public static final String resolveTextAlt(androidx.compose.runtime.State state) {
        return getText(state);
    }

    public static final void processUiStateAlt(MutableState state, boolean flag) {
        resetUiState(state, flag);
    }

    public static final void processTargetPrimary(StringSettingState stringSettingState, FocusManager focusManager, MutableState state, androidx.compose.runtime.State state2) {
        processTarget(stringSettingState, focusManager, state, state2);
    }

    static {
        byte byteVal = 12;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
    }

    public static final class ApplySourceRef extends FunctionReferenceImpl implements Function0 {

        public final StringSettingState clientClass;

        public final FocusManager focusManager;

        public final MutableState uiState;

        public final androidx.compose.runtime.State stateHolder;

        public ApplySourceRef(StringSettingState clientClass2, FocusManager focusManager2, MutableState uiState2, androidx.compose.runtime.State stateHolder2) {
            super(0, Kotlin.class, "applySource", "CustomBackgroundPanel$applySource(Lzip/nebula/client/ui/widget/StringSettingState;Landroidx/compose/ui/focus/FocusManager;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/State;)V", 0);
            this.clientClass = clientClass2;
            this.focusManager = focusManager2;
            this.uiState = uiState2;
            this.stateHolder = stateHolder2;
        }

        public final void processTarget() {
            CustomBackgroundSettingsUi.processTargetPrimary(this.clientClass, this.focusManager, this.uiState, this.stateHolder);
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final androidx.compose.runtime.State stateHolder;

        public final MutableState uiState;

        public AsyncTask(androidx.compose.runtime.State stateHolder2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.stateHolder = stateHolder2;
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    CustomBackgroundSettingsUi.processUiState(this.uiState, CustomBackgroundSettingsUi.resolveTextAlt(this.stateHolder));
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new CustomBackgroundSettingsUi.AsyncTask(this.stateHolder, this.uiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((CustomBackgroundSettingsUi.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ApplySourceRef2 extends FunctionReferenceImpl implements Function0 {

        public final StringSettingState clientClass;

        public final FocusManager focusManager;

        public final MutableState uiState;

        public final androidx.compose.runtime.State stateHolder;

        public ApplySourceRef2(StringSettingState clientClass2, FocusManager focusManager2, MutableState uiState2, androidx.compose.runtime.State stateHolder2) {
            super(0, Kotlin.class, "applySource", "CustomBackgroundPanel$applySource(Lzip/nebula/client/ui/widget/StringSettingState;Landroidx/compose/ui/focus/FocusManager;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/State;)V", 0);
            this.clientClass = clientClass2;
            this.focusManager = focusManager2;
            this.uiState = uiState2;
            this.stateHolder = stateHolder2;
        }

        public final void processTarget() {
            CustomBackgroundSettingsUi.processTargetPrimary(this.clientClass, this.focusManager, this.uiState, this.stateHolder);
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class Holder implements DisposableEffectResult {

        public final MutableState uiState;

        public Holder(MutableState uiState2) {
            this.uiState = uiState2;
        }

        @Override
        public void dispose() {
            CustomBackgroundSettingsUi.processUiStateAlt(this.uiState, false);
        }
    }

   public final static class OverlayComposableSlot {
      public static final CustomBackgroundSettingsUi.OverlayComposableSlot INSTANCE = new CustomBackgroundSettingsUi.OverlayComposableSlot();
      public static Function3 overlayContentSlot = ComposableLambdaKt.composableLambdaInstance(964270563, false, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> CustomBackgroundSettingsUi.OverlayComposableSlot.renderOverlayContent((androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getOverlayContentSlot() {
         return overlayContentSlot;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderOverlayContent(AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            CustomBackgroundSettingsUi.renderSectionPrimary(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
