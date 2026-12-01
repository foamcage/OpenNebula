package zip.nebula.client.feature.slayer.core;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.collections.CollectionsKt;
import kotlin.text.Regex;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.decoration.ArmorStand;
import zip.nebula.client.util.entity.MobHeadTextureUtil;

import zip.nebula.client.feature.slayer.SlayerQuestTracker;
public final class RevenantBoss extends SlayerBossMatcher {
   public static final RevenantBoss INSTANCE = new RevenantBoss();

   @Override
   public boolean isBossEntity(LivingEntity livingEntity) {
      if (livingEntity instanceof Wolf) {
         double value = MobHeadTextureUtil.resolveDistanceForEntity(livingEntity);
         double value2;
         switch (SlayerQuestTracker.INSTANCE.getCount()) {
            case 1:
               value2 = 2000.0;
               break;
            case 2:
               value2 = 40000.0;
               break;
            case 3:
               value2 = 750000.0;
               break;
            case 4:
               value2 = 2000000.0;
               break;
            default:
               return false;
         }

         if (value == value2) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isMinibossEntity(LivingEntity livingEntity) {
      if (livingEntity instanceof Wolf) {
         Double[] doubleVals = new Double[]{45000.0, 120000.0, 480000.0};
         if (CollectionsKt.listOf(doubleVals).contains(MobHeadTextureUtil.resolveDistanceForEntity(livingEntity))) {
            return true;
         }

         doubleVals = new Double[]{45000.0, 120000.0, 480000.0};
         if (CollectionsKt.listOf(doubleVals).contains(MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity))) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isBossNametag(ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            CharSequence str = text;
            return new Regex("[0-9]{1,2}:[0-9]{1,2}").containsMatchIn(str);
         }
      }

      return false;
   }
}
