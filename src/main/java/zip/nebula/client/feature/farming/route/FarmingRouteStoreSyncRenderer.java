package zip.nebula.client.feature.farming.route;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.farming.FarmRouteValidator;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.farming.FarmingRouteStore;
import zip.nebula.client.network.dto.telemetry.StringPacketPayload;
import zip.nebula.client.network.ws.BackendRpcClient;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class FarmingRouteStoreSyncRenderer {
    private FarmingRouteStoreSyncRenderer() {
    }

    public static FarmingRouteSnapshot computeSnapshot(FarmSetup setup) {
        FarmingRouteSnapshot cached = (FarmingRouteSnapshot) FarmingRouteStore.lookupMap.get(setup.getName());
        if (cached != null && Objects.equals(cached.getSetup(), setup)) {
            return cached;
        }
        FarmingRouteSnapshot fresh = FarmRouteValidator.INSTANCE.computeFarmingRouteSnapshot(setup);
        FarmingRouteStore.lookupMap.put(setup.getName(), fresh);
        return fresh;
    }

    public static void resetStoreState() {
        FarmingRouteStore.farmingSetupsData = new FarmingRouteStore.FarmingSetupsData(null, null, null, null, null, 31, null);
        FarmingRouteStore.lookupMap.clear();
        FarmingRouteStore.label = null;
        FarmingRouteStore.timestamp = 0L;
        FarmingRouteStore.timeMarkSecondary = null;
    }

    public static void scheduleSync(long delayDuration) {
        FarmingRouteStore.timeMark = KotlinStdlib.valueTimeMarkBox(
            KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(KotlinStdlib.monotonicMarkNow(), delayDuration)
        );
    }

    public static void handleTickPre() {
        if (FarmingRouteStore.timeMark != null && FarmingRouteStore.timeMark.hasPassedNow() && !FarmingRouteStore.ENABLED) {
            pushRemoteSave();
        }
        if (FarmingRouteStore.timeMark != null || FarmingRouteStore.ENABLED) {
            return;
        }
        String extendedText = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
        if (shouldMaintainSession(extendedText)) {
            syncActiveProfile(extendedText);
        } else if (FarmingRouteStore.label != null) {
            expireIdleSession();
        }
    }

    private static boolean shouldMaintainSession(String extendedText) {
        if (extendedText.isEmpty()) {
            return false;
        }
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FarmingMacroFeature.INSTANCE)) {
            return true;
        }
        if (FarmEditorFeature.INSTANCE.isUiState()) {
            return true;
        }
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN
            && !SkyBlockProfileTracker.INSTANCE.isProfileReady();
    }

    private static void syncActiveProfile(String extendedText) {
        FarmingRouteStore.timeMarkSecondary = null;
        if (Objects.equals(extendedText, FarmingRouteStore.label)) {
            return;
        }
        resetStoreState();
        if (FarmingRouteStore.timeMarkPrimary == null || FarmingRouteStore.timeMarkPrimary.hasPassedNow()) {
            requestRemoteLoad(extendedText);
        }
    }

    private static void expireIdleSession() {
        TimeMark idleDeadline = FarmingRouteStore.timeMarkSecondary;
        if (idleDeadline == null) {
            ValueTimeMark mark = KotlinStdlib.valueTimeMarkBox(
                KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(
                    KotlinStdlib.monotonicMarkNow(), FarmingRouteStore.TIMESTAMP_FALLBACK
                )
            );
            long rawVal = KotlinStdlib.valueTimeMarkUnbox(mark);
            FarmingRouteStore.timeMarkSecondary = KotlinStdlib.valueTimeMarkBox(rawVal);
            idleDeadline = mark;
        }
        if (idleDeadline.hasPassedNow()) {
            resetStoreState();
        }
    }

    public static void requestRemoteLoad(String profileId) {
        FarmingRouteStore.timeMarkPrimary = KotlinStdlib.valueTimeMarkBox(
            KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(
                KotlinStdlib.monotonicMarkNow(), FarmingRouteStore.TIMESTAMP_SECONDARY
            )
        );
        BackendRpcClient.INSTANCE.sendRpcRequest(
            (short) 4,
            new StringPacketPayload(profileId).encodeToBytes(),
            (Function2) (code, payload) -> onRemoteLoadCallback(profileId, ((Number) code).byteValue(), (byte[]) payload)
        );
    }

    public static Unit onRemoteLoadCallback(String profileId, byte code, byte[] payload) {
        if (Objects.equals(SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT(), profileId)) {
            handleRemoteLoadResponse(profileId, code, payload);
        }
        return Unit.INSTANCE;
    }

    public static void handleRemoteLoadResponse(String profileId, byte code, byte[] payload) {
        if (code == 0) {
            FarmingRouteStore.FarmTimestampedId decoded = FarmingRouteStore.FarmTimestampedId.COMPANION.computeFarmTimestampedId(payload);
            if (applySyncedPayload(decoded)) {
                FarmingRouteStore.label = profileId;
            }
        } else if (code == 1) {
            FarmingRouteStore.label = profileId;
        }
    }

    public static void pushRemoteSave() {
        String currentLabel = FarmingRouteStore.label;
        if (currentLabel == null) {
            return;
        }
        FarmingRouteStore.ENABLED = true;
        FarmingRouteStore.timeMark = null;
        FarmingRouteStore.json.getSerializersModule();
        String encoded = FarmingRouteStore.json.encodeToString(
            FarmingRouteStore.FarmingSetupsData.COMPANION.getKSerializer(),
            FarmingRouteStore.farmingSetupsData
        );
        byte[] payloadBytes = new StringPacketPayload.SessionAuthPayload(currentLabel, FarmingRouteStore.timestamp, encoded).toByteArray();
        BackendRpcClient.INSTANCE.sendRpcRequest(
            (short) 5,
            payloadBytes,
            (Function2) (code, payload) -> onRemoteSaveCallback(((Number) code).byteValue(), (byte[]) payload)
        );
    }

    public static Unit onRemoteSaveCallback(byte code, byte[] payload) {
        FarmingRouteStore.ENABLED = false;
        handleRemoteSaveResponse(code, payload);
        return Unit.INSTANCE;
    }

    public static void handleRemoteSaveResponse(byte code, byte[] payload) {
        if (code == 0) {
            FarmingRouteStore.timestamp = FarmingRouteStore.FarmTimestampedId.COMPANION.computeFarmTimestampedId(payload).getTimestamp();
        } else if (code == 2 || code == 5) {
            scheduleSync(FarmingRouteStore.TIMESTAMP_PRIMARY);
        } else if (code == 6) {
            NebulaChatLogger.processTextPrimary("Farming", "Your farms changed on another account, loaded the newer ones.");
            if (applySyncedPayload(FarmingRouteStore.FarmTimestampedId.COMPANION.computeFarmTimestampedId(payload))) {
                FarmingRouteStore.timeMark = null;
            }
        } else {
            NebulaChatLogger.processTextPrimary("Failed to sync your farms.");
        }
    }

    public static boolean applySyncedPayload(FarmingRouteStore.FarmTimestampedId packet) {
        try {
            FarmingRouteStore.json.getSerializersModule();
            FarmingRouteStore.FarmingSetupsData decoded = (FarmingRouteStore.FarmingSetupsData) FarmingRouteStore.json.decodeFromString(
                FarmingRouteStore.FarmingSetupsData.COMPANION.getKSerializer(),
                packet.getLabel()
            );
            FarmingRouteStore.farmingSetupsData = decoded;
            FarmingRouteStore.timestamp = packet.getTimestamp();
            return true;
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().error("Failed to read synced farming setups.", ex);
            return false;
        }
    }

    public static void renderFarmSetup(FarmingRouteStore store, Render3DEvent event, FarmSetup setup, boolean previewCopy, Set highlightedIndices) {
        boolean editorOpen = FarmEditorFeature.INSTANCE.isUiState();
        boolean validRoute = !previewCopy && store.computeFarmingRouteSnapshot(setup).isState();
        renderNodesAndTransitions(event, setup, previewCopy, validRoute, highlightedIndices);
        Color lineColor = resolveLineTint(previewCopy, editorOpen, validRoute);
        renderRoutePolyline(event, setup, lineColor, editorOpen);
    }

    private static void renderNodesAndTransitions(
        Render3DEvent event,
        FarmSetup setup,
        boolean previewCopy,
        boolean validRoute,
        Set highlightedIndices
    ) {
        FarmingPosition rewarp = setup.getRewarp();
        if (rewarp != null) {
            Color rewarpTint = previewCopy ? FarmingRouteStore.TINT_COLOR_NEXT : FarmingRouteStore.TINT_COLOR_EXTRA;
            renderBlockBox(event, rewarp, rewarpTint);
        }
        int idx = 0;
        for (Object item : setup.getNodes()) {
            int index = idx++;
            if (index < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            FarmingNode node = (FarmingNode) item;
            renderBlockBox(event, node.getPos(), resolveNodeTint(index, previewCopy, validRoute, highlightedIndices));
        }
        if (!previewCopy) {
            for (Object pairObj : FarmRouteUtils.findDropdownTransitions(setup)) {
                Pair pair = (Pair) pairObj;
                renderBlockBox(event, ((FarmingNode) pair.component1()).getPos(), FarmingRouteStore.TINT_COLOR_FALLBACK);
                renderBlockBox(event, ((FarmingNode) pair.component2()).getPos(), FarmingRouteStore.TINT_COLOR_FALLBACK);
            }
        }
    }

    private static Color resolveNodeTint(int index, boolean previewCopy, boolean validRoute, Set highlightedIndices) {
        if (highlightedIndices.contains(index)) {
            return FarmingRouteStore.TINT_COLOR_ALT;
        }
        if (previewCopy) {
            return FarmingRouteStore.TINT_COLOR_NEXT;
        }
        if (index == 0) {
            return FarmingRouteStore.TINT_COLOR;
        }
        return validRoute ? FarmingRouteStore.TINT_COLOR_PRIMARY : FarmingRouteStore.TINT_COLOR_AUX;
    }

    private static Color resolveLineTint(boolean previewCopy, boolean editorOpen, boolean validRoute) {
        if (previewCopy) {
            return FarmingRouteStore.TINT_COLOR_NEXT;
        }
        if (editorOpen) {
            return FarmingRouteStore.TINT_COLOR_SECONDARY;
        }
        return validRoute ? FarmingRouteStore.TINT_COLOR_PRIMARY : FarmingRouteStore.TINT_COLOR_AUX;
    }

    private static void renderRoutePolyline(Render3DEvent event, FarmSetup setup, Color lineColor, boolean editorOpen) {
        List<FarmingPosition> points = collectPolylinePositions(setup);
        Iterator<FarmingPosition> it = points.iterator();
        if (!it.hasNext()) {
            return;
        }
        int alpha = editorOpen ? 230 : 190;
        double lineWidth = editorOpen ? 5.0 : 4.0;
        Color strokedColor = ColorUtil.withAlpha(lineColor, alpha);
        FarmingPosition prev = it.next();
        while (it.hasNext()) {
            FarmingPosition next = it.next();
            Iterable segments = CollectionsKt.zipWithNext(
                FarmRouteUtils.expandStepPolyline(
                    WorldUtils.topCenterOf(prev.getBlockPos()),
                    WorldUtils.topCenterOf(next.getBlockPos())
                )
            );
            for (Object segObj : segments) {
                Pair seg = (Pair) segObj;
                WorldRender3D.INSTANCE.handleRenderDEventExtra(
                    event, (Vec3) seg.component1(), (Vec3) seg.component2(), strokedColor, lineWidth, false
                );
            }
            prev = next;
        }
    }

    private static List<FarmingPosition> collectPolylinePositions(FarmSetup setup) {
        List<FarmingPosition> positions = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(setup.getNodes(), 10));
        for (Object item : setup.getNodes()) {
            positions.add(((FarmingNode) item).getPos());
        }
        FarmingPosition rewarp = setup.getRewarp();
        if (rewarp != null) {
            FarmingNode lastNode = (FarmingNode) CollectionsKt.lastOrNull(setup.getNodes());
            FarmingPosition lastPos = lastNode != null ? lastNode.getPos() : null;
            if (!Objects.equals(rewarp, lastPos)) {
                positions.add(rewarp);
            }
        }
        return positions;
    }

    private static void renderBlockBox(Render3DEvent event, FarmingPosition position, Color color) {
        WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            event,
            new AABB(position.getBlockPos()),
            ColorUtil.withAlpha(color, 70),
            color,
            0.0,
            false,
            false,
            8,
            null
        );
    }
}
