package zip.nebula.client.ui.hud.overlay;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.animation.core.Transition;
import androidx.compose.animation.core.Transition.Segment;
import androidx.compose.animation.core.TransitionKt;
import androidx.compose.animation.core.TwoWayConverter;
import androidx.compose.animation.core.VectorConvertersKt;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.text.TextAutoSize;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.runtime.snapshots.Snapshot.Companion;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.TransformOriginKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.AlignmentLineKt;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.LayoutModifierKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.layout.OnPlacedModifierKt;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.AnnotatedString;
import androidx.compose.ui.text.TextLayoutResult;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.text.font.FontStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextDecoration;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.unit.TextUnitKt;
import androidx.compose.ui.util.MathHelpersKt;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.FloatCompanionObject;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2fStack;
import zip.nebula.client.feature.visuals.hud.ChatBoundsMetrics;
import zip.nebula.client.feature.visuals.hud.ChatChannelTab;
import zip.nebula.client.feature.visuals.hud.ChatLook;
import zip.nebula.client.feature.visuals.hud.ChatMessageEntry;
import zip.nebula.client.feature.visuals.hud.ChatTextLayoutCache;
import zip.nebula.client.feature.visuals.hud.CustomChatFeature;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.font.FontRenderStyle;
import zip.nebula.client.ui.font.MinecraftTextRenderer;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.text.DynamicTextContext;
import zip.nebula.client.ui.text.DynamicTextEffect;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.TextRun;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;

/** Extracted helper routines for {@link CustomChatOverlayUi}. */
final class CustomChatOverlayUiSections {
    private CustomChatOverlayUiSections() {}

