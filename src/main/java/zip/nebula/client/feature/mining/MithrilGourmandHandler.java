package zip.nebula.client.feature.mining;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket.Handler;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.BossBarUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSellSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSeller;
import zip.nebula.client.feature.misc.general.AutoSellSource;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockTargetFilter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.block.MiningBlockScorer;
import zip.nebula.client.feature.mining.commissions.DwarvenMineLocations;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.MiningTargetProfiles;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.vein.solver.VeinBlockCandidateStrategy;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
public final class MithrilGourmandHandler extends SubTaskBase {
   public static final MithrilGourmandHandler INSTANCE = new MithrilGourmandHandler();
   public static final long TIMESTAMP = DurationKt.toDuration(10, DurationUnit.MINUTES);
   public static final long TIMESTAMP_PRIMARY = DurationKt.toDuration(30, DurationUnit.SECONDS);
   public static final Set itemSet;
   public static final Regex MATCH_PATTERN = new Regex("EVENT MITHRIL GOURMAND ACTIVE IN (.+?) for (\\d{1,2}):([0-5]\\d)", RegexOption.IGNORE_CASE);
   public static final Regex MATCH_PATTERN_PRIMARY = new Regex("Don Expresso wants some Tasty Mithril from (?:the )?(.+?)\\.");
   public static final Regex MATCH_PATTERN_SECONDARY = new Regex("MITHRIL GOURMAND (?:ENDED|FAILED|COMPLETED)", RegexOption.IGNORE_CASE);
   public static final List items;
   public static String label;
   public static boolean enabled;
   public static final CooldownTimer context = new CooldownTimer(TIMESTAMP);
   public static List itemsPrimary;
   public static boolean enabledPrimary;
   public static String labelPrimary;
   public static Vec3 VEC;
   public static ItemStack itemStack;
   public static MithrilGourmandHandler.Settings settings;
   public static MithrilGourmandHandler.TravelOption travelOption;
   public static MiningTargetController contextPrimary;
   public static final VeinClaimCache contextSecondary = new VeinClaimCache(((kotlin.jvm.functions.Function1) blockState -> MithrilGourmandHandler.matchesBlockState((BlockState) blockState)));
   public static int tickCounter;
   public static boolean ENABLED;
   public static boolean ENABLED_PRIMARY;
   public static boolean enabledSecondary;
   public static RotationHandle contextFallback;
   public static final CooldownTimer contextExtra = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
   public static final CooldownTimer contextAux = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
   public static final com.github.benmanes.caffeine.cache.Cache cache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
   public static final com.github.benmanes.caffeine.cache.Cache cachePrimary = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();

   public final boolean canHandleMithrilGourmandEntry(MithrilGourmandHandler.MithrilGourmandEntry mithrilGourmandEntry) {
      if (this.isRunning() || !this.isReadySecondary() || !MinecraftAccessor.getPlayer().onGround()) {
         return false;
      } else if (VEC != null || itemStack != null) {
         return true;
      } else {
         return (mithrilGourmandEntry.isReady() && label != null) && (KotlinStdlib.durationCompare(context.getRemainingDuration(), KotlinStdlib.durationPlus(mithrilGourmandEntry.getTimestamp(), TIMESTAMP_PRIMARY))
                  > 0
               || this.canHandleMithrilGourmandEntryPrimary(mithrilGourmandEntry) && this.resolveMithrilGourmand() > 0);
      }
   }

