package zip.nebula.client.feature.fishing;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
public final class SeaCreatureSpotCache {

    public static final SeaCreatureSpotCache INSTANCE = new SeaCreatureSpotCache();

    public static final com.github.benmanes.caffeine.cache.Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(500L, TimeUnit.MILLISECONDS).build();

    public static final com.github.benmanes.caffeine.cache.Cache activeLookupCache = Caffeine.newBuilder().expireAfterWrite(1L, TimeUnit.SECONDS).build();

    private final List collectItemsNative(List list) {
        if (list.size() < 16) {
            return Collections.emptyList();
        }
        Iterator it = list.iterator();
        BlockPos first = (BlockPos) it.next();
        int minX = first.getX();
        int maxX = first.getX();
        int minZ = first.getZ();
        int maxZ = first.getZ();
        int maxY = first.getY();
        while (it.hasNext()) {
            BlockPos p = (BlockPos) it.next();
            int x = p.getX();
            int y = p.getY();
            int z = p.getZ();
            if (x < minX) minX = x;
            if (x > maxX) maxX = x;
            if (z < minZ) minZ = z;
            if (z > maxZ) maxZ = z;
            if (y > maxY) maxY = y;
        }
        List<BlockPos> result = new ArrayList<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(new BlockPos((minX + maxX) / 2, maxY, (minZ + maxZ) / 2));
        while (!queue.isEmpty()) {
            BlockPos cur = queue.removeFirst();
            BlockPos[] neighbors = new BlockPos[] {
                new BlockPos(cur.getX() + 1, cur.getY(), cur.getZ()),
                new BlockPos(cur.getX() - 1, cur.getY(), cur.getZ()),
                new BlockPos(cur.getX(), cur.getY(), cur.getZ() + 1),
                new BlockPos(cur.getX(), cur.getY(), cur.getZ() - 1)
            };
            for (BlockPos next : neighbors) {
                if (!result.contains(next) && !list.contains(next)) {
                    int nx = next.getX();
                    int nz = next.getZ();
                    if (nx >= minX && nx <= maxX && nz >= minZ && nz <= maxZ) {
                        result.add(next);
                        queue.add(next);
                    }
                }
            }
        }
        return result;
    }

    public final List getItems() {
        Iterable keys = activeLookupCache.asMap().keySet();
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(keys, 10));
        for (Object item : keys) {
            BlockPos pos = (BlockPos) item;
            list.add(SpatialRegion.FACTORY.sphereAroundBlock(pos, 2.0));
        }
        return (List) list;
    }

