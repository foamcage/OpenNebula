package zip.nebula.client.ui.screen.mainmenu;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.SemanticsPropertiesKt;
import androidx.compose.ui.semantics.SemanticsPropertyReceiver;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.screen.core.MainMenuOverlayUi;
import zip.nebula.client.ui.screen.core.MainMenuOverlayUi.TitleScreenMetrics;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class MainMenuHeroLayoutUi {
    private MainMenuHeroLayoutUi() {
    }

    public static int computeNineActionsDirty(
            Composer composer,
            Function0 a1,
            Function0 a2,
            Function0 a3,
            Function0 a4,
            Function0 a5,
            Function0 a6,
            Function0 a7,
            Function0 a8,
            Function0 a9,
            int changed,
            boolean ninthDefaulted
    ) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty |= composer.changedInstance(a1) ? 4 : 2;
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(a2) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(a3) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changedInstance(a4) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            dirty |= composer.changedInstance(a5) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            dirty |= composer.changedInstance(a6) ? 131072 : 65536;
        }
        if ((changed & 1572864) == 0) {
            dirty |= composer.changedInstance(a7) ? 1048576 : 524288;
        }
        if ((changed & 12582912) == 0) {
            dirty |= composer.changedInstance(a8) ? 8388608 : 4194304;
        }
        if (ninthDefaulted) {
            dirty |= 100663296;
        } else if ((changed & 100663296) == 0) {
            dirty |= composer.changedInstance(a9) ? 67108864 : 33554432;
        }
        return dirty;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderHeroColumn(
            Function0 onSingleplayer,
            Function0 onMultiplayer,
            Function0 onRealms,
            Function0 onSettings,
            Function0 onAccessibility,
            Function0 onLanguage,
            Function0 onMods,
            Function0 onQuit,
            Function0 onProxies,
            Modifier modifier,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(-397884252);
        int dirty = computeNineActionsDirty(
                composer,
                onSingleplayer,
                onMultiplayer,
                onRealms,
                onSettings,
                onAccessibility,
                onLanguage,
                onMods,
                onQuit,
                onProxies,
                changed,
                false
        );
        if ((defaultFlags & 512) != 0) {
            dirty |= 805306368;
        } else if ((changed & 805306368) == 0) {
            dirty |= composer.changed(modifier) ? 536870912 : 268435456;
        }
        if (composer.shouldExecute((dirty & 306783379) != 306783378, dirty & 1)) {
            if ((defaultFlags & 512) != 0) {
                modifier = Modifier.Companion;
            }
            int colFlags = 384 | 14 & dirty >> 27;
            MeasurePolicy outerColPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(),
                    Alignment.Companion.getCenterHorizontally(),
                    composer,
                    14 & colFlags >> 3 | 112 & colFlags >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, outerColPolicy, modifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            SpacerKt.Spacer(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), composer, 0);
            MeasurePolicy centerColPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(TitleScreenMetrics.INSTANCE.getSECTION_SPACING()),
                    Alignment.Companion.getCenterHorizontally(),
                    composer,
                    54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, centerColPolicy, Modifier.Companion);
            Object titleSemantics = composer.rememberedValue();
            if (titleSemantics == Composer.Companion.getEmpty()) {
                Function1 cb = receiver -> {
                    SemanticsPropertiesKt.setContentDescription(
                            (SemanticsPropertyReceiver) receiver,
                            "Nebula game title"
                    );
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cb);
                titleSemantics = cb;
            }
            MainMenuOverlayUi.renderSection(
                    ComposeUiReflectBridge.SemanticsModifierKt_semantics$default(
                            Modifier.Companion,
                            false,
                            (Function1) titleSemantics,
                            1,
                            null
                    ),
                    composer,
                    0,
                    0
            );
            renderButtonColumn(
                    onSingleplayer,
                    onMultiplayer,
                    onRealms,
                    onSettings,
                    onAccessibility,
                    onLanguage,
                    onMods,
                    onQuit,
                    onProxies,
                    composer,
                    dirty & 0x0FFFFFFE
            );
            composer.endNode();
            SpacerKt.Spacer(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), composer, 0);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Modifier capturedMod = modifier;
            scope.updateScope((Function2) (c, n) -> {
                renderHeroColumn(
                        onSingleplayer,
                        onMultiplayer,
                        onRealms,
                        onSettings,
                        onAccessibility,
                        onLanguage,
                        onMods,
                        onQuit,
                        onProxies,
                        capturedMod,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1),
                        defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderButtonColumn(
            Function0 onSingleplayer,
            Function0 onMultiplayer,
            Function0 onRealms,
            Function0 onSettings,
            Function0 onAccessibility,
            Function0 onLanguage,
            Function0 onMods,
            Function0 onQuit,
            Function0 onProxies,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(-1433228381);
        int dirty = computeNineActionsDirty(
                composer,
                onSingleplayer,
                onMultiplayer,
                onRealms,
                onSettings,
                onAccessibility,
                onLanguage,
                onMods,
                onQuit,
                onProxies,
                changed,
                false
        );
        if (composer.shouldExecute((dirty & 38347923) != 38347922, dirty & 1)) {
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(TitleScreenMetrics.INSTANCE.getBUTTON_SPACING()),
                    Alignment.Companion.getCenterHorizontally(),
                    composer,
                    54
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer,
                    colPolicy,
                    ComposeLayout.width(Modifier.Companion, TitleScreenMetrics.INSTANCE.getCOLUMN_WIDTH())
            );
            MainMenuOverlayUi.renderSection(
                    "Singleplayer",
                    onSingleplayer,
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    "Start singleplayer game",
                    false,
                    composer,
                    3462 | 112 & dirty << 3,
                    16
            );
            MainMenuOverlayUi.renderSection(
                    "Multiplayer",
                    onMultiplayer,
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    "Join multiplayer game",
                    false,
                    composer,
                    3462 | 112 & dirty,
                    16
            );
            SpacerKt.Spacer(
                    ComposeLayout.height(Modifier.Companion, TitleScreenMetrics.INSTANCE.getGROUP_GAP_HEIGHT()),
                    composer,
                    6
            );
            MainMenuButtonsUi.renderActionIconRow(
                    onRealms,
                    onSettings,
                    onAccessibility,
                    onLanguage,
                    onMods,
                    onQuit,
                    onProxies,
                    composer,
                    (dirty >> 6) & 0x3FFFFE
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderButtonColumn(
                        onSingleplayer,
                        onMultiplayer,
                        onRealms,
                        onSettings,
                        onAccessibility,
                        onLanguage,
                        onMods,
                        onQuit,
                        onProxies,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }
}
