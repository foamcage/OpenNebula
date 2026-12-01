package zip.nebula.client.util.pathfinding.engine;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.text.StringsKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.module.misc.PathfindingModule;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
public final class PathfinderTuningLoader {
   public static final PathfinderTuningLoader INSTANCE = new PathfinderTuningLoader();

   private Map buildMapEntriesByKey() {
      if (!this.resolveFile().isFile()) {
         return MapsKt.emptyMap();
      } else {
         Iterable iterable = KotlinReflectBridge.FilesKt_readLines$default(this.resolveFile(), null, 1, null);
         Collection list = new ArrayList();

         for (Object item : iterable) {
            String str = (String)item;
            CharSequence text = str;
            char[] chs = new char[]{'='};
            List list2 = KotlinReflectBridge.StringsKt_split$default_2(text, chs, false, 2, 2, null);
            List list3 = list2.size() == 2 ? list2 : null;
            Pair pair;
            if (list3 == null) {
               pair = null;
            } else {
               List list4 = list3;
               String text2 = (String)list4.get(0);
               String text3 = (String)list4.get(1);
               Float amount = StringsKt.toFloatOrNull(StringsKt.trim(text3).toString());
               if (amount != null) {
                  float amount2 = amount.floatValue();
                  pair = TuplesKt.to(StringsKt.trim(text2).toString(), amount2);
               } else {
                  pair = null;
               }
            }

            if (pair != null) {
               Pair pair2 = pair;
               list.add(pair2);
            }
         }

         return MapsKt.toMap((List)list);
      }
   }

   public static final CharSequence formatCharSequence(Entry entry) {
      return entry.getKey() + "=" + entry.getValue();
   }

   private File resolveFile() {
      return new File(PathfindingModule.INSTANCE.getConfigManager().getBaseDir(), "tuning.txt");
   }

   public final boolean canText(String str, Float floatVal) {
      if (!NebulaClient.INSTANCE.isDevUser()) {
         return false;
      } else if (!NativePathfinderBridge.INSTANCE.applyTuningParams(MapsKt.mapOf(TuplesKt.to(str, floatVal != null ? floatVal : Float.NaN))).isEmpty()) {
         return false;
      } else {
         Map map = MapsKt.toMutableMap(this.buildMapEntriesByKey());
         if (floatVal == null) {
            map.remove(str);
         } else {
            map.put(str, floatVal);
         }

         this.saveEntriesByKey(map);
         return true;
      }
   }

   public final void updateTuningLoader() {
      if (NebulaClient.INSTANCE.isDevUser()) {
         NativePathfinderBridge.INSTANCE.resetTuningParams();
         this.saveEntriesByKey(MapsKt.emptyMap());
      }
   }

   private void saveEntriesByKey(Map map) {
      if (map.isEmpty()) {
         this.resolveFile().delete();
      } else {
         KotlinStdlib.writeText(this.resolveFile(), KotlinStdlib.joinToString(map.entrySet(), "\n", null, "\n", 0, null, ((kotlin.jvm.functions.Function1) entry -> PathfinderTuningLoader.formatCharSequence((java.util.Map.Entry) entry)), 26), null, 2);
      }
   }

   public final void updateTuningLoaderNow() {
      if (NebulaClient.INSTANCE.isDevUser()) {
         Map map = this.buildMapEntriesByKey();
         if (!map.isEmpty()) {
            List list = NativePathfinderBridge.INSTANCE.applyTuningParams(map);
            if (!list.isEmpty()) {
               NebulaClient.INSTANCE.getLOGGER().warn("Pathfinder tuning: dropped unknown values " + list);
               this.saveEntriesByKey(MapsKt.minus(map, CollectionsKt.toSet(list)));
            }
         }
      }
   }
}
