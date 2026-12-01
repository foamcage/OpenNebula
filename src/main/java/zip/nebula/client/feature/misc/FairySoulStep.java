package zip.nebula.client.feature.misc;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.qol.fairysoul.FairySoulNodeCatalog;
import zip.nebula.client.feature.qol.fairysoul.FairySoulSkipReason;
import zip.nebula.client.feature.qol.fairysoul.FairySoulWaypoint;

import net.minecraft.core.BlockPos;
public abstract class FairySoulStep {
   public static final FairySoulStep.Companion COMPANION;
   public final FairySoulSkipReason skipReason;
   @JvmField
   public static final int COMPOSE_STABILITY;

   public FairySoulStep(FairySoulSkipReason skipReason2) {
      this.skipReason = skipReason2;
   }

   public FairySoulStep(FairySoulSkipReason fairySoulSkipReason, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         fairySoulSkipReason = FairySoulSkipReason.UNREACHABLE;
      }

      this(fairySoulSkipReason);
   }

   public final FairySoulSkipReason getStepType() {
      return this.skipReason;
   }

   public abstract FairySoulStep.StepStatus tickStep();

   public void cancelStep() {
   }

   public void onChatComponent(Component component) {
   }

   public FairySoulStep() {
      this(null, 1, null);
   }

   static {
      if (!isGuardActive()) {
      }

      COMPANION = new FairySoulStep.Companion(null);
      COMPOSE_STABILITY = 8;
   }



   public static boolean isGuardActive() {
      return true;
   }

   public static final class Companion {
      public Companion() {
      }

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfb0420} ({@code Java_zip_nebula_client_IllllllIIIlIlIIIIIIIlllIlIIIlIIlIllllllIIlIIIIlIIlIllIIlllIllIlI_00024IIlIIlllIllllIIlIIIlIlIlIIIlIIIlIIIIIlIlIlIIlIllllllllllIIIIlIlI__00024obliqa})
       * Original Class: {@code zip/nebula/client/IllllllIIIlIlIIIIIIIlllIlIIIlIIlIllllllIIlIIIIlIIlIllIIlllIllIlI$IIlIIlllIllllIIlIIIlIlIlIIIlIIIlIIIIIlIlIlIIlIllllllllllIIIIlIlI}
       * @jniSymbol {@code IlllIllIlIlIIIIlIllIlIlIIllllIIlIlIIIIIIlIIIIIIIIIllIIlllIllIIlI}
    */
      public final native FairySoulStep createFromConfig(FairySoulWaypoint fairySoulWaypoint, FairySoulNodeCatalog fairySoulNodeCatalog);

      private Vec3 readVec3(JsonObject jsonObj, String str) {
         Iterable jsonArray = JsonElementKt.getJsonArray((JsonElement)MapsKt.getValue(jsonObj, str));
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(jsonArray, 10));

         for (Object item : jsonArray) {
            JsonElement jsonElem = (JsonElement)item;
            list.add(JsonElementKt.getDouble(JsonElementKt.getJsonPrimitive(jsonElem)));
         }

         List list2 = (List)list;
         return new Vec3(((Number)list2.get(0)).doubleValue(), ((Number)list2.get(1)).doubleValue(), ((Number)list2.get(2)).doubleValue());
      }

      private BlockPos readBlockPos(JsonObject jsonObj, String str) {
         Iterable jsonArray = JsonElementKt.getJsonArray((JsonElement)MapsKt.getValue(jsonObj, str));
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(jsonArray, 10));

         for (Object item : jsonArray) {
            JsonElement jsonElem = (JsonElement)item;
            list.add(JsonElementKt.getInt(JsonElementKt.getJsonPrimitive(jsonElem)));
         }

         List list2 = (List)list;
         return new BlockPos(((Number)list2.get(0)).intValue(), ((Number)list2.get(1)).intValue(), ((Number)list2.get(2)).intValue());
      }

      private List readStringList(JsonObject jsonObj, String str) {
         Iterable jsonArray = JsonElementKt.getJsonArray((JsonElement)MapsKt.getValue(jsonObj, str));
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(jsonArray, 10));

         for (Object item : jsonArray) {
            JsonElement jsonElem = (JsonElement)item;
            list.add(JsonElementKt.getJsonPrimitive(jsonElem).getContent());
         }

         return (List)list;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      static {
         ObliqaBootstrapGuard.ensureBootstrapped();
         $obliqa();
      }

      /**
       * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * RVA: {@code 0xfb0420}
       * JNI Export: {@code Java_zip_nebula_client_IllllllIIIlIlIIIIIIIlllIlIIIlIIlIllllllIIlIIIIlIIlIllIIlllIllIlI_00024IIlIIlllIllllIIlIIIlIlIlIIIlIIIlIIIIIlIlIlIIlIllllllllllIIIIlIlI__00024obliqa}
       * Original Class: {@code zip/nebula/client/IllllllIIIlIlIIIIIIIlllIlIIIlIIlIllllllIIlIIIIlIIlIllIIlllIllIlI$IIlIIlllIllllIIlIIIlIlIlIIIlIIIlIIIIIlIlIlIIlIllllllllllIIIIlIlI}
       */
      private static native void $obliqa();
   }

   public static enum StepStatus {
      RUNNING,
      DONE,
      RETRY,
      SKIP,
      CLICKED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
