package zip.nebula.client.feature.slayer.core;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;

public abstract class SlayerBossMatcher {
   public static final int COMPOSE_STABILITY;
   public static boolean flowGuardFlag;

   public abstract boolean isBossNametag(ArmorStand armorStand);

   public static boolean isFlowGuardActive() {
      return true;
   }

   public static boolean isFlowGuardFlag() {
      return flowGuardFlag;
   }

   public abstract boolean isBossEntity(LivingEntity livingEntity);

   static {
      if (isFlowGuardFlag()) {
         setFlowGuardFlag(true);
      }

      COMPOSE_STABILITY = 8;
   }

   public abstract boolean isMinibossEntity(LivingEntity livingEntity);

   public static void setFlowGuardFlag(boolean flag) {
      flowGuardFlag = flag;
   }
}