public final boolean isSpotCache() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE && activeLookupCache.estimatedSize() >= 16L) {
            Iterable keys = activeLookupCache.asMap().keySet();
            boolean flag;
            if (keys instanceof Collection && ((Collection) keys).isEmpty()) {
                flag = false;
            } else {
                label50: {
                    for (Object item : keys) {
                        BlockPos pos = (BlockPos) item;
                        if (WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), WorldUtils.centerOf(pos)) <= 1.5) {
                            flag = true;
                            break label50;
                        }
                    }
                    flag = false;
                }
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (MinecraftAccessor.getLevel() != null && receive.getPacket() instanceof ClientboundLevelParticlesPacket) {
                if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE) {
                    Packet packet = receive.getPacket();
                    if (Objects.equals(((ClientboundLevelParticlesPacket) packet).getParticle().getType(), ParticleTypes.CLOUD) && ((ClientboundLevelParticlesPacket) packet).getCount() == 2) {
                        Vec3 vec = new Vec3(((ClientboundLevelParticlesPacket) packet).getX(), ((ClientboundLevelParticlesPacket) packet).getY(), ((ClientboundLevelParticlesPacket) packet).getZ());
                        if (!(player2.position().distanceTo(vec) > 16.0)) {
                            lookupCache.put(vec, Unit.INSTANCE);
                            ConcurrentMap concurrentMap = lookupCache.asMap();
                            if (!concurrentMap.isEmpty()) {
                                int idx = 0;
                                for (Vec3 vec2 : ((Iterable<Vec3>)(concurrentMap.keySet()))) {
                                    if (WorldUtils.horizontalDistance(vec2, vec) < 3.0 && vec2.y == vec.y) {
                                        idx++;
                                    }
                                }
                                if (idx >= 5) {
                                    activeLookupCache.put(BlockPos.containing(vec), Unit.INSTANCE);
                                }
                            }
                            if (activeLookupCache.estimatedSize() >= 16L) {
                                Iterable iterable = this.collectItemsNative(CollectionsKt.toList(activeLookupCache.asMap().keySet()));
                                for (Object item : iterable) {
                                    BlockPos pos = (BlockPos) item;
                                    activeLookupCache.put(pos, Unit.INSTANCE);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public final BlockPos getBlockPos() {
        boolean flag = false;
        Object player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            List list = CollectionsKt.toList(activeLookupCache.asMap().keySet());
            if (!list.isEmpty() && list.size() >= 16) {
                List list2 = new ArrayList();
                for (int i = -8; i < 9; i++) {
                    for (int j = -2; j < 3; j++) {
                        for (int k = -8; k < 9; k++) {
                            BlockPos pos = player2.blockPosition().offset(i, j, k);
                            list2.add(pos);
                        }
                    }
                }
                Iterable iterable = list2;
                Collection list3 = new ArrayList();
                for (Object item : iterable) {
                    BlockPos pos2 = (BlockPos) item;
                    Iterable iterable2 = list;
                    boolean matched;
                    if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                        matched = true;
                    } else {
                        Iterator it = iterable2.iterator();
                        matched = true;
                        while (it.hasNext()) {
                            Object obj = it.next();
                            BlockPos pos3 = (BlockPos) obj;
                            if (pos2.getX() == pos3.getX() && pos2.getZ() == pos3.getZ()) {
                                matched = false;
                                break;
                            }
                        }
                    }
                    label133: {
                        if (matched && WorldUtils.getBlockStateOrCached(pos2).isRedstoneConductor(MinecraftAccessor.getLevel(), pos2) && WorldUtils.getBlockStateOrCached(pos2.above()).isAir() && WorldUtils.getBlockStateOrCached(pos2.above(2)).isAir()) {
                            iterable2 = lookupCache.asMap().keySet();
                            boolean matched2;
                            if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                                matched2 = true;
                            } else {
                                label170: {
                                    for (Object item2 : iterable2) {
                                        Vec3 vec = (Vec3) item2;
                                        if (!(WorldUtils.horizontalDistance(vec, WorldUtils.centerOf(pos2)) > 0.8)) {
                                            matched2 = false;
                                            break label170;
                                        }
                                    }
                                    matched2 = true;
                                }
                            }
                            if (matched2) {
                                flag = true;
                                break label133;
                            }
                        }
                        flag = false;
                    }
                    if (flag) {
                        list3.add(item);
                    }
                }
                iterable = (List) list3;
                Iterator it2 = iterable.iterator();
                if (!it2.hasNext()) {
                    player = null;
                } else {
                    Object item3 = it2.next();
                    if (!it2.hasNext()) {
                        player = item3;
                    } else {
                        BlockPos pos4 = (BlockPos) item3;
                        double value = WorldUtils.distanceFromCorner(pos4, player2.position());
                        do {
                            Object item4 = it2.next();
                            BlockPos pos5 = (BlockPos) item4;
                            double value2 = WorldUtils.distanceFromCorner(pos5, player2.position());
                            if (Double.compare(value, value2) > 0) {
                                item3 = item4;
                                value = value2;
                            }
                        } while (it2.hasNext());
                        player = item3;
                    }
                }
                return (BlockPos)(player);
            } else {
                return null;
            }
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null && FishingMacroFeature.INSTANCE.getHighlightThunderRings()) {
            ConcurrentMap concurrentMap = activeLookupCache.asMap();
            if (!concurrentMap.isEmpty()) {
                for (BlockPos pos : ((Iterable<BlockPos>)(concurrentMap.keySet()))) {
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), new Color(255, 0, 0, 96), Color.RED, 0.0, false, false, 56, null);
                }
            }
        }
    }
}
