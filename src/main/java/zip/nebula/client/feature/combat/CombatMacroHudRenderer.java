package zip.nebula.client.feature.combat;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import zip.nebula.client.model.HypixelEntityData;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.AssetImageLoader;

public final class CombatMacroHudRenderer {
    private CombatMacroHudRenderer() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderContent(Composer composer, int idx) {
        Composer groupComposer = composer.startRestartGroup(991709441);
        if (groupComposer.shouldExecute(idx != 0, idx & 1)) {
            String targetKey = CombatMacroFeature.INSTANCE.getText();
            Class<?> entityClass = resolveEntityClass(targetKey);
            String iconKey = targetKey != null ? targetKey : "";
            Painter painter = AssetImageLoader.renderPanel(iconKey, entityClass, 0, groupComposer, 0, 4);
            String subtitle = CombatMacroFeature.INSTANCE.getSecondaryEntry();
            Object remembered = groupComposer.rememberedValue();
            if (remembered == Composer.Companion.getEmpty()) {
                Function0 factorProvider = CombatMacroHudRenderer::resolveFactor;
                groupComposer.updateRememberedValue(factorProvider);
                remembered = factorProvider;
            }
            MacroHudComponents.renderSection(
                "Combat Macro",
                "diamond_sword.png",
                painter,
                subtitle,
                0L,
                (Function0) remembered,
                null,
                0.0F,
                true,
                false,
                KillStatsPanel.INSTANCE.getComposableContent(),
                groupComposer,
                100859958 | (Painter.$stable << 6),
                6,
                720
            );
        } else {
            groupComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdate = groupComposer.endRestartGroup();
        if (scopeUpdate != null) {
            scopeUpdate.updateScope(
                (Function2) (nextComposer, changed) -> renderPanel(idx, (Composer) nextComposer, ((Number) changed).intValue())
            );
        }
    }

    private static Class<?> resolveEntityClass(String targetKey) {
        if (targetKey == null) {
            return null;
        }
        HypixelEntityData data = (HypixelEntityData) HypixelEntityData.COMPANION.getPresetsById().get(targetKey);
        return data != null ? data.getEntity() : null;
    }

    public static float resolveFactor() {
        float progress = (float) ((int) CombatMacroFeature.INSTANCE.getEntry().getDistance() % 100) / 100.0F;
        return RangesKt.coerceIn(progress, 0.0F, 1.0F);
    }

    public static Unit renderPanel(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final class KillStatsPanel {
        public static final KillStatsPanel INSTANCE = new KillStatsPanel();
        public static Function3 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -98004384,
            false,
            (Function3) (columnScope, composer, number) -> renderContent(
                (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
            )
        );

        public final Function3 getComposableContent() {
            return composableContent;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderContent(ColumnScope columnScope, Composer composer, int idx) {
            if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                MacroHudComponents.renderSection(CombatMacroFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT);
                List<HudStat> primaryStats = CollectionsKt.listOf(
                    MacroHudComponents.rememberUiValue(CombatMacroFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT),
                    MacroHudComponents.resolveText("Killed", CombatMacroFeature.INSTANCE.getEntry()),
                    MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Combat)
                );
                List<HudStat> secondaryStats = CollectionsKt.listOf(
                    MacroHudComponents.createSessionTime(CombatMacroFeature.INSTANCE.getSessionStats()),
                    MacroHudComponents.resolveTarget(),
                    MacroHudComponents.getState(SkillXpTracker.CombatOption.Combat)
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
    }
}
