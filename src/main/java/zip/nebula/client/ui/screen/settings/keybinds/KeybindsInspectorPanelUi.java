package zip.nebula.client.ui.screen.settings.keybinds;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.List;
import kotlin.Triple;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.config.setting.ConflictEntry;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.feature.mining.hotm.HotmValidationSeverity;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.settings.KeybindsManagerScreen;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.input.KeybindConflictBanner;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.KeybindDisplayFormatter;

public final class KeybindsInspectorPanelUi {

    private KeybindsInspectorPanelUi() {
    }

    private static int dirtyListSlot1Bit(Composer composer, List list, int idx) {
        boolean changed = (idx & 64) == 0 ? composer.changed(list) : composer.changedInstance(list);
        return changed ? 32 : 16;
    }

    private static int dirtyErrorSlot3Bit(
            Composer composer, KeybindsManagerScreen.KeybindValidationError error, int changed
    ) {
        boolean modified = (changed & 4096) == 0 ? composer.changed(error) : composer.changedInstance(error);
        return modified ? 2048 : 1024;
    }

    @Composable
    public static void renderSelectedKeyInspector(
            Key key, List list, Function2 block, Function1 callback, Function1 callback2,
            Function1 callback3, Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1818550688);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(key) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyListSlot1Bit(composer2, list, idx);
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(block) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(callback2) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback3) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(modifier) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 64) != 0) {
                modifier = Modifier.Companion;
            }
            MeasurePolicy outerBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerBoxPolicy, modifier);
            composer2.startReplaceGroup(784760419);
            if (key == null) {
                composer2.startReplaceGroup(784683104);
                NebulaUiPrimitives.renderSectionAlt(
                        "keyboard", "Pick a key", "Click a key to see and edit everything bound to it.",
                        null, null, composer2, 438, 24
                );
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(784906056);
                composer2.endReplaceGroup();
                String keyText = new Keybind(key).getText();
                MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                        Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
                );
                ComposeLayoutHelpers.beginLayoutNode(
                        composer2, colPolicy, ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
                );
                ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

                Modifier headerMod = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                        ComposeUnits.dp(24.0F), ComposeUnits.dp(16.0F),
                        ComposeUnits.dp(24.0F), ComposeUnits.dp(12.0F)
                );
                MeasurePolicy headerPolicy = RowKt.rowMeasurePolicy(
                        ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                        Alignment.Companion.getCenterVertically(), composer2, 54
                );
                ComposeLayoutHelpers.beginLayoutNode(composer2, headerPolicy, headerMod);
                RowScope rowScope = RowScopeInstance.INSTANCE;

                MeasurePolicy titleColPolicy = ColumnKt.columnMeasurePolicy(
                        ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer2, 6
                );
                ComposeLayoutHelpers.beginLayoutNode(
                        composer2, titleColPolicy, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2)
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        keyText, null, ThemeColors.INSTANCE.onBackground(composer2, 6), null,
                        TextUnitKt.getSp(15), null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                        NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24576, 0, 131050
                );
                String countSummary = switch (list.size()) {
                    case 0 -> "Nothing bound";
                    case 1 -> "1 bind";
                    default -> list.size() + " binds";
                };
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        countSummary, null, ThemeColors.INSTANCE.onSurface(composer2, 6), null,
                        TextUnitKt.getSp(12), null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                        NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24576, 0, 131050
                );
                composer2.endNode();

                boolean unbindAllChanged = ((index & 57344) == 16384)
                        | ((index & 112) == 32 || ((index & 64) != 0 && composer2.changedInstance(list)));
                Object rememberedUnbindAll = composer2.rememberedValue();
                if (unbindAllChanged || rememberedUnbindAll == Composer.Companion.getEmpty()) {
                    rememberedUnbindAll = (Function0) () -> KeybindsManagerScreen.resolveTransformCallback(
                            callback2, list
                    );
                    composer2.updateRememberedValue(rememberedUnbindAll);
                }
                NebulaUiPrimitives.renderSection(
                        "Unbind all", (Function0) rememberedUnbindAll, null, "eraser",
                        ButtonStyleVariant.Danger, !list.isEmpty(), composer2, 27654, 4
                );
                composer2.endNode();

                if (list.isEmpty()) {
                    composer2.startReplaceGroup(1541743638);
                    NebulaUiPrimitives.renderSectionAlt(
                            "keyboard", "Nothing on " + keyText,
                            "Drag a keybind from the list onto it, or pick one in the list and then click the key.",
                            ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2),
                            null, composer2, 390, 16
                    );
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1542105191);
                    LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
                    Modifier listBoxMod = ComposeLayout.fillMaxWidth(
                            ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1
                    );
                    MeasurePolicy listBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(
                            Alignment.Companion.getTopStart(), false
                    );
                    ComposeLayoutHelpers.beginLayoutNode(composer2, listBoxPolicy, listBoxMod);
                    BoxScope boxScope = BoxScopeInstance.INSTANCE;

                    PaddingValues pad = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4$default(
                            ComposeUnits.dp(24.0F), 0.0F, ComposeUnits.dp(24.0F), ComposeUnits.dp(24.0F), 2, null
                    );
                    boolean builderChanged = ((index & 112) == 32
                            || ((index & 64) != 0 && composer2.changedInstance(list)))
                            | ((index & 896) == 256)
                            | ((index & 7168) == 2048)
                            | ((index & 458752) == 131072);
                    Object rememberedBuilder = composer2.rememberedValue();
                    if (builderChanged || rememberedBuilder == Composer.Companion.getEmpty()) {
                        rememberedBuilder = (Function1) (scope -> KeybindsManagerScreen.resolveBinds(
                                list, block, callback, callback3, (LazyListScope) scope
                        ));
                        composer2.updateRememberedValue(rememberedBuilder);
                    }
                    LazyDslKt.LazyColumn(
                            ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                            lazyListState, pad, false, null, null, null, false, null, null,
                            (Function1) rememberedBuilder, composer2, 390, 0, 1016
                    );
                    ThemedScrollbars.renderVerticalLazyListScrollbar(
                            boxScope, lazyListState, null, null, 0.0F, 0.0F, null, composer2, 6, 62
                    );
                    composer2.endNode();
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier cMod = modifier;
            scopeUpdateScope.updateScope(
                    (composer, number) -> KeybindsManagerScreen.renderContentAlt(
                            key, list, block, callback, callback2, callback3, cMod, idx, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderStatusBanner(
            String str, String str2, int idx, KeybindsManagerScreen.KeybindValidationError keybindValidationError,
            Function0 action, Composer composer2, int changed
    ) {
        composer2 = composer2.startRestartGroup(363730597);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(str) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= dirtyErrorSlot3Bit(composer2, keybindValidationError, changed);
        }
        if ((changed & 24576) == 0) {
            index |= composer2.changedInstance(action) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            long primary = ThemeColors.INSTANCE.primary(composer2, 6);
            String modSuffix = idx != 0 ? " to " + KeybindDisplayFormatter.INSTANCE.resolveText(idx, "...") : "";
            Triple statusTriple;
            if (str2 != null) {
                composer2.startReplaceGroup(1652764655);
                composer2.endReplaceGroup();
                statusTriple = new Triple(
                        "keyboard", ComposeGraphics.colorBox(primary), "Drop on a key to bind " + str2 + modSuffix + "."
                );
            } else if (str != null) {
                composer2.startReplaceGroup(1652768236);
                composer2.endReplaceGroup();
                String msg = idx != 0
                        ? "Click a key to bind " + str + modSuffix + "."
                        : "Click a key to bind " + str + ". Hold Ctrl, Alt or Shift to bind a combination.";
                statusTriple = new Triple("keyboard", ComposeGraphics.colorBox(primary), msg);
            } else if (keybindValidationError != null) {
                composer2.startReplaceGroup(-303465494);
                Object rememberedFormatter = composer2.rememberedValue();
                if (rememberedFormatter == Composer.Companion.getEmpty()) {
                    rememberedFormatter = (Function1) (entry -> KeybindsManagerScreen.resolveCharSequence(
                            (ConflictEntry) entry
                    ));
                    composer2.updateRememberedValue(rememberedFormatter);
                }
                String formatted = KotlinStringUtils.joinToString(
                        keybindValidationError.getConflictDetail().getEntries(), ", ", (Function1) rememberedFormatter
                );
                long blockedColor = KeybindConflictBanner.resolveConflictColor(HotmValidationSeverity.BLOCKED, composer2, 6);
                statusTriple = new Triple(
                        "circle-x", ComposeGraphics.colorBox(blockedColor),
                        keybindValidationError.getEntryName() + " wasn't bound: macro keybind conflict with " + formatted + "."
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1652788003);
                statusTriple = new Triple(
                        "info", ComposeGraphics.colorBox(ThemeColors.INSTANCE.onSurface(composer2, 6)),
                        "Click a key to see its binds. Drag a keybind from the list onto a key to bind it."
                );
                composer2.endReplaceGroup();
            }

            String iconName = (String) statusTriple.component1();
            long targetColor = ComposeGraphics.colorUnbox((Color) statusTriple.component2());
            String message = (String) statusTriple.component3();
            State colorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    targetColor, null, null, null, composer2, 0, 14
            );
            long animatedColor = ComposeGraphics.colorUnbox((Color) colorState.getValue());

            Modifier barMod = ComposeLayout.paddingHVDefault(
                    ComposeLayout.height(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(52.0F)
                    ),
                    ComposeUnits.dp(24.0F), 0.0F, 2
            );
            Horizontal spacing = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    spacing, Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, barMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            Painter painter = ComposeImageResources.rememberIconPainter(iconName, composer2, 0);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    painter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F)),
                    animatedColor, composer2, 432 | Painter.$stable, 0
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    message, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    animatedColor, null, TextUnitKt.getSp(12), null, null, null, 0L, null, null, 0L,
                    ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24576, 24960, 110568
            );
            if (str != null && str2 == null) {
                composer2.startReplaceGroup(-1345368885);
                NebulaUiPrimitives.renderSection(
                        "Cancel", action, null, null, ButtonStyleVariant.Ghost, false,
                        composer2, 24582 | (112 & (index >> 9)), 44
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1345276319);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> KeybindsManagerScreen.renderContent(
                            str, str2, idx, keybindValidationError, action, changed,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }
}
