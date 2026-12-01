package zip.nebula.client.feature.mining.vein.solver;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
public final class VeinClaimCache {
   public final Function1 blockFilter;
   public int cachedTick;
   public List cachedClaims;

   public final Set getContestedBlocks(BlockPos pos) {
      HashSet set = new HashSet();

      for (VeinContestTracker.VeinClaim veinClaim : ((Iterable<VeinContestTracker.VeinClaim>)(this.getClaims()))) {
         if (pos == null || veinClaim.isConfirmed() || !veinClaim.isNearBlock(pos)) {
            Iterable blocks = veinClaim.getBlocks();
            Collection collection = set;

            for (Object item : blocks) {
               BlockPos pos2 = (BlockPos)item;
               if (WorldUtils.distanceToBlockCenter(veinClaim.getPlayerEyePos(), pos2) <= 10.0) {
                  collection.add(item);
               }
            }
         }
      }

      return set;
   }

   public static List getClaimsNearBlockDefault(VeinClaimCache veinClaimCache, BlockPos pos, double doubleVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         doubleVal = 4.5;
      }

      return veinClaimCache.getClaimsNearBlock(pos, doubleVal);
   }

   public final List getClaimsNearEyePos(Vec3 vec, double doubleVal) {
      Iterable claims = this.getClaims();
      Collection list = new ArrayList();

      for (Object item : claims) {
         boolean flag;
         label48: {
            VeinContestTracker.VeinClaim veinClaim = (VeinContestTracker.VeinClaim)item;
            if (veinClaim.getPlayerEyePos().distanceTo(vec) <= 10.0) {
               Iterable blocks = veinClaim.getBlocks();
               if (blocks instanceof Collection && ((Collection)blocks).isEmpty()) {
                  flag = false;
               } else {
                  label57: {
                     for (Object item2 : blocks) {
                        BlockPos pos = (BlockPos)item2;
                        if (WorldUtils.distanceToBlockCenter(vec, pos) <= doubleVal) {
                           flag = true;
                           break label57;
                        }
                     }

                     flag = false;
                  }
               }

               if (flag) {
                  flag = true;
                  break label48;
               }
            }

            flag = false;
         }

         if (flag) {
            list.add(item);
         }
      }

      return (List)list;
   }

   public VeinClaimCache(Function1 blockFilter2) {
      this.blockFilter = blockFilter2;
      this.cachedTick = -1;
      this.cachedClaims = CollectionsKt.emptyList();
   }

   public final List getClaimsNearBlock(BlockPos pos, double doubleVal) {
      return this.getClaimsNearEyePos(
         WorldUtils.topCenterOf(pos).add(0.0, (double)MinecraftAccessor.getPlayer().getEyeHeight(Pose.STANDING), 0.0), doubleVal
      );
   }

   public final List getClaims() {
      if (this.cachedTick != VeinContestTracker.INSTANCE.getTickCounter()) {
         this.cachedClaims = VeinContestTracker.INSTANCE.findClaims(this.blockFilter);
         this.cachedTick = VeinContestTracker.INSTANCE.getTickCounter();
      }

      return this.cachedClaims;
   }

   public final VeinContestTracker.VeinClaim getEarliestClaimNearBlock(BlockPos pos, double doubleVal) {
      Iterable claimsNearBlock = this.getClaimsNearBlock(pos, doubleVal);
      Iterator it = claimsNearBlock.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            VeinContestTracker.VeinClaim veinClaim = (VeinContestTracker.VeinClaim)item;
            int startedAtTick = veinClaim.getStartedAtTick();

            do {
               Object item2 = it.next();
               VeinContestTracker.VeinClaim veinClaim2 = (VeinContestTracker.VeinClaim)item2;
               int startedAtTick2 = veinClaim2.getStartedAtTick();
               if (startedAtTick > startedAtTick2) {
                  item = item2;
                  startedAtTick = startedAtTick2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (VeinContestTracker.VeinClaim)obj;
   }

   public static VeinContestTracker.VeinClaim getEarliestClaimNearBlockDefault(VeinClaimCache veinClaimCache, BlockPos pos, double doubleVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         doubleVal = 4.5;
      }

      return veinClaimCache.getEarliestClaimNearBlock(pos, doubleVal);
   }
}
