package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.pathfinding.grid.BlockStateTableSerializer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.mining.core.AbstractHeldItemAction;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
public final class MineshaftCampfireTask extends AbstractHeldItemAction {
   public static final MineshaftCampfireTask.Companion COMPANION = new MineshaftCampfireTask.Companion(null);
   public final BlockPos blockPos;
   public final BlockPos blockPosPrimary;
   public boolean enabled;
   public boolean enabledPrimary;
   public Integer index;
   public static long lastTimestampMs;

   public MineshaftCampfireTask(BlockPos blockPos2, int idx) {
      super("mining-campfire", idx, 200);
      this.blockPos = blockPos2;
      this.blockPosPrimary = this.blockPos.above();
   }

   @Override
   public AbstractHeldItemAction.ActionResult tickExecution() {
      Integer index2 = this.index;
      if (index2 != null) {
         int idx = index2.intValue();
         return MiningStatsFetcher.INSTANCE.getCountPrimary() < idx ? AbstractHeldItemAction.ActionResult.Done.INSTANCE : AbstractHeldItemAction.ActionResult.Working.INSTANCE;
      } else {
         if (!this.enabledPrimary && MinecraftAccessor.getLevel().getBlockState(this.blockPosPrimary).is(Blocks.FURNACE)) {
            this.enabledPrimary = true;
            lastTimestampMs = System.currentTimeMillis();
         }

         if (this.enabledPrimary) {
            if (this.rotateTowardTarget(new BlockAim(this.blockPosPrimary, 4.0), true, ((kotlin.jvm.functions.Function1) (_a0) -> MineshaftCampfireTask.matchesMineshaftCampfireTask((MineshaftCampfireTask)(this), ((HitResult) _a0))))) {
               this.index = MiningStatsFetcher.INSTANCE.getCountPrimary();
            }
         } else if (!this.enabled) {
            this.enabled = this.rotateTowardTarget(
               new BlockAim(this.blockPos, WorldUtils.topCenterOf(this.blockPos), 4.0, 0.35),
               false,
               ((kotlin.jvm.functions.Function1) (_a0) -> MineshaftCampfireTask.matchesMineshaftCampfireTaskPrimary((MineshaftCampfireTask)(this), ((HitResult) _a0)))
            );
         }

         return AbstractHeldItemAction.ActionResult.Working.INSTANCE;
      }
   }

   @Override
   public String getFailureReason() {
      return this.index != null
         ? "no warm-up after the click"
         : (
            this.enabledPrimary
               ? "the aim didn't reach the campfire"
               : (this.enabled ? "no campfire appeared on " + this.blockPos.toShortString() : "the aim didn't reach the top of " + this.blockPos.toShortString())
         );
   }

   private boolean canHandleHitResult(HitResult hitResult) {
      return hitResult instanceof BlockHitResult
         && ((BlockHitResult)hitResult).getType() == HitResult.Type.BLOCK
         && Objects.equals(((BlockHitResult)hitResult).getBlockPos(), this.blockPos)
         && ((BlockHitResult)hitResult).getDirection() == Direction.UP;
   }

   private boolean canHandleHitResultPrimary(HitResult hitResult) {
      return hitResult instanceof BlockHitResult
         && ((BlockHitResult)hitResult).getType() == HitResult.Type.BLOCK
         && Objects.equals(((BlockHitResult)hitResult).getBlockPos(), this.blockPosPrimary);
   }

   public static final boolean matchesMineshaftCampfireTask(MineshaftCampfireTask mineshaftCampfireTask, HitResult hitResult) {
      return mineshaftCampfireTask.canHandleHitResultPrimary(hitResult);
   }

   public static final boolean matchesMineshaftCampfireTaskPrimary(MineshaftCampfireTask mineshaftCampfireTask, HitResult hitResult) {
      return mineshaftCampfireTask.canHandleHitResult(hitResult);
   }

   public static final long getLastTimestampMs() {
      return lastTimestampMs;
   }

   public MineshaftCampfireTask(BlockPos pos, int idx, DefaultConstructorMarker defaultMarker) {
      this(pos, idx);
   }



   public static final class Companion {
      public Companion() {
      }

      public final boolean isReady() {
         if (System.currentTimeMillis() - MineshaftCampfireTask.getLastTimestampMs() >= 300000L) {
            String[] strs = new String[]{"PORTABLE_CAMPFIRE"};
            if (SkyBlockMenuHelper.INSTANCE.resolveCount(strs) != null) {
               return true;
            }
         }

         return false;
      }

      public final MineshaftCampfireTask resolvePortableCampfire(Function1 callback) {
         String[] strs = new String[]{"PORTABLE_CAMPFIRE"};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
         if (intVal != null) {
            int idx = intVal;
            BlockPos pos = this.resolveBlockPosForFunction(callback);
            if (pos == null) {
               return null;
            } else {
               BlockPos pos2 = pos;
               return new MineshaftCampfireTask(pos2, idx, null);
            }
         } else {
            return null;
         }
      }

