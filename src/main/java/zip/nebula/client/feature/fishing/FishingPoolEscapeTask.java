package zip.nebula.client.feature.fishing;

import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.failsafes.detector.LavaReplacedFailsafe;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.fishing.mechanics.FishingSpotFinder;
import zip.nebula.client.feature.fishing.tasks.AutoRainTask;
import zip.nebula.client.feature.fishing.tasks.FishingFlarePlacerTask;
import zip.nebula.client.feature.fishing.tasks.FishingTrashDropTask;
public final class FishingPoolEscapeTask extends SubTaskBase {
   public static final FishingPoolEscapeTask INSTANCE = new FishingPoolEscapeTask();
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(8, DurationUnit.SECONDS);
   public static LivingEntity livingEntity;
   public static int selectedIndex = -1;
   public static int activeSelectedIndex = -1;
   public static FishingPoolEscapeTask.EscapeState escapeState = FishingPoolEscapeTask.EscapeState.WARPING;
   public static Instant lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   public static Instant activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();

   private boolean canPoolEscape(int idx) {
      if ((0 <= idx) && (idx < 9)) {
         boolean flag;
         label76: {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               Inventory inventory = player.getInventory();
               if (inventory != null) {
                  ItemStack itemStack = inventory.getItem(idx);
                  if (itemStack != null) {
                     label70: {
                        ItemStack stack = itemStack;
                        CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
                        if ((compoundTag != null) && (compoundTag.getIntOr("ethermerge", 0) == 1)) {
                           Integer intVal = SkyBlockItemUtils.applyWithDefaults(stack, false, 1, null);
                           if (intVal != null) {
                              int index = intVal.intValue();
                              flag = ActionBarStatsParser.INSTANCE.getCountPrimary() >= index;
                           } else {
                              flag = false;
                           }

                           if (flag) {
                              flag = true;
                              break label70;
                           }
                        }

                        flag = false;
                     }

                     break label76;
                  }
               }
            }

            flag = false;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         EtherwarpExecutorTask.INSTANCE.stopIfRunning();
         int idx = activeSelectedIndex;
         if ((0 <= idx) && (idx < 9)) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, activeSelectedIndex, false, null, 6, null);
         }

