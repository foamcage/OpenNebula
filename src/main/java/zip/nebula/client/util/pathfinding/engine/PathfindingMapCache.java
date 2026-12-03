package zip.nebula.client.util.pathfinding.engine;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.channels.Channel;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.assets.AssetArchiveReader;
import zip.nebula.client.assets.AssetRepository;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.ChunkEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.module.misc.PathfindingModule;
import zip.nebula.client.skyblock.area.HypixelServerDetector;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.io.ClientFileStore;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.cache.MapCacheArchiveManager;
import zip.nebula.client.util.pathfinding.engine.cache.MapCacheCoroutines;
import zip.nebula.client.util.pathfinding.engine.cache.MapCacheSectionCodec;
import zip.nebula.client.util.pathfinding.grid.BlockStateTableSerializer;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsProfileTracker;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class PathfindingMapCache {
    public static final PathfindingMapCache INSTANCE = new PathfindingMapCache();
    public static final File cache = ClientFileStore.INSTANCE.resolveDirectory(
            PathfindingModule.INSTANCE.getConfigManager().getBaseDir(),
            "cache"
    );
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
    private static volatile long lastPeriodicSaveMs = 0L;
    private static volatile int lastSavedChunkCount = 0;
    private static final long PERIODIC_SAVE_INTERVAL_MS = 30_000L;

    static {
        SkyBlockProfileTracker.Stage[] transientStages = new SkyBlockProfileTracker.Stage[]{
                SkyBlockProfileTracker.Stage.UNKNOWN,
                SkyBlockProfileTracker.Stage.DUNGEON,
                SkyBlockProfileTracker.Stage.KUUDRAS_HOLLOW,
                SkyBlockProfileTracker.Stage.GLACITE_MINESHAFT,
                SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS,
                SkyBlockProfileTracker.Stage.PRIVATE_ISLAND
        };
        ITEMS = CollectionsKt.listOf(transientStages);
        INSTANCE.scheduleJob();
        ShutdownHookManager.INSTANCE.registerCloseHook(new MapCacheCoroutines.AsyncFetchCoroutine(null));
    }

    public final void updateMapCache() {
        String activeLabel = label;
        if (activeLabel == null || !cachedActive || !NativePathfinderBridge.INSTANCE.isReady()) {
            return;
        }
        SkyBlockProfileTracker.Stage matchingStage = findStageByText(activeLabel);
        if (matchingStage == null) {
            return;
        }
        int savedChunks = NativePathfinderBridge.INSTANCE.saveMapCacheFile(this.resolveFile(matchingStage).getAbsolutePath());
        if (savedChunks > 0) {
            lastSavedChunkCount = savedChunks;
            lastPeriodicSaveMs = System.currentTimeMillis();
            NebulaClient.INSTANCE.getLOGGER().info(
                    "Saved the pathfinder map for " + activeLabel + " (" + savedChunks + " chunks)."
            );
        }
    }

    private static SkyBlockProfileTracker.Stage findStageByText(String stageText) {
        for (Object item : SkyBlockProfileTracker.Stage.getEntries()) {
            SkyBlockProfileTracker.Stage stage = (SkyBlockProfileTracker.Stage) item;
            if (Objects.equals(stage.getText(), stageText)) {
                return stage;
            }
        }
        return null;
    }

    public final long getActiveLastTimestamp() {
        return activeLastTimestamp;
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        BlockPos pos = changed.getPos();
        concurrentMap.put(pos.asLong(), Block.getId(changed.getNewState()));
        KotlinReflectBridge.Channel_trySend_JP2dKIU(channel, Unit.INSTANCE);
        if (!this.hasEquivalentCollisionAndFluid(changed.getLevel(), pos, changed.getOldState(), changed.getNewState())) {
            this.recordModifiedRegion(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
        }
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

    public static final boolean findBestItems(List list, String expectedRevision) {
        return MapCacheArchiveManager.isRevisionUpToDate(cache, list, expectedRevision);
    }

    private boolean shouldMapCache() {
        if (SkyBlockProfileTracker.INSTANCE.isActive()) {
            return true;
        }
        String rawServer = HypixelServerDetector.INSTANCE.getText();
        if (rawServer == null) {
            return false;
        }
        String host = KotlinReflectBridge.StringsKt_substringBefore$default_2(
                rawServer.toLowerCase(Locale.ROOT),
                ':',
                null,
                2,
                null
        );
        return host != null && (host.endsWith("hypixel.net") || host.endsWith("hypixel.io"));
    }

    private SkyBlockProfileTracker.Stage resolveActiveStage() {
        if (MinecraftAccessor.getInstance().hasSingleplayerServer() || !this.shouldMapCache()) {
            return SkyBlockProfileTracker.Stage.UNKNOWN;
        }
        if (!SkyBlockProfileTracker.INSTANCE.isAltActive()) {
            return null;
        }
        if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            return SkyBlockProfileTracker.INSTANCE.getEntry();
        }
        return SkyBlockProfileTracker.Stage.UNKNOWN;
    }

    public final Pair resolvePairValue(int chunkRadius) {
        return MapCacheSectionCodec.exportLoadedChunksAroundPlayer(cache, chunkRadius);
    }

    public static Pair resolvePairValue(PathfindingMapCache mapCache, int chunkRadius, int mask, Object marker) {
        int resolvedRadius = (mask & 1) != 0 ? 8 : chunkRadius;
        return mapCache.resolvePairValue(resolvedRadius);
    }

    public static final Object resolvePathfindingMapCache(PathfindingMapCache mapCache, Continuation continuation) {
        return mapCache.resolveMapCache(continuation);
    }

    @Subscribe
    public final void onUnload(ChunkEvent.Unload unload) {
        LevelChunk chunk = unload.getChunk();
        if (chunk == null) {
            return;
        }
        if (strategy == null) {
            strategy = PalettedContainerFactory.create(unload.getLevel().registryAccess()).blockStatesStrategy();
        }
        pendingQueue.add(MapCacheSectionCodec.snapshotUnloadedChunk(atomicCounter.get(), chunk));
        long packedChunkPos = ChunkPos.pack(chunk.getPos().x(), chunk.getPos().z());
        if (activeConcurrentMap.containsKey(packedChunkPos)) {
            TRACKED_SET.add(packedChunkPos);
        }
        KotlinReflectBridge.Channel_trySend_JP2dKIU(channel, Unit.INSTANCE);
        this.recordModifiedRegion(
                chunk.getPos().getMinBlockX(),
                Integer.MIN_VALUE,
                chunk.getPos().getMinBlockZ(),
                chunk.getPos().getMaxBlockX(),
                Integer.MAX_VALUE,
                chunk.getPos().getMaxBlockZ()
        );
    }

    public final void updateMapCacheNow() {
        cachedActive = false;
        MapCacheArchiveManager.deleteCachedHlwFiles(cache);
        secondaryActive = false;
        this.updateMapCacheSafe();
    }

    public static final Channel getChannel() {
        return channel;
    }

    private File resolveFile(SkyBlockProfileTracker.Stage stage) {
        return new File(cache, stage.getText() + ".hlw");
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        SkyBlockProfileTracker.Stage stage = this.resolveActiveStage();
        if (stage == null) {
            return;
        }
        Pair currentPair = pairValue;
        SkyBlockProfileTracker.Stage priorStage = currentPair != null
                ? (SkyBlockProfileTracker.Stage) currentPair.getSecond()
                : null;
        boolean transitionedFromUnknown = priorStage == SkyBlockProfileTracker.Stage.UNKNOWN
                && stage != SkyBlockProfileTracker.Stage.UNKNOWN;
        if (currentPair == null || transitionedFromUnknown) {
            if (transitionedFromUnknown) {
                this.updateMapCacheSafe();
            }
            pairValue = TuplesKt.to(atomicCounter.get(), stage);
            KotlinReflectBridge.Channel_trySend_JP2dKIU(channel, Unit.INSTANCE);
        }
        ClientLevel level = MinecraftAccessor.getLevel();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (level != null && player != null) {
            this.tickEntityAndChunkTracking(level, player);
        }
    }

    public final File getFile() {
        File tableFile = new File(cache, "table.bin");
        FilesKt.writeBytes(tableFile, BlockStateTableSerializer.INSTANCE.serializeBlockStateTable());
        return tableFile;
    }

    public final String formatForgotten(long sinceTimestamp, AABB bounds) {
        return MapCacheSectionCodec.formatForgottenRegion(sinceTimestamp, currentLastTimestamp, queue, bounds);
    }

    private Job scheduleJob() {
        return CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new MapCacheCoroutines.LoadTaskCoroutine(null));
    }

    private void sendMovementProfile(WalkCosts walkCosts) {
        NativePathfinderBridge.INSTANCE.updateMovementProfile(walkCosts);
        PathfinderSessionLogger.INSTANCE.applyText(
                "Player profile sent: jump " + walkCosts.getJumpHeight()
                        + " high at " + walkCosts.getJumpVelocity() + " b/t"
                        + ", sprint " + walkCosts.getSprintSpeed() + " b/t"
                        + ", leap " + walkCosts.getLeap()
                        + ", water " + walkCosts.getLiquidStep() + "/" + walkCosts.getLiquidTransition()
        );
    }

    private MapCacheCoroutines.LoadMapContinuation unwrapLoadContinuation(Continuation continuation) {
        if (continuation instanceof MapCacheCoroutines.LoadMapContinuation existing
                && (existing.counter & Integer.MIN_VALUE) != 0) {
            existing.counter -= Integer.MIN_VALUE;
            return existing;
        }
        return new MapCacheCoroutines.LoadMapContinuation(this, continuation);
    }

    private Object resolveMapCache(Continuation continuation) {
        // OpenNebula runs offline without Nebula's authenticated remote asset CDN (world-cache.zip HTTP 401);
        // use the local on-disk .hlw caches in `cache` directly without stalling startup on a 401 request.
        cache.mkdirs();
        return Unit.INSTANCE;
    }

    private Object startArchiveInstallAsync(MapCacheCoroutines.LoadMapContinuation cont) {
        Path revisionMarker = FilesKt.resolve(cache, ".shipped-revision").toPath();
        Path legacyShippedMaps = FilesKt.resolve(cache, ".shipped-maps").toPath();
        List<String> revisionLines = MapCacheArchiveManager.readAllLinesOrEmpty(revisionMarker);
        Function1 checkUpToDate = rev -> findBestItems(revisionLines, (String) rev);
        Function2 installBlock = (rev, reader) -> handlePath(
                revisionMarker,
                revisionLines,
                legacyShippedMaps,
                (String) rev,
                (AssetArchiveReader) reader
        );
        cont.value = SpillingKt.nullOutSpilledVariable(revisionMarker);
        cont.activeValue = SpillingKt.nullOutSpilledVariable(legacyShippedMaps);
        cont.currentValue = SpillingKt.nullOutSpilledVariable(revisionLines);
        cont.counter = 1;
        return AssetRepository.INSTANCE.executeAsyncAlt("world-cache.zip", checkUpToDate, installBlock, cont);
    }

    private MapCacheCoroutines.SaveMapContinuation unwrapSaveContinuation(Continuation continuation) {
        if (continuation instanceof MapCacheCoroutines.SaveMapContinuation existing
                && (existing.counter & Integer.MIN_VALUE) != 0) {
            existing.counter -= Integer.MIN_VALUE;
            return existing;
        }
        return new MapCacheCoroutines.SaveMapContinuation(this, continuation);
    }

    private Object resolveMapCacheNow(Continuation continuation) {
        MapCacheCoroutines.SaveMapContinuation cont = this.unwrapSaveContinuation(continuation);
        Object result = cont.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();

        if (cont.counter == 3) {
            long expectedGeneration = cont.lastTimestamp;
            List<Long> trackedChunks = (List<Long>) cont.value;
            ResultKt.throwOnFailure(result);
            MapCacheSectionCodec.flushBlockUpdates(concurrentMap, expectedGeneration, atomicCounter.get());
            MapCacheSectionCodec.syncTrackedShulkerChunks(trackedChunks, activeConcurrentMap);
            return Unit.INSTANCE;
        }

        int statusIndex = cont.counter;
        if (statusIndex == 0) {
            ResultKt.throwOnFailure(result);
            if (!this.ensureEnginePaletteInitialized()) {
                return Unit.INSTANCE;
            }
            if (!secondaryActive) {
                MapCacheArchiveManager.cleanLegacyCacheFiles(cache);
                cont.counter = 1;
                if (this.resolveMapCache(cont) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                secondaryActive = true;
            }
            cont.counter = 2;
            if (this.activatePendingStageWorld(cont) == coroutineSuspended) {
                return coroutineSuspended;
            }
        } else if (statusIndex == 1) {
            ResultKt.throwOnFailure(result);
            secondaryActive = true;
            cont.counter = 2;
            if (this.activatePendingStageWorld(cont) == coroutineSuspended) {
                return coroutineSuspended;
            }
        } else if (statusIndex == 2) {
            ResultKt.throwOnFailure(result);
        } else {
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }

        return this.drainPendingBatchesAndUpdates(cont, coroutineSuspended);
    }

    private boolean ensureEnginePaletteInitialized() {
        if (primaryActive) {
            primaryActive = false;
            this.updateMapCache();
        }
        if (currentActive) {
            return true;
        }
        if (!NativePathfinderBridge.INSTANCE.isReady()) {
            return false;
        }
        PathfinderTuningLoader.INSTANCE.updateTuningLoaderNow();
        currentActive = NativePathfinderBridge.INSTANCE.loadBlockRegistryPalette(
                BlockStateTableSerializer.INSTANCE.serializeBlockStateTable()
        );
        if (!currentActive) {
            NebulaClient.INSTANCE.getLOGGER().error("The pathfinder refused the block table.");
        }
        return currentActive;
    }

    private Object drainPendingBatchesAndUpdates(
            MapCacheCoroutines.SaveMapContinuation cont,
            Object coroutineSuspended
    ) {
        WalkCosts pendingProfile = (WalkCosts) atomicReference.getAndSet(null);
        if (pendingProfile != null) {
            this.sendMovementProfile(pendingProfile);
        }
        if (!active) {
            return Unit.INSTANCE;
        }

        long generation = atomicCounter.get();
        List<Long> trackedChunks = CollectionsKt.toList(TRACKED_SET);
        TRACKED_SET.removeAll(CollectionsKt.toSet(trackedChunks));

        while (true) {
            List<MapCacheSectionCodec.ChunkSectionSnapshot> batch = this.pollGenerationBatch(generation, 64);
            if (!batch.isEmpty()) {
                MapCacheSectionCodec.uploadChunkBatch(batch, strategy);
                continue;
            }
            if (!concurrentMap.isEmpty()) {
                cont.value = trackedChunks;
                cont.lastTimestamp = generation;
                cont.counter = 3;
                if (KotlinStdlib.delayDuration(TIMEOUT_DURATION, cont) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                MapCacheSectionCodec.flushBlockUpdates(concurrentMap, generation, atomicCounter.get());
            }
            MapCacheSectionCodec.syncTrackedShulkerChunks(trackedChunks, activeConcurrentMap);
            this.savePeriodicallyIfDirty();
            return Unit.INSTANCE;
        }
    }

    private void savePeriodicallyIfDirty() {
        if (!cachedActive || label == null || !NativePathfinderBridge.INSTANCE.isReady()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastPeriodicSaveMs < PERIODIC_SAVE_INTERVAL_MS) {
            return;
        }
        lastPeriodicSaveMs = now;
        NativePathfinderBridge.WalkIndexStatus status = NativePathfinderBridge.INSTANCE.getWalkIndexStatus();
        if (status != null && status.chunkCount() > lastSavedChunkCount) {
            this.updateMapCache();
        }
    }

    private List<MapCacheSectionCodec.ChunkSectionSnapshot> pollGenerationBatch(long generation, int maxSize) {
        List<MapCacheSectionCodec.ChunkSectionSnapshot> batch = new ArrayList<>(maxSize);
        while (batch.size() < maxSize) {
            MapCacheSectionCodec.ChunkSectionSnapshot snapshot =
                    (MapCacheSectionCodec.ChunkSectionSnapshot) pendingQueue.poll();
            if (snapshot == null) {
                break;
            }
            if (snapshot.getGeneration() == generation) {
                batch.add(snapshot);
            }
        }
        return batch;
    }

    public final void setWalkCosts(WalkCosts walkCosts) {
        atomicReference.set(walkCosts);
        KotlinReflectBridge.Channel_trySend_JP2dKIU(channel, Unit.INSTANCE);
    }

    private void recordModifiedRegion(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        activeLastTimestamp++;
        queue.addLast(new MapCacheSectionCodec.CachedChunkRegion(
                activeLastTimestamp,
                minX,
                minY,
                minZ,
                maxX,
                maxY,
                maxZ
        ));
        if (queue.size() > 512) {
            MapCacheSectionCodec.CachedChunkRegion evicted =
                    (MapCacheSectionCodec.CachedChunkRegion) queue.removeFirst();
            currentLastTimestamp = evicted.getLastTimestamp();
        }
    }

    public static final boolean canClientLevel(ClientLevel level, double playerX, double playerZ, Long packedChunkPos) {
        return !MapCacheSectionCodec.isChunkLoadedWithinRadius(
                level,
                ChunkPos.getX(packedChunkPos),
                ChunkPos.getZ(packedChunkPos),
                playerX,
                playerZ
        );
    }

    public final boolean hasBounds(long sinceTimestamp, AABB bounds) {
        return this.formatForgotten(sinceTimestamp, bounds) != null;
    }

    public final void updateMapCacheSafe() {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return;
        }
        atomicCounter.incrementAndGet();
        active = false;
        pairValue = null;
        label = null;
        pendingQueue.clear();

        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        BlockPos playerPos = player.blockPosition();
        if (playerPos == null) {
            return;
        }
        ChunkPos centerChunk = ChunkPos.containing(playerPos);
        int viewRadius = ((Number) MinecraftAccessor.getInstance().options.renderDistance().get()).intValue() + 1;
        this.enqueueLoadedChunksAround(level, centerChunk.x(), centerChunk.z(), viewRadius);
    }

    private void enqueueLoadedChunksAround(ClientLevel level, int centerChunkX, int centerChunkZ, int radius) {
        for (int chunkX = centerChunkX - radius; chunkX <= centerChunkX + radius; chunkX++) {
            for (int chunkZ = centerChunkZ - radius; chunkZ <= centerChunkZ + radius; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunk(chunkX, chunkZ, false);
                if (chunk != null) {
                    this.onUnload(new ChunkEvent.Unload(level, chunk));
                }
            }
        }
    }

    public static final Object resolvePathfindingMapCacheNow(PathfindingMapCache mapCache, Continuation continuation) {
        return mapCache.resolveMapCacheNow(continuation);
    }

    private void tickEntityAndChunkTracking(ClientLevel level, LocalPlayer player) {
        lastTimestamp++;
        MapCacheSectionCodec.refreshNearbyLoadedChunkTimestamps(level, player.getX(), player.getZ(), lastTimestamp, cacheMap);
        boolean changed = MapCacheSectionCodec.updateShulkerObstacles(
                level,
                lastTimestamp,
                cacheMap,
                activeConcurrentMap,
                longOpenHashSet,
                TRACKED_SET
        );
        if (changed) {
            KotlinReflectBridge.Channel_trySend_JP2dKIU(channel, Unit.INSTANCE);
        }
    }

    public final BlockState resolveBlockStateSerializer(BlockPos pos) {
        if (!NativePathfinderBridge.INSTANCE.isReady() || !active) {
            return null;
        }
        int blockStateId = NativePathfinderBridge.INSTANCE.getBlockStateId(pos);
        return blockStateId < 0 ? null : Block.stateById(blockStateId);
    }

    private boolean hasEquivalentCollisionAndFluid(
            ClientLevel level,
            BlockPos pos,
            BlockState oldState,
            BlockState newState
    ) {
        return Objects.equals(oldState.getBlock(), newState.getBlock())
                && Objects.equals(oldState.getFluidState(), newState.getFluidState())
                && Objects.equals(
                        oldState.getCollisionShape(level, pos).toAabbs(),
                        newState.getCollisionShape(level, pos).toAabbs()
                );
    }

    public static final Unit handlePath(
            Path revisionMarkerPath,
            List existingRevisionLines,
            Path legacyShippedMapsPath,
            String archiveRevision,
            AssetArchiveReader archiveReader
    ) {
        return MapCacheArchiveManager.installShippedArchive(
                cache,
                revisionMarkerPath,
                existingRevisionLines,
                legacyShippedMapsPath,
                archiveRevision,
                archiveReader
        );
    }

    public final CompactSectionPalette resolveCompactSectionPalette(int chunkX, int sectionY, int chunkZ) {
        if (!NativePathfinderBridge.INSTANCE.isReady() || !active) {
            return null;
        }
        short[] states = NativePathfinderBridge.INSTANCE.readChunkSectionStates(chunkX, chunkZ, sectionY);
        return states != null ? new CompactSectionPalette(states) : null;
    }

    public final LongOpenHashSet resolveLongOpenHashSet(WorldCachingHudFeature.ChunkBounds chunkBounds) {
        if (!NativePathfinderBridge.INSTANCE.isReady()) {
            return new LongOpenHashSet();
        }
        return new LongOpenHashSet(NativePathfinderBridge.INSTANCE.listCachedChunksInRect(
                chunkBounds.getMinChunkX(),
                chunkBounds.getMinChunkZ(),
                chunkBounds.getMaxChunkX(),
                chunkBounds.getMaxChunkZ()
        ));
    }

    public static final boolean dispatchHandlerCallback(Function1 callback, Object arg) {
        return (Boolean) callback.invoke(arg);
    }

    private Object activatePendingStageWorld(Continuation continuation) {
        Pair pending = pairValue;
        if (pending == null) {
            return Unit.INSTANCE;
        }
        long generation = ((Number) pending.component1()).longValue();
        SkyBlockProfileTracker.Stage stage = (SkyBlockProfileTracker.Stage) pending.component2();
        if (generation != atomicCounter.get()) {
            return Unit.INSTANCE;
        }
        String worldName = stage.getText();
        if (active && Objects.equals(label, worldName)) {
            return Unit.INSTANCE;
        }

        atomicReference.set(null);
        WalkCosts profile = PlayerPhysicsProfileTracker.INSTANCE.getPhysicsProfile();
        if (profile != null) {
            this.sendMovementProfile(profile);
        }

        if (NebulaRuntime.isPayload(stage, ITEMS)) {
            NativePathfinderBridge.INSTANCE.setActiveWorldName(worldName);
            cachedActive = false;
        } else {
            File mapFile = this.resolveFile(stage);
            Pair loadResult = NativePathfinderBridge.INSTANCE.loadMapCacheFile(worldName, mapFile.getAbsolutePath());
            boolean loaded = (Boolean) loadResult.component1();
            int chunkCount = ((Number) loadResult.component2()).intValue();
            if (loaded) {
                lastSavedChunkCount = chunkCount;
                lastPeriodicSaveMs = System.currentTimeMillis();
                NebulaClient.INSTANCE.getLOGGER().info(
                        "Loaded the pathfinder map for " + worldName + " (" + chunkCount + " chunks)."
                );
            } else {
                lastSavedChunkCount = 0;
                lastPeriodicSaveMs = System.currentTimeMillis();
            }
            cachedActive = true;
        }
        label = worldName;
        active = true;
        return Unit.INSTANCE;
    }

    public static final class CompactSectionPalette {
        public final short[] shortValArray;

        public CompactSectionPalette(short[] shortValArray) {
            this.shortValArray = shortValArray;
        }

        public final BlockState resolveBlockStateSerializer(int x, int y, int z) {
            int packedIndex = ((y & 15) << 8) | ((z & 15) << 4) | (x & 15);
            short rawId = this.shortValArray.length == 1 ? this.shortValArray[0] : this.shortValArray[packedIndex];
            return Block.stateById(rawId & '\uffff');
        }
    }
}
