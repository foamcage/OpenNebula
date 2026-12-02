package zip.nebula.client.feature.rift.snake;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;

public final class LivingSnakeHudView {
    public static final long ACCENT_COLOR = ColorKt.Color(0xFF3E6BFFL);

    private LivingSnakeHudView() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void renderLivingSnake(Composer composer, int changed) {
        Composer activeComposer = composer.startRestartGroup(-967786447);
        if (activeComposer.shouldExecute(changed != 0, changed & 1)) {
            MacroHudComponents.renderSection(
                LivingMetalSnakeMacroFeature.INSTANCE.getMacroName(),
                "mining/heads/pure_lapis.png",
                null,
                LivingMetalSnakeMacroFeature.INSTANCE.getTextNow(),
                ACCENT_COLOR,
                null,
                null,
                0.0F,
                false,
                false,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    -1640751408,
                    true,
                    (Function3<ColumnScope, Composer, Integer, Unit>) (scope, innerComposer, innerChanged) ->
                        renderLivingSnakeBody(LivingMetalSnakeMacroFeature.INSTANCE, scope, innerComposer, innerChanged.intValue()),
                    activeComposer,
                    54
                ),
                activeComposer,
                24624,
                6,
                996
            );
        } else {
            activeComposer.skipToGroupEnd();
        }
        ScopeUpdateScope updateScope = activeComposer.endRestartGroup();
        if (updateScope != null) {
            updateScope.updateScope(
                (Function2<Composer, Integer, Unit>) (recomposer, flags) -> {
                    renderLivingSnake(recomposer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                    return Unit.INSTANCE;
                }
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderLivingSnakeBody(
        LivingMetalSnakeMacroFeature feature,
        ColumnScope columnScope,
        Composer composer,
        int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            String heartsPerHour = String.format("%,.0f", feature.getHeartsStat().getDistancePrimary());
            MacroHudComponents.renderSection("Hearts / HR", heartsPerHour, 0L, composer, 6, 4);
            MacroHudComponents.renderSectionPrimary("Mode", feature.getSolo(), 0L, composer, 6, 4);
            if (feature.isSnakeMacro()) {
                composer.startReplaceGroup(-509100580);
                MacroHudComponents.renderSectionPrimary("Partner", feature.getText(), 0L, composer, 6, 4);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1397793490);
                composer.endReplaceGroup();
            }
            List<HudStat> primaryStats = List.of(
                MacroHudComponents.createText("Snakes", feature.getSnakesStat()),
                MacroHudComponents.createText("Hearts", feature.getHeartsStat())
            );
            HudStat[] footerStats = {
                MacroHudComponents.createSessionTime(feature.getSessionStats()),
                MacroHudComponents.resolveTarget()
            };
            MacroHudComponents.renderSectionExtra(
                primaryStats,
                CollectionsKt.listOfNotNull(footerStats),
                composer,
                HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
