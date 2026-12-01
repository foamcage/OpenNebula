package zip.nebula.client.feature.dungeonutils.brush;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.StringsKt;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.io.BlockPosSerializer;
import zip.nebula.client.util.io.ClientFileStore;
import zip.nebula.client.util.io.ManagedDirectory;
import zip.nebula.client.util.io.ManagedFile;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.room.DungeonCoordSyncHelper;
public final class DungeonBrushStorage {
   public static final DungeonBrushStorage INSTANCE = new DungeonBrushStorage();
   public static final LinkedHashMap entriesMap = new LinkedHashMap();
   public static final KSerializer serializer = BuiltinSerializersKt.MapSerializer(
      BuiltinSerializersKt.serializer(StringCompanionObject.INSTANCE),
      BuiltinSerializersKt.MapSerializer(BlockStateSerializer.INSTANCE, BuiltinSerializersKt.SetSerializer(BlockPosSerializer.INSTANCE))
   );
   public static final LinkedHashMap secondaryEntriesMap = new LinkedHashMap();
   public static final ManagedDirectory entry = ClientFileStore.INSTANCE.resolveDirectory(DungeonUtilsModule.INSTANCE.getConfigManager().getBaseDir(), "brush");
   public static final ManagedFile secondaryEntry = ClientFileStore.INSTANCE.resolveChildFile(entry, "rooms.json");
   public static final ManagedFile altEntry = ClientFileStore.INSTANCE.resolveChildFile(entry, "floors.json");
   public static boolean active;

   public final void updateActive() {
      DungeonCoordSyncHelper.INSTANCE.updateTimestamp();
      active = false;
      ClientFileStore clientFileStore = ClientFileStore.INSTANCE;
      ManagedFile managedFile = secondaryEntry;
      if (managedFile.exists()) {
         String str = KotlinStdlib.readText(managedFile, null, 1);

         Object obj;
         try {
            this.updateText(str);
            obj = KotlinResultUtils.of(Unit.INSTANCE);
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex != null) {
            obj = ex;
            NebulaClient.INSTANCE.getLOGGER().error("Failed to read " + managedFile.getName() + " file!", (Throwable)obj);
         }

         if (KotlinResultUtils.isFailure(obj)) {
         }
      }

      clientFileStore = ClientFileStore.INSTANCE;
      managedFile = altEntry;
      if (managedFile.exists()) {
         String text = KotlinStdlib.readText(managedFile, null, 1);

         Object item;
         try {
            entriesMap.clear();
            if (!StringsKt.isBlank(text)) {
               LinkedHashMap map = entriesMap;
               Map map2 = (Map)NebulaRuntime.getJSON().decodeFromString(serializer, text);
               LinkedHashMap map3 = map;
               Collection list = new ArrayList(map2.size());

               for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
                  Map value = (Map)entry2.getValue();
                  Object key = entry2.getKey();
                  Collection list2 = new ArrayList(value.size());

                  for (Entry entry3 : ((Iterable<java.util.Map.Entry>)(value.entrySet()))) {
                     list2.add(TuplesKt.to(entry3.getKey(), CollectionsKt.toMutableSet((Iterable)entry3.getValue())));
                  }

                  list.add(TuplesKt.to(key, MapsKt.toMutableMap(MapsKt.toMap((List)list2))));
               }

               map3.putAll(MapsKt.toMap((List)list));
            }

            item = KotlinResultUtils.of(Unit.INSTANCE);
         } catch (Throwable throwable2) {
            item = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
         }

         Throwable ex2 = KotlinResultUtils.exceptionOrNull(item);
         if (ex2 != null) {
            item = ex2;
            NebulaClient.INSTANCE.getLOGGER().error("Failed to read " + managedFile.getName() + " file!", (Throwable)item);
         }

         if (KotlinResultUtils.isFailure(item)) {
         }
      }
   }

   public final void updateActiveSecondary() {
      if (active) {
         File file = secondaryEntry;
         Json json = NebulaRuntime.getJSON();
         LinkedHashMap map = secondaryEntriesMap;
         json.getSerializersModule();
         KotlinStdlib.writeText(file, json.encodeToString(new LinkedHashMapSerializer(StringSerializer.INSTANCE, BrushData.COMPANION.createSerializer()), map), null, 2);
         KotlinStdlib.writeText(altEntry, NebulaRuntime.getJSON().encodeToString(serializer, entriesMap), null, 2);
      }
   }

   public final LinkedHashMap getEntriesMap() {
      return entriesMap;
   }

   public final LinkedHashMap getSecondaryEntriesMap() {
      return secondaryEntriesMap;
   }

   private void updateText(String str) {
      Map map;
      if (StringsKt.isBlank(str)) {
         map = MapsKt.emptyMap();
      } else {
         Json json = NebulaRuntime.getJSON();
         json.getSerializersModule();
         map = (Map)json.decodeFromString(new LinkedHashMapSerializer(StringSerializer.INSTANCE, BrushData.COMPANION.createSerializer()), str);
      }

      Map map2 = map;
      secondaryEntriesMap.clear();
      secondaryEntriesMap.putAll(map2);
      active = true;
   }
}
