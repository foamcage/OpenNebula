package zip.nebula.client.feature.failsafes.reaction;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.time.Duration;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.foraging.ForagingMacroFeature;
import zip.nebula.client.feature.hunting.AntMacroFeature;
import zip.nebula.client.feature.mining.DwarvenCommissionsMacroFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.GlaciteCommissionsMacroFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftMacroFeature;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.PowderMacroFeature;
import zip.nebula.client.feature.miningqol.RouteObstacleMinerFeature;
import zip.nebula.client.feature.rift.LivingMetalMacroFeature;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature;
import zip.nebula.client.feature.rift.TimiteMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
public final class BlocksNotBreakingFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final BlocksNotBreakingFailsafeFeature INSTANCE = new BlocksNotBreakingFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String FAILSAFE_NAME = "Blocks Not Breaking";
   public static final SettingCategory SETTING_CATEGORY = ConfigManager.getOrCreateCategoryWithDefaults(
      FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
   public static final SliderSetting durationSecondsSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      5,
      "Duration of Blocks Not Breaking",
      "How long blocks can stop breaking before triggering the failsafe.",
      3,
      10,
      0,
      DurationUnit.SECONDS,
      null,
      null,
      384,
      null
   );
   public static final Set IGNORED_BLOCKS;
   public static boolean isBreakingActive;
   public static Instant breakStartTime;
   public static BlockPos activeBreakPos;
   public static Instant lastConfirmedBreakTime;
   public static Instant lastWorldChangeTime = Instant.Companion.getDISTANT_PAST();
   public static final Cache RECENT_MINED_CACHE;
   public static Instant lastPauseTime = Instant.Companion.getDISTANT_PAST();
   public static final ArrayDeque TRACKED_BREAKS = new ArrayDeque();
   public static int consecutiveFailures;

   private Number getDurationSeconds() {
      return (Number)durationSecondsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   // $VF: Extended synchronized range to monitorexit
   private void pruneExpiredBreaks(int idx) {
      synchronized (this) {

         while (!TRACKED_BREAKS.isEmpty() && ((BlocksNotBreakingFailsafeFeature.TrackedBlockBreak)TRACKED_BREAKS.first()).getStartTick() <= idx) {
            if (((BlocksNotBreakingFailsafeFeature.TrackedBlockBreak)TRACKED_BREAKS.removeFirst()).isConfirmedBroken()) {
               lastPauseTime = System.INSTANCE.now();
               consecutiveFailures = 0;
            } else {
               int index = consecutiveFailures++;
            }
         }

      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.resetDetector();
   }

   private boolean isAirOrLiquid(BlockState blockState) {
      return blockState.isAir() || blockState.getBlock() instanceof LiquidBlock;
   }

   @Override
   public String getFailsafeName() {
      return FAILSAFE_NAME;
   }


   // $VF: Extended synchronized range to monitorexit
   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if ((!(activeMacro != null) || (activeMacro.isPaused()))
         || !IGNORED_BLOCKS.contains(activeMacro)
         || FireVeilController.INSTANCE.isRunning()
         || ServerTickTracker.INSTANCE.isLaggingOverMs(300L)
         || ServerPingTracker.INSTANCE.getDistancePrimary() > 500.0) {
         synchronized (this) {
            isBreakingActive = false;
            lastPauseTime = System.INSTANCE.now();
            consecutiveFailures = 0;
         }
      } else if (!isBreakingActive) {
         synchronized (this){} // $VF: monitorenter 

         try {
            RECENT_MINED_CACHE.cleanUp();
            Instant instant = System.INSTANCE.now();
            if (activeBreakPos != null
               && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, lastConfirmedBreakTime), DurationKt.toDuration(1, DurationUnit.SECONDS))
                  > 0) {
               RECENT_MINED_CACHE.put(activeBreakPos, Unit.INSTANCE);
               activeBreakPos = null;
               lastConfirmedBreakTime = null;
            }

            if (breakStartTime != null
               && activeBreakPos == null
               && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, lastWorldChangeTime), DurationKt.toDuration(2, DurationUnit.SECONDS))
                  > 0) {
               breakStartTime = null;
            }

            if (activeBreakPos == null) {
               return;
            }

            BlockPos pos = activeBreakPos;
            BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos);
            float amount = INSTANCE.isAirOrLiquid(blockStateOrCached)
               ? 0.0F
               : blockStateOrCached.getDestroyProgress(MinecraftAccessor.getPlayer(), MinecraftAccessor.getLevel(), pos);
            if (amount >= 8.3333335E-4F && amount < 1.0F) {
               lastPauseTime = instant;
               return;
            }

            if (breakStartTime == null
               || KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, breakStartTime), DurationKt.toDuration(500, DurationUnit.MILLISECONDS))
                  < 0) {
               return;
            }

            Instant instant2 = (Instant)ComparisonsKt.maxOf(lastPauseTime, breakStartTime);
            int idx = INSTANCE.getDurationSeconds().intValue() * 4;
            if (consecutiveFailures >= idx
               || KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, instant2), DurationKt.toDuration(INSTANCE.getDurationSeconds().intValue(), DurationUnit.SECONDS))
                  >= 0) {
               isBreakingActive = true;
               BlocksNotBreakingFailsafeFeature blocksNotBreakingFailsafeFeature = INSTANCE;
               Pair[] pairs = new Pair[11];
               pairs[0] = TuplesKt.to(
                  "lastReceivedProgressDelta", NebulaRuntime.resolveTimestamp(KotlinStdlib.instantMinus(instant, lastPauseTime))
               );
               Pair[] pairs2 = pairs;
               byte sizeDp = 1;
               String str = "startedMiningSessionDelta";
               Long val;
               if (breakStartTime != null) {
                  Instant instant3 = breakStartTime;
                  String text = "startedMiningSessionDelta";
                  byte sizeDp2 = 1;
                  BlocksNotBreakingFailsafeFeature blocksNotBreakingFailsafeFeature2 = blocksNotBreakingFailsafeFeature;
                  Long val2 = NebulaRuntime.resolveTimestamp(KotlinStdlib.instantMinus(instant, instant3));
                  blocksNotBreakingFailsafeFeature = blocksNotBreakingFailsafeFeature2;
                  pairs2 = pairs;
                  sizeDp = sizeDp2;
                  str = text;
                  val = val2;
               } else {
                  val = null;
               }

               pairs2[sizeDp] = TuplesKt.to(str, val);
               pairs[2] = TuplesKt.to("progressBaselineDelta", NebulaRuntime.resolveTimestamp(KotlinStdlib.instantMinus(instant, instant2)));
               pairs[3] = TuplesKt.to("currentlyMining", activeBreakPos);
               pairs2 = pairs;
               sizeDp = 4;
               str = "lastSwingDelta";
               if (lastConfirmedBreakTime != null) {
                  Instant instant4 = lastConfirmedBreakTime;
                  String text2 = "lastSwingDelta";
                  byte sizeDp3 = 4;
                  BlocksNotBreakingFailsafeFeature blocksNotBreakingFailsafeFeature3 = blocksNotBreakingFailsafeFeature;
                  Long val3 = NebulaRuntime.resolveTimestamp(KotlinStdlib.instantMinus(instant, instant4));
                  blocksNotBreakingFailsafeFeature = blocksNotBreakingFailsafeFeature3;
                  pairs2 = pairs;
                  sizeDp = sizeDp3;
                  str = text2;
                  val = val3;
               } else {
                  val = null;
               }

               pairs2[sizeDp] = TuplesKt.to(str, val);
               Instant instant5 = lastWorldChangeTime;
               String text3 = "lastMiningActivityDelta";
               byte sizeDp4 = 5;
               BlocksNotBreakingFailsafeFeature blocksNotBreakingFailsafeFeature4 = blocksNotBreakingFailsafeFeature;
               Boolean boolVal = instant5.compareTo(Instant.Companion.getDISTANT_PAST()) > 0;
               blocksNotBreakingFailsafeFeature = blocksNotBreakingFailsafeFeature4;
               pairs2 = pairs;
               sizeDp = sizeDp4;
               str = text3;
               Instant instant6 = boolVal ? instant5 : null;
               if (instant6 != null) {
                  Instant instant7 = instant6;
                  Long val4 = NebulaRuntime.resolveTimestamp(KotlinStdlib.instantMinus(instant, instant7));
                  blocksNotBreakingFailsafeFeature = blocksNotBreakingFailsafeFeature4;
                  pairs2 = pairs;
                  sizeDp = sizeDp4;
                  str = text3;
                  val = val4;
               } else {
                  val = null;
               }

               pairs2[sizeDp] = TuplesKt.to(str, val);
               pairs[6] = TuplesKt.to("vanillaDestroyProgress", amount);
               pairs[7] = TuplesKt.to("minedBlocks", RECENT_MINED_CACHE.estimatedSize());
               pairs[8] = TuplesKt.to("putBackInARow", consecutiveFailures);
               pairs[9] = TuplesKt.to("putBackLimit", idx);
               pairs[10] = TuplesKt.to("unansweredOwnBreaks", TRACKED_BREAKS.size());
               blocksNotBreakingFailsafeFeature.triggerFailsafe(MapsKt.mapOf(pairs));
               return;
            }
         } finally {
            // $VF: monitorexit
         }
      }
   }



   @Override
   public void triggerFailsafe(Object obj) {
      FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 50, obj);
   }



   // $VF: Extended synchronized range to monitorexit
   @Override
   public void resetDetector() {
      synchronized (this) {
         isBreakingActive = false;
         breakStartTime = null;
         activeBreakPos = null;
         lastConfirmedBreakTime = null;
         lastWorldChangeTime = Instant.Companion.getDISTANT_PAST();
         RECENT_MINED_CACHE.invalidateAll();
         lastPauseTime = System.INSTANCE.now();
         TRACKED_BREAKS.clear();
         consecutiveFailures = 0;
      }
   }

   @Override
   public boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void onBlockStateChanged(BlockPos pos, BlockState blockState) {
      synchronized (this){} // $VF: monitorenter 

      try {
         List list = TRACKED_BREAKS;
         ListIterator listIterator = list.listIterator(list.size());

         Object obj;
         while (true) {
            if (listIterator.hasPrevious()) {
               Object item = listIterator.previous();
               BlocksNotBreakingFailsafeFeature.TrackedBlockBreak trackedBlockBreak = (BlocksNotBreakingFailsafeFeature.TrackedBlockBreak)item;
               if (!Objects.equals(trackedBlockBreak.getBlockPos(), pos)) {
                  continue;
               }

               obj = item;
               break;
            }

            obj = null;
            break;
         }

         BlocksNotBreakingFailsafeFeature.TrackedBlockBreak trackedBlockBreak2 = (BlocksNotBreakingFailsafeFeature.TrackedBlockBreak)obj;
         if (trackedBlockBreak2 == null) {
            if (!Objects.equals(blockState, WorldUtils.getBlockStateOrCached(pos))) {
               INSTANCE.recordBreakAttempt(pos);
            }

            return;
         }

         trackedBlockBreak2.setConfirmedBroken(INSTANCE.isAirOrLiquid(blockState));
      } finally {
         // $VF: monitorexit
      }
   }


   public static final void notifyBlockStateChanged(BlockPos pos, BlockState blockState) {
      INSTANCE.onBlockStateChanged(pos.immutable(), blockState);
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void recordBreakAttempt(BlockPos pos) {
      synchronized (this){} // $VF: monitorenter 

      try {
         if (Objects.equals(activeBreakPos, pos) || RECENT_MINED_CACHE.getIfPresent(pos) != null) {
            lastPauseTime = System.INSTANCE.now();
            consecutiveFailures = 0;
         }

      } finally {
         // $VF: monitorexit
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return SETTING_CATEGORY;
   }












   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(BlocksNotBreakingFailsafeFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(BlocksNotBreakingFailsafeFeature.class, "durationSeconds", "getDurationSeconds()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      MacroBase[] macroBases = new MacroBase[]{
         MiningMacroFeature.INSTANCE,
         MineshaftMacroFeature.INSTANCE,
         PowderMacroFeature.INSTANCE,
         DwarvenCommissionsMacroFeature.INSTANCE,
         GlaciteCommissionsMacroFeature.INSTANCE,
         RouteObstacleMinerFeature.INSTANCE,
         AutoNucleusFeature.INSTANCE,
         AntMacroFeature.INSTANCE,
         ForagingMacroFeature.INSTANCE,
         LivingMetalMacroFeature.INSTANCE,
         TimiteMacroFeature.INSTANCE,
         LivingMetalSnakeMacroFeature.INSTANCE,
         FarmingMacroFeature.INSTANCE
      };
      IGNORED_BLOCKS = SetsKt.setOf(macroBases);
      Caffeine caffeine = Caffeine.newBuilder();
      long longVal = DurationKt.toDuration(10, DurationUnit.SECONDS);
      int idx = KotlinReflectBridge.Duration_getNanosecondsComponent_impl(longVal);
      long longVal2 = KotlinStdlib.durationInWholeSeconds(longVal);
      RECENT_MINED_CACHE = caffeine.expireAfterWrite(Duration.ofSeconds(longVal2, (long)idx)).maximumSize(5L).build();
   }

   private void handlePlayerDigAction(ServerboundPlayerActionPacket serverboundPlayerActionPacket) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (((level != null) && (level.isLoaded(serverboundPlayerActionPacket.getPos()))) && this.isAirOrLiquid(WorldUtils.getLoadedBlockState(serverboundPlayerActionPacket.getPos()))) {
         TRACKED_BREAKS.addLast(new BlocksNotBreakingFailsafeFeature.TrackedBlockBreak(serverboundPlayerActionPacket.getPos(), serverboundPlayerActionPacket.getSequence()));
         if (TRACKED_BREAKS.size() > 128) {
            TRACKED_BREAKS.removeFirst();
         }
      }
   }

   // $VF: Extended synchronized range to monitorexit
   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe(
      priority = Integer.MAX_VALUE
   )
   private void onSend(PacketEvent.Send send) {
      if (!isBreakingActive) {
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if ((activeMacro != null) && (!activeMacro.isPaused())) {
            Packet packet = send.getPacket();
            _swBlock: {
               if (packet instanceof ServerboundPlayerActionPacket) {
      switch (((ServerboundPlayerActionPacket)packet).getAction()) {
                     case START_DESTROY_BLOCK:
                        synchronized (this) {
                           Instant instant = System.INSTANCE.now();
                           if (activeBreakPos != null) {
                              RECENT_MINED_CACHE.put(activeBreakPos, Unit.INSTANCE);
                           }

                           activeBreakPos = ((ServerboundPlayerActionPacket)packet).getPos();
                           lastConfirmedBreakTime = instant;
                           if (breakStartTime == null) {
                              breakStartTime = instant;
                           }

                           lastWorldChangeTime = instant;
                           INSTANCE.handlePlayerDigAction((ServerboundPlayerActionPacket)packet);
                           return;
                        }
                     case STOP_DESTROY_BLOCK:
                     case ABORT_DESTROY_BLOCK:
                        synchronized (this){} // $VF: monitorenter 

                        try {
                           if (((ServerboundPlayerActionPacket)packet).getAction() == Action.STOP_DESTROY_BLOCK) {
                              INSTANCE.handlePlayerDigAction((ServerboundPlayerActionPacket)packet);
                           }

                           if (activeBreakPos != null) {
                              RECENT_MINED_CACHE.put(activeBreakPos, Unit.INSTANCE);
                              activeBreakPos = null;
                              lastConfirmedBreakTime = null;
                              lastWorldChangeTime = System.INSTANCE.now();
                              return;
                           }
                        } finally {
                           // $VF: monitorexit
                        }

                        return;
                     default:
                        return;
                  }
            } else if (packet instanceof ServerboundAttackPacket) {
      synchronized (this){}
      try {
                     if (activeBreakPos != null) {
                        RECENT_MINED_CACHE.put(activeBreakPos, Unit.INSTANCE);
                        activeBreakPos = null;
                        lastConfirmedBreakTime = null;
                        lastWorldChangeTime = System.INSTANCE.now();
                        break _swBlock;
                     }
                  } finally {
                     // $VF: monitorexit
                  }
      return;
            } else if (packet instanceof ServerboundSwingPacket) {
      synchronized (this) {
                     if (activeBreakPos != null) {
                        lastConfirmedBreakTime = System.INSTANCE.now();
                        lastWorldChangeTime = System.INSTANCE.now();
                     }

                  }
            }
            }

            return;
         }
      }
   }


   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

      try {
         if (!isBreakingActive) {
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if ((activeMacro != null) && (!activeMacro.isPaused())) {
               Packet packet = receive.getPacket();
               switch ((Object) (packet)) {
                  case ClientboundBlockDestructionPacket _ -> {
      int progress = ((ClientboundBlockDestructionPacket)packet).getProgress();
      if ((1 <= progress) && (progress < 10)) {
                        INSTANCE.recordBreakAttempt(((ClientboundBlockDestructionPacket)packet).getPos());
                     }
                  }
                  case ClientboundBlockUpdatePacket _ -> {
      INSTANCE.onBlockStateChanged(((ClientboundBlockUpdatePacket)packet).getPos(), ((ClientboundBlockUpdatePacket)packet).getBlockState());
                  }
                  case ClientboundSectionBlocksUpdatePacket _ -> {
      ((ClientboundSectionBlocksUpdatePacket)packet).runUpdates(((java.util.function.BiConsumer) (pos, blockState) -> BlocksNotBreakingFailsafeFeature.notifyBlockStateChanged((BlockPos) pos, (BlockState) blockState)));
                  }
                  case ClientboundBlockChangedAckPacket _ -> {
      INSTANCE.pruneExpiredBreaks(((ClientboundBlockChangedAckPacket)packet).sequence());
                  }
                  case null, default -> {}
               }

               return;
            }
         }
      } finally {
         // $VF: monitorexit
      }
   }

   public static final class TrackedBlockBreak {
      public final BlockPos blockPos;
      public final int startTick;
      public boolean confirmedBroken;

      public TrackedBlockBreak(BlockPos blockPos2, int startTick2, boolean confirmedBroken2) {
         this.blockPos = blockPos2;
         this.startTick = startTick2;
         this.confirmedBroken = confirmedBroken2;
      }

      public TrackedBlockBreak(BlockPos pos, int idx, boolean flag, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 4) != 0) {
            flag = false;
         }

         this(pos, idx, flag);
      }

      public final BlockPos getBlockPos() {
         return this.blockPos;
      }

      public final int getStartTick() {
         return this.startTick;
      }

      public final boolean isConfirmedBroken() {
         return this.confirmedBroken;
      }

      public final void setConfirmedBroken(boolean confirmedBroken2) {
         this.confirmedBroken = confirmedBroken2;
      }
   
      public TrackedBlockBreak(BlockPos pos, int idx) {
         this(pos, idx, false, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   
}
