package zip.nebula.client.ui.screen.settings.keybinds;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.OffsetKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.config.setting.ConflictInfo;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindConflictSummary;
import zip.nebula.client.config.setting.KeybindEntry;
import zip.nebula.client.feature.mining.hotm.HotmValidationSeverity;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.core.KeyboardLayoutVisualizer;
import zip.nebula.client.ui.screen.settings.ClientSettingsScreen;
import zip.nebula.client.ui.screen.settings.KeybindEditorState;
import zip.nebula.client.ui.screen.settings.KeybindsManagerScreen;
import zip.nebula.client.ui.screen.settings.ModuleNavigationState;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.input.KeybindCaptureWidget;
import zip.nebula.client.ui.widget.input.KeybindConflictBanner;
import zip.nebula.client.ui.widget.input.KeyboardLayoutStandard;
import zip.nebula.client.ui.widget.surface.SettingRowContainer;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.KeybindDisplayFormatter;

public final class KeybindsItemComponents {

    private KeybindsItemComponents() {
    }

    private static int dirtyEntryBit(Composer composer, KeybindEntry entry, int idx) {
        boolean changed = (idx & 8) == 0 ? composer.changed(entry) : composer.changedInstance(entry);
        return changed ? 4 : 2;
    }

    public static Key findSmallestHitKey(Map keyBoundsMap, long pointOffset) {
        Entry bestEntry = null;
        float bestArea = Float.MAX_VALUE;
        for (Object item : keyBoundsMap.entrySet()) {
            Entry entry = (Entry) item;
            Rect rect = (Rect) entry.getValue();
            if (!ComposeUnits.rectContains(rect, pointOffset)) {
                continue;
            }
            float area = (rect.getRight() - rect.getLeft()) * (rect.getBottom() - rect.getTop());
            if (bestEntry == null || Float.compare(bestArea, area) > 0) {
                bestEntry = entry;
                bestArea = area;
            }
        }
        return bestEntry != null ? (Key) bestEntry.getKey() : null;
    }

    public static void navigateToEntrySettings(
            NavController navController, ModuleNavigationState moduleNavigationState, KeybindEntry keybindEntry
    ) {
        switch (keybindEntry) {
            case KeybindEntry.SettingBind settingBind -> {
                ModuleBase module = settingBind.getDescriptor().getModule();
                String categoryName = settingBind.getDescriptor().getCategoryName();
                if (module == null) {
                    ClientSettingsScreen.setSelectedCategoryName(categoryName);
                    navController.navigate("settings");
                } else {
                    moduleNavigationState.setActiveGroup(module, categoryName);
                    ModuleNavigationState.openModuleDefault(moduleNavigationState, module, null, 2, null);
                    navController.navigate("modules");
                }
            }
            case KeybindEntry.CommandBind ignored -> navController.navigate("keybinds");
            case null, default -> throw new NoWhenBranchMatchedException();
        }
    }

    public static void assignEntryKeybind(
            KeybindEditorState editorState, MutableState activeIdState, MutableState flashKeyState,
            MutableState errorState, MutableState selectedKeyState, KeybindEntry entry, Key targetKey
    ) {
        activeIdState.setValue(null);
        Keybind candidate = new Keybind(targetKey, KeybindDisplayFormatter.INSTANCE.getCount()).getKeybind();
        ConflictInfo conflict = editorState.assignKeybind(entry, candidate);
        if (conflict != null) {
            flashKeyState.setValue(targetKey);
            errorState.setValue(new KeybindsManagerScreen.KeybindValidationError(entry.getDisplayName(), conflict));
        } else {
            errorState.setValue(null);
            selectedKeyState.setValue(targetKey);
        }
    }

    @Composable
    public static void renderBoundEntryRow(
            KeybindEntry keybindEntry, Function1 callback, Function0 action,
            Function0 action2, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(-1157040496);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyEntryBit(composer2, keybindEntry, idx);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action2) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            boolean entryChanged = (index & 14) == 4 || ((index & 8) != 0 && composer2.changed(keybindEntry));
            Object rememberedConflict = composer2.rememberedValue();
            if (entryChanged || rememberedConflict == Composer.Companion.getEmpty()) {
                rememberedConflict = keybindEntry.getCurrentConflict();
                composer2.updateRememberedValue(rememberedConflict);
            }
            ConflictInfo baseConflict = (ConflictInfo) rememberedConflict;
            MutableState transientConflictState = (MutableState) ComposeStateUtils.remember(
                    composer2, () -> ComposeStateUtils.mutableStateOf(null)
            );
            Function2 clearTask = (Function2) ComposeStateUtils.remember(
                    composer2, () -> new KeybindsTasksAndAdapters.ClearConflictTask(transientConflictState, null)
            );
            EffectsKt.LaunchedEffect(keybindEntry.getBoundKey(), clearTask, composer2, Keybind.STABILITY_FLAGS);

