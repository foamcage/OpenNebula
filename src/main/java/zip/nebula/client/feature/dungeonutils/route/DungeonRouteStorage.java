package zip.nebula.client.feature.dungeonutils.route;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.text.StringsKt;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.io.ClientFileStore;
import zip.nebula.client.util.io.ManagedDirectory;
import zip.nebula.client.util.io.ManagedFile;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.room.DungeonCoordSyncHelper;
public final class DungeonRouteStorage {
   public static final DungeonRouteStorage INSTANCE = new DungeonRouteStorage();
   public static final LinkedHashMap entriesMap = new LinkedHashMap();
   public static final LinkedHashMap secondaryEntriesMap = new LinkedHashMap();
   public static final ManagedDirectory entry = ClientFileStore.INSTANCE.resolveDirectory(DungeonUtilsModule.INSTANCE.getConfigManager().getBaseDir(), "routes");
   public static final ManagedFile secondaryEntry = ClientFileStore.INSTANCE.resolveChildFile(entry, "rooms.json");
   public static final ManagedFile altEntry = ClientFileStore.INSTANCE.resolveChildFile(entry, "floors.json");
   public static boolean active;

   public final LinkedHashMap getEntriesMap() {
      return entriesMap;
   }

   private void updateText(String str) {
      Map map;
      if (StringsKt.isBlank(str)) {
         map = MapsKt.emptyMap();
      } else {
         Json json = NebulaRuntime.getJSON();
         json.getSerializersModule();
         map = (Map)json.decodeFromString(
            new LinkedHashMapSerializer(StringSerializer.INSTANCE, new ArrayListSerializer(DungeonNode.COMPANION.createSerializer())), str
         );
      }

      Map map2 = map;
      secondaryEntriesMap.clear();
      secondaryEntriesMap.putAll(map2);
      active = true;
   }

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
               Json json = NebulaRuntime.getJSON();
               json.getSerializersModule();
               map.putAll(
                  (Map)json.decodeFromString(
                     new LinkedHashMapSerializer(StringSerializer.INSTANCE, new ArrayListSerializer(DungeonNode.COMPANION.createSerializer())), text
                  )
               );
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
         KotlinStdlib.writeText(file, json.encodeToString(
               new LinkedHashMapSerializer(StringSerializer.INSTANCE, new ArrayListSerializer(DungeonNode.COMPANION.createSerializer())), map
            ), null, 2);
         file = altEntry;
         json = NebulaRuntime.getJSON();
         map = entriesMap;
         json.getSerializersModule();
         KotlinStdlib.writeText(file, json.encodeToString(
               new LinkedHashMapSerializer(StringSerializer.INSTANCE, new ArrayListSerializer(DungeonNode.COMPANION.createSerializer())), map
            ), null, 2);
      }
   }

   public final LinkedHashMap getSecondaryEntriesMap() {
      return secondaryEntriesMap;
   }
}
