package zip.nebula.client.ui.screen.routes;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.routes.waypoint.AotvWaypoint;
import zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.core.RoutesBrowserScreen;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class RoutesWaypointBadgesUi {
    private RoutesWaypointBadgesUi() {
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

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderBlockPosText(BlockPos pos, Composer composer, int changed) {
        composer = composer.startRestartGroup(887660288);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changedInstance(pos) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            String coords = "x: " + pos.getX() + ", y: " + pos.getY() + ", z: " + pos.getZ();
            TextStyle monoStyle = NebulaTypography.INSTANCE.getMONO_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.5F);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    coords,
                    null,
                    color,
                    null,
                    TextUnitKt.getSp(11),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    TextUnitKt.getSp(14),
                    0,
                    false,
                    0,
                    0,
                    null,
                    monoStyle,
                    composer,
                    24576,
                    48,
                    129002
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderBlockPosText(pos, (Composer) c, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderWaypointIndexLabel(int indexZeroBased, Composer composer, int changed) {
        composer = composer.startRestartGroup(686863091);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(indexZeroBased) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            String label = "#" + (indexZeroBased + 1);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    label,
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(28.0F)),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.5F),
                    null,
                    TextUnitKt.getSp(12),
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
                    NebulaTypography.INSTANCE.getMONO_STYLE(),
                    composer,
                    24624,
                    0,
                    131048
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderWaypointIndexLabel(
                        indexZeroBased,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderToggleBadge(String keyLabel, boolean enabled, Composer composer, int changed) {
        composer = composer.startRestartGroup(2001124766);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(keyLabel) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(enabled) ? 32 : 16;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            String stateText = enabled ? "on" : "off";
            long baseColor = enabled ? RoutesBrowserScreen.PRIMARY_TIMESTAMP : RoutesBrowserScreen.SECONDARY_TIMESTAMP;
            RoutesBrowserScreen.bridgeRenderSecondaryBadge(
                    keyLabel + ":" + stateText,
                    ComposeGraphics.colorWithAlpha(baseColor, 0.7F),
                    composer,
                    0,
                    0
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderToggleBadge(keyLabel, enabled, (Composer) c, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderEmptyPlaceholderCard(String message, Composer composer, int changed) {
        composer = composer.startRestartGroup(-1821073061);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(message) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            NebulaUiPrimitives.renderSectionExtra(
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                            1941428628,
                            true,
                            (Function3) (columnScope, innerComposer, innerChanged) -> composeEmptyPlaceholderText(
                                    message,
                                    (ColumnScope) columnScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    48,
                    1
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderEmptyPlaceholderCard(message, (Composer) c, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeEmptyPlaceholderText(
            String message,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Modifier boxMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(48.0F)
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, boxMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    message,
                    null,
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F),
                    null,
                    TextUnitKt.getSp(13),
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
                    24576,
                    0,
                    131050
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSectionHeaderRow(
            String title,
            Function2 trailingSlot,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(325126237);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(title) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            dirty |= 48;
        } else if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(trailingSlot) ? 32 : 16;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            if ((defaultFlags & 2) != 0) {
                trailingSlot = null;
            }
            Modifier rowMod = ComposeLayout.heightIn(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    NebulaUiPrimitives.getFACTOR(),
                    0.0F,
                    2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(),
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            NebulaUiPrimitives.renderSection(
                    title,
                    ComposeLayout.paddingLTRB(
                            ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                            ComposeUnits.dp(4.0F),
                            0.0F,
                            0.0F,
                            0.0F,
                            14
                    ),
                    composer,
                    14 & dirty,
                    0
            );
            if (trailingSlot == null) {
                composer.startReplaceGroup(-1504889952);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1988207487);
                trailingSlot.invoke(composer, 14 & dirty >> 3);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Function2 capturedTrailing = trailingSlot;
            scope.updateScope((Function2) (c, n) -> {
                renderSectionHeaderRow(
                        title,
                        capturedTrailing,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1),
                        defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    private static Double resolveWaypointReachDistance(RouteWaypoint waypoint) {
        if (waypoint instanceof WalkWaypoint walk) {
            return walk.getReachDistance();
        }
        if (waypoint instanceof AotvWaypoint aotv) {
            return aotv.getReachDistance();
        }
        return null;
    }

    private static Boolean resolveWaypointJumpAtEnd(RouteWaypoint waypoint) {
        if (waypoint instanceof WalkWaypoint walk && walk.isJumpAtEnd() != null) {
            return walk.isJumpAtEnd();
        }
        if (waypoint instanceof AotvWaypoint aotv && aotv.isJumpAtEnd() != null) {
            return aotv.isJumpAtEnd();
        }
        if (waypoint instanceof EtherwarpWaypoint ether) {
            return ether.isJumpAtEnd();
        }
        return null;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderWaypointBadges(
            RouteWaypoint waypoint,
            boolean includeCooldown,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(-2045442597);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyObjectBit(composer, waypoint, changed, 8, 4, 2);
        }
        if ((defaultFlags & 2) != 0) {
            dirty |= 48;
        } else if ((changed & 48) == 0) {
            dirty |= composer.changed(includeCooldown) ? 32 : 16;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            if ((defaultFlags & 2) != 0) {
                includeCooldown = false;
            }
            if (waypoint instanceof WalkWaypoint
                    || waypoint instanceof AotvWaypoint
                    || waypoint instanceof EtherwarpWaypoint) {
                composer.startReplaceGroup(1215773586);
                Boolean sneak = waypoint.getSneak();
                if (sneak == null) {
                    composer.startReplaceGroup(1215782854);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1215782855);
                    renderToggleBadge("sneak", sneak, composer, 6);
                    composer.endReplaceGroup();
                }
                Boolean allowMove = waypoint.getAllowMovement();
                if (allowMove == null) {
                    composer.startReplaceGroup(1215851271);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1215851272);
                    renderToggleBadge("move", allowMove, composer, 6);
                    composer.endReplaceGroup();
                }
                Double reach = resolveWaypointReachDistance(waypoint);
                if (reach != null && !Intrinsics.areEqual(reach, 0.5)) {
                    composer.startReplaceGroup(1216097784);
                    RoutesBrowserScreen.bridgeRenderSecondaryBadge(
                            "reach:" + reach,
                            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.7F),
                            composer,
                            0,
                            0
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1216204455);
                    composer.endReplaceGroup();
                }
                Boolean jumpAtEnd = resolveWaypointJumpAtEnd(waypoint);
                if (jumpAtEnd == null) {
                    composer.startReplaceGroup(1216399847);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1216399848);
                    renderToggleBadge("jump", jumpAtEnd, composer, 6);
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
            } else if (waypoint instanceof WaitTimeWaypoint waitTime) {
                composer.startReplaceGroup(1424714367);
                RoutesBrowserScreen.bridgeRenderSecondaryBadge(
                        KotlinStdlib.durationToString(waitTime.getDelay()),
                        0L,
                        composer,
                        0,
                        2
                );
                composer.endReplaceGroup();
            } else if (waypoint instanceof WaitForPositionWaypoint waitPos) {
                composer.startReplaceGroup(1424716788);
                String timeoutText = KotlinStdlib.durationToString(waitPos.getTimeout());
                RoutesBrowserScreen.bridgeRenderSecondaryBadge(
                        "d:" + waitPos.getDistance() + " t:" + timeoutText,
                        0L,
                        composer,
                        0,
                        2
                );
                composer.endReplaceGroup();
            } else if (waypoint instanceof ItemPlaceWaypoint itemPlace) {
                composer.startReplaceGroup(1424719767);
                boolean hasCooldown = includeCooldown
                        && KotlinStdlib.durationCompare(itemPlace.getCooldown(), KotlinStdlib.durationZero()) > 0;
                String itemText = hasCooldown
                        ? itemPlace.getItemId() + " (" + KotlinStdlib.durationToString(itemPlace.getCooldown()) + ")"
                        : itemPlace.getItemId();
                RoutesBrowserScreen.bridgeRenderSecondaryBadge(itemText, 0L, composer, 0, 2);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1424689579);
                composer.endReplaceGroup();
                throw new NoWhenBranchMatchedException();
            }
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            boolean capturedIncludeCooldown = includeCooldown;
            scope.updateScope((Function2) (c, n) -> {
                renderWaypointBadges(
                        waypoint,
                        capturedIncludeCooldown,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1),
                        defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }
}