            ConflictInfo effectiveConflict = baseConflict != null
                    ? baseConflict
                    : (ConflictInfo) transientConflictState.getValue();
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, colPolicy, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
            );

            List subtitleParts = new ArrayList();
            if (!keybindEntry.getCategoryName().isEmpty()) {
                subtitleParts.add(keybindEntry.getCategoryName());
            }
            if (!keybindEntry.getSubCategory().isEmpty()) {
                subtitleParts.add(keybindEntry.getSubCategory());
            }
            Function2 rowTrailing = ComposableLambdaKt.rememberComposableLambda(
                    6370394, true,
                    (Function2) (c, num) -> KeybindsManagerScreen.renderContentAlt(
                            keybindEntry, callback, effectiveConflict, action2, action, transientConflictState,
                            (Composer) c, ((Number) num).intValue()
                    ),
                    composer2, 54
            );
            SettingRowContainer.renderSection(
                    keybindEntry.getDisplayName(), KotlinStringUtils.joinToString(subtitleParts, " \u00b7 "),
                    null, null, rowTrailing, composer2, 24576, 12
            );
            if (effectiveConflict == null) {
                composer2.startReplaceGroup(-353890374);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-353890373);
                KeybindConflictBanner.renderConflictBanner(
                        effectiveConflict, 0.0F, composer2, ConflictInfo.COMPOSE_STABILITY, 2
                );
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
                            keybindEntry, callback, action, action2, idx,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static Unit renderBoundEntryControls(
            KeybindEntry keybindEntry, Function1 callback, ConflictInfo conflictInfo2,
            Function0 unbindAction, Function0 openSettingsAction, MutableState transientState,
            Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)),
                    Alignment.Companion.getCenterVertically(), composer, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, Modifier.Companion);
            Keybind boundKey = keybindEntry.getBoundKey();

            boolean entryChanged = composer.changedInstance(keybindEntry);
            Object rememberedChecker = composer.rememberedValue();
            if (entryChanged || rememberedChecker == Composer.Companion.getEmpty()) {
                rememberedChecker = (Function1) (kb -> keybindEntry.checkConflictForKey((Keybind) kb));
                composer.updateRememberedValue(rememberedChecker);
            }
            Modifier captureMod = ComposeLayout.paddingLTRB(
                    Modifier.Companion, 0.0F, 0.0F, ComposeUnits.dp(4.0F), 0.0F, 11
            );
            boolean cbChanged = composer.changed(callback);
            Object rememberedOnCapture = composer.rememberedValue();
            if (cbChanged || rememberedOnCapture == Composer.Companion.getEmpty()) {
                rememberedOnCapture = (Function1) (kb -> KeybindsManagerScreen.resolveTransformCallbackExtra(
                        callback, (Keybind) kb
                ));
                composer.updateRememberedValue(rememberedOnCapture);
            }
            Object rememberedOnConflict = composer.rememberedValue();
            if (rememberedOnConflict == Composer.Companion.getEmpty()) {
                rememberedOnConflict = (Function1) (ci -> KeybindsManagerScreen.resolveUiStateExtra(
                        transientState, (ConflictInfo) ci
                ));
                composer.updateRememberedValue(rememberedOnConflict);
            }
            KeybindCaptureWidget.renderSection(
                    boundKey, (Function1) rememberedOnCapture, captureMod, conflictInfo2,
                    (Function1) rememberedChecker, (Function1) rememberedOnConflict, composer,
                    196992 | Keybind.STABILITY_FLAGS | (ConflictInfo.COMPOSE_STABILITY << 9), 0
            );
            NebulaUiPrimitives.renderSectionAlt(
                    "setting", "Open in settings", openSettingsAction, null,
                    false, false, false, 0.0F, 0.0F, composer, 54, 504
            );
            NebulaUiPrimitives.renderSectionAlt(
                    "x", "Unbind", unbindAction, null,
                    false, true, false, 0.0F, 0.0F, composer, 196662, 472
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static void renderLegendStrip(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-2127353858);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Horizontal spacing = ComposeLayout.spacedBy(ComposeUnits.dp(14.0F));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    spacing, Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, Modifier.Companion);
            long primary = ThemeColors.INSTANCE.primary(composer2, 6);
            renderLegendBadge("Bound", ComposeGraphics.colorBox(primary), primary, composer2, 6);
            long modColor = KeyboardLayoutVisualizer.rememberUiValue(composer2, 0);
            renderLegendBadge("Only with modifiers", ComposeGraphics.colorBox(modColor), modColor, composer2, 6);
            long warnColor = KeybindConflictBanner.resolveConflictColor(HotmValidationSeverity.WARNING, composer2, 6);
            renderLegendBadge("Conflict", null, warnColor, composer2, 54);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> KeybindsManagerScreen.renderContentPrimary(
                            idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderLegendBadge(
            String str, Color color, long longVal, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(-48332203);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(color) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(longVal) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            RoundedCornerShape shape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(3.0F));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                    Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, Modifier.Companion);
            long fill = color != null
                    ? ComposeGraphics.colorWithAlpha(ComposeGraphics.colorUnbox(color), 0.25F)
                    : ComposeGraphics.colorTransparent();
            Modifier swatch = ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(
                            ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(11.0F)), shape),
                            fill, null, 2
                    ),
                    ComposeUnits.dp(1.5F),
                    ComposeGraphics.colorWithAlpha(longVal, color != null ? 0.6F : 1.0F),
                    shape
            );
            BoxKt.Box(swatch, composer2, 0);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str, null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, TextUnitKt.getSp(12),
                    null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer2, 24576 | (14 & index), 24576, 114666
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> KeybindsManagerScreen.renderContent(
                            str, color, longVal, idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderDragOverlayChip(
            KeybindsManagerScreen.BindDrag bindDrag, int idx, Function0 action, Composer composer2, int changed
    ) {
        composer2 = composer2.startRestartGroup(1412407187);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changedInstance(bindDrag) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            long primary = ThemeColors.INSTANCE.primary(composer2, 6);
            boolean actionChanged = (index & 896) == 256;
            Object rememberedOffset = composer2.rememberedValue();
            if (actionChanged || rememberedOffset == Composer.Companion.getEmpty()) {
                rememberedOffset = (Function1) (density -> KeybindsManagerScreen.resolveIntOffset(
                        action, (Density) density
                ));
                composer2.updateRememberedValue(rememberedOffset);
            }
            Modifier baseBg = ComposeGraphics.backgroundDefault(
                    ComposeGraphics.backgroundDefault(
                            ClipKt.clip(
                                    OffsetKt.offset(Modifier.Companion, (Function1) rememberedOffset),
                                    NebulaUiPrimitives.getCORNER_SHAPE()
                            ),
                            ThemeColors.INSTANCE.background(composer2, 6), null, 2
                    ),
                    ComposeGraphics.colorWithAlpha(primary, 0.12F), null, 2
            );
            Modifier chipMod = ComposeLayout.paddingHV(
                    ComposeGraphics.border(
                            baseBg, ComposeUnits.dp(1.0F),
                            ComposeGraphics.colorWithAlpha(primary, 0.6F),
                            NebulaUiPrimitives.getCORNER_SHAPE()
                    ),
                    ComposeUnits.dp(10.0F), ComposeUnits.dp(6.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                    Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, chipMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    bindDrag.getName(), null, ThemeColors.INSTANCE.onBackground(composer2, 6),
                    null, TextUnitKt.getSp(12), null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24576, 24576, 114666
            );
            if (bindDrag.getTarget() != null) {
                composer2.startReplaceGroup(-1673756571);
                Painter chevron = ComposeImageResources.rememberIconPainter("chevron-right", composer2, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                        chevron, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(10.0F)),
                        primary, composer2, 432 | Painter.$stable, 0
                );
                String keyLabel = new Keybind(bindDrag.getTarget(), idx).getKeybind().getText();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        keyLabel, null, primary, null, TextUnitKt.getSp(12),
                        null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                        NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24576, 24576, 114666
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1673289525);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> KeybindsManagerScreen.renderContentAlt(
                            bindDrag, idx, action, changed, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static Unit renderLayoutSelectorSlot(
            KeyboardLayoutStandard layoutStandard, DropdownSetting dropdownSetting,
            RowScope rowScope, Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Iterable standards = KeyboardLayoutStandard.getEntries();
            List chipItems = new ArrayList(CollectionsKt.collectionSizeOrDefault(standards, 10));
            for (Object item : standards) {
                KeyboardLayoutStandard std = (KeyboardLayoutStandard) item;
                chipItems.add(new ChipItem(std.name(), std.name()));
            }
            boolean changed = composer.changedInstance(dropdownSetting);
            Function1 onSelect = (Function1) ComposeStateUtils.remember(
                    composer, changed,
                    () -> (Function1) (str -> KeybindsManagerScreen.resolveDropdownSetting(
                            dropdownSetting, (String) str
                    ))
            );
            CustomScrollbarContainer.renderSection(chipItems, layoutStandard.name(), onSelect, null, composer, 0, 8);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static Unit renderHeaderStatsSlot(Map conflictMap, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            int totalBound = 0;
            for (Object item : conflictMap.values()) {
                totalBound += ((KeybindConflictSummary) item).getEntries().size();
            }
            NebulaUiPrimitives.renderSectionAlt(totalBound, "bound keybind", null, composer, 48, 4);
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(12.0F)), composer, 6);
            renderLegendStrip(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static Unit renderBoundEntriesColumn(
            List entries, Function2 assignBlock, Function1 unbindCallback, Function1 openCallback,
            ColumnScope columnScope, Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            int pos = 0;
            for (Object item : entries) {
                int currentIdx = pos++;
                if (currentIdx < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                KeybindEntry entry = (KeybindEntry) item;
                composer.startMovableGroup(-1696107332, entry.getEntryId());
                if (currentIdx > 0) {
                    composer.startReplaceGroup(-1696105565);
                    NebulaUiPrimitives.renderSectionAlt(0.0F, 0.0F, composer, 0, 3);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1039652468);
                    composer.endReplaceGroup();
                }
                boolean assignChanged = composer.changed(assignBlock) | composer.changedInstance(entry);
                Object rememberedAssign = composer.rememberedValue();
                if (assignChanged || rememberedAssign == Composer.Companion.getEmpty()) {
                    rememberedAssign = (Function1) (kb -> KeybindsManagerScreen.resolveComposableContent(
                            assignBlock, entry, (Keybind) kb
                    ));
                    composer.updateRememberedValue(rememberedAssign);
                }
                boolean unbindChanged = composer.changed(unbindCallback) | composer.changedInstance(entry);
                Function0 onUnbind = (Function0) ComposeStateUtils.remember(
                        composer, unbindChanged,
                        () -> (Function0) () -> KeybindsManagerScreen.resolveTransformCallbackAlt(unbindCallback, entry)
                );
                boolean openChanged = composer.changed(openCallback) | composer.changedInstance(entry);
                Function0 onOpen = (Function0) ComposeStateUtils.remember(
                        composer, openChanged,
                        () -> (Function0) () -> KeybindsManagerScreen.resolveTransformCallbackPrimary(openCallback, entry)
                );
                renderBoundEntryRow(entry, (Function1) rememberedAssign, onUnbind, onOpen, composer, 0);
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static void renderLazyEntrySlot(
            List items, String activeId, String draggedId, Function1 onSelect, Function2 onDragStart,
            Function1 onDragMove, Function0 onDragEnd, Function0 onDragCancel,
            LazyItemScope lazyItemScope, int idx, Composer composer, int changed
    ) {
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer.changed(idx) ? 32 : 16;
        }
        if (composer.shouldExecute((index & 147) != 146, index & 1)) {
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventStart(
                        802480018, index, -1,
                        "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)"
                );
            }
            int slotBits = 14 & index;
            KeybindEntry entry = (KeybindEntry) items.get(idx);
            composer.startReplaceGroup(-1000548906);
            boolean isActive = Objects.equals(entry.getEntryId(), activeId);
            boolean isDragged = Objects.equals(entry.getEntryId(), draggedId);

            boolean selectChanged = composer.changed(onSelect)
                    | (((slotBits & 112 ^ 48) > 32 && composer.changedInstance(entry)) || (slotBits & 48) == 32);
            Object rememberedSelect = composer.rememberedValue();
            if (selectChanged || rememberedSelect == Composer.Companion.getEmpty()) {
                rememberedSelect = new KeybindsTasksAndAdapters.SelectEntryAction(onSelect, entry);
                composer.updateRememberedValue(rememberedSelect);
            }
            boolean dragChanged = composer.changed(onDragStart)
                    | (((slotBits & 112 ^ 48) > 32 && composer.changedInstance(entry)) || (slotBits & 48) == 32);
            Object rememberedDrag = ComposeStateUtils.remember(
                    composer, dragChanged, () -> new KeybindsTasksAndAdapters.DragStartAction(onDragStart, entry)
            );
            KeybindsManagerScreen.renderSectionPrimary(
                    entry, isActive, isDragged, (Function0) rememberedSelect, (Function1) rememberedDrag,
                    onDragMove, onDragEnd, onDragCancel, composer, 14 & (slotBits >> 3)
            );
            composer.endReplaceGroup();
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventEnd();
            }
        } else {
            composer.skipToGroupEnd();
        }
    }
}
