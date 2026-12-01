package zip.nebula.client.feature.mining.core;

import java.util.List;
import kotlin.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.rotation.core.Rotation;

import zip.nebula.client.feature.mining.block.ActiveBlockAimTarget;
import zip.nebula.client.feature.mining.block.PlannedBlockBreak;
import zip.nebula.client.feature.mining.vein.solver.VeinBreakBatch;
public interface MiningSessionController {
   void advanceMiningCycle();

   boolean hasClearLineOfSight(Vec3 vec, Vec3 vec2);

   boolean isActivelyMining();

   void setPaused(boolean flag);

   BlockPos getCurrentTargetBlock();

   ActiveBlockAimTarget getActiveBlockTarget();

   boolean isAimedAtTarget(Rotation rotation);

   PlannedBlockBreak getNextPlannedBlock();

   void blacklistBrokenBlocks(VeinBreakBatch veinBreakBatch);

   void cancelActiveRotation();

   Pair getPendingRecoveryPair();

   SlayerFootworkController getMovementState();

   List getPlannedBlockPositions();

   void returnToAnchor(BlockPos pos);

   Vec3 getCurrentAimPoint();

   void tickMining();

   List getQueuedTargets();

   boolean isWaitingForRecovery();

   void onBlockBrokenTick();
}
