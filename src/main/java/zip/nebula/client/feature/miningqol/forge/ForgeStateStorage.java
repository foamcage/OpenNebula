package zip.nebula.client.feature.miningqol.forge;

import java.io.File;
import java.util.HashMap;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.io.FilesKt;
import kotlinx.serialization.internal.HashMapSerializer;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.commissions.ForgeState;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ForgeStateStorage {
   public static final ForgeStateStorage INSTANCE = new ForgeStateStorage();
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) ForgeStateStorage::resolveFileNow));
   public static final Lazy activeLazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) ForgeStateStorage::buildMapCacheMapSafe));

   public final void recordForgeState(ForgeState forgeState) {
      if (SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT().length() != 0) {
         this.buildMapCacheMap().put(this.formatText(), forgeState);

         Object forgeStateStorage;
         try {
            forgeStateStorage = this;
            File parentFile = ((ForgeStateStorage) forgeStateStorage).resolveFile().getParentFile();
            if (parentFile != null) {
               parentFile.mkdirs();
            }

            parentFile = ((ForgeStateStorage) forgeStateStorage).resolveFile();
            Json json = NebulaRuntime.getJSON();
            HashMap map = ((ForgeStateStorage) forgeStateStorage).buildMapCacheMap();
            json.getSerializersModule();
            KotlinStdlib.writeText(parentFile, json.encodeToString(new HashMapSerializer(StringSerializer.INSTANCE, ForgeState.COMPANION.createSerializer()), map), null, 2);
            forgeStateStorage = KotlinResultUtils.of(Unit.INSTANCE);
         } catch (Throwable throwable) {
            forgeStateStorage = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Throwable ex = KotlinResultUtils.exceptionOrNull(forgeStateStorage);
         if (ex != null) {
            Throwable ex2 = ex;
            NebulaClient.INSTANCE.getLOGGER().error("Failed to save forge/state.json", ex2);
         }
      }
   }

   private File resolveFile() {
      Lazy lazy = lazyValue;
      return (File)lazy.getValue();
   }

   public final ForgeState getForgeState() {
      return (ForgeState)this.buildMapCacheMap().get(this.formatText());
   }

   public static final File resolveFileNow() {
      return FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "forge/state.json");
   }

   private HashMap buildMapCacheMap() {
      Lazy lazy = activeLazyValue;
      return (HashMap)lazy.getValue();
   }

   private HashMap buildMapCacheMapNow() {

      Object obj;
      try {
         obj = this;
         HashMap map;
         if (((ForgeStateStorage)obj).resolveFile().exists()) {
            Json json = NebulaRuntime.getJSON();
            String str = KotlinStdlib.readText(((ForgeStateStorage)obj).resolveFile(), null, 1);
            json.getSerializersModule();
            map = (HashMap)json.decodeFromString(new HashMapSerializer(StringSerializer.INSTANCE, ForgeState.COMPANION.createSerializer()), str);
         } else {
            map = new HashMap();
         }

         obj = KotlinResultUtils.of(map);
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
      if (ex != null) {
         obj = ex;
         NebulaClient.INSTANCE.getLOGGER().error("Failed to load forge/state.json, starting empty", (Throwable)obj);
      }

      HashMap map2 = new HashMap();
      return (HashMap)(KotlinResultUtils.isFailure(obj) ? map2 : obj);
   }

   public static final HashMap buildMapCacheMapSafe() {
      return INSTANCE.buildMapCacheMapNow();
   }

   private String formatText() {
      return MinecraftAccessor.getInstance().getUser().getProfileId() + "/" + SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
   }
}
