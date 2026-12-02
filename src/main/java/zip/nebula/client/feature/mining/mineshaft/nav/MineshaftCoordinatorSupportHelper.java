package zip.nebula.client.feature.mining.mineshaft.nav;

import java.awt.Color;
import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonObjectBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.debug.MineshaftCaptureFeature;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatHelper;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobFact;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobThreatEvaluator;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftHotbarHelper;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftRecord;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftTourContext;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepOutcome;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.module.mining.MineshaftModule;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

@SuppressWarnings({"rawtypes", "unchecked"})
final class MineshaftCoordinatorSupportHelper {

    private MineshaftCoordinatorSupportHelper() {
    }

    static void notifyVanguardAlert(MineshaftCoordinatorFeature feature, String message) {
        NebulaChatLogger.processTextPrimary("Mineshaft", message);
        if (EnterMineshaftsFeature.INSTANCE.getVanguardAlert()) {
            ScreenTitleManager.showTitleDefault(
                    ScreenTitleManager.INSTANCE,
                    feature,
                    "Vanguard Mineshaft!",
                    ScreenTitleManager.TitlePosition.ABOVE,
                    100,
                    0.0F,
                    new Color(80, 120, 255).getRGB(),
                    true,
                    null,
                    144,
                    null);
            DesktopNotificationService.INSTANCE.processText("Mineshaft", message);
            NebulaTelemetryClient.INSTANCE.sendTelemetryPayload(
                    "MINESHAFT_VANGUARD",
                    new JsonObjectBuilder().build());
        }
    }

    static MineshaftStepOutcome tickAscensionRopeEquip(MineshaftCoordinatorFeature.AscensionRopeEquipStep step) {
        ShaftFacts shaftFacts = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
        long tick = shaftFacts.getTick();
        if (shaftFacts.getRopesHotbar() > 0) {
            return MineshaftStepOutcome.DONE;
        }
        MineshaftStepOutcome callbackOutcome = checkEquipCallbackFlag(step, tick);
        if (callbackOutcome != null) {
            return callbackOutcome;
        }
        if (step.enabled) {
            return tick - step.timestamp < 200L
                    ? MineshaftStepOutcome.RUNNING
                    : step.failEquip("couldn't move the rope");
        }
        if (!InteractionChecks.isNoScreenOpen()) {
            step.secondaryCount++;
            return step.secondaryCount >= 200
                    ? step.failEquip("a screen stayed open")
                    : MineshaftStepOutcome.RUNNING;
        }
        if (shaftFacts.getRopesInventory() <= 0) {
            return step.failEquip("no Ascension Rope");
        }
        startRopeInventoryMove(step, tick);
        return MineshaftStepOutcome.RUNNING;
    }

    private static MineshaftStepOutcome checkEquipCallbackFlag(
            MineshaftCoordinatorFeature.AscensionRopeEquipStep step,
            long tick) {
        if (Objects.equals(step.flag, Boolean.TRUE)) {
            step.enabled = false;
            long waitStart = step.secondaryTimestamp != null ? step.secondaryTimestamp : tick;
            step.secondaryTimestamp = waitStart;
            return tick - waitStart >= 40L
                    ? step.failEquip("couldn't move the rope")
                    : MineshaftStepOutcome.RUNNING;
        }
        if (Objects.equals(step.flag, Boolean.FALSE)) {
            step.enabled = false;
            if (InteractionChecks.isNoScreenOpen()) {
                return step.failEquip("couldn't move the rope");
            }
            step.flag = null;
        }
        return null;
    }

    private static void startRopeInventoryMove(
            MineshaftCoordinatorFeature.AscensionRopeEquipStep step,
            long tick) {
        int targetSlot = MineshaftHotbarHelper.resolveCount();
        int requestId = ++step.count;
        step.enabled = true;
        step.timestamp = tick;
        InventoryTaskManager.invokeWithDefaults(
                InventoryTaskManager.INSTANCE,
                new InventoryTaskManager.Contract.ById(new String[]{"ASCENSION_ROPE"}),
                targetSlot,
                0,
                false,
                boolVal -> MineshaftCoordinatorFeature.AscensionRopeEquipStep.resolveCount(
                        requestId,
                        step,
                        (Boolean) boolVal),
                12,
                null);
    }