    static void renderSectionAlt(ChatLook chatLook, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1451714254);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(chatLook) : composer2.changedInstance(chatLook)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            boolean flag = false;
            Object obj = composer2.rememberedValue();
            boolean matched = false;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableTransitionState mutableTransitionState = new MutableTransitionState(false);
                composer2.updateRememberedValue(mutableTransitionState);
                item = mutableTransitionState;
            } else {
                item = (ScopeUpdateScope) obj;
            }
            MutableTransitionState mutableTransitionState2 = (MutableTransitionState) item;
            flag = composer2.changedInstance(mutableTransitionState2);
            obj = composer2.rememberedValue();
            matched = false;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Function0 action = () -> CustomChatOverlayUi.resolveMutableTransitionState(mutableTransitionState2, CustomChatFeature.INSTANCE);
                composer2.updateRememberedValue(action);
                item = action;
            }
            EffectsKt.SideEffect((Function0) item, composer2, 0);
            if (!CustomChatFeature.INSTANCE.isUiStateActive() && !(Boolean) mutableTransitionState2.getCurrentState() && mutableTransitionState2.isIdle()) {
                item = composer2.endRestartGroup();
                if (item != null) {
                    ((androidx.compose.runtime.ScopeUpdateScope) item).updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContentAlt(chatLook, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            Transition transition = TransitionKt.rememberTransition(mutableTransitionState2, "ChatFilterMenu", composer2, 48 | MutableTransitionState.$stable, 0);
            obj = ((kotlin.jvm.functions.Function3) (segment, composer, number) -> CustomChatOverlayUi.rememberUiValue((androidx.compose.animation.core.Transition.Segment) segment, (androidx.compose.runtime.Composer) composer, KotlinReflectBridge.unboxInt(number)));
            String str = "ChatFilterMenuProgress";
            short mask = 384;
            byte sizeDp = 0;
            Transition transition2 = transition;
            TwoWayConverter vectorConverter = VectorConvertersKt.getVectorConverter(FloatCompanionObject.INSTANCE);
            int index2 = 14 & mask | 896 & mask << 3 | 7168 & mask << 3 | 57344 & mask << 3;
            if (transition.isSeeking()) {
                composer2.startReplaceGroup(1666827533);
                composer2.endReplaceGroup();
                item = (ScopeUpdateScope) transition.getCurrentState();
            } else {
                composer2.startReplaceGroup(1666573488);
                boolean matched2 = (index2 & 14 ^ 6) > 4 && composer2.changed(transition) || (index2 & 6) == 4;
                Object cachedValue = composer2.rememberedValue();
                if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                    item = (ScopeUpdateScope) cachedValue;
                } else {
                    Companion Companion = Snapshot.Companion;
                    Snapshot currentThreadSnapshot = Companion.getCurrentThreadSnapshot();
                    Function1 callback = currentThreadSnapshot != null ? currentThreadSnapshot.getReadObserver() : null;
                    Snapshot snapshot = Companion.makeCurrentNonObservable(currentThreadSnapshot);
                    Object item2;
                    try {
                        item2 = transition2.getCurrentState();
                    } finally {
                        Companion.restoreNonObservable(currentThreadSnapshot, snapshot, callback);
                    }
                    composer2.updateRememberedValue(item2);
                    item = (ScopeUpdateScope) item2;
                }
                Object item3 = item;
                composer2.endReplaceGroup();
                item = (ScopeUpdateScope) item3;
            }
            Object item4 = item;
            boolean matched3 = (Boolean) item4;
            composer2.startReplaceGroup(-1148052245);
            float amount = matched3 ? 1.0F : 0.0F;
            composer2.endReplaceGroup();
            Float amount2 = amount;
            boolean matched4 = (index2 & 14 ^ 6) > 4 && composer2.changed(transition) || (index2 & 6) == 4;
            boolean matched5 = false;
            Object cachedValue2 = composer2.rememberedValue();
            if (!matched4 && cachedValue2 != Composer.Companion.getEmpty()) {
                item = (ScopeUpdateScope) cachedValue2;
            } else {
                androidx.compose.runtime.State state = SnapshotStateKt.derivedStateOf(new CustomChatOverlayUi.AlternateHolder(transition));
                composer2.updateRememberedValue(state);
                item = state;
            }
            androidx.compose.runtime.State state2 = (androidx.compose.runtime.State) item;
            item = (ScopeUpdateScope) state2.getValue();
            matched3 = (Boolean) item;
            composer2.startReplaceGroup(-1148052245);
            amount = matched3 ? 1.0F : 0.0F;
            composer2.endReplaceGroup();
            Float amount3 = amount;
            Function3 content = (Function3) obj;
            matched5 = (index2 & 14 ^ 6) > 4 && composer2.changed(transition) || (index2 & 6) == 4;
            Object cachedValue3 = composer2.rememberedValue();
            Object item5;
            if (!matched5 && cachedValue3 != Composer.Companion.getEmpty()) {
                item5 = cachedValue3;
            } else {
                item5 = SnapshotStateKt.derivedStateOf(new CustomChatOverlayUi.Holder(transition));
                content = (Function3) obj;
                androidx.compose.runtime.State state3 = (androidx.compose.runtime.State) item5;
                composer2.updateRememberedValue(state3);
                item5 = state3;
            }
            androidx.compose.runtime.State state4 = (androidx.compose.runtime.State) item5;
            FiniteAnimationSpec finiteAnimationSpec = (FiniteAnimationSpec) content.invoke(state4.getValue(), composer2, 112 & index2 >> 3);
            state4 = TransitionKt.createTransitionAnimation(transition, amount2, amount3, finiteAnimationSpec, vectorConverter, str, composer2, 14 & index2 | 57344 & index2 << 9 | 458752 & index2 << 6);
            matched = false;
            Object cachedValue4 = composer2.rememberedValue();
            sizeDp = 0;
            if (cachedValue4 == Composer.Companion.getEmpty()) {
                CustomChatOverlayUi.PopupPlacementState popupPlacementState = new CustomChatOverlayUi.PopupPlacementState();
                composer2.updateRememberedValue(popupPlacementState);
                item = popupPlacementState;
            } else {
                item = (ScopeUpdateScope) cachedValue4;
            }
            CustomChatOverlayUi.PopupPlacementState popupPlacementState2 = (CustomChatOverlayUi.PopupPlacementState) item;
            Modifier modifier = CustomChatOverlayUi.resolveModifier(Modifier.Companion, popupPlacementState2);
            matched = composer2.changed(state4) | composer2.changedInstance(popupPlacementState2);
            Object cachedValue5 = composer2.rememberedValue();
            sizeDp = 0;
            if (!matched && cachedValue5 != Composer.Companion.getEmpty()) {
                item5 = cachedValue5;
            } else {
                Modifier modifier2 = modifier;
                final androidx.compose.runtime.State captured1 = state4;
                item5 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> CustomChatOverlayUi.resolveTarget(popupPlacementState2, captured1, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                modifier = modifier2;
                Function1 callback2 = (Function1) item5;
                composer2.updateRememberedValue(callback2);
                item5 = callback2;
            }
            Modifier modifier3 = GraphicsLayerModifierKt.graphicsLayer(modifier, (Function1) item5);
            matched = false;
            Object cachedValue6 = composer2.rememberedValue();
            sizeDp = 0;
            if (cachedValue6 == Composer.Companion.getEmpty()) {
                Modifier modifier4 = modifier3;
                item5 = ((kotlin.jvm.functions.Function1) layoutCoordinates -> CustomChatOverlayUi.resolveCustomChatFeatureSecondary(CustomChatFeature.INSTANCE, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates));
                modifier3 = modifier4;
                Function1 callback3 = (Function1) item5;
                composer2.updateRememberedValue(callback3);
                item5 = callback3;
            } else {
                item5 = cachedValue6;
            }
            Modifier modifier5 = ClipKt.clip(CustomChatOverlayUi.rememberUiValue(IntrinsicKt.width(OnPlacedModifierKt.onPlaced(modifier3, (Function1) item5), IntrinsicSize.Max), chatLook, composer2, ChatLook.COUNT << 3 | 112 & index << 3), CustomChatOverlayUi.CORNER_SHAPE);
            byte sizeDp2 = 2;
            matched = false;
            obj = ComposeLayout.paddingAll(modifier5, ComposeUnits.dp((float) sizeDp2));
            sizeDp = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            index2 = 112 & sizeDp << 3;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            Composer composer4 = composer2;
            composer2.startReplaceGroup(280949684);
            for (ChatChannelTab chatChannelTab : ((Iterable<ChatChannelTab>)(ChatChannelTab.getEntries()))) {
                CustomChatOverlayUi.renderSectionAlt(chatChannelTab, chatChannelTab == CustomChatFeature.INSTANCE.getUiStateSecondary(), composer4, 0);
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContentPrimary(chatLook, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionSecondary(ChatTextLayoutCache chatTextLayoutCache, TextStyle textStyle, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1625324125);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(chatTextLayoutCache) : composer2.changedInstance(chatTextLayoutCache)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(textStyle) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            boolean flag = false;
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            boolean matched = ((index & 14) == 4 || (index & 8) != 0 && composer2.changed(chatTextLayoutCache)) | composer2.changed(density);
            boolean matched2 = false;
            Object cachedValue = composer2.rememberedValue();
            Object item2;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                List itemsPrimary = chatTextLayoutCache.getItemsPrimary();
                byte sizeDp = 1;
                MinecraftTextRenderer minecraftTextRenderer = new MinecraftTextRenderer(itemsPrimary, ComposeUnits.dp((float) sizeDp), density, false, ((kotlin.jvm.functions.Function1) textRun -> CustomChatOverlayUi.resolveCount((TextRun) textRun)), null);
                composer2.updateRememberedValue(minecraftTextRenderer);
                item2 = minecraftTextRenderer;
            }
            MinecraftTextRenderer minecraftTextRenderer2 = (MinecraftTextRenderer) item2;
            matched2 = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(chatTextLayoutCache);
            Object cachedValue2 = composer2.rememberedValue();
            boolean matched3 = false;
            if (!matched2 && cachedValue2 != Composer.Companion.getEmpty()) {
                item2 = cachedValue2;
            } else {
                Iterable itemsPrimary2 = chatTextLayoutCache.getItemsPrimary();
                boolean matched4;
                if (itemsPrimary2 instanceof Collection && ((Collection) itemsPrimary2).isEmpty()) {
                    matched4 = false;
                } else {
                    label236: {
                        for (Object item : itemsPrimary2) {
                            TextRun textRun2 = (TextRun) item;
                            if (textRun2.getEffect() != null) {
                                matched4 = true;
                                break label236;
                            }
                        }
                        matched4 = false;
                    }
                }
                Boolean boolVal = matched4;
                composer2.updateRememberedValue(boolVal);
                item2 = boolVal;
            }
            flag = (Boolean) item2;
            long val = flag ? CustomChatFeature.INSTANCE.getMutableLongState() : 0L;
            matched3 = composer2.changed(minecraftTextRenderer2) | composer2.changed(color) | composer2.changed(val);
            boolean matched5 = false;
            Object cachedValue3 = composer2.rememberedValue();
            if (!matched3 && cachedValue3 != Composer.Companion.getEmpty()) {
                item2 = cachedValue3;
            } else {
                DynamicTextContext dynamicTextContext = flag ? new DynamicTextContext(val) : null;
                Function2 kFunction = minecraftTextRenderer2.getLookupMap().isEmpty() ? null : ((kotlin.jvm.functions.Function2) (_a0, _a1) -> ((MinecraftTextRenderer) (minecraftTextRenderer2)).resolveLabelForTextRun(((zip.nebula.client.util.text.TextRun) _a0), KotlinReflectBridge.unboxInt(_a1)));
                AnnotatedString annotatedString = zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer.toAnnotatedString(chatTextLayoutCache.getItemsPrimary(), FontWeight.Companion.getSemiBold(), kFunction, new CustomChatOverlayUi.StateData(dynamicTextContext, color));
                composer2.updateRememberedValue(annotatedString);
                item2 = annotatedString;
            }
            cachedValue = (AnnotatedString) item2;
            item2 = chatTextLayoutCache;
            matched3 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(chatTextLayoutCache);
            matched5 = false;
            cachedValue3 = composer2.rememberedValue();
            Object item3;
            if (!matched3 && cachedValue3 != Composer.Companion.getEmpty()) {
                item3 = cachedValue3;
            } else {
                item3 = ((kotlin.jvm.functions.Function1) disposableEffectScope -> CustomChatOverlayUi.createDisposableEffectResult(chatTextLayoutCache, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope));
                item2 = chatTextLayoutCache;
                Function1 callback = (Function1) item3;
                composer2.updateRememberedValue(callback);
                item3 = callback;
            }
            EffectsKt.DisposableEffect(item2, (Function1) item3, composer2, ChatTextLayoutCache.COMPOSE_STABILITY | 14 & index);
            item2 = CustomChatOverlayUi.resolveModifierSecondary(Modifier.Companion, chatTextLayoutCache);
            matched5 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(chatTextLayoutCache);
            item3 = ComposeStateUtils.remember(composer2, matched5, () -> ((kotlin.jvm.functions.Function1) layoutCoordinates -> CustomChatOverlayUi.resolveTargetAlt(chatTextLayoutCache, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates)));
            Modifier modifier2 = OnPlacedModifierKt.onPlaced((Modifier) item2, (Function1) item3);
            Map lookupMap = minecraftTextRenderer2.getLookupMap();
            item2 = cachedValue;
            item3 = modifier2;
            long val2 = 0L;
            Object item4 = null;
            long val3 = 0L;
            Object item5 = null;
            Object item6 = null;
            Object item7 = null;
            long val4 = 0L;
            Object item8 = null;
            Object item9 = null;
            long val5 = 0L;
            byte sizeDp2 = 0;
            boolean matched6 = false;
            byte sizeDp3 = 0;
            byte sizeDp4 = 0;
            Map map = lookupMap;
            boolean matched7 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(chatTextLayoutCache);
            Object cachedValue4 = composer2.rememberedValue();
            Object item10;
            if (!matched7 && cachedValue4 != Composer.Companion.getEmpty()) {
                item10 = cachedValue4;
            } else {
                byte sizeDp5 = 0;
                byte sizeDp6 = 0;
                boolean matched8 = false;
                byte sizeDp7 = 0;
                long val6 = 0L;
                Object item11 = null;
                Object item12 = null;
                long val7 = 0L;
                Object item13 = null;
                Object item14 = null;
                Object item15 = null;
                long val8 = 0L;
                Object item16 = null;
                long val9 = 0L;
                Function1 callback3 = textLayoutResult -> CustomChatOverlayUi.resolveTargetExtra(chatTextLayoutCache, (androidx.compose.ui.text.TextLayoutResult) textLayoutResult);
                item2 = cachedValue;
                item3 = modifier2;
                val2 = val9;
                item4 = item16;
                val3 = val8;
                item5 = item15;
                item6 = item14;
                item7 = item13;
                val4 = val7;
                item8 = item12;
                item9 = item11;
                val5 = val6;
                sizeDp2 = sizeDp7;
                matched6 = matched8;
                sizeDp3 = sizeDp6;
                sizeDp4 = sizeDp5;
                map = lookupMap;
                composer2.updateRememberedValue(callback3);
                item10 = callback3;
            }
            ComposeUiReflectBridge.TextKt_Text_Z58ophY((AnnotatedString) item2, (Modifier) item3, val2, (TextAutoSize) item4, val3, (FontStyle) item5, (FontWeight) item6, (FontFamily) item7, val4, (TextDecoration) item8, (TextAlign) item9, val5, sizeDp2, matched6, sizeDp3, sizeDp4, map, (Function1) item10, textStyle, composer2, 0, 234881024 & index << 21, 65532);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CustomChatOverlayUi.renderContentSecondary(chatTextLayoutCache, textStyle, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
