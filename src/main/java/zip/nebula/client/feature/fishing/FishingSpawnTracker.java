package zip.nebula.client.feature.fishing;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket.AttributeSnapshot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.PacketEvents.PostPacketProcessEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.feature.fishing.mechanics.FishingSpawnEvaluator;
import zip.nebula.client.feature.fishing.mechanics.FishingSpawnModels.PendingCocoon;
import zip.nebula.client.feature.fishing.mechanics.FishingSpawnModels.PendingSpawn;
import zip.nebula.client.feature.fishing.mechanics.FishingSpawnModels.SplitParent;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;

public final class FishingSpawnTracker {

    private static final Regex COCOON_CHAT_REGEX = new Regex("CAUGHT! You cocooned an? (.+)!");

    public static final FishingSpawnTracker INSTANCE = new FishingSpawnTracker();
    public static final Map<Integer, PendingSpawn> ENTRIES_BY_KEY = new LinkedHashMap<>();
    public static final Map<Integer, SplitParent> ACTIVE_ENTRIES_BY_KEY = new LinkedHashMap<>();
    public static final List<PendingCocoon> ITEMS = new ArrayList<>();
    public static final Set<Integer> TRACKED_SET = new LinkedHashSet<>();
    public static int selectedIndex = -1;
    public static boolean active;

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        if (Objects.equals(stopped.getMacro(), FishingMacroFeature.INSTANCE)) {
            this.resetFishingSpawn();
        }
    }

    public final void setFishingSpawn(int hookId) {
        if (selectedIndex == hookId) {
            return;
        }
        ENTRIES_BY_KEY.entrySet().removeIf(entry -> entry.getValue().isFromLocalReel());
        selectedIndex = hookId;
        active = false;
    }

    public final void resetFishingSpawn() {
        ENTRIES_BY_KEY.clear();
        ACTIVE_ENTRIES_BY_KEY.clear();
        ITEMS.clear();
        TRACKED_SET.clear();
        selectedIndex = -1;
        active = false;
    }

    public final boolean shouldFishingSpawn() {
        return selectedIndex != -1;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        long expireWindow = DurationKt.toDuration(3, DurationUnit.SECONDS);
        boolean timedOut = selectedIndex != -1
            && KotlinStdlib.durationCompare(
                KotlinStdlib.instantMinus(System.INSTANCE.now(), FishingMacroFeature.INSTANCE.getCurrentLastTriggeredAt()),
                expireWindow
            ) > 0;
        if (active || timedOut) {
            selectedIndex = -1;
            active = false;
        }
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        Packet packet = post.getPacket();
        switch (packet) {
            case ClientboundEntityEventPacket eventPacket -> handleEntityEventPacket(eventPacket);
            case ClientboundSetEntityDataPacket dataPacket -> handleEntityDataPacket(dataPacket);
            case ClientboundUpdateAttributesPacket attrPacket -> handleUpdateAttributesPacket(attrPacket);
            case ClientboundRemoveEntitiesPacket removePacket -> handleRemoveEntitiesPacket(removePacket);
            case null, default -> {}
        }
    }

    private void handleEntityEventPacket(ClientboundEntityEventPacket packet) {
        if (!isFishingMacroRunningUnpaused() || packet.getEventId() != 3) {
            return;
        }
        Entity entity = packet.getEntity(MinecraftAccessor.getLevel());
        if (entity instanceof LivingEntity living) {
            this.setLivingEntity(living);
        }
    }

    private void handleEntityDataPacket(ClientboundSetEntityDataPacket packet) {
        if (!isFishingMacroRunningUnpaused()) {
            return;
        }
        ClientLevel level = MinecraftAccessor.getLevel();
        Entity entity = level != null ? level.getEntity(packet.id()) : null;
        if (entity instanceof LivingEntity living) {
            this.setLivingEntity(living);
        }
    }

    private void handleUpdateAttributesPacket(ClientboundUpdateAttributesPacket packet) {
        PendingSpawn pending = ENTRIES_BY_KEY.get(packet.getEntityId());
        if (pending == null || !MobHeadTextureUtil.matchesEntityAlt(pending.getEntity())) {
            return;
        }
        for (AttributeSnapshot snapshot : packet.getValues()) {
            if (Objects.equals(snapshot.attribute(), Attributes.MAX_HEALTH)) {
                pending.setAttributePackets(pending.getAttributePackets() + 1);
                break;
            }
        }
    }

    private void handleRemoveEntitiesPacket(ClientboundRemoveEntitiesPacket packet) {
        if (!MacroLifecycleManager.INSTANCE.hasState()
            || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)) {
            return;
        }
        if (packet.getEntityIds().contains(selectedIndex)) {
            active = true;
        }
        TRACKED_SET.addAll(packet.getEntityIds());
    }

    @Subscribe
    public final void onPostPacketProcessEvent(PostPacketProcessEvent postPacketProcessEvent) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        boolean macroActive = MacroLifecycleManager.INSTANCE.hasState()
            && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), macro);
        if (!macroActive || macro.isPaused() || macro.isFishingMode(FishingMacroFeature.FishingMode.TROPHY)) {
            if (macroActive && !TRACKED_SET.isEmpty()) {
                SeaCreatureCombatManager.INSTANCE.setTrackedSet(TRACKED_SET);
            }
            this.resetFishingSpawn();
            return;
        }
        long splitExpire = DurationKt.toDuration(1, DurationUnit.SECONDS);
        ACTIVE_ENTRIES_BY_KEY.values().removeIf(
            sp -> KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), sp.getDiedAt()), splitExpire) > 0
        );
        long cocoonExpire = DurationKt.toDuration(15, DurationUnit.SECONDS);
        ITEMS.removeIf(
            pc -> KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), pc.getCreatedAt()), cocoonExpire) > 0
        );
        FishingSpawnEvaluator.matchUnpositionedCocoons(ENTRIES_BY_KEY, ITEMS);
        FishingSpawnEvaluator.resolveCocoonRespawns(ENTRIES_BY_KEY, ITEMS);
        FishingSpawnEvaluator.processSplitSpawns(ENTRIES_BY_KEY, ACTIVE_ENTRIES_BY_KEY);
        FishingSpawnEvaluator.processLocalReelSpawns(ENTRIES_BY_KEY);
        FishingSpawnEvaluator.processAmbientSpawns(ENTRIES_BY_KEY, ACTIVE_ENTRIES_BY_KEY);
        if (!TRACKED_SET.isEmpty()) {
            SeaCreatureCombatManager.INSTANCE.setTrackedSet(TRACKED_SET);
        }
        ENTRIES_BY_KEY.entrySet().removeIf(FishingSpawnTracker::shouldPurgePendingEntry);
        TRACKED_SET.clear();
    }

    private static boolean shouldPurgePendingEntry(Map.Entry<Integer, PendingSpawn> entry) {
        PendingSpawn spawn = entry.getValue();
        return TRACKED_SET.contains(entry.getKey())
            || !MobHeadTextureUtil.matchesEntityAlt(spawn.getEntity())
            || (!spawn.isFromLocalReel() && spawn.getEntity().tickCount > 10);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (!isFishingMacroRunningUnpaused()) {
            return;
        }
        String text = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        MatchResult match = COCOON_CHAT_REGEX.matchEntire(text);
        if (match == null) {
            return;
        }
        List<String> groups = match.getGroupValues();
        if (groups.size() <= 1) {
            return;
        }
        String mobName = groups.get(1);
        List<Vec3> positions = new ArrayList<>();
        for (LivingEntity target : SeaCreatureCombatManager.INSTANCE.getItems()) {
            if (Objects.equals(SeaCreatureCombatManager.INSTANCE.formatText(target), mobName)) {
                positions.add(target.position());
            }
        }
        if (!positions.isEmpty()) {
            ITEMS.add(new PendingCocoon(mobName, positions, System.INSTANCE.now()));
        }
    }

    public final void setLivingEntity(LivingEntity entity) {
        if (!(entity instanceof AbstractCubeMob cube) || (cube.getHealth() > 0.0F && cube.deathTime == 0)) {
            return;
        }
        if (!isFishingMacroRunningUnpaused()) {
            return;
        }
        boolean trackedInCombat = false;
        for (LivingEntity tracked : SeaCreatureCombatManager.INSTANCE.getItems()) {
            if (tracked == entity) {
                trackedInCombat = true;
                break;
            }
        }
        if (trackedInCombat) {
            ACTIVE_ENTRIES_BY_KEY.putIfAbsent(
                cube.getId(),
                new SplitParent(cube.getClass(), cube.getSize(), cube.position(), System.INSTANCE.now())
            );
        }
    }

    @Subscribe
    public final void onEntityTrackEvent(EntityTrackEvent entityTrackEvent) {
        if (!(entityTrackEvent.getEntity() instanceof LivingEntity living)) {
            return;
        }
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (!isFishingMacroRunningUnpaused() || macro.isFishingMode(FishingMacroFeature.FishingMode.TROPHY)) {
            return;
        }
        if (living.position().distanceTo(MinecraftAccessor.getPlayer().position()) > 25.0) {
            return;
        }
        Vec3 ownBobberPos = macro.getActiveTargetPosition();
        boolean nearOtherHook = isNearAnyRemotePlayerHook(living);
        boolean fromLocalReel = isFromLocalBobber(living, ownBobberPos, nearOtherHook);
        PendingSpawn pending = new PendingSpawn(living, living.position(), fromLocalReel);
        ENTRIES_BY_KEY.put(living.getId(), pending);
        macro.setText(
            "Fishing spawn " + living + ", localReel=" + pending.isFromLocalReel()
                + ", nearOtherHook=" + nearOtherHook + ", bobberId=" + selectedIndex + ", bobber=" + ownBobberPos
        );
    }

    private static boolean isNearAnyRemotePlayerHook(LivingEntity entity) {
        for (Object obj : KotlinResultUtils.iterable(MobHeadTextureUtil.getSequence())) {
            if (obj instanceof RemotePlayer rp && rp.fishing != null) {
                FishingHook hook = rp.fishing;
                if (WorldUtils.horizontalDistance(hook.position(), entity.position()) <= 0.25) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isFromLocalBobber(LivingEntity entity, Vec3 ownBobberPos, boolean nearOtherHook) {
        if (selectedIndex == -1 || ownBobberPos == null || nearOtherHook) {
            return false;
        }
        if (WorldUtils.horizontalDistance(entity.position(), ownBobberPos) > 0.25) {
            return false;
        }
        double dy = entity.getY() - ownBobberPos.y;
        return dy >= -2.0 && dy <= 4.0;
    }

    private static boolean isFishingMacroRunningUnpaused() {
        return MacroLifecycleManager.INSTANCE.hasState()
            && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
            && !FishingMacroFeature.INSTANCE.isPaused();
    }
}
