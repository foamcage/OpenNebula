package zip.nebula.client.ui.widget.surface;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.Collection;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class SettingPanelRenderer {

    public static final float ROW_CORNER_RADIUS = ComposeUnits.dp(12.0F);

    private SettingPanelRenderer() {
    }

    public static void renderSettingWidget(
        SettingUiState settingUiState,
        Modifier modifier,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        SettingWidgetDispatcher.renderSettingWidget(settingUiState, modifier, composer, idx, defaultFlags);
    }

    public static void appendSettingItemsWithDefaults(
        LazyListScope lazyListScope,
        String groupKey,
        List items,
        float bottomPadding,
        Setting highlightedSetting,
        int defaultMask,
        Object defaultMarker
    ) {
        if ((defaultMask & 4) != 0) {
            bottomPadding = ComposeUnits.dp(0.0F);
        }
        if ((defaultMask & 8) != 0) {
            highlightedSetting = null;
        }
        appendSettingItems(lazyListScope, groupKey, items, bottomPadding, highlightedSetting);
    }

    public static void appendSettingItems(
        LazyListScope lazyListScope,
        String groupKey,
        List items,
        float bottomPadding,
        Setting highlightedSetting
    ) {
        SettingPanelItemBuilder.appendSettingItems(lazyListScope, groupKey, items, bottomPadding, highlightedSetting);
    }

    private static boolean hasAnyVisibleSetting(Iterable items) {
        if (items instanceof Collection collection && collection.isEmpty()) {
            return false;
        }
        for (Object item : items) {
            SettingUiState uiState = (SettingUiState) item;
            if (!uiState.getSetting().isHidden()) {
                return true;
            }
        }
        return false;
    }

    private static int findPreviousVisibleIndex(List items, int beforeIndex) {
        for (int i = beforeIndex - 1; i >= 0; i--) {
            SettingUiState candidate = (SettingUiState) items.get(i);
            if (!candidate.getSetting().isHidden()) {
                return i;
            }
        }
        return -1;
    }

    public static void renderSettingColumn(
        List items,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-163545148);
        int index = idx;
        if ((idx & 6) == 0) {
            boolean listChanged = (idx & 8) == 0
                ? composer2.changed(items)
                : composer2.changedInstance(items);
            index = idx | (listChanged ? 4 : 2);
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
            composer2.startReplaceGroup(1746908521);
            for (Object item : items) {
                ((SettingUiState) item).observeAsState(composer2, 0).getValue();
            }
            composer2.endReplaceGroup();

            if (hasAnyVisibleSetting(items)) {
                composer2.startReplaceGroup(-1680221874);
                Modifier cardMod = ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(
                            ComposeLayout.fillMaxWidth(modifier, 0.0F, 1),
                            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(12.0F))
                        ),
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F),
                        null, 2
                    ),
                    ComposeUnits.dp(1.0F),
                    ThemeColors.INSTANCE.divider(composer2, 6),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(12.0F))
                );
                MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
                );
                ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, cardMod);
                Composer loopComposer = composer2;
                ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
                composer2.startReplaceGroup(-135660999);

                int rowIdx = 0;
                for (Object rawItem : items) {
                    final int currentIndex = rowIdx++;
                    if (currentIndex < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    final SettingUiState settingUiState = (SettingUiState) rawItem;
                    loopComposer.startMovableGroup(-1197666711, settingUiState.getSetting().getName());
                    boolean isVisible = !settingUiState.getSetting().isHidden();
                    AnimatedVisibilityKt.AnimatedVisibility(
                        columnScope,
                        isVisible,
                        null,
                        ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(
                            null, null, false, null, 15, null
                        ).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
                        ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(
                            null, null, false, null, 15, null
                        ).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)),
                        null,
                        (Function3) ComposableLambdaKt.rememberComposableLambda(
                            -236185210,
                            true,
                            (Function3) (scope, composer, number) -> renderAnimatedSettingRow(
                                items, currentIndex, settingUiState,
                                (AnimatedVisibilityScope) scope, (Composer) composer, ((Number) number).intValue()
                            ),
                            loopComposer,
                            54
                        ),
                        loopComposer,
                        1600518,
                        18
                    );
                    loopComposer.endMovableGroup();
                }
                loopComposer.endReplaceGroup();
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1678146114);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSettingColumn(
                    items, capMod, (Composer) composer,
                    RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static Unit renderAnimatedSettingRow(
        List items,
        int idx,
        SettingUiState settingUiState,
        AnimatedVisibilityScope scope,
        Composer composer,
        int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Modifier colMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, colMod);

            int prevVisibleIdx = findPreviousVisibleIndex(items, idx);
            boolean hasPrev = prevVisibleIdx != -1;
            boolean currentIsBanner = settingUiState instanceof BannerSettingState;
            boolean prevIsBanner = hasPrev && items.get(prevVisibleIdx) instanceof BannerSettingState;

            if (hasPrev && !currentIsBanner && !prevIsBanner) {
                composer.startReplaceGroup(-1717191848);
                Modifier dividerMod = ComposeLayout.paddingHVDefault(
                    ComposeLayout.height(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(1.0F)
                    ),
                    ComposeUnits.dp(20.0F), 0.0F, 2
                );
                BoxKt.Box(
                    ComposeGraphics.backgroundDefault(dividerMod, ThemeColors.INSTANCE.divider(composer, 6), null, 2),
                    composer, 0
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1716797838);
                composer.endReplaceGroup();
            }

            renderSettingWidget(
                settingUiState, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), composer, 48, 0
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
