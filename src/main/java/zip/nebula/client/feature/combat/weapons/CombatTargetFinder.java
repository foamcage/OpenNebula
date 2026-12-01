package zip.nebula.client.feature.combat.weapons;

import net.minecraft.world.entity.LivingEntity;

import zip.nebula.client.feature.combat.core.CombatStrategy;
public interface CombatTargetFinder {
   LivingEntity findBestEntity(CombatStrategy combatStrategy);

   LivingEntity resolveAttackEntity(LivingEntity livingEntity, CombatStrategy combatStrategy);
}
