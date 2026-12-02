package zip.nebula.client.feature.qol;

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
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;

public final class AutoExperimentHudRenderer {
    private static final int OUTER_HUD_LAMBDA_KEY = 919168127;
    private static final int RESTART_GROUP_KEY = -326860767;
    private static final int INNER_COLUMN_LAMBDA_KEY = 1755118208;

    public static final Function2 HUD_COMPOSABLE_CONTENT = ComposableLambdaKt.composableLambdaInstance(
        OUTER_HUD_LAMBDA_KEY,
        false,
        (Function2) (composer, number) -> renderHudEntry((Composer) composer, ((Number) number).intValue())
    );

    private AutoExperimentHudRenderer() {
    }

    public static Unit renderHudEntry(Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            renderContent(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderContent(Composer composer, int changed) {
        composer = composer.startRestartGroup(RESTART_GROUP_KEY);
        if (composer.shouldExecute(changed != 0, changed & 1)) {
            CompositionLocal editModeLocal = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            boolean editMode = (Boolean) composer.consume(editModeLocal);
            SkillXpTracker.DataHolder xpData = (SkillXpTracker.DataHolder) SkillXpTracker.INSTANCE
                .getSnapshotStateMap()
                .get(SkillXpTracker.CombatOption.Enchanting);
            HudLayoutRegistry.INSTANCE.getTimestamp();
            String subtitle = editMode ? "Playing Superpairs" : AutoExperimentFeature.INSTANCE.getSequencerSolver();
            MacroHudComponents.renderSection(
                "Auto Experiment",
                null,
                null,
                subtitle,
                0L,
                null,
                null,
                0.0F,
                true,
                false,
                ComposableLambdaKt.rememberComposableLambda(
                    INNER_COLUMN_LAMBDA_KEY,
                    true,
                    (Function3) (columnScope, innerComposer, innerChanged) -> renderContent(
                        editMode,
                        xpData,
                        (ColumnScope) columnScope,
                        (Composer) innerComposer,
                        ((Number) innerChanged).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                100663350,
                6,
                756
            );
        } else {
            composer.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, rechanged) -> renderPanel(
                    changed,
                    (Composer) recomposer,
                    ((Number) rechanged).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderContent(
        boolean editMode,
        SkillXpTracker.DataHolder xpData,
        ColumnScope columnScope,
        Composer composer,
        int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            String xpPerHour = editMode
                ? "1,250,000"
                : String.format("%,d", xpData != null ? xpData.getCount() : 0);
            MacroHudComponents.renderSection("XP / HR", xpPerHour, 0L, composer, 6, 4);

            String totalXp = editMode
                ? "2,500,000"
                : String.format("%,d", xpData != null ? (int) xpData.getDistance() : 0);
            List<HudStat> primaryStats = CollectionsKt.listOf(
                new HudStat[] {
                    new HudStat("Total XP", totalXp),
                    MacroHudComponents.rememberUiValuePrimary(
                        AutoExperimentFeature.INSTANCE.getSessionStats(),
                        composer,
                        MacroStatsTracker.COUNT
                    ),
                    MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Enchanting)
                }
            );
            HudStat sessionTimeStat = editMode
                ? new HudStat("Session Time", "10m 00s")
                : MacroHudComponents.createSessionTime(AutoExperimentFeature.INSTANCE.getSessionStats());
            List<HudStat> secondaryStats = CollectionsKt.listOf(
                new HudStat[] {
                    sessionTimeStat,
                    MacroHudComponents.resolveTarget(),
                    MacroHudComponents.getState(SkillXpTracker.CombatOption.Enchanting)
                }
            );
            MacroHudComponents.renderSectionExtra(
                primaryStats,
                secondaryStats,
                composer,
                HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderPanel(int changed, Composer composer, int recomposedFlags) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }
}
