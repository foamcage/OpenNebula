package zip.nebula.client.ui.screen.mainmenu;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.input.ScrollHostCompositionLocal;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.screen.core.ClientNavigationShell;
import zip.nebula.client.ui.screen.core.ClientNavigationShell.NavigationRoute;
import zip.nebula.client.ui.screen.core.HeaderSearchBar;
import zip.nebula.client.ui.screen.core.LocalNavController;
import zip.nebula.client.ui.screen.core.NavigationItemData;
import zip.nebula.client.ui.screen.core.NavigationRouteBuilder;
import zip.nebula.client.ui.screen.core.NavigationTransitionHost;
import zip.nebula.client.ui.screen.core.SidebarNavigation;
import zip.nebula.client.ui.screen.settings.ModuleNavigationState;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ClientNavigationShellBody {
    private ClientNavigationShellBody() {
    }

    public static int dirtyObjectBit(
            Composer composer,
            Object value,
            int changed,
            int instanceMask,
            int changedBit,
            int unchangedBit
    ) {
        boolean isChanged = (changed & instanceMask) == 0
                ? composer.changed(value)
                : composer.changedInstance(value);
        return isChanged ? changedBit : unchangedBit;
    }

    private static List<String> collectAccessibleModuleCategories() {
        List<String> categories = new ArrayList<>();
        for (Object item : ModuleRegistry.INSTANCE.getREGISTERED_MODULES()) {
            ModuleBase module = (ModuleBase) item;
            if (module.isAccessible()) {
                categories.add(module.getCategoryName());
            }
        }
        return CollectionsKt.distinct(categories);
    }

    private static Pair<String, String> resolveHeaderTitleAndSubtitle(String routeId, ModuleBase activeModule) {
        NavigationRoute matchedRoute = null;
        for (Object item : ClientNavigationShell.items) {
            NavigationRoute route = (NavigationRoute) item;
            if (Objects.equals(route.getNavData().getId(), routeId)) {
                matchedRoute = route;
                break;
            }
        }
        NavigationItemData navData = matchedRoute != null ? matchedRoute.getNavData() : null;
        String title = navData != null && navData.getTitle() != null ? navData.getTitle() : "";
        String subtitle = "";
        if (activeModule != null && activeModule.getModuleName() != null) {
            subtitle = activeModule.getModuleName();
        } else if (navData != null && navData.getSubtitle() != null) {
            subtitle = navData.getSubtitle();
        }
        return new Pair<>(title, subtitle);
    }

    private static String resolveSearchPlaceholder(String routeId, ModuleBase activeModule) {
        if (activeModule != null) {
            return "Search " + activeModule.getModuleName() + " settings...";
        }
        return switch (routeId) {
            case "routes" -> "Search routes...";
            case "keybinds" -> "Search keybinds...";
            case "modules" -> "Search modules & settings...";
            case "settings" -> "Search settings...";
            default -> "Search...";
        };
    }

    private static String normalizeSearchQuery(MutableState searchState) {
        String raw = (String) searchState.getValue();
        return StringsKt.trim(raw).toString().length() >= 2 ? raw : "";
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeShellBody(
            NavController providedNavController,
            ModuleNavigationState providedModuleNavState,
            AnimatedVisibilityScope visibilityScope,
            Composer composer,
            int changed
    ) {
        if (!composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            composer.skipToGroupEnd();
            return Unit.INSTANCE;
        }
        NavController navController = resolveNavController(providedNavController, composer);
        State currentRouteState = navController.getCurrentRoute();
        ModuleNavigationState moduleNavState = resolveModuleNavState(providedModuleNavState, composer);
        String routeId = (String) currentRouteState.getValue();
        ModuleBase activeModule = Objects.equals(routeId, "modules") ? moduleNavState.getSelectedModule() : null;
        Object rememberedCategories = composer.rememberedValue();
        if (rememberedCategories == Composer.Companion.getEmpty()) {
            rememberedCategories = collectAccessibleModuleCategories();
            composer.updateRememberedValue(rememberedCategories);
        }
        List moduleCategories = (List) rememberedCategories;
        boolean routeOrModuleChanged = composer.changed(routeId) | composer.changed(activeModule);
        Object rememberedSearchState = composer.rememberedValue();
        if (routeOrModuleChanged || rememberedSearchState == Composer.Companion.getEmpty()) {
            rememberedSearchState = ComposeStateUtils.mutableStateOf("");
            composer.updateRememberedValue(rememberedSearchState);
        }
        MutableState searchState = (MutableState) rememberedSearchState;
        boolean searchStateChanged = composer.changed(searchState);
        Object rememberedClearSearch = composer.rememberedValue();
        if (searchStateChanged || rememberedClearSearch == Composer.Companion.getEmpty()) {
            Function0 clearAction = () -> {
                searchState.setValue("");
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(clearAction);
            rememberedClearSearch = clearAction;
        }
        Function0 onClearSearch = (Function0) rememberedClearSearch;
        Object rememberedHeaderPair = composer.rememberedValue();
        if (routeOrModuleChanged || rememberedHeaderPair == Composer.Companion.getEmpty()) {
            rememberedHeaderPair = resolveHeaderTitleAndSubtitle(routeId, activeModule);
            composer.updateRememberedValue(rememberedHeaderPair);
        }
        Pair headerPair = (Pair) rememberedHeaderPair;
        String headerTitle = (String) headerPair.component1();
        String headerSubtitle = (String) headerPair.component2();
        Object rememberedPlaceholder = composer.rememberedValue();
        if (routeOrModuleChanged || rememberedPlaceholder == Composer.Companion.getEmpty()) {
            rememberedPlaceholder = resolveSearchPlaceholder(routeId, activeModule);
            composer.updateRememberedValue(rememberedPlaceholder);
        }
        String searchPlaceholder = (String) rememberedPlaceholder;
        renderShellFrame(
                navController,
                routeId,
                moduleCategories,
                moduleNavState,
                headerTitle,
                headerSubtitle,
                searchState,
                searchPlaceholder,
                onClearSearch,
                composer
        );
        return Unit.INSTANCE;
    }

    @Composable
    private static NavController resolveNavController(NavController provided, Composer composer) {
        if (provided == null) {
            composer.startReplaceGroup(1181262805);
            String initialId = ((NavigationRoute) CollectionsKt.first(ClientNavigationShell.items)).getNavData().getId();
            NavController remembered = LocalNavController.rememberUiValue(initialId, composer, 0);
            composer.endReplaceGroup();
            return remembered;
        }
        composer.startReplaceGroup(1181262030);
        composer.endReplaceGroup();
        return provided;
    }

    @Composable
    private static ModuleNavigationState resolveModuleNavState(ModuleNavigationState provided, Composer composer) {
        if (provided == null) {
            composer.startReplaceGroup(-2035370072);
            Object remembered = composer.rememberedValue();
            if (remembered == Composer.Companion.getEmpty()) {
                remembered = new ModuleNavigationState();
                composer.updateRememberedValue(remembered);
            }
            composer.endReplaceGroup();
            return (ModuleNavigationState) remembered;
        }
        composer.startReplaceGroup(1181268022);
        composer.endReplaceGroup();
        return provided;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderShellFrame(
            NavController navController,
            String routeId,
            List moduleCategories,
            ModuleNavigationState moduleNavState,
            String headerTitle,
            String headerSubtitle,
            MutableState searchState,
            String searchPlaceholder,
            Function0 onClearSearch,
            Composer composer
    ) {
        MeasurePolicy rootBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
        ComposeLayoutHelpers.beginLayoutNode(
                composer,
                rootBoxPolicy,
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
        );
        Modifier windowBoxMod = ComposeLayout.sizeWH(
                ComposeLayout.paddingAll(Modifier.Companion, ComposeUnits.dp(24.0F)),
                ComposeUnits.dp(1500.0F),
                ComposeUnits.dp(800.0F)
        );
        Shape corner8 = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F));
        long zeroBits = (long) Float.floatToRawIntBits(ComposeUnits.dp(0.0F));
        long dpOffsetZero = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(
                zeroBits << 32 | zeroBits & 0xFFFFFFFFL
        );
        Shadow dropShadow = KotlinReflectBridge.newSynthetic(
                Shadow.class,
                "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ComposeUnits.dp(23.0F),
                ThemeColors.INSTANCE.scrim(composer, 6),
                ComposeUnits.dp(14.0F),
                dpOffsetZero,
                0.387F,
                0,
                32,
                null
        );
        Modifier shadowedShell = ShadowKt.dropShadow(windowBoxMod, corner8, dropShadow);
        MeasurePolicy shellRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                Alignment.Companion.getTop(),
                composer,
                6
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, shellRowPolicy, shadowedShell);
        RowScope rowScope = RowScopeInstance.INSTANCE;
        Modifier sidebarCardMod = ComposeGraphics.border(
                ComposeGraphics.background(
                        ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(212.0F)), 0.0F, 1),
                        ThemeColors.INSTANCE.background(composer, 6),
                        ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                ),
                ComposeUnits.dp(1.0F),
                ThemeColors.INSTANCE.divider(composer, 6),
                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
        );
        MeasurePolicy sidebarBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
        ComposeLayoutHelpers.beginLayoutNode(composer, sidebarBoxPolicy, sidebarCardMod);
        renderSidebarHost(
                navController,
                routeId,
                moduleCategories,
                moduleNavState,
                composer,
                NavController.STABLE_MASK | ModuleNavigationState.COMPOSE_STABILITY << 9
        );
        composer.endNode();
        Modifier mainColMod = ComposeLayout.fillMaxHeight(
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                0.0F,
                1
        );
        MeasurePolicy mainColPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                Alignment.Companion.getStart(),
                composer,
                6
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, mainColPolicy, mainColMod);
        ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
        Modifier headerCardMod = ClipKt.clip(
                ComposeGraphics.border(
                        ComposeGraphics.background(
                                ComposeLayout.height(
                                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                        ComposeUnits.dp(58.0F)
                                ),
                                ThemeColors.INSTANCE.background(composer, 6),
                                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                        ),
                        ComposeUnits.dp(1.0F),
                        ThemeColors.INSTANCE.divider(composer, 6),
                        ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                ),
                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
        );
        MeasurePolicy headerBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
        ComposeLayoutHelpers.beginLayoutNode(composer, headerBoxPolicy, headerCardMod);
        boolean showSearch = !Objects.equals(routeId, "profile") && !Objects.equals(routeId, "bound-keybinds");
        renderHeaderHost(headerTitle, headerSubtitle, searchState, searchPlaceholder, showSearch, composer, 0);
        composer.endNode();
        Modifier contentCardMod = ClipKt.clip(
                ComposeGraphics.border(
                        ComposeGraphics.background(
                                ComposeLayout.fillMaxHeight(
                                        ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2),
                                        0.0F,
                                        1
                                ),
                                ThemeColors.INSTANCE.background(composer, 6),
                                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                        ),
                        ComposeUnits.dp(1.0F),
                        ThemeColors.INSTANCE.divider(composer, 6),
                        ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                ),
                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
        );
        MeasurePolicy contentBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
        ComposeLayoutHelpers.beginLayoutNode(composer, contentBoxPolicy, contentCardMod);
        ProvidedValue[] locals = new ProvidedValue[]{
                ScrollHostCompositionLocal.getLOCAL_SCROLL_HOST().provides(moduleNavState),
                GuiNavigationLocals.getLOCAL_CLOSE_CALLBACK().provides(onClearSearch)
        };
        CompositionLocalKt.CompositionLocalProvider(
                locals,
                (Function2) ComposableLambdaKt.rememberComposableLambda(
                        986772537,
                        true,
                        (Function2) (innerComposer, innerChanged) -> composeNavTransitionContent(
                                navController,
                                searchState,
                                (Composer) innerComposer,
                                ((Number) innerChanged).intValue()
                        ),
                        composer,
                        54
                ),
                composer,
                48
        );
        composer.endNode();
        composer.endNode();
        composer.endNode();
        composer.endNode();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeNavTransitionContent(
            NavController navController,
            MutableState searchState,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            boolean stateChanged = composer.changed(searchState);
            Object queryProvider = composer.rememberedValue();
            if (stateChanged || queryProvider == Composer.Companion.getEmpty()) {
                Function0 action = () -> normalizeSearchQuery(searchState);
                composer.updateRememberedValue(action);
                queryProvider = action;
            }
            Object routeBuilderFn = composer.rememberedValue();
            if (routeBuilderFn == Composer.Companion.getEmpty()) {
                Function1 cb = builder -> ClientNavigationShell.resolveTarget((NavigationRouteBuilder) builder);
                composer.updateRememberedValue(cb);
                routeBuilderFn = cb;
            }
            NavigationTransitionHost.renderSection(
                    navController,
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    (Function0) queryProvider,
                    null,
                    null,
                    null,
                    null,
                    (Function1) routeBuilderFn,
                    composer,
                    12582960 | NavController.STABLE_MASK,
                    120
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderHeaderHost(
            String title,
            String subtitle,
            MutableState searchState,
            String placeholder,
            boolean showSearch,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(1407593251);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(title) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(subtitle) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(searchState) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changed(placeholder) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            dirty |= composer.changed(showSearch) ? 16384 : 8192;
        }
        if (composer.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            String query = (String) searchState.getValue();
            boolean stateDirty = (dirty & 896) == 256;
            Object onQueryChange = composer.rememberedValue();
            if (stateDirty || onQueryChange == Composer.Companion.getEmpty()) {
                Function1 cb = str -> {
                    searchState.setValue((String) str);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cb);
                onQueryChange = cb;
            }
            HeaderSearchBar.renderHeaderBar(
                    title,
                    subtitle,
                    query,
                    (Function1) onQueryChange,
                    placeholder,
                    showSearch,
                    composer,
                    14 & dirty | 112 & dirty | 57344 & dirty << 3 | 458752 & dirty << 3,
                    0
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderHeaderHost(
                        title,
                        subtitle,
                        searchState,
                        placeholder,
                        showSearch,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSidebarHost(
            NavController navController,
            String selectedRouteId,
            List moduleCategories,
            ModuleNavigationState moduleNavState,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(-983793533);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyObjectBit(composer, navController, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(selectedRouteId) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= dirtyObjectBit(composer, moduleCategories, changed, 512, 256, 128);
        }
        if ((changed & 3072) == 0) {
            dirty |= dirtyObjectBit(composer, moduleNavState, changed, 4096, 2048, 1024);
        }
        if (composer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            List subcategories = Objects.equals(selectedRouteId, "modules")
                    ? moduleCategories
                    : CollectionsKt.emptyList();
            String selectedCategory = moduleNavState.getSelectedCategory();
            if (selectedCategory == null) {
                selectedCategory = (String) CollectionsKt.firstOrNull(moduleCategories);
            }
            if (selectedCategory == null) {
                selectedCategory = "";
            }
            boolean navStateDirty = (dirty & 7168) == 2048
                    || (dirty & 4096) != 0 && composer.changedInstance(moduleNavState);
            Object onScrollToCategory = composer.rememberedValue();
            if (navStateDirty || onScrollToCategory == Composer.Companion.getEmpty()) {
                Function1 cb = cat -> {
                    moduleNavState.scrollToCategory((String) cat);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cb);
                onScrollToCategory = cb;
            }
            Object onRouteReselect = ComposeStateUtils.remember(
                    composer,
                    navStateDirty,
                    () -> (Function1) (id -> {
                        if (Objects.equals(id, "modules")) {
                            moduleNavState.closeModule();
                        }
                        return Unit.INSTANCE;
                    })
            );
            SidebarNavigation.renderSidebar(
                    navController,
                    ClientNavigationShell.primaryItems,
                    selectedRouteId,
                    subcategories,
                    selectedCategory,
                    (Function1) onScrollToCategory,
                    (Function1) onRouteReselect,
                    composer,
                    NavController.STABLE_MASK | 14 & dirty | 896 & dirty << 3,
                    0
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderSidebarHost(
                        navController,
                        selectedRouteId,
                        moduleCategories,
                        moduleNavState,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }
}
