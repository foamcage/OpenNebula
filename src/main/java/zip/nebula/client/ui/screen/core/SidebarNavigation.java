package zip.nebula.client.ui.screen.core;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.ComposeOverlayWidget;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudGuiComposableSlots;
import zip.nebula.client.ui.hud.core.HudOverlayInputHandler;
import zip.nebula.client.ui.hud.core.HudOverlayRenderer;
import zip.nebula.client.ui.hud.layout.HudEditorState;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.ClientGuiScreen;
import zip.nebula.client.ui.screen.mainmenu.SidebarNavigationItemsUi;
import zip.nebula.client.ui.screen.settings.NebulaMenuBackground;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class SidebarNavigation {
    private SidebarNavigation() {
    }

    private static int dirtyObjectBit(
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

    public static final Unit noopSubcategoryCallback(String category) {
        return Unit.INSTANCE;
    }

    public static final Unit noopCategoryCallback(String routeId) {
        return Unit.INSTANCE;
    }

    public static final Unit dispatchCategorySelect(Function1 callback, String category) {
        callback.invoke(category);
        return Unit.INSTANCE;
    }

    public static final Unit openHudEditor() {
        MinecraftAccessor.getInstance().gui.setScreen(HudEditorScreen.INSTANCE);
        return Unit.INSTANCE;
    }

    public static final Unit handleNavItemClick(
            NavigationItemData item,
            boolean isSelected,
            Function1 onReselect,
            NavController navController
    ) {
        if (item.getOnAction() != null) {
            item.getOnAction().invoke();
        } else if (isSelected) {
            onReselect.invoke(item.getId());
        } else {
            navController.navigate(item.getId());
        }
        return Unit.INSTANCE;
    }

    public static final void renderSidebar(
            NavController navController,
            List navItems,
            String selectedRouteId,
            List subcategories,
            String selectedSubcategory,
            Function1 onSubcategorySelect,
            Function1 onRouteReselect,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(917077737);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyObjectBit(composer, navController, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= dirtyObjectBit(composer, navItems, changed, 64, 32, 16);
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(selectedRouteId) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            dirty |= 3072;
        } else if ((changed & 3072) == 0) {
            dirty |= dirtyObjectBit(composer, subcategories, changed, 4096, 2048, 1024);
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((changed & 24576) == 0) {
            dirty |= composer.changed(selectedSubcategory) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            dirty |= 196608;
        } else if ((changed & 196608) == 0) {
            dirty |= composer.changedInstance(onSubcategorySelect) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            dirty |= 1572864;
        } else if ((changed & 1572864) == 0) {
            dirty |= composer.changedInstance(onRouteReselect) ? 1048576 : 524288;
        }
        if (composer.shouldExecute((dirty & 599187) != 599186, dirty & 1)) {
            if ((defaultFlags & 8) != 0) {
                subcategories = CollectionsKt.emptyList();
            }
            if ((defaultFlags & 16) != 0) {
                selectedSubcategory = "All";
            }
            if ((defaultFlags & 32) != 0) {
                onSubcategorySelect = (Function1) ComposeStateUtils.remember(
                        composer,
                        () -> (Function1) (str -> noopSubcategoryCallback((String) str))
                );
            }
            if ((defaultFlags & 64) != 0) {
                onRouteReselect = (Function1) ComposeStateUtils.remember(
                        composer,
                        () -> (Function1) (str -> noopCategoryCallback((String) str))
                );
            }
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer, 0, 1);
            Modifier sidebarMod = ComposeLayout.paddingAll(
                    ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(212.0F)), 0.0F, 1),
                    ComposeUnits.dp(16.0F)
            );
            MeasurePolicy rootColPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(),
                    Alignment.Companion.getStart(),
                    composer,
                    54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rootColPolicy, sidebarMod);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            renderBrandHeader(composer);
            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(8.0F)), composer, 6);
            renderCategoriesColumn(
                    columnScope,
                    scrollState,
                    navController,
                    navItems,
                    selectedRouteId,
                    subcategories,
                    selectedSubcategory,
                    onSubcategorySelect,
                    onRouteReselect,
                    dirty,
                    composer
            );
            renderFooterSection(composer);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            List finalSubcategories = subcategories;
            String finalSelectedSubcategory = selectedSubcategory;
            Function1 finalSubSelect = onSubcategorySelect;
            Function1 finalReselect = onRouteReselect;
            scope.updateScope(
                    (Function2) (c, n) -> recomposeSidebar(
                            navController,
                            navItems,
                            selectedRouteId,
                            finalSubcategories,
                            finalSelectedSubcategory,
                            finalSubSelect,
                            finalReselect,
                            changed,
                            defaultFlags,
                            (Composer) c,
                            ((Number) n).intValue()
                    )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderBrandHeader(Composer composer) {
        Modifier headerMod = ComposeLayout.paddingLTRB(
                ComposeLayout.paddingLTRB(
                        ComposeLayout.height(
                                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                ComposeUnits.dp(64.0F)
                        ),
                        ComposeUnits.dp(20.0F),
                        0.0F,
                        0.0F,
                        0.0F,
                        14
                ),
                0.0F,
                0.0F,
                0.0F,
                ComposeUnits.dp(12.0F),
                7
        );
        MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(),
                Alignment.Companion.getCenterVertically(),
                composer,
                54
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, headerMod);
        ImageKt.Image(
                ComposeImageResources.rememberImagePainter("icons/branding/nebula26.png", 0, composer, 6, 2),
                "Logo",
                ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(24.0F)),
                null,
                null,
                0.0F,
                null,
                composer,
                432 | Painter.$stable,
                120
        );
        SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(14.0F)), composer, 6);
        TextStyle brandStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getTITLE_STYLE(),
                0L,
                TextUnitKt.getSp(22),
                FontWeight.Companion.getSemiBold(),
                null,
                null,
                null,
                null,
                TextUnitKt.getSp(-0.5),
                null,
                null,
                null,
                0L,
                null,
                null,
                null,
                0,
                0,
                0L,
                null,
                null,
                null,
                0,
                0,
                null,
                16777081,
                null
        );
        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Nebula",
                null,
                ThemeColors.INSTANCE.onBackground(composer, 6),
                null,
                0L,
                null,
                null,
                null,
                0L,
                null,
                null,
                0L,
                0,
                false,
                0,
                0,
                null,
                brandStyle,
                composer,
                6,
                0,
                131066
        );
        composer.endNode();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderCategoriesColumn(
            ColumnScope parentScope,
            ScrollState scrollState,
            NavController navController,
            List<?> navItems,
            String selectedRouteId,
            List<?> subcategories,
            String selectedSubcategory,
            Function1 onSubcategorySelect,
            Function1 onRouteReselect,
            int dirty,
            Composer composer
    ) {
        Modifier scrollMod = ComposeLayout.verticalScroll(
                ComposeLayout.columnWeight(parentScope, Modifier.Companion, 1.0F, false, 2),
                scrollState,
                false,
                null,
                false,
                14
        );
        MeasurePolicy listPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(16.0F)),
                Alignment.Companion.getStart(),
                composer,
                54
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, listPolicy, scrollMod);
        Map<String, List<NavigationItemData>> grouped = groupItemsByCategory(navItems);
        composer.startReplaceGroup(-145168479);
        for (Entry<String, List<NavigationItemData>> entry : grouped.entrySet()) {
            Modifier groupMod = ComposeUiReflectBridge.AnimationModifierKt_animateContentSize$default(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUiReflectBridge.AnimationSpecKt_spring$default(1.0F, 1500.0F, null, 4, null),
                    null,
                    2,
                    null
            );
            MeasurePolicy groupPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)),
                    Alignment.Companion.getStart(),
                    composer,
                    6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, groupPolicy, groupMod);
            ColumnScope groupScope = ColumnScopeInstance.INSTANCE;
            NebulaUiPrimitives.renderSection(
                    entry.getKey(),
                    ComposeLayout.paddingHV(Modifier.Companion, ComposeUnits.dp(4.0F), ComposeUnits.dp(4.0F)),
                    composer,
                    48,
                    0
            );
            composer.startReplaceGroup(-22173915);
            for (NavigationItemData item : entry.getValue()) {
                boolean isSelected = Objects.equals(selectedRouteId, item.getId());
                boolean clickInvalid = composer.changedInstance(item)
                        | composer.changed(isSelected)
                        | (dirty & 3670016) == 1048576
                        | ((dirty & 14) == 4 || (dirty & 8) != 0 && composer.changedInstance(navController));
                Object onClick = composer.rememberedValue();
                if (clickInvalid || onClick == Composer.Companion.getEmpty()) {
                    Function1 capturedReselect = onRouteReselect;
                    Function0 action = () -> handleNavItemClick(item, isSelected, capturedReselect, navController);
                    composer.updateRememberedValue(action);
                    onClick = action;
                }
                SidebarNavigationItemsUi.renderNavItem(item.getIcon(), item.getTitle(), isSelected, (Function0) onClick, composer, 0);
                boolean showSubs = isSelected && Objects.equals(item.getId(), "modules") && !subcategories.isEmpty();
                AnimatedVisibilityKt.AnimatedVisibility(
                        groupScope,
                        showSubs,
                        null,
                        ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(null, null, false, null, 15, null)
                                .plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
                        ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(null, null, false, null, 15, null)
                                .plus(ComposeInteraction.fadeOut(null, 0.0F, 3)),
                        null,
                        (Function3) ComposableLambdaKt.rememberComposableLambda(
                                -429777196,
                                true,
                                (Function3) (scope, innerComposer, innerChanged) -> renderSubcategoryList(
                                        subcategories,
                                        selectedSubcategory,
                                        onSubcategorySelect,
                                        (AnimatedVisibilityScope) scope,
                                        (Composer) innerComposer,
                                        ((Number) innerChanged).intValue()
                                ),
                                composer,
                                54
                        ),
                        composer,
                        1600518,
                        18
                );
            }
            composer.endReplaceGroup();
            composer.endNode();
        }
        composer.endReplaceGroup();
        composer.endNode();
    }

    private static Map<String, List<NavigationItemData>> groupItemsByCategory(List<?> items) {
        Map<String, List<NavigationItemData>> grouped = new LinkedHashMap<>();
        for (Object raw : items) {
            NavigationItemData item = (NavigationItemData) raw;
            grouped.computeIfAbsent(item.getCategory(), k -> new ArrayList<>()).add(item);
        }
        return grouped;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderFooterSection(Composer composer) {
        Modifier footerMod = ComposeLayout.paddingLTRB(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                0.0F,
                ComposeUnits.dp(16.0F),
                0.0F,
                0.0F,
                13
        );
        MeasurePolicy footerPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)),
                Alignment.Companion.getStart(),
                composer,
                6
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, footerPolicy, footerMod);
        NebulaUiPrimitives.renderSection(
                "Options",
                ComposeLayout.paddingHV(Modifier.Companion, ComposeUnits.dp(4.0F), ComposeUnits.dp(4.0F)),
                composer,
                54,
                0
        );
        Object onCustomize = composer.rememberedValue();
        if (onCustomize == Composer.Companion.getEmpty()) {
            Function0 action = SidebarNavigation::openHudEditor;
            composer.updateRememberedValue(action);
            onCustomize = action;
        }
        SidebarNavigationItemsUi.renderNavItem("grid-edit", "Customize", false, (Function0) onCustomize, composer, 3510);
        composer.endNode();
    }

    public static final Unit renderSubcategoryList(
            List subcategories,
            String selectedSubcategory,
            Function1 onSubcategorySelect,
            AnimatedVisibilityScope visibilityScope,
            Composer composer,
            int changed
    ) {
        return SidebarNavigationItemsUi.renderSubcategoryList(
                subcategories,
                selectedSubcategory,
                onSubcategorySelect,
                visibilityScope,
                composer,
                changed
        );
    }

    public static final void renderSubcategoryItem(
            String label,
            boolean selected,
            Function0 onClick,
            Composer composer,
            int changed
    ) {
        SidebarNavigationItemsUi.renderSubcategoryItem(label, selected, onClick, composer, changed);
    }

    public static final Unit recomposeSubcategoryItem(
            String label,
            boolean selected,
            Function0 onClick,
            int idx,
            Composer composer,
            int changed
    ) {
        SidebarNavigationItemsUi.renderSubcategoryItem(
                label,
                selected,
                onClick,
                composer,
                RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit recomposeNavItem(
            String iconName,
            String title,
            boolean selected,
            Function0 onClick,
            int idx,
            Composer composer,
            int changed
    ) {
        SidebarNavigationItemsUi.renderNavItem(
                iconName,
                title,
                selected,
                onClick,
                composer,
                RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit recomposeSidebar(
            NavController navController,
            List navItems,
            String selectedRouteId,
            List subcategories,
            String selectedSubcategory,
            Function1 onSubcategorySelect,
            Function1 onRouteReselect,
            int idx,
            int defaultFlags,
            Composer composer,
            int changed
    ) {
        renderSidebar(
                navController,
                navItems,
                selectedRouteId,
                subcategories,
                selectedSubcategory,
                onSubcategorySelect,
                onRouteReselect,
                composer,
                RecomposeScopeImplKt.updateChangedFlags(idx | 1),
                defaultFlags
        );
        return Unit.INSTANCE;
    }

    public static final class HudEditorScreen extends ComposeScreen {
        public static final HudEditorScreen INSTANCE = new HudEditorScreen();
        public static final ComposeOverlayWidget composeWidget = HudOverlayInputHandler.INSTANCE.createScopedBridge(
                (Function1) pos -> HudEditorState.INSTANCE.isOverInspectorPanel(KotlinReflectBridge.unboxLong(pos))
        );

        public HudEditorScreen() {
            super("hud-gui", false);
        }

        @Override
        public void renderBackground(GuiGraphicsExtractor graphics) {
            if (this.minecraft != null && this.minecraft.level == null) {
                NebulaMenuBackground.INSTANCE.processGuiGraphics(graphics, true);
                HudOverlayRenderer.renderHudOverlay(graphics);
            }
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        @Override
        public void renderContent(Composer composer, int changed) {
            composer = composer.startRestartGroup(-1623323901);
            if (composer.shouldExecute((changed & 1) != 0, changed & 1)) {
                NebulaTheme.provideTheme(
                        null,
                        null,
                        null,
                        HudGuiComposableSlots.INSTANCE.getEditorRootLambda(),
                        composer,
                        3072,
                        7
                );
            } else {
                composer.skipToGroupEnd();
            }
            ScopeUpdateScope scope = composer.endRestartGroup();
            if (scope != null) {
                scope.updateScope(
                        (Function2) (c, n) -> renderContent(this, changed, (Composer) c, ((Number) n).intValue())
                );
            }
        }

        @Override
        public void init() {
            this.addRenderableWidget(composeWidget);
        }

        @Override
        public void added() {
            HudEditorState.INSTANCE.resetEditorSession();
            HudLayoutRegistry.INSTANCE.applyEnabled(true);
            super.added();
        }

        @Override
        public void removed() {
            HudEditorState.INSTANCE.endTransform();
            HudLayoutRegistry.INSTANCE.applyEnabled(false);
            HudLayoutRegistry.INSTANCE.processTarget();
            composeWidget.closeComposeScene();
            super.removed();
        }

        @Override
        public boolean shouldCloseOnEsc() {
            return false;
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            if (HudEditorState.INSTANCE.isInspectorVisible()) {
                if (event.key() == 256) {
                    HudEditorState.INSTANCE.bumpLayoutRevision();
                    return true;
                }
                return super.keyPressed(event);
            }
            return handleEditorShortcut(event) || super.keyPressed(event);
        }

        private boolean handleEditorShortcut(KeyEvent event) {
            boolean shiftHeld = (event.modifiers() & 1) != 0;
            boolean ctrlHeld = (event.modifiers() & 2) != 0;
            float step = shiftHeld ? 10.0F : 1.0F;
            switch (event.key()) {
                case 72, 261 -> HudEditorState.INSTANCE.hideSelectedElement();
                case 82 -> HudEditorState.INSTANCE.resetSelectedPosition();
                case 90 -> {
                    if (!ctrlHeld) {
                        return false;
                    }
                    HudEditorState.INSTANCE.undoLastTransform();
                }
                case 256 -> {
                    if (HudEditorState.INSTANCE.getSelectedElement() != null) {
                        HudEditorState.INSTANCE.selectElement(null);
                    } else {
                        MinecraftAccessor.getInstance().gui.setScreen(ClientGuiScreen.INSTANCE);
                    }
                }
                case 258 -> HudEditorState.INSTANCE.cycleSelection(shiftHeld);
                case 262 -> HudEditorState.INSTANCE.nudgeSelectedElement(step, 0.0F);
                case 263 -> HudEditorState.INSTANCE.nudgeSelectedElement(-step, 0.0F);
                case 264 -> HudEditorState.INSTANCE.nudgeSelectedElement(0.0F, step);
                case 265 -> HudEditorState.INSTANCE.nudgeSelectedElement(0.0F, -step);
                default -> {
                    return false;
                }
            }
            return true;
        }

        public static final Unit renderContent(HudEditorScreen screen, int idx, Composer composer, int changed) {
            screen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
            return Unit.INSTANCE;
        }
    }
}
