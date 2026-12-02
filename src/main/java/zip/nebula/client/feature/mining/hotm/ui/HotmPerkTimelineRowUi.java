package zip.nebula.client.feature.mining.hotm.ui;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import zip.nebula.client.feature.mining.hotm.HotmPerkDetailPanel.TimelineEntry;
import zip.nebula.client.feature.mining.hotm.HotmPerkDetailPanel;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmSummaryCategory;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class HotmPerkTimelineRowUi {
    private HotmPerkTimelineRowUi() {
    }

    public static Unit populateLazyTimeline(
        List entries,
        HotmSummaryCategory category,
        long accentColor,
        List perkLabels,
        Function1 onPlanChanged,
        HotmPlan plan,
        LazyListState listState,
        LazyListScope scope
    ) {
        return HotmPerkTimelineItemUi.populateLazyTimeline(entries, category, accentColor, perkLabels, onPlanChanged, plan, listState, scope);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderTimelineRow(
        TimelineEntry entry,
        int displayOrder,
        String subtitleOverride,
        int minLevel,
        int maxLevel,
        long accentColor,
        boolean canMoveUp,
        boolean canMoveDown,
        Function1 onTargetLevelChanged,
        Function0 onMoveUp,
        Function0 onMoveDown,
        Function0 onDelete,
        Composer composer,
        int primaryChanged,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(-285451754);
        int dirty1 = computeRowPrimaryDirty(composer, entry, displayOrder, subtitleOverride, minLevel, maxLevel, accentColor, canMoveUp, canMoveDown, onTargetLevelChanged, onMoveUp, primaryChanged);
        int dirty2 = computeRowSecondaryDirty(composer, onMoveDown, onDelete, defaultFlags);
        if (composer.shouldExecute((dirty1 & 306783379) != 306783378 || (dirty2 & 19) != 18, dirty1 & 1)) {
            boolean keyChanged = composer.changed(entry.getKey());
            Object rememberedText = composer.rememberedValue();
            if (keyChanged || rememberedText == Composer.Companion.getEmpty()) {
                Integer initialTarget = entry.getTarget();
                String initialValue = initialTarget != null ? String.valueOf(initialTarget.intValue()) : "";
                rememberedText = ComposeStateUtils.mutableStateOf(initialValue);
                composer.updateRememberedValue(rememberedText);
            }
            MutableState textState = (MutableState) rememberedText;

            boolean focusKeyChanged = composer.changed(entry.getKey());
            Object rememberedFocus = composer.rememberedValue();
            if (focusKeyChanged || rememberedFocus == Composer.Companion.getEmpty()) {
                rememberedFocus = ComposeStateUtils.mutableStateOf(false);
                composer.updateRememberedValue(rememberedFocus);
            }
            MutableState focusedState = (MutableState) rememberedFocus;

            boolean isValidInput = isEntryInputValid(entry, readTextState(textState), minLevel, maxLevel);
            boolean syncChanged = composer.changed(focusedState) | composer.changed(textState) | (dirty1 & 14) == 4;
            Object rememberedTask = composer.rememberedValue();
            if (syncChanged || rememberedTask == Composer.Companion.getEmpty()) {
                rememberedTask = new HotmPerkTimelineItemUi.SyncTargetTextTask(entry, focusedState, textState, null);
                composer.updateRememberedValue(rememberedTask);
            }
            EffectsKt.LaunchedEffect(entry.getTarget(), Boolean.valueOf(readBooleanState(focusedState)), (Function2) rememberedTask, composer, 0);

            Modifier rowModifier = ComposeLayout.paddingLTRB(
                ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(60.0F)),
                ComposeUnits.dp(14.0F),
                0.0F,
                ComposeUnits.dp(16.0F),
                0.0F,
                10
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer, 48);
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowModifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            Modifier badgeModifier = ComposeGraphics.backgroundDefault(
                ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(28.0F)), NebulaUiPrimitives.getCORNER_SHAPE()),
                ComposeGraphics.colorWithAlpha(accentColor, 0.12F),
                null,
                2
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false), badgeModifier);
            HotmTreePlannerView.renderSectionAlt(
                String.valueOf(displayOrder),
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                accentColor,
                TextUnitKt.getSp(12),
                null,
                ComposeGraphics.textAlignBox(ComposeGraphics.textAlignCenter()),
                0,
                composer,
                3072 | (896 & (dirty1 >> 9)),
                80
            );
            composer.endNode();

            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(12.0F)), composer, 6);

            Modifier infoModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy infoPolicy = ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(1.0F)), Alignment.Companion.getStart(), composer, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer, infoPolicy, infoModifier);
            HotmTreePlannerView.renderSectionAlt(
                entry.getPerk().getLabelPrimary(),
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                ThemeColors.INSTANCE.onBackground(composer, 6),
                TextUnitKt.getSp(13),
                null,
                null,
                1,
                composer,
                1575936,
                48
            );
            String resolvedSubtitle = subtitleOverride != null ? subtitleOverride : buildDefaultSubtitle(entry.getPerk());
            HotmTreePlannerView.renderSectionAlt(
                resolvedSubtitle,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ThemeColors.INSTANCE.onSurface(composer, 6),
                TextUnitKt.getSp(12),
                null,
                null,
                1,
                composer,
                1575936,
                48
            );
            composer.endNode();

            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(12.0F)), composer, 6);

            if (entry.getTarget() == null) {
                composer.startReplaceGroup(-104068101);
                NebulaUiPrimitives.renderSection("Unlock", accentColor, null, composer, 6 | (112 & (dirty1 >> 12)), 4);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-103945372);
                MeasurePolicy levelPolicy = RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer, 54);
                ComposeLayoutHelpers.beginLayoutNode(composer, levelPolicy, Modifier.Companion);
                HotmTreePlannerView.renderSectionAlt("Level", NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer, 6), TextUnitKt.getSp(12), null, null, 0, composer, 3078, 112);

                String currentText = readTextState(textState);
                Modifier baseInputModifier = ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(60.0F));
                boolean focusCbChanged = composer.changed(focusedState)
                    | composer.changed(textState)
                    | (dirty1 & 7168) == 2048
                    | (dirty1 & 57344) == 16384
                    | (dirty1 & 14) == 4;
                Object rememberedFocusCb = composer.rememberedValue();
                if (focusCbChanged || rememberedFocusCb == Composer.Companion.getEmpty()) {
                    rememberedFocusCb = (Function1) (focusState ->
                        HotmPerkDetailPanel.resolveCount(minLevel, maxLevel, entry, focusedState, textState, (FocusState) focusState));
                    composer.updateRememberedValue(rememberedFocusCb);
                }
                Modifier inputModifier = FocusChangedModifierKt.onFocusChanged(baseInputModifier, (Function1) rememberedFocusCb);
                TextStyle inputStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                int centerAlign = ComposeGraphics.textAlignCenter();
                KeyboardOptions numberKeyboard = KotlinReflectBridge.newSynthetic(
                    KeyboardOptions.class,
                    "(ILjava/lang/Boolean;IILandroidx/compose/ui/text/input/PlatformImeOptions;Ljava/lang/Boolean;Landroidx/compose/ui/text/intl/LocaleList;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                    0,
                    null,
                    ComposeTextUnitReflectBridge.KeyboardType$Companion_getNumber_PjHm6EE(KeyboardType.Companion),
                    0,
                    null,
                    null,
                    null,
                    123,
                    null
                );
                boolean textCbChanged = composer.changed(textState)
                    | (dirty1 & 7168) == 2048
                    | (dirty1 & 57344) == 16384
                    | (dirty1 & 14) == 4
                    | (dirty1 & 234881024) == 67108864;
                Object rememberedTextCb = composer.rememberedValue();
                if (textCbChanged || rememberedTextCb == Composer.Companion.getEmpty()) {
                    rememberedTextCb = (Function1) (raw ->
                        HotmPerkDetailPanel.formatCount(minLevel, maxLevel, entry, onTargetLevelChanged, textState, (String) raw));
                    composer.updateRememberedValue(rememberedTextCb);
                }
                NebulaUiPrimitives.renderSection(
                    currentText,
                    (Function1) rememberedTextCb,
                    inputModifier,
                    null,
                    null,
                    false,
                    !isValidInput,
                    inputStyle,
                    centerAlign,
                    numberKeyboard,
                    null,
                    null,
                    null,
                    null,
                    composer,
                    805306368,
                    0,
                    15416
                );
                composer.endNode();
                composer.endReplaceGroup();
            }

            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(12.0F)), composer, 6);
            composer.startMovableGroup(-1527316471, composer.joinKey(displayOrder, canMoveUp));
            NebulaUiPrimitives.renderSectionAlt("arrow-up", "Move up", onMoveUp, null, canMoveUp, false, false, ComposeUnits.dp(28.0F), ComposeUnits.dp(14.0F), composer, 113246262 | (896 & (dirty1 >> 21)) | (57344 & (dirty1 >> 6)), 104);
            composer.endMovableGroup();

            composer.startMovableGroup(-1527311341, composer.joinKey(displayOrder, canMoveDown));
            NebulaUiPrimitives.renderSectionAlt("arrow-down", "Move down", onMoveDown, null, canMoveDown, false, false, ComposeUnits.dp(28.0F), ComposeUnits.dp(14.0F), composer, 113246262 | (896 & (dirty2 << 6)) | (57344 & (dirty1 >> 9)), 104);
            composer.endMovableGroup();

            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), composer, 6);
            composer.startMovableGroup(-1527304746, displayOrder);
            NebulaUiPrimitives.renderSectionAlt("trash-2", "Delete", onDelete, null, false, true, false, ComposeUnits.dp(28.0F), ComposeUnits.dp(14.0F), composer, 113442870 | (896 & (dirty2 << 3)), 88);
            composer.endMovableGroup();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmPerkDetailPanel.renderContent(
                    entry,
                    displayOrder,
                    subtitleOverride,
                    minLevel,
                    maxLevel,
                    accentColor,
                    canMoveUp,
                    canMoveDown,
                    onTargetLevelChanged,
                    onMoveUp,
                    onMoveDown,
                    onDelete,
                    primaryChanged,
                    defaultFlags,
                    (Composer) recomposer,
                    ((Number) changed).intValue()
                ));
        }
    }

    public static Unit handleFocusChange(
        int minLevel,
        int maxLevel,
        TimelineEntry entry,
        MutableState focusedState,
        MutableState textState,
        FocusState focusState
    ) {
        if (!focusState.getHasFocus() && readBooleanState(focusedState)) {
            Integer parsed = StringsKt.toIntOrNull(readTextState(textState));
            if (parsed == null || parsed < minLevel || parsed > maxLevel) {
                writeTextState(textState, String.valueOf(entry.getTarget().intValue()));
            }
        }
        writeBooleanState(focusedState, focusState.getHasFocus());
        return Unit.INSTANCE;
    }

    public static Unit handleLevelTextInput(
        int minLevel,
        int maxLevel,
        TimelineEntry entry,
        Function1 onTargetLevelChanged,
        MutableState textState,
        String rawInput
    ) {
        StringBuilder digits = new StringBuilder();
        for (int i = 0, len = rawInput.length(); i < len; i++) {
            char ch = rawInput.charAt(i);
            if (Character.isDigit(ch)) {
                digits.append(ch);
            }
        }
        String sanitized = StringsKt.take(digits.toString(), 3);
        writeTextState(textState, sanitized);
        Integer parsed = StringsKt.toIntOrNull(sanitized);
        if (parsed != null && minLevel <= parsed && parsed <= maxLevel && !Objects.equals(parsed, entry.getTarget())) {
            onTargetLevelChanged.invoke(parsed);
        }
        return Unit.INSTANCE;
    }

    public static String readTextState(MutableState state) {
        return (String) ((State) state).getValue();
    }

    public static void writeTextState(MutableState state, String value) {
        state.setValue(value);
    }

    public static boolean readBooleanState(MutableState state) {
        return (Boolean) ((State) state).getValue();
    }

    public static void writeBooleanState(MutableState state, boolean value) {
        state.setValue(Boolean.valueOf(value));
    }

    private static boolean isEntryInputValid(TimelineEntry entry, String currentText, int minLevel, int maxLevel) {
        if (entry.getTarget() == null) {
            return true;
        }
        Integer parsed = StringsKt.toIntOrNull(currentText);
        return parsed != null && minLevel <= parsed && parsed <= maxLevel;
    }

    private static String buildDefaultSubtitle(HotmPerkId perk) {
        String unlockKind = perk.getCountFallback() == 0 ? "Free unlock" : "Token unlock";
        return "Tier " + perk.getCount() + " \u00b7 " + unlockKind;
    }

    private static int computeRowPrimaryDirty(
        Composer composer,
        TimelineEntry entry,
        int displayOrder,
        String subtitle,
        int minLevel,
        int maxLevel,
        long accentColor,
        boolean canMoveUp,
        boolean canMoveDown,
        Function1 onLevelChanged,
        Function0 onMoveUp,
        int flags
    ) {
        int dirty = flags;
        if ((flags & 6) == 0) {
            dirty |= composer.changed(entry) ? 4 : 2;
        }
        if ((flags & 48) == 0) {
            dirty |= composer.changed(displayOrder) ? 32 : 16;
        }
        if ((flags & 384) == 0) {
            dirty |= composer.changed(subtitle) ? 256 : 128;
        }
        if ((flags & 3072) == 0) {
            dirty |= composer.changed(minLevel) ? 2048 : 1024;
        }
        if ((flags & 24576) == 0) {
            dirty |= composer.changed(maxLevel) ? 16384 : 8192;
        }
        if ((flags & 196608) == 0) {
            dirty |= composer.changed(accentColor) ? 131072 : 65536;
        }
        if ((flags & 1572864) == 0) {
            dirty |= composer.changed(canMoveUp) ? 1048576 : 524288;
        }
        if ((flags & 12582912) == 0) {
            dirty |= composer.changed(canMoveDown) ? 8388608 : 4194304;
        }
        if ((flags & 100663296) == 0) {
            dirty |= composer.changedInstance(onLevelChanged) ? 67108864 : 33554432;
        }
        if ((flags & 805306368) == 0) {
            dirty |= composer.changedInstance(onMoveUp) ? 536870912 : 268435456;
        }
        return dirty;
    }

    private static int computeRowSecondaryDirty(Composer composer, Function0 onMoveDown, Function0 onDelete, int flags) {
        int dirty = flags;
        if ((flags & 6) == 0) {
            dirty |= composer.changedInstance(onMoveDown) ? 4 : 2;
        }
        if ((flags & 48) == 0) {
            dirty |= composer.changedInstance(onDelete) ? 32 : 16;
        }
        return dirty;
    }
}
