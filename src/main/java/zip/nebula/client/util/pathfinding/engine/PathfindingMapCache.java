package zip.nebula.client.util.pathfinding.engine;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.io.Closeable;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.LongRef;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.DelayKt;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.channels.Channel;
import kotlinx.coroutines.channels.ChannelIterator;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.assets.AssetArchiveReader;
import zip.nebula.client.assets.AssetRepository;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.ChunkEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.module.misc.PathfindingModule;
import zip.nebula.client.skyblock.area.HypixelServerDetector;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.io.ClientFileStore;
import zip.nebula.client.util.io.LittleEndianByteWriter;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.grid.BlockStateTableSerializer;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsProfileTracker;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;
public final class PathfindingMapCache {

    public static final PathfindingMapCache INSTANCE = new PathfindingMapCache();

    public static final File cache = ClientFileStore.INSTANCE.resolveDirectory(PathfindingModule.INSTANCE.getConfigManager().getBaseDir(), "cache");

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.MILLISECONDS);

    public static final List ITEMS;

    public static volatile boolean active;

    public static final AtomicLong atomicCounter = new AtomicLong();

    public static final ConcurrentLinkedQueue pendingQueue = new ConcurrentLinkedQueue();

    public static final ConcurrentHashMap concurrentMap = new ConcurrentHashMap();

    public static final ConcurrentHashMap activeConcurrentMap = new ConcurrentHashMap();

    public static final Set TRACKED_SET = ConcurrentHashMap.newKeySet();

    public static long lastTimestamp;

    public static final HashMap cacheMap = new HashMap();

    public static final LongOpenHashSet longOpenHashSet = new LongOpenHashSet();

    public static final Channel channel = KotlinReflectBridge.ChannelKt_Channel$default(-1, null, null, 6, null);

    public static volatile boolean currentActive;

    public static final AtomicReference atomicReference = new AtomicReference();

    public static volatile boolean primaryActive;

    public static volatile boolean secondaryActive;

    public static String label;

    public static boolean cachedActive;

    public static volatile Pair pairValue;

    public static volatile Strategy strategy;

    public static long activeLastTimestamp;

    public static final ArrayDeque queue = new ArrayDeque();

    public static long currentLastTimestamp;

    public final void updateMapCache() {
        if (label != null) {
            String str = label;
            if (cachedActive && NativePathfinderBridge.INSTANCE.isReady()) {
                Iterable entries = SkyBlockProfileTracker.Stage.getEntries();
                Iterator it = entries.iterator();
                Object obj;
                obj = null;
                while (it.hasNext()) {
                        Object item = it.next();
                        SkyBlockProfileTracker.Stage stage = (SkyBlockProfileTracker.Stage) item;
                        if (!Objects.equals(stage.getText(), str)) {
                            continue;
                        }
                        obj = item;
                        break;
                    }
                obj = (SkyBlockProfileTracker.Stage) obj;
                if ((SkyBlockProfileTracker.Stage) obj != null) {
                    SkyBlockProfileTracker.Stage stage2 = (SkyBlockProfileTracker.Stage) obj;
                    int idx = NativePathfinderBridge.INSTANCE.saveMapCacheFile(this.resolveFile(stage2).getAbsolutePath());
                    if (idx > 0) {
                        NebulaClient.INSTANCE.getLOGGER().info("Saved the pathfinder map for " + str + " (" + idx + " chunks).");
                    }
                }
            }
        }
    }

    public final long getActiveLastTimestamp() {
        return activeLastTimestamp;
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        concurrentMap.put(changed.getPos().asLong(), Block.getId(changed.getNewState()));
        KotlinReflectBridge.Channel_trySend_JP2dKIU(channel, Unit.INSTANCE);
        if (!this.canClientLevelAlt(changed.getLevel(), changed.getPos(), changed.getOldState(), changed.getNewState())) {
            this.handleMapCache(changed.getPos().getX(), changed.getPos().getY(), changed.getPos().getZ(), changed.getPos().getX(), changed.getPos().getY(), changed.getPos().getZ());
        }
    }

    private boolean hasMapCache(long longVal) {
        Long val = (Long) cacheMap.get(longVal);
        boolean flag;
        if (val != null) {
            long val2 = val.longValue();
            flag = lastTimestamp - val2 >= 10L;
        } else {
            flag = false;
        }
        return flag;
    }

    private boolean canClientLevel(ClientLevel level, int idx, int index, double doubleVal, double doubleVal2) {
        double value2 = Math.max(Math.abs(doubleVal - (double) (idx * 16)), Math.abs(doubleVal - (double) (idx * 16 + 16)));
        double value3 = Math.max(Math.abs(doubleVal2 - (double) (index * 16)), Math.abs(doubleVal2 - (double) (index * 16 + 16)));
        return value2 * value2 + value3 * value3 <= 1024.0 && level.getChunkSource().hasChunk(idx, index);
    }

    @Subscribe(priority = 10)
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        atomicCounter.incrementAndGet();
        queue.clear();
        activeLastTimestamp++;
        currentLastTimestamp = activeLastTimestamp;
        active = false;
        pairValue = null;
        primaryActive = true;
        KotlinReflectBridge.Channel_trySend_JP2dKIU(channel, Unit.INSTANCE);
        pendingQueue.clear();
        concurrentMap.clear();
        activeConcurrentMap.clear();
        TRACKED_SET.clear();
        cacheMap.clear();
        longOpenHashSet.clear();
    }

    public final boolean isActive() {
        return active;
    }

    public static final boolean findBestItems(List list, String str) {
        if (Objects.equals(CollectionsKt.firstOrNull(list), str)) {
            Iterable iterable = CollectionsKt.drop(list, 1);
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = true;
            } else {
                Iterator it = iterable.iterator();
                flag = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    String text = (String) obj;
                    if (!INSTANCE.canText(text) || !FilesKt.resolve(cache, text).isFile()) {
                        flag = false;
                        break;
                    }
                }
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    private boolean shouldMapCache() {
        if (!SkyBlockProfileTracker.INSTANCE.isActive()) {
            boolean flag;
            label42: {
                String text = HypixelServerDetector.INSTANCE.getText();
                if (text != null) {
                    String str = text.toLowerCase(Locale.ROOT);
                    if (str != null) {
                        String text2 = KotlinReflectBridge.StringsKt_substringBefore$default_2(str, ':', null, 2, null);
                        if (text2 != null) {
                            String text3 = text2;
                            flag = text3.endsWith("hypixel.net") || text3.endsWith("hypixel.io");
                            break label42;
                        }
                    }
                }
                flag = false;
            }
            if (!flag) {
                return false;
            }
        }
        return true;
    }

    private SkyBlockProfileTracker.Stage resolveLoadTaskCoroutine() {
        return MinecraftAccessor.getInstance().hasSingleplayerServer() ? SkyBlockProfileTracker.Stage.UNKNOWN : (!this.shouldMapCache() ? SkyBlockProfileTracker.Stage.UNKNOWN : (!SkyBlockProfileTracker.INSTANCE.isAltActive() ? null : (SkyBlockProfileTracker.INSTANCE.isSecondaryActive() ? SkyBlockProfileTracker.INSTANCE.getEntry() : SkyBlockProfileTracker.Stage.UNKNOWN)));
    }

    public final Pair resolvePairValue(int idx) {
      try {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            String str = "Required value was null.";
            throw new IllegalStateException(str.toString());
        } else {
            ClientLevel level2 = level;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                String text = "Required value was null.";
                throw new IllegalStateException(text.toString());
            } else {
                BlockPos pos = player.blockPosition();
                ArrayList list = new ArrayList();
                int index = (pos.getX() >> 4) - idx;
                int index2 = (pos.getX() >> 4) + idx;
                for (; index <= index2; index++) {
                        int index3 = (pos.getZ() >> 4) - idx;
                        int index4 = (pos.getZ() >> 4) + idx;
                        for (; index3 <= index4; index3++) {
                                LevelChunk chunk = level2.getChunkSource().getChunk(index, index3, false);
                                if (chunk != null) {
                                    LevelChunk levelChunk = chunk;
                                    Iterable indices = ArraysKt.getIndices(levelChunk.getSections());
                                    int index5 = 0;
                                    Collection list2 = new ArrayList();
                                    for (Object item : indices) {
                                        int index6 = ((Number) item).intValue();
                                        if (!levelChunk.getSections()[index6].hasOnlyAir()) {
                                            list2.add(item);
                                        }
                                    }
                                    List list3 = (List) list2;
                                    if (!list3.isEmpty()) {
                                        int index7 = ((Number) CollectionsKt.first(list3)).intValue();
                                        index5 = ((Number) CollectionsKt.last(list3)).intValue() - index7 + 1;
                                        ByteBuffer byteBuffer = ByteBuffer.allocate(14 + index5 * 8192).order(ByteOrder.LITTLE_ENDIAN);
                                        byteBuffer.putInt(index).putInt(index3).putInt(levelChunk.getMinSectionY() + index7).putShort((short) index5);
                                        int index8 = index7;
                                        for (int i = index7 + index5; index8 < i; index8++) {
                                            LevelChunkSection levelChunkSection = levelChunk.getSections()[index8];
                                            for (int j = 0; j < 16; j++) {
                                                for (int k = 0; k < 16; k++) {
                                                    for (int m = 0; m < 16; m++) {
                                                        byteBuffer.putShort((short) Block.getId(levelChunkSection.getBlockState(m, j, k)));
                                                    }
                                                }
                                            }
                                        }
                                        list.add(byteBuffer);
                                    }
                                }
                        }
                }
                File[] files = cache.listFiles();
                List list4;
                if (files != null) {
                    File[] files2 = files;
                    Collection list5 = new ArrayList();
                    File[] files3 = files2;
                    int index9 = 0;
                    for (int n = files2.length; index9 < n; index9++) {
                        File file = files3[index9];
                        Integer parsedInt = StringsKt.toIntOrNull(StringsKt.removeSuffix(StringsKt.removePrefix(file.getName(), "map-"), ".bin"));
                        if (parsedInt != null) {
                            Integer intVal = parsedInt;
                            list5.add(intVal);
                        }
                    }
                    list4 = (List) list5;
                } else {
                    list4 = CollectionsKt.emptyList();
                }
                List list6 = list4;
                File file2 = cache;
                Object intVal2 = (CollectionsKt.maxOrNull(((Iterable<Comparable>)(list6))));
                File file3 = new File(file2, "map-" + ((intVal2 != null ? ((Integer) intVal2) : 0) + 1) + ".bin");
                Closeable fileOutputStream = new FileOutputStream(file3);
                Throwable ex = null;
                try {
                    FileOutputStream fileOutputStream2 = (FileOutputStream) fileOutputStream;
                    fileOutputStream2.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(list.size()).array());
                    for (ByteBuffer byteBuffer2 : ((Iterable<java.nio.ByteBuffer>)(list))) {
                        fileOutputStream2.write(byteBuffer2.array());
                    }
                } catch (Throwable throwable) {
                    ex = throwable;
                    throw throwable;
                } finally {
                    CloseableKt.closeFinally(fileOutputStream, ex);
                }
                return TuplesKt.to(file3, list.size());
            }
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final Object resolvePathfindingMapCache(PathfindingMapCache pathfindingMapCache, Continuation continuation) {
        return pathfindingMapCache.resolveMapCache(continuation);
    }

    @Subscribe
    public final void onUnload(ChunkEvent.Unload unload) {
        LevelChunk chunk = unload.getChunk();
        if (strategy == null) {
            strategy = PalettedContainerFactory.create(unload.getLevel().registryAccess()).blockStatesStrategy();
        }
        int idx = 0;
        int length = chunk.getSections().length;
        PalettedContainer[] palettedContainers;
        for (palettedContainers = new PalettedContainer[length]; idx < length; idx++) {
            LevelChunkSection levelChunkSection = chunk.getSections()[idx];
            palettedContainers[idx] = levelChunkSection.hasOnlyAir() ? null : levelChunkSection.getStates().copy();
        }
        pendingQueue.add(new PathfindingMapCache.ChunkSectionSnapshot(atomicCounter.get(), chunk.getPos().x(), chunk.getPos().z(), chunk.getMinSectionY(), palettedContainers));
        long val = ChunkPos.pack(chunk.getPos().x(), chunk.getPos().z());
        if (activeConcurrentMap.containsKey(val)) {
            TRACKED_SET.add(val);
        }
        KotlinReflectBridge.Channel_trySend_JP2dKIU(channel, Unit.INSTANCE);
        this.handleMapCache(chunk.getPos().getMinBlockX(), Integer.MIN_VALUE, chunk.getPos().getMinBlockZ(), chunk.getPos().getMaxBlockX(), Integer.MAX_VALUE, chunk.getPos().getMaxBlockZ());
    }

    public final void updateMapCacheNow() {
        cachedActive = false;
        File[] files = cache.listFiles();
        if (files != null) {
            File[] files2 = files;
            File[] files3 = files2;
            Collection list = new ArrayList();
            int idx = 0;
            for (int i = files2.length; idx < i; idx++) {
                File file = files3[idx];
                if (file.isFile() && (Objects.equals(FilesKt.getExtension(file), "hlw") || Objects.equals(file.getName(), ".shipped-revision"))) {
                    list.add(file);
                }
            }
            Iterable iterable = (List) list;
            for (Object item : iterable) {
                File file2 = (File) item;
                file2.delete();
            }
        }
        secondaryActive = false;
        this.updateMapCacheSafe();
    }

    private void handleItems(List list) {
        if (strategy != null) {
            Strategy strategy2 = strategy;
            LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(list.size() * 16 * 1024);
            littleEndianByteWriter.resolveCount(list.size());
            for (PathfindingMapCache.ChunkSectionSnapshot chunkSectionSnapshot : ((Iterable<PathfindingMapCache.ChunkSectionSnapshot>)(list))) {
                littleEndianByteWriter.resolveCount(chunkSectionSnapshot.getCounter(), chunkSectionSnapshot.getActiveCounter(), chunkSectionSnapshot.getCurrentCounter(), chunkSectionSnapshot.getPalettedContainerArray(), strategy2);
            }
            NativePathfinderBridge.INSTANCE.uploadChunkBatch(littleEndianByteWriter.getFlagByte());
        }
    }

    public static final Channel getChannel() {
        return channel;
    }

    private File resolveFile(SkyBlockProfileTracker.Stage stage) {
        return new File(cache, stage.getText() + ".hlw");
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        SkyBlockProfileTracker.Stage stage = this.resolveLoadTaskCoroutine();
        if (stage != null) {
            SkyBlockProfileTracker.Stage stage2 = stage;
            Pair pair = pairValue;
            boolean flag = (pair != null ? (SkyBlockProfileTracker.Stage) pair.getSecond() : null) == SkyBlockProfileTracker.Stage.UNKNOWN && stage2 != SkyBlockProfileTracker.Stage.UNKNOWN;
            if (pair == null || flag) {
                if (flag) {
                    this.updateMapCacheSafe();
                }
                pairValue = TuplesKt.to(atomicCounter.get(), stage2);
                KotlinReflectBridge.Channel_trySend_JP2dKIU(channel, Unit.INSTANCE);
            }
            this.handleClientLevel(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
        }
    }

    public final File getFile() {
        File file = new File(cache, "table.bin");
        FilesKt.writeBytes(file, BlockStateTableSerializer.INSTANCE.serializeBlockStateTable());
        return file;
    }

    public final String formatForgotten(long longVal, AABB bounds) {
        if (longVal < currentLastTimestamp) {
            return "forgotten";
        } else {
            int idx = Mth.floor(bounds.minX);
            int index = Mth.floor(bounds.minY);
            int index2 = Mth.floor(bounds.minZ);
            int index3 = Mth.floor(bounds.maxX);
            int index4 = Mth.floor(bounds.maxY);
            int index5 = Mth.floor(bounds.maxZ);
            for (PathfindingMapCache.CachedChunkRegion cachedChunkRegion : ((Iterable<PathfindingMapCache.CachedChunkRegion>)(CollectionsKt.asReversedMutable(queue)))) {
                if (cachedChunkRegion.getLastTimestamp() <= longVal) {
                    return null;
                }
                if (cachedChunkRegion.getPrimaryCounter() >= idx && cachedChunkRegion.getCounter() <= index3 && cachedChunkRegion.getSecondaryCounter() >= index && cachedChunkRegion.getActiveCounter() <= index4 && cachedChunkRegion.getCachedCounter() >= index2 && cachedChunkRegion.getCurrentCounter() <= index5) {
                    return cachedChunkRegion.toString();
                }
            }
            return null;
        }
    }

    private Job scheduleJob() {
        return CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new PathfindingMapCache.LoadTaskCoroutine(null));
    }

    private void handleWalkCosts(WalkCosts walkCosts) {
        NativePathfinderBridge.INSTANCE.updateMovementProfile(walkCosts);
        float jumpHeight = walkCosts.getJumpHeight();
        float jumpVelocity = walkCosts.getJumpVelocity();
        float sprintSpeed = walkCosts.getSprintSpeed();
        float leap = walkCosts.getLeap();
        float liquidTransition = walkCosts.getLiquidTransition();
        float liquidStep = walkCosts.getLiquidStep();
        float amount = leap;
        float amount2 = sprintSpeed;
        float amount3 = jumpVelocity;
        float amount4 = jumpHeight;
        PathfinderSessionLogger.INSTANCE.applyText("Player profile sent: jump " + amount4 + " high at " + amount3 + " b/t, sprint " + amount2 + " b/t, leap " + amount + ", water " + liquidStep + "/" + liquidTransition);
    }

    // $VF: Handled exception range with multiple entry points by splitting it
    // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
    private Object resolveMapCache(Continuation continuation) {
        PathfindingMapCache.LoadMapContinuation loadMapContinuation;
        label73: {
            if (continuation instanceof PathfindingMapCache.LoadMapContinuation) {
                loadMapContinuation = (PathfindingMapCache.LoadMapContinuation) continuation;
                if ((loadMapContinuation.counter & -2147483648) != 0) {
                    loadMapContinuation.counter -= Integer.MIN_VALUE;
                    break label73;
                }
            }
            loadMapContinuation = new PathfindingMapCache.LoadMapContinuation(this, continuation);
        }
        Object cancellationException;
        label85: {
            label65: {
                Object result = loadMapContinuation.result;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch(loadMapContinuation.counter) {
                    case 0:
                        ResultKt.throwOnFailure(result);
                        Path path = FilesKt.resolve(cache, ".shipped-revision").toPath();
                        Path path2 = FilesKt.resolve(cache, ".shipped-maps").toPath();
                        PathfindingMapCache pathfindingMapCache = this;
                        Object obj;
                        try {
                            obj = pathfindingMapCache;
                            obj = KotlinResultUtils.of(Files.readAllLines(path));
                        } catch (Throwable throwable) {
                            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                        }
                        List list = CollectionsKt.emptyList();
                        List list2 = (List) (KotlinResultUtils.isFailure(obj) ? list : obj);
                        try {
                            Function1 callback = str -> PathfindingMapCache.findBestItems(list2, (java.lang.String) str);
                            Function2 block = (str, assetArchiveReader) -> PathfindingMapCache.handlePath(path, list2, path2, (java.lang.String) str, (AssetArchiveReader) assetArchiveReader);
                            loadMapContinuation.value = SpillingKt.nullOutSpilledVariable(path);
                            loadMapContinuation.activeValue = SpillingKt.nullOutSpilledVariable(path2);
                            loadMapContinuation.currentValue = SpillingKt.nullOutSpilledVariable(list2);
                            loadMapContinuation.counter = 1;
                            cancellationException = AssetRepository.INSTANCE.executeAsyncAlt("world-cache.zip", callback, block, loadMapContinuation);
                        } catch (CancellationException ex) {
                            cancellationException = ex;
                            break label85;
                        } catch (Exception ex2) {
                            cancellationException = ((ex2));
                            break label65;
                        }
                        if (cancellationException == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        List currentValue = (List) loadMapContinuation.currentValue;
                        Path activeValue = (Path) loadMapContinuation.activeValue;
                        Path value = (Path) loadMapContinuation.value;
                        try {
                            ResultKt.throwOnFailure(result);
                            break;
                        } catch (CancellationException ex3) {
                            cancellationException = ex3;
                            break label85;
                        } catch (Exception ex4) {
                            cancellationException = ((ex4));
                            break label65;
                        }
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                try {
                    return Unit.INSTANCE;
                } catch (CancellationException ex5) {
                    cancellationException = ex5;
                    break label85;
                } catch (Exception ex6) {
                    cancellationException = ((ex6));
                }
            }
            Exception ex7 = ((CancellationException) cancellationException);
            NebulaClient.INSTANCE.getLOGGER().error("Failed to install the shipped pathfinder maps, using the maps on disk.", ex7);
            return Unit.INSTANCE;
        }
        CancellationException cancellationException2 = ((CancellationException) cancellationException);
        throw cancellationException2;
    }

    private void savePath(Path path, List list) {
      try {
        Files.createDirectories(path.getParent());
        Path path2 = Files.createTempFile(path.getParent(), "marker-", ".tmp");
        try {
            Files.write(path2, list);
            this.handlePath(path2, path);
        } finally {
            Files.deleteIfExists(path2);
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    private Object resolveMapCacheNow(Continuation continuation) {
        PathfindingMapCache.SaveMapContinuation saveMapContinuation;
        label183: {
            if (continuation instanceof PathfindingMapCache.SaveMapContinuation) {
                saveMapContinuation = (PathfindingMapCache.SaveMapContinuation) continuation;
                if ((saveMapContinuation.counter & -2147483648) != 0) {
                    saveMapContinuation.counter -= Integer.MIN_VALUE;
                    break label183;
                }
            }
            saveMapContinuation = new PathfindingMapCache.SaveMapContinuation(this, continuation);
        }
        List list;
        label201: {
            long val;
            label202: {
                Object obj;
                label173: {
                    label172: {
                        Object result = saveMapContinuation.result;
                        obj = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                        switch(saveMapContinuation.counter) {
                            case 0:
                                ResultKt.throwOnFailure(result);
                                if (primaryActive) {
                                    primaryActive = false;
                                    this.updateMapCache();
                                }
                                if (!currentActive) {
                                    if (!NativePathfinderBridge.INSTANCE.isReady()) {
                                        return Unit.INSTANCE;
                                    }
                                    PathfinderTuningLoader.INSTANCE.updateTuningLoaderNow();
                                    currentActive = NativePathfinderBridge.INSTANCE.loadBlockRegistryPalette(BlockStateTableSerializer.INSTANCE.serializeBlockStateTable());
                                    if (!currentActive) {
                                        NebulaClient.INSTANCE.getLOGGER().error("The pathfinder refused the block table.");
                                        return Unit.INSTANCE;
                                    }
                                }
                                if (secondaryActive) {
                                    break label172;
                                }
                                PathfindingMapCache.LegacyCacheCleaner.INSTANCE.setFile(cache);
                                saveMapContinuation.counter = 1;
                                if (this.resolveMapCache(saveMapContinuation) == obj) {
                                    return obj;
                                }
                                break;
                            case 1:
                                ResultKt.throwOnFailure(result);
                                break;
                            case 2:
                                ResultKt.throwOnFailure(result);
                                break label173;
                            case 3:
                                val = saveMapContinuation.lastTimestamp;
                                list = (List) saveMapContinuation.value;
                                ResultKt.throwOnFailure(result);
                                break label202;
                            default:
                                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        secondaryActive = true;
                    }
                    saveMapContinuation.counter = 2;
                    if (this.resolveMapCacheSafe(saveMapContinuation) == obj) {
                        return obj;
                    }
                }
                WalkCosts andSet = (WalkCosts) atomicReference.getAndSet(null);
                if (andSet != null) {
                    WalkCosts walkCosts = andSet;
                    this.handleWalkCosts(walkCosts);
                }
                if (!active) {
                    return Unit.INSTANCE;
                }
                val = atomicCounter.get();
                list = CollectionsKt.toList(TRACKED_SET);
                TRACKED_SET.removeAll(CollectionsKt.toSet(list));
                while (true) {
                    ArrayList list2 = new ArrayList(64);
                    while (list2.size() < 64) {
                        PathfindingMapCache.ChunkSectionSnapshot chunkSectionSnapshot = (PathfindingMapCache.ChunkSectionSnapshot) pendingQueue.poll();
                        if (chunkSectionSnapshot == null) {
                            break;
                        }
                        PathfindingMapCache.ChunkSectionSnapshot chunkSectionSnapshot2 = chunkSectionSnapshot;
                        if (chunkSectionSnapshot2.getLastTimestamp() == val) {
                            list2.add(chunkSectionSnapshot2);
                        }
                    }
                    if (list2.isEmpty()) {
                        if (concurrentMap.isEmpty()) {
                            break label201;
                        }
                        long val2 = TIMEOUT_DURATION;
                        saveMapContinuation.value = list;
                        saveMapContinuation.lastTimestamp = val;
                        saveMapContinuation.counter = 3;
                        if (KotlinStdlib.delayDuration(val2, saveMapContinuation) == obj) {
                            return obj;
                        }
                        break;
                    }
                    this.handleItems(list2);
                }
            }
            LongArrayList longArrayList = new LongArrayList();
            IntArrayList intArrayList = new IntArrayList();
            for (Long val3 : ((Iterable<java.lang.Long>)((KeySetView) concurrentMap.keySet()))) {
                Integer intVal = (Integer) concurrentMap.remove(val3);
                if (intVal != null) {
                    int idx = intVal;
                    longArrayList.add(val3);
                    intArrayList.add(idx);
                }
            }
            if (!longArrayList.isEmpty() && atomicCounter.get() == val) {
                NativePathfinderBridge.INSTANCE.pushBlockUpdates(longArrayList.toLongArray(), intArrayList.toIntArray(), longArrayList.size());
            }
        }
        if (!list.isEmpty()) {
            HashMap map = new HashMap();
            Iterator it = list.iterator();
            while (it.hasNext()) {
                Long val4;
                Map map2;
                Collection collection;
                label121: {
                    long val5 = ((Number) it.next()).longValue();
                    map2 = map;
                    val4 = Long.valueOf(val5);
                    Set set = (Set) activeConcurrentMap.get(Long.valueOf(val5));
                    if (set != null) {
                        List list3 = CollectionsKt.toList(set);
                        if (list3 != null) {
                            collection = list3;
                            break label121;
                        }
                    }
                    collection = CollectionsKt.emptyList();
                }
                Collection collection2 = collection;
                map2.put(val4, collection2);
            }
            NativePathfinderBridge.INSTANCE.clearChunkPositions(map);
        }
        return Unit.INSTANCE;
    }

    public final void setWalkCosts(WalkCosts walkCosts) {
        atomicReference.set(walkCosts);
        KotlinReflectBridge.Channel_trySend_JP2dKIU(channel, Unit.INSTANCE);
    }

    private void handleMapCache(int idx, int index, int offset, int step, int cursor, int count) {
        ArrayDeque arrayDeque = queue;
        activeLastTimestamp++;
        arrayDeque.addLast(new PathfindingMapCache.CachedChunkRegion(activeLastTimestamp, idx, index, offset, step, cursor, count));
        if (queue.size() > 512) {
            currentLastTimestamp = ((PathfindingMapCache.CachedChunkRegion) queue.removeFirst()).getLastTimestamp();
        }
    }

    public static final boolean canClientLevel(ClientLevel level, double doubleVal, double doubleVal2, Long longVal) {
        return !INSTANCE.canClientLevel(level, ChunkPos.getX(longVal), ChunkPos.getZ(longVal), doubleVal, doubleVal2);
    }

    static {
        SkyBlockProfileTracker.Stage[] stages = new SkyBlockProfileTracker.Stage[] { SkyBlockProfileTracker.Stage.UNKNOWN, SkyBlockProfileTracker.Stage.DUNGEON, SkyBlockProfileTracker.Stage.KUUDRAS_HOLLOW, SkyBlockProfileTracker.Stage.GLACITE_MINESHAFT, SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS, SkyBlockProfileTracker.Stage.PRIVATE_ISLAND };
        ITEMS = CollectionsKt.listOf(stages);
        INSTANCE.scheduleJob();
        ShutdownHookManager.INSTANCE.registerCloseHook(new PathfindingMapCache.AsyncFetchCoroutine(null));
    }

    public final boolean hasBounds(long longVal, AABB bounds) {
        return this.formatForgotten(longVal, bounds) != null;
    }

    public final void updateMapCacheSafe() {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level != null) {
            ClientLevel level2 = level;
            atomicCounter.incrementAndGet();
            active = false;
            pairValue = null;
            label = null;
            pendingQueue.clear();
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                BlockPos pos = player.blockPosition();
                if (pos != null) {
                    ChunkPos chunkPos = ChunkPos.containing(pos);
                    int idx = ((Number) MinecraftAccessor.getInstance().options.renderDistance().get()).intValue() + 1;
                    int index = chunkPos.x() - idx;
                    int index2 = chunkPos.x() + idx;
                    for (; index <= index2; index++) {
                            int index3 = chunkPos.z() - idx;
                            int index4 = chunkPos.z() + idx;
                            for (; index3 <= index4; index3++) {
                                    LevelChunk chunk = level2.getChunkSource().getChunk(index, index3, false);
                                    if (chunk != null) {
                                        LevelChunk levelChunk = chunk;
                                        this.onUnload(new ChunkEvent.Unload(level2, levelChunk));
                                    }
                            }
                    }
                    return;
                }
            }
        }
    }

    public static final Object resolvePathfindingMapCacheNow(PathfindingMapCache pathfindingMapCache, Continuation continuation) {
        return pathfindingMapCache.resolveMapCacheNow(continuation);
    }

    private void handleClientLevel(ClientLevel level, LocalPlayer player) {
        int idx = ((int)(lastTimestamp++));
        this.handleClientLevel(level, player.getX(), player.getZ());
        HashMap map = new HashMap();
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof Shulker) {
                BlockPos pos = entity.blockPosition();
                Map map2 = map;
                Long val = ChunkPos.pack(pos.getX() >> 4, pos.getZ() >> 4);
                Object obj = map2.get(val);
                Object item;
                if (obj == null) {
                    LongOpenHashSet longOpenHashSet2 = new LongOpenHashSet();
                    map2.put(val, longOpenHashSet2);
                    item = longOpenHashSet2;
                } else {
                    item = obj;
                }
                ((LongOpenHashSet) item).add(pos.asLong());
            }
        }
        boolean flag = false;
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            long val2 = ((Number) entry.getKey()).longValue();
            LongOpenHashSet value = (LongOpenHashSet) entry.getValue();
            Set set = (Set) activeConcurrentMap.get(val2);
            boolean hasMapCache = this.hasMapCache(val2);
            if (hasMapCache) {
                longOpenHashSet.add(val2);
            }
            LongOpenHashSet longOpenHashSet3;
            if (!hasMapCache && set != null) {
                LongOpenHashSet longOpenHashSet4 = new LongOpenHashSet(set);
                longOpenHashSet4.addAll(value);
                longOpenHashSet3 = longOpenHashSet4;
            } else {
                longOpenHashSet3 = value;
            }
            LongOpenHashSet longOpenHashSet5 = longOpenHashSet3;
            if (!Objects.equals(longOpenHashSet5, set)) {
                activeConcurrentMap.put(val2, longOpenHashSet5);
                TRACKED_SET.add(val2);
                flag = true;
            }
        }
        Iterator it = cacheMap.keySet().iterator();
        while (it.hasNext()) {
            long val3 = ((Number) it.next()).longValue();
            if (!map.containsKey(val3) && this.hasMapCache(val3)) {
                boolean matched = activeConcurrentMap.remove(val3) != null;
                if (longOpenHashSet.add(val3) || matched) {
                    TRACKED_SET.add(val3);
                    flag = true;
                }
            }
        }
        if (flag) {
            KotlinReflectBridge.Channel_trySend_JP2dKIU(channel, Unit.INSTANCE);
        }
    }

    private boolean canText(String str) {
        return str.endsWith(".hlw") && !KotlinStdlib.containsChar(str, '/', false, 2) && !KotlinStdlib.containsChar(str, '\\', false, 2);
    }

    public final BlockState resolveBlockStateSerializer(BlockPos pos) {
        if (NativePathfinderBridge.INSTANCE.isReady() && active) {
            int blockStateId = NativePathfinderBridge.INSTANCE.getBlockStateId(pos);
            return blockStateId < 0 ? null : Block.stateById(blockStateId);
        } else {
            return null;
        }
    }

    private boolean canClientLevelAlt(ClientLevel level, BlockPos pos, BlockState blockState, BlockState blockState2) {
        return Objects.equals(blockState.getBlock(), blockState2.getBlock()) && Objects.equals(blockState.getFluidState(), blockState2.getFluidState()) && Objects.equals(blockState.getCollisionShape(level, pos).toAabbs(), blockState2.getCollisionShape(level, pos).toAabbs());
    }

    public static final Unit handlePath(Path path, List list, Path path2, String str, AssetArchiveReader assetArchiveReader) {
      try {
        Object obj = null;
        Iterable trackedSet = assetArchiveReader.getTrackedSet();
        Collection list2 = new ArrayList();
        for (Object item : trackedSet) {
            String text = (String) item;
            if (INSTANCE.canText(text)) {
                list2.add(item);
            }
        }
        List list3 = (List) list2;
        Iterable iterable = list3;
        int idx;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            for (Object item2 : iterable) {
                String text2 = (String) item2;
                if (INSTANCE.canAssetArchiveReader(assetArchiveReader, text2)) {
                    if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index;
        }
        int index2 = idx;
        Collection collection = CollectionsKt.listOf(str);
        Iterable iterable2 = list3;
        Collection collection2 = collection;
        list2 = new ArrayList();
        for (Object item3 : iterable2) {
            String text3 = (String) item3;
            if (FilesKt.resolve(cache, text3).isFile()) {
                list2.add(item3);
            }
        }
        List list4 = (List) list2;
        INSTANCE.savePath(path, CollectionsKt.plus(collection2, list4));
        String text4 = (String) CollectionsKt.firstOrNull(list);
        if (text4 == null) {
            try {
                obj = KotlinResultUtils.of(Files.readAllLines(path2));
            } catch (Throwable throwable) {
                obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            List list5 = CollectionsKt.emptyList();
            text4 = (String) CollectionsKt.firstOrNull((List) (KotlinResultUtils.isFailure(obj) ? list5 : obj));
        }
        String text5 = text4;
        String text6 = text5 != null ? KotlinReflectBridge.StringsKt_substringBefore$default_2(text5, ':', null, 2, null) : null;
        if (text6 != null && !Objects.equals(text6, KotlinReflectBridge.StringsKt_substringBefore$default_2(str, ':', null, 2, null))) {
            AssetRepository.INSTANCE.matchesMatchPattern(text6);
        }
        Files.deleteIfExists(path2);
        NebulaClient.INSTANCE.getLOGGER().info("Installed " + index2 + " of " + list3.size() + " shipped pathfinder maps (the rest are no newer than the player's own).");
        return Unit.INSTANCE;
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    private void handleClientLevel(ClientLevel level, double doubleVal, double doubleVal2) {
        final kotlin.jvm.functions.Function1 captured1 = longVal -> PathfindingMapCache.canClientLevel(level, doubleVal, doubleVal2, (java.lang.Long) longVal);
        cacheMap.keySet().removeIf(((java.util.function.Predicate) arg -> PathfindingMapCache.dispatchHandlerCallback(captured1, arg)));
        int idx = Mth.floor((doubleVal - 32.0) / 16.0);
        int index = Mth.floor((doubleVal + 32.0) / 16.0);
        for (; idx <= index; idx++) {
                int index2 = Mth.floor((doubleVal2 - 32.0) / 16.0);
                int index3 = Mth.floor((doubleVal2 + 32.0) / 16.0);
                for (; index2 <= index3; index2++) {
                        if (this.canClientLevel(level, idx, index2, doubleVal, doubleVal2)) {
                            cacheMap.putIfAbsent(ChunkPos.pack(idx, index2), lastTimestamp);
                        }
                }
        }
    }

    public final PathfindingMapCache.CompactSectionPalette resolveCompactSectionPalette(int idx, int index, int offset) {
        if (NativePathfinderBridge.INSTANCE.isReady() && active) {
            short[] shortVals = NativePathfinderBridge.INSTANCE.readChunkSectionStates(idx, offset, index);
            PathfindingMapCache.CompactSectionPalette compactSectionPalette;
            if (shortVals != null) {
                short[] shortVals2 = shortVals;
                compactSectionPalette = new PathfindingMapCache.CompactSectionPalette(shortVals2);
            } else {
                compactSectionPalette = null;
            }
            return compactSectionPalette;
        } else {
            return null;
        }
    }

    public static Pair resolvePairValue(PathfindingMapCache pathfindingMapCache, int idx, int index, Object obj) {
        if ((index & 1) != 0) {
            idx = 8;
        }
        return pathfindingMapCache.resolvePairValue(idx);
    }

    public final LongOpenHashSet resolveLongOpenHashSet(WorldCachingHudFeature.ChunkBounds chunkBounds) {
        return NativePathfinderBridge.INSTANCE.isReady() ? new LongOpenHashSet(NativePathfinderBridge.INSTANCE.listCachedChunksInRect(chunkBounds.getMinChunkX(), chunkBounds.getMinChunkZ(), chunkBounds.getMaxChunkX(), chunkBounds.getMaxChunkZ())) : new LongOpenHashSet();
    }

    private boolean canAssetArchiveReader(AssetArchiveReader assetArchiveReader, String str) {
      try {
        Path path = cache.toPath().resolve(str).normalize();
        if (!Objects.equals(path.getParent(), cache.toPath().normalize())) {
            String text = "Invalid shipped map name";
            throw new IllegalArgumentException(text.toString());
        } else {
            Files.createDirectories(path.getParent());
            Path path2 = Files.createTempFile(path.getParent(), "map-", ".tmp");
            boolean flag;
            try {
                Closeable closeable = Files.newOutputStream(path2);
                Throwable ex = null;
                try {
                    OutputStream outputStream = (OutputStream) closeable;
                    if (!assetArchiveReader.isText(str, outputStream)) {
                        String text2 = "Missing shipped map " + str;
                        throw new IllegalStateException(text2.toString());
                    }
                } catch (Throwable throwable) {
                    ex = throwable;
                    throw throwable;
                } finally {
                    CloseableKt.closeFinally(closeable, ex);
                }
                Integer intVal = NativePathfinderBridge.INSTANCE.queryMapFileVersion(path2.toString());
                if (intVal == null) {
                    NebulaClient.INSTANCE.getLOGGER().warn("The shipped pathfinder map " + str + " is no map this pathfinder reads.");
                    return false;
                }
                Integer intVal2 = NativePathfinderBridge.INSTANCE.queryMapFileVersion(path.toString());
                if (intVal2 == null || intVal2 < intVal) {
                    this.handlePath(path2, path);
                    return true;
                }
                flag = false;
            } finally {
                Files.deleteIfExists(path2);
            }
            return flag;
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    private Object resolveMapCacheSafe(Continuation continuation) {
        if (pairValue == null) {
            return Unit.INSTANCE;
        } else {
            Pair pair = pairValue;
            long val = ((Number) pair.component1()).longValue();
            SkyBlockProfileTracker.Stage stage = (SkyBlockProfileTracker.Stage) pair.component2();
            if (val != atomicCounter.get()) {
                return Unit.INSTANCE;
            } else {
                String text = stage.getText();
                if (active && Objects.equals(label, text)) {
                    return Unit.INSTANCE;
                } else {
                    atomicReference.set(null);
                    WalkCosts physicsProfile = PlayerPhysicsProfileTracker.INSTANCE.getPhysicsProfile();
                    if (physicsProfile != null) {
                        WalkCosts walkCosts = physicsProfile;
                        this.handleWalkCosts(walkCosts);
                    }
                    if (NebulaRuntime.isPayload(stage, ITEMS)) {
                        NativePathfinderBridge.INSTANCE.setActiveWorldName(text);
                        cachedActive = false;
                    } else {
                        File file = this.resolveFile(stage);
                        Pair pair2 = NativePathfinderBridge.INSTANCE.loadMapCacheFile(text, file.getAbsolutePath());
                        boolean flag = (Boolean) pair2.component1();
                        int idx = ((Number) pair2.component2()).intValue();
                        if (flag) {
                            NebulaClient.INSTANCE.getLOGGER().info("Loaded the pathfinder map for " + text + " (" + idx + " chunks).");
                        }
                        cachedActive = true;
                    }
                    label = text;
                    active = true;
                    return Unit.INSTANCE;
                }
            }
        }
    }

    private void handlePath(Path path, Path path2) {
      try {
        try {
            CopyOption[] copyOptions = new CopyOption[] { StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING };
            Files.move(path, path2, copyOptions);
        } catch (AtomicMoveNotSupportedException ex) {
            CopyOption[] copyOptions2 = new CopyOption[] { StandardCopyOption.REPLACE_EXISTING };
            Files.move(path, path2, copyOptions2);
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final class LoadTaskCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object value;

        public Object activeValue;

        public int counter;

        public Object receiver;

        @Override
        public final Object invokeSuspend(Object param1) {
            CoroutineScope scope = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            ChannelIterator iter = null;
            boolean hasNextResult = false;
            int resumeState = this.counter;

            switch (resumeState) {
                case 0:
                    ResultKt.throwOnFailure(param1);
                    break;
                case 1:
                    iter = (ChannelIterator) this.value;
                    try {
                        ResultKt.throwOnFailure(param1);
                        hasNextResult = (Boolean) param1;
                    } catch (CancellationException ex) {
                        throw ex;
                    } catch (Throwable ex) {
                        NebulaClient.INSTANCE.getLOGGER().error("World cache worker failed and will restart.", ex);
                        try {
                            NebulaChatLogger.processTextPrimary("World cache worker failed and is restarting automatically.");
                        } catch (Throwable ignored) {
                        }
                        this.receiver = scope;
                        this.value = null;
                        this.activeValue = null;
                        this.counter = 3;
                        if (DelayKt.delay(200L, this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        resumeState = 0;
                    }
                    break;
                case 2:
                    iter = (ChannelIterator) this.value;
                    try {
                        ResultKt.throwOnFailure(param1);
                    } catch (CancellationException ex) {
                        throw ex;
                    } catch (Throwable ex) {
                        NebulaClient.INSTANCE.getLOGGER().error("World cache worker failed and will restart.", ex);
                        try {
                            NebulaChatLogger.processTextPrimary("World cache worker failed and is restarting automatically.");
                        } catch (Throwable ignored) {
                        }
                        this.receiver = scope;
                        this.value = null;
                        this.activeValue = null;
                        this.counter = 3;
                        if (DelayKt.delay(200L, this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        resumeState = 0;
                    }
                    break;
                case 3:
                    ResultKt.throwOnFailure(param1);
                    resumeState = 0;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            while (resumeState == 1 || resumeState == 2 || CoroutineScopeKt.isActive(scope)) {
                try {
                    if (resumeState == 0) {
                        iter = PathfindingMapCache.getChannel().iterator();
                    }
                    while (true) {
                        if (resumeState != 1) {
                            resumeState = 0;
                            this.receiver = scope;
                            this.value = iter;
                            this.activeValue = null;
                            this.counter = 1;
                            Object res = iter.hasNext(this);
                            if (res == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            hasNextResult = (Boolean) res;
                        }
                        resumeState = 0;
                        if (!hasNextResult) {
                            break;
                        }
                        iter.next();
                        this.receiver = scope;
                        this.value = iter;
                        this.activeValue = null;
                        this.counter = 2;
                        if (PathfindingMapCache.resolvePathfindingMapCacheNow(PathfindingMapCache.INSTANCE, this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                } catch (CancellationException ex) {
                    throw ex;
                } catch (Throwable ex) {
                    resumeState = 0;
                    NebulaClient.INSTANCE.getLOGGER().error("World cache worker failed and will restart.", ex);
                    try {
                        NebulaChatLogger.processTextPrimary("World cache worker failed and is restarting automatically.");
                    } catch (Throwable ignored) {
                    }
                    this.receiver = scope;
                    this.value = null;
                    this.activeValue = null;
                    this.counter = 3;
                    if (DelayKt.delay(200L, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
            }

            return Unit.INSTANCE;
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((PathfindingMapCache.LoadTaskCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCoroutineScope((CoroutineScope) obj, (Continuation) obj2);
        }

        public LoadTaskCoroutine(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            PathfindingMapCache.LoadTaskCoroutine loadTaskCoroutine = new PathfindingMapCache.LoadTaskCoroutine(continuation);
            loadTaskCoroutine.receiver = obj;
            return loadTaskCoroutine;
        }
    }

    public static final class AsyncFetchCoroutine extends SuspendLambda implements Function1<Object, Object> {

        public int label;

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    PathfindingMapCache pathfindingMapCache = PathfindingMapCache.INSTANCE;
                    try {
                        pathfindingMapCache.updateMapCache();
                        Object item = KotlinResultUtils.of(Unit.INSTANCE);
                    } catch (Throwable throwable) {
                        Object item2 = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        public final Object resolveFetchCoroutine(Continuation continuation) {
            return ((PathfindingMapCache.AsyncFetchCoroutine) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFetchCoroutine((Continuation) obj);
        }

        public AsyncFetchCoroutine(Continuation continuation) {
            super(1, continuation);
        }

        @Override
        public final Continuation create(Continuation continuation) {
            return new PathfindingMapCache.AsyncFetchCoroutine(continuation);
        }
    }

    public static final class CachedChunkRegion {

        public final long lastTimestamp;

        public final int counter;

        public final int activeCounter;

        public final int currentCounter;

        public final int primaryCounter;

        public final int secondaryCounter;

        public final int cachedCounter;

        public final int getCounter() {
            return this.counter;
        }

        public final int getCurrentCounter() {
            return this.currentCounter;
        }

        public final int getActiveCounter() {
            return this.activeCounter;
        }

        public CachedChunkRegion(long lastTimestamp2, int counter2, int activeCounter2, int currentCounter2, int primaryCounter2, int secondaryCounter2, int cachedCounter2) {
            this.lastTimestamp = lastTimestamp2;
            this.counter = counter2;
            this.activeCounter = activeCounter2;
            this.currentCounter = currentCounter2;
            this.primaryCounter = primaryCounter2;
            this.secondaryCounter = secondaryCounter2;
            this.cachedCounter = cachedCounter2;
        }

        @Override
        public String toString() {
            String str;
            if (this.activeCounter == Integer.MIN_VALUE) {
                str = "chunk " + this.counter + " " + this.currentCounter;
            } else {
                label23: {
                    ClientLevel level = MinecraftAccessor.getLevel();
                    if (level != null) {
                        BlockState blockState = level.getBlockState(new BlockPos(this.counter, this.activeCounter, this.currentCounter));
                        if (blockState != null) {
                            Block block = blockState.getBlock();
                            if (block != null) {
                                MutableComponent name = block.getName();
                                if (name != null) {
                                    str = name.getString();
                                    break label23;
                                }
                            }
                        }
                    }
                    str = null;
                }
                int currentCounter2 = this.currentCounter;
                int activeCounter2 = this.activeCounter;
                int counter2 = this.counter;
                str = str + " at " + counter2 + " " + activeCounter2 + " " + currentCounter2;
            }
            return str;
        }

        public final int getPrimaryCounter() {
            return this.primaryCounter;
        }

        public final int getCachedCounter() {
            return this.cachedCounter;
        }

        public final int getSecondaryCounter() {
            return this.secondaryCounter;
        }

        public final long getLastTimestamp() {
            return this.lastTimestamp;
        }
    }

    public static final class ChunkSectionSnapshot {

        public final long lastTimestamp;

        public final int counter;

        public final int activeCounter;

        public final int currentCounter;

        public final PalettedContainer[] palettedContainerArray;

        public final int getCurrentCounter() {
            return this.currentCounter;
        }

        public final long getLastTimestamp() {
            return this.lastTimestamp;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final int getActiveCounter() {
            return this.activeCounter;
        }

        public final PalettedContainer[] getPalettedContainerArray() {
            return this.palettedContainerArray;
        }

        public ChunkSectionSnapshot(long lastTimestamp2, int counter2, int activeCounter2, int currentCounter2, PalettedContainer[] palettedContainerArray2) {
            this.lastTimestamp = lastTimestamp2;
            this.counter = counter2;
            this.activeCounter = activeCounter2;
            this.currentCounter = currentCounter2;
            this.palettedContainerArray = palettedContainerArray2;
        }
    }

    public static final class LoadMapContinuation extends ContinuationImpl {

        public Object value;

        public Object activeValue;

        public Object currentValue;

        public Object result;

        public final PathfindingMapCache this$0;

        public int counter;

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.counter |= Integer.MIN_VALUE;
            return PathfindingMapCache.resolvePathfindingMapCache(this.this$0, this);
        }

        public LoadMapContinuation(PathfindingMapCache this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }
    }

    public static final class SaveMapContinuation extends ContinuationImpl {

        public long lastTimestamp;

        public Object value;

        public Object result;

        public final PathfindingMapCache this$0;

        public int counter;

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.counter |= Integer.MIN_VALUE;
            return PathfindingMapCache.resolvePathfindingMapCacheNow(this.this$0, this);
        }

        public SaveMapContinuation(PathfindingMapCache this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }
    }

    public static final class CompactSectionPalette {

        public final short[] shortValArray;


        public final BlockState resolveBlockStateSerializer(int idx, int index, int offset) {
            short mask = this.shortValArray.length == 1 ? this.shortValArray[0] : this.shortValArray[(index & 15) << 8 | (offset & 15) << 4 | idx & 15];
            return Block.stateById(mask & '\uffff');
        }

        public CompactSectionPalette(short[] shortValArray2) {
            this.shortValArray = shortValArray2;
        }
    }

   public final static class LegacyCacheCleaner {
      public static final PathfindingMapCache.LegacyCacheCleaner INSTANCE = new PathfindingMapCache.LegacyCacheCleaner();
      public static final File nebulaPathfindingCache = new File("Nebula/Pathfinding/cache");

      public final void setFile(File file2) {
         IntRef intRef = new IntRef();
         LongRef longRef = new LongRef();
         File file3 = new File(file2, ".global-source");
         if (file3.isFile()) {

            Object obj;
            try {
               obj = this;
               String str = (String)CollectionsKt.firstOrNull(KotlinReflectBridge.FilesKt_readLines$default(file3, null, 1, null));
               obj = KotlinResultUtils.of(str != null ? KotlinReflectBridge.StringsKt_substringBefore$default_2(str, ':', null, 2, null) : null);
            } catch (Throwable throwable) {
               obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }

            String text = (String)(KotlinResultUtils.isFailure(obj) ? null : obj);
            if (text != null && AssetRepository.INSTANCE.matchesMatchPattern(text)) {
               int idx = intRef.element++;
            }

            handleIntRef(intRef, longRef, file3);
         }

         File[] files = new File[]{file2, nebulaPathfindingCache};
         Iterable iterable = CollectionsKt.listOf(files);
         HashSet set = new HashSet();
         ArrayList list = new ArrayList();

         for (Object item : iterable) {
            File file4 = (File)item;

            Object item3;
            try {
               item3 = KotlinResultUtils.of(file4.getCanonicalPath());
            } catch (Throwable throwable2) {
               item3 = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
            }

            String absolutePath = file4.getAbsolutePath();
            String text2 = (String)(KotlinResultUtils.isFailure(item3) ? absolutePath : item3);
            if (set.add(text2)) {
               list.add(item);
            }
         }

         for (File file5 : ((Iterable<java.io.File>)(list))) {
            File[] files2 = file5.listFiles();
            File[] files3 = files2;
            if (files2 == null) {
               files3 = new File[0];
            }

            File[] files4 = files3;
            int index = 0;

            for (int i = files4.length; index < i; index++) {
               File file6 = files4[index];
               if (file6.isFile() && Objects.equals(FilesKt.getExtension(file6), "dat")) {
                  handleIntRef(intRef, longRef, file6);
               } else if (file6.isDirectory()) {
                  List list2 = SequencesKt.toList(SequencesKt.filter(FilesKt.walkBottomUp(file6), ((kotlin.jvm.functions.Function1) file -> { try { return PathfindingMapCache.LegacyCacheCleaner.canFile(file6, (java.io.File) file); } catch (Throwable _ex) { throw KotlinResultUtils.sneakyThrow(_ex); } })));
                  Iterable iterable2 = list2;
                  boolean matched;
                  if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                     matched = true;
                  } else {
                     Iterator it = iterable2.iterator();

                     matched = true;
                     while (it.hasNext()) {

                        Object item4 = it.next();
                        File file7 = (File)item4;
                        if (!file7.isDirectory() && !Objects.equals(FilesKt.getExtension(file7), "dat")) {
                           matched = false;
                           break;
                        }
                     }
                  }

                  if (matched) {
                     iterable2 = list2;

                     for (Object item2 : iterable2) {
                        File file8 = (File)item2;
                        if (file8.isFile()) {
                           handleIntRef(intRef, longRef, file8);
                        } else {
                           file8.delete();
                        }
                     }

                     file6.delete();
                  }
               }
            }
         }

         if (intRef.element > 0) {
            Logger logger = NebulaClient.INSTANCE.getLOGGER();
            long val = longRef.element / (long)1024;
            int element = intRef.element;
            logger.info("Deleted " + element + " files the old pathfinder left (" + val + " KiB).");
         }
      }

      public static final boolean canFile(File file, File file2) {
         return !Objects.equals(file2, file);
      }

      private static final void handleIntRef(IntRef intRef, LongRef longRef, File file) {
         long count = file.length();
         if (file.delete()) {
            int idx = intRef.element++;
            longRef.element += count;
         }
      }
   }
}
