package zip.nebula.client.feature.combat.crimson;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.Regex;
import net.minecraft.core.BlockPos;
public enum CrimsonIsleMobType {
   BARBARIAN("Barbarian", "Barbarian Outpost", null, 4, null),
   BEZAL("Bezal", "Stronghold", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getPRIMARY_ITEMS()),
   BLAZE("Blaze", "Stronghold", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getCURRENT_ITEMS()),
   CINDERBAT("Cinderbat", "Blazing Volcano", null, 4, null),
   DIVE_GHAST("Dive Ghast", "The Wasteland", null, 4, null),
   FIRE_MAGE("Fire Mage", "Mage Outpost", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getLATEST_ITEMS()),
   FLAMING_SPIDER("Flaming Spider", "Burning Desert", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getITEMS()),
   FLARE("Flare", "Magma Chamber", null, 4, null),
   GHAST("Ghast", "The Wasteland", null, 4, null),
   GOLIATH_BARBARIAN("Goliath Barbarian", "Barbarian Outpost", null, 4, null),
   HELLWISP("Hellwisp", "Magma Chamber", null, 4, null),
   KADA_KNIGHT("Kada Knight", "Magma Chamber caves", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getTARGET_ITEMS()),
   KRONDOR_NECROMANCER("Krondor Necromancer", "Mage Outpost", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getLATEST_ITEMS()),
   MAGMA_CUBE("Magma Cube", "Crimson Fields", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getACTIVE_ITEMS()),
   MAGMA_CUBE_RIDER("Magma Cube Rider", "Burning Desert", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getITEMS()),
   MATCHO("Matcho", "Crimson Isle", null, 4, null),
   MILLENNIA_AGED_BLAZE("Millennia-Aged Blaze", "Smoldering Tomb", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getINITIAL_ITEMS()),
   MUSHROOM_BULL("Mushroom Bull", "Mystic Marsh", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getPENDING_ITEMS()),
   MUTATED_BLAZE("Mutated Blaze", "Stronghold", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getSECONDARY_ITEMS()),
   PACK_MAGMA_CUBE("Pack Magma Cube", "Magma Chamber caves", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getTARGET_ITEMS()),
   SMOLDERING_BLAZE("Smoldering Blaze", "Smoldering Tomb", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getPREVIOUS_ITEMS()),
   VANQUISHER("Vanquisher", "Crimson Isle", null, 4, null),
   WITHER_SKELETON("Wither Skeleton", "Stronghold", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getCACHED_ITEMS()),
   WITHER_SPECTRE("Wither Spectre", "Stronghold", CrimsonIsleMobType.MobSpawnZones.INSTANCE.getNEXT_ITEMS());

   public static final CrimsonIsleMobType.CompanionHandler Companion = new CrimsonIsleMobType.CompanionHandler(null);
   public final String label;
   public final String activeLabel;
   public final List items;
   public final Regex regex;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private CrimsonIsleMobType(String label2, String activeLabel2, List items2) {
      this.label = label2;
      this.activeLabel = activeLabel2;
      this.items = items2;
      this.regex = new Regex("\\]\\W*(?:Corrupted )?" + Regex.Companion.escape(this.label) + "(?! *[A-Za-z]).*\u2764");
   }

   CrimsonIsleMobType(String str, String str2, List list, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         list = CollectionsKt.emptyList();
      }