         RotationController.INSTANCE.stopIfRunning();
      }

      activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
      this.updatePoolEscapeFast();
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.executePoolEscapeNative((LivingEntity)obj, (Unit)obj2);
   }

   private static final void updatePoolEscape() {
      INSTANCE.updatePoolEscapeSafe();
   }

   public static final boolean canLocalPlayer(LocalPlayer player, BlockPos pos) {
      return WorldUtils.getBlockStateOrCached(pos).isRedstoneConductor(MinecraftAccessor.getLevel(), pos)
         && WorldUtils.getBlockStateOrCached(pos.above()).getCollisionShape(MinecraftAccessor.getLevel(), pos.above()).isEmpty()
         && WorldUtils.getBlockStateOrCached(pos.above()).getFluidState().isEmpty()
         && WorldUtils.getBlockStateOrCached(pos.above(2)).getCollisionShape(MinecraftAccessor.getLevel(), pos.above(2)).isEmpty()
         && WorldUtils.getBlockStateOrCached(pos.above(2)).getFluidState().isEmpty()
         && WorldUtils.centerOf(pos.above()).distanceTo(player.position()) <= 8.0;
   }

   private void updatePoolEscapeNow() {
      if (MinecraftAccessor.getPlayer() == null
         || !HotbarSwapManager.INSTANCE.isState() && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == activeSelectedIndex
         || KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt), DurationKt.toDuration(2, DurationUnit.SECONDS))
            > 0) {
         this.updatePoolEscapeFast();
      }
   }

   @Subscribe(
      priority = 1
   )
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         if (escapeState == FishingPoolEscapeTask.EscapeState.FINISHING) {
            this.updatePoolEscapeNow();
         } else if (!EtherwarpExecutorTask.INSTANCE.isRunning()
            || !this.hasPoolEscape()
            || KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt), TIMEOUT_DURATION)
               > 0
            || !EtherwarpExecutorTask.INSTANCE.isPendingActive() && !this.canPoolEscape(selectedIndex)) {
            this.updatePoolEscapeSafe();
         }
      } else if (System.INSTANCE.now().compareTo(activeLastTriggeredAt) >= 0) {
         LivingEntity livingEntity2 = SeaCreatureCombatManager.INSTANCE.getLivingEntity();
         if (livingEntity2 != null) {
            LivingEntity livingEntity3 = livingEntity2;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               LocalPlayer player2 = player;
               if (this.canLivingEntity(livingEntity3) && !EtherwarpExecutorTask.INSTANCE.isRunning() && !HotbarSwapManager.INSTANCE.isState()) {
                  FireVeilController.CombatSettings entry = FireVeilController.INSTANCE.getEntry();
                  if (!FishingMacroFeature.INSTANCE.isLivingEntity(livingEntity3, entry != null ? entry.getWeapon() : null)) {
                     Iterable iterable = BlockPos.betweenClosed(player2.blockPosition().offset(-2, 0, -2), player2.blockPosition().offset(2, 0, 2));
                     int idx;
                     if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                        idx = 0;
                     } else {
                        int index = 0;

                        for (Object item : iterable) {
                           BlockPos pos = (BlockPos)item;
                           if (MinecraftAccessor.getLevel().getFluidState(pos).is(FluidTags.LAVA)) {
                              if (++index < 0) {
                                 CollectionsKt.throwCountOverflow();
                              }
                           }
                        }

                        idx = index;
                     }

                     if (idx > 9) {
                        this.handleLivingEntity(livingEntity3, Unit.INSTANCE);
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   private BlockPos resolveBlockPos() {
      Object player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = ((LocalPlayer) player);
         Sequence sequence = SequencesKt.filter(
            SequencesKt.map(
               CollectionsKt.asSequence(
                  BlockPos.betweenClosed(player2.blockPosition().offset(-8, -3, -8), player2.blockPosition().offset(8, 3, 8))
               ),
               ((kotlin.jvm.functions.Function1) pos -> FishingPoolEscapeTask.resolveBlockPos((BlockPos) pos))
            ),
            ((kotlin.jvm.functions.Function1) pos -> FishingPoolEscapeTask.canLocalPlayer(player2, (BlockPos) pos))
         );
         sequence = SequencesKt.sortedWith(sequence, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         BlockPos cmpPos = (BlockPos)_cmpA1;
         Comparable cmpComparable = WorldUtils.centerOf(cmpPos.above()).distanceTo((player2).position());
         cmpPos = (BlockPos)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.centerOf(cmpPos.above()).distanceTo((player2).position()));
      }));
         Iterator it = sequence.iterator();

         player = null;
         while (it.hasNext()) {
               Object obj = it.next();
               BlockPos pos2 = (BlockPos)obj;
               if (Rotation.Companion.applyWithDefaults(
                     Rotation.COMPANION,
                     pos2,
                     player2.position().add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player2, null, 1, null), 0.0),
                     false,
                     0.0,
                     0.0F,
                     28,
                     null
                  )
                  == null) {
                  continue;
               }

               player = obj;
               break;
            }

         return (BlockPos)(player);
      }
   }

   public static final BlockPos resolveBlockPos(BlockPos pos) {
      return pos.immutable();
   }

   public void executePoolEscapeNative(LivingEntity livingEntity2, Unit unit) {
      if (this.isRunning() || System.INSTANCE.now().compareTo(activeLastTriggeredAt) < 0) {
         return;
      }
      activeLastTriggeredAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(5, DurationUnit.SECONDS));
      Integer slot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END" });
      if (slot == null || !this.canPoolEscape(slot.intValue())) {
         FishingMacroFeature.INSTANCE.setText("Cannot escape the lava pool: no AOTV with Etherwarp Conduit and enough mana");
         return;
      }
      selectedIndex = slot.intValue();
      BlockPos targetPos = this.resolveBlockPos();
      if (targetPos == null) {
         return;
      }
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return;
      }
      activeSelectedIndex = player.getInventory().getSelectedSlot();
      FireVeilController.INSTANCE.stopTask();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopIfRunning();
      InputController.INSTANCE.releaseAllInputs();
      MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
      livingEntity = livingEntity2;
      escapeState = FishingPoolEscapeTask.EscapeState.WARPING;
      lastTriggeredAt = System.INSTANCE.now();
      this.setRunning(true);
      FishingMacroFeature.INSTANCE.setText("Teleporting out of the lava pool to " + targetPos);
      RotationSettings rotSettings = new RotationSettings(0.4, false, false, null, null, null, null, 126, null);
      EtherwarpExecutorTask.EtherwarpSettings ewSettings = new EtherwarpExecutorTask.EtherwarpSettings(
         rotSettings,
         false,
         false,
         false,
         false,
         null,
         false,
         FishingPoolEscapeTask::updatePoolEscapeDirect,
         FishingPoolEscapeTask::updatePoolEscape,
         null,
         null,
         null,
         null,
         null,
         null,
         32366,
         null
      );
      EtherwarpExecutorTask.INSTANCE.handleBlockPos(targetPos, ewSettings);
   }

   private boolean hasPoolEscape() {
      boolean flag;
      if (livingEntity != null) {
         LivingEntity livingEntity2 = livingEntity;
         flag = INSTANCE.canLivingEntity(livingEntity2) && Objects.equals(SeaCreatureCombatManager.INSTANCE.getLivingEntity(), livingEntity2);
      } else {
         flag = false;
      }

      return flag;
   }

   private void updatePoolEscapeSafe() {
      activeLastTriggeredAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(5, DurationUnit.SECONDS));
      EtherwarpExecutorTask.INSTANCE.stopIfRunning();
      int idx = activeSelectedIndex;
      if ((0 <= idx) && (idx < 9)) {
         HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, activeSelectedIndex, false, null, 6, null);
      }

      RotationController.INSTANCE.stopIfRunning();
      escapeState = FishingPoolEscapeTask.EscapeState.FINISHING;
      lastTriggeredAt = System.INSTANCE.now();
      this.updatePoolEscapeNow();
   }

@Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning() && escapeState == FishingPoolEscapeTask.EscapeState.WARPING && EtherwarpExecutorTask.INSTANCE.isPendingActive()) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
         if (str.contains("There are blocks in the way!")
            || str.contains("NOT ENOUGH MANA")) {
            FishingMacroFeature.INSTANCE.setText("Pool escape rejected: " + str + ", resuming combat");
            this.updatePoolEscapeSafe();
         }
      }
   }

   public void handleLivingEntity(LivingEntity livingEntity2, Unit unit) {
      if (!this.isRunning()) {
         this.executePoolEscapeNative(livingEntity2, unit);
      }
   }

   private static final void updatePoolEscapeDirect() {
      INSTANCE.updatePoolEscapeSafe();
   }

   private void updatePoolEscapeFast() {
      livingEntity = null;
      selectedIndex = -1;
      activeSelectedIndex = -1;
      escapeState = FishingPoolEscapeTask.EscapeState.WARPING;
      lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
      this.setRunning(false);
      super.stopTask();
   }

   private boolean canLivingEntity(LivingEntity livingEntity2) {
      if (MacroLifecycleManager.INSTANCE.hasState()
         && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
         && !FishingMacroFeature.INSTANCE.isPaused()
         && FishingMacroFeature.INSTANCE.getTeleportOutOfPool()
         && !FishingMacroFeature.INSTANCE.shouldFishingMacroSafe()
         && !FishingSpotFinder.INSTANCE.isSpotFinder()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && MinecraftAccessor.getLevel() != null) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (((player != null) && (player.isInLava()))
            && (livingEntity2.onGround() || livingEntity2.isInWater())
            && SeaCreatureCombatManager.INSTANCE.canLivingEntitySafe(livingEntity2)
            && FishingMacroFeature.INSTANCE.getMacroState() == FishingMacroFeature.MacroState.ATTACKING
            && !AutoRainTask.INSTANCE.isRunning()
            && !AutoBaitTask.INSTANCE.isRunning()
            && !AutoLotusEaterTask.INSTANCE.isRunning()
            && !FishingFlarePlacerTask.INSTANCE.isRunning()
            && !FishingTrashDropTask.INSTANCE.isRunning()
            && !LavaReplacedFailsafe.INSTANCE.isActive()
            && !RouteExecutor.INSTANCE.isRunning()) {
            return true;
         }
      }

      return false;
   }

   public static enum EscapeState {
      WARPING,
      FINISHING;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

}
