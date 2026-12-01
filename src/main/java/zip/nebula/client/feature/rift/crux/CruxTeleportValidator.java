package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class CruxTeleportValidator {
   public static final CruxTeleportValidator INSTANCE = new CruxTeleportValidator();
   public static final Function2 composeContent = (pos, blockState) -> CruxTeleportValidator.canBlockPos((BlockPos) pos, (BlockState) blockState);

   public final Function2 getComposeContent() {
      return composeContent;
   }

   public final boolean canPosition(Vec3 vec, CombatTarget combatTarget, double doubleVal, Rotation rotation, Function2 block, Function1 callback) {
      EntityHitResult entityHitResult = RaycastUtil.INSTANCE.raycastEntityByRotation(vec, rotation, doubleVal, ((java.util.function.Predicate) entity -> CruxTeleportValidator.hasCombatTarget(combatTarget, callback, (Entity) entity)));
      if (entityHitResult != null && combatTarget.matchesEntity(entityHitResult.getEntity())) {
         double distance = entityHitResult.getLocation().distanceTo(vec);
         BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, vec, rotation, distance, true, false, false, false, block, 96, null);
         return RaycastUtil.INSTANCE.isMiss(blockHitResult);
      } else {
         return false;
      }
   }

   public static boolean canCruxTeleportValidator(
      CruxTeleportValidator cruxTeleportValidator, Vec3 vec, CombatTarget combatTarget, double doubleVal, Rotation rotation, Function2 block, Function1 callback, int idx, Object obj
   ) {
      if ((idx & 8) != 0) {
         block = composeContent;
      }

      if ((idx & 16) != 0) {
         callback = null;
      }

      return cruxTeleportValidator.canPosition(vec, combatTarget, doubleVal, rotation, block, callback);
   }

   public static final boolean canBlockPos(BlockPos pos, BlockState blockState) {
      return !blockState.getCollisionShape(MinecraftAccessor.getLevel(), pos).isEmpty();
   }

   public static final boolean hasCombatTarget(CombatTarget combatTarget, Function1 callback, Entity entity) {
      return EntitySelector.CAN_BE_PICKED.test(entity) && (combatTarget.matchesEntity(entity) || (!(callback != null) || (!(Boolean)callback.invoke(entity))));
   }
}
