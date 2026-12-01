package zip.nebula.client.feature.mining.vein.solver;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class VeinContestTracker {

    public static final VeinContestTracker INSTANCE = new VeinContestTracker();

    public static final long CLAIM_CONFIRM_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);

    public static int tickCounter;

    public static final HashMap trackedPlayers = new HashMap();

    public static int activeUntilTick;

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        trackedPlayers.clear();
    }

    private List extractPlayerClaims(VeinContestTracker.TrackedPlayer trackedPlayer, Function1 callback) {
        Integer intVal = null;
        Integer intVal2 = null;
        ArrayList list = new ArrayList();
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        for (VeinContestTracker.LookSample lookSample : ((Iterable<VeinContestTracker.LookSample>)(trackedPlayer.getLookSamples()))) {
            BlockPos blockPos = lookSample.getBlockPos();
            if (!map2.containsKey(blockPos)) {
                List list2;
                if ((Boolean) callback.invoke(blockPos)) {
                    list2 = CollectionsKt.listOf(blockPos);
                } else {
                    Iterable iterable = this.get26Neighbors(blockPos);
                    Collection list3 = new ArrayList();
                    for (Object item : iterable) {
                        if ((Boolean) callback.invoke(item)) {
                            list3.add(item);
                        }
                    }
                    list2 = (List) list3;
                }
                List list4 = list2;
                Iterator it = list4.iterator();
                intVal = null;
                while (it.hasNext()) {
                    BlockPos pos2 = (BlockPos) it.next();
                    Integer intVal3 = (Integer) map.get(pos2);
                    if (intVal3 != null) {
                        intVal = intVal3;
                        break;
                    }
                }
                Integer intVal4 = intVal;
                Map map3 = map2;
                int idx;
                if (list4.isEmpty()) {
                    idx = -1;
                } else if (intVal4 != null) {
                    idx = intVal4;
                } else {
                    Set set = this.floodFillVein(list4, callback);
                    Iterator it2 = set.iterator();
                    intVal2 = null;
                    while (it2.hasNext()) {
                            BlockPos pos3 = (BlockPos) it2.next();
                            Integer intVal5 = (Integer) map.get(pos3);
                            if (intVal5 == null) {
                                continue;
                            }
                            intVal2 = intVal5;
                            break;
                        }
                    int index;
                    if (intVal2 != null) {
                        index = intVal2;
                    } else {
                        int count = list.size();
                        list.add(new HashSet());
                        index = count;
                    }
                    int index2 = index;
                    ((Set) list.get(index2)).addAll(set);
                    Iterable iterable2 = set;
                    for (Object item2 : iterable2) {
                        BlockPos pos4 = (BlockPos) item2;
                        map.put(pos4, index2);
                    }
                    idx = index2;
                }
                Integer intVal6 = idx;
                map3.put(blockPos, intVal6);
            }
        }
        Iterable indices = CollectionsKt.getIndices(list);
        Collection list5 = new ArrayList();
        Iterator it3 = indices.iterator();
        while (it3.hasNext()) {
            int index3 = ((IntIterator) it3).nextInt();
            Integer intVal7 = INSTANCE.findSustainedLookStartTick(trackedPlayer, ((kotlin.jvm.functions.Function1) pos -> VeinContestTracker.belongsToCluster(map2, index3, (BlockPos) pos)));
            VeinContestTracker.VeinClaim veinClaim;
            if (intVal7 != null) {
                int index4 = intVal7.intValue();
                veinClaim = new VeinContestTracker.VeinClaim(trackedPlayer.getPlayerName(), (Set) list.get(index3), trackedPlayer.getEyePosition(), index4);
            } else {
                veinClaim = null;
            }
            if (veinClaim != null) {
                VeinContestTracker.VeinClaim veinClaim2 = veinClaim;
                list5.add(veinClaim2);
            }
        }
        return (List) list5;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        Object level = MinecraftAccessor.getLevel();
        if (level != null) {
            ClientLevel level2 = ((ClientLevel) level);
            int idx = tickCounter++;
            if (tickCounter > activeUntilTick) {
                trackedPlayers.clear();
            } else {
                HashSet set = new HashSet();
                for (AbstractClientPlayer player : level2.players()) {
                    if (player != MinecraftAccessor.getPlayer() && player.isAlive() && MobHeadTextureUtil.matchesPlayerPrimary(player)) {
                        Map map = trackedPlayers;
                        java.util.UUID uuid = player.getUUID();
                        Object obj = map.get(uuid);
                        if (obj == null) {
                            Object trackedPlayer = new VeinContestTracker.TrackedPlayer(player.getUUID(), player.getGameProfile().name());
                            map.put(uuid, ((VeinContestTracker.TrackedPlayer) trackedPlayer));
                            level = ((trackedPlayer));
                        } else {
                            level = obj;
                        }
                        Object trackedPlayer2 = (level);
                        set.add(player.getUUID());
                        ((VeinContestTracker.TrackedPlayer) trackedPlayer2).setEyePosition(player.getEyePosition());
                        BlockPos pos = this.raycastPlayerLookBlock(player);
                        if (pos != null) {
                            BlockPos pos2 = pos;
                            ((VeinContestTracker.TrackedPlayer) trackedPlayer2).getLookSamples().addLast(new VeinContestTracker.LookSample(tickCounter, pos2));
                        }
                        while (!((VeinContestTracker.TrackedPlayer) trackedPlayer2).getLookSamples().isEmpty() && tickCounter - ((VeinContestTracker.LookSample) CollectionsKt.first(((VeinContestTracker.TrackedPlayer) trackedPlayer2).getLookSamples())).getTick() >= 180) {
                            ((VeinContestTracker.TrackedPlayer) trackedPlayer2).getLookSamples().removeFirst();
                        }
                    }
                }
                trackedPlayers.keySet().retainAll(set);
            }
        }
    }

    public final int getTickCounter() {
        return tickCounter;
    }

    public static final boolean isNotIgnoredPlayer(Function1 callback, VeinContestTracker.TrackedPlayer trackedPlayer) {
        return !(Boolean) callback.invoke(trackedPlayer.getUuid());
    }

    public final List findClaims(Function1 callback) {
        this.keepAlive();
        HashMap map = new HashMap();
        Function1 callback2 = pos -> VeinContestTracker.isMatchingBlockCached(map, callback, (BlockPos) pos);
        Iterable values = trackedPlayers.values();
        Collection list = new ArrayList();
        for (Object item : values) {
            VeinContestTracker.TrackedPlayer trackedPlayer = (VeinContestTracker.TrackedPlayer) item;
            Iterable iterable = INSTANCE.extractPlayerClaims(trackedPlayer, callback2);
            CollectionsKt.addAll(list, iterable);
        }
        return (List) list;
    }

    public static final boolean isPosInSet(Set set, BlockPos pos) {
        return set.contains(pos);
    }

    private List get26Neighbors(BlockPos pos) {
        ArrayList list = new ArrayList(26);
        for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
                for (int k = -1; k < 2; k++) {
                    if (i != 0 || j != 0 || k != 0) {
                        list.add(pos.offset(i, j, k));
                    }
                }
            }
        }
        return list;
    }

    public static final boolean isMatchingBlockCached(HashMap map, Function1 callback, BlockPos pos) {
        Map map2 = map;
        Object obj = map2.get(pos);
        Object item;
        if (obj == null) {
            Boolean boolVal = (Boolean) callback.invoke(WorldUtils.getBlockStateOrCached(pos));
            map2.put(pos, boolVal);
            item = boolVal;
        } else {
            item = obj;
        }
        return (Boolean) item;
    }

    public static final boolean belongsToCluster(HashMap map, int idx, BlockPos pos) {
        Integer intVal = (Integer) map.get(pos);
        return intVal != null && intVal == idx;
    }

    private Set floodFillVein(List list, Function1 callback) {
        HashSet set = new HashSet();
        ArrayDeque arrayDeque = new ArrayDeque(list);
        while (!arrayDeque.isEmpty() && set.size() < 32) {
            BlockPos pos = (BlockPos) arrayDeque.removeFirst();
            if (set.add(pos)) {
                for (BlockPos pos2 : ((Iterable<BlockPos>)(this.get26Neighbors(pos)))) {
                    if (!set.contains(pos2) && (Boolean) callback.invoke(pos2)) {
                        arrayDeque.addLast(pos2);
                    }
                }
            }
        }
        return set;
    }

    public static VeinContestTracker.VeinClaim findEarliestClaimOnBlocksDefault(VeinContestTracker veinContestTracker, Collection collection, Function1 callback, int idx, Object obj) {
        if ((idx & 2) != 0) {
            callback = ((kotlin.jvm.functions.Function1) uuid -> VeinContestTracker.defaultIgnorePlayer((java.util.UUID) uuid));
        }
        return veinContestTracker.findEarliestClaimOnBlocks(collection, callback);
    }

    private BlockPos raycastPlayerLookBlock(Player player) {
        Vec3 eyePosition = player.getEyePosition();
        Vec3 vec = eyePosition.add(player.getViewVector(1.0F).scale(4.5));
        BlockHitResult blockHitResult = MinecraftAccessor.getLevel().clip(new ClipContext(eyePosition, vec, Block.OUTLINE, Fluid.NONE, player));
        return blockHitResult.getType() == HitResult.Type.BLOCK ? blockHitResult.getBlockPos().immutable() : null;
    }

    public static final VeinContestTracker.VeinClaim buildClaimForBlockSet(Set set, VeinContestTracker.TrackedPlayer trackedPlayer) {
        Integer intVal = INSTANCE.findSustainedLookStartTick(trackedPlayer, ((kotlin.jvm.functions.Function1) pos -> VeinContestTracker.isPosInSet(set, (BlockPos) pos)));
        VeinContestTracker.VeinClaim veinClaim;
        if (intVal != null) {
            int idx = intVal.intValue();
            veinClaim = new VeinContestTracker.VeinClaim(trackedPlayer.getPlayerName(), set, trackedPlayer.getEyePosition(), idx);
        } else {
            veinClaim = null;
        }
        return veinClaim;
    }

    public static final boolean defaultIgnorePlayer(java.util.UUID uuid) {
        return false;
    }

    private Integer findSustainedLookStartTick(VeinContestTracker.TrackedPlayer trackedPlayer, Function1 callback) {
        ArrayDeque arrayDeque = new ArrayDeque();
        Integer intVal = null;
        int idx = 0;
        idx = -1073741824;
        for (VeinContestTracker.LookSample lookSample : ((Iterable<VeinContestTracker.LookSample>)(trackedPlayer.getLookSamples()))) {
            if ((Boolean) callback.invoke(lookSample.getBlockPos())) {
                arrayDeque.addLast(lookSample.getTick());
                while (lookSample.getTick() - ((Number) CollectionsKt.first(arrayDeque)).intValue() >= 20) {
                    arrayDeque.removeFirst();
                }
                if (arrayDeque.size() >= 10) {
                    if (intVal == null || lookSample.getTick() - idx > 160) {
                        intVal = lookSample.getTick();
                    }
                    idx = lookSample.getTick();
                }
            }
        }
        Integer intVal2;
        if (intVal != null) {
            int index = intVal.intValue();
            intVal2 = tickCounter - idx <= 160 ? intVal : null;
        } else {
            intVal2 = null;
        }
        return intVal2;
    }

    private void keepAlive() {
        activeUntilTick = tickCounter + 100;
    }

    public final VeinContestTracker.VeinClaim findEarliestClaimOnBlocks(Collection collection, Function1 callback) {
        this.keepAlive();
        Iterable values = trackedPlayers.values();
        boolean flag;
        if (((Collection) values).isEmpty()) {
            flag = true;
        } else {
            label76: {
                for (Object item : values) {
                    VeinContestTracker.TrackedPlayer trackedPlayer2 = (VeinContestTracker.TrackedPlayer) item;
                    if (!trackedPlayer2.getLookSamples().isEmpty() && !(Boolean) callback.invoke(trackedPlayer2.getUuid())) {
                        flag = false;
                        break label76;
                    }
                }
                flag = true;
            }
        }
        if (flag) {
            return null;
        } else {
            Set set = collection instanceof Set ? (Set) collection : null;
            if (!(collection instanceof Set)) {
                set = CollectionsKt.toHashSet(collection);
            }
            Set set2 = set;
            Sequence sequence = SequencesKt.mapNotNull(SequencesKt.filter(CollectionsKt.asSequence(trackedPlayers.values()), ((kotlin.jvm.functions.Function1) trackedPlayer -> VeinContestTracker.isNotIgnoredPlayer(callback, (VeinContestTracker.TrackedPlayer) trackedPlayer))), ((kotlin.jvm.functions.Function1) trackedPlayer -> VeinContestTracker.buildClaimForBlockSet(set2, (VeinContestTracker.TrackedPlayer) trackedPlayer)));
            Iterator it = sequence.iterator();
            Object obj;
            if (!it.hasNext()) {
                obj = null;
            } else {
                Object item2 = it.next();
                if (!it.hasNext()) {
                    obj = item2;
                } else {
                    VeinContestTracker.VeinClaim veinClaim = (VeinContestTracker.VeinClaim) item2;
                    int startedAtTick = veinClaim.getStartedAtTick();
                    do {
                        Object item3 = it.next();
                        VeinContestTracker.VeinClaim veinClaim2 = (VeinContestTracker.VeinClaim) item3;
                        int startedAtTick2 = veinClaim2.getStartedAtTick();
                        if (startedAtTick > startedAtTick2) {
                            item2 = item3;
                            startedAtTick = startedAtTick2;
                        }
                    } while (it.hasNext());
                    obj = item2;
                }
            }
            return (VeinContestTracker.VeinClaim) obj;
        }
    }

    public final long getCLAIM_CONFIRM_DURATION() {
        return CLAIM_CONFIRM_DURATION;
    }

    public static final class TrackedPlayer {

        public final java.util.UUID uuid;

        public final String playerName;

        public Vec3 eyePosition;

        public final ArrayDeque lookSamples;

        public final ArrayDeque getLookSamples() {
            return this.lookSamples;
        }

        public final void setEyePosition(Vec3 eyePosition2) {
            this.eyePosition = eyePosition2;
        }

        public final Vec3 getEyePosition() {
            return this.eyePosition;
        }

        public final java.util.UUID getUuid() {
            return this.uuid;
        }

        public TrackedPlayer(java.util.UUID uuid2, String playerName2) {
            this.uuid = uuid2;
            this.playerName = playerName2;
            this.eyePosition = Vec3.ZERO;
            this.lookSamples = new ArrayDeque();
        }

        public final String getPlayerName() {
            return this.playerName;
        }
    }

    public static final class VeinClaim {

        public final String playerName;

        public final Set blocks;

        public final Vec3 playerEyePos;

        public final int startedAtTick;


        public final boolean isConfirmed() {
            return KotlinStdlib.durationCompare(this.getElapsedDuration(), VeinContestTracker.INSTANCE.getCLAIM_CONFIRM_DURATION()) >= 0;
        }

        public final Vec3 getPlayerEyePos() {
            return this.playerEyePos;
        }

        public final boolean isNearBlock(BlockPos pos) {
            if (!this.blocks.contains(pos)) {
                Iterable blocks2 = this.blocks;
                boolean flag;
                if (blocks2 instanceof Collection && ((Collection) blocks2).isEmpty()) {
                    flag = false;
                } else {
                    Iterator it = blocks2.iterator();
                    flag = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        BlockPos pos2 = (BlockPos) obj;
                        if (Math.abs(pos2.getX() - pos.getX()) <= 1 && Math.abs(pos2.getY() - pos.getY()) <= 1 && Math.abs(pos2.getZ() - pos.getZ()) <= 1) {
                            flag = true;
                            break;
                        }
                    }
                }
                if (!flag) {
                    return false;
                }
            }
            return true;
        }

        public final String getPlayerName() {
            return this.playerName;
        }

        public final int getStartedAtTick() {
            return this.startedAtTick;
        }

        public VeinClaim(String playerName2, Set blocks2, Vec3 playerEyePos2, int startedAtTick2) {
            this.playerName = playerName2;
            this.blocks = blocks2;
            this.playerEyePos = playerEyePos2;
            this.startedAtTick = startedAtTick2;
        }

        public final long getElapsedDuration() {
            return DurationKt.toDuration((VeinContestTracker.INSTANCE.getTickCounter() - this.startedAtTick) * 50, DurationUnit.MILLISECONDS);
        }

        public final Set getBlocks() {
            return this.blocks;
        }
    }

    public static final class LookSample {

        public final int tick;

        public final BlockPos blockPos;

        public LookSample(int tick2, BlockPos blockPos2) {
            this.tick = tick2;
            this.blockPos = blockPos2;
        }

        public final int getTick() {
            return this.tick;
        }

        public final BlockPos getBlockPos() {
            return this.blockPos;
        }
    }
}