    static void writeRunLog(ShaftRecord shaftRecord) {
        if (!MineshaftCaptureFeature.INSTANCE.getEnabled() || MineshaftCaptureFeature.INSTANCE.hasRequiredRole()) {
            return;
        }
        String fileName = "mineshaft_runs.jsonl";
        Object encodedResult;
        try {
            Json json = NebulaRuntime.getJSON();
            json.getSerializersModule();
            String jsonText = json.encodeToJsonElement(ShaftRecord.COMPANION.createSerializer(), shaftRecord).toString();
            encodedResult = KotlinResultUtils.of(jsonText);
        } catch (Throwable throwable) {
            encodedResult = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        Throwable ex = KotlinResultUtils.exceptionOrNull(encodedResult);
        if (ex != null) {
            NebulaChatLogger.logText("Mineshaft", "Couldn't encode the record for " + fileName + ": " + ex);
            return;
        }
        File targetFile = FilesKt.resolve(MineshaftModule.INSTANCE.getConfigManager().getBaseDir(), fileName);
        CoroutineUtils.launch(
                NebulaRuntime.getCLIENT_SCOPE(),
                new MineshaftLogWriteTask(targetFile, true, (String) encodedResult + "\n", null));
    }

    static void evaluateDefendStopMobs(ShaftFacts shaftFacts, MineshaftRunState runState) {
        int evaluatedCount = 0;
        for (MineshaftMobFact mob : (Iterable<MineshaftMobFact>) shaftFacts.getMobs()) {
            if (!isEligibleThreatMob(mob, shaftFacts, runState)) {
                continue;
            }
            MineshaftTourContext mobState = runState.getOrCreateMobState(mob.getId());
            boolean directlyEngaged = (mob.getReach() <= 3.0 && mob.isClearLine())
                    || MineshaftMobThreatEvaluator.INSTANCE.hasRecentHitOrRecordedAggro(
                            mob,
                            runState,
                            shaftFacts.getTick());
            if (directlyEngaged) {
                mobState.setEnabled(false);
            } else if (evaluatedCount < 1 && needsDefendStopRecheck(mobState, shaftFacts.getPlayer(), mob.getSpot())) {
                if (probeDefendStopCell(mob, mobState, shaftFacts.getPlayer())) {
                    evaluatedCount++;
                }
            }
        }
    }

    private static boolean isEligibleThreatMob(
            MineshaftMobFact mob,
            ShaftFacts shaftFacts,
            MineshaftRunState runState) {
        return mob.isTracked()
                && MineshaftMobThreatEvaluator.INSTANCE.isDefendableMobType(mob.getKind())
                && mob.getReach() <= 11.0
                && MineshaftMobThreatEvaluator.INSTANCE.isImmediateThreat(mob, shaftFacts.getTick())
                && MineshaftMobThreatEvaluator.INSTANCE.isEligibleToEngage(mob, runState, shaftFacts.getTick());
    }

    private static boolean needsDefendStopRecheck(
            MineshaftTourContext mobState,
            ShaftPoint playerSpot,
            ShaftPoint mobSpot) {
        ShaftPoint prevPlayer = mobState.getWaypointSpot();
        ShaftPoint prevMob = mobState.getPrimaryWaypointSpot();
        return prevPlayer == null
                || prevMob == null
                || prevPlayer.distanceTo(playerSpot) >= 3.0
                || prevMob.distanceTo(mobSpot) >= 3.0;
    }

    private static boolean probeDefendStopCell(
            MineshaftMobFact mob,
            MineshaftTourContext mobState,
            ShaftPoint playerSpot) {
        LivingEntity entity = MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(mob.getId());
        if (entity == null) {
            return false;
        }
        Pair result = MineshaftCombatHelper.COMPANION.resolveNoCell(
                entity.getBoundingBox(),
                8.0,
                new HashSet(),
                4000);
        Pair standPair = (Pair) result.component1();
        String failWhy = (String) result.component2();
        mobState.setWaypointSpot(playerSpot);
        mobState.setPrimaryWaypointSpot(mob.getSpot());
        mobState.setEnabled(standPair == null);
        if (standPair == null) {
            double reachDist = NebulaRuntime.computeDistance(mob.getReach(), 1);
            NebulaChatLogger.logText(
                    "Mineshaft",
                    "Defend: no stop for " + mob.getText() + " at " + reachDist + ", " + failWhy + " from here");
        }
        return true;
    }

    static void invalidateNearbyDefendWaypoints(BlockPos changedPos, MineshaftRunState runState) {
        ShaftPoint changedPoint = new ShaftPoint(
                (double) changedPos.getX() + 0.5,
                (double) changedPos.getY(),
                (double) changedPos.getZ() + 0.5);
        for (MineshaftTourContext ctx : (Iterable<MineshaftTourContext>) runState.getMobInteractionMap().values()) {
            ShaftPoint playerSpot = ctx.getWaypointSpot();
            ShaftPoint mobSpot = ctx.getPrimaryWaypointSpot();
            if (playerSpot != null
                    && mobSpot != null
                    && (playerSpot.distanceTo(changedPoint) <= 10.0 || mobSpot.distanceTo(changedPoint) <= 10.0)) {
                ctx.setWaypointSpot(null);
                ctx.setPrimaryWaypointSpot(null);
            }
        }
    }

    static final class MineshaftLogWriteTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public Object receiver;
        public final File file;
        public final boolean enabled;
        public final String text;

        MineshaftLogWriteTask(File file2, boolean enabled2, String text2, Continuation continuation) {
            super(2, continuation);
            this.file = file2;
            this.enabled = enabled2;
            this.text = text2;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            Object writeOutcome;
            try {
                this.file.getParentFile().mkdirs();
                if (this.enabled) {
                    KotlinReflectBridge.FilesKt_appendText$default(this.file, this.text, null, 2, null);
                } else {
                    KotlinStdlib.writeText(this.file, this.text, null, 2);
                }
                writeOutcome = KotlinResultUtils.of(Unit.INSTANCE);
            } catch (Throwable throwable) {
                writeOutcome = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            Throwable ex = KotlinResultUtils.exceptionOrNull(writeOutcome);
            if (ex != null) {
                File failedFile = this.file;
                MinecraftAccessor.getInstance().execute(
                        () -> NebulaChatLogger.logText(
                                "Mineshaft",
                                "Couldn't write " + failedFile.getName() + ": " + ex));
            }
            return Unit.INSTANCE;
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            MineshaftLogWriteTask task = new MineshaftLogWriteTask(this.file, this.enabled, this.text, continuation);
            task.receiver = obj;
            return task;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((MineshaftLogWriteTask) this.create((CoroutineScope) obj, (Continuation) obj2))
                    .invokeSuspend(Unit.INSTANCE);
        }
    }
}
