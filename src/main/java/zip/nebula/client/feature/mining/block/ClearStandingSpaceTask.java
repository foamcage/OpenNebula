package zip.nebula.client.feature.mining.block;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.util.pathfinding.grid.BlockPassabilityGrid;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.grid.PathNodeGrid;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.PackedBlockPos;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.vein.route.TunnelOpeningPlanner;
public final class ClearStandingSpaceTask {
   public static final Set resolveItemSetForBounds(AABB bounds) {
      double value = bounds.minY - 0.01;
      Iterable iterable = BlockPos.betweenClosed(
         BlockPos.containing(bounds.minX, value, bounds.minZ), BlockPos.containing(bounds.maxX, value, bounds.maxZ)
      );
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         BlockPos pos = (BlockPos)item;
         list.add(pos.immutable());
      }

      return CollectionsKt.toSet((List)list);
   }

   public static Set resolveItemSetForBounds(AABB bounds, int idx, Object obj) {
      if ((idx & 1) != 0) {
         bounds = MinecraftAccessor.getPlayer().getBoundingBox();
      }

      return resolveItemSetForBounds(bounds);
   }

   public static final boolean isReady() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player.onGround() && NativePathfinderBridge.INSTANCE.isReady() && PathfindingMapCache.INSTANCE.isActive()) {
         Set set = resolveItemSetForBounds(null, 1, null);
         Iterator it = set.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            BlockPos pos = (BlockPos)it.next();
            int idx = 0;
            int x = pos.getX();

            while (it.hasNext()) {
               BlockPos pos2 = (BlockPos)it.next();
               idx = pos2.getX();
               if (x > idx) {
                  x = idx;
               }
            }

            int index = x >> 4;
            Iterable iterable = set;
            int index2 = index;
            it = iterable.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            } else {
               pos = (BlockPos)it.next();
               int index3 = 0;
               int z = pos.getZ();

               while (it.hasNext()) {
                  BlockPos pos3 = (BlockPos)it.next();
                  index3 = pos3.getZ();
                  if (z > index3) {
                     z = index3;
                  }
               }

               int index4 = z >> 4;
               iterable = set;
               int index5 = index4;
               it = iterable.iterator();
               if (!it.hasNext()) {
                  throw new NoSuchElementException();
               } else {
                  pos = (BlockPos)it.next();
                  int index6 = 0;
                  int x2 = pos.getX();

                  while (it.hasNext()) {
                     BlockPos pos4 = (BlockPos)it.next();
                     index6 = pos4.getX();
                     if (x2 < index6) {
                        x2 = index6;
                     }
                  }

                  int index7 = x2 >> 4;
                  iterable = set;
                  int index8 = index7;
                  it = iterable.iterator();
                  if (!it.hasNext()) {
                     throw new NoSuchElementException();
                  } else {
                     pos = (BlockPos)it.next();
                     int index9 = 0;
                     int z2 = pos.getZ();

                     while (it.hasNext()) {
                        BlockPos pos5 = (BlockPos)it.next();
                        index9 = pos5.getZ();
                        if (z2 < index9) {
                           z2 = index9;
                        }
                     }

                     int index10 = z2 >> 4;
                     WorldCachingHudFeature.ChunkBounds chunkBounds = new WorldCachingHudFeature.ChunkBounds(index2, index5, index8, index10);
                     if (PathfindingMapCache.INSTANCE.resolveLongOpenHashSet(chunkBounds).size() < chunkBounds.getCounter()) {
                        return false;
                     } else {
                        if (matchesVec(player.position())) {
                           iterable = set;
                           boolean flag;
                           if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                              flag = true;
                           } else {
                              Iterator it2 = iterable.iterator();

                              flag = true;
                              while (it2.hasNext()) {

                                 Object obj = it2.next();
                                 BlockPos pos6 = (BlockPos)obj;
                                 if (!matchesVec(new Vec3((double)pos6.getX() + 0.5, player.getY(), (double)pos6.getZ() + 0.5))) {
                                    flag = false;
                                    break;
                                 }
                              }
                           }

                           if (flag) {
                              return true;
                           }
                        }

                        return false;
                     }
                  }
               }
            }
         }
      } else {
         return false;
      }
   }

   private static final boolean matchesVec(Vec3 vec) {
      SurfaceInfo surfaceInfo = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(vec);
      boolean flag;
      if (surfaceInfo != null) {
         SurfaceInfo surfaceInfo2 = surfaceInfo;
         flag = MinecraftAccessor.getPlayer().getY() - surfaceInfo2.getTop() > 1.0;
      } else {
         flag = true;
      }

      return flag;
   }

   public static final boolean isReadyPrimary() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      return player.onGround() && player.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4;
   }

   public static final BlockPos resolveBlockPosForContext(PathNodeGrid pathNodeGrid, BlockPassabilityGrid blockPassabilityGrid) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      PackedBlockPos packedBlockPos = (PackedBlockPos)CollectionsKt.firstOrNull(
         TunnelOpeningPlanner.INSTANCE.collectHeadroomObstacles(pathNodeGrid, blockPassabilityGrid, player.getX(), player.getY(), player.getZ())
      );
      if (packedBlockPos == null) {
         return null;
      } else {
         PackedBlockPos packedBlockPos2 = packedBlockPos;
         return new BlockPos(packedBlockPos2.getBlockX(), packedBlockPos2.getBlockY(), packedBlockPos2.getBlockZ());
      }
   }

   public static final String transformLabel(String str, BlockPos pos) {
      String text2 = MinecraftAccessor.getPlayer().blockPosition().toShortString();
      String text = MinecraftAccessor.getLevel().getBlockState(pos).getBlock().getName().getString();
      String text3 = pos.toShortString();
      String text4 = text;
      String text5 = text2;
      return str + ": no walk surface where I stand at " + text5 + ", breaking " + text4 + " at " + text3 + " to stand free";
   }
}
