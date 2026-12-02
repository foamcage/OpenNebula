package zip.nebula.client.feature.fishing;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.TrajectoryPolynomialFitter;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class PredictedHotspotOverlay {

    public static final PredictedHotspotOverlay INSTANCE = new PredictedHotspotOverlay();

    public static final Color MAGENTA_COLOR = Color.MAGENTA;

    public static final Color HIGHLIGHT_COLOR = new Color(90, 120, 255);

    public static final com.github.benmanes.caffeine.cache.Cache lookupCache = Caffeine.newBuilder().maximumSize(240L).expireAfterWrite(1L, TimeUnit.SECONDS).build();

    public static final TrajectoryPolynomialFitter particleFilter = new TrajectoryPolynomialFitter(3);

    public static Vec3 targetPosition;

    public static PredictedHotspotOverlay.HotspotMarker hotspotMarker;

    public static List items = CollectionsKt.emptyList();

    public static int counter;

    public static Instant lastTriggeredAt = System.INSTANCE.now();

    public static Instant activeLastTriggeredAt = System.INSTANCE.now();

    public static int activeCounter;

    public static final void handlePosition(Vec3 vec) {
        INSTANCE.executePredictedHotspotNative(vec);
    }

    public final void setPosition(Vec3 vec) {
        boolean flag;
        if (hotspotMarker != null) {
            PredictedHotspotOverlay.HotspotMarker hotspotMarker2 = hotspotMarker;
            flag = hotspotMarker2.isActive() && isPosition(hotspotMarker2.getTargetPosition(), vec);
        } else {
            flag = false;
        }
        if (flag) {
            hotspotMarker = null;
        }
        Iterable keys = lookupCache.asMap().keySet();
        Collection list = new ArrayList();
        for (Object item : keys) {
            Vec3 vec2 = (Vec3) item;
            if (isPosition(vec2, vec)) {
                list.add(item);
            }
        }
        keys = (List) list;
        for (Object item2 : keys) {
            Vec3 vec3 = (Vec3) item2;
            lookupCache.invalidate(vec3);
        }
        FrogglesHotspotTracker.INSTANCE.updateFrogglesHotspot();
    }

    private static final boolean isPosition(Vec3 vec, Vec3 vec2) {
        return vec2 == null || WorldUtils.horizontalDistance(vec, vec2) <= 12.0 && Math.abs(vec.y - vec2.y) <= 8.0;
    }

    public final Pair getPairValue() {
        Pair pair;
        if (hotspotMarker != null) {
            PredictedHotspotOverlay.HotspotMarker hotspotMarker2 = hotspotMarker;
            pair = TuplesKt.to(hotspotMarker2.getTargetPosition(), hotspotMarker2.getThreshold());
        } else {
            pair = null;
        }
        return pair;
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null && FishingMacroFeature.INSTANCE.getHighlightHotspotRings()) {
            if (hotspotMarker != null) {
                PredictedHotspotOverlay.HotspotMarker hotspotMarker2 = hotspotMarker;
                Vec3 targetPosition2 = hotspotMarker2.getTargetPosition();
                double threshold = (double) hotspotMarker2.getThreshold();
                Color color = hotspotMarker2.isActive() ? HIGHLIGHT_COLOR : MAGENTA_COLOR;
                WorldRender3D.handleWorldRenderAlt(WorldRender3D.INSTANCE, render3DEvent, targetPosition2, threshold, 0.2, color, false, 0, 32, null);
            }
            if (targetPosition != null) {
                Vec3 vec = targetPosition;
                if (MinecraftAccessor.getPlayer().position().distanceTo(vec) > 20.0) {
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, vec.add(0.0, 1.5, 0.0), Component.literal("\u00a7dPredicted Hotspot"), null, false, 0.0, false, 0.0F, null, 252, null);
                }
                WorldRender3D.handleWorldRenderAlt(WorldRender3D.INSTANCE, render3DEvent, vec, 3.0, 0.2, MAGENTA_COLOR, false, 0, 48, null);
            }
        }
    }

    public final boolean hasPredictedHotspot() {
        boolean flag = false;
        Pair pairValue = this.getPairValue();
        boolean matched;
        if (pairValue != null) {
            Pair pair = pairValue;
            Vec3 vec = (Vec3) pair.component1();
            float amount = ((Number) pair.component2()).floatValue();
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return false;
            }
            LocalPlayer player2 = player;
            if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.BACKWATER_BAYOU) {
                int x = player2.blockPosition().getX();
                if ((65 <= x) && (x < 68)) {
                    x = player2.blockPosition().getY();
                    if ((80 <= x) && (x < 84)) {
                        x = player2.blockPosition().getZ();
                        if ((2 <= x) && (x < 5)) {
                            return false;
                        }
                    }
                }
            }
            label83: {
                if (WorldUtils.horizontalDistance(player2.position(), vec) < (double) amount - 0.4) {
                    double value = vec.y - player2.position().y;
                    if (((-5.0 <= value) && (value <= 8.0)) && !RaycastUtil.INSTANCE.isMiss(RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, player2.position(), new Rotation(0.0F, 90.0F), 5.0, false, true, false, false, null, 232, null))) {
                        flag = true;
                        break label83;
                    }
                }
                flag = false;
            }
            matched = flag;
        } else {
            matched = false;
        }
        return matched;
    }

    private boolean shouldPredictedHotspot() {
        return this.shouldPredictedHotspotNow() && FishingMacroFeature.INSTANCE.getHotspotChangerTarget() != 1;
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        Packet packet = receive.getPacket();
        if (packet instanceof ClientboundLevelParticlesPacket) {
            ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = (packet instanceof ClientboundLevelParticlesPacket ? (ClientboundLevelParticlesPacket) packet : null);
            Vec3 vec = new Vec3(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ());
            if (this.canClientboundLevelParticlesPacketNow(clientboundLevelParticlesPacket)) {
                if (this.isPredictedHotspot()) {
                    lookupCache.put(vec, Unit.INSTANCE);
                }
            } else if (this.canClientboundLevelParticlesPacket(clientboundLevelParticlesPacket)) {
                NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> PredictedHotspotOverlay.handlePosition(vec)));
            } else {
                if (Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.FLAME) && clientboundLevelParticlesPacket.getCount() == 1 && clientboundLevelParticlesPacket.getMaxSpeed() == 0.0F && clientboundLevelParticlesPacket.isOverrideLimiter()) {
                    NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> PredictedHotspotOverlay.handlePositionNow(vec)));
                }
            }
        }
    }

    private final void executePredictedHotspotNative(Vec3 vec) {
        if (MinecraftAccessor.getLevel() == null) {
            return;
        }
        if (targetPosition != null && targetPosition.distanceTo(vec) <= 5.0) {
            this.updatePredictedHotspot();
        }
        if (hotspotMarker != null && this.canPosition(hotspotMarker.getTargetPosition(), vec)) {
            hotspotMarker = null;
        }
        List filteredItems = new ArrayList();
        for (Object item : items) {
            Vec3 pos = (Vec3) item;
            if (WorldUtils.horizontalDistance(pos, vec) > 9.0) {
                filteredItems.add(pos);
            }
        }
        items = filteredItems;
        List toInvalidate = new ArrayList();
        for (Object key : lookupCache.asMap().keySet()) {
            Vec3 pos = (Vec3) key;
            if (INSTANCE.canPosition(pos, vec)) {
                toInvalidate.add(pos);
            }
        }
        for (Object key : toInvalidate) {
            lookupCache.invalidate((Vec3) key);
        }
        FrogglesHotspotTracker.INSTANCE.updateFrogglesHotspot();
        FishingMacroFeature.INSTANCE.setText("Destroyed hotspot");
        FishingMacroFeature.INSTANCE.checkFishingMacroNative(vec, false);
    }

    private boolean canClientboundLevelParticlesPacket(ClientboundLevelParticlesPacket clientboundLevelParticlesPacket) {
        return !(!Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.CLOUD) && !Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.LARGE_SMOKE)) && (clientboundLevelParticlesPacket.getCount() == 5 && clientboundLevelParticlesPacket.getMaxSpeed() == 0.1F && clientboundLevelParticlesPacket.getXDist() == 0.5F && clientboundLevelParticlesPacket.getYDist() == 0.5F && clientboundLevelParticlesPacket.getZDist() == 0.5F);
    }

    private boolean shouldPredictedHotspotNow() {
        return MacroLifecycleManager.INSTANCE.hasState() && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE) && FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE);
    }

    public final boolean shouldPredictedHotspotSafe() {
        return counter >= 4;
    }

    public final void handlePosition(Vec3 vec, float floatVal, boolean flag) {
        hotspotMarker = new PredictedHotspotOverlay.HotspotMarker(vec, floatVal, flag);
        targetPosition = null;
    }

    private final Vec3 computePositionNative() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        }
        List points = CollectionsKt.toList(lookupCache.asMap().keySet());
        if (points.size() < 5) {
            return null;
        }
        Iterator it = points.iterator();
        Object closest = it.next();
        double minDist = ((Vec3) closest).distanceTo(player.position());
        while (it.hasNext()) {
            Object next = it.next();
            double dist = ((Vec3) next).distanceTo(player.position());
            if (Double.compare(minDist, dist) > 0) {
                closest = next;
                minDist = dist;
            }
        }
        Vec3 pass1 = this.resolvePosition((Vec3) closest, points);
        if (pass1 == null) {
            return null;
        }
        Vec3 pass2 = this.resolvePosition(pass1, points);
        if (pass2 == null) {
            return null;
        }
        int nearby = 0;
        for (Object item : points) {
            if (!(((Vec3) item).distanceTo(pass2) > 3.0)) {
                nearby++;
            }
        }
        return nearby >= 5 ? pass2 : null;
    }

    @Subscribe
    public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            Inventory inventory = player.getInventory();
            if (inventory != null) {
                ItemStack selectedItem = inventory.getSelectedItem();
                if (selectedItem != null) {
                    ItemStack stack = selectedItem;
                    if (!Objects.equals(SkyBlockItemUtils.resolveText(stack), "HOTSPOT_RADAR")) {
                        return;
                    }
                    Instant instant = System.INSTANCE.now();
                    if (KotlinStdlib.durationInWholeMillis(KotlinStdlib.instantMinus(instant, lastTriggeredAt)) >= 200L && KotlinStdlib.durationInWholeMillis(KotlinStdlib.instantMinus(instant, activeLastTriggeredAt)) >= 1000L) {
                        particleFilter.resetState();
                        activeLastTriggeredAt = instant;
                        return;
                    }
                    return;
                }
            }
        }
    }

    public final void updatePredictedHotspot() {
        targetPosition = null;
        hotspotMarker = null;
        particleFilter.resetState();
    }

    public static final void handlePositionNow(Vec3 vec) {
        INSTANCE.executePredictedHotspotNativeNow(vec);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        int idx = 0;
        Instant instant = System.INSTANCE.now();
        if (particleFilter.getCount() > 0 && KotlinStdlib.durationInWholeMillis(KotlinStdlib.instantMinus(instant, lastTriggeredAt)) > 1000L) {
            particleFilter.resetState();
        }
        if (KotlinStdlib.durationInWholeMillis(KotlinStdlib.instantMinus(instant, activeLastTriggeredAt)) > 10000L) {
            particleFilter.resetState();
        }
        if (!this.shouldPredictedHotspot()) {
            items = CollectionsKt.emptyList();
        } else {
            activeCounter++;
            if (activeCounter % 10 == 0) {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    label67: {
                        LocalPlayer player2 = player;
                        Vec3 vec = player2.position();
                        double value = 64.0;
                        AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
                        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                        items = SequencesKt.toList(SequencesKt.map(SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, PredictedHotspotOverlay.ActiveArmorStandFilter.INSTANCE), new PredictedHotspotOverlay.ArmorStandFilter(vec, value)), ((kotlin.jvm.functions.Function1) armorStand -> PredictedHotspotOverlay.canArmorStand((ArmorStand) armorStand))), ((kotlin.jvm.functions.Function1) armorStand -> PredictedHotspotOverlay.resolvePosition((ArmorStand) armorStand))));
                        vec = hotspotMarker != null ? hotspotMarker.getTargetPosition() : null;
                        if (vec != null && WorldUtils.horizontalDistance(vec, player2.position()) <= 32.0) {
                            Iterable iterable = items;
                            boolean flag;
                            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                                flag = true;
                            } else {
                                label86: {
                                    for (Object item : iterable) {
                                        Vec3 vec2 = (Vec3) item;
                                        if (WorldUtils.horizontalDistance(vec2, vec) <= 1.0) {
                                            flag = false;
                                            break label86;
                                        }
                                    }
                                    flag = true;
                                }
                            }
                            if (flag) {
                                idx = counter + 1;
                                break label67;
                            }
                        }
                        idx = 0;
                    }
                    counter = idx;
                }
            }
        }
    }

    private final void executePredictedHotspotNativeNow(Vec3 vec) {
        Instant now = System.INSTANCE.now();
        lastTriggeredAt = now;
        if (MinecraftAccessor.getLevel() == null || hotspotMarker != null) {
            return;
        }
        if (KotlinStdlib.durationInWholeMillis(KotlinStdlib.instantMinus(now, activeLastTriggeredAt)) > 1000L) {
            return;
        }
        Vec3 prev = particleFilter.getPosition();
        if (prev != null && prev.distanceTo(vec) > 3.0) {
            particleFilter.resetState();
        }
        particleFilter.applyPosition(vec);
        Vec3 predicted = particleFilter.predictLandingPosition();
        if (predicted != null) {
            targetPosition = predicted;
        }
    }

    public static final Vec3 resolvePosition(ArmorStand armorStand) {
        return armorStand.position();
    }

    public final PredictedHotspotOverlay.RadarSignalPacket getRadarSignalPacket() {
        Object player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            if (FishingMacroFeature.INSTANCE.getHotspotChangerTarget() == 1) {
                Vec3 vec = this.computePositionNative();
                if (vec == null) {
                    BlockPos blockPos = FrogglesHotspotTracker.INSTANCE.getBlockPos();
                    vec = blockPos != null ? WorldUtils.centerOf(blockPos) : null;
                }
                PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket;
                if (vec != null) {
                    Vec3 vec2 = vec;
                    radarSignalPacket = new PredictedHotspotOverlay.RadarSignalPacket(vec2, (byte) 1);
                } else {
                    radarSignalPacket = null;
                }
                return radarSignalPacket;
            } else {
                Iterable iterable = items;
                Iterator it = iterable.iterator();
                if (!it.hasNext()) {
                    player = null;
                } else {
                    Object obj = it.next();
                    if (!it.hasNext()) {
                        player = obj;
                    } else {
                        Vec3 vec3 = (Vec3) obj;
                        double horizDist = WorldUtils.horizontalDistance(vec3, player2.position());
                        do {
                            Object item = it.next();
                            Vec3 vec4 = (Vec3) item;
                            double horizDist2 = WorldUtils.horizontalDistance(vec4, player2.position());
                            if (Double.compare(horizDist, horizDist2) > 0) {
                                obj = item;
                                horizDist = horizDist2;
                            }
                        } while (it.hasNext());
                        player = obj;
                    }
                }
                Object vec5 = (player);
                PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket2;
                if ((Vec3)(player) != null) {
                    Vec3 vec6 = ((Vec3) vec5);
                    radarSignalPacket2 = new PredictedHotspotOverlay.RadarSignalPacket(vec6, (byte) 0);
                } else if (targetPosition != null) {
                    Vec3 vec7 = targetPosition;
                    radarSignalPacket2 = new PredictedHotspotOverlay.RadarSignalPacket(vec7, (byte) 2);
                } else {
                    radarSignalPacket2 = null;
                }
                return radarSignalPacket2;
            }
        }
    }

    private boolean canPosition(Vec3 vec, Vec3 vec2) {
        return WorldUtils.horizontalDistance(vec, vec2) <= 9.0 && Math.abs(vec.y - vec2.y) <= 3.0;
    }

    public static final boolean canArmorStand(ArmorStand armorStand) {
        return armorStand.tickCount >= 10 && Objects.equals(StringsKt.trim(NebulaRuntime.parseTextSecondary(armorStand.getName().getString())).toString(), "HOTSPOT");
    }

    private boolean canClientboundLevelParticlesPacketNow(ClientboundLevelParticlesPacket clientboundLevelParticlesPacket) {
        return Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.PORTAL) && (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.LOTUS_ATOLL || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE) && clientboundLevelParticlesPacket.getXDist() == 0.0F && clientboundLevelParticlesPacket.getYDist() == 0.0F && clientboundLevelParticlesPacket.getZDist() == 0.0F && clientboundLevelParticlesPacket.getMaxSpeed() == 0.25F && clientboundLevelParticlesPacket.getCount() == 5;
    }

    private boolean isPredictedHotspot() {
        return this.shouldPredictedHotspotNow() && FishingMacroFeature.INSTANCE.getHotspotChangerTarget() == 1;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updatePredictedHotspot();
        items = CollectionsKt.emptyList();
        lookupCache.invalidateAll();
    }

    private Vec3 resolvePosition(Vec3 vec, List list) {
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            Vec3 vec2 = (Vec3) item;
            if (vec2.distanceTo(vec) <= 3.0) {
                list2.add(item);
            }
        }
        List list3 = (List) list2;
        if (list3.isEmpty()) {
            return null;
        } else {
            iterable = list3;
            double value = 0.0;
            for (Object item2 : iterable) {
                Vec3 vec3 = (Vec3) item2;
                double x = vec3.x;
                value += x;
            }
            double value2 = value / (double) list3.size();
            iterable = list3;
            double value3 = value2;
            double value4 = 0.0;
            for (Object item3 : iterable) {
                Vec3 vec4 = (Vec3) item3;
                double y = vec4.y;
                value4 += y;
            }
            double value5 = value4 / (double) list3.size();
            iterable = list3;
            double value6 = value5;
            double value7 = 0.0;
            for (Object item4 : iterable) {
                Vec3 vec5 = (Vec3) item4;
                double z = vec5.z;
                value7 += z;
            }
            double value8 = value7 / (double) list3.size();
            return new Vec3(value3, value6, value8);
        }
    }

    public static final class HotspotMarker {

        public final Vec3 targetPosition;

        public final float threshold;

        public final boolean active;

        public HotspotMarker(Vec3 targetPosition2, float threshold2, boolean active2) {
            this.targetPosition = targetPosition2;
            this.threshold = threshold2;
            this.active = active2;
        }

        public final Vec3 getTargetPosition() {
            return this.targetPosition;
        }

        public final float getThreshold() {
            return this.threshold;
        }

        public final boolean isActive() {
            return this.active;
        }
    }

    public static final class ArmorStandFilter implements Function1 {

        public final Vec3 targetPosition;

        public final double threshold;

        public ArmorStandFilter(Vec3 targetPosition2, double threshold2) {
            this.targetPosition = targetPosition2;
            this.threshold = threshold2;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }

    public static final class RadarSignalPacket {

        public final Vec3 targetPosition;

        public final byte byteVal;


        public final Vec3 getTargetPosition() {
            return this.targetPosition;
        }

        public final byte getByteVal() {
            return this.byteVal;
        }

        public RadarSignalPacket(Vec3 targetPosition2, byte byteVal2) {
            this.targetPosition = targetPosition2;
            this.byteVal = byteVal2;
        }
    }

    public static final class ActiveArmorStandFilter implements Function1 {

        public static final PredictedHotspotOverlay.ActiveArmorStandFilter INSTANCE = new PredictedHotspotOverlay.ActiveArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }
}
