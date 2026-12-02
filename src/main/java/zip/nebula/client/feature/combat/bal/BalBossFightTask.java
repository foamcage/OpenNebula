package zip.nebula.client.feature.combat.bal;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.autonucleus.crystal.CrystalChamberDetector;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver;
import zip.nebula.client.feature.mining.HeatManagementTask;
import zip.nebula.client.feature.slayer.VoidgloomSummonController;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BalBossFightTask extends SubTaskBase {
    public static final BalBossFightTask INSTANCE = new BalBossFightTask();
    public static final List<SubTaskBase> ITEMS = CollectionsKt.listOf(ArrowQuiverRefillTask.INSTANCE, HeatManagementTask.INSTANCE);
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);
    public static final Regex BAL_BITS_REGEX = new Regex("^You gained \\+\\d+ Bits for killing Bal!$");
    public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(FightPhase.WALKING);

    public static long lastTimestamp;
    public static long activeLastTimestamp;
    public static Settings settings;
    public static CrystalChamberDetector.ChamberBox activeMagmaCubeFilter;
    public static BlockPos targetPos;
    public static boolean active;
    public static boolean currentActive;
    public static BlockPos activeTargetPos;
    public static BlockPos currentTargetPos;
    public static boolean primaryActive;
    public static boolean secondaryActive;
    public static int counter;
    public static long currentLastTimestamp;
    public static boolean cachedActive;
    public static long primaryLastTimestamp;
    public static boolean nextActive;
    public static LivingEntity livingEntity;
    public static boolean pendingActive;
    public static boolean targetActive;
    public static int activeCounter;
    public static boolean latestActive;
    public static boolean previousActive;
    public static int currentCounter;
    public static int primaryCounter;
    public static long secondaryLastTimestamp;
    public static Function0 actionCallback;
    public static long cachedLastTimestamp;
    public static long nextLastTimestamp;
    public static Vec3 targetPosition;
    public static RotationHandle rotationHandle;
    public static int secondaryCounter;
    public static long pendingLastTimestamp;

    public void handleResult(Unit unit, Settings nextSettings) {
        this.stopTask();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        Inventory inventory = player.getInventory();
        if (inventory == null) {
            return;
        }
        ItemStack bowStack = inventory.getItem(nextSettings.getShortbowSlot());
        if (bowStack == null) {
            return;
        }
        if (!ShortbowEtherwarpSolver.COMPANION.isShortbow(bowStack)) {
            Function1 failCallback = nextSettings.getFailCallback();
            if (failCallback != null) {
                failCallback.invoke("Put a shortbow in slot " + (nextSettings.getShortbowSlot() + 1) + ".");
            }
            return;
        }
        settings = nextSettings;
        this.setRunning(true);
        this.setFightPhase(FightPhase.WALKING);
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.handleResult((Unit) obj, (Settings) obj2);
    }

    @Override
    public List<SubTaskBase> getActiveListeners() {
        return ITEMS;
    }

    @Override
    public void stopTask() {
        super.stopTask();
        this.stopFireVeilForCurrentTarget();
        if (primaryActive) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        if (secondaryActive) {
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null
            );
        }
        secondaryActive = false;
        if (currentActive) {
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 111, null
            );
        }
        currentActive = false;
        active = false;
        if (settings != null) {
            HotbarSlotStack.INSTANCE.applyText(settings.getOwner());
        }
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
        settings = null;
        this.setRunning(false);
        activeMagmaCubeFilter = null;
        targetPos = null;
        currentTargetPos = null;
        primaryActive = false;
        counter = 0;
        primaryCounter = 0;
        cachedActive = false;
        primaryLastTimestamp = 0L;
        nextActive = false;
        livingEntity = null;
        pendingActive = false;
        targetActive = false;
        activeCounter = 0;
        actionCallback = null;
        lastTimestamp = 0L;
        this.setFightPhase(FightPhase.WALKING);
    }

    public final String getText() {
        return BalArenaScanner.formatDiagnostics(this);
    }

    public final long getActiveLastTimestamp() {
        return activeLastTimestamp;
    }

    public final boolean shouldBossFight() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        BlockPos pos = player.blockPosition();
        if (pos == null) {
            return false;
        }
        CrystalChamberDetector.ChamberBox chamberBox = CrystalChamberDetector.INSTANCE.findNearestChamber(pos, 16);
        return chamberBox != null && BalArenaScanner.isStandingOnPedestal(chamberBox);
    }

    public final int getBossFight() {
        return BalArenaScanner.findLargestAliveCubeSize();
    }

    public final Long getBossFightNow() {
        long remaining = 27000L - (System.currentTimeMillis() - nextLastTimestamp);
        return remaining > 0L && nextLastTimestamp > cachedLastTimestamp ? remaining : null;
    }

    public final FightPhase getFightPhase() {
        State state = mutableState;
        return (FightPhase) state.getValue();
    }

    public void setFightPhase(FightPhase phase) {
        mutableState.setValue(phase);
    }

    public void enterWaitingPhase() {
        this.setFightPhase(FightPhase.WAITING);
        rotationHandle = null;
        currentLastTimestamp = System.currentTimeMillis();
        lastTimestamp = 0L;
    }

    public void checkMaintenanceOrWait() {
        Settings current = settings;
        if (current != null && !BalCombatController.triggerMaintenanceIfNeeded(this, current)) {
            this.enterWaitingPhase();
        }
    }

    public void stopFireVeilForCurrentTarget() {
        if (!FireVeilController.INSTANCE.isRunning()) {
            return;
        }
        CombatTarget target = FireVeilController.INSTANCE.getFB();
        if ((target != null ? target.getTargetEntity() : null) == livingEntity) {
            FireVeilController.INSTANCE.stopTask();
        }
    }

    public void failWithReason(String reason) {
        Function1 callback = settings != null ? settings.getFailCallback() : null;
        this.stopTask();
        if (callback != null) {
            callback.invoke(reason);
        }
    }

    public void walkToPos(BlockPos pos, double tolerance) {
        primaryActive = true;
        WalkSettings walkSettings = new WalkSettings(PathfindingEngine.SneakPolicy.NEAR_END);
        PathfindingEngine.Settings engineSettings = new PathfindingEngine.Settings(
            () -> primaryActive = false,
            (Function1) err -> {
                primaryActive = false;
                this.failWithReason("Couldn't walk there: " + err);
                return Unit.INSTANCE;
            },
            tolerance,
            TIMEOUT_DURATION,
            walkSettings
        );
        boolean onPedestal = activeMagmaCubeFilter != null && BalArenaScanner.isStandingOnPedestal(activeMagmaCubeFilter);
        MacroTravelSettings travel = (!onPedestal && settings != null) ? settings.getTravel() : null;
        if (travel != null) {
            PathfindingEngine.handlePathfindingEngineExtra(
                PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos), travel, engineSettings, null, 8, null
            );
        } else {
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos), null, engineSettings, null, 10, null
            );
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent event) {
        latestActive = false;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String text = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        MatchResult cooldownMatch = (this.getFightPhase() == FightPhase.CLOAKING && previousActive)
            ? VoidgloomSummonController.INSTANCE.getMATCH_PATTERN().matchEntire(text)
            : null;
        if (text.contains("Creeper Veil Activated!")) {
            latestActive = true;
        } else if (text.contains("Creeper Veil De-activated!")) {
            latestActive = false;
            secondaryLastTimestamp = System.currentTimeMillis() + 10000L;
        } else if (cooldownMatch != null) {
            long seconds = Long.parseLong((String) cooldownMatch.getGroupValues().get(1));
            secondaryLastTimestamp = System.currentTimeMillis() + seconds * 1000L;
            currentCounter = 3;
            primaryCounter = counter;
        } else if (BAL_BITS_REGEX.matches(text) || Objects.equals(text, "The boss looks weak and tired and retreats into the lava...")) {
            cachedLastTimestamp = System.currentTimeMillis();
            NebulaChatLogger.logText("Bal", "Bal defeated (hit this fight: " + cachedActive + ")");
            if (this.isRunning()) {
                BalCombatController.onDefeatOrSinkTriggered(this);
            }
        } else if (Objects.equals(text, "The ground starts to shake and the lava bubbles...")) {
            nextLastTimestamp = System.currentTimeMillis();
            cachedActive = false;
            if (this.isRunning()) {
                currentLastTimestamp = nextLastTimestamp;
            }
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        Settings current = settings;
        if (current == null || MinecraftAccessor.getPlayer() == null) {
            return;
        }
        counter++;
        this.applyPedestalInputOverrides();
        switch (this.getFightPhase()) {
            case WALKING -> BalCombatController.tickWalkingPhase(this);
            case COOLING -> {
                if (!ArrowQuiverRefillTask.INSTANCE.isRunning() && !HeatManagementTask.INSTANCE.isRunning()) {
                    this.enterWaitingPhase();
                }
            }
            case WAITING -> BalCombatController.tickWaitingPhase(this, current);
            case SHOOTING -> {
                if (BalArenaScanner.isKnockedOffPedestal()) {
                    BalCombatController.recoverFromKnockoff(this, current);
                } else {
                    BalCombatController.tickShootingPhase(this, current);
                }
            }
            case RECOVERING -> this.tickRecoveringPhase();
            case CLOAKING -> BalCombatController.tickCloakingPhase(current);
        }
    }

    private void applyPedestalInputOverrides() {
        boolean sneakOnPedestal = this.getFightPhase() != FightPhase.WALKING && this.getFightPhase() != FightPhase.RECOVERING;
        if (sneakOnPedestal || secondaryActive) {
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE,
                null, null, null, null, null,
                sneakOnPedestal ? Boolean.TRUE : null,
                null, 95, null
            );
        }
        secondaryActive = sneakOnPedestal;

        boolean jumpWhileShooting = this.getFightPhase() == FightPhase.SHOOTING && active;
        if (jumpWhileShooting || currentActive) {
            MovementController.OverrideClientInput.setOverridesDefault(
                MovementController.OverrideClientInput.INSTANCE,
                null, null, null, null,
                jumpWhileShooting ? Boolean.TRUE : null,
                null, null, 111, null
            );
        }
        currentActive = jumpWhileShooting;
    }

    private void tickRecoveringPhase() {
        if (!Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Khazad-d\u00fbm")) {
            this.setFightPhase(FightPhase.WALKING);
            return;
        }
        if (counter % 60 != 0) {
            return;
        }
        int attempt = activeCounter++;
        if (attempt >= 3) {
            this.failWithReason("Couldn't warp out of Khazad-d\u00fbm to reset Bal.");
        } else {
            NebulaChatLogger.valueWithDefaults("/warp nucleus", false, 2, null);
        }
    }

    public record Settings(
        int shortbowSlot,
        String owner,
        HeatManagementTask.Settings heat,
        MacroTravelSettings travel,
        boolean witherCloak,
        ArrowQuiverRefillTask.Settings arrows,
        boolean endOnSink,
        Runnable callback,
        Function1 failCallback
    ) {
        public Settings(
            int shortbowSlot,
            String owner,
            HeatManagementTask.Settings heat,
            MacroTravelSettings travel,
            boolean witherCloak,
            ArrowQuiverRefillTask.Settings arrows,
            boolean endOnSink,
            Runnable callback,
            Function1 failCallback,
            int mask,
            DefaultConstructorMarker defaultMarker
        ) {
            this(
                shortbowSlot,
                owner,
                (mask & 4) != 0 ? null : heat,
                (mask & 8) != 0 ? null : travel,
                (mask & 16) == 0 && witherCloak,
                (mask & 32) != 0 ? null : arrows,
                (mask & 64) == 0 && endOnSink,
                (mask & 128) != 0 ? null : callback,
                (mask & 256) != 0 ? null : failCallback
            );
        }

        public Settings(
            int shortbowSlot,
            String owner,
            HeatManagementTask.Settings heat,
            boolean witherCloak,
            ArrowQuiverRefillTask.Settings arrows,
            Runnable callback,
            Function1 failCallback
        ) {
            this(shortbowSlot, owner, heat, null, witherCloak, arrows, false, callback, failCallback);
        }

        public Settings(
            int shortbowSlot,
            String owner,
            MacroTravelSettings travel,
            boolean witherCloak,
            ArrowQuiverRefillTask.Settings arrows,
            boolean endOnSink,
            Runnable callback,
            Function1 failCallback
        ) {
            this(shortbowSlot, owner, null, travel, witherCloak, arrows, endOnSink, callback, failCallback);
        }

        public int getShortbowSlot() {
            return this.shortbowSlot;
        }

        public String getOwner() {
            return this.owner;
        }

        public HeatManagementTask.Settings getHeat() {
            return this.heat;
        }

        public MacroTravelSettings getTravel() {
            return this.travel;
        }

        public boolean isWitherCloak() {
            return this.witherCloak;
        }

        public ArrowQuiverRefillTask.Settings getArrows() {
            return this.arrows;
        }

        public boolean isEndOnSink() {
            return this.endOnSink;
        }

        public Runnable getCallback() {
            return this.callback;
        }

        public Function1 getFailCallback() {
            return this.failCallback;
        }
    }

    public enum FightPhase {
        WALKING("Walking to the spot"),
        WAITING("Waiting for Bal"),
        SHOOTING("Shooting"),
        COOLING("Cooling down"),
        RECOVERING("Bal is stuck, warping out and coming back"),
        CLOAKING("Using the Wither Cloak");

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
        private final String label;

        FightPhase(String label) {
            this.label = label;
        }

        public final String getLabel() {
            return this.label;
        }
    }
}
