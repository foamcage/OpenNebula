package zip.nebula.client.feature.dungeonutils.route;

import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

public enum DungeonNodeType {
   ETHERWARP("Etherwarp", "Teleport to a target block"),
   ROTATE("Rotate", "Look at a block or set yaw and pitch"),
   LEFT_CLICK("Left Click Item", "Use an item's left-click ability"),
   RIGHT_CLICK("Right Click Item", "Use an item's right-click ability"),
   WALK("Walk", "Walk away from the node"),
   MOVEMENT_RECORDER("Movement Recorder", "Replay recorded movement and clicks"),
   SWAP_ITEM("Swap Item", "Select a hotbar item without clicking"),
   DUNGEON_BREAKER("Dungeon Breaker", "Break a list of blocks"),
   CHAT("Chat", "Send a message or command");

   public static final DungeonNodeType.CompanionHandler Companion = new DungeonNodeType.CompanionHandler(null);
   public final String label;
   public final String labelPrimary;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
   public static String labelSecondary;

   private DungeonNodeType(String label2, String labelPrimary2) {
      this.label = label2;
      this.labelPrimary = labelPrimary2;
   }

   public final String getLabel() {
      return this.label;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   static {
      if (getLabelSecondary() == null) {
         setLabelSecondary("Vtjsyb");
      }
   }

   public static void setLabelSecondary(String str) {
      labelSecondary = str;
   }

   public static String getLabelSecondary() {
      return labelSecondary;
   }

   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final DungeonNodeType resolveVtjsybEnumForContext(DungeonNode dungeonNode) {
         return switch ((Object) (dungeonNode)) {
         case zip.nebula.client.feature.dungeonutils.secret.EtherwarpDungeonNode _ -> DungeonNodeType.ETHERWARP;
         case zip.nebula.client.feature.dungeonutils.route.RotateDungeonNode _ -> DungeonNodeType.ROTATE;
         case zip.nebula.client.feature.dungeonutils.route.LeftClickItemDungeonNode _ -> DungeonNodeType.LEFT_CLICK;
         case zip.nebula.client.feature.dungeonutils.route.RightClickItemDungeonNode _ -> DungeonNodeType.RIGHT_CLICK;
         case zip.nebula.client.feature.dungeonutils.route.WalkDungeonNode _ -> DungeonNodeType.WALK;
         case zip.nebula.client.feature.dungeonutils.route.MovementRecorderDungeonNode _ -> DungeonNodeType.MOVEMENT_RECORDER;
         case zip.nebula.client.feature.dungeonutils.route.SwapItemDungeonNode _ -> DungeonNodeType.SWAP_ITEM;
         case zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerDungeonNode _ -> DungeonNodeType.DUNGEON_BREAKER;
         case zip.nebula.client.feature.dungeonutils.route.ChatDungeonNode _ -> DungeonNodeType.CHAT;
         case null, default -> throw new NoWhenBranchMatchedException();
      };
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
