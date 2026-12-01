package zip.nebula.client.feature.slayer.voidgloom;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.collections.CollectionsKt;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.EnderMan;
import zip.nebula.client.util.entity.MobHeadTextureUtil;

import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.feature.slayer.core.SlayerBossMatcher;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
public final class VoidgloomBoss extends SlayerBossMatcher {
   public static final VoidgloomBoss INSTANCE = new VoidgloomBoss();

   @Override
   public boolean isBossEntity(LivingEntity livingEntity) {
      if (livingEntity instanceof EnderMan) {
         double value = MobHeadTextureUtil.resolveDistanceForEntity(livingEntity);
         double value2;
         switch (SlayerQuestTracker.INSTANCE.getCount()) {
            case 1:
               value2 = 300000.0;
               break;
            case 2:
               value2 = 1.2E7;
               break;
            case 3:
               value2 = 5.0E7;
               break;
            case 4:
               value2 = 2.1E8;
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
      if (livingEntity instanceof EnderMan) {
         Double[] doubleVals = new Double[]{7500000.0, 1.5E7, 3.0E7};
         if (CollectionsKt.listOf(doubleVals).contains(MobHeadTextureUtil.resolveDistanceForEntity(livingEntity))) {
            return true;
         }

         doubleVals = new Double[]{7500000.0, 1.5E7, 3.0E7};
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
            return text.contains(SlayerBossType.VoidgloomSeraph.getLabel());
         }
      }

      return false;
   }
}
