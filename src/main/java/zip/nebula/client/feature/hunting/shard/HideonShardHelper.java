package zip.nebula.client.feature.hunting.shard;

import androidx.compose.runtime.Composer;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.hunting.HideonShardFeature;
import zip.nebula.client.feature.hunting.HuntingAntiStuck;
import zip.nebula.client.feature.hunting.hud.ShardCaptureTracker;
import zip.nebula.client.feature.hunting.hud.ShardMacroHudCard;
import zip.nebula.client.feature.routes.RemoteRouteFetcher;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class HideonShardHelper {
    private HideonShardHelper() {
    }

    public static void handleChatReceive(HideonShardFeature self, ChatEvent.Receive receive) {
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (ShardCaptureTracker.checkAntiStuck(message, self)) {
            return;
        }
        if (ShardCaptureTracker.recordNamedIfMatched(message, self.getHideonleaf(), HideonShardFeature.shardsStat)) {
            if (HideonShardFeature.entry != null) {
                HideonShardFeature.ENTRIES_BY_KEY.remove(HideonShardFeature.entry.getKey());
            }
            return;
        }
        if (message.startsWith(self.getHideonleaf() + " lost the fight")
            && HideonShardFeature.macroState == HideonShardFeature.MacroState.COMBAT) {
            BlockPos failedPos = HideonShardFeature.entry != null ? HideonShardFeature.entry.getKey() : null;
            if (failedPos != null) {
                HideonShardFeature.ENTRIES_BY_KEY.remove(failedPos);
            }
            HideonShardFeature.shulker = null;
            HideonShardFeature.entry = null;
            RotationController.INSTANCE.stopIfRunning();
            self.releaseRotationHandle();
            HideonShardFeature.TRACKED_SET.clear();
            if (failedPos != null) {
                HideonShardFeature.TRACKED_SET.add(failedPos);
            }
            self.transitionToState(HideonShardFeature.MacroState.SEARCHING);
        }
    }

    public static void tickClientStart(
        HideonShardFeature self,
        SkyBlockProfileTracker.Stage targetIsland,
        long routeId,
        boolean fixShulkerHeight
    ) {
        if (SkyBlockMenuHelper.INSTANCE.getTextAlt() != null) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            return;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != targetIsland
            || !SkyBlockProfileTracker.INSTANCE.isFallbackActive()) {
            return;
        }
        if (HideonShardFeature.label == null) {
            RemoteRouteFetcher.INSTANCE.fetchRouteAsync(
                routeId,
                (Function1) payload -> HideonShardFeature.handleTextSafe((String) payload)
            );
            return;
        }
        clampActiveShulkerBoxHeight(fixShulkerHeight);
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || HuntingAntiStuck.INSTANCE.isReady()) {
            return;
        }
        switch (HideonShardFeature.macroState) {
            case SEARCHING -> HideonShardStateController.tickSearchingState(self, player);
            case APPROACHING -> HideonShardStateController.tickApproachingState(self, player);
            case WAITING -> HideonShardStateController.tickWaitingState(self, player);
            case COMBAT -> HideonShardStateController.tickCombatState(self, player);
            case RETREATING -> {
            }
        }
    }

    public static void advanceRoamWaypoint(HideonShardFeature self, boolean countFullCycle) {
        HideonShardFeature.activeTargetPos = null;
        if (countFullCycle) {
            HideonShardFeature.counter++;
            if (HideonShardFeature.counter >= HideonShardFeature.items.size()) {
                NebulaChatLogger.logText(
                    self.getMacroName(),
                    "No " + self.getHideonleaf() + " found, swapping lobby"
                );
                SkyblockMacroBase.swapLobbyWithDefaults(
                    self,
                    SkyBlockProfileTracker.Stage.HUB,
                    null,
                    null,
                    6,
                    null
                );
                return;
            }
        }
        HideonShardFeature.selectedIndex = (HideonShardFeature.selectedIndex + 1) % HideonShardFeature.items.size();
    }

    public static boolean equipFishingNetIfPresent() {
        Integer netSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "FISHING_NET" });
        if (netSlot == null) {
            return false;
        }
        HotbarSlotStack.invokeWithDefaults(
            HotbarSlotStack.INSTANCE,
            netSlot.intValue(),
            "hideonshard-fishingnet",
            null,
            4,
            null
        );
        return true;
    }

    public static void loadDecodedRoute(String jsonPayload) {
        HideonShardStateController.DecodedRoute decoded = HideonShardStateController.decodeRoutePayload(jsonPayload);
        if (decoded != null) {
            HideonShardFeature.label = jsonPayload;
            HideonShardFeature.entriesByKey = decoded.spots();
            HideonShardFeature.items = decoded.searchWaypoints();
        }
    }

    public static boolean isSpotWithinFiveBlocks(Entry<BlockPos, BlockPos> spotEntry) {
        Vec3 pos = MinecraftAccessor.getPlayer().position();
        return spotEntry.getKey().distToCenterSqr(pos) < 25.0
            || spotEntry.getValue().distToCenterSqr(pos) < 25.0;
    }

    public static void approachSpot(
        HideonShardFeature self,
        Entry<BlockPos, BlockPos> spotEntry,
        boolean walkOnly
    ) {
        NebulaChatLogger.logText(self.getMacroName(), "Approaching");
        BlockPos spotPos = spotEntry.getKey();
        if (!walkOnly
            && self.getTravelConfig().isState()
            && !Objects.equals(HideonShardFeature.targetPos, spotPos)
            && HideonShardStateController.tryEtherwarpNearSpot(
                self,
                spotPos,
                reason -> onEtherwarpNearSpotFailed(self, spotPos.below(), reason),
                self::equipFishingNetIfPresent
            )) {
            return;
        }
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            null,
            (Function1) reason -> handleApproachFailure(self, walkOnly, spotEntry, (String) reason),
            null,
            0.0,
            null,
            null,
            0.0,
            false,
            0L,
            null,
            null,
            null,
            null,
            null,
            HuntingAntiStuck.INSTANCE.resolveContextForEnabled(self.isSwapLobbyOnOutOfMana()),
            null,
            !walkOnly,
            49149,
            null
        );
        SpatialTarget target = SpatialTargetFactory.fromBlockPos(spotPos);
        if (walkOnly) {
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE, target, null, settings, null, 10, null
            );
        } else {
            PathfindingEngine.handlePathfindingEngineExtra(
                PathfindingEngine.INSTANCE, target, self.getTravelConfig(), settings, null, 8, null
            );
        }
    }

    private static Unit onEtherwarpNearSpotFailed(HideonShardFeature self, BlockPos belowPos, String reason) {
        self.equipFishingNetIfPresent();
        if (self.isSwapLobbyOnOutOfMana() && HuntingAntiStuck.INSTANCE.isNotEnough(reason, self)) {
            return Unit.INSTANCE;
        }
        NebulaChatLogger.logText(
            self.getMacroName(),
            "Etherwarp failed to " + belowPos + " (" + reason + "), going on with a trip"
        );
        if (!Objects.equals(reason, "Not enough mana")) {
            HuntingAntiStuck.INSTANCE.updateState();
        }
        return Unit.INSTANCE;
    }

    private static Unit handleApproachFailure(
        HideonShardFeature self,
        boolean walkOnly,
        Entry<BlockPos, BlockPos> spotEntry,
        String reason
    ) {
        if (walkOnly) {
            NebulaChatLogger.logText(
                self.getMacroName(),
                "No walk to " + spotEntry.getKey() + " (" + reason + "), approaching with the Travel Modes"
            );
            approachSpot(self, spotEntry, false);
            return Unit.INSTANCE;
        }
        if (HuntingAntiStuck.INSTANCE.isNotEnough(reason, self)) {
            return Unit.INSTANCE;
        }
        HideonShardFeature.TRACKED_SET.add(spotEntry.getKey());
        HideonShardFeature.entry = null;
        self.transitionToState(HideonShardFeature.MacroState.SEARCHING);
        HuntingAntiStuck.INSTANCE.updateState();
        return Unit.INSTANCE;
    }

    public static void clampActiveShulkerBoxHeight(boolean fixShulkerHeight) {
        if (fixShulkerHeight && HideonShardFeature.shulker != null) {
            Shulker activeShulker = HideonShardFeature.shulker;
            activeShulker.setBoundingBox(
                new AABB(
                    activeShulker.getX() - 0.5,
                    activeShulker.getY(),
                    activeShulker.getZ() - 0.5,
                    activeShulker.getX() + 0.5,
                    activeShulker.getY() + 1.0,
                    activeShulker.getZ() + 0.5
                )
            );
        }
    }

    public static boolean handleEnable(HideonShardFeature self, long routeId) {
        self.transitionToState(HideonShardFeature.MacroState.SEARCHING);
        HideonShardFeature.timeoutTimer.setBaseDuration(DurationKt.toDuration(160, DurationUnit.MILLISECONDS));
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ItemStack headItem = player != null ? player.getItemBySlot(EquipmentSlot.HEAD) : null;
        if (!Objects.equals(headItem != null ? SkyBlockItemUtils.resolveText(headItem) : null, "COW_HEAD")) {
            NebulaChatLogger.processTextPrimary(
                self.getMacroName(),
                "It's recommended to wear a Cow Head as your helmet to prevent levitation from shulker bullets."
            );
        }
        if (!self.equipFishingNetIfPresent()) {
            NebulaChatLogger.processTextPrimary(
                self.getMacroName(),
                "It's recommended to use a Fishing Net to catch bullets more easily."
            );
        }
        String cached = RemoteRouteFetcher.INSTANCE.getCachedRoute(routeId);
        if (cached != null) {
            loadDecodedRoute(cached);
        }
        return true;
    }

    public static void resetTransientState(HideonShardFeature self) {
        HuntingAntiStuck.INSTANCE.resetState();
        self.transitionToState(HideonShardFeature.MacroState.SEARCHING);
        HideonShardFeature.shulker = null;
        HideonShardFeature.shulkerBullet = null;
        HideonShardFeature.entry = null;
        HideonShardFeature.TRACKED_SET.clear();
        HideonShardFeature.ENTRIES_BY_KEY.clear();
        HideonShardFeature.selectedIndex = -1;
        HideonShardFeature.counter = 0;
        HideonShardFeature.activeTargetPos = null;
        HideonShardFeature.targetPos = null;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        self.releaseRotationHandle();
    }

    public static void handleDisable(HideonShardFeature self, long routeId) {
        self.resetTransientState();
        RemoteRouteFetcher.INSTANCE.cacheRoutePayload(routeId, HideonShardFeature.label);
        HideonShardFeature.label = null;
        HideonShardFeature.entriesByKey = MapsKt.emptyMap();
        HideonShardFeature.items = CollectionsKt.emptyList();
    }

    public static NamedSettingOption resolveReturnLocation(int shardType, SkyBlockProfileTracker.Stage island) {
        BlockPos waitPos = shardType == 0
            ? new BlockPos(-548, 108, -23)
            : new BlockPos(-720, 93, 141);
        WaitForPositionWaypoint wp = new WaitForPositionWaypoint(
            waitPos,
            2.0,
            DurationKt.toDuration(10, DurationUnit.SECONDS)
        );
        return new IslandRoute("Default", island, CollectionsKt.listOf(wp));
    }

    public static Unit renderHideonHud(Composer composer, int idx, long accentColor) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            HideonShardFeature feature = HideonShardFeature.INSTANCE;
            String shardName = feature.getHideonleaf();
            String icon = Objects.equals(shardName, "Hideonleaf")
                ? "green_shulker_box.png"
                : "yellow_shulker_box.png";
            ShardMacroHudCard.renderShardCard(
                shardName + " Shard Macro",
                icon,
                feature.getText(),
                accentColor,
                null,
                false,
                feature.getShardsStat(),
                feature.getSessionStats(),
                composer,
                0
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
