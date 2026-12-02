package zip.nebula.client.feature.routes.editor;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.core.BlockPos;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.feature.routes.RouteRegistry;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypointTemplates;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

final class RouteEditorHistoryManager {

    private RouteEditorHistoryManager() {
    }

    static void insertWaypoint(RouteEditorFeature feature, int idx, RouteWaypoint waypoint) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null) {
            return;
        }
        String typeLabel = RouteWaypointTemplates.resolveWalk(RouteWaypointTemplates.resolveWaypointNode(waypoint));
        pushDraftChange(
            feature,
            session.insertWaypoint(idx, waypoint),
            "Add " + typeLabel + " #" + (idx + 1),
            idx
        );
    }

    static void replaceWaypoint(RouteEditorFeature feature, int idx, RouteWaypoint updatedWaypoint) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null) {
            return;
        }
        RouteWaypoint previousWaypoint = (RouteWaypoint) CollectionsKt.getOrNull(session.getWaypoints(), idx);
        if (previousWaypoint == null || Objects.equals(previousWaypoint, updatedWaypoint)) {
            return;
        }
        String label = describeWaypointReplacement(idx, previousWaypoint, updatedWaypoint);
        pushDraftChange(feature, session.replaceWaypoint(idx, updatedWaypoint), label, feature.getCount());
    }

    private static String describeWaypointReplacement(
        int idx,
        RouteWaypoint previousWaypoint,
        RouteWaypoint updatedWaypoint
    ) {
        RouteBuilderCommand.Mode previousMode = RouteWaypointTemplates.resolveWaypointNode(previousWaypoint);
        RouteBuilderCommand.Mode updatedMode = RouteWaypointTemplates.resolveWaypointNode(updatedWaypoint);
        if (previousMode != updatedMode) {
            return "Make #" + (idx + 1) + " " + RouteWaypointTemplates.resolveWalk(updatedMode);
        }
        if (!Objects.equals(previousWaypoint.getPos(), updatedWaypoint.getPos())) {
            return "Move #" + (idx + 1);
        }
        return "Edit #" + (idx + 1);
    }

    static void removeWaypointAt(RouteEditorFeature feature, int idx) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null) {
            return;
        }
        RouteWaypoint existing = (RouteWaypoint) CollectionsKt.getOrNull(session.getWaypoints(), idx);
        if (existing == null) {
            return;
        }
        String typeLabel = RouteWaypointTemplates.resolveWalk(RouteWaypointTemplates.resolveWaypointNode(existing));
        int nextSelected = feature.getCount() >= idx ? feature.getCount() - 1 : feature.getCount();
        pushDraftChange(feature, session.removeWaypoint(idx), "Remove " + typeLabel + " #" + (idx + 1), nextSelected);
    }

    static void removeSelectedWaypoint(RouteEditorFeature feature) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null) {
            return;
        }
        int selected = feature.getCount();
        RouteWaypoint existing = (RouteWaypoint) CollectionsKt.getOrNull(session.getWaypoints(), selected);
        if (existing == null) {
            return;
        }
        String typeLabel = RouteWaypointTemplates.resolveWalk(RouteWaypointTemplates.resolveWaypointNode(existing));
        feature.processText("Removed " + typeLabel + " #" + (selected + 1), 1200L);
        removeWaypointAt(feature, selected);
    }

    static void moveWaypointUp(RouteEditorFeature feature, int idx) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null || idx <= 0) {
            return;
        }
        int nextSelected = computeSelectedAfterSwap(feature.getCount(), idx, idx - 1);
        pushDraftChange(feature, session.swapWaypoints(idx, idx - 1), "Move #" + (idx + 1) + " up", nextSelected);
    }

    static void moveWaypointDown(RouteEditorFeature feature, int idx) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null || idx >= CollectionsKt.getLastIndex(session.getWaypoints())) {
            return;
        }
        int nextSelected = computeSelectedAfterSwap(feature.getCount(), idx, idx + 1);
        pushDraftChange(feature, session.swapWaypoints(idx, idx + 1), "Move #" + (idx + 1) + " down", nextSelected);
    }

    private static int computeSelectedAfterSwap(int currentSelected, int firstIndex, int secondIndex) {
        if (currentSelected == firstIndex) {
            return secondIndex;
        }
        if (currentSelected == secondIndex) {
            return firstIndex;
        }
        return currentSelected;
    }

    static void clearWaypoints(RouteEditorFeature feature) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null) {
            return;
        }
        RouteDraft cleared = RouteDraft.copyWithDefaults(
            session,
            null,
            null,
            CollectionsKt.emptyList(),
            null,
            null,
            MapsKt.emptyMap(),
            MapsKt.emptyMap(),
            27,
            null
        );
        pushDraftChange(feature, cleared, "Clear the waypoints", -1);
    }

    static void addAnchor(RouteEditorFeature feature, int idx, BlockPos pos) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null) {
            return;
        }
        List existing = (List) session.getAnchors().get(idx);
        List currentList = existing != null ? existing : CollectionsKt.emptyList();
        if (currentList.contains(pos)) {
            return;
        }
        Map updatedAnchors = MapsKt.plus(session.getAnchors(), TuplesKt.to(idx, CollectionsKt.plus(currentList, pos)));
        RouteDraft updated = RouteDraft.copyWithDefaults(
            session,
            null,
            null,
            null,
            null,
            null,
            updatedAnchors,
            null,
            95,
            null
        );
        pushDraftChange(feature, updated, "Add an anchor to #" + (idx + 1), feature.getCount());
    }

    static void removeAnchor(RouteEditorFeature feature, int idx, BlockPos pos) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null) {
            return;
        }
        List existing = (List) session.getAnchors().get(idx);
        List currentList = existing != null ? existing : CollectionsKt.emptyList();
        List remaining = CollectionsKt.minus(currentList, pos);
        Map updatedAnchors = remaining.isEmpty()
            ? MapsKt.minus(session.getAnchors(), idx)
            : MapsKt.plus(session.getAnchors(), TuplesKt.to(idx, remaining));
        RouteDraft updated = RouteDraft.copyWithDefaults(
            session,
            null,
            null,
            null,
            null,
            null,
            updatedAnchors,
            null,
            95,
            null
        );
        pushDraftChange(feature, updated, "Remove an anchor of #" + (idx + 1), feature.getCount());
    }

    static void clearAnchors(RouteEditorFeature feature, int idx) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null || !session.getAnchors().containsKey(idx)) {
            return;
        }
        Map updatedAnchors = MapsKt.minus(session.getAnchors(), idx);
        RouteDraft updated = RouteDraft.copyWithDefaults(
            session,
            null,
            null,
            null,
            null,
            null,
            updatedAnchors,
            null,
            95,
            null
        );
        pushDraftChange(feature, updated, "Clear the anchors of #" + (idx + 1), feature.getCount());
    }

    static void setTreeCenter(RouteEditorFeature feature, int idx, BlockPos pos) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null || Objects.equals(session.getTreeCenters().get(idx), pos)) {
            return;
        }
        Map updatedTrees = pos == null
            ? MapsKt.minus(session.getTreeCenters(), idx)
            : MapsKt.plus(session.getTreeCenters(), TuplesKt.to(idx, pos));
        String label = pos == null ? "Remove the tree of #" + (idx + 1) : "Set the tree of #" + (idx + 1);
        RouteDraft updated = RouteDraft.copyWithDefaults(
            session,
            null,
            null,
            null,
            null,
            null,
            null,
            updatedTrees,
            63,
            null
        );
        pushDraftChange(feature, updated, label, feature.getCount());
    }

    static void setIsland(RouteEditorFeature feature, SkyBlockProfileTracker.Stage stage) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null || stage == session.getIsland()) {
            return;
        }
        RouteDraft updated = RouteDraft.copyWithDefaults(session, null, null, null, null, stage, null, null, 111, null);
        pushDraftChange(feature, updated, "Set the island", feature.getCount());
    }

    static void setWarpCommand(RouteEditorFeature feature, String command) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null || Objects.equals(command, session.getWarpCommand())) {
            return;
        }
        RouteDraft updated = RouteDraft.copyWithDefaults(
            session,
            null,
            null,
            null,
            command,
            null,
            null,
            null,
            119,
            null
        );
        pushDraftChange(feature, updated, "Set the warp command", feature.getCount());
    }

    static void setRouteType(RouteEditorFeature feature, RouteBuilderCommand.PrimaryMode primaryMode) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null || primaryMode == session.getType()) {
            return;
        }
        RouteDraft updated = RouteDraft.copyWithDefaults(
            session,
            null,
            primaryMode,
            null,
            null,
            null,
            null,
            null,
            125,
            null
        );
        pushDraftChange(feature, updated, "Make it a " + primaryMode.name() + " route", feature.getCount());
        if (!feature.getItems().contains(feature.getState())) {
            feature.updateState(RouteEditorFeature.Mode.Walk);
        }
    }

    static boolean renameRoute(RouteEditorFeature feature, String newName) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null) {
            return false;
        }
        if (Objects.equals(newName, session.getName())) {
            return true;
        }
        if (!StringsKt.isBlank(newName) && !feature.isTextPrimary(newName)) {
            RouteDraft updated = RouteDraft.copyWithDefaults(
                session,
                newName,
                null,
                null,
                null,
                null,
                null,
                null,
                126,
                null
            );
            pushDraftChange(feature, updated, "Rename to " + newName, feature.getCount());
            return true;
        }
        String errorMsg = StringsKt.isBlank(newName)
            ? "The route needs a name."
            : "A route named \"" + newName + "\" already exists.";
        NebulaChatLogger.processTextSecondary("Route Editor", errorMsg);
        return false;
    }

    static void pushDraftChange(RouteEditorFeature feature, RouteDraft nextDraft, String label, int nextSelected) {
        RouteDraft current = feature.getBuilderSession();
        if (current == null) {
            return;
        }
        RouteEditorFeature.pendingQueue.addLast(new RouteEditorFeature.Step(current, feature.getCount(), label));
        if (RouteEditorFeature.pendingQueue.size() > 50) {
            RouteEditorFeature.pendingQueue.removeFirst();
        }
        RouteEditorFeature.primaryPendingQueue.clear();
        feature.updateBuilderSession(nextDraft);
        feature.processCount(RangesKt.coerceIn(nextSelected, -1, CollectionsKt.getLastIndex(nextDraft.getWaypoints())));
        RouteEditorFeature.primaryTimestamp = 0L;
        feature.processTargetPrimary();
    }

    static void applyQueueStep(
        RouteEditorFeature feature,
        ArrayDeque sourceQueue,
        ArrayDeque targetQueue,
        String actionName
    ) {
        RouteDraft current = feature.getBuilderSession();
        if (current == null) {
            return;
        }
        RouteEditorFeature.Step step = (RouteEditorFeature.Step) sourceQueue.removeLastOrNull();
        if (step == null) {
            feature.processText("Nothing to " + actionName.toLowerCase(Locale.ROOT), 1200L);
            return;
        }
        targetQueue.addLast(new RouteEditorFeature.Step(current, feature.getCount(), step.getLabel()));
        feature.updateBuilderSession(step.getDraft());
        feature.processCount(step.getSelected());
        if (!feature.getItems().contains(feature.getState())) {
            feature.updateState(RouteEditorFeature.Mode.Walk);
        }
        feature.processTargetPrimary();
        feature.processText(actionName + ": " + step.getLabel(), 1200L);
    }

    static void createNewRoute(RouteEditorFeature feature, RouteBuilderCommand.PrimaryMode mode, String name) {
        if (RouteRegistry.INSTANCE.getText(name) != null) {
            NebulaChatLogger.processTextSecondary("Route Editor", "Route \"" + name + "\" already exists. Edit it instead.");
            return;
        }
        openSession(feature, new RouteDraft(name, mode), null, null);
    }

    static void editExistingRoute(RouteEditorFeature feature, NamedSettingOption option) {
        if (!(option instanceof RouteBase routeBase)) {
            NebulaChatLogger.processTextSecondary(
                "Route Editor",
                "\"" + option.getDisplayName() + "\" is a multi route. Edit the routes inside it."
            );
            return;
        }
        openSession(feature, RouteDraft.COMPANION.fromRoute(routeBase), option.getDisplayName(), null);
    }

    static void openSession(
        RouteEditorFeature feature,
        RouteDraft draft,
        String originalRouteName,
        Function1 callback
    ) {
        RouteDraft current = feature.getBuilderSession();
        if (current != null && feature.isState()) {
            NebulaChatLogger.processTextSecondary("Route Editor", "Save or close \"" + current.getName() + "\" first.");
            return;
        }
        RouteRenderingFeature.INSTANCE.setRouteData(null);
        feature.updateBuilderSession(draft);
        feature.updateBuilderSessionPrimary(draft);
        RouteEditorFeature.activeRouteName = originalRouteName;
        RouteEditorFeature.transformCallback = callback;
        feature.processCount(CollectionsKt.getLastIndex(draft.getWaypoints()));
        if (!feature.getItems().contains(feature.getState())) {
            feature.updateState(RouteEditorFeature.Mode.Walk);
        }
        RouteEditorFeature.pendingQueue.clear();
        RouteEditorFeature.primaryPendingQueue.clear();
        feature.processTargetPrimary();
        RouteEditorFeature.builderSession = null;
        RouteEditorFeature.entryMap.clear();
        HudLayoutRegistry.INSTANCE.applyHudPanel(RouteEditorFeature.hudPanel);
        NebulaChatLogger.processText(
            "Route Editor",
            "Editing \""
                + draft.getName()
                + "\". Left click a block to add a waypoint, right click one to remove it. Hold "
                + feature.getTextPrimary()
                + " for the panel, Esc closes the editor."
        );
    }

    static void closeSession(RouteEditorFeature feature) {
        if (feature.isStateSecondary()) {
            MinecraftAccessor.getInstance().gui.setScreen(null);
        }
        feature.updateBuilderSession(null);
        feature.updateBuilderSessionPrimary(null);
        RouteEditorFeature.activeRouteName = null;
        RouteEditorFeature.transformCallback = null;
        RouteEditorFeature.pendingQueue.clear();
        RouteEditorFeature.primaryPendingQueue.clear();
        feature.processTargetPrimary();
        feature.updateLookupMap(MapsKt.emptyMap());
    }

    static void togglePreviewRun(RouteEditorFeature feature, int startIndex) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null) {
            return;
        }
        if (RouteExecutor.INSTANCE.isRunning()) {
            RouteExecutor.INSTANCE.stopTask();
            return;
        }
        if (session.getWaypoints().isEmpty()) {
            NebulaChatLogger.processTextSecondary("Route Editor", "Add a waypoint first.");
            return;
        }
        if (feature.isStateSecondary()) {
            MinecraftAccessor.getInstance().gui.setScreen(null);
        }
        RouteExecutor.INSTANCE.processTarget();
        if (startIndex < 0) {
            RouteExecutor.INSTANCE.processTarget(
                session.toRoute(),
                new RouteExecutor.RouteExecutorSettings(
                    false,
                    false,
                    false,
                    false,
                    false,
                    false,
                    null,
                    null,
                    null,
                    null,
                    null,
                    0.0,
                    null,
                    null,
                    16383,
                    null
                )
            );
        } else {
            RouteExecutor.INSTANCE.processTarget(
                new SimpleRoute(session.getName(), CollectionsKt.drop(session.getWaypoints(), startIndex)),
                new RouteExecutor.RouteExecutorSettings(false)
            );
        }
    }
}
