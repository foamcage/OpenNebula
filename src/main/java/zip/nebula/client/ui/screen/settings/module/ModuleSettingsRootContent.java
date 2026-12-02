package zip.nebula.client.ui.screen.settings.module;

import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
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
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.input.ScrollHostCompositionLocal;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.compose.runtime.SuspendEditGuard;
import zip.nebula.client.ui.screen.settings.GlobalSettingsSearchUi;
import zip.nebula.client.ui.screen.settings.ModuleNavigationState;
import zip.nebula.client.ui.screen.settings.ModuleSettingsBodyUi;
import zip.nebula.client.ui.screen.settings.ModuleSettingsView;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.surface.SettingHeaderTag;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class ModuleSettingsRootContent {

    private ModuleSettingsRootContent() {
    }

    private static int dirtyMapBit(Composer composer, Map map, int idx) {
        boolean changed = (idx & 64) == 0 ? composer.changed(map) : composer.changedInstance(map);
        return changed ? 32 : 16;
    }

    private static int dirtyModuleSlot4Bit(Composer composer, ModuleBase moduleBase, int idx) {
        boolean changed = (idx & 32768) == 0 ? composer.changed(moduleBase) : composer.changedInstance(moduleBase);
        return changed ? 16384 : 8192;
    }

    private static int dirtyModuleSlot1Bit(Composer composer, ModuleBase moduleBase, int idx) {
        boolean changed = (idx & 64) == 0 ? composer.changed(moduleBase) : composer.changedInstance(moduleBase);
        return changed ? 32 : 16;
    }

    private static List collectAccessibleModules() {
        List accessible = new ArrayList();
        for (Object item : ModuleRegistry.INSTANCE.getREGISTERED_MODULES()) {
            ModuleBase moduleBase = (ModuleBase) item;
            if (moduleBase.isAccessible()) {
                accessible.add(moduleBase);
            }
        }
        return accessible;
    }

    private static LinkedHashMap groupByCategory(List modules) {
        LinkedHashMap grouped = new LinkedHashMap();
        for (Object item : modules) {
            ModuleBase moduleBase = (ModuleBase) item;
            String category = moduleBase.getCategoryName();
            List bucket = (List) grouped.get(category);
            if (bucket == null) {
                bucket = new ArrayList();
                grouped.put(category, bucket);
            }
            bucket.add(moduleBase);
        }
        return grouped;
    }

    private static Map buildCategoryIndexMap(Map groupedModules) {
        Iterable indexedKeys = CollectionsKt.withIndex(groupedModules.keySet());
        int capacity = RangesKt.coerceAtLeast(
                MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(indexedKeys, 10)), 16
        );
        Map result = new LinkedHashMap(capacity);
        for (Object item : indexedKeys) {
            IndexedValue indexed = (IndexedValue) item;
            result.put(indexed.component2(), indexed.component1());
        }
        return result;
    }

    @Composable
    public static void renderModulesBrowserOrSearch(
            String str, Map map, LazyListState lazyListState, String str2, ModuleBase moduleBase,
            Function1 callback, Function2 block, Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-264492547);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyMapBit(composer2, map, idx);
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(lazyListState) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(str2) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= dirtyModuleSlot4Bit(composer2, moduleBase, idx);
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(block) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            index |= 12582912;
        } else if ((idx & 12582912) == 0) {
            index |= composer2.changed(modifier) ? 8388608 : 4194304;
        }
        if (composer2.shouldExecute((index & 4793491) != 4793490, index & 1)) {
            if ((defaultFlags & 128) != 0) {
                modifier = Modifier.Companion;
            }
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, boxPolicy, ComposeLayout.fillMaxSize(modifier, 0.0F, 1)
            );
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            if (!StringsKt.isBlank(str)) {
                composer2.startReplaceGroup(-2024476610);
                GlobalSettingsSearchUi.renderSection(
                        str, moduleBase, callback, block, null, composer2,
                        (14 & index) | (ModuleBase.STABILITY_FLAGS << 3) | (112 & (index >> 9))
                                | (896 & (index >> 9)) | (7168 & (index >> 9)),
                        16
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-2024124791);
                Modifier listMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                PaddingValues contentPad = ComposeUiReflectBridge.PaddingKt_PaddingValues_0680j_4(ComposeUnits.dp(24.0F));
                Vertical spacing = ComposeLayout.spacedBy(ComposeUnits.dp(24.0F));
                boolean listChanged = ((index & 112) == 32 || ((index & 64) != 0 && composer2.changedInstance(map)))
                        | ((index & 7168) == 2048)
                        | ((index & 57344) == 16384 || ((index & 32768) != 0 && composer2.changedInstance(moduleBase)))
                        | ((index & 458752) == 131072);
                Object rememberedBuilder = composer2.rememberedValue();
                if (listChanged || rememberedBuilder == Composer.Companion.getEmpty()) {
                    rememberedBuilder = (Function1) (scope -> ModuleSettingsView.onLookupMap(
                            map, str2, moduleBase, callback, (LazyListScope) scope
                    ));
                    composer2.updateRememberedValue(rememberedBuilder);
                }
                LazyDslKt.LazyColumn(
                        listMod, lazyListState, contentPad, false, spacing,
                        null, null, false, null, null, (Function1) rememberedBuilder,
                        composer2, 24966 | (112 & (index >> 3)), 0, 1000
                );
                ThemedScrollbars.renderVerticalLazyListScrollbar(
                        boxScope, lazyListState, null, null, 0.0F, 0.0F, null,
                        composer2, 6 | (112 & (index >> 3)), 62
                );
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
                    (composer, number) -> ModuleSettingsView.composeContent(
                            str, map, lazyListState, str2, moduleBase, callback, block, cMod, idx, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static Unit renderAnimatedModulePane(
            String str, LinkedHashMap map, LazyListState lazyListState,
            ModuleNavigationState moduleNavigationState, List list, MutableState state, MutableState state2,
            AnimatedContentScope animatedContentScope, ModuleBase moduleBase, Composer composer, int idx
    ) {
        int index = idx;
        if ((idx & 48) == 0) {
            index = idx | dirtyModuleSlot1Bit(composer, moduleBase, idx);
        }
        if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            if (moduleBase == null) {
                composer.startReplaceGroup(1009514533);
                String highlightedCategory = (String) state.getValue();
                ModuleBase closingModule = (ModuleBase) state2.getValue();
                boolean navChanged = composer.changedInstance(moduleNavigationState);
                Object rememberedOpenModule = composer.rememberedValue();
                if (navChanged || rememberedOpenModule == Composer.Companion.getEmpty()) {
                    rememberedOpenModule = (Function1) (objVal -> {
                        ModuleNavigationState.openModuleDefault(moduleNavigationState, (ModuleBase) objVal, null, 2, null);
                        return Unit.INSTANCE;
                    });
                    composer.updateRememberedValue(rememberedOpenModule);
                }
                Function2 openWithSetting = (Function2) ComposeStateUtils.remember(
                        composer, navChanged,
                        () -> (Function2) (objVal, obj2) -> {
                            moduleNavigationState.openModule((ModuleBase) objVal, (Setting) obj2);
                            return Unit.INSTANCE;
                        }
                );
                renderModulesBrowserOrSearch(
                        str, map, lazyListState, highlightedCategory, closingModule,
                        (Function1) rememberedOpenModule, openWithSetting, null,
                        composer, ModuleBase.STABILITY_FLAGS << 12, 128
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1009952222);
                boolean navChanged = composer.changedInstance(moduleNavigationState);
                Object rememberedSwitchModule = composer.rememberedValue();
                if (navChanged || rememberedSwitchModule == Composer.Companion.getEmpty()) {
                    rememberedSwitchModule = (Function1) (objVal -> {
                        ModuleNavigationState.openModuleDefault(moduleNavigationState, (ModuleBase) objVal, null, 2, null);
                        return Unit.INSTANCE;
                    });
                    composer.updateRememberedValue(rememberedSwitchModule);
                }
                Function0 closeModule = (Function0) ComposeStateUtils.remember(
                        composer, navChanged,
                        () -> (Function0) () -> {
                            moduleNavigationState.closeModule();
                            return Unit.INSTANCE;
                        }
                );
                ModuleSettingsBodyUi.renderSection(
                        moduleBase, list, (Function1) rememberedSwitchModule, closeModule,
                        composer, ModuleBase.STABILITY_FLAGS | (14 & (index >> 3))
                );
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static void renderRootView(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-711082311);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            String searchQuery = (String) composer2.consume(GuiNavigationLocals.getLOCAL_SEARCH_QUERY());
            ModuleNavigationState navState =
                    (ModuleNavigationState) composer2.consume(ScrollHostCompositionLocal.getLOCAL_SCROLL_HOST());
            ModuleBase selectedModule = navState.getSelectedModule();

            Object rememberedHighlight = composer2.rememberedValue();
            if (rememberedHighlight == Composer.Companion.getEmpty()) {
                rememberedHighlight = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(rememberedHighlight);
            }
            MutableState highlightedCategoryState = (MutableState) rememberedHighlight;

            Object rememberedAccessible = composer2.rememberedValue();
            if (rememberedAccessible == Composer.Companion.getEmpty()) {
                rememberedAccessible = collectAccessibleModules();
                composer2.updateRememberedValue(rememberedAccessible);
            }
            List accessibleModules = (List) rememberedAccessible;

            boolean modulesChanged = composer2.changed(accessibleModules);
            Object rememberedFlattened = composer2.rememberedValue();
            if (modulesChanged || rememberedFlattened == Composer.Companion.getEmpty()) {
                rememberedFlattened = CollectionsKt.flatten(groupByCategory(accessibleModules).values());
                composer2.updateRememberedValue(rememberedFlattened);
            }
            List orderedModules = (List) rememberedFlattened;

            Object rememberedGrouped = composer2.rememberedValue();
            if (modulesChanged || rememberedGrouped == Composer.Companion.getEmpty()) {
                rememberedGrouped = groupByCategory(accessibleModules);
                composer2.updateRememberedValue(rememberedGrouped);
            }
            LinkedHashMap groupedMap = (LinkedHashMap) rememberedGrouped;

            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
            boolean groupedChanged = composer2.changed(groupedMap);
            Object rememberedIndexMap = composer2.rememberedValue();
            if (groupedChanged || rememberedIndexMap == Composer.Companion.getEmpty()) {
                rememberedIndexMap = buildCategoryIndexMap(groupedMap);
                composer2.updateRememberedValue(rememberedIndexMap);
            }
            Map categoryIndexMap = (Map) rememberedIndexMap;

            SuspendEditGuard editGuard = (SuspendEditGuard) ComposeStateUtils.remember(composer2, SuspendEditGuard::new);
            boolean listStateChanged = composer2.changed(lazyListState);
            Object rememberedScrollPos = composer2.rememberedValue();
            if (listStateChanged || rememberedScrollPos == Composer.Companion.getEmpty()) {
                rememberedScrollPos = (Function0) () -> ModuleSettingsView.resolvePairForLazyListState(lazyListState);
                composer2.updateRememberedValue(rememberedScrollPos);
            }
            Function0 scrollPosProvider = (Function0) rememberedScrollPos;

            Object rememberedInitialScrollReq = composer2.rememberedValue();
            if (rememberedInitialScrollReq == Composer.Companion.getEmpty()) {
                rememberedInitialScrollReq = navState.getCategoryScrollRequest();
                composer2.updateRememberedValue(rememberedInitialScrollReq);
            }
            SettingHeaderTag initialScrollTag = (SettingHeaderTag) rememberedInitialScrollReq;
            SettingHeaderTag currentScrollTag = navState.getCategoryScrollRequest();

            boolean scrollTaskChanged = composer2.changedInstance(navState)
                    | composer2.changedInstance(initialScrollTag)
                    | composer2.changedInstance(categoryIndexMap)
                    | composer2.changedInstance(editGuard)
                    | composer2.changed(scrollPosProvider)
                    | composer2.changed(lazyListState);
            Object rememberedScrollTask = composer2.rememberedValue();
            if (scrollTaskChanged || rememberedScrollTask == Composer.Companion.getEmpty()) {
                rememberedScrollTask = new ModuleSettingsView.AsyncTask(
                        navState, initialScrollTag, categoryIndexMap, editGuard,
                        scrollPosProvider, highlightedCategoryState, lazyListState, null
                );
                composer2.updateRememberedValue(rememberedScrollTask);
            }
            EffectsKt.LaunchedEffect(
                    currentScrollTag, (Function2) rememberedScrollTask, composer2, SettingHeaderTag.STABILITY_FLAGS
            );

            boolean syncTaskChanged = composer2.changedInstance(groupedMap)
                    | composer2.changed(scrollPosProvider)
                    | composer2.changedInstance(editGuard)
                    | composer2.changedInstance(navState);
            Object rememberedSyncTask = composer2.rememberedValue();
            if (syncTaskChanged || rememberedSyncTask == Composer.Companion.getEmpty()) {
                rememberedSyncTask = new ModuleSettingsView.OrderedMapTask(
                        groupedMap, scrollPosProvider, editGuard, navState, null
                );
                composer2.updateRememberedValue(rememberedSyncTask);
            }
            EffectsKt.LaunchedEffect(lazyListState, (Function2) rememberedSyncTask, composer2, 0);

            MutableState prevModuleState = (MutableState) ComposeStateUtils.remember(
                    composer2, () -> ComposeStateUtils.mutableStateOf(selectedModule)
            );
            Object rememberedClosingModule = composer2.rememberedValue();
            if (rememberedClosingModule == Composer.Companion.getEmpty()) {
                rememberedClosingModule = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(rememberedClosingModule);
            }
            MutableState closingModuleState = (MutableState) rememberedClosingModule;

            boolean selectedChanged = composer2.changedInstance(selectedModule);
            Object rememberedModuleTask = composer2.rememberedValue();
            if (selectedChanged || rememberedModuleTask == Composer.Companion.getEmpty()) {
                rememberedModuleTask = new ModuleSettingsView.ModuleBaseTask(
                        selectedModule, prevModuleState, closingModuleState, null
                );
                composer2.updateRememberedValue(rememberedModuleTask);
            }
            EffectsKt.LaunchedEffect(
                    selectedModule, (Function2) rememberedModuleTask, composer2, ModuleBase.STABILITY_FLAGS
            );

            Modifier rootSurface = ComposeGraphics.backgroundDefault(
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    ThemeColors.INSTANCE.surface(composer2, 6), null, 2
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, rootSurface);
            Modifier contentClip = ClipKt.clipToBounds(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1));

            Object rememberedTransition = composer2.rememberedValue();
            if (rememberedTransition == Composer.Companion.getEmpty()) {
                rememberedTransition = (Function1) (scope -> ModuleSettingsView.computeContentTransformPrimary(
                        (AnimatedContentTransitionScope) scope
                ));
                composer2.updateRememberedValue(rememberedTransition);
            }
            Object rememberedContentKey = composer2.rememberedValue();
            if (rememberedContentKey == Composer.Companion.getEmpty()) {
                rememberedContentKey = (Function1) (mod -> ModuleSettingsView.resolvePayloadForModuleBase((ModuleBase) mod));
                composer2.updateRememberedValue(rememberedContentKey);
            }
            Function4 contentLambda = ComposableLambdaKt.rememberComposableLambda(
                    536490308, true,
                    (Function4) (animScope, mod, c, num) -> ModuleSettingsView.composeContent(
                            searchQuery, groupedMap, lazyListState, navState, orderedModules,
                            highlightedCategoryState, closingModuleState,
                            (AnimatedContentScope) animScope, (ModuleBase) mod,
                            (Composer) c, ((Number) num).intValue()
                    ),
                    composer2, 54
            );
            AnimatedContentKt.AnimatedContent(
                    selectedModule, contentClip, (Function1) rememberedTransition, null,
                    "ModulesView", (Function1) rememberedContentKey, contentLambda,
                    composer2, 1794480 | ModuleBase.STABILITY_FLAGS, 8
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsView.composeContent(
                            idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }
}
