package zip.nebula.client.feature.miningqol;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;

public final class FossilExcavatorHudOverlay {

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static final Function2<Composer, Integer, Unit> COMPOSABLE_CONTENT = (Function2) ComposableLambdaKt.composableLambdaInstance(
        1658360116,
        false,
        (Function2<Composer, Integer, Unit>) (composer, changed) -> renderExcavatorHudEntry(composer, changed)
    );

    private FossilExcavatorHudOverlay() {
    }

    public static Unit renderExcavatorHudEntry(Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            renderFossilExcavatorNow(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static void renderFossilExcavatorNow(Composer composer, int changed) {
        renderFossilExcavator(composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderFossilExcavator(Composer composer, int changed) {
        composer = composer.startRestartGroup(1069690061);
        if (composer.shouldExecute(changed != 0, changed & 1)) {
            HudLayoutRegistry.INSTANCE.getTimestamp();
            String statusText = FossilExcavatorFeature.INSTANCE.getIdle();
            Object remembered = composer.rememberedValue();
            if (remembered == Composer.Companion.getEmpty()) {
                Function0<Float> progressProvider = () -> resolveExcavatorProgress(FossilExcavatorFeature.INSTANCE);
                composer.updateRememberedValue(progressProvider);
                remembered = progressProvider;
            }
            @SuppressWarnings("unchecked")
            Function0<Float> progressCallback = (Function0<Float>) remembered;
            MacroHudComponents.renderSection(
                "Fossil Excavator",
                "packed_ice.png",
                null,
                statusText,
                0L,
                progressCallback,
                null,
                0.0F,
                false,
                false,
                ComposableLambdaKt.rememberComposableLambda(
                    -705879124,
                    true,
                    (Function3<ColumnScope, Composer, Integer, Unit>) (columnScope, innerComposer, innerChanged) ->
                        renderStatsBody(FossilExcavatorFeature.INSTANCE, columnScope, innerComposer, innerChanged),
                    composer,
                    54
                ),
                composer,
                196662,
                6,
                980
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2<Composer, Integer, Unit>) (recomposeComposer, ignored) ->
                    renderFossilExcavatorRecompose(changed, recomposeComposer)
            );
        }
    }

    public static float resolveExcavatorProgress(FossilExcavatorFeature feature) {
        return feature.getFossilExcavator();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderStatsBody(
        FossilExcavatorFeature feature,
        ColumnScope columnScope,
        Composer composer,
        int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            MacroHudComponents.renderSection(
                feature.getSessionStats(),
                HotmPowderType.GLACITE,
                composer,
                48 | MacroStatsTracker.COUNT
            );
            List<HudStat> leftColumn = CollectionsKt.listOf(
                MacroHudComponents.rememberUiValue(
                    feature.getSessionStats(),
                    HotmPowderType.GLACITE,
                    composer,
                    48 | MacroStatsTracker.COUNT,
                    0
                ),
                MacroHudComponents.createText("Excavations", feature.getExcavationsStat()),
                MacroHudComponents.createSessionTime(feature.getSessionStats())
            );
            List<HudStat> rightColumn = CollectionsKt.listOf(
                MacroHudComponents.rememberUiValuePrimary(feature.getSessionStats(), composer, MacroStatsTracker.COUNT),
                MacroHudComponents.createText("Scraps Used", feature.getScrapsUsedStat()),
                MacroHudComponents.resolveTarget()
            );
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

    private static Unit renderFossilExcavatorRecompose(int changed, Composer composer) {
        renderFossilExcavator(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }
}
