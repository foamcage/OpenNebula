package zip.nebula.client.ui.screen.settings.module;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.SuspendEditGuard;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.settings.FilteredModuleSettingsSection;
import zip.nebula.client.ui.screen.settings.GlobalSettingsSearchUi;
import zip.nebula.client.ui.screen.settings.ModuleSettingsListUi;
import zip.nebula.client.ui.screen.settings.ModuleSettingsView;
import zip.nebula.client.ui.screen.settings.SettingSearchIndex;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.SettingChangeTracker;
import zip.nebula.client.ui.widget.core.SettingWidgetFactory;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.surface.SettingSectionModel;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class ModuleSettingsBrowserContent {

    private ModuleSettingsBrowserContent() {
    }

    private static int dirtyConfigBit(Composer composer, ConfigManager configManager, int idx) {
        boolean changed = (idx & 8) == 0 ? composer.changed(configManager) : composer.changedInstance(configManager);
        return changed ? 4 : 2;
    }

    private static int dirtySettingBit(Composer composer, Setting setting, int idx) {
        boolean changed = (idx & 134217728) == 0 ? composer.changed(setting) : composer.changedInstance(setting);
        return changed ? 67108864 : 33554432;
    }

    private static String resolveInitialGroupName(
            Integer flatIndex, SettingSearchIndex searchIndex, String defaultGroup
    ) {
        if (flatIndex != null) {
            String fromIndex = (String) searchIndex.getGroupByFlatIndex().get(flatIndex.intValue());
            if (fromIndex != null) {
                return fromIndex;
            }
        }
        return defaultGroup;
    }

    private static String resolveActiveGroupName(MutableState activeGroupState, List groupNames) {
        String candidate = (String) activeGroupState.getValue();
        if (candidate != null && groupNames.contains(candidate)) {
            return candidate;
        }
        return (String) CollectionsKt.firstOrNull(groupNames);
    }

    private static List extractSectionTitles(List trackedSettings) {
        List titles = new ArrayList(CollectionsKt.collectionSizeOrDefault(trackedSettings, 10));
        for (Object item : trackedSettings) {
            titles.add(((SettingSectionModel) item).getText());
        }
        return titles;
    }

    @Composable
    public static void renderJumpChip(Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(102742512);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                    composer2, InteractionSourceKt::MutableInteractionSource
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            long targetColor;
            if ((Boolean) hoveredState.getValue()) {
                composer2.startReplaceGroup(-48686243);
                targetColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-48685251);
                targetColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            State colorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    targetColor, null, null, null, composer2, 0, 14
            );
            Modifier chipMod = ComposeLayout.paddingHV(
                    ComposeInteraction.pointerHoverIcon(
                            ComposeInteraction.clickable(
                                    ClipKt.clip(Modifier.Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))),
                                    interactionSource, null, false, null, null, action, 28
                            ),
                            PointerIcon.Companion.getHand(), false, 2
                    ),
                    ComposeUnits.dp(6.0F), ComposeUnits.dp(4.0F)
            );
            GlobalSettingsSearchUi.renderSection(
                    ComposeGraphics.colorUnbox((Color) colorState.getValue()), chipMod, composer2, 0, 0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsListUi.renderContent(
                            action, idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderEmptyPlaceholder(
            String str, String str2, String str3, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(-1789505408);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str3) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier boxMod = ComposeLayout.paddingAll(
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(24.0F)
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, boxMod);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                    Alignment.Companion.getCenterHorizontally(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, Modifier.Companion);
            Painter icon = ComposeImageResources.rememberIconPainter(str, composer2, 14 & index);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    icon, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(40.0F)),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F),
                    composer2, 432 | Painter.$stable, 0
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str2, null, ThemeColors.INSTANCE.onBackground(composer2, 6), null, TextUnitKt.getSp(15),
                    null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer2, 24576 | (14 & (index >> 3)), 0, 131050
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str3, null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, TextUnitKt.getSp(13),
                    null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer2, 24576 | (14 & (index >> 6)), 0, 131050
            );
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsListUi.renderContent(
                            str, str2, str3, idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static Unit renderCategoryHeaderItem(
            FilteredModuleSettingsSection section, String query, MutableState highlightedState,
            Function0 clearSearchAction, MutableState jumpTargetState, LazyItemScope lazyItemScope,
            Composer composer2, int idx
    ) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(lazyItemScope) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            String title = section.getTitle();
            boolean isHighlighted = Objects.equals(highlightedState.getValue(), title);
            Modifier itemMod = ComposeLayout.paddingLTRB(
                    ComposeUiReflectBridge.LazyItemScope_animateItem$default(
                            lazyItemScope, Modifier.Companion, null, null, null, 7, null
                    ),
                    0.0F, 0.0F, 0.0F, ComposeUnits.dp(14.0F), 7
            );
            Function2 trailingSlot;
            if (query.isEmpty()) {
                composer2.startReplaceGroup(31380711);
                composer2.endReplaceGroup();
                trailingSlot = null;
            } else {
                composer2.startReplaceGroup(31394383);
                trailingSlot = ComposableLambdaKt.rememberComposableLambda(
                        -1715112811, true,
                        (Function2) (c, num) -> ModuleSettingsListUi.renderContentAlt(
                                clearSearchAction, section, jumpTargetState,
                                (Composer) c, ((Number) num).intValue()
                        ),
                        composer2, 54
                );
                composer2.endReplaceGroup();
            }
            ModuleSettingsView.renderSection(title, isHighlighted, itemMod, trailingSlot, composer2, 0, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static void renderBrowserSection(
            ConfigManager configManager, String str2, Function0 action, String str3, String str4, String str5,
            Modifier modifier, String str6, Setting setting, Function1 callback,
            Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1033103022);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyConfigBit(composer2, configManager, idx);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(str3) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(str4) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changed(str5) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(modifier) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            index |= 12582912;
        } else if ((idx & 12582912) == 0) {
            index |= composer2.changed(str6) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            index |= 100663296;
        } else if ((idx & 100663296) == 0) {
            index |= dirtySettingBit(composer2, setting, idx);
        }
        if ((defaultFlags & 512) != 0) {
            index |= 805306368;
        } else if ((idx & 805306368) == 0) {
            index |= composer2.changedInstance(callback) ? 536870912 : 268435456;
        }
        if (composer2.shouldExecute((index & 306783379) != 306783378, index & 1)) {
            if ((defaultFlags & 64) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 128) != 0) {
                str6 = null;
            }
            if ((defaultFlags & 256) != 0) {
                setting = null;
            }
            if ((defaultFlags & 512) != 0) {
                callback = (Function1) ComposeStateUtils.remember(
                        composer2, () -> (Function1) (s -> ModuleSettingsListUi.resolveTextAlt((String) s))
                );
            }
            FocusManager focusManager = (FocusManager) composer2.consume(CompositionLocalsKt.getLocalFocusManager());
            Density density = (Density) composer2.consume(CompositionLocalsKt.getLocalDensity());

            Object rememberedScope = composer2.rememberedValue();
            if (rememberedScope == Composer.Companion.getEmpty()) {
                rememberedScope = EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, composer2);
                composer2.updateRememberedValue(rememberedScope);
            }
            CoroutineScope coroutineScope = (CoroutineScope) rememberedScope;

            SettingChangeTracker tracker = SettingWidgetFactory.rememberModuleSettingsState(
                    configManager, composer2, ConfigManager.STABILITY_FLAGS | (14 & index)
            );
            List trackedSettings = tracker.getTrackedSettings();
            int revision = tracker.observeRevision(composer2, SettingChangeTracker.STABILITY_FLAGS);
            String trimmedQuery = StringsKt.trim(str2).toString();

            boolean indexChanged = composer2.changed(tracker)
                    | composer2.changed(revision)
                    | composer2.changed(trimmedQuery);
            Object rememberedSearchIndex = composer2.rememberedValue();
            if (indexChanged || rememberedSearchIndex == Composer.Companion.getEmpty()) {
                rememberedSearchIndex = SettingSearchIndex.COMPANION.buildFromQuery(trackedSettings, trimmedQuery);
                composer2.updateRememberedValue(rememberedSearchIndex);
            }
            SettingSearchIndex searchIndex = (SettingSearchIndex) rememberedSearchIndex;
            List groupNames = searchIndex.getGroupNames();
            State indexState = SnapshotStateKt.rememberUpdatedState(searchIndex, composer2, 0);
            State callbackState = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & (index >> 27));

            Object rememberedFlatIdx = composer2.rememberedValue();
            if (rememberedFlatIdx == Composer.Companion.getEmpty()) {
                rememberedFlatIdx = setting != null ? searchIndex.findSettingFlatIndex(setting) : null;
                composer2.updateRememberedValue(rememberedFlatIdx);
            }
            Integer initialFlatIdx = (Integer) rememberedFlatIdx;

            Object rememberedInitialGroup = composer2.rememberedValue();
            if (rememberedInitialGroup == Composer.Companion.getEmpty()) {
                rememberedInitialGroup = resolveInitialGroupName(initialFlatIdx, searchIndex, str6);
                composer2.updateRememberedValue(rememberedInitialGroup);
            }
            String initialGroup = (String) rememberedInitialGroup;

            int initialScrollItem;
            if (initialFlatIdx != null) {
                initialScrollItem = initialFlatIdx.intValue() - 1;
            } else {
                Integer startIdx = (Integer) searchIndex.getGroupStartIndices().get(initialGroup);
                initialScrollItem = startIdx != null ? startIdx.intValue() : 0;
            }
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(initialScrollItem, 0, composer2, 0, 2);

            Object rememberedGuard = composer2.rememberedValue();
            if (rememberedGuard == Composer.Companion.getEmpty()) {
                rememberedGuard = new SuspendEditGuard();
                composer2.updateRememberedValue(rememberedGuard);
            }
            SuspendEditGuard editGuard = (SuspendEditGuard) rememberedGuard;
            float thresholdPx = ComposeUnits.densityToPx(density, ComposeUnits.dp(32.0F));

            Object rememberedActiveGroup = composer2.rememberedValue();
            if (rememberedActiveGroup == Composer.Companion.getEmpty()) {
                rememberedActiveGroup = ComposeStateUtils.mutableStateOf(initialGroup);
                composer2.updateRememberedValue(rememberedActiveGroup);
            }
            MutableState activeGroupState = (MutableState) rememberedActiveGroup;
            String selectedGroup = resolveActiveGroupName(activeGroupState, groupNames);

            Object rememberedHighlighted = composer2.rememberedValue();
            if (rememberedHighlighted == Composer.Companion.getEmpty()) {
                rememberedHighlighted = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(rememberedHighlighted);
            }
            MutableState highlightedGroupState = (MutableState) rememberedHighlighted;

            Object rememberedJobState = composer2.rememberedValue();
            if (rememberedJobState == Composer.Companion.getEmpty()) {
                rememberedJobState = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(rememberedJobState);
            }
            MutableState jumpJobState = (MutableState) rememberedJobState;

            Object rememberedFocusedSetting = composer2.rememberedValue();
            if (rememberedFocusedSetting == Composer.Companion.getEmpty()) {
                rememberedFocusedSetting = ComposeStateUtils.mutableStateOf(initialFlatIdx != null ? setting : null);
                composer2.updateRememberedValue(rememberedFocusedSetting);
            }
            MutableState focusedSettingState = (MutableState) rememberedFocusedSetting;
            MutableState pendingJumpSettingState = (MutableState) ComposeStateUtils.remember(
                    composer2, () -> ComposeStateUtils.mutableStateOf(null)
            );

            Setting currentFocusedSetting = ModuleSettingsListUi.resolveSettingAlternate(focusedSettingState);
            Object rememberedFallbackTask = composer2.rememberedValue();
            if (rememberedFallbackTask == Composer.Companion.getEmpty()) {
                rememberedFallbackTask = new ModuleSettingsListUi.FallbackAsyncTask(focusedSettingState, null);
                composer2.updateRememberedValue(rememberedFallbackTask);
            }
            EffectsKt.LaunchedEffect(currentFocusedSetting, (Function2) rememberedFallbackTask, composer2, 0);

            boolean groupSyncChanged = composer2.changed(selectedGroup) | composer2.changed(callbackState);
            Object rememberedSecondaryTask = composer2.rememberedValue();
            if (groupSyncChanged || rememberedSecondaryTask == Composer.Companion.getEmpty()) {
                rememberedSecondaryTask =
                        new ModuleSettingsListUi.SecondaryAsyncTask(selectedGroup, callbackState, null);
                composer2.updateRememberedValue(rememberedSecondaryTask);
            }
            EffectsKt.LaunchedEffect(selectedGroup, (Function2) rememberedSecondaryTask, composer2, 0);

            boolean scrollWatchChanged = composer2.changed(lazyListState)
                    | composer2.changed(thresholdPx)
                    | composer2.changed(indexState)
                    | composer2.changedInstance(editGuard);
            Object rememberedScrollTask = composer2.rememberedValue();
            if (scrollWatchChanged || rememberedScrollTask == Composer.Companion.getEmpty()) {
                rememberedScrollTask = new ModuleSettingsListUi.AsyncTask(
                        lazyListState, thresholdPx, indexState, editGuard, activeGroupState, null
                );
                composer2.updateRememberedValue(rememberedScrollTask);
            }
            EffectsKt.LaunchedEffect(lazyListState, (Function2) rememberedScrollTask, composer2, 0);

            Object rememberedPrevQuery = composer2.rememberedValue();
            if (rememberedPrevQuery == Composer.Companion.getEmpty()) {
                rememberedPrevQuery = ComposeStateUtils.mutableStateOf(trimmedQuery);
                composer2.updateRememberedValue(rememberedPrevQuery);
            }
            MutableState prevQueryState = (MutableState) rememberedPrevQuery;
            boolean queryEffectChanged = composer2.changed(trimmedQuery)
                    | composer2.changed(indexState)
                    | composer2.changed(lazyListState);
            Object rememberedAltTask = composer2.rememberedValue();
            if (queryEffectChanged || rememberedAltTask == Composer.Companion.getEmpty()) {
                rememberedAltTask = new ModuleSettingsListUi.AlternateAsyncTask(
                        trimmedQuery, lazyListState, prevQueryState, pendingJumpSettingState,
                        indexState, activeGroupState, focusedSettingState, null
                );
                composer2.updateRememberedValue(rememberedAltTask);
            }
            EffectsKt.LaunchedEffect(trimmedQuery, (Function2) rememberedAltTask, composer2, 0);

            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, rowPolicy, ComposeLayout.fillMaxSize(modifier, 0.0F, 1)
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;

            boolean titlesChanged = composer2.changed(trackedSettings);
            Object rememberedTitles = composer2.rememberedValue();
            if (titlesChanged || rememberedTitles == Composer.Companion.getEmpty()) {
                rememberedTitles = extractSectionTitles(trackedSettings);
                composer2.updateRememberedValue(rememberedTitles);
            }
            List allSectionTitles = (List) rememberedTitles;

            boolean setChanged = composer2.changed(searchIndex);
            Object rememberedVisibleSet = composer2.rememberedValue();
            if (setChanged || rememberedVisibleSet == Composer.Companion.getEmpty()) {
                rememberedVisibleSet = CollectionsKt.toSet(groupNames);
                composer2.updateRememberedValue(rememberedVisibleSet);
            }
            Set visibleGroupSet = (Set) rememberedVisibleSet;

            boolean jumpRefChanged = composer2.changedInstance(coroutineScope)
                    | composer2.changed(indexState)
                    | composer2.changedInstance(editGuard)
                    | composer2.changed(lazyListState);
            Object rememberedJumpRef = composer2.rememberedValue();
            if (jumpRefChanged || rememberedJumpRef == Composer.Companion.getEmpty()) {
                KFunction jumpRef = new ModuleSettingsListUi.JumpToRef(
                        coroutineScope, activeGroupState, jumpJobState, highlightedGroupState,
                        indexState, editGuard, lazyListState
                );
                composer2.updateRememberedValue(jumpRef);
                rememberedJumpRef = jumpRef;
            }
            Modifier sidebarWidthMod = ComposeLayout.fillMaxHeight(
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(232.0F)), 0.0F, 1
            );
            ModuleSettingsSidebarUi.renderCategoriesSidebar(
                    str3, str4, allSectionTitles, visibleGroupSet, selectedGroup,
                    (Function1) rememberedJumpRef, sidebarWidthMod, composer2,
                    1572864 | (14 & (index >> 9)) | (112 & (index >> 9)), 0
            );

            boolean focusChanged = composer2.changedInstance(focusManager);
            Object rememberedPointerHandler = composer2.rememberedValue();
            if (focusChanged || rememberedPointerHandler == Composer.Companion.getEmpty()) {
                rememberedPointerHandler = new ModuleSettingsListUi.PointerInputHandler(focusManager);
                composer2.updateRememberedValue(rememberedPointerHandler);
            }
            Modifier contentPaneMod = SuspendingPointerInputFilterKt.pointerInput(
                    ComposeLayout.fillMaxHeight(
                            ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1
                    ),
                    Unit.INSTANCE,
                    (PointerInputEventHandler) rememberedPointerHandler
            );
            MeasurePolicy contentBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, contentBoxPolicy, contentPaneMod);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            if (groupNames.isEmpty()) {
                composer2.startReplaceGroup(-485060966);
                if (!trimmedQuery.isEmpty()) {
                    composer2.startReplaceGroup(-485028292);
                    renderEmptyPlaceholder(
                            "search", "No settings match \"" + trimmedQuery + "\"",
                            "Try another keyword, or clear the search to see every setting.", composer2, 390
                    );
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-484740426);
                    renderEmptyPlaceholder(
                            "setting", "No settings available", str5, composer2, 54 | (896 & (index >> 9))
                    );
                    composer2.endReplaceGroup();
                }
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-484457055);
                PaddingValues listPad = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4(
                        ComposeUnits.dp(32.0F), ModuleSettingsListUi.FACTOR,
                        ComposeUnits.dp(32.0F), ComposeUnits.dp(16.0F)
                );
                boolean listBuilderChanged = composer2.changedInstance(searchIndex)
                        | composer2.changed(trimmedQuery)
                        | ((index & 896) == 256);
                Object rememberedListBuilder = composer2.rememberedValue();
                if (listBuilderChanged || rememberedListBuilder == Composer.Companion.getEmpty()) {
                    rememberedListBuilder = (Function1) (scope -> ModuleSettingsListUi.resolveTarget(
                            searchIndex, trimmedQuery, highlightedGroupState, action,
                            pendingJumpSettingState, focusedSettingState, (LazyListScope) scope
                    ));
                    composer2.updateRememberedValue(rememberedListBuilder);
                }
                LazyDslKt.LazyColumn(
                        ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                        lazyListState, listPad, false, null, null, null, false, null, null,
                        (Function1) rememberedListBuilder, composer2, 6, 0, 1016
                );
                ThemedScrollbars.renderAutoVerticalLazyListScrollbar(boxScope, lazyListState, composer2, 6);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier cMod = modifier;
            final String cDefaultGroup = str6;
            final Setting cSetting = setting;
            final Function1 cCallback = callback;
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsListUi.renderContent(
                            configManager, str2, action, str3, str4, str5, cMod, cDefaultGroup,
                            cSetting, cCallback, idx, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }
}