      private BlockPos resolveBlockPosForFunction(Function1 callback) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         Vec3 eyePosition = player.getEyePosition();
         Vec3 vec = Vec3.directionFromRotation(0.0F, player.getYRot());
         BlockPos pos2 = BlockPos.containing(eyePosition);
         Sequence sequence = SequencesKt.filter(
            SequencesKt.filter(
               SequencesKt.map(
                  CollectionsKt.asSequence(BlockPos.betweenClosed(pos2.offset(-4, -4, -4), pos2.offset(4, -1, 4))),
                  ((kotlin.jvm.functions.Function1) pos -> MineshaftCampfireTask.Companion.transformBlockPos((BlockPos) pos))
               ),
               ((kotlin.jvm.functions.Function1) pos -> MineshaftCampfireTask.Companion.matchesPlayer(player, eyePosition, (BlockPos) pos))
            ),
            ((kotlin.jvm.functions.Function1) pos -> MineshaftCampfireTask.Companion.matchesFunction(callback, eyePosition, (BlockPos) pos))
         );
         Iterator it = sequence.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item = it.next();
            if (!it.hasNext()) {
               obj = item;
            } else {
               BlockPos pos3 = (BlockPos)item;
               double value = vec.dot(new Vec3((double)pos3.getX() + 0.5 - eyePosition.x, 0.0, (double)pos3.getZ() + 0.5 - eyePosition.z).normalize());

               do {
                  Object item2 = it.next();
                  BlockPos pos4 = (BlockPos)item2;
                  double value2 = vec.dot(new Vec3((double)pos4.getX() + 0.5 - eyePosition.x, 0.0, (double)pos4.getZ() + 0.5 - eyePosition.z).normalize());
                  if (Double.compare(value, value2) > 0) {
                     item = item2;
                     value = value2;
                  }
               } while (it.hasNext());

               obj = item;
            }
         }

         return (BlockPos)obj;
      }

      private boolean canHandleBlockPos(BlockPos pos) {
         ClientLevel level = MinecraftAccessor.getLevel();
         BlockState blockState = level.getBlockState(pos);
         return blockState.isCollisionShapeFullBlock(level, pos)
            && !BlockStateTableSerializer.INSTANCE.isInteractableBlock(blockState)
            && level.getBlockState(pos.above()).isAir()
            && !MinecraftAccessor.getPlayer().getBoundingBox().intersects(new AABB(pos.above()));
      }

      private boolean canHandleBlockPos(BlockPos pos, Function1 callback) {
         ClientLevel level = MinecraftAccessor.getLevel();
         if (!(Boolean)callback.invoke(level.getBlockState(pos))) {
            Iterable entries = MineshaftCampfireTask.Companion.EntriesHolder.entries;
            boolean flag;
            if (entries instanceof Collection && ((Collection)entries).isEmpty()) {
               flag = true;
            } else {
               Iterator it = entries.iterator();

               flag = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  Direction direction = (Direction)obj;
                  if ((Boolean)callback.invoke(level.getBlockState(pos.relative(direction))) || (Boolean)callback.invoke(level.getBlockState(pos.above().relative(direction)))) {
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

      private boolean canHandleVec(Vec3 vec, BlockPos pos) {
         Vec3 vec2 = WorldUtils.topCenterOf(pos);
         BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE, vec, vec2.add(vec2.subtract(vec).normalize().scale(0.1)), false, false, false, false, null, 124, null
         );
         return blockHitResult.getType() == HitResult.Type.BLOCK
            && Objects.equals(blockHitResult.getBlockPos(), pos)
            && blockHitResult.getDirection() == Direction.UP;
      }

      public static final BlockPos transformBlockPos(BlockPos pos) {
         return pos.immutable();
      }

      public static final boolean matchesPlayer(LocalPlayer player, Vec3 vec, BlockPos pos) {
         if (!Objects.equals(pos, player.getOnPos())) {
            double distance = vec.distanceTo(WorldUtils.topCenterOf(pos));
            if ((2.0 <= distance) && (distance <= 3.5)) {
               return true;
            }
         }

         return false;
      }

      public static final boolean matchesFunction(Function1 callback, Vec3 vec, BlockPos pos) {
         return MineshaftCampfireTask.COMPANION.canHandleBlockPos(pos)
            && MineshaftCampfireTask.COMPANION.canHandleBlockPos(pos, callback)
            && MineshaftCampfireTask.COMPANION.canHandleVec(vec, pos);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public static final class EntriesHolder {
         public static final EnumEntries entries = EnumEntriesKt.enumEntries(Direction.values());
      }
   }
}
