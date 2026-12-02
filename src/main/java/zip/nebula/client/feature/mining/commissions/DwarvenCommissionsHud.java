package zip.nebula.client.feature.mining.commissions;

import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import zip.nebula.client.feature.mining.DwarvenCommissionsMacroFeature;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class DwarvenCommissionsHud {

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer composer, int idx) {
        Composer restartComposer = composer.startRestartGroup(-1279510718);
        if (restartComposer.shouldExecute(idx != 0, idx & 1)) {
            String statusText = DwarvenCommissionsMacroFeature.INSTANCE.getTextPrimary();
            Object remembered = restartComposer.rememberedValue();
            if (remembered == Composer.Companion.getEmpty()) {
                Function0 factorProvider = DwarvenCommissionsHud::resolveFactor;
                restartComposer.updateRememberedValue(factorProvider);
                remembered = factorProvider;
            }

            MacroHudComponents.renderSection(
                "Commissions Macro",
                "pigeon.png",
                (Painter) null,
                statusText,
                0L,
                (Function0) remembered,
                null,
                0.0F,
                false,
                false,
                HudContent.INSTANCE.getPrimaryComposableLambda(),
                restartComposer,
                196662,
                6,
                980
            );
        } else {
            restartComposer.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdateScope = restartComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                DwarvenCommissionsHud.renderContent(idx, (Composer) recomposer, ((Number) changed).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(String str, Composer composer, int idx) {
        Composer restartComposer = composer.startRestartGroup(1571759640);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (restartComposer.changed(str) ? 4 : 2);
        }

        if (restartComposer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            Object remembered = restartComposer.rememberedValue();
            if (remembered == Composer.Companion.getEmpty()) {
                Function1 transitionSpec = scope ->
                    DwarvenCommissionsHud.resolveContentTransform((AnimatedContentTransitionScope) scope);
                restartComposer.updateRememberedValue(transitionSpec);
                remembered = transitionSpec;
            }

            AnimatedContentKt.AnimatedContent(
                str,
                (Modifier) null,
                (Function1) remembered,
                null,
                "CommissionText",
                null,
                HudContent.INSTANCE.getSecondaryComposableLambda(),
                restartComposer,
                1597824 | (14 & dirty),
                42
            );
        } else {
            restartComposer.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdateScope = restartComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                DwarvenCommissionsHud.renderContent(str, idx, (Composer) recomposer, ((Number) changed).intValue())
            );
        }
    }

    public static final float resolveFactor() {
        return DwarvenCommissionsMacroFeature.INSTANCE.getFactor();
    }

    public static final Unit renderContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCount(int idx) {
        return idx;
    }

    public static final int resolveCountPrimary(int idx) {
        return -idx;
    }

    public static final ContentTransform resolveContentTransform(AnimatedContentTransitionScope animatedContentTransitionScope) {
        return AnimatedContentKt.togetherWith(
            ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default(
                null,
                (Function1) number -> DwarvenCommissionsHud.resolveCount(KotlinReflectBridge.unboxInt(number)),
                1,
                null
            ).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
            ComposeUiReflectBridge.EnterExitTransitionKt_slideOutVertically$default(
                null,
                (Function1) number -> DwarvenCommissionsHud.resolveCountPrimary(KotlinReflectBridge.unboxInt(number)),
                1,
                null
            ).plus(ComposeInteraction.fadeOut(null, 0.0F, 3))
        );
    }

    public static final Unit renderContent(String str, int idx, Composer composer, int changed) {
        renderSection(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final class HudContent {

        public static final HudContent INSTANCE = new HudContent();

        public static Function3 composableLambda = ComposableLambdaKt.composableLambdaInstance(
            192756225,
            false,
            (Function3) (columnScope, composer, number) ->
                HudContent.renderContent((ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue())
        );

        public static Function3 primaryComposableLambda = ComposableLambdaKt.composableLambdaInstance(
            -103942205,
            false,
            (Function3) (columnScope, composer, number) ->
                HudContent.renderContentPrimary((ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue())
        );

        public static Function4 secondaryComposableLambda = ComposableLambdaKt.composableLambdaInstance(
            -1434346834,
            false,
            (Function4) (animatedContentScope, str, composer, number) ->
                HudContent.renderContent(
                    (AnimatedContentScope) animatedContentScope,
                    (String) str,
                    (Composer) composer,
                    ((Number) number).intValue()
                )
        );

        public final Function3 getPrimaryComposableLambda() {
            return primaryComposableLambda;
        }

        public final Function4 getSecondaryComposableLambda() {
            return secondaryComposableLambda;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderContent(ColumnScope columnScope, Composer composer, int idx) {
            if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                DwarvenCommissionsHud.renderSection(DwarvenCommissionsMacroFeature.INSTANCE.getText(), composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderContentPrimary(ColumnScope columnScope, Composer composer, int idx) {
            if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                DwarvenCommissionsMacroFeature feature = DwarvenCommissionsMacroFeature.INSTANCE;
                String xpPerHour = String.format("%,.0f", feature.getSecondaryNestedState().getDistancePrimary());
                MacroHudComponents.renderSection("HOTM XP / HR", xpPerHour, 0L, composer, 6, 4);
                MacroHudComponents.renderSectionSecondary("Current Commission", composableLambda, composer, 54);

                List leftStats = buildLeftHudStats(feature, composer);
                List rightStats = buildRightHudStats(feature, composer);
                MacroHudComponents.renderSectionExtra(
                    leftStats,
                    rightStats,
                    composer,
                    HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
                );
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        private static List buildLeftHudStats(DwarvenCommissionsMacroFeature feature, Composer composer) {
            String totalXp = String.format("%,d", (int) feature.getSecondaryNestedState().getDistance());
            String completed = String.valueOf((int) feature.getPrimaryNestedState().getDistance());
            HudStat[] stats = new HudStat[] {
                new HudStat("Total XP", totalXp),
                new HudStat("Done", completed),
                MacroHudComponents.rememberUiValue(
                    feature.getSessionStats(),
                    HotmPowderType.MITHRIL,
                    composer,
                    48 | MacroStatsTracker.COUNT,
                    0
                ),
                MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Mining)
            };
            return CollectionsKt.listOf(stats);
        }

        private static List buildRightHudStats(DwarvenCommissionsMacroFeature feature, Composer composer) {
            HudStat[] stats = new HudStat[] {
                MacroHudComponents.createSessionTime(feature.getSessionStats()),
                MacroHudComponents.resolveTarget(),
                MacroHudComponents.rememberUiValuePrimary(
                    feature.getSessionStats(),
                    HotmPowderType.MITHRIL,
                    composer,
                    48 | MacroStatsTracker.COUNT,
                    0
                ),
                MacroHudComponents.getState(SkillXpTracker.CombatOption.Mining)
            };
            return CollectionsKt.listOf(stats);
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderContent(
            AnimatedContentScope animatedContentScope,
            String str,
            Composer composer,
            int idx
        ) {
            int dirty = idx;
            if ((idx & 48) == 0) {
                dirty = idx | (composer.changed(str) ? 32 : 16);
            }

            if (composer.shouldExecute((dirty & 145) != 144, dirty & 1)) {
                String displayText = str.isEmpty() ? "None" : str;
                TextStyle bodyMediumStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long fontSize = TextUnitKt.getSp(12);
                long textColor = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    displayText,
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
                    bodyMediumStyle,
                    composer,
                    24576,
                    0,
                    131050
                );
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
