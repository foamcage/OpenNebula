package zip.nebula.client.ui.screen.settings.module;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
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
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.settings.GlobalSettingsSearchUi;
import zip.nebula.client.ui.screen.settings.ModuleSettingsView;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.surface.SettingPanelRenderer;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class GlobalSettingsSearchWidgetsUi {

    private GlobalSettingsSearchWidgetsUi() {
    }

    private static int dirtyModuleBit(Composer composer, int idx, ModuleBase moduleBase) {
        boolean changed = (idx & 8) == 0 ? composer.changed(moduleBase) : composer.changedInstance(moduleBase);
        return changed ? 4 : 2;
    }

    public static void populateModuleSearchGroup(
        LazyListScope lazyListScope,
        GlobalSettingsSearchUi.ModuleSearchGroup moduleSearchGroup,
        boolean isLastGroup,
        Function0 openAction
    ) {
        String moduleName = moduleSearchGroup.getModule().getModuleName();
        boolean multipleSections = moduleSearchGroup.getSections().size() > 1;
        lazyListScope.item(
            "module/" + moduleName,
            "module-header",
            (Function3) ComposableLambdaKt.composableLambdaInstance(
                -1396516466,
                true,
                (Function3) (lazyItemScope, composer, number) -> GlobalSettingsSearchUi.renderContent(
                    moduleSearchGroup, openAction, (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
                )
            )
        );
        int idx = 0;
        for (Object item : moduleSearchGroup.getSections()) {
            int pos = idx++;
            if (pos < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            GlobalSettingsSearchUi.FilteredSettingGroup filteredGroup = (GlobalSettingsSearchUi.FilteredSettingGroup) item;
            String keyPrefix = moduleName + "/" + filteredGroup.getGroup().getCategoryName();
            if (multipleSections) {
                lazyListScope.item(
                    "label/" + keyPrefix,
                    "category-label",
                    (Function3) ComposableLambdaKt.composableLambdaInstance(
                        -137210421,
                        true,
                        (Function3) (lazyItemScope, composer, number) -> GlobalSettingsSearchUi.renderContentAlt(
                            filteredGroup, (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
                        )
                    )
                );
            }
            boolean isLastSection = pos == CollectionsKt.getLastIndex(moduleSearchGroup.getSections());
            float bottomSpacingDp;
            if (!isLastSection) {
                bottomSpacingDp = ComposeUnits.dp(8.0F);
            } else if (!isLastGroup) {
                bottomSpacingDp = ComposeUnits.dp(24.0F);
            } else {
                bottomSpacingDp = ComposeUnits.dp(0.0F);
            }
            SettingPanelRenderer.appendSettingItemsWithDefaults(lazyListScope, keyPrefix, filteredGroup.getEntries(), bottomSpacingDp, null, 8, null);
        }
    }

    public static Unit populateSearchLazyColumn(
        List matchedModules,
        List matchedSettingGroups,
        ModuleBase activeModule,
        Function1 onSelectModule,
        Function2 onOpenSetting,
        LazyListScope lazyListScope
    ) {
        if (!matchedModules.isEmpty()) {
            lazyListScope.item(
                "modules-header",
                "section-header",
                (Function3) ComposableLambdaKt.composableLambdaInstance(
                    -1451262048,
                    true,
                    (Function3) (lazyItemScope, composer, number) -> GlobalSettingsSearchUi.renderContent(
                        matchedModules, (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
                    )
                )
            );
            lazyListScope.item(
                "modules",
                "modules",
                (Function3) ComposableLambdaKt.composableLambdaInstance(
                    -2026041463,
                    true,
                    (Function3) (lazyItemScope, composer, number) -> GlobalSettingsSearchUi.renderContent(
                        matchedSettingGroups, matchedModules, activeModule, onSelectModule,
                        (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
                    )
                )
            );
        }
        if (!matchedSettingGroups.isEmpty()) {
            lazyListScope.item(
                "settings-header",
                "section-header",
                (Function3) ComposableLambdaKt.composableLambdaInstance(
                    -1624612471,
                    true,
                    (Function3) (lazyItemScope, composer, number) -> GlobalSettingsSearchUi.renderSettings(
                        matchedSettingGroups, (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
                    )
                )
            );
            int idx = 0;
            for (Object item : matchedSettingGroups) {
                int pos = idx++;
                if (pos < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                GlobalSettingsSearchUi.ModuleSearchGroup group = (GlobalSettingsSearchUi.ModuleSearchGroup) item;
                boolean isLast = pos == CollectionsKt.getLastIndex(matchedSettingGroups);
                populateModuleSearchGroup(lazyListScope, group, isLast, () -> invokeOpenFirstSetting(onOpenSetting, group));
            }
        }
        return Unit.INSTANCE;
    }

    public static Unit invokeOpenFirstSetting(Function2 block, GlobalSettingsSearchUi.ModuleSearchGroup group) {
        GlobalSettingsSearchUi.FilteredSettingGroup firstSection = (GlobalSettingsSearchUi.FilteredSettingGroup) CollectionsKt.first(group.getSections());
        SettingUiState firstEntry = (SettingUiState) CollectionsKt.first(firstSection.getEntries());
        block.invoke(group.getModule(), firstEntry.getSetting());
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderModuleHeaderRow(ModuleBase moduleBase, Function0 action, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1586806022);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyModuleBit(composer2, idx, moduleBase);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                composer2, InteractionSourceKt::MutableInteractionSource
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            boolean isHovered = ((Boolean) hoveredState.getValue()).booleanValue();

            long targetBg;
            if (isHovered) {
                composer2.startReplaceGroup(207207705);
                targetBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(207208689);
                composer2.endReplaceGroup();
                targetBg = ComposeGraphics.colorTransparent();
            }
            State bgState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(targetBg, null, null, null, composer2, 0, 14);
            long accentColor = ModuleSettingsView.resolveTimestampForModuleBase(moduleBase, composer2, ModuleBase.STABILITY_FLAGS | (14 & index));

            long targetOpenColor;
            if (isHovered) {
                composer2.startReplaceGroup(207212428);
                composer2.endReplaceGroup();
                targetOpenColor = accentColor;
            } else {
                composer2.startReplaceGroup(207213203);
                targetOpenColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            State openColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(targetOpenColor, null, null, null, composer2, 0, 14);

            Modifier rowMod = ComposeLayout.paddingHVDefault(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        ComposeGraphics.backgroundDefault(
                            ClipKt.clip(
                                ComposeLayout.height(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), NebulaUiPrimitives.getFACTOR()),
                                NebulaUiPrimitives.getCORNER_SHAPE()
                            ),
                            ComposeGraphics.colorUnbox((Color) bgState.getValue()),
                            null,
                            2
                        ),
                        interactionSource, null, false, null, null, action, 28
                    ),
                    PointerIcon.Companion.getHand(), false, 2
                ),
                ComposeUnits.dp(10.0F), 0.0F, 2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            ModuleSettingsView.renderSection(
                moduleBase, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(15.0F)), accentColor,
                composer2, 48 | ModuleBase.STABILITY_FLAGS | (14 & index), 0
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                moduleBase.getModuleName(), null, ThemeColors.INSTANCE.onBackground(composer2, 6), null, TextUnitKt.getSp(14),
                null, null, null, 0L, null, null, 0L, ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24576, 24960, 110570
            );
            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(3.0F)), RoundedCornerShapeKt.getCircleShape()),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F), null, 2
                ),
                composer2, 0
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                moduleBase.getCategoryName(),
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                ThemeColors.INSTANCE.onSurface(composer2, 6), null, TextUnitKt.getSp(12),
                null, null, null, 0L, null, null, 0L, ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24576, 24960, 110568
            );
            GlobalSettingsSearchUi.renderSection(ComposeGraphics.colorUnbox((Color) openColorState.getValue()), null, composer2, 0, 2);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> GlobalSettingsSearchUi.renderContentAlt(
                    moduleBase, action, capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderOpenTrailingBadge(long longVal, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-82187004);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(longVal) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            int policyFlags = 432 | (14 & (index >> 3));
            Horizontal spaced = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(
                spaced, Alignment.Companion.getCenterVertically(), composer2, (14 & (policyFlags >> 3)) | (112 & (policyFlags >> 3))
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Open", null, longVal, null, TextUnitKt.getSp(12),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24582 | (896 & (index << 6)), 0, 131050
            );
            Painter painter = ComposeImageResources.rememberIconPainter("chevron-right", composer2, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                painter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F)), longVal,
                composer2, 432 | Painter.$stable | (7168 & (index << 9)), 0
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> GlobalSettingsSearchUi.renderContent(
                    longVal, capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSearchSectionBanner(String str, int count, Modifier modifier, Composer composer2, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(390898719);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(str) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(count) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((changed & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            MeasurePolicy outerPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerPolicy, ComposeLayout.fillMaxWidth(modifier, 0.0F, 1));
            RowScope rowScope = RowScopeInstance.INSTANCE;

            MeasurePolicy innerPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, innerPolicy, Modifier.Companion);
            TextStyle titleStyle = NebulaTypography.INSTANCE.getTITLE_STYLE();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str, null, ThemeColors.INSTANCE.onBackground(composer2, 6), null, TextUnitKt.getSp(18),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                titleStyle, composer2, 24576 | (14 & index), 0, 131050
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                String.valueOf(count), null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, TextUnitKt.getSp(13),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24576, 0, 131050
            );
            composer2.endNode();

            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.height(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), ComposeUnits.dp(0.5F)),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.divider(composer2, 6), 0.5F), null, 2
                ),
                composer2, 0
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> GlobalSettingsSearchUi.renderContentExtra(
                    str, count, capturedMod, changed, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }
}
