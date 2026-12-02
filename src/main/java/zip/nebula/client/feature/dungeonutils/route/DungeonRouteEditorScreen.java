package zip.nebula.client.feature.dungeonutils.route;

import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxWithConstraintsKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.dungeonutils.route.ui.RouteEditorScreenPanels;
import zip.nebula.client.ui.compose.bridge.ComposeSceneManager;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class DungeonRouteEditorScreen extends ComposeScreen {
    public final DungeonNodeValidator dungeonNodeValidator;
    public boolean enabled;

    public DungeonRouteEditorScreen(DungeonNodeValidator dungeonNodeValidator) {
        super("dungeon-route-editor", false);
        this.dungeonNodeValidator = dungeonNodeValidator;
    }

    public final DungeonNodeValidator getDungeonNodeValidator() {
        return this.dungeonNodeValidator;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        if (!this.enabled
            && this.dungeonNodeValidator.isSecondaryEnabled()
            && !this.dungeonNodeValidator.isEnabled()
            && !this.dungeonNodeValidator.isValidatorReadySecondary()) {
            String fallbackUi = this.dungeonNodeValidator.getFallbackUi();
            if (fallbackUi == null) {
                fallbackUi = "Unable to save node changes.";
            }
            NebulaChatLogger.processTextSecondary("Dungeon Routes", fallbackUi);
        }
        super.removed();
        NebulaRuntime.processCompletionCallbackPrimary(() -> ComposeSceneManager.closeScene(this.getComposeScene()));
    }

    @Override
    public void onClose() {
        if (!this.dungeonNodeValidator.isSecondaryEnabled()
            || this.dungeonNodeValidator.isEnabled()
            || this.dungeonNodeValidator.isValidatorReadySecondary()) {
            super.onClose();
        }
    }

    @Override
    public void tick() {
        if (!this.dungeonNodeValidator.isSecondaryEnabled()) {
            this.onClose();
        }
    }

    public static final void updateDungeonRoute(DungeonRouteEditorScreen screen) {
        if (DungeonRouteEditorManager.INSTANCE.canHandleDungeonNode(screen.dungeonNodeValidator)) {
            screen.enabled = true;
            NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, null);
        }
    }

    public static final void updateDungeonRouteSecondary(DungeonRouteEditorScreen screen) {
        screen.enabled = true;
        DungeonRouteEditorManager.INSTANCE.setDungeonNode(screen.dungeonNodeValidator);
        NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, null);
    }

    @Override
    public void renderContent(Composer composer, int changedFlags) {
        composer = composer.startRestartGroup(1718260099);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= composer.changedInstance(this) ? 4 : 2;
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            NebulaTheme.provideTheme(
                null,
                null,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -904975097,
                    true,
                    (Function2) (innerComposer, flags) -> renderRootBox(
                        this, (Composer) innerComposer, ((Number) flags).intValue()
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
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> recomposeRoot(
                    this, changedFlags, (Composer) recomposeComposer, ((Number) flags).intValue()
                )
            );
        }
    }

    private static Unit recomposeRoot(DungeonRouteEditorScreen screen, int changedFlags, Composer composer, int flags) {
        screen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1));
        return Unit.INSTANCE;
    }

    private static Unit renderRootBox(DungeonRouteEditorScreen screen, Composer composer, int changedFlags) {
        if (composer.shouldExecute((changedFlags & 3) != 2, changedFlags & 1)) {
            BoxWithConstraintsKt.BoxWithConstraints(
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                Alignment.Companion.getCenter(),
                false,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    1223193565,
                    true,
                    (Function3) (constraintsScope, innerComposer, flags) -> renderWindowCard(
                        screen,
                        (BoxWithConstraintsScope) constraintsScope,
                        (Composer) innerComposer,
                        ((Number) flags).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                3126,
                4
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static Unit renderWindowCard(
        DungeonRouteEditorScreen screen,
        BoxWithConstraintsScope constraintsScope,
        Composer composer,
        int changedFlags
    ) {
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= composer.changed(constraintsScope) ? 4 : 2;
        }
        if (!composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            composer.skipToGroupEnd();
            return Unit.INSTANCE;
        }
        float maxW = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(constraintsScope);
        float maxH = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxHeight_D9Ej5fM(constraintsScope);
        float cardWidth = ComposeUnits.dpUnbox(
            (Dp) ComparisonsKt.minOf(ComposeUnits.dpBox(ComposeUnits.dp(600.0F)), ComposeUnits.dpBox(ComposeUnits.dp(maxW - ComposeUnits.dp(16.0F))))
        );
        float cardHeight = ComposeUnits.dpUnbox(
            (Dp) ComparisonsKt.minOf(ComposeUnits.dpBox(ComposeUnits.dp(540.0F)), ComposeUnits.dpBox(ComposeUnits.dp(maxH - ComposeUnits.dp(16.0F))))
        );
        Modifier cardMod = ComposeGraphics.border(
            ComposeGraphics.backgroundDefault(
                ClipKt.clip(
                    ComposeLayout.height(ComposeLayout.width(Modifier.Companion, cardWidth), cardHeight),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(10.0F))
                ),
                ThemeColors.INSTANCE.surface(composer, 6),
                null,
                2
            ),
            ComposeUnits.dp(1.0F),
            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.outline(composer, 6), 0.65F),
            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(10.0F))
        );
        MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
            Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, cardMod);
        ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
        screen.renderHeaderPanel(composer, 0);

        Modifier bodyMod = ClipKt.clipToBounds(
            ComposeLayout.paddingAll(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), ComposeUnits.dp(8.0F))
        );
        MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
        ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, bodyMod);

        Pair<?, ?> pageState = TuplesKt.to(
            screen.dungeonNodeValidator.getEnabled(),
            screen.dungeonNodeValidator.getEnabledSecondary()
        );
        Object rememberedTransition = composer.rememberedValue();
        if (rememberedTransition == Composer.Companion.getEmpty()) {
            Function1 transitionSpec = scope -> buildPageContentTransform((AnimatedContentTransitionScope) scope);
            composer.updateRememberedValue(transitionSpec);
            rememberedTransition = transitionSpec;
        }
        AnimatedContentKt.AnimatedContent(
            pageState,
            null,
            (Function1) rememberedTransition,
            null,
            "Node editor page",
            null,
            (Function4) ComposableLambdaKt.rememberComposableLambda(
                -2053303476,
                true,
                (Function4) (animScope, pair, innerComposer, flags) -> RouteEditorScreenPanels.renderAnimatedPage(
                    screen, (AnimatedContentScope) animScope, (Pair) pair, (Composer) innerComposer, ((Number) flags).intValue()
                ),
                composer,
                54
            ),
            composer,
            1597824 | DungeonNodeDraft.COMPOSE_STABILITY,
            42
        );
        composer.endNode();

        String errorBanner = screen.dungeonNodeValidator.getFallbackUi();
        if (errorBanner == null) {
            composer.startReplaceGroup(-1946561602);
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(-1946561601);
            Modifier errorMod = ComposeLayout.paddingAll(
                ComposeGraphics.border(
                    ComposeGraphics.background(
                        ComposeLayout.fillMaxWidth(
                            ComposeLayout.paddingHV(Modifier.Companion, ComposeUnits.dp(8.0F), ComposeUnits.dp(4.0F)), 0.0F, 1
                        ),
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer, 6), 0.08F),
                        ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                    ),
                    ComposeUnits.dp(1.0F),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer, 6), 0.4F),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                ),
                ComposeUnits.dp(8.0F)
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                errorBanner,
                errorMod,
                ThemeColors.INSTANCE.error(composer, 6),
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
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer,
                0,
                0,
                131064
            );
            composer.endReplaceGroup();
        }
        screen.renderFooterPanel(composer, 0);
        composer.endNode();
        return Unit.INSTANCE;
    }

    private static ContentTransform buildPageContentTransform(AnimatedContentTransitionScope transitionScope) {
        int dir = ((Pair<?, ?>) transitionScope.getTargetState()).getFirst() != null ? 1 : -1;
        return AnimatedContentKt.togetherWith(
            EnterExitTransitionKt.slideInHorizontally(
                ComposeInteraction.tween(220, 0, null, 6),
                width -> dir * KotlinReflectBridge.unboxInt(width)
            ).plus(ComposeInteraction.fadeIn(ComposeInteraction.tween(180, 0, null, 6), 0.0F, 2)),
            EnterExitTransitionKt.slideOutHorizontally(
                ComposeInteraction.tween(220, 0, null, 6),
                width -> -dir * KotlinReflectBridge.unboxInt(width)
            ).plus(ComposeInteraction.fadeOut(ComposeInteraction.tween(180, 0, null, 6), 0.0F, 2))
        );
    }

    private void renderHeaderPanel(Composer composer, int changedFlags) {
        composer = composer.startRestartGroup(1850869292);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= composer.changedInstance(this) ? 4 : 2;
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            DungeonNodeType activeType = this.dungeonNodeValidator.getEnabled();
            Color customColor = activeType != null
                ? ComposeGraphics.colorBox(RouteEditorNodeRow.resolveTimestampSecondaryAlt(activeType))
                : null;
            long headerColor;
            if (customColor == null) {
                composer.startReplaceGroup(568931449);
                headerColor = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(568930271);
                composer.endReplaceGroup();
                headerColor = ComposeGraphics.colorUnbox(customColor);
            }
            Modifier headerRowMod = ComposeLayout.paddingAll(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeGraphics.colorWithAlpha(headerColor, 0.07F),
                    null,
                    2
                ),
                ComposeUnits.dp(10.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getCenterVertically(),
                composer,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, headerRowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            if (this.dungeonNodeValidator.getEnabled() == null) {
                composer.startReplaceGroup(-1326199058);
                RouteEditorNodeRow.renderPanelSecondary("grid-edit", headerColor, composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1326201896);
                boolean invalid = composer.changedInstance(this);
                Object rememberedBack = composer.rememberedValue();
                if (invalid || rememberedBack == Composer.Companion.getEmpty()) {
                    Function0 onBack = () -> {
                        this.dungeonNodeValidator.isEnabledAlt();
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(onBack);
                    rememberedBack = onBack;
                }
                RouteEditorNodeRow.renderPanelSecondary("Back", "chevron-left", 0L, true, (Function0) rememberedBack, composer, 3126, 4);
                composer.endReplaceGroup();
            }

            Modifier titleColMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy titleColPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(3.0F)), Alignment.Companion.getStart(), composer, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, titleColPolicy, titleColMod);
            String headerTitle = resolveHeaderTitle();
            int ellipsis = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                headerTitle,
                null,
                ThemeColors.INSTANCE.onBackground(composer, 6),
                null,
                TextUnitKt.getSp(18),
                null,
                null,
                null,
                0L,
                null,
                null,
                0L,
                ellipsis,
                false,
                1,
                0,
                null,
                NebulaTypography.INSTANCE.getTITLE_STYLE(),
                composer,
                24576,
                24960,
                110570
            );
            String subtitle = this.dungeonNodeValidator.getEntry().getName()
                + " \u00b7 "
                + DungeonNodeDraft.COMPANION.resolveVarGet(this.dungeonNodeValidator.getBlockPos());
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                subtitle,
                null,
                ThemeColors.INSTANCE.onSurface(composer, 6),
                null,
                TextUnitKt.getSp(11),
                null,
                null,
                null,
                0L,
                null,
                null,
                0L,
                ellipsis,
                false,
                1,
                0,
                null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer,
                24576,
                24960,
                110570
            );
            composer.endNode();

            if (!this.dungeonNodeValidator.isEnabled()) {
                composer.startReplaceGroup(1838304754);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1326175958);
                long secondaryColor = ThemeColors.INSTANCE.secondary(composer, 6);
                boolean invalid = composer.changedInstance(this);
                Object rememberedHide = composer.rememberedValue();
                if (invalid || rememberedHide == Composer.Companion.getEmpty()) {
                    Function0 onHide = () -> {
                        updateDungeonRouteSecondary(this);
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(onHide);
                    rememberedHide = onHide;
                }
                RouteEditorNodeRow.renderPanelSecondary("Hide", "chevron-down", secondaryColor, false, (Function0) rememberedHide, composer, 54, 8);
                composer.endReplaceGroup();
            }

            boolean invalidClose = composer.changedInstance(this);
            Object rememberedClose = composer.rememberedValue();
            if (invalidClose || rememberedClose == Composer.Companion.getEmpty()) {
                Function0 onCloseBtn = () -> {
                    this.onClose();
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(onCloseBtn);
                rememberedClose = onCloseBtn;
            }
            RouteEditorNodeRow.renderPanelSecondary("Close", "x", 0L, true, (Function0) rememberedClose, composer, 3126, 4);
            composer.endNode();
            RouteEditorNodeRow.renderPanel(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> recomposeHeaderPanel(
                    this, changedFlags, (Composer) recomposeComposer, ((Number) flags).intValue()
                )
            );
        }
    }

    private String resolveHeaderTitle() {
        DungeonNodeType selected = this.dungeonNodeValidator.getEnabled();
        if (selected != null && selected.getLabel() != null) {
            return selected.getLabel();
        }
        return this.dungeonNodeValidator.isEnabled() ? "Place a Node" : "Nodes at This Block";
    }

    private static Unit recomposeHeaderPanel(DungeonRouteEditorScreen screen, int changedFlags, Composer composer, int flags) {
        screen.renderHeaderPanel(composer, RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1));
        return Unit.INSTANCE;
    }

    private void renderFooterPanel(Composer composer, int changedFlags) {
        composer = composer.startRestartGroup(-1185845410);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= composer.changedInstance(this) ? 4 : 2;
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            boolean canPlace = this.dungeonNodeValidator.isEnabled() && this.dungeonNodeValidator.getEnabled() != null;
            boolean canClearBlock = !this.dungeonNodeValidator.isEnabled() && this.dungeonNodeValidator.getEnabled() == null;
            if (!canPlace && !canClearBlock) {
                ScopeUpdateScope earlyScope = composer.endRestartGroup();
                if (earlyScope != null) {
                    earlyScope.updateScope(
                        (recomposeComposer, flags) -> recomposeFooterPanel(
                            this, changedFlags, (Composer) recomposeComposer, ((Number) flags).intValue()
                        )
                    );
                }
                return;
            }
            RouteEditorNodeRow.renderPanel(composer, 0);
            Modifier footerMod = ComposeLayout.paddingAll(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(8.0F)
            );
            MeasurePolicy footerPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getEnd(), Alignment.Companion.getCenterVertically(), composer, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, footerPolicy, footerMod);
            if (canPlace) {
                composer.startReplaceGroup(968730472);
                long primaryColor = ThemeColors.INSTANCE.primary(composer, 6);
                boolean invalid = composer.changedInstance(this);
                Object rememberedPlace = composer.rememberedValue();
                if (invalid || rememberedPlace == Composer.Companion.getEmpty()) {
                    Function0 onPlace = () -> {
                        if (this.dungeonNodeValidator.isValidatorReady()) {
                            DungeonNodeType type = this.dungeonNodeValidator.getEnabled();
                            NebulaChatLogger.processTextAlternate(
                                "Dungeon Routes", "Placed " + (type != null ? type.getLabel() : null) + " node"
                            );
                            this.onClose();
                        }
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(onPlace);
                    rememberedPlace = onPlace;
                }
                RouteEditorNodeRow.renderPanelSecondary("Place Node", "plus", primaryColor, false, (Function0) rememberedPlace, composer, 54, 8);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(968738914);
                long errorColor = ThemeColors.INSTANCE.error(composer, 6);
                boolean invalid = composer.changedInstance(this);
                Object rememberedClear = composer.rememberedValue();
                if (invalid || rememberedClear == Composer.Companion.getEmpty()) {
                    Function0 onClear = () -> {
                        if (this.dungeonNodeValidator.isValidatorReadyAlt()) {
                            this.onClose();
                        }
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(onClear);
                    rememberedClear = onClear;
                }
                RouteEditorNodeRow.renderPanelSecondary("Clear Block", "trash-2", errorColor, false, (Function0) rememberedClear, composer, 54, 8);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> recomposeFooterPanel(
                    this, changedFlags, (Composer) recomposeComposer, ((Number) flags).intValue()
                )
            );
        }
    }

    private static Unit recomposeFooterPanel(DungeonRouteEditorScreen screen, int changedFlags, Composer composer, int flags) {
        screen.renderFooterPanel(composer, RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1));
        return Unit.INSTANCE;
    }
}
