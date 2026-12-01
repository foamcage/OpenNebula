package zip.nebula.client.util.pathfinding.etherwarp;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.mixins.world.MixinPlayer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
public final class EtherwarpAimHelper {
   public static final EtherwarpAimHelper INSTANCE = new EtherwarpAimHelper();

   public final boolean canLocalPlayer(LocalPlayer player) {
      return player.getAbilities().flying || !player.onGround() && !player.isInWater() && !player.onClimbable();
   }

   public final double resolveLocalPlayer(LocalPlayer player) {
      return MobHeadTextureUtil.resolveDistanceForPlayerPrimary(player);
   }

   public final Vec3 collectPosition(LocalPlayer player) {
      return MobHeadTextureUtil.resolveVecForPlayer(player).add(0.0, this.resolveLocalPlayer(player), 0.0);
   }

   public final Vec3 collectPositionNow(LocalPlayer player) {
      Vec3 vec = MobHeadTextureUtil.resolveVecForPlayer(player);
      return vec.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player, vec), 0.0);
   }

   public final Vec3 collectPositionSafe(LocalPlayer player) {
      return this.canLocalPlayer(player) ? this.collectPosition(player).add(player.getDeltaMovement()) : this.collectPosition(player);
   }

   public final List collectItems(LocalPlayer player, int idx) {
      Vec3 vec = this.collectPositionNow(player);
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         ClientLevel level2 = level;
         ArrayList list = new ArrayList(idx + 1);
         Vec3 vec2 = null;
         vec2 = Vec3.ZERO;
         Vec3 vec3 = null;
         vec3 = player.getDeltaMovement();
         boolean flag = false;
         list.add(vec);

         for (int i = 0; i < idx; i++) {
            if (!flag) {
               Vec3 vec4 = vec2.add(vec3);
               if (level2.noCollision(player, player.getBoundingBox().move(vec4))) {
                  vec2 = vec4;
               } else {
                  flag = true;
               }

               vec3 = new Vec3(vec3.x * 0.91, (vec3.y - 0.08) * 0.98, vec3.z * 0.91);
            }

            list.add(vec.add(vec2));
         }

         return list;
      } else {
         int index = idx + 1;
         ArrayList list2 = new ArrayList(index);

         for (int j = 0; j < index; j++) {
            list2.add(vec);
         }

         return list2;
      }
   }

   public final boolean canLocalPlayer(LocalPlayer player, Rotation rotation, BlockPos pos, float floatVal) {
      return RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation, pos, this.collectPosition(player), floatVal);
   }

   public static boolean canEtherwarpAimHelper(
      EtherwarpAimHelper etherwarpAimHelper, LocalPlayer player, Rotation rotation, BlockPos pos, float floatVal, int idx, Object obj
   ) {
      if ((idx & 8) != 0) {
         floatVal = 0.04F;
      }

      return etherwarpAimHelper.canLocalPlayer(player, rotation, pos, floatVal);
   }

   private boolean canLocalPlayerNow(LocalPlayer player) {
      return !player.getAbilities().flying && System.nanoTime() - MovementController.INSTANCE.getMovementLockStartNanos() < 75000000L;
   }

   private Vec3 collectPositionDirect(LocalPlayer player) {
      return MobHeadTextureUtil.resolveVecForPlayer(player).add(0.0, 1.62, 0.0);
   }

   public final boolean canLocalPlayer(LocalPlayer player, Rotation rotation, BlockPos pos) {
      return this.canLocalPlayerNow(player) && !RaycastUtil.canEtherwarpToBlockDefault(RaycastUtil.INSTANCE, rotation, pos, this.collectPositionDirect(player), 0.0F, 8, null);
   }

   public final Rotation resolveRotation(LocalPlayer player, Rotation rotation, BlockPos pos) {
      if (!this.canLocalPlayer(player, rotation, pos)) {
         return rotation;
      } else {
         Rotation.Companion COMPANION = Rotation.COMPANION;
         Vec3[] vecs = new Vec3[]{this.collectPositionNow(player), this.collectPositionDirect(player)};
         return Rotation.Companion.invokeWithDefaults(COMPANION, pos, CollectionsKt.listOf(vecs), 0.0F, 4, null);
      }
   }

   public final boolean canLocalPlayerSafe(LocalPlayer player) {
      if (!player.getAbilities().flying) {
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null);
         return true;
      } else {
         boolean flag = MovementController.OverrideClientInput.INSTANCE.keyPresses.jump();
         if (!flag && ((MixinPlayer)player).nebulaClient$getJumpTriggerTime() > 0) {
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, false, false, null, 79, null);
            return false;
         } else {
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, true, true, null, 79, null);
            return true;
         }
      }
   }

   public final void updateEtherwarpAim() {
      MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, false, true, null, 79, null);
   }

   public final boolean canBlockPos(BlockPos pos, Vec3 vec) {
      if (!Objects.equals(BlockPos.containing(vec.x, (double)pos.getY(), vec.z), pos)) {
         return false;
      } else {
         double value = vec.y - (double)pos.getY();
         return value >= 0.0 && value < 2.0;
      }
   }

   public final boolean canLocalPlayerDirect(LocalPlayer player) {
      return player.getDeltaMovement().length() < 0.05;
   }
}