   private void handleAutoGourmand(String str) {
      NebulaChatLogger.processTextSecondary("Auto Gourmand", str);
      this.stopTask();
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         MacroBase macroBase = activeMacro;
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.ERROR);
      }
   }

   private void updateState() {
      BlockMiningController.INSTANCE.updateState();
      BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
      BlockMiningController.INSTANCE.stopTask();
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         travelOption = null;
         settings = null;
         contextPrimary = null;
         tickCounter = 0;
         ENABLED = false;
         enabledSecondary = false;
         this.updateStateSecondary();
         cache.invalidateAll();
         cachePrimary.invalidateAll();
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.executeNativeUnit((Unit)obj, (MithrilGourmandHandler.Settings)obj2);
   }

   private void updateStatePrimary() {
      int pickaxeSlot = settings.getPickaxeSlot();
      if (itemStack == null) {
         ItemStack itemStack2 = MinecraftAccessor.getPlayer().getInventory().getItem(pickaxeSlot);
         ItemStack stack = !itemStack2.isEmpty() ? itemStack2 : null;
         itemStack = stack != null ? stack.copy() : null;
      }

      String[] strs = new String[]{"MITHRIL_GOURMAND"};
      InventoryTaskManager.invokeWithDefaults(InventoryTaskManager.INSTANCE, new InventoryTaskManager.Contract.ById(strs), pickaxeSlot, 0, false, ((kotlin.jvm.functions.Function1) boolVal -> MithrilGourmandHandler.onEnabledPrimary(((java.lang.Boolean) boolVal).booleanValue())), 12, null);
   }

   @Override
   public List getActiveListeners() {
      return items;
   }

   public static final boolean matchesItemStack(ItemStack stack, ItemStack stack2) {
      return ItemStack.isSameItemSameComponents(stack2, stack);
   }

   private void updateStateSecondary() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      this.updateState();
      if (contextFallback != null) {
         contextFallback.processTarget();
      }

      contextFallback = null;
      HotbarSlotStack.INSTANCE.applyText("autogourmand");
   }

   public static final Unit onBlockPos(BlockPos pos) {
      cache.put(pos, Unit.INSTANCE);
      return Unit.INSTANCE;
   }

   public static final Unit onTask(Runnable task, BazaarFailureReason bazaarFailureReason) {
      task.run();
      return Unit.INSTANCE;
   }

   public void executeNativeUnit(Unit unit, MithrilGourmandHandler.Settings settings2) {
      this.stopIfRunning();
      settings = settings2;
      this.setRunning(true);
      if (settings2.isReturnBack()) {
         if (VEC == null && MinecraftAccessor.getPlayer() != null) {
            VEC = MinecraftAccessor.getPlayer().position();
         }
      } else {
         VEC = null;
      }

      VeinTargetSelector veinSelector = new VeinTargetSelector(
         MithrilGourmandHandler::isReadyFallback,
         MithrilGourmandHandler::getCount
      );
      BlockTargetFilter selector = MiningTargetProfiles.createMithrilFastestProfileDefault(
         MiningTargetProfiles.INSTANCE,
         settings2.getMining().getReach(),
         null,
         (pos, blockState) -> MithrilGourmandHandler.matchesMithrilGourmandHandler(this, (BlockPos)pos, (BlockState)blockState),
         false,
         new VeinBlockCandidateStrategy(veinSelector),
         null,
         40,
         null
      );
      contextPrimary = new MiningTargetController(selector, veinSelector);
      if (label != null) {
         NebulaChatLogger.processText("Auto Gourmand", "Mithril Gourmand active in " + label);
      }
      this.runNativeAction();
   }

   private boolean canHandleMithrilGourmandEntryPrimary(MithrilGourmandHandler.MithrilGourmandEntry mithrilGourmandEntry) {
      return label != null && KotlinStdlib.durationCompare(context.getRemainingDuration(), mithrilGourmandEntry.getTimestamp()) <= 0;
   }

   private void updateStateFallback() {
      boolean flag = false;
      boolean matched = false;
      if (!InventoryTaskManager.INSTANCE.isRunning()) {
         if (!enabledSecondary) {
            enabledSecondary = true;
            contextExtra.reset();
            NebulaChatLogger.valueWithDefaults("/tptodonexpresso", false, 2, null);
         } else if (this.resolveMithrilGourmand() == 0) {
            NebulaChatLogger.processTextAlternate("Auto Gourmand", "Turned in Tasty Mithril!");
            this.updateStateCurrent();
         } else if (label == null) {
            this.updateStateCurrent();
         } else if (CooldownTimer.hasElapsedWithDefaults(contextExtra, false, 1, null)) {
            this.handleAutoGourmandSecondary("Failed to turn in Tasty Mithril to Don Expresso");
         } else {
            Iterable iterable = MinecraftAccessor.getLevel().players();
            Iterator it = iterable.iterator();

            Object armorStand;
            while (true) {
               if (!it.hasNext()) {
                  armorStand = null;
                  break;
               }

               Object obj;
               label122: {
                  obj = it.next();
                  AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)obj;
                  if (!MobHeadTextureUtil.matchesPlayerPrimary(abstractClientPlayer) && abstractClientPlayer.isAlive() && abstractClientPlayer.distanceTo(MinecraftAccessor.getPlayer()) < 6.0F) {
                     label117: {
                        armorStand = MobHeadTextureUtil.resolveArmorStandForEntity(abstractClientPlayer);
                        if (armorStand != null) {
                           Component customName = ((ArmorStand) armorStand).getCustomName();
                           if (customName != null) {
                              String text = customName.getString();
                              if (text != null) {
                                 String str = NebulaRuntime.parseTextSecondary(text);
                                 if (str != null) {
                                    flag = str.contains("Don Expresso");
                                    break label117;
                                 }
                              }
                           }
                        }

                        flag = false;
                     }

                     if (flag) {
                        matched = true;
                        break label122;
                     }
                  }

                  matched = false;
               }

               if (matched) {
                  armorStand = obj;
                  break;
               }
            }

            Object abstractClientPlayer2 = (armorStand);
            if ((AbstractClientPlayer)(armorStand) != null) {
               AbstractClientPlayer abstractClientPlayer3 = ((AbstractClientPlayer) abstractClientPlayer2);
               if (MinecraftAccessor.getInstance().gui.screen() == null && !HotbarSwapManager.INSTANCE.isState()) {
                  String[] strs = new String[]{"MITHRIL_GOURMAND"};
                  Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
                  if (intVal == null) {
                     this.updateStatePrimary();
                  } else {
                     int idx = intVal;
                     HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "autogourmand", null, 4, null);
                     if (Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getSelectedItem()), "MITHRIL_GOURMAND")
                        && !HotbarSwapManager.INSTANCE.isState()) {
                        ((zip.nebula.client.mixins.accessor.MinecraftAccessor)MinecraftAccessor.getInstance()).invokePick(1.0F);
                        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                        EntityHitResult entityHitResult = hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null;
                        if (entityHitResult == null || !Objects.equals(entityHitResult.getEntity(), abstractClientPlayer3)) {
                           contextFallback = RotationController.invokeWithDefaults(
                              RotationController.INSTANCE,
                              new EntityAim(abstractClientPlayer3, 0.85, MinecraftAccessor.getPlayer().entityInteractionRange()),
                              new AimSettings(settings.getMining().getRotationDurationModifier(), ((Runnable) MithrilGourmandHandler::updateStatePending)),
                              false,
                              4,
                              null
                           );
                        } else if (contextAux.hasElapsed(true)) {
                           PlayerInteractionUtil.interactEntityDefault(entityHitResult, null, 2, null);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void updateStateExtra() {
      PathfindingEngine.handlePathfindingEngineExtra(
         PathfindingEngine.INSTANCE,
         SpatialTargetFactory.fromVec3(VEC),
         settings.getTravelModes(),
         new PathfindingEngine.Settings(((Runnable) MithrilGourmandHandler::updateStateInitial), ((kotlin.jvm.functions.Function1) str -> MithrilGourmandHandler.resolveAutoGourmand((java.lang.String) str))),
         null,
         8,
         null
      );
   }

   public static final Unit resolveAutoGourmand(String str) {
      NebulaChatLogger.processTextPrimary("Auto Gourmand", "Failed to return: " + str);
      VEC = null;
      INSTANCE.stopTask();
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         activeMacro.returnOrStop("Can't return from the Mithril Gourmand.");
      }

      return Unit.INSTANCE;
   }

   private boolean isReady() {
      return label == null || this.canHandleMithrilGourmandEntryPrimary(settings.getConfig());
   }

   private void updateStateAux() {
      ItemStack stack2 = itemStack;
      InventoryTaskManager.invokeWithDefaults(
         InventoryTaskManager.INSTANCE,
         new InventoryTaskManager.Contract.ActionEntry(((kotlin.jvm.functions.Function1) stack -> MithrilGourmandHandler.matchesItemStack(stack2, (ItemStack) stack))),
         settings.getPickaxeSlot(),
         0,
         false,
         ((kotlin.jvm.functions.Function1) boolVal -> MithrilGourmandHandler.onEnabled(((java.lang.Boolean) boolVal).booleanValue())),
         12,
         null
      );
   }

   public static final Unit onEnabled(boolean flag) {
      if (travelOption != MithrilGourmandHandler.TravelOption.Restore) {
         return Unit.INSTANCE;
      } else if (!flag) {
         INSTANCE.handleAutoGourmand("Failed to restore the mining tool to the hotbar");
         return Unit.INSTANCE;
      } else {
         itemStack = null;
         INSTANCE.runNativeAction();
         return Unit.INSTANCE;
      }
   }

   private void updateStateNext() {
      this.updateStateSecondary();
      this.runNativeAction();
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (!str.contains(":")) {
            MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN_PRIMARY, str);
            if (match != null) {
               String text = INSTANCE.transformLabel((String)match.getGroupValues().get(1));
               if (text != null) {
                  INSTANCE.applyLabel(text);
               } else {
                  label = null;
                  NebulaChatLogger.logText("Auto Gourmand", "Mithril Gourmand started in unknown zone \"" + match.getGroupValues().get(1) + "\"");
               }
            } else if (label != null) {
               Integer intVal = this.resolveIndexForLabel(str);
               if (intVal != null) {
                  this.applyCount(intVal);
               } else if (MATCH_PATTERN_SECONDARY.containsMatchIn(str)) {
                  this.updateStateActive();
               }
            }
         }
      }
   }

   private int resolveMithrilGourmand() {
      return SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "MITHRIL_GOURMAND", false, 2, null);
   }

   private static final int getCount() {
      return MiningStatsFetcher.INSTANCE.getCountSecondary();
   }

   public static final void processContext(MiningTargetController miningTargetController) {
      miningTargetController.clearTargets();
   }

   public static final boolean matchesBlockState(BlockState blockState) {
      if (contextPrimary != null) {
         BlockTargetFilter blockSelector = contextPrimary.getBlockSelector();
         if (blockSelector != null) {
            return blockSelector.matchesBlockState(blockState);
         }
      }

      return false;
   }

   public static final void updateStateAlt() {
      ENABLED = true;
      INSTANCE.runNativeAction();
   }

   private void updateStateActive() {
      label = null;
      enabled = true;
   }

   private void updateStateCached() {
      if (label == null) {
         this.runNativeAction();
      } else {
         String text = label;
         List list = (List)settings.getSpots().invoke(text);
         if (list == null) {
            list = CollectionsKt.emptyList();
         }

         List list2 = list;
         BlockPos orNull = (BlockPos)CollectionsKt.getOrNull(list2, tickCounter);
         if (orNull == null) {
            this.handleAutoGourmandPrimary("No spot to mine " + text + " from");
         } else {
            BlockPos pos = orNull;
            PathfindingEngine.handlePathfindingEngineExtra(
               PathfindingEngine.INSTANCE,
               SpatialTargetFactory.fromBlockPos(pos),
               settings.getTravelModes(),
               new PathfindingEngine.Settings(((Runnable) MithrilGourmandHandler::updateStateAlt), ((kotlin.jvm.functions.Function1) str -> MithrilGourmandHandler.onItems(list2, text, (java.lang.String) str))),
               null,
               8,
               null
            );
         }
      }
   }

   public static final void updateStatePending() {
      if (travelOption == MithrilGourmandHandler.TravelOption.TurnIn) {
         INSTANCE.handleAutoGourmandSecondary("Failed to turn in Tasty Mithril to Don Expresso");
      }
   }

   public final boolean isReadyPrimary() {
      return travelOption == MithrilGourmandHandler.TravelOption.Mine
         && !AutoDrillRefuelTask.INSTANCE.isRunning()
         && !PickaxeAbilityManager.INSTANCE.isStateSecondary()
         && !MiningStatsFetcher.INSTANCE.isEnabledAux();
   }

   private void handleAutoGourmandPrimary(String str) {
      NebulaChatLogger.processTextPrimary("Auto Gourmand", str + ", skipping this Mithril Gourmand");
      this.updateStateActive();
      this.runNativeAction();
   }

   public final String getLabel() {
      return travelOption != null ? travelOption.getLabel() : null;
   }

   private String transformLabel(String str) {
      Iterable keys = DwarvenMineLocations.getAREA_WAYPOINTS().keySet();
      Iterator it = keys.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            String text = (String)item;
            if (!StringsKt.contains(str, text, true)) {
               continue;
            }

            obj = item;
            break;
         }

      return (String)obj;
   }

   public static final boolean matchesMithrilGourmandHandler(MithrilGourmandHandler mithrilGourmandHandler, BlockPos pos, BlockState blockState) {
      return mithrilGourmandHandler.canHandleBlockPos(pos, blockState);
   }

   static {
      String[] strs = new String[]{"Dwarven Base Camp", "Glacite Tunnels", "Fossil Research Center", "Great Glacite Lake"};
      itemSet = SetsKt.setOf(strs);
      SubTaskBase[] subTaskBases = new SubTaskBase[]{BazaarInstantSeller.INSTANCE, InventoryTaskManager.INSTANCE, AutoDrillRefuelTask.INSTANCE};
      items = CollectionsKt.listOf(subTaskBases);
   }

   public static final Unit onEnabledPrimary(boolean flag) {
      if (travelOption != MithrilGourmandHandler.TravelOption.TurnIn) {
         return Unit.INSTANCE;
      } else {
         if (flag) {
            contextExtra.reset();
         } else {
            INSTANCE.handleAutoGourmandSecondary("Failed to move Tasty Mithril into the hotbar");
         }

         return Unit.INSTANCE;
      }
   }

