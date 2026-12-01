package zip.nebula.client.feature.qol.fairysoul;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.qol.FairySoulMacroFeature;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.misc.FairySoulStep;
public final class FairySoulDigStep extends FairySoulStep {
   public final List blocksToDig;
   public final FairySoulWaypoint soulEntry;
   public final int requiredBreakingPower;
   public final List sortedBlocks;
   public BlockPos currentDigBlock;
   public long blockStartMark;
   public int retryCount;
   public boolean startedMining;
   public ValueTimeMark stepStartMark;
   public static final long DIG_TIMEOUT = DurationKt.toDuration(8, DurationUnit.SECONDS);
   public static final long BLOCK_TIMEOUT = DurationKt.toDuration(2, DurationUnit.SECONDS);

   public FairySoulDigStep(BlockPos pos, BlockPos pos2, List blocksToDig2, FairySoulWaypoint soulEntry2, int requiredBreakingPower2) {
      super(FairySoulSkipReason.ITEM);
      this.blocksToDig = blocksToDig2;
      this.soulEntry = soulEntry2;
      this.requiredBreakingPower = requiredBreakingPower2;
      Iterable iterable = BlockPos.betweenClosed(pos, pos2);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         BlockPos pos3 = (BlockPos)item;
         list.add(pos3.immutable());
      }

