package zip.nebula.client.ui.screen.routes;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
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
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.feature.routes.engine.ForagingRoute;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.core.RoutesBrowserScreen;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class RoutesCardItemUi {
    private RoutesCardItemUi() {
    }

    private static boolean isTrue(State state) {
        return Boolean.TRUE.equals(state.getValue());
    }

    private static long unboxColor(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderEmptyBrowserState(Function0 onReload, Function0 onCreate, Composer composer, int changed) {
        composer = composer.startRestartGroup(1933537889);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changedInstance(onReload) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(onCreate) ? 32 : 16;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            NebulaUiPrimitives.renderSectionAlt(
                    "milestone",
                    "No routes found",
                    "Create a new route or reload existing ones.",
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                            -1490020168,
                            true,
                            (Function3) (rowScope, innerComposer, innerChanged) -> RoutesBrowserScreen.renderContentPrimary(
                                    onCreate,
                                    onReload,
                                    (RowScope) rowScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    25014,
                    8
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> RoutesBrowserScreen.renderContentExtra(
                    onReload,
                    onCreate,
                    changed,
                    (Composer) c,
                    ((Number) n).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderWaypointsLoop(
            List waypoints,
            boolean isRunning,
            int activeNodeIndex,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            int idx = 0;
            for (Object item : waypoints) {
                int currentIdx = idx++;
                if (currentIdx < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                RouteWaypoint wp = (RouteWaypoint) item;
                if (currentIdx > 0) {
                    composer.startReplaceGroup(40170889);
                    NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1245344650);
                    composer.endReplaceGroup();
                }
                RoutesBrowserScreen.bridgeRenderWaypointItem(
                        currentIdx,
                        wp,
                        isRunning && currentIdx == activeNodeIndex,
                        composer,
                        RouteWaypoint.count << 3
                );
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderRouteCard(
            NamedSettingOption option,
            boolean isSelected,
            boolean isPreviewed,
            boolean isRunning,
            Function0 onClick,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(-1737208309);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | RoutesWaypointBadgesUi.dirtyObjectBit(composer, option, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(isSelected) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(isPreviewed) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changed(isRunning) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            dirty |= composer.changedInstance(onClick) ? 16384 : 8192;
        }
        if (composer.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            Object rememberedSource = composer.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            boolean hovered = isTrue(hoveredState);
            long accentColor = RoutesBrowserScreen.resolveRouteAccentColor(option);
            long borderTarget = resolveCardBorderTarget(isSelected, hovered, composer);
            State animatedBorder = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    borderTarget,
                    ComposeInteraction.tween(300, 0, null, 6),
                    null,
                    null,
                    composer,
                    48,
                    12
            );
            long overlayTarget = resolveCardOverlayTarget(isSelected, hovered, composer);
            State animatedOverlay = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    overlayTarget,
                    ComposeInteraction.tween(300, 0, null, 6),
                    null,
                    null,
                    composer,
                    48,
                    12
            );
            int totalWaypoints = countOptionWaypoints(option);
            Modifier cardSurfaceMod = ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                            ComposeGraphics.border(
                                    ComposeGraphics.backgroundDefault(
                                            ComposeGraphics.backgroundDefault(
                                                    ClipKt.clip(
                                                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                                            NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
                                                    ),
                                                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer, 6), 0.5F),
                                                    null,
                                                    2
                                            ),
                                            unboxColor(animatedOverlay),
                                            null,
                                            2
                                    ),
                                    ComposeUnits.dp(1.0F),
                                    unboxColor(animatedBorder),
                                    NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
                            ),
                            interactionSource,
                            null,
                            false,
                            null,
                            null,
                            onClick,
                            28
                    ),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
            );
            MeasurePolicy outerBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, outerBoxPolicy, cardSurfaceMod);
            renderRouteCardContent(option, accentColor, totalWaypoints, isPreviewed, isRunning, composer);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope(
                    (Function2) (c, n) -> RoutesBrowserScreen.renderContentAlt(
                            option,
                            isSelected,
                            isPreviewed,
                            isRunning,
                            onClick,
                            changed,
                            (Composer) c,
                            ((Number) n).intValue()
                    )
            );
        }
    }

    @Composable
    private static void renderRouteCardContent(
            NamedSettingOption option,
            long accentColor,
            int totalWaypoints,
            boolean isPreviewed,
            boolean isRunning,
            Composer composer
    ) {
        Modifier rowMod = IntrinsicKt.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), IntrinsicSize.Min);
        MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(),
                Alignment.Companion.getTop(),
                composer,
                0
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);
        RowScope rowScope = RowScopeInstance.INSTANCE;
        BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                        ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), 0.0F, 1),
                        accentColor,
                        null,
                        2
                ),
                composer,
                0
        );
        Modifier bodyColMod = ComposeLayout.paddingAll(
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                ComposeUnits.dp(16.0F)
        );
        MeasurePolicy bodyColPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                Alignment.Companion.getStart(),
                composer,
                6
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, bodyColPolicy, bodyColMod);
        MeasurePolicy titleRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getCenterVertically(),
                composer,
                54
        );
        ComposeLayoutHelpers.beginLayoutNode(
                composer,
                titleRowPolicy,
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
        );
        RowScope titleRowScope = RowScopeInstance.INSTANCE;
        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                KotlinStringUtils.substringAfterLast(option.getDisplayName(), "/"),
                ComposeLayout.rowWeight(titleRowScope, Modifier.Companion, 1.0F, false, 2),
                ThemeColors.INSTANCE.onBackground(composer, 6),
                null,
                TextUnitKt.getSp(14),
                null,
                null,
                null,
                0L,
                null,
                null,
                0L,
                ComposeGraphics.textOverflowEllipsis(),
                false,
                1,
                0,
                null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer,
                24576,
                24960,
                110568
        );
        if (option instanceof MultiRoute multiRoute) {
            composer.startReplaceGroup(1207235589);
            NebulaUiPrimitives.renderSection(
                    "Multi \u00b7 " + multiRoute.getRoutes().size(),
                    ColorKt.Color(4293673082L),
                    null,
                    composer,
                    48,
                    4
            );
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(1207341299);
            composer.endReplaceGroup();
        }
        NebulaUiPrimitives.renderSection(RoutesBrowserScreen.resolveRouteTypeLabel(option), accentColor, null, composer, 0, 4);
        composer.endNode();
        renderRouteCardStatsRow(option, totalWaypoints, composer);
        if (!isPreviewed && !isRunning) {
            composer.startReplaceGroup(-544245673);
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(-544795923);
            MeasurePolicy statusRowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, statusRowPolicy, Modifier.Companion);
            if (isPreviewed) {
                composer.startReplaceGroup(-448767640);
                RoutesBrowserScreen.bridgeRenderStatusPill("Rendering", ThemeColors.INSTANCE.primary(composer, 6), false, composer, 390);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-448629256);
                composer.endReplaceGroup();
            }
            if (isRunning) {
                composer.startReplaceGroup(-448583624);
                RoutesBrowserScreen.bridgeRenderStatusPill("Running", RoutesBrowserScreen.TIMESTAMP, true, composer, 438);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-448460616);
                composer.endReplaceGroup();
            }
            composer.endNode();
            composer.endReplaceGroup();
        }
        composer.endNode();
        composer.endNode();
    }

    @Composable
    private static void renderRouteCardStatsRow(NamedSettingOption option, int totalWaypoints, Composer composer) {
        MeasurePolicy statsRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                Alignment.Companion.getCenterVertically(),
                composer,
                54
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, statsRowPolicy, Modifier.Companion);
        RoutesBrowserScreen.bridgeRenderIconLabel("milestone", totalWaypoints + " waypoints", composer, 6);
        switch ((Object) option) {
            case WarpRoute warpRoute -> {
                composer.startReplaceGroup(190689688);
                RoutesBrowserScreen.bridgeRenderIconLabel("earth", warpRoute.getWarpCommand(), composer, 6);
                composer.endReplaceGroup();
            }
            case IslandRoute islandRoute -> {
                composer.startReplaceGroup(190692664);
                RoutesBrowserScreen.bridgeRenderIconLabel("earth", islandRoute.getIsland().name(), composer, 6);
                composer.endReplaceGroup();
            }
            case MiningRoute miningRoute -> {
                composer.startReplaceGroup(1616603374);
                if (miningRoute.getWarpCommand() == null) {
                    composer.startReplaceGroup(1616645936);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1616645937);
                    RoutesBrowserScreen.bridgeRenderIconLabel("earth", miningRoute.getWarpCommand(), composer, 6);
                    composer.endReplaceGroup();
                }
                int anchorCount = 0;
                for (Object item : miningRoute.getWaypointAnchors().values()) {
                    anchorCount += ((List) item).size();
                }
                RoutesBrowserScreen.bridgeRenderIconLabel("cube", anchorCount + " anchors", composer, 6);
                composer.endReplaceGroup();
            }
            case ForagingRoute foragingRoute -> {
                composer.startReplaceGroup(1616883521);
                if (foragingRoute.getWarpCommand() == null) {
                    composer.startReplaceGroup(1616926672);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1616926673);
                    RoutesBrowserScreen.bridgeRenderIconLabel("earth", foragingRoute.getWarpCommand(), composer, 6);
                    composer.endReplaceGroup();
                }
                RoutesBrowserScreen.bridgeRenderIconLabel(
                        "tree",
                        foragingRoute.getTreeCenters().size() + " tree centers",
                        composer,
                        6
                );
                composer.endReplaceGroup();
            }
            case null, default -> {
                composer.startReplaceGroup(1617126778);
                composer.endReplaceGroup();
            }
        }
        composer.endNode();
    }

    @Composable
    private static long resolveCardBorderTarget(boolean selected, boolean hovered, Composer composer) {
        if (selected) {
            composer.startReplaceGroup(1285109277);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.6F);
            composer.endReplaceGroup();
            return color;
        }
        if (hovered) {
            composer.startReplaceGroup(1285111517);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.4F);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(1285113138);
        long divider = ThemeColors.INSTANCE.divider(composer, 6);
        composer.endReplaceGroup();
        return divider;
    }

    @Composable
    private static long resolveCardOverlayTarget(boolean selected, boolean hovered, Composer composer) {
        if (selected) {
            composer.startReplaceGroup(1285119230);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.08F);
            composer.endReplaceGroup();
            return color;
        }
        if (hovered) {
            composer.startReplaceGroup(1285121310);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.02F);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(1285122774);
        composer.endReplaceGroup();
        return ComposeGraphics.colorTransparent();
    }

    private static int countOptionWaypoints(NamedSettingOption option) {
        if (option instanceof RouteBase routeBase) {
            return routeBase.getWaypoints().size();
        }
        if (option instanceof MultiRoute multiRoute) {
            int total = 0;
            for (Object item : multiRoute.getRoutes()) {
                total += ((RouteBase) item).getWaypoints().size();
            }
            return total;
        }
        throw new NoWhenBranchMatchedException();
    }
}
