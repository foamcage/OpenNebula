package zip.nebula.client.feature.combat.crimson;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import zip.nebula.client.skyblock.area.CrimsonFaction;

public enum CrimsonFetchNpc {
   AVORIUS(
      "Avorius",
      CrimsonFaction.MAGE,
      new BlockPos(-152, 128, -809),
      new BlockPos(-153, 128, -810),
      DurationKt.toDuration(72, DurationUnit.HOURS),
      "Cup of Blood",
      false,
      false,
      null,
      null,
      960,
      null
   ),
   KAUS(
      "Kaus",
      CrimsonFaction.BARBARIAN,
      new BlockPos(-596, 113, -640),
      new BlockPos(-595, 112, -639),
      DurationKt.toDuration(24, DurationUnit.HOURS),
      null,
      false,
      true,
      null,
      null,
      864,
      null
   ),
   PABLO(
      "Pablo",
      CrimsonFaction.MAGE,
      new BlockPos(-130, 127, -816),
      new BlockPos(-130, 126, -817),
      DurationKt.toDuration(48, DurationUnit.HOURS),
      null,
      false,
      false,
      null,
      null,
      992,
      null
   ),
   POMTAIR(
      "Pomtair",
      CrimsonFaction.BARBARIAN,
      new BlockPos(-570, 120, -776),
      new BlockPos(-570, 119, -774),
      DurationKt.toDuration(24, DurationUnit.HOURS),
      "Enchanted Bone Meal",
      false,
      false,
      null,
      Items.BONE_MEAL,
      448,
      null
   ),
   ROLLIM(
      "Rollim",
      CrimsonFaction.MAGE,
      new BlockPos(-147, 106, -854),
      new BlockPos(-147, 105, -856),
      DurationKt.toDuration(24, DurationUnit.HOURS),
      null,
      false,
      true,
      null,
      null,
      864,
      null
   ),
   SIRIH(
      "Sirih",
      CrimsonFaction.BARBARIAN,
      new BlockPos(-700, 131, -888),
      new BlockPos(-701, 130, -889),
      DurationKt.toDuration(24, DurationUnit.HOURS),
      "Sulphur",
      false,
      false,
      EntityTypes.PIG,
      null,
      704,
      null
   ),
   SUUS(
      "Suus",
      CrimsonFaction.BARBARIAN,
      new BlockPos(-616, 115, -707),
      new BlockPos(-617, 114, -706),
      DurationKt.toDuration(48, DurationUnit.HOURS),
      "Toy",
      false,
      false,
      null,
      null,
      896,
      null
   );

   public final String label;
   public final CrimsonFaction crimsonFaction;
   public final BlockPos blockPos;
   public final BlockPos blockPosPrimary;
   public final long timestamp;
   public final String labelPrimary;
   public final boolean enabled;
   public final boolean enabledPrimary;
   public final EntityType entityType;
   public final Item item;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private CrimsonFetchNpc(
      String label2, CrimsonFaction crimsonFaction2, BlockPos blockPos2, BlockPos blockPosPrimary2, long timestamp2, String labelPrimary2, boolean enabled2, boolean enabledPrimary2, EntityType entityType2, Item item2
   ) {
      this.label = label2;
      this.crimsonFaction = crimsonFaction2;
      this.blockPos = blockPos2;
      this.blockPosPrimary = blockPosPrimary2;
      this.timestamp = timestamp2;
      this.labelPrimary = labelPrimary2;
      this.enabled = enabled2;
      this.enabledPrimary = enabledPrimary2;
      this.entityType = entityType2;
      this.item = item2;
   }

   CrimsonFetchNpc(
      String str,
      CrimsonFaction crimsonFaction2,
      BlockPos pos,
      BlockPos pos2,
      long longVal,
      String str2,
      boolean flag,
      boolean flag2,
      EntityType entityType2,
      Item item2,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 32) != 0) {
         str2 = null;
      }

      if ((idx & 64) != 0) {
         flag = true;
      }

      if ((idx & 128) != 0) {
         flag2 = false;
      }

      if ((idx & 256) != 0) {
         entityType2 = null;
      }

      if ((idx & 512) != 0) {
         item2 = null;
      }

      this(str, crimsonFaction2, pos, pos2, longVal, str2, flag, flag2, entityType2, item2);
   }

   public final String getLabel() {
      return this.label;
   }

   public final CrimsonFaction getCrimsonFaction() {
      return this.crimsonFaction;
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final BlockPos getBlockPosPrimary() {
      return this.blockPosPrimary;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final boolean isEnabledPrimary() {
      return this.enabledPrimary;
   }

   public final EntityType getEntityType() {
      return this.entityType;
   }

   public final Item getItem() {
      return this.item;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

}
