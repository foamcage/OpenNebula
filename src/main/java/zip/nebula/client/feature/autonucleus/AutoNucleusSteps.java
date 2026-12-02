package zip.nebula.client.feature.autonucleus;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsRegion;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.setup.NucleusInteractionHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusItemHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteValidator;
import zip.nebula.client.feature.autonucleus.setup.NucleusTargetWalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskStep;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.skyblock.menu.BackpackStorageTask;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AutoNucleusSteps {

    private AutoNucleusSteps() {
    }

    public static final class BalIsnState extends NucleusTargetWalkStep {

        public final NucleusRouteValidator theTripBack;
        public final Integer count;

        public BalIsnState(NucleusRouteValidator theTripBack, Integer count, String stepName, Function0 action) {
            super(stepName, action);
            this.theTripBack = theTripBack;
            this.count = count;
        }

        @Override
        public void onStepStart() {
            this.getTargetNavigator().processItems(
                (List) this.getTargetsProvider().invoke(),
                (Function0) () -> BalIsnState.resolveEntry(this),
                (Function1) reason -> BalIsnState.resolveBalIsn(this, this.theTripBack, this.count, (String) reason)
            );
        }

        public static final Unit resolveEntry(BalIsnState step) {
            step.completeStep();
            return Unit.INSTANCE;
        }

        public static final Unit resolveBalIsn(
            BalIsnState step,
            NucleusRouteValidator validator,
            Integer resumeAfterIndex,
            String reason
        ) {
            if (!Objects.equals(reason, "Bal isn't up yet.")) {
                step.failStep(reason);
                return Unit.INSTANCE;
            }
            AutoNucleusFeature.setSecondaryActive(true);
            CrystalZoneState resumeAfterZone = (CrystalZoneState) validator.getStateList().get(resumeAfterIndex);
            NebulaChatLogger.logText(
                AutoNucleusFeature.INSTANCE.getMacroName(),
                "Leaving Khazad-d\u00fbm with Bal away, back after " + resumeAfterZone.getZone().getLabel()
            );
            step.completeStep();
            return Unit.INSTANCE;
        }
    }

    public static final class FollowRouteStep extends NucleusTaskStep {

        public final RouteBase routeBase;
        public final Function0 callback;

        public FollowRouteStep(RouteBase routeBase, Function0 callback) {
            super("Following " + KotlinStringUtils.substringAfterLast(routeBase.getDisplayName(), '/'));
            this.routeBase = routeBase;
            this.callback = callback;
        }

        @Override
        public void onStepStart() {
            if ((Boolean) this.callback.invoke()) {
                this.completeStep();
                return;
            }
            RouteExecutor.INSTANCE.processTarget();
            NamedSettingOption targetRoute = this.routeBase;
            boolean isWarpRoute = this.routeBase instanceof WarpRoute;
            Runnable onComplete = () -> FollowRouteStep.updateFollowRoute(this);
            Runnable onFail = () -> FollowRouteStep.updateRecordedRoute(this);
            RouteExecutor.INSTANCE.processTarget(
                targetRoute,
                new RouteExecutor.RouteExecutorSettings(false, isWarpRoute, onComplete, onFail)
            );
        }

        @Override
        public void tickStep() {
            if ((Boolean) this.callback.invoke()) {
                NebulaChatLogger.logText(this.getStepName(), "There already, " + this.describeProgress());
                this.completeStep();
            }
        }

        @Override
        public String describeProgress() {
            if (!RouteExecutor.INSTANCE.isRunning()) {
                return "executor idle";
            }
            int current = RouteExecutor.INSTANCE.getCount() + 1;
            int total = RouteExecutor.INSTANCE.getRouteData().getWaypoints().size();
            return "waypoint " + current + "/" + total;
        }

        @Override
        public void onStepStop() {
            RouteExecutor.INSTANCE.stopIfRunning();
        }

        public static final void updateFollowRoute(FollowRouteStep step) {
            step.completeStep();
        }

        public static final void updateRecordedRoute(FollowRouteStep step) {
            String shortName = KotlinStringUtils.substringAfterLast(step.routeBase.getDisplayName(), '/');
            step.failStep("The recorded route " + shortName + " failed.");
        }
    }

    public static final class WarpToNucleusStep extends NucleusTaskStep {

        public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);

        public final CooldownTimer timeoutDuration = NucleusInteractionHelper.createCooldownTimerDefault(
            DurationKt.toDuration(3, DurationUnit.SECONDS),
            0L,
            2,
            null
        );
        public int count;

        public WarpToNucleusStep() {
            super("Warping to the Nucleus");
        }

        @Override
        public void onStepStart() {
            if (isPlayerInNucleus()) {
                this.completeStep();
            }
        }

        private static boolean isPlayerInNucleus() {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return false;
            }
            Vec3 playerPos = player.position();
            if (playerPos == null) {
                return false;
            }
            return CrystalHollowsRegion.CompanionHandler.matchesContext(
                CrystalHollowsRegion.Companion,
                playerPos,
                0.0,
                2,
                null
            );
        }

        @Override
        public void tickStep() {
            Vec3 warpSpot = Vec3.atBottomCenterOf(CrystalHollowsRegion.Companion.getBlockPos());
            boolean nearWarp = NucleusInteractionHelper.distanceToPlayerBridge(warpSpot) < 3.0;
            if (nearWarp && MinecraftAccessor.getPlayer().onGround()) {
                this.completeStep();
            } else if (KotlinStdlib.durationCompare(this.getElapsedDuration(), TIMEOUT_DURATION) > 0) {
                this.failStep("Couldn't warp to the Nucleus.");
            } else if (!nearWarp && this.timeoutDuration.hasElapsed(true)) {
                this.count++;
                NebulaChatLogger.valueWithDefaults("/warp nucleus", false, 2, null);
            }
        }

        @Override
        public String describeProgress() {
            Vec3 warpSpot = Vec3.atBottomCenterOf(CrystalHollowsRegion.Companion.getBlockPos());
            double distance = NucleusInteractionHelper.distanceToPlayerBridge(warpSpot);
            String formattedDistance = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, distance, 0, 1, null);
            return "sent " + this.count + " times, " + formattedDistance + " from the warp";
        }

        @Override
        public void onChatMessage(String str) {
            if (str.startsWith("You haven't unlocked this fast travel destination")) {
                this.abortStepWithReset("Unlock /warp nucleus with the Crystal Nucleus Travel Scroll.");
            }
        }
    }

    public static final class NucleusStorageRestockStep extends NucleusTaskStep {

        public static final long TIMEOUT_DURATION = DurationKt.toDuration(20, DurationUnit.SECONDS);

        public final List items;
        public List secondaryItems;

        public NucleusStorageRestockStep(List items) {
            super("Getting supplies from storage");
            this.items = items;
            this.secondaryItems = CollectionsKt.emptyList();
        }

        @Override
        public String getStatusLabel() {
            if (this.secondaryItems.isEmpty()) {
                return this.getStepName();
            }
            String names = KotlinStdlib.joinToString(
                this.secondaryItems,
                null,
                null,
                null,
                0,
                null,
                (Function1) entry -> NucleusStorageRestockStep.resolveText((BackpackStorageTask.ActionEntry) entry),
                31
            );
            return "Getting the " + names + " from storage";
        }

        @Override
        public void onStepStart() {
            List<BackpackStorageTask.ActionEntry> requestedActions = this.collectRequestedActions();
            if (requestedActions.isEmpty()) {
                this.completeStep();
                return;
            }
            if (BackpackStorageTask.INSTANCE.isRunning()) {
                NebulaChatLogger.logText(
                    this.getStepName(),
                    "The stasher is busy with something else, going on without storage"
                );
                this.completeStep();
                return;
            }
            this.secondaryItems = requestedActions;
            String summary = KotlinStdlib.joinToString(
                requestedActions,
                null,
                null,
                null,
                0,
                null,
                (Function1) entry -> NucleusStorageRestockStep.resolveTextSecondary((BackpackStorageTask.ActionEntry) entry),
                31
            );
            NebulaChatLogger.logText(this.getStepName(), "Taking " + summary);
            BackpackStorageTask.INSTANCE.processItems(
                CollectionsKt.emptyList(),
                requestedActions,
                new BackpackStorageTask.PrimaryActionEntry(
                    (Function0) () -> NucleusStorageRestockStep.completeNucleusStorage(this),
                    (Function1) reason -> NucleusStorageRestockStep.resolveStasherGave(this, (String) reason)
                )
            );
        }

        private List<BackpackStorageTask.ActionEntry> collectRequestedActions() {
            List<BackpackStorageTask.ActionEntry> actions = new ArrayList<>();
            for (Object item : this.items) {
                BackpackStorageTask.ActionEntry entry = toActionEntry((NucleusItemHelper.StateSnapshot) item);
                if (entry != null) {
                    actions.add(entry);
                }
            }
            return actions;
        }

        private static BackpackStorageTask.ActionEntry toActionEntry(NucleusItemHelper.StateSnapshot snapshot) {
            if (!(Boolean) snapshot.getCallback().invoke()) {
                return null;
            }
            StoragePageKey pageKey = StoragePresetsFeature.INSTANCE.resolvePageKeyForFunction(snapshot.getHandler());
            return pageKey != null
                ? new BackpackStorageTask.ActionEntry(snapshot.getText(), pageKey, snapshot.getHandler())
                : null;
        }

        private void updateSecondaryItems() {
            this.secondaryItems = CollectionsKt.emptyList();
            for (Object item : this.items) {
                NucleusItemHelper.StateSnapshot snapshot = (NucleusItemHelper.StateSnapshot) item;
                boolean stillNeeded = (Boolean) snapshot.getCallback().invoke();
                if (stillNeeded && StoragePresetsFeature.INSTANCE.resolvePageKeyForFunction(snapshot.getHandler()) != null) {
                    NebulaChatLogger.logText(
                        this.getStepName(),
                        "The " + snapshot.getText() + " didn't come out of storage"
                    );
                }
            }
            this.completeStep();
        }

        @Override
        public void tickStep() {
            if (!this.secondaryItems.isEmpty() && KotlinStdlib.durationCompare(this.getElapsedDuration(), TIMEOUT_DURATION) >= 0) {
                NebulaChatLogger.logText(this.getStepName(), "Storage took too long, going on without the rest");
                this.completeStep();
            }
        }

        @Override
        public String describeProgress() {
            String names = KotlinStdlib.joinToString(
                this.secondaryItems,
                null,
                null,
                null,
                0,
                null,
                (Function1) entry -> NucleusStorageRestockStep.resolveTextAlt((BackpackStorageTask.ActionEntry) entry),
                31
            );
            return "taking " + names + ", stasher running " + BackpackStorageTask.INSTANCE.isRunning();
        }

        @Override
        public void onStepStop() {
            if (!this.secondaryItems.isEmpty()) {
                BackpackStorageTask.INSTANCE.stopIfRunning();
            }
        }

        public static final CharSequence resolveText(BackpackStorageTask.ActionEntry actionEntry) {
            return actionEntry.getText();
        }

        public static final CharSequence resolveTextSecondary(BackpackStorageTask.ActionEntry actionEntry) {
            return "the " + actionEntry.getText() + " out of " + actionEntry.getStoragePage().getDisplayName();
        }

        public static final Unit resolveStasherGave(NucleusStorageRestockStep step, String str) {
            NebulaChatLogger.logText(step.getStepName(), "The stasher gave up: " + str);
            step.updateSecondaryItems();
            return Unit.INSTANCE;
        }

        public static final CharSequence resolveTextAlt(BackpackStorageTask.ActionEntry actionEntry) {
            return actionEntry.getText();
        }

        public static final void updateNucleusStorage(NucleusStorageRestockStep step) {
            step.updateSecondaryItems();
        }

        private static Unit completeNucleusStorage(NucleusStorageRestockStep step) {
            step.updateSecondaryItems();
            return Unit.INSTANCE;
        }
    }
}
