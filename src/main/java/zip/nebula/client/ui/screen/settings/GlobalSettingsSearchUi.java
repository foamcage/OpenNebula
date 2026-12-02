package zip.nebula.client.ui.screen.settings;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.DelayKt;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.screen.settings.module.GlobalSettingsSearchWidgetsUi;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.SettingChangeTracker;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.surface.BannerSettingState;
import zip.nebula.client.ui.widget.surface.SettingSectionModel;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class GlobalSettingsSearchUi {

    private static int dirtyModuleBit(Composer composer, int idx, ModuleBase moduleBase) {
        boolean changed = (idx & 64) == 0 ? composer.changed(moduleBase) : composer.changedInstance(moduleBase);
        return changed ? 32 : 16;
    }

    private static List filterAccessibleModules() {
        List result = new ArrayList();
        for (Object item : ModuleRegistry.INSTANCE.getREGISTERED_MODULES()) {
            ModuleBase module = (ModuleBase) item;
            if (module.isAccessible()) {
                result.add(module);
            }
        }
        return result;
    }

    private static List filterModulesByQuery(List accessibleModules, String query) {
        List result = new ArrayList();
        for (Object item : accessibleModules) {
            ModuleBase module = (ModuleBase) item;
            if (StringsKt.contains(module.getModuleName(), query, true) || StringsKt.contains(module.getDescription(), query, true)) {
                result.add(module);
            }
        }
        return result;
    }

    private static boolean categoryHasMatchingSetting(SettingCategory category, String query) {
        String effectiveQuery = matchesSettingCategory(category, query) ? "" : query;
        for (Object item : category.getSettings()) {
            if (isSetting((Setting) item, effectiveQuery)) {
                return true;
            }
        }
        return false;
    }

    private static boolean moduleHasMatchingSetting(ModuleBase module, String query) {
        for (Object item : module.getConfigManager().getCategories()) {
            if (categoryHasMatchingSetting((SettingCategory) item, query)) {
                return true;
            }
        }
        return false;
    }

    private static List filterModulesWithMatchingSettings(List accessibleModules, String query) {
        List result = new ArrayList();
        for (Object item : accessibleModules) {
            ModuleBase module = (ModuleBase) item;
            if (moduleHasMatchingSetting(module, query)) {
                result.add(module);
            }
        }
        return result;
    }

    private static FilteredSettingGroup buildFilteredGroup(SettingSectionModel sectionModel, String query) {
        if (!sectionModel.isState()) {
            return null;
        }
        String effectiveQuery = matchesSettingCategory(sectionModel.getSettingCategory(), query) ? "" : query;
        List matchingItems = new ArrayList();
        for (Object item : sectionModel.getItems()) {
            SettingUiState uiState = (SettingUiState) item;
            if (!(uiState instanceof BannerSettingState) && isSetting(uiState.getSetting(), effectiveQuery)) {
                matchingItems.add(uiState);
            }
        }
        return matchingItems.isEmpty() ? null : new FilteredSettingGroup(sectionModel.getSettingCategory(), matchingItems);
    }

    private static List buildModuleSearchGroups(List modules, List trackers, String query) {
        List result = new ArrayList();
        for (Object item : CollectionsKt.zip(modules, trackers)) {
            Pair pair = (Pair) item;
            ModuleBase module = (ModuleBase) pair.component1();
            SettingChangeTracker tracker = (SettingChangeTracker) pair.component2();
            List sections = new ArrayList();
            for (Object sectionObj : tracker.getTrackedSettings()) {
                FilteredSettingGroup group = buildFilteredGroup((SettingSectionModel) sectionObj, query);
                if (group != null) {
                    sections.add(group);
                }
            }
            if (!sections.isEmpty()) {
                result.add(new ModuleSearchGroup(module, sections));
            }
        }
        return result;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(
        String str,
        ModuleBase moduleBase,
        Function1 callback,
        Function2 block,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1090207016);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyModuleBit(composer2, idx, moduleBase);
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(block) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(modifier) ? 16384 : 8192;
        }

        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            String trimmedQuery = StringsKt.trim(str).toString();
            Object cachedAccessible = composer2.rememberedValue();
            if (cachedAccessible == Composer.Companion.getEmpty()) {
                cachedAccessible = filterAccessibleModules();
                composer2.updateRememberedValue(cachedAccessible);
            }
            List accessibleModules = (List) cachedAccessible;

            boolean queryOrListChanged = composer2.changed(trimmedQuery) | composer2.changed(accessibleModules);
            Object cachedMatchedModules = composer2.rememberedValue();
            if (queryOrListChanged || cachedMatchedModules == Composer.Companion.getEmpty()) {
                cachedMatchedModules = filterModulesByQuery(accessibleModules, trimmedQuery);
                composer2.updateRememberedValue(cachedMatchedModules);
            }
            List matchedModules = (List) cachedMatchedModules;

            Object cachedDebouncedState = composer2.rememberedValue();
            if (cachedDebouncedState == Composer.Companion.getEmpty()) {
                cachedDebouncedState = ComposeStateUtils.mutableStateOf(trimmedQuery);
                composer2.updateRememberedValue(cachedDebouncedState);
            }
            MutableState debouncedState = (MutableState) cachedDebouncedState;

            boolean queryChanged = composer2.changed(trimmedQuery);
            Object cachedDebounceTask = composer2.rememberedValue();
            if (queryChanged || cachedDebounceTask == Composer.Companion.getEmpty()) {
                cachedDebounceTask = new AsyncTask(trimmedQuery, debouncedState, null);
                composer2.updateRememberedValue(cachedDebounceTask);
            }
            EffectsKt.LaunchedEffect(trimmedQuery, (Function2) cachedDebounceTask, composer2, 0);

            String debouncedQuery = resolveText(debouncedState);
            boolean debouncedChanged = composer2.changed(debouncedQuery) | composer2.changed(accessibleModules);
            Object cachedSettingModules = composer2.rememberedValue();
            if (debouncedChanged || cachedSettingModules == Composer.Companion.getEmpty()) {
                cachedSettingModules = filterModulesWithMatchingSettings(accessibleModules, debouncedQuery);
                composer2.updateRememberedValue(cachedSettingModules);
            }
            List modulesWithSettings = (List) cachedSettingModules;
            List matchedSettingGroups = rememberUiValue(modulesWithSettings, debouncedQuery, composer2, 0);

            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, ComposeLayout.fillMaxSize(modifier, 0.0F, 1));
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            boolean hasAnyResults = !matchedModules.isEmpty() || !matchedSettingGroups.isEmpty();
            if (!hasAnyResults) {
                composer2.startReplaceGroup(1802057330);
                NebulaUiPrimitives.renderSectionAlt(
                    "search", "No results for \"" + trimmedQuery + "\"", "Try a module name, a setting, or a keyword.",
                    null, null, composer2, 390, 24
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1802327960);
                LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
                PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_0680j_4(ComposeUnits.dp(24.0F));
                boolean listBlockChanged = composer2.changedInstance(matchedModules)
                    | composer2.changedInstance(matchedSettingGroups)
                    | ((index & 112) == 32 || ((index & 64) != 0 && composer2.changedInstance(moduleBase)))
                    | (index & 896) == 256
                    | (index & 7168) == 2048;
                Object cachedListBlock = composer2.rememberedValue();
                if (listBlockChanged || cachedListBlock == Composer.Companion.getEmpty()) {
                    cachedListBlock = (Function1) (lazyListScope -> resolveModulesHeader(
                        matchedModules, matchedSettingGroups, moduleBase, callback, block, (LazyListScope) lazyListScope
                    ));
                    composer2.updateRememberedValue(cachedListBlock);
                }
                LazyDslKt.LazyColumn(
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    lazyListState, paddingValues, false, null, null, null, false, null, null,
                    (Function1) cachedListBlock, composer2, 390, 0, 1016
                );
                ThemedScrollbars.renderAutoVerticalLazyListScrollbar(boxScope, lazyListState, composer2, 6);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> renderContent(
                    str, moduleBase, callback, block, capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    private static final List rememberUiValue(List list, String str, Composer composer, int idx) {
        Object cachedMap = composer.rememberedValue();
        if (cachedMap == Composer.Companion.getEmpty()) {
            cachedMap = new HashMap();
            composer.updateRememberedValue(cachedMap);
        }
        HashMap trackerCache = (HashMap) cachedMap;
        Collection trackersList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        for (Object item : list) {
            ModuleBase module = (ModuleBase) item;
            SettingChangeTracker tracker = (SettingChangeTracker) trackerCache.get(module);
            if (tracker == null) {
                tracker = new SettingChangeTracker(module.getConfigManager());
                trackerCache.put(module, tracker);
            }
            trackersList.add(tracker);
        }
        List trackers = (List) trackersList;

        composer.startReplaceGroup(425056331);
        int revisionSum = 0;
        for (Object item2 : trackers) {
            SettingChangeTracker tracker = (SettingChangeTracker) item2;
            composer.startMovableGroup(508546304, tracker);
            revisionSum += tracker.observeRevision(composer, SettingChangeTracker.STABILITY_FLAGS);
            composer.endMovableGroup();
        }
        composer.endReplaceGroup();

        boolean queryChanged = ((idx & 112 ^ 48) > 32 && composer.changed(str)) || (idx & 48) == 32;
        boolean changed = composer.changed(trackers) | queryChanged | composer.changed(revisionSum);
        Object cachedGroups = composer.rememberedValue();
        if (!changed && cachedGroups != Composer.Companion.getEmpty()) {
            return (List) cachedGroups;
        }
        List groups = buildModuleSearchGroups(list, trackers, str);
        composer.updateRememberedValue(groups);
        return groups;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(ModuleBase moduleBase, Function0 action, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        GlobalSettingsSearchWidgetsUi.renderModuleHeaderRow(moduleBase, action, modifier, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(long longVal, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        GlobalSettingsSearchWidgetsUi.renderOpenTrailingBadge(longVal, modifier, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSectionAlt(String str, int idx, Modifier modifier, Composer composer2, int changed, int defaultFlags) {
        GlobalSettingsSearchWidgetsUi.renderSearchSectionBanner(str, idx, modifier, composer2, changed, defaultFlags);
    }

    private static final boolean isSetting(Setting setting, String str) {
        if (setting instanceof BannerSetting) {
            return false;
        }
        if (str.length() == 0) {
            return true;
        }
        if (StringsKt.contains(setting.getName(), str, true)) {
            return true;
        }
        String description = setting.getDescription();
        return description != null && StringsKt.contains(description, str, true);
    }

    private static final boolean matchesSettingCategory(SettingCategory settingCategory, String str) {
        return str.length() > 0 && StringsKt.contains(settingCategory.getCategoryName(), str, true);
    }

    private static final String resolveText(MutableState state) {
        return (String) state.getValue();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(List list, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderSectionAlt(
                "Modules", list.size(), ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, 0.0F, 0.0F, ComposeUnits.dp(16.0F), 7),
                composer, 390, 0
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(List list, List list2, ModuleBase moduleBase, Function1 callback, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            float bottomDp = !list.isEmpty() ? ComposeUnits.dp(32.0F) : ComposeUnits.dp(0.0F);
            Modifier mod = ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, 0.0F, 0.0F, bottomDp, 7);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, mod);
            ModuleSettingsView.renderSectionAlt(list2, false, moduleBase, callback, 0.0F, composer, 48 | (ModuleBase.STABILITY_FLAGS << 6), 16);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderSettings(List list, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            int totalMatches = 0;
            for (Object item : list) {
                totalMatches += ((ModuleSearchGroup) item).getTotalMatches();
            }
            renderSectionAlt(
                "Settings", totalMatches, ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, 0.0F, 0.0F, ComposeUnits.dp(16.0F), 7),
                composer, 390, 0
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveComposableContent(Function2 block, ModuleSearchGroup moduleSearchGroup) {
        return GlobalSettingsSearchWidgetsUi.invokeOpenFirstSetting(block, moduleSearchGroup);
    }

    public static final Unit resolveModulesHeader(List list, List list2, ModuleBase moduleBase, Function1 callback, Function2 block, LazyListScope lazyListScope) {
        return GlobalSettingsSearchWidgetsUi.populateSearchLazyColumn(list, list2, moduleBase, callback, block, lazyListScope);
    }

    public static final Unit renderContent(
        String str, ModuleBase moduleBase, Function1 callback, Function2 block, Modifier modifier, int idx, int index, Composer composer, int changed
    ) {
        renderSection(str, moduleBase, callback, block, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(ModuleSearchGroup moduleSearchGroup, Function0 action, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderSection(
                moduleSearchGroup.getModule(), action,
                ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, 0.0F, 0.0F, ComposeUnits.dp(8.0F), 7),
                composer, 384 | ModuleBase.STABILITY_FLAGS, 0
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(FilteredSettingGroup filteredSettingGroup, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            NebulaUiPrimitives.renderSection(
                filteredSettingGroup.getGroup().getCategoryName(),
                ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(10.0F), ComposeUnits.dp(4.0F), 0.0F, ComposeUnits.dp(8.0F), 4),
                composer, 48, 0
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(ModuleBase moduleBase, Function0 action, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(moduleBase, action, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(long longVal, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(longVal, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(String str, int idx, Modifier modifier, int index, int offset, Composer composer, int changed) {
        renderSectionAlt(str, idx, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), offset);
        return Unit.INSTANCE;
    }

    public static final String resolveTextPrimary(MutableState state) {
        return resolveText(state);
    }

    public static final void processUiState(MutableState state, String str) {
        state.setValue(str);
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final String text;
        public final MutableState uiState;

        public AsyncTask(String text2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.text = text2;
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    if (Objects.equals(this.text, resolveTextPrimary(this.uiState))) {
                        return Unit.INSTANCE;
                    }
                    this.label = 1;
                    if (DelayKt.delay(150L, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> ResultKt.throwOnFailure(obj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            processUiState(this.uiState, this.text);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncTask(this.text, this.uiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ModuleSearchGroup {
        public final ModuleBase module;
        public final List sections;
        public final int totalMatches;

        public ModuleSearchGroup(ModuleBase module2, List sections2) {
            this.module = module2;
            this.sections = sections2;
            int total = 0;
            for (Object item : this.sections) {
                total += ((FilteredSettingGroup) item).getEntries().size();
            }
            this.totalMatches = total;
        }

        public final ModuleBase getModule() {
            return this.module;
        }

        public final List getSections() {
            return this.sections;
        }

        public final int getTotalMatches() {
            return this.totalMatches;
        }
    }

    public static final class FilteredSettingGroup {
        public final SettingCategory group;
        public final List entries;

        public FilteredSettingGroup(SettingCategory group2, List entries2) {
            this.group = group2;
            this.entries = entries2;
        }

        public final SettingCategory getGroup() {
            return this.group;
        }

        public final List getEntries() {
            return this.entries;
        }
    }
}
