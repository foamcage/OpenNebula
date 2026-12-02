package zip.nebula.client.ui.widget.input;

import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextMeasurer;
import androidx.compose.ui.text.TextMeasurerHelperKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.MultiSelectSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.widget.input.dropdown.MultiSelectChipsUi;
import zip.nebula.client.ui.widget.input.dropdown.MultiSelectMenuUi;
import zip.nebula.client.ui.widget.surface.SettingRowContainer;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class MultiSelectDropdownWidget {

    public static final float FACTOR = ComposeUnits.dp(480.0F);
    public static final RoundedCornerShape CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F));
    public static final float PRIMARY_FACTOR = ComposeUnits.dp(30.0F);
    public static final float SECONDARY_FACTOR = ComposeUnits.dp(176.0F);
    public static final float ALTERNATE_FACTOR = ComposeUnits.dp(6.0F);
    public static final float FALLBACK_FACTOR = ComposeUnits.dp(300.0F);

    public static final Regex MATCH_PATTERN = new Regex("\\d+|\\D+");
    public static final Comparator<String> ENTRY_COMPARATOR = MultiSelectDropdownWidget::compareNaturalOrder;

    private MultiSelectDropdownWidget() {
    }

    public static float getALTERNATE_FACTOR() {
        return ALTERNATE_FACTOR;
    }

    public static String formatOptionLabel(String rawLabel) {
        CharSequence spaced = KotlinStdlib.replaceChar(rawLabel, '_', ' ', false, 4);
        char[] delimiters = new char[] { ' ' };
        return KotlinStringUtils.joinToString(
            KotlinReflectBridge.StringsKt_split$default_2(spaced, delimiters, false, 0, 6, null),
            " ",
            (Function1) word -> capitalizeWord((String) word)
        );
    }

    public static CharSequence capitalizeWord(String word) {
        if (word.isEmpty()) {
            return word;
        }
        return String.valueOf(word.charAt(0)).toUpperCase(Locale.ROOT) + word.substring(1);
    }

    public static int compareNaturalOrder(String first, String second) {
        Iterator firstTokens = SequencesKt.map(
            KotlinReflectBridge.Regex_findAll$default(MATCH_PATTERN, first, 0, 2, null),
            (Function1) match -> ((MatchResult) match).getValue()
        ).iterator();
        Iterator secondTokens = SequencesKt.map(
            KotlinReflectBridge.Regex_findAll$default(MATCH_PATTERN, second, 0, 2, null),
            (Function1) match -> ((MatchResult) match).getValue()
        ).iterator();
        while (firstTokens.hasNext() && secondTokens.hasNext()) {
            String left = (String) firstTokens.next();
            String right = (String) secondTokens.next();
            int cmp;
            if (Character.isDigit(left.charAt(0)) && Character.isDigit(right.charAt(0))) {
                Function1[] selectors = new Function1[] {
                    (Function1) str -> ((String) str).length(),
                    (Function1) str -> (String) str
                };
                cmp = ComparisonsKt.compareValuesBy(left, right, selectors);
            } else {
                cmp = StringsKt.compareTo(left, right, true);
            }
            if (cmp != 0) {
                return cmp;
            }
        }
        return Boolean.compare(firstTokens.hasNext(), secondTokens.hasNext());
    }

    public static Set toggleIndexInSet(int idx, Set currentSet) {
        return currentSet.contains(idx) ? SetsKt.minus(currentSet, idx) : SetsKt.plus(currentSet, idx);
    }

    public static Set toggleBatchInSet(Set batchSet, Set currentSet) {
        boolean allPresent = true;
        if (!(batchSet instanceof Collection collection && collection.isEmpty())) {
            for (Object item : batchSet) {
                if (!currentSet.contains(((Number) item).intValue())) {
                    allPresent = false;
                    break;
                }
            }
        }
        return allPresent ? SetsKt.minus(currentSet, batchSet) : SetsKt.plus(currentSet, batchSet);
    }

    public static void renderSection(
        MultiSelectSettingState multiSelectSettingState,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-199448475);
        int index = idx;
        if ((idx & 6) == 0) {
            boolean stateChanged = (idx & 8) == 0
                ? composer2.changed(multiSelectSettingState)
                : composer2.changedInstance(multiSelectSettingState);
            index = idx | (stateChanged ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            State observedState = multiSelectSettingState.observeAsState(
                composer2, MultiSelectSettingState.COMPOSE_STABILITY | 14 & index
            );
            String[] optionLabels = multiSelectSettingState.getOptionLabels();
            List optionMetadata = multiSelectSettingState.getOptionMetadata();
            int[] selectedArray = (int[]) observedState.getValue();

            boolean arrayChanged = composer2.changed(selectedArray);
            Object cachedSet = composer2.rememberedValue();
            if (arrayChanged || cachedSet == Composer.Companion.getEmpty()) {
                cachedSet = ArraysKt.toSet((int[]) observedState.getValue());
                composer2.updateRememberedValue(cachedSet);
            }
            Set selectedSet = (Set) cachedSet;

            boolean settingChanged = (index & 14) == 4
                || ((index & 8) != 0 && composer2.changed(multiSelectSettingState));
            Object cachedBatchUpdate = composer2.rememberedValue();
            if (settingChanged || cachedBatchUpdate == Composer.Companion.getEmpty()) {
                Function1 batchCb = transform -> {
                    Set baseSet = ArraysKt.toSet((int[]) multiSelectSettingState.getSetting().getValue());
                    Iterable next = (Iterable) ((Function1) transform).invoke(baseSet);
                    multiSelectSettingState.updateValue(CollectionsKt.toIntArray(CollectionsKt.sorted(next)));
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(batchCb);
                cachedBatchUpdate = batchCb;
            }
            Function1 onBatchUpdate = (Function1) cachedBatchUpdate;

            boolean batchChanged = composer2.changed(onBatchUpdate);
            Object cachedToggleIndex = composer2.rememberedValue();
            if (batchChanged || cachedToggleIndex == Composer.Companion.getEmpty()) {
                Function1 toggleCb = num -> {
                    int targetIdx = KotlinReflectBridge.unboxInt(num);
                    onBatchUpdate.invoke((Function1) (set -> toggleIndexInSet(targetIdx, (Set) set)));
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(toggleCb);
                cachedToggleIndex = toggleCb;
            }
            Function1 onToggleIndex = (Function1) cachedToggleIndex;

            if (rememberFitsInlineChips(optionLabels, !optionMetadata.isEmpty(), composer2, 0)) {
                composer2.startReplaceGroup(-1828753162);
                SettingRowContainer.renderSection(
                    multiSelectSettingState.getSetting().getName(),
                    multiSelectSettingState.getSetting().getDescription(),
                    modifier,
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                        -1885028586,
                        true,
                        (Function2) (composer, number) -> renderInlineChipsSlot(
                            optionLabels, selectedSet, optionMetadata, onToggleIndex,
                            (Composer) composer, ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    composer2,
                    24576 | 896 & index << 3,
                    8
                );
                composer2.endReplaceGroup();
                ScopeUpdateScope earlyScope = composer2.endRestartGroup();
                if (earlyScope != null) {
                    final Modifier capturedEarlyMod = modifier;
                    earlyScope.updateScope((Function2) (composer, number) -> {
                        renderSection(
                            multiSelectSettingState, capturedEarlyMod, (Composer) composer,
                            RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                        );
                        return Unit.INSTANCE;
                    });
                }
                return;
            }

            composer2.startReplaceGroup(-1828377411);
            composer2.endReplaceGroup();

            Object cachedExpanded = composer2.rememberedValue();
            if (cachedExpanded == Composer.Companion.getEmpty()) {
                cachedExpanded = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(cachedExpanded);
            }
            MutableState expandedState = (MutableState) cachedExpanded;

            List<Integer> selectedList = ArraysKt.toList((int[]) observedState.getValue());
            boolean listChanged = composer2.changed(selectedList);
            Object cachedSummary = composer2.rememberedValue();
            if (listChanged || cachedSummary == Composer.Companion.getEmpty()) {
                cachedSummary = KotlinReflectBridge.ArraysKt_joinToString$default_3(
                    (int[]) observedState.getValue(),
                    ", ",
                    null,
                    null,
                    0,
                    null,
                    (Function1) num -> formatOptionLabel(optionLabels[KotlinReflectBridge.unboxInt(num)]),
                    30,
                    null
                );
                composer2.updateRememberedValue(cachedSummary);
            }
            String summaryText = (String) cachedSummary;

            RouteDropdownMenu.renderPanel(
                multiSelectSettingState.getSetting().getName(),
                multiSelectSettingState.getSetting().getDescription(),
                (Boolean) expandedState.getValue(),
                ComposableLambdaKt.rememberComposableLambda(
                    -677940380,
                    true,
                    (Function2) (composer, number) -> renderTriggerButton(
                        optionLabels, summaryText, observedState, expandedState,
                        (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                ComposableLambdaKt.rememberComposableLambda(
                    328982309,
                    true,
                    (Function2) (composer, number) -> renderExpandedDropdownSlot(
                        optionLabels, selectedSet, optionMetadata, onToggleIndex, onBatchUpdate,
                        (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                modifier,
                composer2,
                27648 | 458752 & index << 12,
                0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSection(
                    multiSelectSettingState, capturedMod, (Composer) composer,
                    RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    private static Unit renderInlineChipsSlot(
        String[] optionLabels,
        Set selectedSet,
        List optionMetadata,
        Function1 onToggleIndex,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            MultiSelectChipsUi.renderInlineFlowChips(optionLabels, selectedSet, optionMetadata, onToggleIndex, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static Unit renderExpandedDropdownSlot(
        String[] optionLabels,
        Set selectedSet,
        List optionMetadata,
        Function1 onToggleIndex,
        Function1 onBatchUpdate,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            MultiSelectMenuUi.renderDropdownPanel(
                optionLabels, selectedSet, optionMetadata, onToggleIndex, onBatchUpdate, null, composer, 0, 32
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static Unit renderTriggerButton(
        String[] optionLabels,
        String summaryText,
        State observedState,
        MutableState expandedState,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            int selectedCount = ((int[]) observedState.getValue()).length;
            String badgeText = selectedCount + " / " + optionLabels.length;
            boolean hasSelection = selectedCount != 0;
            String displayText = summaryText.isEmpty() ? "None selected" : summaryText;
            boolean isPlaceholder = selectedCount == 0;
            boolean isExpanded = (Boolean) expandedState.getValue();
            Function0 toggleExpanded = (Function0) ComposeStateUtils.remember(
                composer,
                () -> (Function0) (() -> {
                    expandedState.setValue(!(Boolean) expandedState.getValue());
                    return Unit.INSTANCE;
                })
            );
            RouteDropdownMenu.renderPanelAlt(
                badgeText, hasSelection, displayText, isPlaceholder, isExpanded, toggleExpanded, 0.0F, composer, 196608, 64
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static boolean rememberFitsInlineChips(
        String[] optionLabels,
        boolean hasIcons,
        Composer composer,
        int idx
    ) {
        composer.startReplaceGroup(1341551110);
        if (optionLabels.length > 8) {
            composer.endReplaceGroup();
            return false;
        }
        TextMeasurer textMeasurer = TextMeasurerHelperKt.rememberTextMeasurer(0, composer, 0, 1);
        CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
        Density density = (Density) composer.consume(localDensity);
        List<String> labelList = ArraysKt.toList(optionLabels);
        boolean iconFlagChanged = ((idx & 112 ^ 48) > 32 && composer.changed(hasIcons)) || (idx & 48) == 32;
        boolean depsChanged = composer.changed(labelList) | iconFlagChanged | composer.changed(density);

        Object cachedFits = composer.rememberedValue();
        if (depsChanged || cachedFits == Composer.Companion.getEmpty()) {
            cachedFits = computeInlineChipsFit(optionLabels, hasIcons, textMeasurer, density);
            composer.updateRememberedValue(cachedFits);
        }
        boolean fits = (Boolean) cachedFits;
        composer.endReplaceGroup();
        return fits;
    }

    private static boolean computeInlineChipsFit(
        String[] optionLabels,
        boolean hasIcons,
        TextMeasurer textMeasurer,
        Density density
    ) {
        TextStyle style = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
            NebulaTypography.INSTANCE.getBODY_STYLE(),
            0L, TextUnitKt.getSp(12),
            null, null, null, null, null, 0L, null, null, null, 0L, null, null, null,
            0, 0, 0L, null, null, null, 0, 0, null, 16777213, null
        );
        float baseChromeDp = ComposeUnits.dp(
            ComposeUnits.dp(
                ComposeUnits.dp(ComposeUnits.dp(20.0F) + ComposeUnits.dp(2.0F)) + ComposeUnits.dp(7.0F)
            ) + ComposeUnits.dp(12.0F)
        );
        float iconChromeDp = hasIcons
            ? ComposeUnits.dp(ComposeUnits.dp(18.0F) + ComposeUnits.dp(7.0F))
            : ComposeUnits.dp(0.0F);
        float chipChromePx = ComposeUnits.densityToPx(density, ComposeUnits.dp(baseChromeDp + iconChromeDp));
        float gapPx = ComposeUnits.densityToPx(density, ALTERNATE_FACTOR);
        float maxWidthPx = ComposeUnits.densityToPx(density, FACTOR);

        int rows = 1;
        float rowWidthPx = 0.0F;
        for (String option : optionLabels) {
            long textSize = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(
                ComposeTextUnitReflectBridge.TextMeasurer_measure_7kVAXEo$default(
                    textMeasurer, formatOptionLabel(option), style,
                    0, false, 0, 0L, null, null, null, false, null, 2036, null
                )
            );
            float chipWidthPx = (float) ((int) (textSize >> 32)) + chipChromePx;
            if (rowWidthPx > 0.0F && rowWidthPx + gapPx + chipWidthPx > maxWidthPx) {
                rows++;
                rowWidthPx = chipWidthPx;
            } else {
                rowWidthPx += rowWidthPx > 0.0F ? gapPx + chipWidthPx : chipWidthPx;
            }
        }
        return rows <= 2;
    }
}
