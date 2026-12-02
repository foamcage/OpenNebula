package zip.nebula.client.feature.dungeonsolvers.terminal.solver;

import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import java.util.ArrayList;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.dungeonsolvers.terminal.MelodyPlayer;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalHudFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class TerminalSectionHudOverlay {
    public static final TerminalSectionHudOverlay INSTANCE = new TerminalSectionHudOverlay();
    public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
        155600457,
        false,
        (Function2) (composer, number) -> TerminalSectionHudOverlay.renderSectionHud(
            (Composer) composer,
            ((Number) number).intValue()
        )
    );
    public static Function2 activeComposableContent = ComposableLambdaKt.composableLambdaInstance(
        337333706,
        false,
        (Function2) (composer, number) -> TerminalSectionHudOverlay.renderSectionHudNow(
            (Composer) composer,
            ((Number) number).intValue()
        )
    );

    private TerminalSectionHudOverlay() {
    }

    public Function2 getComposableContent() {
        return composableContent;
    }

    public Function2 getActiveComposableContent() {
        return activeComposableContent;
    }

    public static Unit renderSectionHud(Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            renderSection(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderSectionHudNow(Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            renderSectionNow(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1076274608);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            CompositionLocal localHudEditMode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            Boolean editMode = (Boolean) composer2.consume(localHudEditMode);
            DungeonBossPhaseTracker.Section section = editMode
                ? new DungeonBossPhaseTracker.Section(2, 1, 3)
                : DungeonBossPhaseTracker.INSTANCE.getFallbackUi();
            List<String> lines = buildSectionLines(section, TerminalHudFeature.INSTANCE.getDetailedHud());
            renderSection(lines, composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> renderSectionAlt(idx, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    private static List<String> buildSectionLines(DungeonBossPhaseTracker.Section section, boolean detailed) {
        if (!detailed) {
            return CollectionsKt.listOf(
                "Section " + section.getNumber() + ": " + section.getDone() + "/" + section.getTotal()
            );
        }
        int totalTerminals = section.getNumber() == 2 ? 5 : 4;
        String deviceStatus = section.isDevice() ? "Done" : "Waiting";
        String gateStatus = section.isGate() ? "Open" : "Closed";
        return CollectionsKt.listOf(
            new String[]{
                "Section " + section.getNumber(),
                "Terminals: " + section.getTerminals() + "/" + totalTerminals,
                "Levers: " + section.getLevers() + "/2",
                "Device: " + deviceStatus,
                "Gate: " + gateStatus
            }
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionNow(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(29774513);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            CompositionLocal localHudEditMode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            Boolean editMode = (Boolean) composer2.consume(localHudEditMode);
            List<String> lines = buildMelodyLines(editMode);
            renderSection(lines, composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> renderSectionNow(idx, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    private static List<String> buildMelodyLines(boolean editMode) {
        if (editMode) {
            return CollectionsKt.listOf("Melody \u2022 Player: 2/3");
        }
        Iterable items = TerminalHudFeature.INSTANCE.getItems();
        List<String> lines = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(items, 10));
        for (Object item : items) {
            MelodyPlayer player = (MelodyPlayer) item;
            lines.add("Melody \u2022 " + player.getName() + ": " + player.getProgress());
        }
        return lines;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderSection(List<String> list, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-910430936);
        int dirty = idx;
        if ((idx & 6) == 0) {
            boolean listChanged = (idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list);
            dirty = idx | (listChanged ? 4 : 2);
        }

        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            HudResizeLayout.hudResizeContainer(
                null,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    489860288,
                    true,
                    (Function3) (boxScope, composer, number) -> renderSection(
                        list,
                        (BoxScope) boxScope,
                        (Composer) composer,
                        ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                384,
                3
            );
        } else {
            composer2.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> renderSectionAlt(list, idx, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    public static Unit renderSectionAlt(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit renderSectionNow(int idx, Composer composer, int changed) {
        renderSectionNow(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderSection(List<String> list, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp(2.0F));
            int measureFlags = (14 & (48 >> 3)) | (112 & (48 >> 3));
            Modifier modifier = Modifier.Companion;
            Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, measureFlags);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            composer.startReplaceGroup(-1036701941);
            for (String line : list) {
                TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long color = ThemeColors.INSTANCE.onBackground(composer, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    line,
                    null,
                    color,
                    null,
                    0L,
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
                    bodyStyle,
                    composer,
                    0,
                    0,
                    131066
                );
            }
            composer.endReplaceGroup();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderSectionAlt(List<String> list, int idx, Composer composer, int changed) {
        renderSection(list, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }
}
