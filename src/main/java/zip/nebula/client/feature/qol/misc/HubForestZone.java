package zip.nebula.client.feature.qol.misc;

import java.util.Iterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import net.minecraft.core.BlockPos;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;

public enum HubForestZone {
   HUB_FOREST("Forest", SkyBlockProfileTracker.Stage.HUB, new BlockPos(-225, 72, -16), null),
   BIRCH_PARK("Birch Park", SkyBlockProfileTracker.Stage.THE_PARK, new BlockPos(-316, 80, -10), new BlockPos(-261, 78, -18)),
   SPRUCE_WOODS("Spruce Woods", SkyBlockProfileTracker.Stage.THE_PARK, new BlockPos(-365, 89, -19), new BlockPos(-343, 89, -5)),
   DARK_THICKET("Dark Thicket", SkyBlockProfileTracker.Stage.THE_PARK, new BlockPos(-401, 97, -34), new BlockPos(-377, 96, -33)),
   SAVANNA_WOODLAND("Savanna Woodland", SkyBlockProfileTracker.Stage.THE_PARK, new BlockPos(-440, 110, -18), new BlockPos(-416, 108, -17)),
   JUNGLE("Jungle Island", SkyBlockProfileTracker.Stage.THE_PARK, new BlockPos(-490, 115, -40), new BlockPos(-462, 120, -29));

   public static final HubForestZone.CompanionHandler Companion = new HubForestZone.CompanionHandler(null);
   public final String text;
   public final SkyBlockProfileTracker.Stage entry;
   public final BlockPos blockPos;
   public final BlockPos secondaryBlockPos;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   public final String getText() {
      return this.text;
   }

   private HubForestZone(String text2, SkyBlockProfileTracker.Stage entry2, BlockPos blockPos2, BlockPos secondaryBlockPos2) {
      this.text = text2;
      this.entry = entry2;
      this.blockPos = blockPos2;
      this.secondaryBlockPos = secondaryBlockPos2;
   }

   public final BlockPos getSecondaryBlockPos() {
      return this.secondaryBlockPos;
   }


   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public static final class CompanionHandler {
      public final HubForestZone resolveHubForest(String str) {
         Iterable entries = HubForestZone.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               HubForestZone hubForestZone = (HubForestZone)item;
               if (!StringsKt.contains(str, hubForestZone.getText(), true)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (HubForestZone)obj;
      }

      public final HubForestZone getHubForest() {
         return this.resolveHubForest(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT());
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public CompanionHandler() {
      }
   }
}