private boolean canHandleBlockPos(BlockPos pos, BlockState blockState) {
      BlockMiningController.MiningSettings mining = settings.getMining();
      if (cache.getIfPresent(pos) == null) {
         double value = (double)pos.getY() - MinecraftAccessor.getPlayer().getEyeY();
         if (((-4.0 <= value) && (value <= 3.0))
            && Rotation.Companion.applyWithDefaults(
                  Rotation.COMPANION, pos, mining.getReach(), null, false, false, false, false, false, false, false, null, 2044, null
               )
               != null
            && (!mining.isMovement() || MiningBlockScorer.isBlockReachableCached(pos, mining.getReach(), cachePrimary))) {
            return true;
         }
      }

      return false;
   }

   private void updateStateCurrent() {
      this.updateStateActive();
      this.updateStateNext();
   }

   private final void runNativeAction() {
      boolean shouldTurnIn = this.canHandleMithrilGourmandEntryPrimary(settings.getConfig());
      if (shouldTurnIn && this.resolveMithrilGourmand() == 0) {
         this.updateStateActive();
      }

      MithrilGourmandHandler.TravelOption next;
      if (label != null && shouldTurnIn) {
         next = MithrilGourmandHandler.TravelOption.TurnIn;
      } else if (itemStack != null) {
         next = MithrilGourmandHandler.TravelOption.Restore;
      } else if (label != null && !ENABLED) {
         next = MithrilGourmandHandler.TravelOption.Travel;
      } else if (label != null && settings.getConfig().getSellInventory() && !ENABLED_PRIMARY) {
         next = MithrilGourmandHandler.TravelOption.Sell;
      } else if (label != null) {
         next = MithrilGourmandHandler.TravelOption.Mine;
      } else if (VEC != null) {
         next = MithrilGourmandHandler.TravelOption.Return;
      } else {
         next = null;
      }

      NebulaChatLogger.logText("Auto Gourmand", travelOption + " -> " + next);
      travelOption = next;
      if (next == null) {
         this.stopTask();
         return;
      }

      switch (next) {
         case Travel -> this.updateStateCached();
         case Sell -> this.updateStateLocal();
         case Mine -> HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, settings.getPickaxeSlot(), "autogourmand", null, 4, null);
         case TurnIn -> enabledSecondary = false;
         case Restore -> this.updateStateAux();
         case Return -> this.updateStateExtra();
         default -> throw new NoWhenBranchMatchedException();
      }
   }

   public static final void updateStateInitial() {
      VEC = null;
      INSTANCE.runNativeAction();
   }

   private void applyLabel(String str) {
      label = str;
      enabled = false;
      ENABLED = false;
      ENABLED_PRIMARY = false;
      tickCounter = 0;
      context.reset();
   }

   private void updateStateFinal() {
      Iterator it = MithrilGourmandHandler.GourmandProgressTracker.INSTANCE.getItems().iterator();

      Object match;
      match = null;
      while (it.hasNext()) {
            Component component = (Component)it.next();
            MatchResult match2 = MATCH_PATTERN.matchEntire(StringsKt.trim(NebulaRuntime.parseTextSecondary(component.getString())).toString());
            if (match2 == null) {
               continue;
            }

            match = match2;
            break;
         }

      MatchResult match3 = ((MatchResult) match);
      List secondaryItems = TabListStateTracker.INSTANCE.getSecondaryItems();
      if (itemsPrimary != secondaryItems) {
         itemsPrimary = secondaryItems;
         Iterable iterable = secondaryItems;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            String str = (String)item;
            list.add(StringsKt.trim(NebulaRuntime.parseTextPrimary(str)).toString());
         }

         List list2 = (List)list;
         iterable = list2;
         boolean matched;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = false;
         } else {
            Iterator it2 = iterable.iterator();

            matched = false;
            while (it2.hasNext()) {

               Object obj = it2.next();
               String text = (String)obj;
               if (StringsKt.equals(text, "Event: MITHRIL GOURMAND", true)) {
                  matched = true;
                  break;
               }
            }
         }

         enabledPrimary = matched;
         Iterable iterable2 = list2;
         Iterator it3 = iterable2.iterator();

         match = null;
         while (it3.hasNext()) {

            Object item2 = it3.next();
            String text2 = (String)item2;
            if (text2.startsWith("Zone: ")) {
               match = item2;
               break;
            }
         }

         labelPrimary = (java.lang.String)(match) != null ? StringsKt.removePrefix((java.lang.String)(match), "Zone: ") : null;
      }

      if (match3 == null && CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
         if (label != null) {
            this.updateStateActive();
         }

         if (!enabledPrimary) {
            enabled = false;
         }
      }

      if (!enabled && (match3 != null || enabledPrimary)) {
         if (label == null) {
            String text3;
            label88: {
               if (match3 != null) {
                  List groups = match3.getGroupValues();
                  if (groups != null) {
                     text3 = (String)groups.get(1);
                     if (text3 != null) {
                        break label88;
                     }
                  }
               }

               text3 = labelPrimary;
               if (labelPrimary == null) {
                  return;
               }
            }

            String text4 = this.transformLabel(text3);
            if (text4 == null) {
               return;
            }

            this.applyLabel(text4);
         }

         if (match3 != null) {
            this.applyCount(Integer.parseInt((String)match3.getGroupValues().get(2)) * 60 + Integer.parseInt((String)match3.getGroupValues().get(3)));
         }
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      label = null;
      enabled = false;
   }

   private void updateStateLocal() {
      Runnable task = MithrilGourmandHandler::updateStateShared;
      if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
         NebulaChatLogger.processTextPrimary("Auto Gourmand", "Sell Inventory requires the Cookie Buff, skipping it");
         task.run();
      } else {
         BazaarInstantSeller.INSTANCE
            .startInstantSell(SetsKt.setOf(AutoSellSource.INVENTORY), new BazaarInstantSellSettings(task, ((kotlin.jvm.functions.Function1) bazaarFailureReason -> MithrilGourmandHandler.onTask(task, (BazaarFailureReason) bazaarFailureReason))));
      }
   }

   private void applyCount(int idx) {
      context.rewindByDuration(DurationKt.toDuration(idx, DurationUnit.SECONDS));
      if (idx == 0) {
         this.updateStateActive();
      }
   }

   private Integer resolveIndexForLabel(String str) {
      Iterator it = StringsKt.lineSequence(str).iterator();

      Integer intVal;
      intVal = null;
      while (it.hasNext()) {
            String text = (String)it.next();
            String text2 = StringsKt.removeSuffix(StringsKt.trim(text).toString(), " [Teleport to Don Expresso]");
            Integer intVal2 = Objects.equals(text2, "Don Expresso is leaving in 1 minute! Make sure to feed him everything you have before he leaves!")
               ? 60
               : (Objects.equals(text2, "Don Expresso is leaving in 20 seconds! Make sure to feed him everything you have before he leaves!") ? 20 : null);
            if (intVal2 == null) {
               continue;
            }

            intVal = intVal2;
            break;
         }

      return intVal;
   }

   private boolean isReadySecondary() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES && !itemSet.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT());
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES) {
         this.updateStateFinal();
      }

      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (!(activeMacro != null) || (!activeMacro.isPaused())) {
         switch (travelOption) {
            case Travel:
               if (this.isReady()) {
                  this.updateStateNext();
               }
            case Sell:
            case null:
            default:
               break;
            case Mine:
               this.updateStateScoped();
               break;
            case TurnIn:
               this.updateStateFallback();
         }
      }
   }

   private void handleAutoGourmandSecondary(String str) {
      NebulaChatLogger.processTextSecondary("Auto Gourmand", str);
      this.updateStateCurrent();
   }

   @Subscribe
   public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
      VEC = null;
      itemStack = null;
      ENABLED_PRIMARY = false;
   }

   public static final void updateStateShared() {
      ENABLED_PRIMARY = true;
      INSTANCE.runNativeAction();
   }

   public static final Unit onItems(List list, String str, String str2) {
      tickCounter++;
      if (tickCounter < list.size()) {
         INSTANCE.updateStateCached();
      } else {
         INSTANCE.handleAutoGourmandPrimary("Failed to reach " + str + ": " + str2);
      }

      return Unit.INSTANCE;
   }

   private static final boolean isReadyFallback() {
      return true;
   }

   private boolean isReadyExtra() {
      Object obj = null;
      if (label == null) {
         return false;
      } else {
         List list = (List)settings.getSpots().invoke(label);
         if (list == null) {
            list = CollectionsKt.emptyList();
         }

         List list2 = list;
         BlockPos orNull = (BlockPos)CollectionsKt.getOrNull(list2, tickCounter);
         if (orNull == null) {
            return false;
         } else {
            BlockPos pos = orNull;
            Iterable claimsNearBlockDefault = VeinClaimCache.getClaimsNearBlockDefault(contextSecondary, pos, 0.0, 2, null);
            Collection list3 = new ArrayList();

            for (Object item : claimsNearBlockDefault) {
               VeinContestTracker.VeinClaim veinClaim = (VeinContestTracker.VeinClaim)item;
               if (veinClaim.isConfirmed()) {
                  list3.add(item);
               }
            }

            claimsNearBlockDefault = (List)list3;
            list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(claimsNearBlockDefault, 10));

            for (Object item2 : claimsNearBlockDefault) {
               VeinContestTracker.VeinClaim veinClaim2 = (VeinContestTracker.VeinClaim)item2;
               list3.add(veinClaim2.getPlayerName());
            }

            List list4 = CollectionsKt.distinct((List)list3);
            if (list4.size() <= 2) {
               return false;
            } else {
               contextPrimary.clearTargets();
               Iterable iterable = RangesKt.until(tickCounter + 1, list2.size());
               Iterator it = iterable.iterator();

               obj = null;
               while (it.hasNext()) {
                     Object item3 = it.next();
                     int idx = ((Number)item3).intValue();
                     if (INSTANCE.resolveCountForBlockPos((BlockPos)list2.get(idx)) > 2) {
                        continue;
                     }

                     obj = item3;
                     break;
                  }

               Integer intVal = (Integer)obj;
               if (intVal == null) {
                  this.updateStateSecondary();
                  this.handleAutoGourmandPrimary(list4.size() + " players are mining at this spot and no other spot is free");
                  return true;
               } else {
                  NebulaChatLogger.processTextPrimary("Auto Gourmand", list4.size() + " players are mining at this spot, going to a different one...");
                  tickCounter = intVal;
                  ENABLED = false;
                  this.updateStateNext();
                  return true;
               }
            }
         }
      }
   }

   private int resolveCountForBlockPos(BlockPos pos) {
      Iterable claimsNearBlockDefault = VeinClaimCache.getClaimsNearBlockDefault(contextSecondary, pos, 0.0, 2, null);
      HashSet set = new HashSet();
      ArrayList list = new ArrayList();

      for (Object item : claimsNearBlockDefault) {
         VeinContestTracker.VeinClaim veinClaim = (VeinContestTracker.VeinClaim)item;
         String playerName = veinClaim.getPlayerName();
         if (set.add(playerName)) {
            list.add(item);
         }
      }

      return list.size();
   }

   private void updateStateScoped() {
      MithrilGourmandHandler.Settings settings2 = settings;
      MiningTargetController miningTargetController = contextPrimary;
      if (!PickaxeAbilityManager.INSTANCE.isStateSecondary() && !AutoDrillRefuelTask.INSTANCE.isRunning()) {
         if (this.isReady()) {
            this.updateStateNext();
         } else {
            MithrilGourmandHandler.Refuel refuel = settings2.getRefuel();
            if (refuel != null && AutoDrillRefuelTask.INSTANCE.canHandleCount(refuel.getThreshold())) {
               this.updateState();
               AutoDrillRefuelTask.INSTANCE.executeNativeUnit(Unit.INSTANCE, refuel.getSettings());
            } else if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == settings2.getPickaxeSlot()) {
               if (!this.isReadyExtra()) {
                  MithrilGourmandHandler.Ability ability = settings2.getAbility();
                  if (ability != null
                     && PickaxeAbilityManager.INSTANCE
                        .isCount(ability.getMinPickobulusBlocks(), ability.getMinManaPercent(), settings2.getMining().getReach(), ((kotlin.jvm.functions.Function1) (_a0) -> ((BlockTargetFilter)(miningTargetController.getBlockSelector())).matchesBlockState(((BlockState) _a0))))
                     )
                   {
                     this.updateState();
                     PickaxeAbilityManager.invokeWithDefaults(PickaxeAbilityManager.INSTANCE, ability.isBlueCheese(), null, ((Runnable) () -> MithrilGourmandHandler.processContext(miningTargetController)), 2, null);
                  } else {
                     MiningTargetController.Target target = MiningTargetController.acquireTargetDefault(miningTargetController, false, null, 2, null);
                     if (target == null) {
                        if (BlockMiningController.INSTANCE.isEnabledFallback()) {
                           this.updateState();
                        }
                     } else {
                        MiningTargetController.Target target2 = target;
                        BlockMiningController.INSTANCE
                           .applyBlockPos(target2.getPos(), miningTargetController.attachTargetCallbacks(settings2.getMining(), target2, ((kotlin.jvm.functions.Function1) pos -> MithrilGourmandHandler.onBlockPos((BlockPos) pos))));
                     }
                  }
               }
            }
         }
      }
   }

   public static final class Settings {
      public final MithrilGourmandHandler.MithrilGourmandEntry config;
      public final int pickaxeSlot;
      public final BlockMiningController.MiningSettings mining;
      public final MacroTravelSettings travelModes;
      public final MithrilGourmandHandler.Ability ability;
      public final MithrilGourmandHandler.Refuel refuel;
      public final Function1 spots;
      public final boolean returnBack;
      public static final int COUNT = AutoDrillRefuelTask.Settings.COUNT
         | MacroTravelSettings.COUNT
         | BlockMiningController.MiningSettings.COUNT
         | ToggleSetting.STABILITY_FLAGS
         | DropdownSetting.COUNT
         | ToggleSetting.STABILITY_FLAGS
         | SettingCategory.STABILITY_FLAGS;

      public final MithrilGourmandHandler.Refuel getRefuel() {
         return this.refuel;
      }

      public final MithrilGourmandHandler.Ability getAbility() {
         return this.ability;
      }

      public final BlockMiningController.MiningSettings getMining() {
         return this.mining;
      }

      public Settings(
         MithrilGourmandHandler.MithrilGourmandEntry config2,
         int pickaxeSlot2,
         BlockMiningController.MiningSettings mining2,
         MacroTravelSettings travelModes2,
         MithrilGourmandHandler.Ability ability2,
         MithrilGourmandHandler.Refuel refuel2,
         Function1 spots2,
         boolean returnBack2
      ) {
         this.config = config2;
         this.pickaxeSlot = pickaxeSlot2;
         this.mining = mining2;
         this.travelModes = travelModes2;
         this.ability = ability2;
         this.refuel = refuel2;
         this.spots = spots2;
         this.returnBack = returnBack2;
      }

      public Settings(
         MithrilGourmandHandler.MithrilGourmandEntry mithrilGourmandEntry,
         int idx,
         BlockMiningController.MiningSettings miningSettings,
         MacroTravelSettings macroTravelSettings,
         MithrilGourmandHandler.Ability ability2,
         MithrilGourmandHandler.Refuel refuel2,
         Function1 callback,
         boolean flag,
         int index,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((index & 16) != 0) {
            ability2 = null;
         }

         if ((index & 32) != 0) {
            refuel2 = null;
         }

         if ((index & 64) != 0) {
            callback = ((kotlin.jvm.functions.Function1) (_a0) -> (List)((Map)(DwarvenMineLocations.getAREA_WAYPOINTS())).get(((java.lang.String) _a0)));
         }

         if ((index & 128) != 0) {
            flag = false;
         }

         this(mithrilGourmandEntry, idx, miningSettings, macroTravelSettings, ability2, refuel2, callback, flag);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MithrilGourmandHandler.Settings)) {
            return false;
         } else {
            MithrilGourmandHandler.Settings settings2 = (MithrilGourmandHandler.Settings)other;
            if (!Objects.equals(this.config, settings2.config)) {
               return false;
            } else if (this.pickaxeSlot != settings2.pickaxeSlot) {
               return false;
            } else if (!Objects.equals(this.mining, settings2.mining)) {
               return false;
            } else if (!Objects.equals(this.travelModes, settings2.travelModes)) {
               return false;
            } else if (!Objects.equals(this.ability, settings2.ability)) {
               return false;
            } else if (!Objects.equals(this.refuel, settings2.refuel)) {
               return false;
            } else {
               return (Objects.equals(this.spots, settings2.spots)) && (this.returnBack == settings2.returnBack);
            }
         }
      }

      @Override
      public String toString() {
         boolean returnBack2 = this.returnBack;
         Function1 spots2 = this.spots;
         MithrilGourmandHandler.Refuel refuel2 = this.refuel;
         MithrilGourmandHandler.Ability ability2 = this.ability;
         MacroTravelSettings travelModes2 = this.travelModes;
         BlockMiningController.MiningSettings mining2 = this.mining;
         int pickaxeSlot2 = this.pickaxeSlot;
         MithrilGourmandHandler.MithrilGourmandEntry config2 = this.config;
         return "Settings(config="
            + config2
            + ", pickaxeSlot="
            + pickaxeSlot2
            + ", mining="
            + mining2
            + ", travelModes="
            + travelModes2
            + ", ability="
            + ability2
            + ", refuel="
            + refuel2
            + ", spots="
            + spots2
            + ", returnBack="
            + returnBack2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.config.hashCode();
         idx = idx * 31 + Integer.hashCode(this.pickaxeSlot);
         idx = idx * 31 + this.mining.hashCode();
         idx = idx * 31 + this.travelModes.hashCode();
         idx = idx * 31 + (this.ability == null ? 0 : this.ability.hashCode());
         idx = idx * 31 + (this.refuel == null ? 0 : this.refuel.hashCode());
         idx = idx * 31 + this.spots.hashCode();
         return idx * 31 + Boolean.hashCode(this.returnBack);
      }

      public final MithrilGourmandHandler.MithrilGourmandEntry getConfig() {
         return this.config;
      }

      public final int getPickaxeSlot() {
         return this.pickaxeSlot;
      }

      public final MacroTravelSettings getTravelModes() {
         return this.travelModes;
      }

      public final boolean isReturnBack() {
         return this.returnBack;
      }

      public final Function1 getSpots() {
         return this.spots;
      }

   
      public Settings(MithrilGourmandHandler.MithrilGourmandEntry mithrilGourmandEntry, int idx, BlockMiningController.MiningSettings miningSettings, MacroTravelSettings macroTravelSettings, MithrilGourmandHandler.Ability ability2, MithrilGourmandHandler.Refuel refuel2, kotlin.jvm.functions.Function1 callback) {
         this(mithrilGourmandEntry, idx, miningSettings, macroTravelSettings, ability2, refuel2, callback, false, 128, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(MithrilGourmandHandler.MithrilGourmandEntry mithrilGourmandEntry, int idx, BlockMiningController.MiningSettings miningSettings, MacroTravelSettings macroTravelSettings, MithrilGourmandHandler.Ability ability2, MithrilGourmandHandler.Refuel refuel2, boolean flag) {
         this(mithrilGourmandEntry, idx, miningSettings, macroTravelSettings, ability2, refuel2, (kotlin.jvm.functions.Function1) null, flag, 64, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class Refuel {
      public final int threshold;
      public final AutoDrillRefuelTask.Settings settings;
      @JvmField
      public static final int COUNT = AutoDrillRefuelTask.Settings.COUNT;

      public Refuel(int threshold2, AutoDrillRefuelTask.Settings settings2) {
         this.threshold = threshold2;
         this.settings = settings2;
      }

      public final int getThreshold() {
         return this.threshold;
      }

      public final AutoDrillRefuelTask.Settings getSettings() {
         return this.settings;
      }

      @Override
      public String toString() {
         return "Refuel(threshold=" + this.threshold + ", settings=" + this.settings + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.threshold);
         return idx * 31 + this.settings.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MithrilGourmandHandler.Refuel)) {
            return false;
         } else {
            MithrilGourmandHandler.Refuel refuel = (MithrilGourmandHandler.Refuel)other;
            return !(this.threshold != refuel.threshold) && (Objects.equals(this.settings, refuel.settings));
         }
      }
   }

   public static final class Ability {
      public final boolean blueCheese;
      public final int minPickobulusBlocks;
      public final double minManaPercent;

      public Ability(boolean blueCheese2, int minPickobulusBlocks2, double minManaPercent2) {
         this.blueCheese = blueCheese2;
         this.minPickobulusBlocks = minPickobulusBlocks2;
         this.minManaPercent = minManaPercent2;
      }

      public Ability(boolean flag, int idx, double doubleVal, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 4) != 0) {
            doubleVal = 0.9;
         }

         this(flag, idx, doubleVal);
      }

      public final boolean isBlueCheese() {
         return this.blueCheese;
      }

      public final int getMinPickobulusBlocks() {
         return this.minPickobulusBlocks;
      }

      public final double getMinManaPercent() {
         return this.minManaPercent;
      }

      @Override
      public String toString() {
         double minManaPercent2 = this.minManaPercent;
         int minPickobulusBlocks2 = this.minPickobulusBlocks;
         boolean blueCheese2 = this.blueCheese;
         return "Ability(blueCheese=" + blueCheese2 + ", minPickobulusBlocks=" + minPickobulusBlocks2 + ", minManaPercent=" + minManaPercent2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.blueCheese);
         idx = idx * 31 + Integer.hashCode(this.minPickobulusBlocks);
         return idx * 31 + Double.hashCode(this.minManaPercent);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MithrilGourmandHandler.Ability)) {
            return false;
         } else {
            MithrilGourmandHandler.Ability ability = (MithrilGourmandHandler.Ability)other;
            if (this.blueCheese != ability.blueCheese) {
               return false;
            } else {
               return !(this.minPickobulusBlocks != ability.minPickobulusBlocks) && (Double.compare(this.minManaPercent, ability.minManaPercent) == 0);
            }
         }
      }
   
      public Ability(boolean flag, int idx) {
         this(flag, idx, 0.0, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class MithrilGourmandEntry {
      public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
            new PropertyReference1Impl(MithrilGourmandHandler.MithrilGourmandEntry.class, "participate", "getParticipate()Z", 0),
            new PropertyReference1Impl(MithrilGourmandHandler.MithrilGourmandEntry.class, "turnInTime", "getTurnInTime()I", 0),
            new PropertyReference1Impl(MithrilGourmandHandler.MithrilGourmandEntry.class, "sellInventory", "getSellInventory()Z", 0)
         };
      public final SettingCategory mithrilGourmand;
      public final Function0 function;
      public final ToggleSetting participateDelegate;
      public final DropdownSetting turnInTimeDelegate;
      public final ToggleSetting sellInventoryDelegate;
      public static final int COUNT = ToggleSetting.STABILITY_FLAGS
         | DropdownSetting.COUNT
         | ToggleSetting.STABILITY_FLAGS
         | SettingCategory.STABILITY_FLAGS;

      public static final boolean matchesFeatureBase(FeatureBase featureBase, Function0 action) {
         return featureBase.hasRequiredRole() || (Boolean)action.invoke();
      }

      public final long getTimestamp() {
         return this.getTurnInTime() == 1 ? DurationKt.toDuration(20, DurationUnit.SECONDS) : DurationKt.toDuration(1, DurationUnit.MINUTES);
      }

      public static final boolean matchesMithrilGourmandEntry(MithrilGourmandHandler.MithrilGourmandEntry mithrilGourmandEntry) {
         return (Boolean)mithrilGourmandEntry.function.invoke() || !mithrilGourmandEntry.isReady();
      }

      public static final boolean matchesMithrilGourmandEntryPrimary(MithrilGourmandHandler.MithrilGourmandEntry mithrilGourmandEntry) {
         return (Boolean)mithrilGourmandEntry.function.invoke() || !mithrilGourmandEntry.isReady();
      }

      public final boolean getSellInventory() {
         return (Boolean)this.sellInventoryDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
      }

      private boolean getParticipate() {
         return (Boolean)this.participateDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
      }

      private int getTurnInTime() {
         return ((Number)this.turnInTimeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
      }

      public MithrilGourmandEntry(FeatureBase featureBase, Function0 action) {
         this.mithrilGourmand = featureBase.getSettingCategory().resolveSettingCategory("Mithril Gourmand");
         this.function = ((kotlin.jvm.functions.Function0) () -> MithrilGourmandHandler.MithrilGourmandEntry.matchesFeatureBase(featureBase, action));
         this.participateDelegate = SettingCategory.invokeWithDefaults(
            this.mithrilGourmand,
            false,
            "Participate in Mithril Gourmand",
            "Leave to mine the event zone and turn in Tasty Mithril to Don Expresso",
            this.function,
            null,
            16,
            null
         );
         SettingCategory mithrilGourmand2 = this.mithrilGourmand;
         String[] strs = new String[]{"1 minute", "20 seconds"};
         this.turnInTimeDelegate = SettingCategory.invokeWithDefaultsExtra(
            mithrilGourmand2, 0, "Turn In Time", "When to turn in the Tasty Mithril", strs, ((kotlin.jvm.functions.Function0) () -> MithrilGourmandHandler.MithrilGourmandEntry.matchesMithrilGourmandEntryPrimary(this)), null, 32, null
         );
         this.sellInventoryDelegate = SettingCategory.invokeWithDefaults(
            this.mithrilGourmand,
            false,
            "Sell Inventory",
            "Once at the event zone, sell the inventory on the Bazaar to make room for Tasty Mithril. Requires the Cookie Buff.",
            ((kotlin.jvm.functions.Function0) () -> MithrilGourmandHandler.MithrilGourmandEntry.matchesMithrilGourmandEntry(this)),
            null,
            16,
            null
         );
      }

      public MithrilGourmandEntry(FeatureBase featureBase, Function0 action, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            action = ((kotlin.jvm.functions.Function0) MithrilGourmandHandler.MithrilGourmandEntry::isReadyPrimary);
         }

         this(featureBase, action);
      }

      public final boolean isReady() {
         return this.getParticipate() && !(Boolean)this.function.invoke();
      }

      public static final boolean isReadyPrimary() {
         return false;
      }
   
      public MithrilGourmandEntry(FeatureBase featureBase) {
         this(featureBase, (kotlin.jvm.functions.Function0) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   

   public static enum TravelOption {
      Travel("Traveling to the event"),
      Sell("Selling inventory"),
      Mine("Mining Tasty Mithril"),
      TurnIn("Turning in Tasty Mithril"),
      Restore("Restoring hotbar"),
      Return("Returning");

      public final String label;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private TravelOption(String label2) {
         this.label = label2;
      }

      public final String getLabel() {
         return this.label;
      }

   }



   public final static class GourmandProgressTracker {
      public static final MithrilGourmandHandler.GourmandProgressTracker INSTANCE = new MithrilGourmandHandler.GourmandProgressTracker();
      public static final Map lookupMap = new LinkedHashMap();
      public static final MithrilGourmandHandler.GourmandProgressTracker.Holder holder = new MithrilGourmandHandler.GourmandProgressTracker.Holder();

      public static final void processGourmandProgressTracker(MithrilGourmandHandler.GourmandProgressTracker gourmandProgressTracker, java.util.UUID uuid, MithrilGourmandHandler.GourmandProgressTracker.Bar bar) {
         gourmandProgressTracker.applyUuidSerializer(uuid, bar);
      }

      private void applyUuidSerializer(java.util.UUID uuid, MithrilGourmandHandler.GourmandProgressTracker.Bar bar) {
         lookupMap.put(uuid, bar);
         new BossBarUpdateEvent(uuid, bar.getName(), bar.getProgress()).postEvent();
      }

      public final List getItems() {
         Iterable values = lookupMap.values();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));

         for (Object item : values) {
            MithrilGourmandHandler.GourmandProgressTracker.Bar bar = (MithrilGourmandHandler.GourmandProgressTracker.Bar)item;
            list.add(bar.getName());
         }

         return (List)list;
      }

      @Subscribe
      public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
         lookupMap.clear();
      }

      @Subscribe
      public final void onPost(PacketProcessEvent.Post post) {
         Packet packet = post.getPacket();
         if (packet instanceof ClientboundBossEventPacket) {
            (packet instanceof ClientboundBossEventPacket ? (ClientboundBossEventPacket)packet : null).dispatch(holder);
         }
      }

      public static final Map getLookupMap() {
         return lookupMap;
      }

      public static final class Bar {
         public final Component name;
         public final float progress;

         public final Component getName() {
            return this.name;
         }

         public final float getProgress() {
            return this.progress;
         }

         public static MithrilGourmandHandler.GourmandProgressTracker.Bar copyWithDefaults(MithrilGourmandHandler.GourmandProgressTracker.Bar bar, Component component, float floatVal, int idx, Object obj) {
            if ((idx & 1) != 0) {
               component = bar.name;
            }

            if ((idx & 2) != 0) {
               floatVal = bar.progress;
            }

            return bar.resolveBarForComponent(component, floatVal);
         }

         public Bar(Component name2, float progress2) {
            this.name = name2;
            this.progress = progress2;
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof MithrilGourmandHandler.GourmandProgressTracker.Bar)) {
               return false;
            } else {
               MithrilGourmandHandler.GourmandProgressTracker.Bar bar = (MithrilGourmandHandler.GourmandProgressTracker.Bar)other;
               return (Objects.equals(this.name, bar.name)) && (Float.compare(this.progress, bar.progress) == 0);
            }
         }

         @Override
         public String toString() {
            return "Bar(name=" + this.name + ", progress=" + this.progress + ")";
         }

         @Override
         public int hashCode() {
            int idx = this.name.hashCode();
            return idx * 31 + Float.hashCode(this.progress);
         }

         public final MithrilGourmandHandler.GourmandProgressTracker.Bar resolveBarForComponent(Component component, float floatVal) {
            return new MithrilGourmandHandler.GourmandProgressTracker.Bar(component, floatVal);
         }
      }

      public static final class Holder implements Handler {
         @Override
         public void updateProgress(java.util.UUID uuid, float floatVal) {
            MithrilGourmandHandler.GourmandProgressTracker.Bar bar = (MithrilGourmandHandler.GourmandProgressTracker.Bar)MithrilGourmandHandler.GourmandProgressTracker.getLookupMap().get(uuid);
            if (bar != null) {
               MithrilGourmandHandler.GourmandProgressTracker.Bar bar2 = bar;
               MithrilGourmandHandler.GourmandProgressTracker.processGourmandProgressTracker(MithrilGourmandHandler.GourmandProgressTracker.INSTANCE, uuid, MithrilGourmandHandler.GourmandProgressTracker.Bar.copyWithDefaults(bar2, null, floatVal, 1, null));
            }
         }

         @Override
         public void updateName(java.util.UUID uuid, Component component) {
            MithrilGourmandHandler.GourmandProgressTracker.Bar bar = (MithrilGourmandHandler.GourmandProgressTracker.Bar)MithrilGourmandHandler.GourmandProgressTracker.getLookupMap().get(uuid);
            if (bar != null) {
               MithrilGourmandHandler.GourmandProgressTracker.Bar bar2 = bar;
               MithrilGourmandHandler.GourmandProgressTracker.processGourmandProgressTracker(MithrilGourmandHandler.GourmandProgressTracker.INSTANCE, uuid, MithrilGourmandHandler.GourmandProgressTracker.Bar.copyWithDefaults(bar2, component, 0.0F, 2, null));
            }
         }

         @Override
         public void remove(java.util.UUID uuid) {
            MithrilGourmandHandler.GourmandProgressTracker.getLookupMap().remove(uuid);
         }

         @Override
         public void add(java.util.UUID uuid, Component component, float floatVal, BossBarColor bossBarColor, BossBarOverlay bossBarOverlay, boolean flag, boolean flag2, boolean flag3) {
            MithrilGourmandHandler.GourmandProgressTracker.processGourmandProgressTracker(MithrilGourmandHandler.GourmandProgressTracker.INSTANCE, uuid, new MithrilGourmandHandler.GourmandProgressTracker.Bar(component, floatVal));
         }
      }
   }
}
