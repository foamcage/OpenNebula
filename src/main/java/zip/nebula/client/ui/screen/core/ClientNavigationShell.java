package zip.nebula.client.ui.screen.core;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.EasingFunctionsKt;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.window.SingleWindowApplicationScope;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.util.Util;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.screen.ClientGuiScreen;
import zip.nebula.client.ui.screen.dashboard.DashboardCalendarPanel;
import zip.nebula.client.ui.screen.mainmenu.ClientNavigationShellBody;
import zip.nebula.client.ui.screen.settings.ClientSettingsScreen;
import zip.nebula.client.ui.screen.settings.KeybindsManagerScreen;
import zip.nebula.client.ui.screen.settings.ModuleNavigationState;
import zip.nebula.client.ui.screen.settings.ModuleSettingsView;
import zip.nebula.client.ui.screen.settings.WebhookEditorPanel;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ClientNavigationShell {
    public static final List items;
    public static final List primaryItems;
    public static final List secondaryItems;

    static {
        NavigationRoute[] routes = new NavigationRoute[]{
                new NavigationRoute(
                        new NavigationItemData("profile", "user-round", "Profile", "Your personal overview", "Main"),
                        ComposableSlots.INSTANCE.getKeybindsTabSlot()
                ),
                new NavigationRoute(
                        new NavigationItemData("modules", "layout-grid", "Modules", "Manage modules", "Main"),
                        ComposableSlots.INSTANCE.getEmptyPlaceholderSlot()
                ),
                new NavigationRoute(
                        new NavigationItemData("routes", "map-plus", "Routes", "Manage routes", "Main"),
                        ComposableSlots.INSTANCE.getSettingsTabSlot()
                ),
                new NavigationRoute(
                        new NavigationItemData("keybinds", "keyboard", "Command Binds", "Custom command keybinds", "Main"),
                        ComposableSlots.INSTANCE.getDashboardTabSlot()
                ),
                new NavigationRoute(
                        new NavigationItemData("webhooks", "earth", "Webhooks", "Send events to Discord", "Main"),
                        ComposableSlots.INSTANCE.getMilestonesTabSlot()
                ),
                new NavigationRoute(
                        new NavigationItemData(
                                "documentation",
                                "book-text",
                                "Documentation",
                                "Online documentation",
                                "Main",
                                (Function0) ClientNavigationShell::resolveTarget
                        ),
                        ComposableSlots.INSTANCE.getClientSettingsTabSlot()
                ),
                new NavigationRoute(
                        new NavigationItemData("settings", "setting", "Settings", "Configure client", "Configuration"),
                        ComposableSlots.INSTANCE.getPlaceholdersTabSlot()
                ),
                new NavigationRoute(
                        new NavigationItemData(
                                "bound-keybinds",
                                "keyboard",
                                "Bound Keys",
                                "Every keybind on a keyboard",
                                "Configuration"
                        ),
                        ComposableSlots.INSTANCE.getOutsideGuiTabSlot()
                )
        };
        items = CollectionsKt.listOf(routes);
        List<NavigationItemData> navDataList = new ArrayList<>(items.size());
        List<String> routeIdList = new ArrayList<>(items.size());
        for (Object item : items) {
            NavigationRoute route = (NavigationRoute) item;
            navDataList.add(route.getNavData());
            if (route.getNavData().getOnAction() == null) {
                routeIdList.add(route.getNavData().getId());
            }
        }
        primaryItems = navDataList;
        secondaryItems = routeIdList;
    }

    private ClientNavigationShell() {
    }

    public static final List getSecondaryItems() {
        return secondaryItems;
    }

    public static final int resolveCount(int fullHeight) {
        return fullHeight / 21;
    }

    public static final Unit resolveTarget() {
        try {
            Util.getPlatform().openUri(new URI("https://docs.nebulaclient.net/"));
        } catch (URISyntaxException | RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to open Nebula documentation URI", ex);
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget(NavigationRouteBuilder builder) {
        for (Object item : items) {
            NavigationRoute route = (NavigationRoute) item;
            builder.registerRoute(
                    route.getNavData().getId(),
                    ComposableLambdaKt.composableLambdaInstance(
                            1146369551,
                            true,
                            (Function2) (composer, changed) -> renderContent(
                                    route,
                                    (Composer) composer,
                                    ((Number) changed).intValue()
                            )
                    )
            );
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(NavigationRoute route, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            route.getScreen().invoke(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final void renderSection(
            MutableTransitionState transitionState,
            NavController navController,
            ModuleNavigationState moduleNavState,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(-1791642990);
        int dirty = changed;
        if ((defaultFlags & 1) != 0) {
            dirty = changed | 6;
        } else if ((changed & 6) == 0) {
            dirty = changed | ClientNavigationShellBody.dirtyObjectBit(composer, transitionState, changed, 8, 4, 2);
        }
        if ((defaultFlags & 2) != 0) {
            dirty |= 48;
        } else if ((changed & 48) == 0) {
            dirty |= ClientNavigationShellBody.dirtyObjectBit(composer, navController, changed, 64, 32, 16);
        }
        if ((defaultFlags & 4) != 0) {
            dirty |= 384;
        } else if ((changed & 384) == 0) {
            dirty |= ClientNavigationShellBody.dirtyObjectBit(composer, moduleNavState, changed, 512, 256, 128);
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            if ((defaultFlags & 1) != 0) {
                transitionState = null;
            }
            if ((defaultFlags & 2) != 0) {
                navController = null;
            }
            if ((defaultFlags & 4) != 0) {
                moduleNavState = null;
            }
            MutableTransitionState capturedTransition = transitionState;
            NavController capturedNav = navController;
            ModuleNavigationState capturedModuleNav = moduleNavState;
            NebulaTheme.provideTheme(
                    null,
                    null,
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                            -75436658,
                            true,
                            (Function2) (innerComposer, innerChanged) -> renderContentAlt(
                                    capturedTransition,
                                    capturedNav,
                                    capturedModuleNav,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    3072,
                    7
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            MutableTransitionState finalTransition = transitionState;
            NavController finalNav = navController;
            ModuleNavigationState finalModuleNav = moduleNavState;
            scope.updateScope(
                    (Function2) (c, n) -> renderContent(
                            finalTransition,
                            finalNav,
                            finalModuleNav,
                            changed,
                            defaultFlags,
                            (Composer) c,
                            ((Number) n).intValue()
                    )
            );
        }
    }

    public static final Unit renderContent(
            MutableTransitionState transitionState,
            NavController navController,
            ModuleNavigationState moduleNavState,
            int idx,
            int defaultFlags,
            Composer composer,
            int changed
    ) {
        renderSection(
                transitionState,
                navController,
                moduleNavState,
                composer,
                RecomposeScopeImplKt.updateChangedFlags(idx | 1),
                defaultFlags
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
            MutableTransitionState transitionState,
            NavController navController,
            ModuleNavigationState moduleNavState,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            FocusManager focusManager = (FocusManager) composer.consume(CompositionLocalsKt.getLocalFocusManager());
            MutableState uiState = ClientGuiScreen.INSTANCE.getUiState();
            Integer closeTick = ((Number) uiState.getValue()).intValue();
            boolean focusChanged = composer.changedInstance(focusManager);
            Object clearFocusTask = ComposeStateUtils.remember(
                    composer,
                    focusChanged,
                    () -> new AsyncTask(focusManager, null)
            );
            EffectsKt.LaunchedEffect(closeTick, (Function2) clearFocusTask, composer, 0);
            State screenTransition = ClientGuiScreen.INSTANCE.getTransitionState();
            MutableTransitionState effectiveTransition = transitionState != null
                    ? transitionState
                    : (MutableTransitionState) screenTransition.getValue();
            EnterTransition fadeIn = ComposeInteraction.fadeIn(
                    ComposeInteraction.tween(250, 0, EasingFunctionsKt.getEaseOut(), 2),
                    0.0F,
                    2
            );
            Object slideOffsetFn = composer.rememberedValue();
            if (slideOffsetFn == Composer.Companion.getEmpty()) {
                Function1 cb = height -> resolveCount(KotlinReflectBridge.unboxInt(height));
                composer.updateRememberedValue(cb);
                slideOffsetFn = cb;
            }
            EnterTransition enter = fadeIn.plus(
                    ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default(
                            null,
                            (Function1) slideOffsetFn,
                            1,
                            null
                    )
            );
            AnimatedVisibilityKt.AnimatedVisibility(
                    effectiveTransition,
                    null,
                    enter,
                    ExitTransition.Companion.getNone(),
                    null,
                    (Function3) ComposableLambdaKt.rememberComposableLambda(
                            -651284042,
                            true,
                            (Function3) (scope, innerComposer, innerChanged) -> ClientNavigationShellBody.composeShellBody(
                                    navController,
                                    moduleNavState,
                                    (AnimatedVisibilityScope) scope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    196608 | MutableTransitionState.$stable,
                    18
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final FocusManager focusManager;

        public AsyncTask(FocusManager focusManager, Continuation continuation) {
            super(2, continuation);
            this.focusManager = focusManager;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            ComposeUiReflectBridge.FocusManager_clearFocus$default(this.focusManager, false, 1, null);
            return Unit.INSTANCE;
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return this.invokeSuspendBody((CoroutineScope) scope, (Continuation) continuation);
        }

        @Override
        public final Continuation create(Object value, Continuation continuation) {
            return new AsyncTask(this.focusManager, continuation);
        }
    }

    public static final class ComposableSlots {
        public static final ComposableSlots INSTANCE = new ComposableSlots();
        public static Function2 keybindsTabSlot = ComposableLambdaKt.composableLambdaInstance(
                1294008879,
                false,
                (Function2) (composer, changed) -> renderDashboardTab((Composer) composer, ((Number) changed).intValue())
        );
        public static Function2 emptyPlaceholderSlot = ComposableLambdaKt.composableLambdaInstance(
                323717872,
                false,
                (Function2) (composer, changed) -> renderSettingsTab((Composer) composer, ((Number) changed).intValue())
        );
        public static Function2 settingsTabSlot = ComposableLambdaKt.composableLambdaInstance(
                -646573135,
                false,
                (Function2) (composer, changed) -> renderMilestonesTab((Composer) composer, ((Number) changed).intValue())
        );
        public static Function2 dashboardTabSlot = ComposableLambdaKt.composableLambdaInstance(
                -1616864142,
                false,
                (Function2) (composer, changed) -> renderOutsideGuiTab((Composer) composer, ((Number) changed).intValue())
        );
        public static Function2 milestonesTabSlot = ComposableLambdaKt.composableLambdaInstance(
                1707812147,
                false,
                (Function2) (composer, changed) -> renderPlaceholdersTab((Composer) composer, ((Number) changed).intValue())
        );
        public static Function2 clientSettingsTabSlot = ComposableLambdaKt.composableLambdaInstance(
                737521140,
                false,
                (Function2) (composer, changed) -> renderEmptySlot((Composer) composer, ((Number) changed).intValue())
        );
        public static Function2 placeholdersTabSlot = ComposableLambdaKt.composableLambdaInstance(
                -232769867,
                false,
                (Function2) (composer, changed) -> renderClientSettingsTab((Composer) composer, ((Number) changed).intValue())
        );
        public static Function2 outsideGuiTabSlot = ComposableLambdaKt.composableLambdaInstance(
                -1203060874,
                false,
                (Function2) (composer, changed) -> renderKeybindsTab((Composer) composer, ((Number) changed).intValue())
        );
        public static Function3 windowContentSlot = ComposableLambdaKt.composableLambdaInstance(
                -488656824,
                false,
                (Function3) (scope, composer, changed) -> renderWindowRoot(
                        (SingleWindowApplicationScope) scope,
                        (Composer) composer,
                        ((Number) changed).intValue()
                )
        );

        public final Function2 getSettingsTabSlot() {
            return settingsTabSlot;
        }

        public final Function2 getEmptyPlaceholderSlot() {
            return emptyPlaceholderSlot;
        }

        public final Function2 getOutsideGuiTabSlot() {
            return outsideGuiTabSlot;
        }

        public final Function2 getPlaceholdersTabSlot() {
            return placeholdersTabSlot;
        }

        public final Function2 getDashboardTabSlot() {
            return dashboardTabSlot;
        }

        public final Function2 getMilestonesTabSlot() {
            return milestonesTabSlot;
        }

        public final Function2 getKeybindsTabSlot() {
            return keybindsTabSlot;
        }

        public final Function2 getClientSettingsTabSlot() {
            return clientSettingsTabSlot;
        }

        public static final Unit renderKeybindsTab(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                KeybindsManagerScreen.renderSection(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static final Unit renderEmptySlot(Composer composer, int changed) {
            if (!composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static final Unit renderSettingsTab(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                ModuleSettingsView.renderSection(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static final Unit renderDashboardTab(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                DashboardCalendarPanel.renderContent(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static final Unit renderMilestonesTab(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                RoutesBrowserScreen.renderSection(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static final Unit renderWindowRoot(SingleWindowApplicationScope scope, Composer composer, int changed) {
            if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
                ClientNavigationShell.renderSection(null, null, null, composer, 0, 7);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static final Unit renderClientSettingsTab(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                ClientSettingsScreen.renderSection(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static final Unit renderPlaceholdersTab(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                WebhookEditorPanel.renderContent(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static final Unit renderOutsideGuiTab(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                CommandBindsEditorUi.renderSection(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }

    public static final class NavigationRoute {
        public final NavigationItemData navData;
        public final Function2 screen;

        public NavigationRoute(NavigationItemData navData, Function2 screen) {
            this.navData = navData;
            this.screen = screen;
        }

        public final NavigationItemData getNavData() {
            return this.navData;
        }

        public final Function2 getScreen() {
            return this.screen;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof NavigationRoute that)) {
                return false;
            }
            return Objects.equals(this.navData, that.navData) && Objects.equals(this.screen, that.screen);
        }

        @Override
        public String toString() {
            return "Route(navData=" + this.navData + ", screen=" + this.screen + ")";
        }

        @Override
        public int hashCode() {
            return this.navData.hashCode() * 31 + this.screen.hashCode();
        }
    }
}
