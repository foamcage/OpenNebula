package zip.nebula.client.feature.dungeonutils.room;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import kotlin.text.Charsets;
import kotlinx.serialization.SerializationException;
import kotlinx.serialization.internal.LinkedHashSetSerializer;
import kotlinx.serialization.json.Json;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
public final class DungeonRoomCatalog {
   public static final DungeonRoomCatalog INSTANCE = new DungeonRoomCatalog();
   public static final Set entries;
   public static final Map secondaryEntries;

   public final RoomData resolveSecondaryEntries(int idx) {
      return (RoomData)secondaryEntries.get(idx);
   }

   public final Pair resolvePair(int idx, int offset) {
      int index = MathKt.roundToInt((float)(idx - -185) / 32.0F);
      int index2 = MathKt.roundToInt((float)(offset - -185) / 32.0F);
      return new Pair(index * 32 + -185, index2 * 32 + -185);
   }

   public final DungeonRoom resolveEntry(BlockPos pos) {
      int idx = pos.getX() - -185 + 15 >> 5;
      int index = pos.getZ() - -185 + 15 >> 5;
      if (((0 <= idx) && (idx < 6)) && ((0 <= index) && (index < 6))) {
         DungeonGridCell orNull = (DungeonGridCell)ArraysKt.getOrNull(DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray(), idx * 2 + index * 22);
         return orNull instanceof DungeonRoom ? (DungeonRoom)orNull : null;
      } else {
         return null;
      }
   }

   public final LevelChunk resolveLevelChunk(int idx, int index) {
      ClientLevel level = MinecraftAccessor.getLevel();
      ChunkAccess chunkAccess = level != null ? level.getChunk(idx >> 4, index >> 4, ChunkStatus.FULL, false) : null;
      return chunkAccess instanceof LevelChunk ? (LevelChunk)chunkAccess : null;
   }

   public final boolean canHandleCount(int idx, int index) {
      return this.resolveLevelChunk(idx, index) != null;
   }

   public final Integer resolveCount(int idx, int index) {
      LevelChunk levelChunk = this.resolveLevelChunk(idx, index);
      if (levelChunk == null) {
         return null;
      } else {
         LevelChunk levelChunk2 = levelChunk;
         MutableBlockPos mutableBlockPos = new MutableBlockPos(idx, 0, index);
         return DungeonRoomCatalog.RoomColumnHasher.INSTANCE.hashColumn(((kotlin.jvm.functions.Function1) number -> DungeonRoomCatalog.resolveBlock(levelChunk2, mutableBlockPos, KotlinReflectBridge.unboxInt(number))));
      }
   }

   public final Integer resolveCountSecondary(int idx, int index) {
      LevelChunk levelChunk = this.resolveLevelChunk(idx, index);
      if (levelChunk == null) {
         return null;
      } else {
         LevelChunk levelChunk2 = levelChunk;
         MutableBlockPos mutableBlockPos = new MutableBlockPos(idx, 0, index);

         for (int i = 256; -1 < i; i--) {
            BlockState blockState = levelChunk2.getBlockState(mutableBlockPos.setY(i));
            if (!blockState.isAir() && !Objects.equals(blockState.getBlock(), Blocks.GOLD_BLOCK)) {
               return i;
            }
         }

         return 0;
      }
   }

   public static final Block resolveBlock(LevelChunk levelChunk, MutableBlockPos mutableBlockPos, int idx) {
      return levelChunk.getBlockState(mutableBlockPos.setY(idx)).getBlock();
   }

   static {
      try {
      Set set;
      try {
         Json json = NebulaRuntime.getJSON();
         InputStream inputStream = ((Resource)MinecraftAccessor.getInstance()
               .getResourceManager()
               .getResource(NebulaRuntime.resolveNebula("dungeons/rooms.json"))
               .get())
            .open();
         Charset UTF_8 = Charsets.UTF_8;
         Reader inputStreamReader = new InputStreamReader(inputStream, UTF_8);
         short shortVal = 8192;
         String str = TextStreamsKt.readText(inputStreamReader instanceof BufferedReader ? (BufferedReader)inputStreamReader : new BufferedReader(inputStreamReader, shortVal));
         json.getSerializersModule();
         set = (Set)json.decodeFromString(new LinkedHashSetSerializer(RoomData.COMPANION.createSerializer()), str);
      } catch (SerializationException ex) {
         NebulaClient.INSTANCE.getLOGGER().error("Error parsing room data.", ex);
         set = SetsKt.emptySet();
      } catch (IllegalArgumentException ex2) {
         NebulaClient.INSTANCE.getLOGGER().error("Error parsing rooms data.", ex2);
         set = SetsKt.emptySet();
      } catch (NoSuchElementException ex3) {
         NebulaClient.INSTANCE.getLOGGER().error("Error parsing rooms data.", ex3);
         set = SetsKt.emptySet();
      }

      entries = set;
      Iterable iterable = entries;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         RoomData roomData = (RoomData)item;
         Iterable cores = roomData.getCores();
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(cores, 10));

         for (Object item2 : cores) {
            int idx = ((Number)item2).intValue();
            list2.add(TuplesKt.to(idx, roomData));
         }

         Iterable iterable2 = (List)list2;
         CollectionsKt.addAll(list, iterable2);
      }

      secondaryEntries = MapsKt.toMap((List)list);
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public final static class RoomColumnHasher {
      public static final DungeonRoomCatalog.RoomColumnHasher INSTANCE = new DungeonRoomCatalog.RoomColumnHasher();
      public static final IdentityHashMap BLOCK_HASH_CACHE = new IdentityHashMap();
      public static final Set IGNORED_BLOCK_IDS;

      public final int hashColumn(Function1 callback) {
         int idx = 1;

         for (int i = 140; 11 < i; i--) {
            Block block = (Block)callback.invoke(i);
            Map map = BLOCK_HASH_CACHE;
            Object obj = map.get(block);
            Object item;
            if (obj == null) {
               String str = BuiltInRegistries.BLOCK.getKey(block).toString();
               Integer intVal = (!IGNORED_BLOCK_IDS.contains(str) && !str.endsWith("_planks")
                     ? str
                     : "minecraft:air")
                  .hashCode();
               map.put(block, intVal);
               item = intVal;
            } else {
               item = obj;
            }

            Integer intVal2 = (Integer)item;
            idx = idx * 31 + intVal2;
         }

         return idx;
      }

      static {
         String[] strs = new String[]{
            "minecraft:chest",
            "minecraft:trapped_chest",
            "minecraft:piston_head",
            "minecraft:moving_piston",
            "minecraft:water",
            "minecraft:lava",
            "minecraft:fire",
            "minecraft:soul_fire"
         };
         IGNORED_BLOCK_IDS = SetsKt.setOf(strs);
      }
   }
}
