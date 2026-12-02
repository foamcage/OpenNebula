package zip.nebula.client.feature.dungeonutils.route.ui;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.key.KeyEvent;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.input.key.KeyInputModifierKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.RouteDropdownMenu;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class RouteEditorPickerPrimitives {
    public static final float ROW_HEIGHT_DP = ComposeUnits.dp(34.0F);
    public static final float INDEX_WIDTH_DP = ComposeUnits.dp(28.0F);
    public static final float DIVIDER_START_PADDING_DP = ComposeUnits.dp(INDEX_WIDTH_DP + ComposeUnits.dp(12.0F));
    public static final float LIST_MAX_HEIGHT_DP = ComposeUnits.dp(300.0F);

    private RouteEditorPickerPrimitives() {
    }

    public static int computeObjDirtyBit(Composer composer, Object value, int flags, int unstableMask, int changedBit, int unchangedBit) {
        boolean changed = (flags & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? changedBit : unchangedBit;
    }

    public static void renderDivider(boolean indented, Composer composer, int changedFlags) {
        composer = composer.startRestartGroup(-1178362227);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= composer.changed(indented) ? 4 : 2;
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            float startPad = indented ? DIVIDER_START_PADDING_DP : ComposeUnits.dp(0.0F);
            Modifier mod = ComposeGraphics.backgroundDefault(
                ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(
                        ComposeLayout.paddingLTRB(Modifier.Companion, startPad, 0.0F, 0.0F, 0.0F, 14), 0.0F, 1
                    ),
                    ComposeUnits.dp(1.0F)
                ),
                ThemeColors.INSTANCE.divider(composer, 6),
                null,
                2
            );
            BoxKt.Box(mod, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> recomposeDivider(
                    indented, changedFlags, (Composer) recomposeComposer, ((Number) flags).intValue()
                )
            );
        }
    }

    private static Unit recomposeDivider(boolean indented, int changedFlags, Composer composer, int flags) {
        renderDivider(indented, composer, RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1));
        return Unit.INSTANCE;
    }

    public static void renderClearAllButton(boolean enabled, Function0 onConfirmClear, Composer composer, int changedFlags) {
        composer = composer.startRestartGroup(1547079675);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= composer.changed(enabled) ? 4 : 2;
        }
        if ((changedFlags & 48) == 0) {
            dirty |= composer.changedInstance(onConfirmClear) ? 32 : 16;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            MutableState confirmState = (MutableState) ComposeStateUtils.remember(
                composer, () -> ComposeStateUtils.mutableStateOf(false)
            );
            boolean isConfirming = isConfirmArmed(confirmState);
            Function2 timeoutTask = (Function2) ComposeStateUtils.remember(
                composer, () -> new ClearConfirmResetTask(confirmState, null)
            );
            EffectsKt.LaunchedEffect(isConfirming, timeoutTask, composer, 0);

            String label = isConfirming ? "Click again to clear" : "Clear";
            boolean actionChanged = (dirty & 112) == 32;
            Object rememberedClick = composer.rememberedValue();
            if (actionChanged || rememberedClick == Composer.Companion.getEmpty()) {
                Function0 clickHandler = () -> {
                    if (isConfirmArmed(confirmState)) {
                        setConfirmArmed(confirmState, false);
                        onConfirmClear.invoke();
                    } else {
                        setConfirmArmed(confirmState, true);
                    }
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(clickHandler);
                rememberedClick = clickHandler;
            }
            RouteDropdownMenu.renderPanel(
                label,
                "trash-2",
                enabled,
                (Function0) rememberedClick,
                isConfirming,
                composer,
                48 | (896 & (dirty << 6)),
                0
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> recomposeClearAllButton(
                    enabled, onConfirmClear, changedFlags, (Composer) recomposeComposer, ((Number) flags).intValue()
                )
            );
        }
    }

    private static Unit recomposeClearAllButton(
        boolean enabled,
        Function0 onConfirmClear,
        int changedFlags,
        Composer composer,
        int flags
    ) {
        renderClearAllButton(enabled, onConfirmClear, composer, RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1));
        return Unit.INSTANCE;
    }

    public static void renderIconButton(
        String iconName,
        String contentDesc,
        boolean enabled,
        Modifier modifier,
        boolean isDanger,
        boolean highlightActive,
        Function0 onClick,
        Composer composer,
        int changedFlags,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(621503760);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= composer.changed(iconName) ? 4 : 2;
        }
        if ((changedFlags & 48) == 0) {
            dirty |= composer.changed(contentDesc) ? 32 : 16;
        }
        if ((changedFlags & 384) == 0) {
            dirty |= composer.changed(enabled) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            dirty |= 3072;
        } else if ((changedFlags & 3072) == 0) {
            dirty |= composer.changed(modifier) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((changedFlags & 24576) == 0) {
            dirty |= composer.changed(isDanger) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            dirty |= 196608;
        } else if ((changedFlags & 196608) == 0) {
            dirty |= composer.changed(highlightActive) ? 131072 : 65536;
        }
        if ((changedFlags & 1572864) == 0) {
            dirty |= composer.changedInstance(onClick) ? 1048576 : 524288;
        }
        if (composer.shouldExecute((dirty & 599187) != 599186, dirty & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 16) != 0) {
                isDanger = false;
            }
            if ((defaultFlags & 32) != 0) {
                highlightActive = false;
            }
            Object rememberedHover = composer.rememberedValue();
            if (rememberedHover == Composer.Companion.getEmpty()) {
                rememberedHover = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedHover);
            }
            MutableInteractionSource hoverSource = (MutableInteractionSource) rememberedHover;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(hoverSource, composer, 6);

            long accentColor;
            if (isDanger) {
                composer.startReplaceGroup(264671510);
                accentColor = ThemeColors.INSTANCE.error(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(264672285);
                accentColor = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
            }
            boolean isHovered = (Boolean) hoveredState.getValue();
            long targetBg = resolveIconButtonBg(enabled, isHovered, highlightActive, accentColor);
            State animatedBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetBg, null, null, null, composer, 0, 14
            );

            long targetTint;
            if (!enabled) {
                composer.startReplaceGroup(264684003);
                targetTint = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.25F);
                composer.endReplaceGroup();
            } else if (!isHovered && !highlightActive) {
                composer.startReplaceGroup(264687165);
                targetTint = ThemeColors.INSTANCE.onSurface(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(264685910);
                composer.endReplaceGroup();
                targetTint = accentColor;
            }
            State animatedTint = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetTint, null, null, null, composer, 0, 14
            );

            PointerIcon cursor = enabled ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault();
            Modifier btnMod = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(
                            ComposeLayout.size(modifier, ComposeUnits.dp(24.0F)),
                            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                        ),
                        ComposeGraphics.colorUnbox((Color) animatedBg.getValue()),
                        null,
                        2
                    ),
                    hoverSource,
                    null,
                    enabled,
                    null,
                    null,
                    onClick,
                    24
                ),
                cursor,
                false,
                2
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, btnMod);
            Painter painter = ComposeImageResources.rememberIconPainter(iconName, composer, 14 & dirty);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                painter,
                contentDesc,
                ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(12.0F)),
                ComposeGraphics.colorUnbox((Color) animatedTint.getValue()),
                composer,
                384 | Painter.$stable | (112 & dirty),
                0
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            final boolean capturedDanger = isDanger;
            final boolean capturedHighlight = highlightActive;
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> recomposeIconButton(
                    iconName,
                    contentDesc,
                    enabled,
                    capturedMod,
                    capturedDanger,
                    capturedHighlight,
                    onClick,
                    changedFlags,
                    defaultFlags,
                    (Composer) recomposeComposer,
                    ((Number) flags).intValue()
                )
            );
        }
    }

    private static long resolveIconButtonBg(boolean enabled, boolean isHovered, boolean highlightActive, long accentColor) {
        if (enabled && isHovered) {
            return ComposeGraphics.colorWithAlpha(accentColor, 0.14F);
        }
        if (enabled && highlightActive) {
            return ComposeGraphics.colorWithAlpha(accentColor, 0.1F);
        }
        return ComposeGraphics.colorTransparent();
    }

    private static Unit recomposeIconButton(
        String iconName,
        String contentDesc,
        boolean enabled,
        Modifier modifier,
        boolean isDanger,
        boolean highlightActive,
        Function0 onClick,
        int changedFlags,
        int defaultFlags,
        Composer composer,
        int flags
    ) {
        renderIconButton(
            iconName,
            contentDesc,
            enabled,
            modifier,
            isDanger,
            highlightActive,
            onClick,
            composer,
            RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1),
            defaultFlags
        );
        return Unit.INSTANCE;
    }

    public static Modifier onPreviewEnterKey(Modifier modifier, Function0 action) {
        return KeyInputModifierKt.onPreviewKeyEvent(modifier, new EnterKeyPreviewCallback(action));
    }

    public static List<String> moveEntry(int index, int delta, List<String> items) {
        int targetIndex = index + delta;
        if (index < 0 || index >= items.size() || targetIndex < 0 || targetIndex >= items.size()) {
            return items;
        }
        List<String> copy = CollectionsKt.toMutableList(items);
        copy.add(targetIndex, copy.remove(index));
        return copy;
    }

    public static List<String> updateOrRemoveEntry(int index, String updatedText, List<String> items) {
        if (index < 0 || index >= items.size()) {
            return items;
        }
        if (StringsKt.isBlank(updatedText)) {
            return removeEntryAt(index, items);
        }
        String trimmed = StringsKt.trim(updatedText).toString();
        List<String> copy = new ArrayList<>(items.size());
        for (int i = 0; i < items.size(); i++) {
            copy.add(i == index ? trimmed : items.get(i));
        }
        return copy;
    }

    public static List<String> removeEntryAt(int index, List<String> items) {
        if (index < 0 || index >= items.size()) {
            return items;
        }
        List<String> copy = new ArrayList<>(items.size() - 1);
        for (int i = 0; i < items.size(); i++) {
            if (i != index) {
                copy.add(items.get(i));
            }
        }
        return copy;
    }

    public static List<String> appendUniqueEntry(int maxEntries, String candidate, List<String> items) {
        if (items.size() < maxEntries && !items.contains(candidate)) {
            return CollectionsKt.plus(items, candidate);
        }
        return items;
    }

    public static boolean isConfirmArmed(MutableState state) {
        return (Boolean) state.getValue();
    }

    public static void setConfirmArmed(MutableState state, boolean armed) {
        state.setValue(armed);
    }

    public static final class ClearConfirmResetTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final MutableState uiState;

        public ClearConfirmResetTask(MutableState uiState, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState;
        }

        @Override
        public final Object invokeSuspend(Object resultObj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(resultObj);
                    if (!isConfirmArmed(this.uiState)) {
                        return Unit.INSTANCE;
                    }
                    long timeout = DurationKt.toDuration(3, DurationUnit.SECONDS);
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(timeout, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> ResultKt.throwOnFailure(resultObj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            setConfirmArmed(this.uiState, false);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object receiver, Continuation continuation) {
            return new ClearConfirmResetTask(this.uiState, continuation);
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return ((ClearConfirmResetTask) this.create(scope, (Continuation) continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class EnterKeyPreviewCallback implements Function1 {
        private final Function0 callback;

        public EnterKeyPreviewCallback(Function0 callback) {
            this.callback = callback;
        }

        private Boolean handleUnboxedEvent(Object keyEventObj) {
            boolean isKeyDown = ComposeUiReflectBridge.KeyEventType_equals_impl0(
                ComposeUiReflectBridge.KeyEvent_desktopKt_getType_ZmokQxo(keyEventObj),
                ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion)
            );
            long key = ComposeInteraction.keyEventKey(keyEventObj);
            if (isKeyDown
                && (ComposeInteraction.keyEquals(key, ComposeKeys.Enter)
                    || ComposeInteraction.keyEquals(key, ComposeKeys.NumPadEnter))) {
                this.callback.invoke();
                return true;
            }
            return false;
        }

        @Override
        public Object invoke(Object event) {
            return this.handleUnboxedEvent(ComposeUiReflectBridge.KeyEvent_unbox_impl((KeyEvent) event));
        }
    }

    public static final class AddItemDialog {
        public static final AddItemDialog INSTANCE = new AddItemDialog();

        public static Function3 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -2026343198,
            false,
            (Function3) (innerTextField, composer, flags) -> renderEntryFieldBox(
                (Function2) innerTextField, (Composer) composer, ((Number) flags).intValue()
            )
        );

        public static Function3 secondaryComposableContent = ComposableLambdaKt.composableLambdaInstance(
            554705150,
            false,
            (Function3) (animScope, composer, flags) -> renderDuplicateWarning(
                (AnimatedVisibilityScope) animScope, (Composer) composer, ((Number) flags).intValue()
            )
        );

        private AddItemDialog() {
        }

        public Function3 getComposableContent() {
            return composableContent;
        }

        public Function3 getSecondaryComposableContent() {
            return secondaryComposableContent;
        }

        @Composable
        @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
        public static Unit renderEntryFieldBox(Function2 innerTextField, Composer composer, int changedFlags) {
            int dirty = changedFlags;
            if ((changedFlags & 6) == 0) {
                dirty |= composer.changedInstance(innerTextField) ? 4 : 2;
            }
            if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
                MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenterStart(), false);
                ComposeLayoutHelpers.beginLayoutNode(
                    composer, boxPolicy, ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
                );
                innerTextField.invoke(composer, 14 & dirty);
                composer.endNode();
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static Unit renderDuplicateWarning(
            AnimatedVisibilityScope visibilityScope,
            Composer composer,
            int changedFlags
        ) {
            if (composer.shouldExecute((changedFlags & 17) != 16, changedFlags & 1)) {
                TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.7F);
                Modifier padded = ComposeLayout.paddingLTRB(
                    Modifier.Companion, 0.0F, 0.0F, ComposeUnits.dp(12.0F), 0.0F, 11
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Already in the list", padded, color, null, TextUnitKt.getSp(11), null, null, null, 0L,
                    null, null, 0L, 0, false, 0, 0, null, bodyStyle, composer, 24630, 0, 131048
                );
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
