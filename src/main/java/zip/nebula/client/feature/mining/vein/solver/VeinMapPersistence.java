package zip.nebula.client.feature.mining.vein.solver;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.ChunkEvent;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.module.mining.MiningModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.mining.core.OreKind;
import zip.nebula.client.feature.mining.core.OreNode;
import zip.nebula.client.feature.mining.core.PackedMiningPos;
public final class VeinMapPersistence {
   public static final VeinMapPersistence.Companion COMPANION = new VeinMapPersistence.Companion(null);
   public final MiningVeinGraph context;
   public final VeinMapIndex veinMapIndex;
   public Function1 function;
   public final IdentityHashMap identityHashMap;
   public final LinkedHashSet orderedSet;
   public final HashSet seenSet;
   public LevelChunk levelChunk;
   public int tickCounter;
   public boolean enabled;
   public SkyBlockProfileTracker.Stage contextPrimary;
   public boolean enabledPrimary;
   public Function1 functionPrimary;
   public static final int COUNT = 8;
   public static final SkyBlockProfileTracker.Stage currentInner = SkyBlockProfileTracker.Stage.DWARVEN_MINES;
   public static final Object payload = new Object();
   public static final Object payloadPrimary = new Object();

   public static final Object getPayloadPrimary() {
      return payloadPrimary;
   }

   @Subscribe
   public final void onLoad(ChunkEvent.Load load) {
      ChunkPos pos = load.getChunk().getPos();
      this.orderedSet.remove(PackedMiningPos.INSTANCE.packChunkCoords(pos.x(), pos.z()));
      if (Objects.equals(this.levelChunk != null ? this.levelChunk.getPos() : null, pos)) {
         this.levelChunk = null;
         this.seenSet.clear();
      }

      this.context.markChunkUnknown(pos.x(), pos.z());
   }

   private void resetState() {
      this.context.clear();
      this.veinMapIndex.resetState();
      this.orderedSet.clear();
      this.seenSet.clear();
      this.levelChunk = null;
      this.contextPrimary = null;
      this.enabled = true;
   }

   private void updateState() {
      if (SkyBlockProfileTracker.INSTANCE.isAltActive()) {
         SkyBlockProfileTracker.Stage stage = SkyBlockProfileTracker.INSTANCE.isSecondaryActive() ? SkyBlockProfileTracker.INSTANCE.getEntry() : SkyBlockProfileTracker.Stage.UNKNOWN;
         this.contextPrimary = stage;
         if (stage == currentInner) {
            File file = this.getFile();

            Object obj;
            try {
               obj = this;
               obj = KotlinResultUtils.of(file.exists() ? FilesKt.readBytes(file) : null);
            } catch (Throwable throwable) {
               obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }

            Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
            if (ex != null) {
               obj = ex;
               NebulaClient.INSTANCE.getLOGGER().error("Failed to load " + file.getName(), (Throwable)obj);
            }

            byte[] byteVals = (byte[])(KotlinResultUtils.isFailure(obj) ? null : obj);
            if (byteVals != null) {
               byte[] byteVals2 = byteVals;
               this.context.deserialize(byteVals2);
               this.enabled = true;
            }
         }
      }
   }

   public static final OreKind resolveOreKindForBlockState(BlockState blockState) {
      return null;
   }

   public static final VeinMapPersistence.Companion getCOMPANION() {
      return COMPANION;
   }

   private LevelChunk getLevelChunk() {
      ClientLevel level = MinecraftAccessor.getLevel();

      while (!this.orderedSet.isEmpty()) {
         long val = ((Number)CollectionsKt.first(this.orderedSet)).longValue();
         this.orderedSet.remove(Long.valueOf(val));
         int idx = PackedMiningPos.INSTANCE.unpackChunkX(val);
         int index = PackedMiningPos.INSTANCE.unpackChunkZ(val);
         if (level.getChunkSource().hasChunk(idx, index)) {
            this.tickCounter = 0;
            this.seenSet.clear();
            LevelChunk chunk = level.getChunk(idx, index);
            this.levelChunk = chunk;
            return chunk;
         }
      }

      return null;
   }

