package zip.nebula.client.feature.hunting.hud;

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
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;

public final class ShardMacroHudCard {

    private static final int SECTION_CHANGED_FLAGS = 100859904;

    private ShardMacroHudCard() {
    }

    public static float huntingXpProgress() {
        return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Hunting);
    }

    private static int bit(boolean condition, int trueMask, int falseMask) {
        return condition ? trueMask : falseMask;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderHuntingCard(
        String title,
        String icon,
        String status,
        long accentColor,
        String badge,
        boolean touchTimestamp,
        Function3<ColumnScope, Composer, Integer, Unit> content,
        Composer composer,
        int changed
    ) {
        Composer activeComposer = composer.startRestartGroup(718492031);
        int dirty = computeHuntingCardDirty(
            activeComposer,
            title,
            icon,
            status,
            accentColor,
            badge,
            touchTimestamp,
            content,
            changed
        );
        if (activeComposer.shouldExecute((dirty & 599187) != 599186, dirty & 1)) {
            if (touchTimestamp) {
                HudLayoutRegistry.INSTANCE.getTimestamp();
            }
            Object remembered = activeComposer.rememberedValue();
            if (remembered == Composer.Companion.getEmpty()) {
                Function0<Float> provider = ShardMacroHudCard::huntingXpProgress;
                activeComposer.updateRememberedValue(provider);
                remembered = provider;
            }
            int defaultFlags = 4 | 128 | 512 | bit(accentColor == 0L, 16, 0) | bit(badge == null, 64, 0);
            MacroHudComponents.renderSection(
                title,
                icon,
                null,
                status,
                accentColor,
                (Function0) remembered,
                badge,
                0.0F,
                true,
                false,
                content,
                activeComposer,
                SECTION_CHANGED_FLAGS,
                6,
                defaultFlags
            );
        } else {
            activeComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = activeComposer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (recomposer, flags) -> {
                renderHuntingCard(
                    title,
                    icon,
                    status,
                    accentColor,
                    badge,
                    touchTimestamp,
                    content,
                    (Composer) recomposer,
                    RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    private static int computeHuntingCardDirty(
        Composer composer,
        String title,
        String icon,
        String status,
        long accentColor,
        String badge,
        boolean touchTimestamp,
        Function3<ColumnScope, Composer, Integer, Unit> content,
        int changed
    ) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty |= bit(composer.changed(title), 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= bit(composer.changed(icon), 32, 16);
        }
        if ((changed & 384) == 0) {
            dirty |= bit(composer.changed(status), 256, 128);
        }
        if ((changed & 3072) == 0) {
            dirty |= bit(composer.changed(accentColor), 2048, 1024);
        }
        if ((changed & 24576) == 0) {
            dirty |= bit(composer.changed(badge), 16384, 8192);
        }
        if ((changed & 196608) == 0) {
            dirty |= bit(composer.changed(touchTimestamp), 131072, 65536);
        }
        if ((changed & 1572864) == 0) {
            dirty |= bit(composer.changedInstance(content), 1048576, 524288);
        }
        return dirty;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderShardCard(
        String title,
        String icon,
        String status,
        long accentColor,
        String badge,
        boolean touchTimestamp,
        MacroStatsTracker.NamedEntry shardsStat,
        MacroStatsTracker sessionStats,
        Composer composer,
        int changed
    ) {
        Composer activeComposer = composer.startRestartGroup(1842910447);
        int dirty = computeShardCardDirty(
            activeComposer,
            title,
            icon,
            status,
            accentColor,
            badge,
            touchTimestamp,
            shardsStat,
            sessionStats,
            changed
        );
        if (activeComposer.shouldExecute((dirty & 4793491) != 4793490, dirty & 1)) {
            @SuppressWarnings("unchecked")
            Function3<ColumnScope, Composer, Integer, Unit> rateLambda =
                (Function3<ColumnScope, Composer, Integer, Unit>) (Object) ComposableLambdaKt.rememberComposableLambda(
                    -1094827312,
                    true,
                    (Function3) (col, innerComposer, innerFlags) -> renderShardRateContent(
                        shardsStat,
                        sessionStats,
                        (ColumnScope) col,
                        (Composer) innerComposer,
                        ((Number) innerFlags).intValue()
                    ),
                    activeComposer,
                    54
                );
            renderHuntingCard(
                title,
                icon,
                status,
                accentColor,
                badge,
                touchTimestamp,
                rateLambda,
                activeComposer,
                1572864
            );
        } else {
            activeComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = activeComposer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (recomposer, flags) -> {
                renderShardCard(
                    title,
                    icon,
                    status,
                    accentColor,
                    badge,
                    touchTimestamp,
                    shardsStat,
                    sessionStats,
                    (Composer) recomposer,
                    RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    private static int computeShardCardDirty(
        Composer composer,
        String title,
        String icon,
        String status,
        long accentColor,
        String badge,
        boolean touchTimestamp,
        MacroStatsTracker.NamedEntry shardsStat,
        MacroStatsTracker sessionStats,
        int changed
    ) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty |= bit(composer.changed(title), 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= bit(composer.changed(icon), 32, 16);
        }
        if ((changed & 384) == 0) {
            dirty |= bit(composer.changed(status), 256, 128);
        }
        if ((changed & 3072) == 0) {
            dirty |= bit(composer.changed(accentColor), 2048, 1024);
        }
        if ((changed & 24576) == 0) {
            dirty |= bit(composer.changed(badge), 16384, 8192);
        }
        if ((changed & 196608) == 0) {
            dirty |= bit(composer.changed(touchTimestamp), 131072, 65536);
        }
        if ((changed & 1572864) == 0) {
            dirty |= bit(composer.changedInstance(shardsStat), 1048576, 524288);
        }
        if ((changed & 12582912) == 0) {
            dirty |= bit(composer.changedInstance(sessionStats), 8388608, 4194304);
        }
        return dirty;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderShardRateContent(
        MacroStatsTracker.NamedEntry shardsStat,
        MacroStatsTracker sessionStats,
        ColumnScope columnScope,
        Composer composer,
        int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            String rateStr = String.format("%,.0f", shardsStat.getDistancePrimary());
            MacroHudComponents.renderSection("Shards / HR", rateStr, 0L, composer, 6, 4);
            List<HudStat> primaryColumn = CollectionsKt.listOf(
                new HudStat("Shards", String.format("%,d", (int) shardsStat.getDistance())),
                MacroHudComponents.rememberUiValuePrimary(sessionStats, composer, MacroStatsTracker.COUNT),
                MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Hunting)
            );
            List<HudStat> secondaryColumn = CollectionsKt.listOfNotNull(
                MacroHudComponents.createSessionTime(sessionStats),
                MacroHudComponents.resolveTarget(),
                MacroHudComponents.getState(SkillXpTracker.CombatOption.Hunting)
            );
            MacroHudComponents.renderSectionExtra(
                primaryColumn,
                secondaryColumn,
                composer,
                HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
