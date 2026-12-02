package zip.nebula.client.feature.glacialcave;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;

public final class FrozenTreasureHud {
    public static final FrozenTreasureHud INSTANCE = new FrozenTreasureHud();
    public static final long ACCENT_COLOR = ColorKt.Color(0xFF67E8F9L);

    private static final Function2 COMPOSABLE_LAMBDA = ComposableLambdaKt.composableLambdaInstance(
        -913482711,
        false,
        ((Function2) (composer, number) -> FrozenTreasureHud.invokeRoot(
            (Composer) composer,
            ((Number) number).intValue()
        ))
    );

    private FrozenTreasureHud() {
    }

    public Function2 getComposableLambda() {
        return COMPOSABLE_LAMBDA;
    }

    @Composable
    @ComposableTarget(
        applier = "androidx.compose.ui.UiComposable"
    )
    public static Unit invokeRoot(Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            renderContent(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(
        applier = "androidx.compose.ui.UiComposable"
    )
    public static void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-847192345);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            HudLayoutRegistry.INSTANCE.getTimestampSecondary();
            CompositionLocal localHudEditMode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            Object editObj = composer2.consume(localHudEditMode);
            boolean editMode = Boolean.TRUE.equals(editObj);

            String statusText = editMode
                ? "Mining Frozen Treasure (3.4m)"
                : FrozenTreasureMacroFeature.INSTANCE.getHudStatusText();

            MacroHudComponents.renderSection(
                "Frozen Treasure Stats",
                "packed_ice.png",
                null,
                statusText,
                ACCENT_COLOR,
                null,
                null,
                0.0F,
                false,
                false,
                ComposableLambdaKt.rememberComposableLambda(
                    1412987341,
                    true,
                    ((Function3) (columnScope, composer, number) -> FrozenTreasureHud.renderStatsBody(
                        editMode,
                        (ColumnScope) columnScope,
                        (Composer) composer,
                        ((Number) number).intValue()
                    )),
                    composer2,
                    54
                ),
                composer2,
                24624,
                6,
                996
            );
        } else {
            composer2.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                ((Function2) (composer, number) -> FrozenTreasureHud.recompose(
                    idx,
                    (Composer) composer,
                    ((Number) number).intValue()
                ))
            );
        }
    }

    @Composable
    @ComposableTarget(
        applier = "androidx.compose.ui.UiComposable"
    )
    public static Unit renderStatsBody(boolean editMode, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String rateText = editMode
                ? "48 / hr"
                : String.format("%,.0f / hr", FrozenTreasureLootTracker.INSTANCE.getTreasuresPerHour());

            MacroHudComponents.renderSection("Treasures / HR", rateText, 0L, composer, 6, 4);

            String foundText = editMode ? "24" : String.valueOf(FrozenTreasureLootTracker.INSTANCE.getTotalFound());
            String nearbyText = editMode
                ? "7"
                : String.valueOf(FrozenTreasureMacroFeature.INSTANCE.getDetectedNearbyCount());
            String rareText = editMode ? "3" : String.valueOf(FrozenTreasureLootTracker.INSTANCE.getRareFound());
            String topLootText = editMode
                ? "Glacial Fragment x2, Red Gift x1"
                : FrozenTreasureLootTracker.INSTANCE.formatTopLootSummary(2);
            String stateText = editMode ? "Mining" : FrozenTreasureMacroFeature.INSTANCE.getActiveStateLabel();

            HudStat[] leftStats = new HudStat[]{
                new HudStat("Treasures Found", foundText),
                new HudStat("Detected Nearby", nearbyText),
                new HudStat("Rare Drops", rareText),
                new HudStat("Top Loot", topLootText)
            };
            List leftList = CollectionsKt.listOf(leftStats);

            HudStat[] rightStats = new HudStat[]{
                MacroHudComponents.createSessionTime(FrozenTreasureMacroFeature.INSTANCE.getSessionStats()),
                new HudStat("Active State", stateText),
                MacroHudComponents.resolveTarget()
            };
            List rightList = CollectionsKt.listOf(rightStats);

            MacroHudComponents.renderSectionExtra(
                leftList,
                rightList,
                composer,
                HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit recompose(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }
}