      this.sortedBlocks = (List)list;
      this.blockStartMark = KotlinStdlib.monotonicMarkNow();
   }

   @Override
   public FairySoulStep.StepStatus tickStep() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Iterable sortedBlocks2 = this.sortedBlocks;
      Collection list = new ArrayList();

      for (Object item : sortedBlocks2) {
         BlockPos pos2 = (BlockPos)item;
         if (this.isBlockSolid(pos2)) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      if (list2.isEmpty()) {
         return FairySoulStep.StepStatus.DONE;
      } else {
         if (player.onGround() && this.soulEntry != null) {
            ArmorStand armorStand = FairySoulMacroFeature.INSTANCE.resolveArmorStand(this.soulEntry);
            boolean matched;
            if (armorStand == null) {
               matched = false;
            } else {
               ArmorStand armorStand2 = armorStand;
               matched = player.isWithinEntityInteractionRange(armorStand2, 0.0) && player.hasLineOfSight(armorStand2);
            }

            if (matched) {
               return FairySoulStep.StepStatus.DONE;
            }
         }

         Iterable iterable = list2;
         Collection list3 = new ArrayList();

         for (Object item2 : iterable) {
            BlockPos pos3 = (BlockPos)item2;
            if (Rotation.Companion.applyWithDefaults(
                  Rotation.COMPANION, pos3, 4.5, null, false, false, false, false, false, false, false, null, 2044, null
               )
               != null) {
               list3.add(item2);
            }
         }

         Iterable iterable2 = (List)list3;
         Function1[] callbacks = new Function1[]{((kotlin.jvm.functions.Function1) pos -> FairySoulDigStep.blockYKey((BlockPos) pos)), ((kotlin.jvm.functions.Function1) pos -> FairySoulDigStep.negDistanceToEyeKey(player, (BlockPos) pos))};
         BlockPos pos4 = (BlockPos)CollectionsKt.maxWithOrNull(iterable2, ComparisonsKt.compareBy(callbacks));
         BlockPos pos5 = pos4;
         if (pos4 == null) {
            Iterable iterable3 = list2;
            Iterator it = iterable3.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            }

            Object obj = it.next();
            if (!it.hasNext()) {
               iterable2 = (Iterable)obj;
            } else {
               BlockPos pos6 = (BlockPos)obj;
               double value = pos6.distToCenterSqr(player.position());

               do {
                  Object item3 = it.next();
                  BlockPos pos7 = (BlockPos)item3;
                  double value2 = pos7.distToCenterSqr(player.position());
                  if (Double.compare(value, value2) > 0) {
                     obj = item3;
                     value = value2;
                  }
               } while (it.hasNext());

               iterable2 = (Iterable)obj;
            }

            pos5 = (BlockPos)iterable2;
         }

         BlockPos pos8 = pos5;
         if (!Objects.equals(pos8, this.currentDigBlock)) {
            this.currentDigBlock = pos8;
            this.blockStartMark = KotlinStdlib.monotonicMarkNow();
         }

         if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(this.blockStartMark), DIG_TIMEOUT)
            > 0) {
            return FairySoulStep.StepStatus.RETRY;
         } else if (pos4 == null) {
            this.stopMiningController();
            MovementController.moveAlongYawDefault(
               MovementController.INSTANCE,
               Rotation.COMPANION.resolveRotationSecondary(WorldUtils.centerOf(pos8), player.position()).getYaw(),
               player.getYRot(),
               false,
               false,
               false,
               12,
               null
            );
            return FairySoulStep.StepStatus.RUNNING;
         } else {
            MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
            Integer intVal = this.requiredBreakingPower > 0 ? this.findToolSlotWithBreakingPower() : MiningMacroFeature.INSTANCE.getIndex();
            if (this.requiredBreakingPower > 0 && intVal == null) {
               long val;
               if (this.stepStartMark != null) {
                  val = KotlinStdlib.valueTimeMarkUnbox(this.stepStartMark);
               } else {
                  long val2 = KotlinStdlib.monotonicMarkNow();
                  this.stepStartMark = KotlinStdlib.valueTimeMarkBox(val2);
                  val = val2;
               }

               long val3 = val;
               if (KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(val3), BLOCK_TIMEOUT)
                  < 0) {
                  return FairySoulStep.StepStatus.RUNNING;
               } else {
                  NebulaChatLogger.processTextPrimary(
                     FairySoulMacroFeature.INSTANCE.getMacroName(),
                     "A soul needs a tool with Breaking Power " + this.requiredBreakingPower + " to dig to, and there's none in the hotbar."
                  );
                  return FairySoulStep.StepStatus.SKIP;
               }
            } else {
               this.stepStartMark = null;
               if (intVal != null && player.getInventory().getSelectedSlot() != intVal) {
                  this.retryCount = 0;
                  HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal, false, null, 6, null);
                  return FairySoulStep.StepStatus.RUNNING;
               } else {
                  if (this.requiredBreakingPower > 0 && !this.startedMining) {
                     this.retryCount++;
                     if (this.retryCount > 2) {
                        this.startedMining = true;
                        if (PickaxeAbilityManager.invokeWithDefaults(PickaxeAbilityManager.INSTANCE, 0, 0.0, 0.0, null, 15, null)) {
                           this.stopMiningController();
                           MinecraftAccessor.getInstance().gameMode.useItem(player, InteractionHand.MAIN_HAND);
                           this.blockStartMark = KotlinStdlib.monotonicMarkNow();
                           return FairySoulStep.StepStatus.RUNNING;
                        }
                     }
                  }

                  if (this.requiredBreakingPower > 0 && !this.startedMining) {
                     return FairySoulStep.StepStatus.RUNNING;
                  } else {
                     BlockMiningController.INSTANCE
                        .applyBlockPos(
                           pos8,
                           new BlockMiningController.MiningSettings(4.5)
                        );
                     return FairySoulStep.StepStatus.RUNNING;
                  }
               }
            }
         }
      }
   }

   private Integer findToolSlotWithBreakingPower() {
      Object obj = null;
      Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
      Integer selectedSlot = inventory.getSelectedSlot();
      int idx = selectedSlot.intValue();
      Integer intVal = SkyBlockItemUtils.resolveCount(inventory.getItem(idx)) >= this.requiredBreakingPower ? selectedSlot : null;
      if (intVal == null) {
         Iterable intRange = new IntRange(0, 8);

         label35: {
            for (Object item : intRange) {
               int index = ((Number)item).intValue();
               if (SkyBlockItemUtils.resolveCount(inventory.getItem(index)) >= this.requiredBreakingPower) {
                  obj = item;
                  break label35;
               }
            }

            obj = null;
         }

         intVal = (Integer)obj;
      }

      return intVal;
   }

   private boolean isBlockSolid(BlockPos pos) {
      BlockState blockState = MinecraftAccessor.getLevel().getBlockState(pos);
      return !blockState.isAir() && (this.blocksToDig.isEmpty() || this.blocksToDig.contains(BuiltInRegistries.BLOCK.getKey(blockState.getBlock()).getPath()));
   }

   private void stopMiningController() {
      BlockMiningController.INSTANCE.updateState();
      BlockMiningController.INSTANCE.stopIfRunning();
   }

   @Override
   public void cancelStep() {
      this.stopMiningController();
      MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
   }

   public static final Comparable blockYKey(BlockPos pos) {
      return pos.getY();
   }

   public static final Comparable negDistanceToEyeKey(LocalPlayer player, BlockPos pos) {
      return -pos.distToCenterSqr(player.getEyePosition());
   }

}
