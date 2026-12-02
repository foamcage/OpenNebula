package zip.nebula.client.feature.hunting.hud;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.hunting.AntMacroFeature;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;

public final class AntMacroHudView {

    private AntMacroHudView() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderAntMacro(Composer composer, int changed) {
        Composer activeComposer = composer.startRestartGroup(-931843119);
        if (activeComposer.shouldExecute(changed != 0, changed & 1)) {
            CompositionLocal editModeLocal = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            boolean editMode = Boolean.TRUE.equals(activeComposer.consume(editModeLocal));
            String status = editMode ? "Vacuuming Ant" : AntMacroFeature.INSTANCE.getText();
            @SuppressWarnings("unchecked")
            Function3<ColumnScope, Composer, Integer, Unit> content =
                (Function3<ColumnScope, Composer, Integer, Unit>) (Object) ComposableLambdaKt.rememberComposableLambda(
                    860860528,
                    true,
                    (Function3) (col, innerComposer, innerFlags) -> renderAntMacroStats(
                        editMode,
                        (ColumnScope) col,
                        (Composer) innerComposer,
                        ((Number) innerFlags).intValue()
                    ),
                    activeComposer,
                    54
                );
            ShardMacroHudCard.renderHuntingCard(
                "Ant Macro",
                "infini_vacuum_hooverius.png",
                status,
                0L,
                "BETA",
                true,
                content,
                activeComposer,
                1797174
            );
        } else {
            activeComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = activeComposer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (recomposer, flags) -> {
                renderAntMacro((Composer) recomposer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderAntMacroStats(
        boolean editMode,
        ColumnScope columnScope,
        Composer composer,
        int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            AntMacroFeature feature = AntMacroFeature.INSTANCE;
            String shardsPerHr = editMode
                ? "252"
                : String.format(
                    "%,.0f",
                    feature.getAntShardsStat().getDistancePrimary()
                        + feature.getQueenAntShardsStat().getDistancePrimary()
                );
            MacroHudComponents.renderSection("Shards / HR", shardsPerHr, 0L, composer, 6, 4);
            List<HudStat> leftColumn = buildLeftStats(feature, editMode, composer);
            List<HudStat> rightColumn = buildRightStats(feature, editMode);
            MacroHudComponents.renderSectionExtra(
                leftColumn,
                rightColumn,
                composer,
                HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    private static List<HudStat> buildLeftStats(AntMacroFeature feature, boolean editMode, Composer composer) {
        composer.startReplaceGroup(1419283711);
        String antShards = editMode ? "36" : String.format("%,.0f", feature.getAntShardsStat().getDistance());
        String antsKilled = editMode ? "90" : String.format("%,.0f", feature.getAntsKilledStat().getDistance());
        List<HudStat> result = CollectionsKt.listOf(
            new HudStat("Ant Shards", antShards),
            new HudStat("Ants Killed", antsKilled),
            MacroHudComponents.rememberUiValuePrimary(feature.getSessionStats(), composer, MacroStatsTracker.COUNT),
            MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Hunting)
        );
        composer.endReplaceGroup();
        return result;
    }

    private static List<HudStat> buildRightStats(AntMacroFeature feature, boolean editMode) {
        String queenShards = editMode
            ? "6"
            : String.format("%,.0f", feature.getQueenAntShardsStat().getDistance());
        String queensKilled = editMode
            ? "3"
            : String.format("%,.0f", feature.getQueensKilledStat().getDistance());
        HudStat sessionTime = editMode
            ? new HudStat("Session Time", "10m 00s")
            : MacroHudComponents.createSessionTime(feature.getSessionStats());
        HudStat nextBreak = editMode
            ? new HudStat("Next Break", "15m 00s")
            : MacroHudComponents.resolveTarget();
        return CollectionsKt.listOf(
            new HudStat("Queen Ant Shards", queenShards),
            new HudStat("Queens Killed", queensKilled),
            sessionTime,
            nextBreak
        );
    }
}