   private void updateStatePrimary() {
      this.enabled = false;
      ClientLevel level = MinecraftAccessor.getLevel();
      ChunkPos chunkPos = MinecraftAccessor.getPlayer().chunkPosition();
      int idx = ((Number)MinecraftAccessor.getInstance().options.renderDistance().get()).intValue() + 2;
      ArrayList list = new ArrayList();
      int index = chunkPos.x() - idx;
      int index2 = chunkPos.x() + idx;
      for (; index <= index2; index++) {
            int index3 = chunkPos.z() - idx;
            int index4 = chunkPos.z() + idx;
            for (; index3 <= index4; index3++) {
                  if (level.getChunkSource().hasChunk(index, index3)) {
                     list.add(PackedMiningPos.INSTANCE.packChunkCoords(index, index3));
                  }

            }

      }

      List list2 = list;
      if (list2.size() > 1) {
         CollectionsKt.sortWith(list2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         long cmpLongVal = ((Number)_cmpA1).longValue();
         int cmpIdx = PackedMiningPos.INSTANCE.unpackChunkX(cmpLongVal) - (chunkPos).x();
         int cmpIdx2 = PackedMiningPos.INSTANCE.unpackChunkZ(cmpLongVal) - (chunkPos).z();
         Comparable cmpComparable = cmpIdx * cmpIdx + cmpIdx2 * cmpIdx2;
         cmpLongVal = ((Number)_cmpB1).longValue();
         Comparable cmpComparable2 = cmpComparable;
         cmpIdx = PackedMiningPos.INSTANCE.unpackChunkX(cmpLongVal) - (chunkPos).x();
         cmpIdx2 = PackedMiningPos.INSTANCE.unpackChunkZ(cmpLongVal) - (chunkPos).z();
         return ComparisonsKt.compareValues(cmpComparable2, cmpIdx * cmpIdx + cmpIdx2 * cmpIdx2);
      }));
      }

      CollectionsKt.addAll(this.orderedSet, list);
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateStateFallback();
      this.resetState();
   }

   public final void setFunctionPrimary(Function1 functionPrimary2) {
      this.functionPrimary = functionPrimary2;
   }

   private void updateStateSecondary() {
      long nowNanos = System.nanoTime();

      while (System.nanoTime() - nowNanos < 3000000L) {
         LevelChunk levelChunk2 = this.levelChunk;
         if (this.levelChunk == null) {
            levelChunk2 = this.getLevelChunk();
            if (levelChunk2 == null) {
               return;
            }
         }

         LevelChunk levelChunk3 = levelChunk2;
         LevelChunkSection[] sections = levelChunk3.getSections();
         if (this.tickCounter >= sections.length) {
            this.applyLevelChunk(levelChunk3);
         } else {
            LevelChunkSection levelChunkSection = sections[this.tickCounter];
            int idx = levelChunk3.getMinY() + this.tickCounter * 16;
            int index = this.tickCounter++;
            if (!levelChunkSection.hasOnlyAir() && levelChunkSection.maybeHas(((java.util.function.Predicate) blockState -> VeinMapPersistence.matchesVeinMapPersistence(this, (BlockState) blockState)))) {
               for (int i = 0; i < 16; i++) {
                  for (int j = 0; j < 16; j++) {
                     for (int k = 0; k < 16; k++) {
                        OreKind oreKind = this.resolveOreKindForBlockStateSecondary(levelChunkSection.getBlockState(k, i, j));
                        if (oreKind != null) {
                           OreKind oreKind2 = oreKind;
                           long val = PackedMiningPos.INSTANCE
                              .packCoords(levelChunk3.getPos().getMinBlockX() + k, idx + i, levelChunk3.getPos().getMinBlockZ() + j);
                           this.seenSet.add(val);
                           this.context.upsertLiveBlock(val, oreKind2);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void applyLevelChunk(LevelChunk levelChunk2) {

      for (OreNode oreNode : ((Iterable<OreNode>)(CollectionsKt.toList(this.context.getBlocksInChunk(levelChunk2.getPos().x(), levelChunk2.getPos().z()))))) {
         if (!this.seenSet.contains(oreNode.getPackedPos())) {
            this.context.markBlockGone(oreNode.getPackedPos());
         }
      }

      this.levelChunk = null;
      this.seenSet.clear();
   }

   public final void resetState(Function1 function2) {
      this.updateStateExtra();
      this.function = function2;
      this.identityHashMap.clear();
      this.resetState();
      this.enabledPrimary = true;
      ClientEventBus.processPayloadPrimary(this);
   }

   private File getFile() {
      return FilesKt.resolve(MiningModule.INSTANCE.getConfigManager().getBaseDir(), "vein_map.dat");
   }

   public final boolean isInactive() {
      return !this.enabled && this.levelChunk == null && this.orderedSet.isEmpty();
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.contextPrimary == null) {
         this.updateState();
      }

      if (this.enabled) {
         this.updateStatePrimary();
      }

      this.updateStateSecondary();
   }

   public static final boolean matchesVeinMapPersistence(VeinMapPersistence veinMapPersistence, BlockState blockState) {
      return veinMapPersistence.resolveOreKindForBlockStateSecondary(blockState) != null;
   }

   public VeinMapPersistence(MiningVeinGraph context2, VeinMapIndex veinMapIndex2) {
      this.context = context2;
      this.veinMapIndex = veinMapIndex2;
      this.function = ((kotlin.jvm.functions.Function1) blockState -> VeinMapPersistence.resolveOreKindForBlockStatePrimary((BlockState) blockState));
      this.identityHashMap = new IdentityHashMap();
      this.orderedSet = new LinkedHashSet();
      this.seenSet = new HashSet();
   }

   @Subscribe
   public final void onChanged(BlockUpdateEvent.Changed changed) {
      BlockPos pos;
      long val;
      OreKind oreKind;
      boolean flag;
      label91: {
         pos = changed.getPos();
         val = PackedMiningPos.INSTANCE.packBlockPos(pos);
         oreKind = this.resolveOreKindForBlockStateSecondary(changed.getNewState());
         OreNode blockByPackedPos = this.context.getBlockByPackedPos(val);
         if (blockByPackedPos != null) {
            OreKind oreKind2 = blockByPackedPos.getOreKind();
            if (oreKind2 != null) {
               flag = oreKind2.isLeavesBedrock();
               break label91;
            }
         }

         flag = false;
      }

      boolean matched = flag
         && (
            this.resolveOreKindForBlockStateSecondary(changed.getOldState()) != null && Objects.equals(changed.getNewState().getBlock(), Blocks.BEDROCK)
               || Objects.equals(changed.getOldState().getBlock(), Blocks.BEDROCK) && oreKind != null
         );
      if (!matched) {
         BlockPos pos2 = pos.immutable();
         this.veinMapIndex.applyBlockPos(pos2);
         if (this.functionPrimary != null) {
            this.functionPrimary.invoke(pos2);
         }
      }

      label74: {
         if (this.levelChunk != null) {
            ChunkPos pos3 = this.levelChunk.getPos();
            if (pos3 != null) {
               ChunkPos chunkPos = pos3;
               flag = chunkPos.x() == pos.getX() >> 4 && chunkPos.z() == pos.getZ() >> 4;
               break label74;
            }
         }

         flag = false;
      }

      if (flag) {
         if (oreKind != null) {
            this.seenSet.add(val);
         } else {
            this.seenSet.remove(val);
         }
      }

      if (oreKind != null) {
         this.context.upsertLiveBlock(val, oreKind);
      } else {
         this.context.markBlockGone(val);
      }
   }

   private void updateStateFallback() {
      if (this.contextPrimary == currentInner && this.context.getDiscoveredCount() != 0) {
         byte[] byteVals = this.context.serialize();
         File file = this.getFile();
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new VeinMapPersistence.FailedSaveTask(file, byteVals, null));
      }
   }

   public static final OreKind resolveOreKindForBlockStatePrimary(BlockState blockState) {
      return null;
   }

   public final void updateStateExtra() {
      if (this.enabledPrimary) {
         ClientEventBus.processPayload(this);
         this.enabledPrimary = false;
         this.updateStateFallback();
         this.resetState();
         this.function = ((kotlin.jvm.functions.Function1) blockState -> VeinMapPersistence.resolveOreKindForBlockState((BlockState) blockState));
      }
   }

   private OreKind resolveOreKindForBlockStateSecondary(BlockState blockState) {
      Object obj = this.identityHashMap.get(blockState);
      if (obj != null) {
         return obj instanceof OreKind ? (OreKind)obj : null;
      } else {
         OreKind oreKind = (OreKind)this.function.invoke(blockState);
         Map identityHashMap2 = this.identityHashMap;
         Object item = oreKind;
         if (oreKind == null) {
            item = payload;
         }

         identityHashMap2.put(blockState, item);
         return oreKind;
      }
   }

   public final boolean isEnabledPrimary() {
      return this.enabledPrimary;
   }

   @Subscribe
   public final void onUnload(ChunkEvent.Unload unload) {
      this.orderedSet.add(PackedMiningPos.INSTANCE.packChunkCoords(unload.getChunk().getPos().x(), unload.getChunk().getPos().z()));
   }

   public static final class Companion {
      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final Object getPayload() {
         return VeinMapPersistence.getPayloadPrimary();
      }
   }

   public static final class FailedSaveTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public Object receiver;
      public final File file;
      public final byte[] codeArray;

      public FailedSaveTask(File file2, byte[] codeArray2, Continuation continuation) {
         super(2, continuation);
         this.file = file2;
         this.codeArray = codeArray2;
      }

      // $VF: Extended synchronized range to monitorexit
      @Override
      public final Object invokeSuspend(Object obj) {
         CoroutineScope receiver2 = (CoroutineScope)this.receiver;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               Object payload2 = VeinMapPersistence.getCOMPANION().getPayload();
               File file2 = this.file;
               byte[] codeArray2 = this.codeArray;
               synchronized (payload2) {

                  Object item;
                  try {
                     file2.getParentFile().mkdirs();
                     FilesKt.writeBytes(file2, codeArray2);
                     item = KotlinResultUtils.of(Unit.INSTANCE);
                  } catch (Throwable throwable) {
                     item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                  }

                  Throwable ex = KotlinResultUtils.exceptionOrNull(item);
                  if (ex != null) {
                     item = ex;
                     NebulaClient.INSTANCE.getLOGGER().error("Failed to save " + file2.getName(), (Throwable)item);
                  }

               }

               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         VeinMapPersistence.FailedSaveTask failedSaveTask = new VeinMapPersistence.FailedSaveTask(this.file, this.codeArray, continuation);
         failedSaveTask.receiver = obj;
         return failedSaveTask;
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((VeinMapPersistence.FailedSaveTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

}
