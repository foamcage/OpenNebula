package zip.nebula.client.mixins.world;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.event.WorldEvents.ChunkEvent;

@Mixin({ClientChunkCache.class})
public class MixinClientChunkCache {
   @Shadow
   @Final
   private ClientLevel level;

   @Inject(
      method = {"replaceWithPacketData"},
      at = {@At("TAIL")}
   )
   private void processCount(int idx, int index, FriendlyByteBuf friendlyByteBuf, Map map, Consumer consumer, CallbackInfoReturnable callbackInfoReturnable) {
      LevelChunk chunk = (LevelChunk)callbackInfoReturnable.getReturnValue();
      if (chunk != null) {
         new ChunkEvent.Unload(this.level, chunk).postEvent();
      }
   }

   @Inject(
      method = {"replaceWithPacketData"},
      at = {@At(
         value = "NEW",
         target = "net/minecraft/world/level/chunk/LevelChunk",
         shift = Shift.BEFORE
      )}
   )
   private void processCount(
      int idx, int index, FriendlyByteBuf friendlyByteBuf, Map map, Consumer consumer, CallbackInfoReturnable callbackInfoReturnable, @Local(name = {"chunk"}) LevelChunk levelChunk
   ) {
      if (levelChunk != null) {
         new ChunkEvent.Load(this.level, levelChunk).postEvent();
      }
   }

   @Inject(
      method = {"drop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientChunkCache$Storage;drop(ILnet/minecraft/world/level/chunk/LevelChunk;)V"
      )}
   )
   private void processChunkPos(ChunkPos chunkPos, CallbackInfo callbackInfo, @Local(name = {"currentChunk"}) LevelChunk levelChunk) {
      new ChunkEvent.Load(this.level, levelChunk).postEvent();
   }

   @ModifyExpressionValue(
      method = {"updateViewRadius"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientChunkCache$Storage;inRange(II)Z"
      )}
   )
   private boolean isEnabled(boolean flag, @Local(name = {"chunk"}) LevelChunk levelChunk) {
      if (!flag) {
         new ChunkEvent.Load(this.level, levelChunk).postEvent();
      }

      return flag;
   }
}
