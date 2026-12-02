package zip.nebula.client.ui.screen.settings.module;

import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.core.Animatable;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxWithConstraintsKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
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
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.ranges.RangesKt;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.input.ScrollHostCompositionLocal;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.compose.runtime.SuspendEditGuard;
import zip.nebula.client.ui.screen.settings.ModuleFilterChipItem;
import zip.nebula.client.ui.screen.settings.ModuleNavigationState;
import zip.nebula.client.ui.screen.settings.ModuleSettingsBodyUi;
import zip.nebula.client.ui.screen.settings.ModuleSettingsListUi;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ScrollFadeModifiers;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.surface.SettingHeaderTag;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class ModuleSettingsHeaderStripUi {

    private ModuleSettingsHeaderStripUi() {
    }

    private static int dirtyModuleBit(Composer composer, ModuleBase moduleBase, int idx) {
        boolean changed = (idx & 8) == 0 ? composer.changed(moduleBase) : composer.changedInstance(moduleBase);
        return changed ? 4 : 2;
    }

    private static int dirtyListSlot1Bit(Composer composer, List list, int idx) {
        boolean changed = (idx & 64) == 0 ? composer.changed(list) : composer.changedInstance(list);
        return changed ? 32 : 16;
    }

    private static List buildChipItems(List modules) {
        List builder = CollectionsKt.createListBuilder();
        String prevCategory = null;
        for (Object item : modules) {
            ModuleBase moduleBase = (ModuleBase) item;
            if (prevCategory != null && !Objects.equals(moduleBase.getCategoryName(), prevCategory)) {
                builder.add(new ModuleFilterChipItem.CategorySeparator(moduleBase.getCategoryName()));
            }
            prevCategory = moduleBase.getCategoryName();
            builder.add(new ModuleFilterChipItem.ModuleChip(moduleBase));
        }
        return CollectionsKt.build(builder);
    }

    private static Map buildModuleChipIndexMap(List chipItems) {
        List moduleChips = new ArrayList();
        for (Object item : CollectionsKt.withIndex(chipItems)) {
            IndexedValue indexed = (IndexedValue) item;
            if (indexed.getValue() instanceof ModuleFilterChipItem.ModuleChip) {
                moduleChips.add(indexed);
            }
        }
        int capacity = RangesKt.coerceAtLeast(
                MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(moduleChips, 10)), 16
        );
        Map result = new LinkedHashMap(capacity);
        for (Object item : moduleChips) {
            IndexedValue indexed = (IndexedValue) item;
            ModuleFilterChipItem.ModuleChip chip = (ModuleFilterChipItem.ModuleChip) indexed.component2();
            result.put(chip.getModule().getModuleName(), indexed.component1());
        }
        return result;
    }

    private static LinkedHashMap buildCategoryLabelIndexMap(List chipItems) {
        LinkedHashMap result = new LinkedHashMap();
        int idx = 0;
        for (Object item : chipItems) {
            int current = idx++;
            if (current < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            ModuleFilterChipItem chipItem = (ModuleFilterChipItem) item;
            result.putIfAbsent(chipItem.getLabel(), Integer.valueOf(current));
        }
        return result;
    }

    private static String readActiveGroupNonObservably(ModuleNavigationState navState, ModuleBase moduleBase) {
        Snapshot current = Snapshot.Companion.getCurrentThreadSnapshot();
        Function1 readObserver = current != null ? current.getReadObserver() : null;
        Snapshot nonObservable = Snapshot.Companion.makeCurrentNonObservable(current);
        try {
            return navState.getActiveGroup(moduleBase);
        } finally {
            Snapshot.Companion.restoreNonObservable(current, nonObservable, readObserver);
        }
    }

    @Composable
    public static Unit renderChipStripBoxContent(
            ModuleBase moduleBase, Map moduleIndexMap, ModuleNavigationState navState,
            LinkedHashMap categoryIndexMap, List chipItems, Function1 onSelectModule,
            BoxWithConstraintsScope boxScope, Composer composer, int idx
    ) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(boxScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            float maxWidth = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(boxScope);
            Object rememberedInitialScroll = composer.rememberedValue();
            if (rememberedInitialScroll == Composer.Companion.getEmpty()) {
                float halfAvailable = ComposeUnits.dp((maxWidth - ModuleSettingsBodyUi.FACTOR) / 2.0F);
                float slotSpan = ComposeUnits.dp(ModuleSettingsBodyUi.FACTOR + ModuleSettingsBodyUi.SECONDARY_FACTOR);
                int offsetCount = (int) (halfAvailable / slotSpan);
                Object rawIdx = moduleIndexMap.get(moduleBase.getModuleName());
                int baseIdx = rawIdx != null ? ((Number) rawIdx).intValue() : 0;
                rememberedInitialScroll = Integer.valueOf(RangesKt.coerceAtLeast(baseIdx - offsetCount, 0));
                composer.updateRememberedValue(rememberedInitialScroll);
            }
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(
                    ((Number) rememberedInitialScroll).intValue(), 0, composer, 6, 2
            );
            SuspendEditGuard editGuard = (SuspendEditGuard) ComposeStateUtils.remember(composer, SuspendEditGuard::new);

            boolean listChanged = composer.changed(lazyListState);
            Object rememberedScrollPos = composer.rememberedValue();
            if (listChanged || rememberedScrollPos == Composer.Companion.getEmpty()) {
                rememberedScrollPos = (Function0) () -> ModuleSettingsBodyUi.resolvePair(lazyListState);
                composer.updateRememberedValue(rememberedScrollPos);
            }
            Function0 scrollPosProvider = (Function0) rememberedScrollPos;

            Object rememberedHighlightedLabel = composer.rememberedValue();
            if (rememberedHighlightedLabel == Composer.Companion.getEmpty()) {
                rememberedHighlightedLabel = ComposeStateUtils.mutableStateOf(null);
                composer.updateRememberedValue(rememberedHighlightedLabel);
            }
            MutableState highlightedLabelState = (MutableState) rememberedHighlightedLabel;

            Density density = (Density) composer.consume(CompositionLocalsKt.getLocalDensity());
            float marginPx = ComposeUnits.densityToPx(density, ComposeUnits.dp(56.0F));

            Object rememberedFirstRender = composer.rememberedValue();
            if (rememberedFirstRender == Composer.Companion.getEmpty()) {
                rememberedFirstRender = ComposeStateUtils.mutableStateOf(true);
                composer.updateRememberedValue(rememberedFirstRender);
            }
            MutableState firstRenderState = (MutableState) rememberedFirstRender;

            boolean moduleScrollChanged = composer.changedInstance(moduleIndexMap)
                    | composer.changedInstance(moduleBase)
                    | composer.changedInstance(editGuard)
                    | composer.changed(scrollPosProvider)
                    | composer.changed(lazyListState)
                    | composer.changed(marginPx);
            Object rememberedModuleScrollTask = composer.rememberedValue();
            if (moduleScrollChanged || rememberedModuleScrollTask == Composer.Companion.getEmpty()) {
                rememberedModuleScrollTask = new ModuleSettingsBodyTasks.ModuleChipScrollTask(
                        moduleIndexMap, moduleBase, firstRenderState, editGuard,
                        scrollPosProvider, lazyListState, marginPx, null
                );
                composer.updateRememberedValue(rememberedModuleScrollTask);
            }
            EffectsKt.LaunchedEffect(
                    moduleBase, (Function2) rememberedModuleScrollTask, composer, ModuleBase.STABILITY_FLAGS
            );

            SettingHeaderTag initialScrollTag = (SettingHeaderTag) ComposeStateUtils.remember(
                    composer, navState::getCategoryScrollRequest
            );
            SettingHeaderTag currentScrollTag = navState.getCategoryScrollRequest();
            boolean catScrollChanged = composer.changedInstance(navState)
                    | composer.changedInstance(initialScrollTag)
                    | composer.changedInstance(categoryIndexMap)
                    | composer.changedInstance(editGuard)
                    | composer.changed(scrollPosProvider)
                    | composer.changed(lazyListState);
            Object rememberedCatScrollTask = composer.rememberedValue();
            if (catScrollChanged || rememberedCatScrollTask == Composer.Companion.getEmpty()) {
                rememberedCatScrollTask = new ModuleSettingsBodyTasks.CategoryJumpScrollTask(
                        navState, initialScrollTag, categoryIndexMap, editGuard,
                        scrollPosProvider, highlightedLabelState, lazyListState, null
                );
                composer.updateRememberedValue(rememberedCatScrollTask);
            }
            EffectsKt.LaunchedEffect(
                    currentScrollTag, (Function2) rememberedCatScrollTask, composer, SettingHeaderTag.STABILITY_FLAGS
            );

            boolean syncChanged = composer.changed(scrollPosProvider)
                    | composer.changedInstance(editGuard)
                    | composer.changed(lazyListState)
                    | composer.changedInstance(chipItems)
                    | composer.changedInstance(navState);
            Object rememberedSyncTask = composer.rememberedValue();
            if (syncChanged || rememberedSyncTask == Composer.Companion.getEmpty()) {
                rememberedSyncTask = new ModuleSettingsBodyTasks.CategorySyncTask(
                        scrollPosProvider, editGuard, lazyListState, chipItems, navState, null
                );
                composer.updateRememberedValue(rememberedSyncTask);
            }
            EffectsKt.LaunchedEffect(lazyListState, (Function2) rememberedSyncTask, composer, 0);

            Modifier rowMod = ScrollFadeModifiers.applySmoothWheelScroll(
                    ScrollFadeModifiers.applyEdgeScrollFade(
                            ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                            lazyListState, ComposeUnits.dp(40.0F), composer, 390
                    ),
                    lazyListState, composer, 0
            );
            PaddingValues contentPad = ComposeUiReflectBridge.PaddingKt_PaddingValues_YgX7TsA$default(
                    ComposeUnits.dp(14.0F), 0.0F, 2, null
            );
            Arrangement.Horizontal spacing = ComposeLayout.spacedBy(ModuleSettingsBodyUi.SECONDARY_FACTOR);

            boolean builderChanged = composer.changedInstance(chipItems)
                    | composer.changedInstance(moduleBase)
                    | composer.changed(onSelectModule);
            Object rememberedBuilder = composer.rememberedValue();
            if (builderChanged || rememberedBuilder == Composer.Companion.getEmpty()) {
                rememberedBuilder = (Function1) (scope -> ModuleSettingsBodyUi.resolveItems(
                        chipItems, moduleBase, onSelectModule, highlightedLabelState, (LazyListScope) scope
                ));
                composer.updateRememberedValue(rememberedBuilder);
            }
            LazyDslKt.LazyRow(
                    rowMod, lazyListState, contentPad, false, spacing,
                    Alignment.Companion.getCenterVertically(), null, false, null, null,
                    (Function1) rememberedBuilder, composer, 221568, 0, 968
            );
            ThemedScrollbars.renderHorizontalLazyListScrollbar(
                    boxScope, lazyListState, null, null, 0.0F, ComposeUnits.dp(14.0F), 0.0F,
                    composer, 196608 | (14 & index), 46
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static void renderRootBody(
            ModuleBase moduleBase2, List list, Function1 callback, Function0 action, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(751930716);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyModuleBit(composer2, moduleBase2, idx);
        }
        if ((idx & 48) == 0) {
            index |= dirtyListSlot1Bit(composer2, list, idx);
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            String searchQuery = (String) composer2.consume(GuiNavigationLocals.getLOCAL_SEARCH_QUERY());
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, colPolicy, ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
            );
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            renderTopBar(
                    moduleBase2, list, callback, action, composer2,
                    ModuleBase.STABILITY_FLAGS | (14 & index) | (112 & index) | (896 & index) | (7168 & index)
            );
            Modifier bodyMod = ComposeLayout.fillMaxWidth(
                    ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1
            );
            boolean listChanged = (index & 112) == 32 || ((index & 64) != 0 && composer2.changedInstance(list));
            Object rememberedTransition = composer2.rememberedValue();
            if (listChanged || rememberedTransition == Composer.Companion.getEmpty()) {
                rememberedTransition = (Function1) (scope -> ModuleSettingsBodyUi.resolveContentTransform(
                        list, (AnimatedContentTransitionScope) scope
                ));
                composer2.updateRememberedValue(rememberedTransition);
            }
            Function4 bodyLambda = ComposableLambdaKt.rememberComposableLambda(
                    -8584703, true,
                    (Function4) (scope, mod, c, num) -> ModuleSettingsBodyUi.renderContentAlt(
                            searchQuery, (AnimatedContentScope) scope, (ModuleBase) mod,
                            (Composer) c, ((Number) num).intValue()
                    ),
                    composer2, 54
            );
            AnimatedContentKt.AnimatedContent(
                    moduleBase2, bodyMod, (Function1) rememberedTransition, null, "ModuleSettingsBody",
                    null, bodyLambda, composer2, 1597440 | ModuleBase.STABILITY_FLAGS | (14 & index), 40
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsBodyUi.renderContentPrimary(
                            moduleBase2, list, callback, action, idx,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderTopBar(
            ModuleBase moduleBase, List list, Function1 callback, Function0 action, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(-1584107093);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyModuleBit(composer2, moduleBase, idx);
        }
        if ((idx & 48) == 0) {
            index |= dirtyListSlot1Bit(composer2, list, idx);
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, colPolicy, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
            );
            Modifier barMod = ComposeGraphics.backgroundDefault(
                    ComposeLayout.height(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(80.0F)
                    ),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.35F),
                    null, 2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, barMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            ModuleSettingsChipComponents.renderBackButton(
                    action,
                    ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(16.0F), 0.0F, 0.0F, 0.0F, 14),
                    composer2, 48 | (14 & (index >> 9)), 0
            );
            Modifier sepMod = ComposeLayout.height(
                    ComposeLayout.width(
                            ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(12.0F), 0.0F, 0.0F, 0.0F, 14),
                            ComposeUnits.dp(1.0F)
                    ),
                    ComposeUnits.dp(32.0F)
            );
            BoxKt.Box(
                    ComposeGraphics.backgroundDefault(sepMod, ThemeColors.INSTANCE.divider(composer2, 6), null, 2),
                    composer2, 0
            );
            renderChipStripContainer(
                    moduleBase, list, callback,
                    ComposeLayout.fillMaxHeight(
                            ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1
                    ),
                    composer2, ModuleBase.STABILITY_FLAGS | (14 & index) | (112 & index) | (896 & index), 0
            );
            composer2.endNode();

            Modifier bottomLine = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(1.0F)
            );
            BoxKt.Box(
                    ComposeGraphics.backgroundDefault(bottomLine, ThemeColors.INSTANCE.divider(composer2, 6), null, 2),
                    composer2, 0
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsBodyUi.renderContentAlt(
                            moduleBase, list, callback, action, idx,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderChipStripContainer(
            ModuleBase moduleBase, List list, Function1 callback, Modifier modifier,
            Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1530556154);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyModuleBit(composer2, moduleBase, idx);
        }
        if ((idx & 48) == 0) {
            index |= dirtyListSlot1Bit(composer2, list, idx);
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            ModuleNavigationState navState =
                    (ModuleNavigationState) composer2.consume(ScrollHostCompositionLocal.getLOCAL_SCROLL_HOST());

            boolean listChanged = (index & 112) == 32 || ((index & 64) != 0 && composer2.changed(list));
            Object rememberedChipItems = composer2.rememberedValue();
            if (listChanged || rememberedChipItems == Composer.Companion.getEmpty()) {
                rememberedChipItems = buildChipItems(list);
                composer2.updateRememberedValue(rememberedChipItems);
            }
            List chipItems = (List) rememberedChipItems;

            boolean chipsChanged = composer2.changed(chipItems);
            Object rememberedModuleIdxMap = composer2.rememberedValue();
            if (chipsChanged || rememberedModuleIdxMap == Composer.Companion.getEmpty()) {
                rememberedModuleIdxMap = buildModuleChipIndexMap(chipItems);
                composer2.updateRememberedValue(rememberedModuleIdxMap);
            }
            Map moduleIndexMap = (Map) rememberedModuleIdxMap;

            Object rememberedCatIdxMap = composer2.rememberedValue();
            if (chipsChanged || rememberedCatIdxMap == Composer.Companion.getEmpty()) {
                rememberedCatIdxMap = buildCategoryLabelIndexMap(chipItems);
                composer2.updateRememberedValue(rememberedCatIdxMap);
            }
            LinkedHashMap categoryIndexMap = (LinkedHashMap) rememberedCatIdxMap;

            Animatable enterAnim = (Animatable) ComposeStateUtils.remember(
                    composer2, () -> ComposeInteraction.animatable(0.0F, 0.0F, 2)
            );
            boolean animChanged = composer2.changedInstance(enterAnim);
            Function2 enterTask = (Function2) ComposeStateUtils.remember(
                    composer2, animChanged, () -> new ModuleSettingsBodyTasks.StripEnterAnimTask(enterAnim, null)
            );
            EffectsKt.LaunchedEffect(Unit.INSTANCE, enterTask, composer2, 6);

            Object rememberedLayerBlock = composer2.rememberedValue();
            if (animChanged || rememberedLayerBlock == Composer.Companion.getEmpty()) {
                rememberedLayerBlock = (Function1) (layer -> ModuleSettingsBodyUi.resolveAnimatable(
                        enterAnim, (GraphicsLayerScope) layer
                ));
                composer2.updateRememberedValue(rememberedLayerBlock);
            }
            Function3 boxContent = ComposableLambdaKt.rememberComposableLambda(
                    -946909968, true,
                    (Function3) (scope, c, num) -> ModuleSettingsBodyUi.renderContent(
                            moduleBase, moduleIndexMap, navState, categoryIndexMap, chipItems, callback,
                            (BoxWithConstraintsScope) scope, (Composer) c, ((Number) num).intValue()
                    ),
                    composer2, 54
            );
            BoxWithConstraintsKt.BoxWithConstraints(
                    GraphicsLayerModifierKt.graphicsLayer(modifier, (Function1) rememberedLayerBlock),
                    null, false, boxContent, composer2, 3072, 6
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier cMod = modifier;
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsBodyUi.renderContent(
                            moduleBase, list, callback, cMod, idx, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderModuleSettingsPane(
            ModuleBase moduleBase, String str2, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(-1904968916);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyModuleBit(composer2, moduleBase, idx);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            ModuleNavigationState navState =
                    (ModuleNavigationState) composer2.consume(ScrollHostCompositionLocal.getLOCAL_SCROLL_HOST());
            ConfigManager configManager = moduleBase.getConfigManager();
            Function0 closeCallback = (Function0) composer2.consume(GuiNavigationLocals.getLOCAL_CLOSE_CALLBACK());
            String moduleName = moduleBase.getModuleName();
            String desc = moduleBase.getDescription().isEmpty()
                    ? "No description provided."
                    : moduleBase.getDescription();
            String emptyMsg = moduleBase.getModuleName() + " has nothing to configure.";

            boolean modChanged = (index & 14) == 4 || ((index & 8) != 0 && composer2.changed(moduleBase));
            Object rememberedGroup = composer2.rememberedValue();
            if (modChanged || rememberedGroup == Composer.Companion.getEmpty()) {
                rememberedGroup = readActiveGroupNonObservably(navState, moduleBase);
                composer2.updateRememberedValue(rememberedGroup);
            }
            Setting pendingSetting = (Setting) ComposeStateUtils.remember(
                    composer2, modChanged, navState::consumePendingFocusSetting
            );
            boolean callbackChanged = composer2.changedInstance(navState)
                    | ((index & 14) == 4 || ((index & 8) != 0 && composer2.changedInstance(moduleBase)));
            Function1 onGroupChange = (Function1) ComposeStateUtils.remember(
                    composer2, callbackChanged,
                    () -> (Function1) (str -> ModuleSettingsBodyUi.resolveTarget(navState, moduleBase, (String) str))
            );
            ModuleSettingsListUi.renderSection(
                    configManager, str2, closeCallback, moduleName, desc, emptyMsg, null,
                    (String) rememberedGroup, pendingSetting, onGroupChange,
                    composer2, ConfigManager.STABILITY_FLAGS | (112 & index), 64
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsBodyUi.renderContent(
                            moduleBase, str2, idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }
}
