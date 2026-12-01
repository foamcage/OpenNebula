package zip.nebula.client.feature.combat.weapons;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.util.entity.MobHeadTextureUtil;

public abstract class CombatTarget {
   public static final int COUNT;


   public abstract LivingEntity getTargetEntity();

   public final boolean matchesEntity(Entity entity) {
      return MobHeadTextureUtil.matchesEntityAlt(this.getTargetEntity(), entity);
   }

   static {

      COUNT = 8;
   }

}
