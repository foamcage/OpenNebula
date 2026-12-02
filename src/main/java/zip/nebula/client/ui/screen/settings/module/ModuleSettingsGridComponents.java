package zip.nebula.client.ui.screen.settings.module;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.settings.ModuleSettingsView;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class ModuleSettingsGridComponents {

    private ModuleSettingsGridComponents() {
    }

    private static int dirtyModuleBit(Composer composer, ModuleBase moduleBase, int idx) {
        boolean changed = (idx & 8) == 0 ? composer.changed(moduleBase) : composer.changedInstance(moduleBase);
        return changed ? 4 : 2;
    }

    private static int dirtyListSlot0Bit(Composer composer, List list, int idx) {
        boolean changed = (idx & 8) == 0 ? composer.changed(list) : composer.changedInstance(list);
        return changed ? 4 : 2;
    }

    private static int dirtyListSlot1Bit(Composer composer, List list, int idx) {
        boolean changed = (idx & 64) == 0 ? composer.changed(list) : composer.changedInstance(list);
        return changed ? 32 : 16;
    }

    private static int dirtyModuleSlot2Bit(Composer composer, ModuleBase moduleBase, int idx) {
        boolean changed = (idx & 512) == 0 ? composer.changed(moduleBase) : composer.changedInstance(moduleBase);
        return changed ? 256 : 128;
    }

    private static int dirtyModuleSlot3Bit(Composer composer, ModuleBase moduleBase, int idx) {
        boolean changed = (idx & 4096) == 0 ? composer.changed(moduleBase) : composer.changedInstance(moduleBase);
        return changed ? 2048 : 1024;
    }

    private static long readColorState(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static boolean readBoolState(State state) {
        return (Boolean) state.getValue();
    }

    @Composable
    public static void renderCategoryHeader(
            String str, boolean flag, Modifier modifier, Function2 block,
            Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-308860458);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(block) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 8) != 0) {
                block = null;
            }
            long titleTarget;
            if (flag) {
                composer2.startReplaceGroup(-462148637);
                titleTarget = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-462147647);
                titleTarget = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            }
            State titleColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    titleTarget, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12
            );
            long lineTarget;
            if (flag) {
                composer2.startReplaceGroup(-462141304);
                lineTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-462139256);
                lineTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.divider(composer2, 6), 0.5F);
                composer2.endReplaceGroup();
            }
            State lineColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    lineTarget, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12
            );
            Modifier rowMod = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            Horizontal spacing = ComposeLayout.spacedBy(ComposeUnits.dp(12.0F));
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(
                    spacing, Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str, null, readColorState(titleColorState), null, TextUnitKt.getSp(18),
                    null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getTITLE_STYLE(), composer2, 24576 | (14 & index), 0, 131050
            );
            Modifier lineMod = ComposeLayout.height(
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    ComposeUnits.dp(0.5F)
            );
            BoxKt.Box(ComposeGraphics.backgroundDefault(lineMod, readColorState(lineColorState), null, 2), composer2, 0);
            if (block == null) {
                composer2.startReplaceGroup(-1108878721);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-728506942);
                block.invoke(composer2, 14 & (index >> 9));
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            final Function2 capturedBlock = block;
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsView.composeContentExtra(
                            str, flag, capturedMod, capturedBlock, idx, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderModuleCard(
            ModuleBase moduleBase, boolean flag, boolean flag2, Function0 action,
            Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1111748121);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyModuleBit(composer2, moduleBase, idx);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(flag2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(modifier) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                flag = false;
            }
            if ((defaultFlags & 4) != 0) {
                flag2 = false;
            }
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                    composer2, InteractionSourceKt::MutableInteractionSource
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            boolean hasSettings = !moduleBase.getConfigManager().getCategories().isEmpty();
            long accent = ModuleSettingsView.resolveTimestampForModuleBase(
                    moduleBase, composer2, ModuleBase.STABILITY_FLAGS | (14 & index)
            );

            long borderTarget;
            if (flag || flag2) {
                composer2.startReplaceGroup(1056929081);
                composer2.endReplaceGroup();
                borderTarget = ComposeGraphics.colorWithAlpha(accent, 0.6F);
            } else if (readBoolState(hoveredState)) {
                composer2.startReplaceGroup(1056930713);
                composer2.endReplaceGroup();
                borderTarget = ComposeGraphics.colorWithAlpha(accent, 0.4F);
            } else {
                composer2.startReplaceGroup(1056932334);
                borderTarget = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            State borderState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    borderTarget, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12
            );

            long tintTarget;
            if (flag || flag2) {
                composer2.startReplaceGroup(1056938906);
                composer2.endReplaceGroup();
                tintTarget = ComposeGraphics.colorWithAlpha(accent, 0.08F);
            } else if (readBoolState(hoveredState)) {
                composer2.startReplaceGroup(1056940986);
                tintTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.02F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1056942450);
                composer2.endReplaceGroup();
                tintTarget = ComposeGraphics.colorTransparent();
            }
            State tintState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    tintTarget, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12
            );

            Modifier baseBg = ComposeGraphics.backgroundDefault(
                    ComposeGraphics.backgroundDefault(
                            ClipKt.clip(ComposeLayout.height(modifier, ComposeUnits.dp(110.0F)), ModuleSettingsView.CORNER_SHAPE),
                            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.5F), null, 2
                    ),
                    readColorState(tintState), null, 2
            );
            Modifier cardMod = ComposeLayout.paddingAll(
                    ComposeInteraction.pointerHoverIcon(
                            ComposeInteraction.clickable(
                                    ComposeGraphics.border(
                                            baseBg, ComposeUnits.dp(1.0F), readColorState(borderState), ModuleSettingsView.CORNER_SHAPE
                                    ),
                                    interactionSource, null, false, null, null, action, 28
                            ),
                            PointerIcon.Companion.getHand(), false, 2
                    ),
                    ComposeUnits.dp(16.0F)
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, cardMod);
            Vertical colSpacing = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    colSpacing, Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, colPolicy, ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
            );
            Horizontal rowSpacing = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    rowSpacing, Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, rowPolicy, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;
            renderModuleIcon(
                    moduleBase, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(16.0F)), accent,
                    composer2, 48 | ModuleBase.STABILITY_FLAGS | (14 & index), 0
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    moduleBase.getModuleName(),
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    ThemeColors.INSTANCE.onBackground(composer2, 6), null, TextUnitKt.getSp(15),
                    null, null, null, 0L, null, null, 0L, ComposeGraphics.textOverflowEllipsis(),
                    false, 1, 0, null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer2, 24576, 24960, 110568
            );
            if (hasSettings) {
                composer2.startReplaceGroup(-1799770686);
                Painter gear = ComposeImageResources.rememberIconPainter("setting", composer2, 6);
                long gearColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                        gear, "Settings", ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(14.0F)),
                        gearColor, composer2, 432 | Painter.$stable, 0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1799482789);
                composer2.endReplaceGroup();
            }
            composer2.endNode();

            String desc = moduleBase.getDescription().isEmpty()
                    ? "No description provided."
                    : moduleBase.getDescription();
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long descColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    desc, null, descColor, null, TextUnitKt.getSp(12), null, null, null, 0L, null, null,
                    TextUnitKt.getSp(16), ComposeGraphics.textOverflowEllipsis(), false, 2, 0, null,
                    bodyStyle, composer2, 24576, 25008, 108522
            );
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean cFlag = flag;
            final boolean cFlag2 = flag2;
            final Modifier cMod = modifier;
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsView.composeContent(
                            moduleBase, cFlag, cFlag2, action, cMod, idx, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderModuleIcon(
            ModuleBase moduleBase, Modifier modifier, long longVal,
            Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(1510340771);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyModuleBit(composer2, moduleBase, idx);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= ((defaultFlags & 4) == 0 && composer2.changed(longVal)) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 4) != 0) {
                    index &= -897;
                }
            } else {
                if ((defaultFlags & 2) != 0) {
                    modifier = Modifier.Companion;
                }
                if ((defaultFlags & 4) != 0) {
                    longVal = ModuleSettingsView.resolveTimestampForModuleBase(
                            moduleBase, composer2, ModuleBase.STABILITY_FLAGS | (14 & index)
                    );
                    index &= -897;
                }
            }
            composer2.endDefaults();
            String iconName = moduleBase.getIconName();
            if (iconName == null) {
                ScopeUpdateScope earlyScope = composer2.endRestartGroup();
                if (earlyScope != null) {
                    final Modifier cMod = modifier;
                    final long cColor = longVal;
                    earlyScope.updateScope(
                            (composer, number) -> ModuleSettingsView.composeContentPrimary(
                                    moduleBase, cMod, cColor, idx, defaultFlags,
                                    (Composer) composer, ((Number) number).intValue()
                            )
                    );
                }
                return;
            }
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    ComposeImageResources.rememberIconPainter("modules/" + iconName, composer2, 0),
                    null, modifier, longVal, composer2,
                    48 | Painter.$stable | (896 & (index << 3)) | (7168 & (index << 3)), 0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            final Modifier cMod = modifier;
            final long cColor = longVal;
            scopeUpdateScope2.updateScope(
                    (composer, number) -> ModuleSettingsView.composeContent(
                            moduleBase, cMod, cColor, idx, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderModuleGrid(
            List list, boolean flag, ModuleBase moduleBase, Function1 callback,
            float floatVal, Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(1668672167);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyListSlot0Bit(composer2, list, idx);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= dirtyModuleSlot2Bit(composer2, moduleBase, idx);
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(floatVal) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                floatVal = ComposeUnits.dp(240.0F);
            }
            boolean ratioChanged = (index & 57344) == 16384;
            final float capturedRatio = floatVal;
            MeasurePolicy measurePolicy = (MeasurePolicy) ComposeStateUtils.remember(
                    composer2, ratioChanged, () -> new ModuleSettingsView.LayoutMeasurePolicy(capturedRatio)
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Modifier.Companion);
            composer2.startReplaceGroup(-1165142421);
            for (Object item : list) {
                ModuleBase candidate = (ModuleBase) item;
                boolean isSelected = moduleBase == candidate;
                boolean clickChanged = ((index & 7168) == 2048) | composer2.changedInstance(candidate);
                Object rememberedClick = composer2.rememberedValue();
                if (clickChanged || rememberedClick == Composer.Companion.getEmpty()) {
                    rememberedClick = (Function0) () -> ModuleSettingsView.onFunction(callback, candidate);
                    composer2.updateRememberedValue(rememberedClick);
                }
                renderModuleCard(
                        candidate, flag, isSelected, (Function0) rememberedClick, null,
                        composer2, ModuleBase.STABILITY_FLAGS | (112 & index), 16
                );
            }
            composer2.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final float cRatio = floatVal;
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsView.composeContentAlt(
                            list, flag, moduleBase, callback, cRatio, idx, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderCategorySection(
            String str, List list, boolean flag, ModuleBase moduleBase,
            Function1 callback, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(1011242173);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyListSlot1Bit(composer2, list, idx);
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= dirtyModuleSlot3Bit(composer2, moduleBase, idx);
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(callback) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(16.0F)), Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, measurePolicy, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
            );
            renderCategoryHeader(str, flag, null, null, composer2, (14 & index) | (112 & (index >> 3)), 12);
            renderModuleGrid(
                    list, flag, moduleBase, callback, 0.0F, composer2,
                    (14 & (index >> 3)) | (112 & (index >> 3)) | (ModuleBase.STABILITY_FLAGS << 6)
                            | (896 & (index >> 3)) | (7168 & (index >> 3)),
                    16
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsView.composeContentAlt(
                            str, list, flag, moduleBase, callback, idx,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }
}