      this(str, str2, list);
   }

   public final String getLabel() {
      return this.label;
   }

   public final String getActiveLabel() {
      return this.activeLabel;
   }

   public final List getItems() {
      return this.items;
   }

   public final boolean canText(String str) {
      return this.regex.containsMatchIn(str);
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   public static final class MobSpawnZones {
      public static final CrimsonIsleMobType.MobSpawnZones INSTANCE = new CrimsonIsleMobType.MobSpawnZones();
      public static final List ITEMS;
      public static final List ACTIVE_ITEMS;
      public static final List CURRENT_ITEMS;
      public static final List PRIMARY_ITEMS;
      public static final List SECONDARY_ITEMS;
      public static final List CACHED_ITEMS;
      public static final List NEXT_ITEMS;
      public static final List PENDING_ITEMS;
      public static final List TARGET_ITEMS;
      public static final List LATEST_ITEMS;
      public static final List PREVIOUS_ITEMS;
      public static final List INITIAL_ITEMS;

      public final List getITEMS() {
         return ITEMS;
      }

      public final List getACTIVE_ITEMS() {
         return ACTIVE_ITEMS;
      }

      public final List getCURRENT_ITEMS() {
         return CURRENT_ITEMS;
      }

      public final List getPRIMARY_ITEMS() {
         return PRIMARY_ITEMS;
      }

      public final List getSECONDARY_ITEMS() {
         return SECONDARY_ITEMS;
      }

      public final List getCACHED_ITEMS() {
         return CACHED_ITEMS;
      }

      public final List getNEXT_ITEMS() {
         return NEXT_ITEMS;
      }

      public final List getPENDING_ITEMS() {
         return PENDING_ITEMS;
      }

      public final List getTARGET_ITEMS() {
         return TARGET_ITEMS;
      }

      public final List getLATEST_ITEMS() {
         return LATEST_ITEMS;
      }

      public final List getPREVIOUS_ITEMS() {
         return PREVIOUS_ITEMS;
      }

      public final List getINITIAL_ITEMS() {
         return INITIAL_ITEMS;
      }

      static {
         BlockPos[] posArr = new BlockPos[]{
            new BlockPos(-488, 82, -868),
            new BlockPos(-498, 83, -857),
            new BlockPos(-526, 86, -855),
            new BlockPos(-536, 87, -867),
            new BlockPos(-527, 85, -882),
            new BlockPos(-501, 82, -880)
         };
         ITEMS = CollectionsKt.listOf(posArr);
         posArr = new BlockPos[]{
            new BlockPos(-445, 84, -620),
            new BlockPos(-452, 84, -602),
            new BlockPos(-429, 82, -605),
            new BlockPos(-424, 83, -624),
            new BlockPos(-457, 86, -636)
         };
         ACTIVE_ITEMS = CollectionsKt.listOf(posArr);
         posArr = new BlockPos[]{new BlockPos(-386, 120, -510), new BlockPos(-397, 120, -501), new BlockPos(-383, 120, -499), new BlockPos(-374, 123, -517)};
         CURRENT_ITEMS = CollectionsKt.listOf(posArr);
         posArr = new BlockPos[]{new BlockPos(-296, 133, -520), new BlockPos(-287, 133, -530), new BlockPos(-280, 133, -520), new BlockPos(-287, 133, -510)};
         PRIMARY_ITEMS = CollectionsKt.listOf(posArr);
         posArr = new BlockPos[]{new BlockPos(-442, 97, -524), new BlockPos(-430, 100, -516), new BlockPos(-427, 100, -530), new BlockPos(-451, 94, -538)};
         SECONDARY_ITEMS = CollectionsKt.listOf(posArr);
         posArr = new BlockPos[]{
            new BlockPos(-335, 126, -568),
            new BlockPos(-321, 126, -568),
            new BlockPos(-339, 126, -555),
            new BlockPos(-425, 100, -556),
            new BlockPos(-425, 100, -569),
            new BlockPos(-425, 100, -583)
         };
         CACHED_ITEMS = CollectionsKt.listOf(posArr);
         posArr = new BlockPos[]{
            new BlockPos(-425, 100, -533),
            new BlockPos(-425, 100, -547),
            new BlockPos(-403, 86, -498),
            new BlockPos(-410, 88, -486),
            new BlockPos(-420, 86, -495),
            new BlockPos(-424, 88, -508)
         };
         NEXT_ITEMS = CollectionsKt.listOf(posArr);
         posArr = new BlockPos[]{
            new BlockPos(-247, 74, -681),
            new BlockPos(-231, 73, -704),
            new BlockPos(-226, 75, -761),
            new BlockPos(-210, 75, -761),
            new BlockPos(-190, 76, -757),
            new BlockPos(-183, 74, -728),
            new BlockPos(-194, 73, -701),
            new BlockPos(-203, 74, -674)
         };
         PENDING_ITEMS = CollectionsKt.listOf(posArr);
         posArr = new BlockPos[]{
            new BlockPos(-376, 73, -663),
            new BlockPos(-397, 68, -659),
            new BlockPos(-459, 52, -673),
            new BlockPos(-457, 52, -691),
            new BlockPos(-474, 54, -695),
            new BlockPos(-435, 82, -931),
            new BlockPos(-371, 73, -921),
            new BlockPos(-363, 81, -970),
            new BlockPos(-352, 81, -954),
            new BlockPos(-327, 83, -943),
            new BlockPos(-314, 84, -929),
            new BlockPos(-295, 84, -926)
         };
         TARGET_ITEMS = CollectionsKt.listOf(posArr);
         posArr = new BlockPos[]{
            new BlockPos(-277, 101, -724),
            new BlockPos(-263, 102, -726),
            new BlockPos(-263, 105, -706),
            new BlockPos(-282, 101, -694),
            new BlockPos(-292, 95, -703)
         };
         LATEST_ITEMS = CollectionsKt.listOf(posArr);
         posArr = new BlockPos[]{
            new BlockPos(-297, 116, -1021),
            new BlockPos(-288, 111, -1038),
            new BlockPos(-276, 101, -1025),
            new BlockPos(-260, 93, -996),
            new BlockPos(-282, 96, -1002)
         };
         PREVIOUS_ITEMS = CollectionsKt.listOf(posArr);
         posArr = new BlockPos[]{
            new BlockPos(-301, 96, -999),
            new BlockPos(-348, 85, -1036),
            new BlockPos(-335, 85, -1033),
            new BlockPos(-279, 81, -1014),
            new BlockPos(-229, 76, -950),
            new BlockPos(-306, 72, -948)
         };
         INITIAL_ITEMS = CollectionsKt.listOf(posArr);
      }
   }

   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final CrimsonIsleMobType resolveCrimsonIsleMobType(String str) {
         Iterable entries = CrimsonIsleMobType.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               CrimsonIsleMobType crimsonIsleMobType = (CrimsonIsleMobType)item;
               if (!Objects.equals(crimsonIsleMobType.getLabel(), str)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (CrimsonIsleMobType)obj;
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
