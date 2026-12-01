package zip.nebula.client.feature.rift.crux;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZone;
public enum RiftCruxMobType {
   SHY(
      "Shy",
      "SHAME_CRUX",
      110,
      RiftZone.WyldWoods,
      SetsKt.setOf("Wyld Woods"),
      RiftWarpDestination.THE_INTRUDER,
      false,
      0,
      CollectionsKt.listOf(new BlockPos(-78, 69, 114)),
      CruxSkinTextures.INSTANCE.getSHY_SKIN_TEXTURES()
   ),
   SHADOW(
      "Shadow",
      "SHADOW_CRUX",
      125,
      RiftZone.WestVillage,
      SetsKt.setOf("West Village"),
      RiftWarpDestination.THE_BABA_YAGA,
      false,
      180,
      CollectionsKt.listOf(new BlockPos(-80, 70, -56)),
      CruxSkinTextures.INSTANCE.getSHADOW_SKIN_TEXTURES()
   ),
   VOLT(
      "Volt",
      "VOLT_CRUX",
      155,
      RiftZone.Dreadfarm,
      SetsKt.setOf("Dreadfarm"),
      RiftWarpDestination.THE_BABA_YAGA,
      false,
      0,
      CollectionsKt.listOf(new BlockPos(-53, 71, -142)),
      CruxSkinTextures.INSTANCE.getVOLT_SKIN_TEXTURES()
   ),
   SCRIBE(
      "Scribe",
      "SCRIBE_CRUX",
      130,
      RiftZone.VillagePlaza,
      SetsKt.setOf("Village Plaza"),
      RiftWarpDestination.THE_BANKSTER,
      false,
      480,
      CollectionsKt.listOf(new BlockPos(-2, 70, -73)),
      CruxSkinTextures.INSTANCE.getSCRIBE_SKIN_TEXTURES()
   ),
   FROZILLE(
      "Frozille",
      "FROSTY_CRUX",
      135,
      RiftZone.LivingStillness,
      SetsKt.setOf("Living Stillness"),
      RiftWarpDestination.THE_BABA_YAGA,
      true,
      0,
      CollectionsKt.listOf(new BlockPos(14, 48, -197)),
      CruxSkinTextures.INSTANCE.getFROZILLE_SKIN_TEXTURES()
   ),
   SPLATTER( "Splatter", "SPLATTER_CRUX", 160, RiftZone.StillgoreChateau, SetsKt.setOf(new String[]{"Stillgore Ch\u00e2teau", "Stillgore Chteau"}), RiftWarpDestination.THE_PRINCE, false, 0, CollectionsKt.listOf(new BlockPos(197, 88, 77)), CruxSkinTextures.INSTANCE.getSPLATTER_SKIN_TEXTURES() ),
   PUFF(
      "Puff",
      "PUFF_CRUX",
      100,
      RiftZone.Mountaintop,
      SetsKt.setOf("The Mountaintop"),
      RiftWarpDestination.THE_BANKSTER,
      false,
      540,
      CollectionsKt.listOf(new BlockPos(29, 134, 18)),
      CruxSkinTextures.INSTANCE.getPUFF_SKIN_TEXTURES()
   );

   public static final RiftCruxMobType.CompanionHandler Companion = new RiftCruxMobType.CompanionHandler(null);
   public final String label;
   public final String labelPrimary;
   public final int count;
   public final RiftZone riftZone;
   public final Set itemSet;
   public final RiftWarpDestination riftWarpDestination;
   public final boolean enabled;
   public final int countPrimary;
   public final List items;
   public final Set itemSetPrimary;
   public final BlockPos blockPos;
   public static final String[] labelArray;
   public static final AABB BOUNDS;
   public static final Vec3 VEC;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static final String[] getLabelArray() {
      return labelArray;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   public final boolean isReady() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
         return false;
      } else {
         return this.enabled
            ? RiftModule.INSTANCE.getRiftZone() == RiftZone.LivingCave
            : RiftModule.INSTANCE.getRiftZone() == this.riftWarpDestination.getRiftZone();
      }
   }

   public final RiftZone getRiftZone() {
      return this.riftZone;
   }

   public final String getLabel() {
      return this.label;
   }


   public final Set getItemSetPrimary() {
      return this.itemSetPrimary;
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   private RiftCruxMobType(String label2, String labelPrimary2, int count2, RiftZone riftZone2, Set itemSet2, RiftWarpDestination riftWarpDestination2, boolean enabled2, int countPrimary2, List items2, Set itemSetPrimary2) {
      this.label = label2;
      this.labelPrimary = labelPrimary2;
      this.count = count2;
      this.riftZone = riftZone2;
      this.itemSet = itemSet2;
      this.riftWarpDestination = riftWarpDestination2;
      this.enabled = enabled2;
      this.countPrimary = countPrimary2;
      this.items = items2;
      this.itemSetPrimary = itemSetPrimary2;
      this.blockPos = (BlockPos)CollectionsKt.first(this.items);
   }

   static {
      List<String> list = new ArrayList<>();
      for (RiftCruxMobType value : values()) {
         list.add(value.label);
      }
      labelArray = list.toArray(new String[0]);
      BOUNDS = new AABB(-32.0, 44.0, -224.0, 60.0, 55.0, -170.0);
      VEC = new Vec3(166.0, 75.0, 84.0);
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public final int getCountPrimary() {
      return this.countPrimary;
   }

   public final RiftWarpDestination getRiftWarpDestination() {
      return this.riftWarpDestination;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final List getItems() {
      return this.items;
   }

   public final boolean isReadyPrimary() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
         return false;
      } else {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Vec3 vec = player.position();
            if (vec != null) {
               Vec3 vec2 = vec;
               if (this == FROZILLE) {
                  return this.itemSet.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT()) || BOUNDS.contains(vec2);
               }

               if (this == SPLATTER && vec2.distanceTo(VEC) < 5.0) {
                  return false;
               }

               return this.itemSet.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT()) || RiftModule.INSTANCE.getRiftZone() == this.riftZone;
            }
         }

         return false;
      }
   }

   public static final class CompanionHandler {
      public final String[] getLabelArray() {
         return RiftCruxMobType.getLabelArray();
      }

      public final RiftCruxMobType computeRiftCruxMobType(String str) {
         Iterable entries = RiftCruxMobType.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               RiftCruxMobType riftCruxMobType = (RiftCruxMobType)item;
               if (!StringsKt.equals(riftCruxMobType.getLabel(), str, true)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (RiftCruxMobType)obj;
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public CompanionHandler() {
      }
   }
}
