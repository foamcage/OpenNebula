package zip.nebula.client.feature.fishing.mechanics;

import java.awt.Color;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.WorldEvents.ChunkEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.render.WorldRender3D;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
public final class FishingWaterChunkScanner {
   public static final FishingWaterChunkScanner INSTANCE = new FishingWaterChunkScanner();
   public static final Set TRACKED_SET = new LinkedHashSet();
   public static final ConcurrentLinkedQueue pendingQueue = new ConcurrentLinkedQueue();

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (FishingMacroFeature.INSTANCE.getLavaWormFinder() && !pendingQueue.isEmpty()) {
         if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.UNKNOWN && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
            pendingQueue.clear();
         } else if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
            LevelChunk levelChunk = (LevelChunk)pendingQueue.poll();
            if (levelChunk != null) {
               LevelChunk levelChunk2 = levelChunk;
               this.handleChunk(levelChunk2);
            }
         }
      }
   }

   private void handleChunk(LevelChunk levelChunk) {
      int idx = levelChunk.getPos().x() << 4;
      int index = levelChunk.getPos().z() << 4;

      for (int i = 0; i < 16; i++) {
         for (int j = 64; j < 256; j++) {
            for (int k = 0; k < 16; k++) {
               int index2 = idx + i;
               int index3 = index + k;
               BlockPos pos = new BlockPos(index2, j, index3);
               Block block = levelChunk.getBlockState(pos).getBlock();
               if (Objects.equals(block, Blocks.LAVA)) {
                  TRACKED_SET.add(pos);
               }
            }
         }
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.resetChunkScanner();
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (FishingMacroFeature.INSTANCE.getLavaWormFinder() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
         if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE) || !MacroLifecycleManager.INSTANCE.hasState()) {
            Iterable iterable = TRACKED_SET;

            for (Object item : iterable) {
               BlockPos pos = (BlockPos)item;
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), new Color(255, 0, 0, 16), Color.RED, 0.0, false, false, 8, null
               );
            }
         }
      }
   }

   @Subscribe
   public final void onUnload(ChunkEvent.Unload unload) {
      if (FishingMacroFeature.INSTANCE.getLavaWormFinder()) {
         int idx = unload.getChunk().getPos().x();
         int index = unload.getChunk().getPos().z();
         int index2 = idx * 16;
         int index3 = index * 16;
         if (index2 >= 512 && index2 <= 1024 && index3 >= 512 && index3 <= 1024) {
            if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.UNKNOWN) {
               pendingQueue.add(unload.getChunk());
            } else if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
               this.handleChunk(unload.getChunk());
            }
         }
      }
   }

   public final void resetChunkScanner() {
      TRACKED_SET.clear();
      pendingQueue.clear();
   }
}
