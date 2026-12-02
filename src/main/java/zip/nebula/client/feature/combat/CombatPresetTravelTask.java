package zip.nebula.client.feature.combat;

import java.util.HashMap;
import java.util.Objects;
import java.util.function.Predicate;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.combat.core.CombatEntityPredicate;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.RunRouteAction;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class CombatPresetTravelTask implements MacroTravelTask {
    private final NamedSettingOption routeOption;
    private final boolean reverse;
    private final String warpCommand;
    private final boolean waitCooldown;
    private Function0 arrivalCallback;

    public CombatPresetTravelTask(NamedSettingOption routeOption, boolean reverse, String warpCommand, boolean waitCooldown) {
        this.routeOption = routeOption;
        this.reverse = reverse;
        this.warpCommand = warpCommand;
        this.waitCooldown = waitCooldown;
    }

    public CombatPresetTravelTask(
        NamedSettingOption routeOption,
        boolean reverse,
        String warpCommand,
        boolean waitCooldown,
        int mask,
        DefaultConstructorMarker defaultMarker
    ) {
        this(
            routeOption,
            (mask & 2) == 0 && reverse,
            (mask & 4) != 0 ? null : warpCommand,
            (mask & 8) == 0 && waitCooldown
        );
    }

    public CombatPresetTravelTask(NamedSettingOption routeOption) {
        this(routeOption, false, null, false);
    }

    public CombatPresetTravelTask(NamedSettingOption routeOption, String warpCommand, boolean waitCooldown) {
        this(routeOption, false, warpCommand, waitCooldown);
    }

    @Override
    public void start(Function0 onDone, Function1 onFailed) {
        this.arrivalCallback = onDone;
        if (this.waitCooldown) {
            CombatMacroFeature.getCooldownTimer().reset();
        }
        ClientEventBus.processPayloadPrimary(this);
        new RunRouteAction(this.routeOption, this.reverse, this.warpCommand).start(
            (Function0) () -> {
                this.unregisterListener();
                onDone.invoke();
                return Unit.INSTANCE;
            },
            (Function1) err -> {
                this.unregisterListener();
                onFailed.invoke(err);
                return Unit.INSTANCE;
            }
        );
    }

    @Override
    public void cancel() {
        this.unregisterListener();
        RouteExecutor.INSTANCE.stopTask();
    }

    private void unregisterListener() {
        this.arrivalCallback = null;
        ClientEventBus.processPayload(this);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        Function0 callback = this.arrivalCallback;
        if (callback == null) {
            return;
        }
        CombatPreset preset = CombatMacroFeature.resolveEntry(CombatMacroFeature.INSTANCE);
        if (preset == null) {
            return;
        }
        boolean cooldownReady = !this.waitCooldown
            || CooldownTimer.hasElapsedWithDefaults(CombatMacroFeature.getCooldownTimer(), false, 1, null);
        if (cooldownReady
            && SkyBlockProfileTracker.INSTANCE.isAltActive()
            && SkyBlockProfileTracker.INSTANCE.isFallbackActive()
            && PathfindingMapCache.INSTANCE.isActive()
            && (Boolean) preset.getIsAtLocation().invoke()) {
            NebulaChatLogger.logText(CombatMacroFeature.INSTANCE.getMacroName(), "Arrived at preset location, cancelling return route");
            this.cancel();
            callback.invoke();
            return;
        }
        if (isDragonsNestGateClosed(preset)) {
            NebulaChatLogger.logText(CombatMacroFeature.INSTANCE.getMacroName(), "Dragon's Nest gate is closed, swapping lobbies");
            this.cancel();
            SkyblockMacroBase.swapLobbyWithDefaults(CombatMacroFeature.INSTANCE, null, null, null, 7, null);
        }
    }

    private static boolean isDragonsNestGateClosed(CombatPreset preset) {
        return Objects.equals(preset.getName(), "Zealot (Dragon's Nest)")
            && RouteExecutor.INSTANCE.isRunning()
            && MinecraftAccessor.getPlayer() != null
            && WorldUtils.horizontalBlockDistance(MinecraftAccessor.getPlayer().blockPosition(), CombatMacroFeature.getBlockPos()) < 20.0
            && MinecraftAccessor.getLevel() != null
            && !MinecraftAccessor.getLevel().getBlockState(CombatMacroFeature.getBlockPos()).isAir();
    }

    public static final class UnclaimedTargetFilter extends CombatEntityPredicate {
        public UnclaimedTargetFilter(CombatPreset preset, HashMap<?, ?> claimedMap, HashMap<?, ?> unreachableMap, Predicate<LivingEntity> filter) {
            super(
                LivingEntity.class,
                64.0,
                entity -> !claimedMap.containsKey(entity) && !unreachableMap.containsKey(entity) && filter.test((LivingEntity) entity),
                preset.getAdditionalCost()
            );
        }

        public UnclaimedTargetFilter(CombatPreset preset, HashMap<?, ?> claimedMap, HashMap<?, ?> unreachableMap) {
            this(preset, claimedMap, unreachableMap, preset.getEntityFilter());
        }
    }
}
