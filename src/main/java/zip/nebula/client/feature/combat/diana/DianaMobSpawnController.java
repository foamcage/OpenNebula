package zip.nebula.client.feature.combat.diana;

import java.awt.Color;
import java.util.Iterator;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonObjectBuilder;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.SkyBlockEvents.HypixelMobSpawnEvent;
import zip.nebula.client.feature.combat.DianaMacroCallbacks;
import zip.nebula.client.feature.combat.DianaMacroFeature;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.MinosHunterCaptureHandler;
import zip.nebula.client.feature.visuals.hud.LagDetectorFeature;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.ClientCoroutineScope;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class DianaMobSpawnController {
    private DianaMobSpawnController() {
    }

    public static void onHypixelMobSpawn(DianaMacroFeature macro, HypixelMobSpawnEvent event) {
        BlockPos matchedBurrow = findRecentlyDugBurrow(event);
        if (matchedBurrow == null) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (!macro.canLivingEntity(entity) || DianaMacroFeature.entries.contains(entity)) {
            return;
        }
        int mobIdx = resolveDianaMobIndex(event.getMobName());
        DianaMacroFeature.targetPos = matchedBurrow;
        DianaMacroFeature.primaryLookupCache.put(matchedBurrow, Unit.INSTANCE);
        DianaMacroFeature.livingEntity = entity;
        DianaMacroFeature.entries.add(entity);
        if (mobIdx == ArraysKt.indexOf(DianaMacroFeature.TEXT_ARRAY, "Siamese Lynxes")) {
            collectPairedLynxCats(macro, matchedBurrow);
        }
        if (!DianaMacroFeature.active) {
            DianaMacroFeature.active = true;
            DianaMacroFeature.primaryTargetPos = matchedBurrow;
        }
        sendSpawnNotificationIfConfigured(macro, mobIdx, event);
        NebulaChatLogger.logText(macro.getMacroName(), "Added " + entity + " to dug mobs list");
        InputController.INSTANCE.releaseAllInputs();
        if (macro.getBlackHoleOnMinos() && mobIdx == ArraysKt.indexOf(DianaMacroFeature.TEXT_ARRAY, "Minos Hunter")) {
            MinosHunterCaptureHandler.INSTANCE.setLivingEntity(entity);
        }
        DianaUtilityItemManager.INSTANCE.handleLivingEntity(entity, mobIdx);
        macro.updateDianaMacroStep();
        macro.setMacroState(DianaMacroFeature.MacroState.COMBAT);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        DianaMacroFeature.cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
    }

    private static BlockPos findRecentlyDugBurrow(HypixelMobSpawnEvent event) {
        for (Object posObj : DianaMacroFeature.currentLookupCache.asMap().keySet()) {
            BlockPos pos = (BlockPos) posObj;
            if (WorldUtils.distanceToBlockCenter(event.getSpawnPosition(), pos) <= 2.0) {
                return pos;
            }
        }
        return null;
    }

    private static int resolveDianaMobIndex(String mobName) {
        if (mobName.contains("Bagheera") || mobName.contains("Azrael")) {
            return ArraysKt.indexOf(DianaMacroFeature.TEXT_ARRAY, "Siamese Lynxes");
        }
        for (int i = 0; i < DianaMacroFeature.TEXT_ARRAY.length; i++) {
            String label = DianaMacroFeature.TEXT_ARRAY[i];
            if (mobName.contains(label) || label.contains(mobName)) {
                return i;
            }
        }
        return -1;
    }

    private static void collectPairedLynxCats(DianaMacroFeature macro, BlockPos burrowPos) {
        Vec3 center = WorldUtils.centerOf(burrowPos);
        AABB searchBox = new AABB(center.x - 3.0, center.y - 3.0, center.z - 3.0, center.x + 3.0, center.y + 3.0, center.z + 3.0);
        Sequence<?> pairedCats = SequencesKt.filter(
            SequencesKt.filter(
                SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(searchBox), DianaMacroCallbacks.CatFilter.INSTANCE),
                new DianaMacroCallbacks.ConditionPredicate(center, 2.0)
            ),
            cat -> DianaMacroCallbacks.computeBlockPos(burrowPos, (Cat) cat)
        );
        Iterator<?> it = pairedCats.iterator();
        while (it.hasNext()) {
            Object catObj = it.next();
            if (DianaMacroFeature.entries.addIfAbsent(catObj)) {
                NebulaChatLogger.logText(macro.getMacroName(), "Added paired " + catObj + " to dug mobs list");
            }
        }
    }

    public static void sendSpawnNotificationIfConfigured(DianaMacroFeature macro, int mobIdx, HypixelMobSpawnEvent event) {
        if (mobIdx == -1 || !ArraysKt.contains(macro.getNotifyOnMobSpawn(), mobIdx)) {
            return;
        }
        DesktopNotificationService.INSTANCE.processText(macro.getMacroName(), DianaMacroFeature.TEXT_ARRAY[mobIdx] + " spawned!");
        JsonObjectBuilder builder = new JsonObjectBuilder();
        JsonElementBuildersKt.put(builder, "selectedMob", DianaMacroFeature.TEXT_ARRAY[mobIdx]);
        JsonElementBuildersKt.put(builder, "mobName", event.getMobName());
        JsonElementBuildersKt.put(builder, "level", event.getLevel());
        JsonElementBuildersKt.put(builder, "maxHealth", event.getMaxHealth());
        String mobTypes = KotlinStringUtils.joinToString(
            event.getMobTypes(),
            ",",
            (Function1) cat -> DianaMacroCallbacks.formatCharSequence((HypixelMobTracker.MobCategory) cat)
        );
        JsonElementBuildersKt.put(builder, "mobTypes", mobTypes);
        JsonElementBuildersKt.put(builder, "entityId", event.getEntity().getId());
        JsonElementBuildersKt.put(builder, "entityType", event.getEntity().getType().toString());
        JsonElementBuildersKt.put(builder, "position", NebulaRuntime.resolveTextEntry(event.getSpawnPosition()));
        NebulaTelemetryClient.INSTANCE.sendTelemetryPayload("DIANA_MOB_SPAWN", builder.build());
    }

    public static void handlePlayerHurtPacket(int entityId) {
        if (DianaMacroFeature.livingEntity != null) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null && entityId == player.getId() && DianaMacroFeature.macroState != DianaMacroFeature.MacroState.COMBAT) {
            CoroutineUtils.launch(ClientCoroutineScope.getCLIENT_SCOPE(), new ActiveAsyncFetchCoroutine(null));
        }
    }

    public static void swapSetupSlot(DianaMacroFeature macro, int slot, int actionIndex, Function0 onSuccess, Function0 onFailure) {
        if (WardrobeSwapperTask.INSTANCE.isRunning() || LoadoutSwapperTask.INSTANCE.isRunning()) {
            return;
        }
        boolean useLoadout = ArraysKt.contains(macro.getLoadoutSwaps(), actionIndex);
        if (slot < 1 || slot >= 28 || (!useLoadout && slot > 18)) {
            onFailure.invoke();
            return;
        }
        if (useLoadout) {
            LoadoutSwapperTask.INSTANCE.applyCount(slot, new LoadoutSwapperTask.LoadoutSettings(onSuccess, onFailure));
        } else {
            WardrobeSwapperTask.INSTANCE.applyCountPrimary(slot, new WardrobeSwapperTask.WardrobeSettings(onSuccess, onFailure));
        }
    }

    public static void render3DOverlays(Render3DEvent event) {
        if (DianaMacroFeature.targetPos != null) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                new AABB(DianaMacroFeature.targetPos),
                new Color(0, 170, 255, 160),
                new Color(0, 120, 220),
                0.0,
                false,
                false,
                56,
                null
            );
        }
        if (DianaMacroFeature.activeTargetPos != null) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                new AABB(DianaMacroFeature.activeTargetPos),
                new Color(50, 255, 50, 160),
                new Color(0, 200, 0),
                0.0,
                false,
                false,
                56,
                null
            );
        }
        for (Object item : DianaMacroFeature.entries) {
            LivingEntity mob = (LivingEntity) item;
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                MobHeadTextureUtil.resolveBoundsForEntity(mob, event.getTickDelta()).inflate(0.1),
                new Color(255, 100, 100, 160),
                Color.RED,
                0.0,
                false,
                false,
                56,
                null
            );
        }
        Vec3 dodgeSpot = DianaIronBlockDodger.INSTANCE.getTARGET_POSITION();
        if (dodgeSpot != null) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                WorldUtils.cubeAround(dodgeSpot, 0.25),
                new Color(200, 200, 200, 160),
                Color.GRAY,
                0.0,
                false,
                false,
                56,
                null
            );
        }
    }

    public static boolean tickCretanBullWait(LivingEntity target) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        if (!(target instanceof Cow cow)) {
            DianaMacroCallbacks.CretanBullWaitHandler.INSTANCE.updateBullWait();
            return false;
        }
        if (DianaMacroCallbacks.CretanBullWaitHandler.active && DianaMacroCallbacks.CretanBullWaitHandler.selectedIndex != cow.getId()) {
            DianaMacroCallbacks.CretanBullWaitHandler.INSTANCE.updateBullWait();
        }
        boolean bullCharging = player.distanceTo(cow) > 3.0 && cow.getDeltaMovement().horizontalDistanceSqr() > 0.15;
        if (!DianaMacroCallbacks.CretanBullWaitHandler.active && !bullCharging) {
            return false;
        }
        if (!DianaMacroCallbacks.CretanBullWaitHandler.active) {
            startCretanBullWait(cow);
        }
        updateCretanBullStationaryCounter(cow);
        if (DianaMacroCallbacks.CretanBullWaitHandler.counter >= 8) {
            DianaMacroCallbacks.CretanBullWaitHandler.INSTANCE.updateBullWait();
            return false;
        }
        return PathfindingEngine.INSTANCE.hasPathfindingEngine();
    }

    private static void startCretanBullWait(Cow cow) {
        NebulaChatLogger.logText("Cretan Bull is running around, going to his spot and waiting for him");
        FireVeilController.INSTANCE.stopIfRunning();
        DianaMacroCallbacks.CretanBullWaitHandler.selectedIndex = cow.getId();
        DianaMacroCallbacks.CretanBullWaitHandler.targetPosition = null;
        DianaMacroCallbacks.CretanBullWaitHandler.counter = 0;
        DianaMacroCallbacks.CretanBullWaitHandler.active = true;
        SpatialTarget spot = SpatialTargetFactory.fromVec3(cow.position());
        WalkSettings walkSettings = new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.5, 0.0, false, 111, null));
        Vec3 lookAt = cow.position().add(0.0, 1.0, 0.0);
        PathfindingEngine.Settings engineSettings = new PathfindingEngine.Settings(
            (Function1) str -> DianaMacroCallbacks.CretanBullWaitHandler.handleText((String) str),
            0.5,
            lookAt,
            walkSettings
        );
        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spot, null, engineSettings, null, 10, null);
    }

    private static void updateCretanBullStationaryCounter(Cow cow) {
        if (LagDetectorFeature.INSTANCE.isUiState()) {
            return;
        }
        Vec3 lastPos = DianaMacroCallbacks.CretanBullWaitHandler.targetPosition;
        if (lastPos == null) {
            DianaMacroCallbacks.CretanBullWaitHandler.targetPosition = cow.position();
            return;
        }
        if (WorldUtils.horizontalDistance(lastPos, cow.position()) <= 0.05) {
            DianaMacroCallbacks.CretanBullWaitHandler.counter++;
        } else {
            DianaMacroCallbacks.CretanBullWaitHandler.targetPosition = cow.position();
            DianaMacroCallbacks.CretanBullWaitHandler.counter = 0;
        }
    }

    public static final class ActiveAsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;

        public ActiveAsyncFetchCoroutine(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            if (MacroLifecycleManager.INSTANCE.getActiveMacro() == DianaMacroFeature.INSTANCE
                && !DianaMacroFeature.INSTANCE.isPaused()
                && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB) {
                LivingEntity nearbyMob = (LivingEntity) CollectionsKt.firstOrNull(DianaMacroFeature.INSTANCE.getItems());
                if (nearbyMob != null) {
                    DianaMacroFeature.setLivingEntity(nearbyMob);
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                    DianaMacroCallbacks.handleDianaMacroFeature(DianaMacroFeature.INSTANCE);
                    DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.COMBAT);
                    InputController.INSTANCE.releaseAllInputs();
                }
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ActiveAsyncFetchCoroutine(continuation);
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((ActiveAsyncFetchCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCoroutineScope((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
