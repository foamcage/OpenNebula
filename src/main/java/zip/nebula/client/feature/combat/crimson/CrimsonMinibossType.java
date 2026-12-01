package zip.nebula.client.feature.combat.crimson;

import java.util.Iterator;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
public enum CrimsonMinibossType {
   ASHFANG("Ashfang", Blaze.class, null, false, null, 28, null),
   BARBARIAN_DUKE_X("Barbarian Duke X", Player.class, new BlockPos(-531, 116, -904), true, null, 16, null),
   BLADESOUL("Bladesoul", WitherSkeleton.class, new BlockPos(-299, 81, -521), false, null, 24, null),
   MAGE_OUTLAW("Mage Outlaw", Player.class, new BlockPos(-185, 104, -857), true, 105.2),
   MAGMA_BOSS("Magma Boss", MagmaCube.class, null, false, null, 28, null);

   public static final CrimsonMinibossType.CompanionHandler Companion = new CrimsonMinibossType.CompanionHandler(null);
   public final String label;
   public final Class classValue;
   public final BlockPos blockPos;
   public final boolean enabled;
   public final Double score;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private CrimsonMinibossType(String label2, Class classValue2, BlockPos blockPos2, boolean enabled2, Double score2) {
      this.label = label2;
      this.classValue = classValue2;
      this.blockPos = blockPos2;
      this.enabled = enabled2;
      this.score = score2;
   }

   CrimsonMinibossType(String str, Class classVal, BlockPos pos, boolean flag, Double doubleVal, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         pos = null;
      }

      if ((idx & 8) != 0) {
         flag = false;
      }

      if ((idx & 16) != 0) {
         doubleVal = null;
      }

      this(str, classVal, pos, flag, doubleVal);
   }

   public final String getLabel() {
      return this.label;
   }

   public final Class getClassValue() {
      return this.classValue;
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final boolean canHandleEntity(LivingEntity livingEntity) {
      return this.score != null && livingEntity.getY() > this.score;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final CrimsonMinibossType saveData(String str) {
         Iterable entries = CrimsonMinibossType.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               CrimsonMinibossType crimsonMinibossType = (CrimsonMinibossType)item;
               if (!Objects.equals(crimsonMinibossType.getLabel(), str)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (CrimsonMinibossType)obj;
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
