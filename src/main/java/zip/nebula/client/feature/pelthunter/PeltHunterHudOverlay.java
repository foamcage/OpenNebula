package zip.nebula.client.feature.pelthunter;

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
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Locale;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class PeltHunterHudOverlay {
    public static final Function2 COMPOSABLE_CONTENT = ComposableLambdaKt.composableLambdaInstance(
        1773590259,
        false,
        (Function2) (composer, number) -> renderRootEntry((Composer) composer, ((Number) number).intValue())
    );

    private PeltHunterHudOverlay() {
    }

    public static Unit renderRootEntry(Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            renderPeltHunter(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderPeltHunter(Composer composer, int changed) {
        Composer restartComposer = composer.startRestartGroup(-1353931103);
        if (restartComposer.shouldExecute(changed != 0, changed & 1)) {
            PeltRarity peltRarity = PeltEspFeature.INSTANCE.getPeltRarity();
            MacroHudComponents.renderSection(
                "Pelt Hunter Macro",
                "rabbit_hide.png",
                null,
                PeltHunterFeature.INSTANCE.getIdle(),
                0L,
                null,
                null,
                0.0F,
                true,
                false,
                ComposableLambdaKt.rememberComposableLambda(
                    728047872,
                    true,
                    (Function3) (columnScope, innerComposer, innerChanged) -> renderPeltHunterBody(
                        peltRarity,
                        (ColumnScope) columnScope,
                        (Composer) innerComposer,
                        ((Number) innerChanged).intValue()
                    ),
                    restartComposer,
                    54
                ),
                restartComposer,
                100663350,
                6,
                756
            );
        } else {
            restartComposer.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdate = restartComposer.endRestartGroup();
        if (scopeUpdate != null) {
            scopeUpdate.updateScope(
                (Function2) (recomposer, flags) -> updatePeltHunterScope(changed, (Composer) recomposer, ((Number) flags).intValue())
            );
        }
    }

    private static Unit updatePeltHunterScope(int changed, Composer composer, int force) {
        renderPeltHunter(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderPeltHunterBody(PeltRarity peltRarity, ColumnScope columnScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            String rateText = String.format("%,.0f", PeltHunterFeature.INSTANCE.getPeltsStat().getDistancePrimary());
            MacroHudComponents.renderSection("Pelts / HR", rateText, 0L, composer, 6, 4);
            MacroHudComponents.renderSectionSecondary(
                "Current Target",
                ComposableLambdaKt.rememberComposableLambda(
                    -555958014,
                    true,
                    (Function3) (innerScope, innerComposer, innerChanged) -> renderAnimatedTarget(
                        peltRarity,
                        (ColumnScope) innerScope,
                        (Composer) innerComposer,
                        ((Number) innerChanged).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                54
            );

            List<HudStat> primaryStats = CollectionsKt.listOf(
                new HudStat[]{
                    new HudStat("Pelts", String.format("%,d", (int) PeltHunterFeature.INSTANCE.getPeltsStat().getDistance())),
                    MacroHudComponents.resolveText("Killed", PeltHunterFeature.INSTANCE.getKilledStat())
                }
            );
            List<HudStat> sessionStats = CollectionsKt.listOf(
                new HudStat[]{
                    MacroHudComponents.createSessionTime(PeltHunterFeature.INSTANCE.getSessionStats()),
                    MacroHudComponents.resolveTarget()
                }
            );
            MacroHudComponents.renderSectionExtra(
                primaryStats,
                sessionStats,
                composer,
                HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderAnimatedTarget(PeltRarity peltRarity, ColumnScope columnScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            String rarityName = peltRarity != null ? peltRarity.name() : null;
            Object remembered = composer.rememberedValue();
            if (remembered == Composer.Companion.getEmpty()) {
                Function1 transitionSpec = scope -> resolveContentTransform((AnimatedContentTransitionScope) scope);
                composer.updateRememberedValue(transitionSpec);
                remembered = transitionSpec;
            }

            AnimatedContentKt.AnimatedContent(
                rarityName,
                (Modifier) null,
                (Function1) remembered,
                null,
                "TargetText",
                null,
                PeltTargetTextContent.COMPOSABLE_CONTENT,
                composer,
                1597824,
                42
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static ContentTransform resolveContentTransform(AnimatedContentTransitionScope scope) {
        return AnimatedContentKt.togetherWith(
            ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default(
                null,
                number -> KotlinReflectBridge.unboxInt(number),
                1,
                null
            ).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
            ComposeUiReflectBridge.EnterExitTransitionKt_slideOutVertically$default(
                null,
                number -> -KotlinReflectBridge.unboxInt(number),
                1,
                null
            ).plus(ComposeInteraction.fadeOut(null, 0.0F, 3))
        );
    }

    private static String formatRarityDisplay(String rawName) {
        if (rawName == null) {
            return "None";
        }
        String lower = rawName.toLowerCase(Locale.ROOT);
        if (lower.isEmpty()) {
            return lower;
        }
        String firstChar = String.valueOf(lower.charAt(0)).toUpperCase(Locale.ROOT);
        return firstChar + lower.substring(1);
    }

    public static final class PeltTargetTextContent {
        public static final Function4 COMPOSABLE_CONTENT = ComposableLambdaKt.composableLambdaInstance(
            755778092,
            false,
            (Function4) (scope, targetName, composer, flags) -> renderTextContent(
                (AnimatedContentScope) scope,
                (String) targetName,
                (Composer) composer,
                ((Number) flags).intValue()
            )
        );

        private PeltTargetTextContent() {
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static Unit renderTextContent(AnimatedContentScope scope, String targetName, Composer composer, int changed) {
            int dirty = changed;
            if ((changed & 48) == 0) {
                dirty = changed | (composer.changed(targetName) ? 32 : 16);
            }

            if (composer.shouldExecute((dirty & 145) != 144, dirty & 1)) {
                String label = formatRarityDisplay(targetName);
                TextStyle style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long fontSize = TextUnitKt.getSp(12);
                long textColor = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    label,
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
