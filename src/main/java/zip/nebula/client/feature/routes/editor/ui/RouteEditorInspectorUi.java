package zip.nebula.client.feature.routes.editor.ui;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Map;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function5;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.routes.editor.RouteDraft;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.editor.RouteEditorOverlayUi;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.waypoint.AotvWaypoint;
import zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypointTemplates;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class RouteEditorInspectorUi {

    private RouteEditorInspectorUi() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderWaypointInspector(
        RouteDraft routeDraft,
        int idx,
        Map unreachableMap,
        Composer composer,
        int changed
    ) {
        Composer composer2 = composer.startRestartGroup(965462096);
        int dirty = computeInspectorDirtyFlags(composer2, routeDraft, idx, unreachableMap, changed);
        if (composer2.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            RouteWaypoint waypoint = (RouteWaypoint) CollectionsKt.getOrNull(routeDraft.getWaypoints(), idx);
            if (waypoint == null) {
                ScopeUpdateScope earlyScope = composer2.endRestartGroup();
                if (earlyScope != null) {
                    earlyScope.updateScope(
                        (Function2) (recomposer, recomposedChanged) -> {
                            renderWaypointInspector(
                                routeDraft, idx, unreachableMap, (Composer) recomposer,
                                RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                            );
                            return Unit.INSTANCE;
                        }
                    );
                }
                return;
            }

            boolean idxChanged = (dirty & 112) == 32;
            Object rememberedDropdown = composer2.rememberedValue();
            if (idxChanged || rememberedDropdown == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                rememberedDropdown = state;
            }
            MutableState modeDropdownState = (MutableState) rememberedDropdown;

            HorizontalOrVertical columnSpacing = ComposeLayout.spacedBy(ComposeUnits.dp(6.0F));
            Modifier cardModifier = ComposeLayout.paddingAll(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                        ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                    ),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F),
                    null,
                    2
                ),
                ComposeUnits.dp(8.0F)
            );
            MeasurePolicy columnPolicy = ColumnKt.columnMeasurePolicy(
                columnSpacing, Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, columnPolicy, cardModifier);

            MeasurePolicy headerRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, headerRowPolicy, Modifier.Companion);

            RouteBuilderCommand.Mode currentMode = RouteWaypointTemplates.resolveWaypointNode(waypoint);
            long accentColor = ColorKt.Color(RouteRenderingFeature.INSTANCE.resolveAccentColor(currentMode).getRGB());
            RouteEditorControlsUi.renderColorDot(accentColor, ComposeUnits.dp(7.0F), composer2, 48);
            RouteEditorOverlayUi.renderSection(
                "#" + (idx + 1), TextUnitKt.getSp(12), ThemeColors.INSTANCE.hudTextSecondary(composer2, 6),
                null, null, composer2, 48, 24
            );

            String modeName = RouteWaypointTemplates.resolveWalk(currentMode);
            boolean dropdownOpen = Boolean.TRUE.equals(modeDropdownState.getValue());
            long modeTextColor = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
            boolean stateChanged = composer2.changed(modeDropdownState);
            Object rememberedDropdownToggle = composer2.rememberedValue();
            if (stateChanged || rememberedDropdownToggle == Composer.Companion.getEmpty()) {
                Function0 toggleDropdown = () -> {
                    modeDropdownState.setValue(!Boolean.TRUE.equals(modeDropdownState.getValue()));
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(toggleDropdown);
                rememberedDropdownToggle = toggleDropdown;
            }
            RouteEditorOverlayUi.renderSectionAlt(
                modeName, dropdownOpen, TextUnitKt.getSp(12), modeTextColor,
                (Function0) rememberedDropdownToggle, composer2, 384
            );
            SpacerKt.Spacer(
                ComposeLayout.rowWeight(RowScopeInstance.INSTANCE, Modifier.Companion, 1.0F, false, 2), composer2, 0
            );

            MeasurePolicy buttonRowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, buttonRowPolicy, Modifier.Companion);

            boolean canMoveUp = idx > 0;
            Object rememberedMoveUp = composer2.rememberedValue();
            if (idxChanged || rememberedMoveUp == Composer.Companion.getEmpty()) {
                Function0 moveUp = () -> {
                    RouteEditorFeature.INSTANCE.applyCount(idx);
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(moveUp);
                rememberedMoveUp = moveUp;
            }
            RouteEditorOverlayUi.renderSection(
                "arrow-up", "Move up", null, canMoveUp, false, false, (Function0) rememberedMoveUp, composer2, 54, 52
            );

            boolean canMoveDown = idx < CollectionsKt.getLastIndex(routeDraft.getWaypoints());
            Object rememberedMoveDown = composer2.rememberedValue();
            if (idxChanged || rememberedMoveDown == Composer.Companion.getEmpty()) {
                Function0 moveDown = () -> {
                    RouteEditorFeature.INSTANCE.applyCountAlternate(idx);
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(moveDown);
                rememberedMoveDown = moveDown;
            }
            RouteEditorOverlayUi.renderSection(
                "arrow-down", "Move down", null, canMoveDown, false, false, (Function0) rememberedMoveDown, composer2, 54, 52
            );

            Object rememberedRemove = composer2.rememberedValue();
            if (idxChanged || rememberedRemove == Composer.Companion.getEmpty()) {
                Function0 removeWaypoint = () -> {
                    RouteEditorFeature.INSTANCE.applyCountExtended(idx);
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(removeWaypoint);
                rememberedRemove = removeWaypoint;
            }
            RouteEditorOverlayUi.renderSection(
                "trash-2", "Remove (Del)", null, false, true, false, (Function0) rememberedRemove, composer2, 24630, 44
            );
            composer2.endNode();
            composer2.endNode();

            if (Boolean.TRUE.equals(modeDropdownState.getValue())) {
                composer2.startReplaceGroup(-389857803);
                RouteEditorOverlayUi.renderSectionSecondary(
                    RouteBuilderCommand.Mode.getEntries(),
                    3,
                    ComposableLambdaKt.rememberComposableLambda(
                        -489686200,
                        true,
                        (Function5) (rowScope, mode, modifier, itemComposer, number) -> RouteEditorOverlayUi.renderContent(
                            waypoint, idx, modeDropdownState, (RowScope) rowScope,
                            (RouteBuilderCommand.Mode) mode, (Modifier) modifier,
                            (Composer) itemComposer, ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    composer2,
                    432
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(799601180);
                composer2.endReplaceGroup();
            }

            Integer blockedFromIdx = (Integer) unreachableMap.get(idx);
            if (blockedFromIdx == null) {
                composer2.startReplaceGroup(799634225);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(799634226);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Can't be warped to from #" + (blockedFromIdx + 1) + ".",
                    null, RouteEditorOverlayUi.PRIMARY_TIMESTAMP, null, TextUnitKt.getSp(11),
                    null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24960, 0, 131050
                );
                composer2.endReplaceGroup();
            }

            renderWaypointSpecificSettings(waypoint, idx, dirty, idxChanged, composer2);

            Object rawAnchors = routeDraft.getAnchors().get(idx);
            List anchors = rawAnchors != null ? (List) rawAnchors : CollectionsKt.emptyList();
            if (routeDraft.getType() == RouteBuilderCommand.PrimaryMode.Mining && !anchors.isEmpty()) {
                composer2.startReplaceGroup(-389765063);
                RouteEditorOverlayUi.renderSectionEntry(
                    "Anchors",
                    ComposableLambdaKt.rememberComposableLambda(
                        1431031694,
                        true,
                        (Function3) (rowScope, itemComposer, number) -> RouteEditorOverlayUi.renderContentItem(
                            anchors, idx, (RowScope) rowScope, (Composer) itemComposer, ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    composer2,
                    54
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(802418460);
                composer2.endReplaceGroup();
            }

            BlockPos treeCenter = (BlockPos) routeDraft.getTreeCenters().get(idx);
            if (routeDraft.getType() == RouteBuilderCommand.PrimaryMode.Foraging && treeCenter != null) {
                composer2.startReplaceGroup(-389753357);
                RouteEditorOverlayUi.renderSectionEntry(
                    "Tree",
                    ComposableLambdaKt.rememberComposableLambda(
                        1603445775,
                        true,
                        (Function3) (rowScope, itemComposer, number) -> RouteEditorOverlayUi.renderContentData(
                            treeCenter, idx, (RowScope) rowScope, (Composer) itemComposer, ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    composer2,
                    54
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(802775580);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, recomposedChanged) -> {
                    renderWaypointInspector(
                        routeDraft, idx, unreachableMap, (Composer) recomposer,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                    );
                    return Unit.INSTANCE;
                }
            );
        }
    }

    @Composable
    private static void renderWaypointSpecificSettings(
        RouteWaypoint waypoint,
        int idx,
        int dirty,
        boolean idxChanged,
        Composer composer
    ) {
        boolean wpOrIdxChanged = idxChanged | composer.changedInstance(waypoint);
        switch (waypoint) {
            case WalkWaypoint walk -> {
                composer.startReplaceGroup(799834641);
                boolean wpChanged = composer.changedInstance(waypoint);
                Object rememberedTriBuilder = composer.rememberedValue();
                if (wpChanged || rememberedTriBuilder == Composer.Companion.getEmpty()) {
                    Function3 builder = (sneak, move, jump) -> WalkWaypoint.copyWithDefaults(
                        walk, null, (Boolean) sneak, (Boolean) move, (Boolean) jump, 0.0, 17, null
                    );
                    composer.updateRememberedValue(builder);
                    rememberedTriBuilder = builder;
                }
                RouteEditorOverlayUi.renderSection(
                    idx, waypoint, walk.isJumpAtEnd(), (Function3) rememberedTriBuilder,
                    composer, (14 & (dirty >> 3)) | (WalkWaypoint.COMPOSE_STABILITY << 3)
                );

                Object rememberedReach = composer.rememberedValue();
                if (wpOrIdxChanged || rememberedReach == Composer.Companion.getEmpty()) {
                    Function1 updateReach = number -> updateWalkReach(idx, walk, KotlinReflectBridge.unboxDouble(number));
                    composer.updateRememberedValue(updateReach);
                    rememberedReach = updateReach;
                }
                RouteEditorOverlayUi.renderSection(
                    "Reach", walk.getReachDistance(), "blocks", 0.25, 1.0, 0.25, (Function1) rememberedReach, composer, 224646
                );
                composer.endReplaceGroup();
            }
            case AotvWaypoint aotv -> {
                composer.startReplaceGroup(800194737);
                boolean wpChanged = composer.changedInstance(waypoint);
                Object rememberedTriBuilder = composer.rememberedValue();
                if (wpChanged || rememberedTriBuilder == Composer.Companion.getEmpty()) {
                    Function3 builder = (sneak, move, jump) -> AotvWaypoint.copyWithDefaults(
                        aotv, null, (Boolean) sneak, (Boolean) move, (Boolean) jump, 0.0, 17, null
                    );
                    composer.updateRememberedValue(builder);
                    rememberedTriBuilder = builder;
                }
                RouteEditorOverlayUi.renderSection(
                    idx, waypoint, aotv.isJumpAtEnd(), (Function3) rememberedTriBuilder,
                    composer, (14 & (dirty >> 3)) | (AotvWaypoint.COMPOSE_STABILITY << 3)
                );

                Object rememberedReach = composer.rememberedValue();
                if (wpOrIdxChanged || rememberedReach == Composer.Companion.getEmpty()) {
                    Function1 updateReach = number -> updateAotvReach(idx, aotv, KotlinReflectBridge.unboxDouble(number));
                    composer.updateRememberedValue(updateReach);
                    rememberedReach = updateReach;
                }
                RouteEditorOverlayUi.renderSection(
                    "Reach", aotv.getReachDistance(), "blocks", 0.25, 1.0, 0.25, (Function1) rememberedReach, composer, 224646
                );
                composer.endReplaceGroup();
            }
            case EtherwarpWaypoint etherwarp -> {
                composer.startReplaceGroup(-389817670);
                boolean wpChanged = composer.changedInstance(waypoint);
                Object rememberedTriBuilder = composer.rememberedValue();
                if (wpChanged || rememberedTriBuilder == Composer.Companion.getEmpty()) {
                    Function3 builder = (sneak, move, jump) -> EtherwarpWaypoint.copyWithDefaults(
                        etherwarp, null, (Boolean) sneak, (Boolean) move, (Boolean) jump, 1, null
                    );
                    composer.updateRememberedValue(builder);
                    rememberedTriBuilder = builder;
                }
                RouteEditorOverlayUi.renderSection(
                    idx, waypoint, etherwarp.isJumpAtEnd(), (Function3) rememberedTriBuilder,
                    composer, (14 & (dirty >> 3)) | (EtherwarpWaypoint.COMPOSE_STABILITY << 3)
                );
                composer.endReplaceGroup();
            }
            case WaitTimeWaypoint waitTime -> {
                composer.startReplaceGroup(-389811830);
                Object rememberedDelay = composer.rememberedValue();
                if (wpOrIdxChanged || rememberedDelay == Composer.Companion.getEmpty()) {
                    Function1 updateDelay = duration -> updateWaitTimeDelay(idx, waitTime, (Duration) duration);
                    composer.updateRememberedValue(updateDelay);
                    rememberedDelay = updateDelay;
                }
                RouteEditorOverlayUi.renderSection(
                    "Delay", waitTime.getDelay(), 50L, 500L, (Function1) rememberedDelay, composer, 3462
                );
                composer.endReplaceGroup();
            }
            case WaitForPositionWaypoint waitPos -> {
                composer.startReplaceGroup(800882658);
                Object rememberedDist = composer.rememberedValue();
                if (wpOrIdxChanged || rememberedDist == Composer.Companion.getEmpty()) {
                    Function1 updateDist = number -> updateWaitPositionDistance(
                        idx, waitPos, KotlinReflectBridge.unboxDouble(number)
                    );
                    composer.updateRememberedValue(updateDist);
                    rememberedDist = updateDist;
                }
                RouteEditorOverlayUi.renderSection(
                    "Distance", waitPos.getDistance(), "blocks", 0.5, 2.0, 0.5, (Function1) rememberedDist, composer, 224646
                );

                Object rememberedTimeout = composer.rememberedValue();
                if (wpOrIdxChanged || rememberedTimeout == Composer.Companion.getEmpty()) {
                    Function1 updateTimeout = duration -> updateWaitPositionTimeout(idx, waitPos, (Duration) duration);
                    composer.updateRememberedValue(updateTimeout);
                    rememberedTimeout = updateTimeout;
                }
                RouteEditorOverlayUi.renderSection(
                    "Timeout", waitPos.getTimeout(), 500L, 5000L, (Function1) rememberedTimeout, composer, 3462
                );
                composer.endReplaceGroup();
            }
            case ItemPlaceWaypoint itemPlace -> {
                composer.startReplaceGroup(801216745);
                RouteEditorOverlayUi.renderSectionEntry(
                    "Item",
                    ComposableLambdaKt.rememberComposableLambda(
                        114055696,
                        true,
                        (Function3) (rowScope, itemComposer, number) -> RouteEditorOverlayUi.renderContentEntry(
                            waypoint, idx, (RowScope) rowScope, (Composer) itemComposer, ((Number) number).intValue()
                        ),
                        composer,
                        54
                    ),
                    composer,
                    54
                );

                Object rememberedCooldown = composer.rememberedValue();
                if (wpOrIdxChanged || rememberedCooldown == Composer.Companion.getEmpty()) {
                    Function1 updateCooldown = duration -> updateItemPlaceCooldown(idx, itemPlace, (Duration) duration);
                    composer.updateRememberedValue(updateCooldown);
                    rememberedCooldown = updateCooldown;
                }
                RouteEditorOverlayUi.renderSection(
                    "Cooldown", itemPlace.getCooldown(), 50L, 500L, (Function1) rememberedCooldown, composer, 3462
                );

                Modifier aimModifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                Object rememberedAimToggle = composer.rememberedValue();
                if (wpOrIdxChanged || rememberedAimToggle == Composer.Companion.getEmpty()) {
                    Function0 toggleAim = () -> toggleItemAimAtCenter(idx, itemPlace);
                    composer.updateRememberedValue(toggleAim);
                    rememberedAimToggle = toggleAim;
                }
                RouteEditorControlsUi.renderSelectableChip(
                    "Aim at the block's center", itemPlace.isAimAtCenter(), 0L, aimModifier,
                    (Function0) rememberedAimToggle, composer, 3078, 4
                );
                composer.endReplaceGroup();
            }
            case null, default -> {
                composer.startReplaceGroup(-389840491);
                composer.endReplaceGroup();
                throw new NoWhenBranchMatchedException();
            }
        }
    }

    public static Unit changeWaypointMode(
        int idx,
        RouteWaypoint currentWaypoint,
        RouteBuilderCommand.Mode nextMode,
        MutableState dropdownState
    ) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx, RouteWaypointTemplates.resolveWaypointNodeAlt(currentWaypoint, nextMode)
        );
        dropdownState.setValue(false);
        return Unit.INSTANCE;
    }

    public static boolean commitItemPlaceId(int idx, RouteWaypoint waypoint, String rawId) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx,
            ItemPlaceWaypoint.copyWithDefaults(
                (ItemPlaceWaypoint) waypoint, null, StringsKt.trim(rawId).toString(), 0L, false, 13, null
            )
        );
        return true;
    }

    public static Unit useMainHandItemId(int idx, RouteWaypoint waypoint) {
        String heldId = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem());
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx, ItemPlaceWaypoint.copyWithDefaults((ItemPlaceWaypoint) waypoint, null, heldId, 0L, false, 13, null)
        );
        return Unit.INSTANCE;
    }

    public static Unit updateSneakFlag(
        int idx,
        Function3 factory,
        RouteWaypoint waypoint,
        Boolean jumpAtEnd,
        Boolean sneak
    ) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx, (RouteWaypoint) factory.invoke(sneak, waypoint.getAllowMovement(), jumpAtEnd)
        );
        return Unit.INSTANCE;
    }

    public static Unit updateMovementFlag(
        int idx,
        Function3 factory,
        RouteWaypoint waypoint,
        Boolean jumpAtEnd,
        Boolean allowMovement
    ) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx, (RouteWaypoint) factory.invoke(waypoint.getSneak(), allowMovement, jumpAtEnd)
        );
        return Unit.INSTANCE;
    }

    public static Unit updateJumpFlag(int idx, Function3 factory, RouteWaypoint waypoint, Boolean jumpAtEnd) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx, (RouteWaypoint) factory.invoke(waypoint.getSneak(), waypoint.getAllowMovement(), jumpAtEnd)
        );
        return Unit.INSTANCE;
    }

    private static Unit updateWalkReach(int idx, WalkWaypoint walk, double reach) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx, WalkWaypoint.copyWithDefaults(walk, null, null, null, null, reach, 15, null)
        );
        return Unit.INSTANCE;
    }

    private static Unit updateAotvReach(int idx, AotvWaypoint aotv, double reach) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx, AotvWaypoint.copyWithDefaults(aotv, null, null, null, null, reach, 15, null)
        );
        return Unit.INSTANCE;
    }

    private static Unit updateWaitTimeDelay(int idx, WaitTimeWaypoint waitTime, Duration duration) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx, WaitTimeWaypoint.copyWithDefaults(waitTime, null, KotlinStdlib.durationUnbox(duration), 1, null)
        );
        return Unit.INSTANCE;
    }

    private static Unit updateWaitPositionDistance(int idx, WaitForPositionWaypoint waitPos, double distance) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx, WaitForPositionWaypoint.copyWithDefaults(waitPos, null, distance, 0L, null, false, 29, null)
        );
        return Unit.INSTANCE;
    }

    private static Unit updateWaitPositionTimeout(int idx, WaitForPositionWaypoint waitPos, Duration duration) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx,
            WaitForPositionWaypoint.copyWithDefaults(
                waitPos, null, 0.0, KotlinStdlib.durationUnbox(duration), null, false, 27, null
            )
        );
        return Unit.INSTANCE;
    }

    private static Unit updateItemPlaceCooldown(int idx, ItemPlaceWaypoint itemPlace, Duration duration) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx,
            ItemPlaceWaypoint.copyWithDefaults(
                itemPlace, null, null, KotlinStdlib.durationUnbox(duration), false, 11, null
            )
        );
        return Unit.INSTANCE;
    }

    private static Unit toggleItemAimAtCenter(int idx, ItemPlaceWaypoint itemPlace) {
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx, ItemPlaceWaypoint.copyWithDefaults(itemPlace, null, null, 0L, !itemPlace.isAimAtCenter(), 7, null)
        );
        return Unit.INSTANCE;
    }

    private static int computeInspectorDirtyFlags(
        Composer composer,
        RouteDraft routeDraft,
        int idx,
        Map unreachableMap,
        int changed
    ) {
        int dirty = changed;
        if ((changed & 6) == 0) {
            boolean draftChanged;
            if ((changed & 8) == 0) {
                draftChanged = composer.changed(routeDraft);
            } else {
                draftChanged = composer.changedInstance(routeDraft);
            }
            dirty |= draftChanged ? 4 : 2;
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            boolean mapChanged;
            if ((changed & 512) == 0) {
                mapChanged = composer.changed(unreachableMap);
            } else {
                mapChanged = composer.changedInstance(unreachableMap);
            }
            dirty |= mapChanged ? 256 : 128;
        }
        return dirty;
    }
}
