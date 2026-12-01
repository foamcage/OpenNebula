package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftNavigationHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
public final class MineshaftCrystalCollectStep extends AbstractMineshaftStep {
   public static final MineshaftCrystalCollectStep.Companion COMPANION = new MineshaftCrystalCollectStep.Companion(null);
   public final MineshaftNavigationHelper noLeaps = new MineshaftNavigationHelper(null, 1, null);
   public RotationHandle entry;
   public int count;
   public Long timestamp;
   public long secondaryTimestamp = 60L;
   public static final Vec3 position = Vec3.atBottomCenterOf(new BlockPos(-126, 7, -175));
   public static final BlockPos blockPos = new BlockPos(-125, 8, -175);
   public static final BoundingBox boundingBox = new BoundingBox(-125, 8, -179, -117, 20, -171);

   public MineshaftCrystalCollectStep(MineshaftRunState mineshaftRunState) {
      super(mineshaftRunState);
   }

   @Override
   public void resetTask() {
      this.count = 0;
   }

   @Override
   public MineshaftStepOutcome tickTask() {
      ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
      long tick = shaftFactsAlt.getTick();
      Boolean isCrystalFound = shaftFactsAlt.isCrystalFound();
      MineshaftCode code = shaftFactsAlt.getCode();
      if ((!(code != null) || (!code.isCrystalVariant())) || isCrystalFound == null) {
         return this.skipWithReason("no crystal to collect");
      } else if (isCrystalFound) {
         return this.getMineshaftContext().getCrystalsCollected() > 0 ? MineshaftStepOutcome.DONE : this.skipWithReason("no crystal to collect");
      } else if (this.getMineshaftContext().getCrystalsCollected() >= 3) {
         long val;
         if (this.timestamp != null) {
            val = this.timestamp;
         } else {
            this.timestamp = tick;
            val = tick;
         }

         long val2 = val;
         return tick - val2 >= this.secondaryTimestamp ? this.skipWithReason("crystal not collected after 3 clicks") : MineshaftStepOutcome.RUNNING;
      } else {
         switch (this.noLeaps.resolvePhaseForVec(position, 0.5, Vec3.atCenterOf(blockPos), tick)) {
            case FAILED:
               return this.skipWithReason("no path to the crystal");
            case WALKING:
               return MineshaftStepOutcome.RUNNING;
            case ARRIVED:
               boolean flag;
               if (this.timestamp != null) {
                  long val3 = this.timestamp.longValue();
                  flag = tick - val3 < this.secondaryTimestamp;
               } else {
                  flag = false;
               }

               if (flag) {
                  return MineshaftStepOutcome.RUNNING;
               }

               RotationHandle rotationHandle = RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new BlockAim(blockPos, MinecraftAccessor.getPlayer().blockInteractionRange()),
                  new AimSettings(MineshaftVectorUtil.getRotationSpeedModifier(), true, false, null, null, null, 60, null),
                  false,
                  4,
                  null
               );
               this.entry = rotationHandle;
               if (rotationHandle.isState()) {
                  this.scheduleWaitCondition(true, ((kotlin.jvm.functions.Function1) (_a0) -> MineshaftCrystalCollectStep.canHandleMineshaftCrystal((MineshaftCrystalCollectStep)(this), ((HitResult) _a0))), ((kotlin.jvm.functions.Function0) () -> MineshaftCrystalCollectStep.resolveMineshaftCrystal(this, tick)));
               }

               if (InteractionChecks.isNoScreenOpen()) {
                  this.count++;
                  if ((long)this.count >= 60L) {
                     this.cancelWaitCondition();
                     MineshaftRunState mineshaftContext = this.getMineshaftContext();
                     int crystalsCollected = mineshaftContext.getCrystalsCollected();
                     mineshaftContext.setCrystalsCollected(crystalsCollected + 1);
                     this.count = 0;
                  }
               }

               return MineshaftStepOutcome.RUNNING;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   @Override
   public void stopTask() {
      this.cancelWaitCondition();
      this.noLeaps.updateStatePrimary();
      if (this.entry != null) {
         this.entry.processTarget();
      }

      this.entry = null;
   }

   private boolean canHandleHitResult(HitResult hitResult) {
      return hitResult instanceof BlockHitResult
         && ((BlockHitResult)hitResult).getType() == HitResult.Type.BLOCK
         && boundingBox.isInside(((BlockHitResult)hitResult).getBlockPos());
   }

   public static final Unit resolveMineshaftCrystal(MineshaftCrystalCollectStep mineshaftCrystalCollectStep, long longVal) {
      MineshaftRunState mineshaftContext = mineshaftCrystalCollectStep.getMineshaftContext();
      int crystalsCollected = mineshaftContext.getCrystalsCollected();
      mineshaftContext.setCrystalsCollected(crystalsCollected + 1);
      mineshaftCrystalCollectStep.timestamp = longVal;
      mineshaftCrystalCollectStep.secondaryTimestamp = mineshaftCrystalCollectStep.jitterDelay(60L);
      mineshaftCrystalCollectStep.count = 0;
      return Unit.INSTANCE;
   }

   public static final boolean canHandleMineshaftCrystal(MineshaftCrystalCollectStep mineshaftCrystalCollectStep, HitResult hitResult) {
      return mineshaftCrystalCollectStep.canHandleHitResult(hitResult);
   }

   public static final BoundingBox getBoundingBox() {
      return boundingBox;
   }

   


   public static final class Companion {
      public Companion() {
      }

      public final BoundingBox getBoundingBox() {
         return MineshaftCrystalCollectStep.getBoundingBox();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
