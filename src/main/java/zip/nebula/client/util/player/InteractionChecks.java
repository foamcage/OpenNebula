package zip.nebula.client.util.player;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.util.pathfinding.grid.BlockStateTableSerializer;

public final class InteractionChecks {
   public static final boolean plainRightClick(HitResult hitResult) {
      return (hitResult == null || hitResult.getType() == HitResult.Type.MISS) || ((
            !(hitResult instanceof EntityHitResult) && ((
                  hitResult instanceof BlockHitResult
                     ? !BlockStateTableSerializer.INSTANCE.isInteractableBlock(MinecraftAccessor.getLevel().getBlockState(((BlockHitResult)hitResult).getBlockPos()))
                     : false
               ))
         ));
   }

   public static final boolean isNoScreenOpen() {
      return MinecraftAccessor.getInstance().gui.screen() == null;
   }
}
