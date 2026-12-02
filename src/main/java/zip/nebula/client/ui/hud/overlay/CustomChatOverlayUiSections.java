package zip.nebula.client.ui.hud.overlay;

import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.animation.core.Transition;
import androidx.compose.animation.core.Transition.Segment;
import androidx.compose.animation.core.TransitionKt;
import androidx.compose.animation.core.TwoWayConverter;
import androidx.compose.animation.core.VectorConvertersKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.runtime.snapshots.Snapshot.Companion;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnPlacedModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.AnnotatedString;
import androidx.compose.ui.text.TextLayoutResult;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.Density;
import java.util.Collection;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FloatCompanionObject;
import zip.nebula.client.feature.visuals.hud.ChatChannelTab;
import zip.nebula.client.feature.visuals.hud.ChatLook;
import zip.nebula.client.feature.visuals.hud.ChatTextLayoutCache;
import zip.nebula.client.feature.visuals.hud.CustomChatFeature;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.MinecraftTextRenderer;
import zip.nebula.client.ui.text.DynamicTextContext;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.text.TextRun;

/** Extracted helper routines for {@link CustomChatOverlayUi}. */
final class CustomChatOverlayUiSections {

    private CustomChatOverlayUiSections() {
    }

    private static int dirtyFlag(Composer composer, int flags, int stabilityMask, Object value, int trueBit, int falseBit) {
        boolean changed = (flags & stabilityMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    private static boolean hasAnyDynamicEffect(Iterable runs) {
        if (runs instanceof Collection && ((Collection) runs).isEmpty()) {
            return false;
        }
        for (Object item : runs) {
            TextRun run = (TextRun) item;
            if (run.getEffect() != null) {
                return true;
            }
        }
        return false;
    }

    static void renderSectionAlt(ChatLook chatLook, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1451714254);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, chatLook, 4, 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Object remembered = composer2.rememberedValue();
            if (remembered == Composer.Companion.getEmpty()) {
                remembered = new MutableTransitionState(false);
                composer2.updateRememberedValue(remembered);
            }
            MutableTransitionState transitionState = (MutableTransitionState) remembered;
            boolean stateChanged = composer2.changedInstance(transitionState);
            Object cachedSideEffect = composer2.rememberedValue();
            Function0 updateTargetAction;
            if (!stateChanged && cachedSideEffect != Composer.Companion.getEmpty()) {
                updateTargetAction = (Function0) cachedSideEffect;
            } else {
                updateTargetAction = () ->
                    CustomChatOverlayUi.resolveMutableTransitionState(transitionState, CustomChatFeature.INSTANCE);
                composer2.updateRememberedValue(updateTargetAction);
            }
            EffectsKt.SideEffect(updateTargetAction, composer2, 0);
            if (!CustomChatFeature.INSTANCE.isUiStateActive()
                && !(Boolean) transitionState.getCurrentState()
                && transitionState.isIdle()) {
                ScopeUpdateScope earlyScope = composer2.endRestartGroup();
                if (earlyScope != null) {
                    earlyScope.updateScope((Function2) (composer, number) -> CustomChatOverlayUi.renderContentAlt(
                        chatLook, idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }
            Transition transition = TransitionKt.rememberTransition(
                transitionState, "ChatFilterMenu", composer2, 48 | MutableTransitionState.$stable, 0
            );
            Function3 specFactory = (segment, composer, number) -> CustomChatOverlayUi.rememberUiValue(
                (Segment) segment, (Composer) composer, KotlinReflectBridge.unboxInt(number)
            );
            short mask = 384;
            TwoWayConverter vectorConverter = VectorConvertersKt.getVectorConverter(FloatCompanionObject.INSTANCE);
            int animFlags = 14 & mask | 896 & mask << 3 | 7168 & mask << 3 | 57344 & mask << 3;
            Object currentStateVal;
            if (transition.isSeeking()) {
                composer2.startReplaceGroup(1666827533);
                composer2.endReplaceGroup();
                currentStateVal = transition.getCurrentState();
            } else {
                composer2.startReplaceGroup(1666573488);
                boolean transDirty = ((animFlags & 14 ^ 6) > 4 && composer2.changed(transition)) || (animFlags & 6) == 4;
                Object cachedCurrent = composer2.rememberedValue();
                if (!transDirty && cachedCurrent != Composer.Companion.getEmpty()) {
                    currentStateVal = cachedCurrent;
                } else {
                    Companion snapshotCompanion = Snapshot.Companion;
                    Snapshot threadSnapshot = snapshotCompanion.getCurrentThreadSnapshot();
                    Function1 readObs = threadSnapshot != null ? threadSnapshot.getReadObserver() : null;
                    Snapshot nonObs = snapshotCompanion.makeCurrentNonObservable(threadSnapshot);
                    try {
                        currentStateVal = transition.getCurrentState();
                    } finally {
                        snapshotCompanion.restoreNonObservable(threadSnapshot, nonObs, readObs);
                    }
                    composer2.updateRememberedValue(currentStateVal);
                }
                composer2.endReplaceGroup();
            }
            composer2.startReplaceGroup(-1148052245);
            Float initialFloat = ((Boolean) currentStateVal) ? 1.0F : 0.0F;
            composer2.endReplaceGroup();
            boolean transDirty2 = ((animFlags & 14 ^ 6) > 4 && composer2.changed(transition)) || (animFlags & 6) == 4;
            Object cachedTargetState = composer2.rememberedValue();
            State targetDerived;
            if (!transDirty2 && cachedTargetState != Composer.Companion.getEmpty()) {
                targetDerived = (State) cachedTargetState;
            } else {
                targetDerived = SnapshotStateKt.derivedStateOf(new CustomChatOverlayUi.AlternateHolder(transition));
                composer2.updateRememberedValue(targetDerived);
            }
            composer2.startReplaceGroup(-1148052245);
            Float targetFloat = ((Boolean) targetDerived.getValue()) ? 1.0F : 0.0F;
            composer2.endReplaceGroup();
            Object cachedSegmentState = composer2.rememberedValue();
            State segmentDerived;
            if (!transDirty2 && cachedSegmentState != Composer.Companion.getEmpty()) {
                segmentDerived = (State) cachedSegmentState;
            } else {
                segmentDerived = SnapshotStateKt.derivedStateOf(new CustomChatOverlayUi.Holder(transition));
                composer2.updateRememberedValue(segmentDerived);
            }
            FiniteAnimationSpec animSpec = (FiniteAnimationSpec) specFactory.invoke(
                segmentDerived.getValue(), composer2, 112 & animFlags >> 3
            );
            State progressAnim = TransitionKt.createTransitionAnimation(
                transition, initialFloat, targetFloat, animSpec, vectorConverter, "ChatFilterMenuProgress",
                composer2, 14 & animFlags | 57344 & animFlags << 9 | 458752 & animFlags << 6
            );
            Object cachedPlacement = composer2.rememberedValue();
            if (cachedPlacement == Composer.Companion.getEmpty()) {
                cachedPlacement = new CustomChatOverlayUi.PopupPlacementState();
                composer2.updateRememberedValue(cachedPlacement);
            }
            CustomChatOverlayUi.PopupPlacementState placementState =
                (CustomChatOverlayUi.PopupPlacementState) cachedPlacement;
            Modifier layoutMod = CustomChatOverlayUi.resolveModifier(Modifier.Companion, placementState);
            boolean layerDirty = composer2.changed(progressAnim) | composer2.changedInstance(placementState);
            Object cachedLayer = composer2.rememberedValue();
            Function1 layerBlock;
            if (!layerDirty && cachedLayer != Composer.Companion.getEmpty()) {
                layerBlock = (Function1) cachedLayer;
            } else {
                final State capProgress = progressAnim;
                layerBlock = scope ->
                    CustomChatOverlayUi.resolveTarget(placementState, capProgress, (GraphicsLayerScope) scope);
                composer2.updateRememberedValue(layerBlock);
            }
            Modifier layeredMod = GraphicsLayerModifierKt.graphicsLayer(layoutMod, layerBlock);
            Object cachedPlaced = composer2.rememberedValue();
            if (cachedPlaced == Composer.Companion.getEmpty()) {
                cachedPlaced = (Function1) coords ->
                    CustomChatOverlayUi.resolveCustomChatFeatureSecondary(CustomChatFeature.INSTANCE, (LayoutCoordinates) coords);
                composer2.updateRememberedValue(cachedPlaced);
            }
            Modifier menuMod = ComposeLayout.paddingAll(
                ClipKt.clip(
                    CustomChatOverlayUi.rememberUiValue(
                        IntrinsicKt.width(
                            OnPlacedModifierKt.onPlaced(layeredMod, (Function1) cachedPlaced), IntrinsicSize.Max
                        ),
                        chatLook, composer2, ChatLook.COUNT << 3 | 112 & index << 3
                    ),
                    CustomChatOverlayUi.CORNER_SHAPE
                ),
                ComposeUnits.dp(2.0F)
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, menuMod);
            composer2.startReplaceGroup(280949684);
            for (ChatChannelTab tab : (Iterable<ChatChannelTab>) ChatChannelTab.getEntries()) {
                CustomChatOverlayUi.renderSectionAlt(
                    tab, tab == CustomChatFeature.INSTANCE.getUiStateSecondary(), composer2, 0
                );
            }
            composer2.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> CustomChatOverlayUi.renderContentPrimary(
                chatLook, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSectionSecondary(ChatTextLayoutCache cache, TextStyle textStyle, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1625324125);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, cache, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(textStyle) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Density density = (Density) composer2.consume(CompositionLocalsKt.getLocalDensity());
            long defaultColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
            boolean cacheValDirty = (index & 14) == 4 || ((index & 8) != 0 && composer2.changed(cache));
            boolean rendererDirty = cacheValDirty | composer2.changed(density);
            Object cachedRenderer = composer2.rememberedValue();
            MinecraftTextRenderer textRenderer;
            if (!rendererDirty && cachedRenderer != Composer.Companion.getEmpty()) {
                textRenderer = (MinecraftTextRenderer) cachedRenderer;
            } else {
                textRenderer = new MinecraftTextRenderer(
                    cache.getItemsPrimary(),
                    ComposeUnits.dp(1.0F),
                    density,
                    false,
                    (Function1) textRun -> CustomChatOverlayUi.resolveCount((TextRun) textRun),
                    null
                );
                composer2.updateRememberedValue(textRenderer);
            }
            Object cachedHasEffect = composer2.rememberedValue();
            boolean hasEffect;
            if (!cacheValDirty && cachedHasEffect != Composer.Companion.getEmpty()) {
                hasEffect = (Boolean) cachedHasEffect;
            } else {
                hasEffect = hasAnyDynamicEffect(cache.getItemsPrimary());
                composer2.updateRememberedValue(hasEffect);
            }
            long effectTick = hasEffect ? CustomChatFeature.INSTANCE.getMutableLongState() : 0L;
            boolean stringDirty = composer2.changed(textRenderer)
                | composer2.changed(defaultColor)
                | composer2.changed(effectTick);
            Object cachedAnnotated = composer2.rememberedValue();
            AnnotatedString annotatedString;
            if (!stringDirty && cachedAnnotated != Composer.Companion.getEmpty()) {
                annotatedString = (AnnotatedString) cachedAnnotated;
            } else {
                DynamicTextContext dynamicCtx = hasEffect ? new DynamicTextContext(effectTick) : null;
                Function2 inlineResolver = textRenderer.getLookupMap().isEmpty()
                    ? null
                    : (Function2) (run, idxArg) ->
                        textRenderer.resolveLabelForTextRun((TextRun) run, KotlinReflectBridge.unboxInt(idxArg));
                annotatedString = zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer.toAnnotatedString(
                    cache.getItemsPrimary(),
                    FontWeight.Companion.getSemiBold(),
                    inlineResolver,
                    new CustomChatOverlayUi.StateData(dynamicCtx, defaultColor)
                );
                composer2.updateRememberedValue(annotatedString);
            }
            boolean cacheInstDirty = (index & 14) == 4 || ((index & 8) != 0 && composer2.changedInstance(cache));
            Object cachedDispose = composer2.rememberedValue();
            Function1 disposeCallback;
            if (!cacheInstDirty && cachedDispose != Composer.Companion.getEmpty()) {
                disposeCallback = (Function1) cachedDispose;
            } else {
                disposeCallback = scope ->
                    CustomChatOverlayUi.createDisposableEffectResult(cache, (DisposableEffectScope) scope);
                composer2.updateRememberedValue(disposeCallback);
            }
            EffectsKt.DisposableEffect(
                cache, disposeCallback, composer2, ChatTextLayoutCache.COMPOSE_STABILITY | 14 & index
            );
            Function1 onPlaced = (Function1) ComposeStateUtils.remember(
                composer2, cacheInstDirty,
                () -> (Function1) coords -> CustomChatOverlayUi.resolveTargetAlt(cache, (LayoutCoordinates) coords)
            );
            Modifier textMod = OnPlacedModifierKt.onPlaced(
                CustomChatOverlayUi.resolveModifierSecondary(Modifier.Companion, cache), onPlaced
            );
            Object cachedLayoutCb = composer2.rememberedValue();
            Function1 onTextLayout;
            if (!cacheInstDirty && cachedLayoutCb != Composer.Companion.getEmpty()) {
                onTextLayout = (Function1) cachedLayoutCb;
            } else {
                onTextLayout = layoutResult ->
                    CustomChatOverlayUi.resolveTargetExtra(cache, (TextLayoutResult) layoutResult);
                composer2.updateRememberedValue(onTextLayout);
            }
            ComposeUiReflectBridge.TextKt_Text_Z58ophY(
                annotatedString, textMod, 0L, null, 0L, null, null, null, 0L, null, null, 0L,
                0, false, 0, 0, textRenderer.getLookupMap(), onTextLayout, textStyle,
                composer2, 0, 234881024 & index << 21, 65532
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> CustomChatOverlayUi.renderContentSecondary(
                cache, textStyle, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }
}
