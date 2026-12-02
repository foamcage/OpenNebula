package zip.nebula.client.feature.misc;

import androidx.compose.runtime.internal.StabilityInferred;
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
import zip.nebula.client.feature.qol.FairySoulMacroFeature;
import zip.nebula.client.feature.qol.fairysoul.FairySoulClickStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulDigStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulNodeCatalog;
import zip.nebula.client.feature.qol.fairysoul.FairySoulRotateStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulRouteStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulSkipReason;
import zip.nebula.client.feature.qol.fairysoul.FairySoulTollStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulWalkStep;
import zip.nebula.client.feature.qol.fairysoul.FairySoulWarpStep;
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

      public final FairySoulStep createFromConfig(FairySoulWaypoint fairySoulWaypoint, FairySoulNodeCatalog fairySoulNodeCatalog) {
         try {
            JsonObject args = fairySoulNodeCatalog.getArgs();
            return switch (fairySoulNodeCatalog.getName()) {
               case "aura_click" -> {
                  JsonElement sneakEl = args.get("sneak");
                  boolean sneak = sneakEl != null && JsonElementKt.getBoolean(JsonElementKt.getJsonPrimitive(sneakEl));
                  JsonElement leftEl = args.get("left");
                  boolean left = leftEl != null && JsonElementKt.getBoolean(JsonElementKt.getJsonPrimitive(leftEl));
                  yield new FairySoulWarpStep(fairySoulWaypoint, sneak, left);
               }
               case "jump_click" -> new FairySoulClickStep(fairySoulWaypoint);
               case "jump_forward" -> new FairySoulRotateStep(
                  JsonElementKt.getFloat(JsonElementKt.getJsonPrimitive((JsonElement) MapsKt.getValue(args, "yaw")))
               );
               case "mine_blocks" -> {
                  BlockPos from = this.readBlockPos(args, "from");
                  BlockPos to = this.readBlockPos(args, "to");
                  List blocks = args.containsKey("blocks") ? this.readStringList(args, "blocks") : CollectionsKt.emptyList();
                  JsonElement powerEl = args.get("power");
                  int power = powerEl != null ? JsonElementKt.getInt(JsonElementKt.getJsonPrimitive(powerEl)) : 0;
                  yield new FairySoulDigStep(from, to, blocks, fairySoulWaypoint, power);
               }
               case "pay_toll" -> new FairySoulTollStep(
                  JsonElementKt.getJsonPrimitive((JsonElement) MapsKt.getValue(args, "npc")).getContent(),
                  this.readBlockPos(args, "pos"),
                  JsonElementKt.getInt(JsonElementKt.getJsonPrimitive((JsonElement) MapsKt.getValue(args, "coins")))
               );
               case "superboom_wall" -> new FairySoulMacroFeature.SuperboomTntAction(this.readBlockPos(args, "block"));
               case "travel_to" -> {
                  BlockPos pos = this.readBlockPos(args, "pos");
                  JsonElement radiusEl = args.get("radius");
                  double radius = radiusEl != null ? JsonElementKt.getDouble(JsonElementKt.getJsonPrimitive(radiusEl)) : 1.0;
                  yield new FairySoulWalkStep(pos, radius);
               }
               case "walk_to" -> {
                  Vec3 target = this.readVec3(args, "target");
                  JsonElement sneakEl = args.get("sneak");
                  boolean sneak = sneakEl != null && JsonElementKt.getBoolean(JsonElementKt.getJsonPrimitive(sneakEl));
                  yield new FairySoulWarpStep.FairySoulApproachStep(target, sneak, fairySoulWaypoint);
               }
               case "warp" -> new FairySoulRouteStep(
                  JsonElementKt.getJsonPrimitive((JsonElement) MapsKt.getValue(args, "command")).getContent()
               );
               default -> null;
            };
         } catch (Throwable ignored) {
            return null;
         }
      }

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
