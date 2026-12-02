package zip.nebula.client.feature.hunting.hud;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.hunting.FloorDropFeature;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class FloorDropHudView {

    public static final long ACCENT_COLOR = ColorKt.Color(0xFFFF8400L);

    private FloorDropHudView() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderFloorDrop(Composer composer, int changed) {
        Composer activeComposer = composer.startRestartGroup(-1747927239);
        if (activeComposer.shouldExecute(changed != 0, changed & 1)) {
            List<Entry<String, Integer>> sortedDrops = aggregateRecentDrops(
                FloorDropFeature.INSTANCE.getSnapshotStateList()
            );
            @SuppressWarnings("unchecked")
            Function3<ColumnScope, Composer, Integer, Unit> content =
                (Function3<ColumnScope, Composer, Integer, Unit>) (Object) ComposableLambdaKt.rememberComposableLambda(
                    640828760,
                    true,
                    (Function3) (col, innerComposer, innerFlags) -> renderFloorDropBody(
                        sortedDrops,
                        (ColumnScope) col,
                        (Composer) innerComposer,
                        ((Number) innerFlags).intValue()
                    ),
                    activeComposer,
                    54
                );
            MacroHudComponents.renderSection(
                "Floor Drop Macro",
                "string.png",
                null,
                null,
                ACCENT_COLOR,
                null,
                null,
                0.0F,
                false,
                false,
                content,
                activeComposer,
                24630,
                6,
                1004
            );
        } else {
            activeComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = activeComposer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (recomposer, flags) -> {
                renderFloorDrop((Composer) recomposer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    private static List<Entry<String, Integer>> aggregateRecentDrops(Iterable<?> drops) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Object element : drops) {
            FloorDropFeature.FloorDrop drop = (FloorDropFeature.FloorDrop) element;
            counts.merge(drop.getName(), drop.getAmount(), Integer::sum);
        }
        Comparator<Entry<String, Integer>> byCountDesc =
            (first, second) -> ComparisonsKt.compareValues(second.getValue(), first.getValue());
        return CollectionsKt.sortedWith(counts.entrySet(), byCountDesc);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderFloorDropBody(
        List<Entry<String, Integer>> sortedDrops,
        ColumnScope columnScope,
        Composer composer,
        int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            FloorDropFeature feature = FloorDropFeature.INSTANCE;
            String totalShards = String.format("%,d", (int) feature.getShardsStat().getDistance());
            MacroHudComponents.renderSection("Shards", totalShards, 0L, composer, 6, 4);
            MacroHudComponents.renderSectionExtra(
                CollectionsKt.listOf(MacroHudComponents.createSessionTime(feature.getSessionStats())),
                CollectionsKt.listOf(MacroHudComponents.resolveTarget()),
                composer,
                HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
            );
            @SuppressWarnings("unchecked")
            Function3<ColumnScope, Composer, Integer, Unit> dropsLambda =
                (Function3<ColumnScope, Composer, Integer, Unit>) (Object) ComposableLambdaKt.rememberComposableLambda(
                    733347290,
                    true,
                    (Function3) (col, innerComposer, innerFlags) -> renderRecentDropsList(
                        sortedDrops,
                        (ColumnScope) col,
                        (Composer) innerComposer,
                        ((Number) innerFlags).intValue()
                    ),
                    composer,
                    54
                );
            MacroHudComponents.renderSectionSecondary("Recent Drops", dropsLambda, composer, 54);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderRecentDropsList(
        List<Entry<String, Integer>> sortedDrops,
        ColumnScope columnScope,
        Composer composer,
        int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            if (sortedDrops.isEmpty()) {
                composer.startReplaceGroup(-1349459150);
                TextStyle style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long fontSize = TextUnitKt.getSp(11);
                long textColor = ThemeColors.INSTANCE.hudTextSecondary(composer, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "No drops yet",
                    null,
                    textColor,
                    null,
                    fontSize,
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    0L,
                    0,
                    false,
                    0,
                    0,
                    null,
                    style,
                    composer,
                    24582,
                    0,
                    131050
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1349224728);
                for (Entry<String, Integer> entry : sortedDrops) {
                    String formattedCount = String.format("x%,d", entry.getValue());
                    MacroHudComponents.renderSectionPrimary(entry.getKey(), formattedCount, 0L, composer, 0, 4);
                }
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
