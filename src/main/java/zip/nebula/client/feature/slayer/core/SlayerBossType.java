package zip.nebula.client.feature.slayer.core;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.skyblock.area.SkyblockRealm;

import zip.nebula.client.feature.slayer.BloodfiendSlayerFeature;
import zip.nebula.client.feature.slayer.InfernoSlayerFeature;
import zip.nebula.client.feature.slayer.RevenantSlayerSettingsFeature;
import zip.nebula.client.feature.slayer.SlayerCombatProfile;
import zip.nebula.client.feature.slayer.SvenSlayerSettingsFeature;
import zip.nebula.client.feature.slayer.TarantulaSlayerFeature;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
public enum SlayerBossType {
   RevenantHorror("Revenant Horror", RevenantSlayerSettingsFeature.INSTANCE.prefersMeleeCombat(), null, null, 12, null),
   TarantulaBroodfather("Tarantula Broodfather", TarantulaSlayerFeature.INSTANCE.prefersMeleeCombat(), null, null, 12, null),
   SvenPackmaster("Sven Packmaster", SvenSlayerSettingsFeature.INSTANCE.prefersMeleeCombat(), SlayerCombatProfile.COMPANION.getSvenProfile(), null, 8, null),
   VoidgloomSeraph("Voidgloom Seraph", VoidgloomSlayerMacroFeature.INSTANCE.prefersMeleeCombat(), null, null, 12, null),
   InfernoDemonlord("Inferno Demonlord", InfernoSlayerFeature.INSTANCE.prefersMeleeCombat(), null, null, 12, null),
   RiftstalkerBloodfiend(
      "Riftstalker Bloodfiend", BloodfiendSlayerFeature.INSTANCE.prefersMeleeCombat(), SlayerCombatProfile.COMPANION.getVampireProfile(), SkyblockRealm.RIFT
   );

   public final String label;
   public final boolean enabled;
   public final SlayerCombatProfile context;
   public final SkyblockRealm skyblockRealm;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


   public final SkyblockRealm getSkyblockRealm() {
      return this.skyblockRealm;
   }

   SlayerBossType(String str, boolean flag, SlayerCombatProfile slayerCombatProfile, SkyblockRealm skyblockRealm2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         flag = true;
      }

      if ((idx & 4) != 0) {
         slayerCombatProfile = SlayerCombatProfile.COMPANION.getDefaultProfile();
      }

      if ((idx & 8) != 0) {
         skyblockRealm2 = SkyblockRealm.OVERWORLD;
      }

      this(str, flag, slayerCombatProfile, skyblockRealm2);
   }

   private SlayerBossType(String label2, boolean enabled2, SlayerCombatProfile context2, SkyblockRealm skyblockRealm2) {
      this.label = label2;
      this.enabled = enabled2;
      this.context = context2;
      this.skyblockRealm = skyblockRealm2;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   public final SlayerCombatProfile getContext() {
      return this.context;
   }

   public final String getLabel() {
      return this.label;
   }
}
