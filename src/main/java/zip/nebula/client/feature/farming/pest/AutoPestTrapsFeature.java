package zip.nebula.client.feature.farming.pest;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.InteractionSpotFinder;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.farming.FarmingRouteStore;
import zip.nebula.client.feature.farming.PestMacroFeature;
import zip.nebula.client.feature.farming.route.FarmRouteUtils;
import zip.nebula.client.feature.farming.route.FarmingPosition;
public final class AutoPestTrapsFeature extends SubTaskBase implements FeatureBase {
   public static final AutoPestTrapsFeature INSTANCE = new AutoPestTrapsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final Regex PEST_MOUSE_PATTERN = new Regex("^(?:PEST|MOUSE|VERMIN) TRAP #(\\d+)$");
   public static final Regex MATCH_PATTERN = new Regex("#(\\d+)");
   public static final List items;
   public static final SettingCategory execute = FarmingMacroFeature.INSTANCE.getPestsCategory();
   public static final ToggleSetting emptyTrapsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Empty Pest Traps",
      "Releases the pests of full traps before every full pest cleanup, which then kills them",
      ((kotlin.jvm.functions.Function0) AutoPestTrapsFeature::isReady),
      null,
      16,
      null
   );
   public static final ToggleSetting refillBaitSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Refill Pest Trap Bait",
      "Puts bait into traps without any before every full pest cleanup",
      ((kotlin.jvm.functions.Function0) AutoPestTrapsFeature::isReadyFallback),
      null,
      16,
      null
   );
   public static final DropdownSetting baitSettingDelegate;
   public static final SliderSetting buyAmountDelegate;
   public static final List itemsPrimary;
   public static final CooldownTimer context;
   public static final CooldownTimer contextPrimary;
   public static final CooldownTimer contextSecondary;
   public static Function0 function;
   public static final ArrayDeque queue;
   public static final Set itemSet;
   public static final ArrayDeque queuePrimary;
   public static boolean enabled;
   public static int tickCounter;
   public static AutoPestTrapsFeature.BuyOption buyOption;

   private Map getLookupMap() {
      Sequence sequence = MobHeadTextureUtil.getSequence();
      return MapsKt.toMap(SequencesKt.mapNotNull(SequencesKt.filter(sequence, AutoPestTrapsFeature.ConsumerCallback.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> AutoPestTrapsFeature.parseText((ArmorStand) armorStand))));
   }

   private List getItems() {
      if (!FarmingMacroFeature.INSTANCE.getHandlePests()) {
         return CollectionsKt.emptyList();
      } else {
         Set set = this.getEmptyTraps() ? this.resolveItemSetForLabel("Full Traps:") : SetsKt.emptySet();
         Set set2 = this.getRefillBait() ? this.resolveItemSetForLabel("No Bait:") : SetsKt.emptySet();
         Iterable iterable = SetsKt.plus(set, set2);
         Collection list = new ArrayList();

         for (Object item : iterable) {
            int idx = ((Number)item).intValue();
            boolean matched = FarmingRouteStore.INSTANCE.getLookupMap().containsKey(idx);
            if (!matched && itemSet.add(idx)) {
               NebulaChatLogger.processTextPrimary("Pest Traps", "Go near Pest Trap #" + idx + " once so the macro can find it.");
            }

            if (matched) {
               list.add(item);
            }
         }

         iterable = (List)list;
         list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item2 : iterable) {
            int index = ((Number)item2).intValue();
            list.add(new AutoPestTrapsFeature.Trap(index, set.contains(index), set2.contains(index)));
         }

         return (List)list;
      }
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         function = null;
         queue.clear();
         queuePrimary.clear();
         tickCounter = 0;
         if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         }

         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.applyUnit((Unit)obj, (Function0)obj2);
   }

   @Override
   public List getActiveListeners() {
      return itemsPrimary;
   }

   public static final void updateState() {
      if (INSTANCE.isRunning()) {
         INSTANCE.handlePestTraps(AutoPestTrapsFeature.BuyOption.TELEPORT);
      }
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN && context.hasElapsed(true)) {
         Map lookupMap = this.getLookupMap();

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(lookupMap.entrySet()))) {
            int idx = ((Number)entry.getKey()).intValue();
            ArmorStand value = (ArmorStand)entry.getValue();
            FarmingRouteStore.INSTANCE.applyCount(idx, FarmRouteUtils.toRoutePos(value.blockPosition()));
         }
      }

      if (this.isRunning()) {
         AutoPestTrapsFeature.Trap trap = this.getTrap();
         if (trap == null) {
            this.updateStateFallback();
         } else {
            AutoPestTrapsFeature.Trap trap2 = trap;
            switch (buyOption) {
               case BUY:
                  this.updateStateAlt();
                  break;
               case TELEPORT:
                  this.applyTrapPrimary(trap2);
                  break;
               case WAIT_TELEPORT:
                  if (KotlinStdlib.durationCompare(contextPrimary.getElapsedDuration(), DurationKt.toDuration(8, DurationUnit.SECONDS)) > 0) {
                     this.handlePestTraps(AutoPestTrapsFeature.BuyOption.FIND);
                  }
                  break;
               case FIND:
                  this.applyTrap(trap2);
               case TRAVEL:
                  break;
               case OPEN:
                  this.applyTrapSecondary(trap2);
                  break;
               case WAIT_MENU:
                  if (KotlinStdlib.durationCompare(contextPrimary.getElapsedDuration(), DurationKt.toDuration(2, DurationUnit.SECONDS)) > 0) {
                     this.updateStateSecondary();
                  }
                  break;
               case MENU:
                  this.updateStatePrimary();
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   private void updateStatePrimary() {
      if (KotlinStdlib.durationCompare(contextPrimary.getElapsedDuration(), DurationKt.toDuration(5, DurationUnit.SECONDS)) > 0) {
         this.applyLabel("its menu timed out.");
      } else if (CooldownTimer.hasElapsedWithDefaults(contextSecondary, false, 1, null)) {
         Function0 action = (Function0)queuePrimary.removeFirstOrNull();
         if (action == null) {
            processEmptyTrapsFeature(this, null, 1, null);
         } else {
            Function0 action2 = action;
            Integer intVal = (Integer)action2.invoke();
            if (intVal != null) {
               int idx = intVal;
               SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, ClickAction.PRIMARY, null, 4, null);
               contextSecondary.reset();
            } else {
               this.applyLabel("couldn't find what to click in its menu.");
            }
         }
      }
   }

   private Vec3 resolveVecForArmorStand(ArmorStand armorStand, double doubleVal) {
      return armorStand.getEyePosition().add(0.0, doubleVal - 0.5, 0.0);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.stopIfRunning();
   }

   private int getBaitSetting() {
      return ((Number)baitSettingDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }


   public static final Unit onLabel(String str) {
      if (INSTANCE.isRunning()) {
         INSTANCE.applyLabel("couldn't get to it.");
      }

      return Unit.INSTANCE;
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning()
         && buyOption == AutoPestTrapsFeature.BuyOption.WAIT_TELEPORT
         && NebulaRuntime.parseTextSecondary(receive.getMessage().getString()).startsWith("Teleported you to Plot")) {
         this.handlePestTraps(AutoPestTrapsFeature.BuyOption.FIND);
      }
   }

   public static final Integer getIndex() {
      Iterable itemsAlt = SkyBlockMenuHelper.INSTANCE.getItemsAlt();
      Iterator it = itemsAlt.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            IndexedValue indexed = (IndexedValue)item;
            if (!Objects.equals(SkyBlockItemUtils.resolveText((ItemStack)indexed.getValue()), INSTANCE.getPestTrapBaitType().getLabel())) {
               continue;
            }

            obj = item;
            break;
         }

      return (IndexedValue)obj != null ? ((IndexedValue)obj).getIndex() : null;
   }

   private void updateStateSecondary() {
      tickCounter++;
      if (tickCounter >= items.size()) {
         this.applyLabel("its menu didn't open.");
      } else {
         this.handlePestTraps(AutoPestTrapsFeature.BuyOption.OPEN);
      }
   }



   public static final Unit resolvePestTraps(BazaarFailureReason bazaarFailureReason) {
      if (!INSTANCE.isRunning()) {
         return Unit.INSTANCE;
      } else {
         NebulaChatLogger.processTextPrimary(
            "Pest Traps", "Couldn't buy " + INSTANCE.getPestTrapBaitType().getLabelPrimary() + " from the Bazaar (" + bazaarFailureReason + "), skipping refills."
         );
         enabled = true;
         INSTANCE.handlePestTraps(AutoPestTrapsFeature.BuyOption.TELEPORT);
         return Unit.INSTANCE;
      }
   }


   private boolean getEmptyTraps() {
      return (Boolean)emptyTrapsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private void applyLabel(String str) {
      if (str != null) {
         AutoPestTrapsFeature.Trap trap = INSTANCE.getTrap();
         NebulaChatLogger.processTextPrimary("Pest Traps", "Pest Trap #" + (trap != null ? trap.getId() : null) + ": " + str);
      }

      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      queue.removeFirstOrNull();
      queuePrimary.clear();
      tickCounter = 0;
      if (queue.isEmpty()) {
         this.updateStateFallback();
      } else {
         this.handlePestTraps(AutoPestTrapsFeature.BuyOption.TELEPORT);
      }
   }

   private void updateStateFallback() {
      Function0 action = function;
      this.stopTask();
      if (action != null) {
         action.invoke();
      }
   }

   public final String getLabel() {
      if ((this.getEmptyTraps() || this.getRefillBait()) && FarmingMacroFeature.INSTANCE.getHandlePests()) {
         Iterable strippedLines = TabListManager.INSTANCE.getStrippedLines();
         boolean flag;
         if (strippedLines instanceof Collection && ((Collection)strippedLines).isEmpty()) {
            flag = true;
         } else {
            Iterator it = strippedLines.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               String str = (String)obj;
               if (StringsKt.trim(str).toString().startsWith("Full Traps:")) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            return "Pest Traps needs the Pest Traps widget in your tab list (/tab).";
         }
      }

      return null;
   }

   public void applyUnit(Unit unit, Function0 action) {
      this.stopIfRunning();
      queue.addAll(this.getItems());
      if (queue.isEmpty()) {
         action.invoke();
      } else {
         function = action;
         this.setRunning(true);
         enabled = false;
         NebulaChatLogger.processText(
            "Pest Traps",
            "Handling Pest Traps "
               + KotlinStdlib.joinToString(queue, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) trap -> AutoPestTrapsFeature.resolveTextForTrap((AutoPestTrapsFeature.Trap) trap)), 31)
         );
         this.handlePestTraps(AutoPestTrapsFeature.BuyOption.BUY);
      }
   }

   public static final Integer resolveTrapBait() {
      String[] strs = new String[]{"Trap Bait"};
      return SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
   }

   private void applyTrap(AutoPestTrapsFeature.Trap trap) {
      if (KotlinStdlib.durationCompare(contextPrimary.getElapsedDuration(), DurationKt.toDuration(1, DurationUnit.SECONDS)) >= 0) {
         FarmingPosition farmingPosition = (FarmingPosition)FarmingRouteStore.INSTANCE.getLookupMap().get(trap.getId());
         if (farmingPosition != null) {
            BlockPos blockPos = farmingPosition.getBlockPos();
            if (blockPos != null) {
               Vec3 vec = WorldUtils.topCenterOf(blockPos);
               if (vec != null) {
                  Vec3 vec2 = vec;
                  ArmorStand armorStand = (ArmorStand)this.getLookupMap().get(trap.getId());
                  if (armorStand == null) {
                     if (MinecraftAccessor.getPlayer().position().distanceTo(vec2) < 16.0) {
                        FarmingRouteStore.INSTANCE.applyCount(trap.getId());
                        this.applyLabel("it isn't where it was last seen anymore, go near it once so the macro finds it again.");
                        return;
                     }

                     if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                        return;
                     }

                     PathfindingEngine.handlePathfindingEngineExtra(
                        PathfindingEngine.INSTANCE,
                        SpatialTargetFactory.fromVec3(vec2),
                        PestMacroFeature.INSTANCE.getTravelConfig(),
                        new PathfindingEngine.Settings(((Runnable) AutoPestTrapsFeature::updateStateAux), ((kotlin.jvm.functions.Function1) str -> AutoPestTrapsFeature.onLabelPrimary((java.lang.String) str))),
                        null,
                        8,
                        null
                     );
                     return;
                  }

                  Vec3 vec3 = this.resolveVecForArmorStand(armorStand, 0.0);
                  Vec3 vec4 = InteractionSpotFinder.findFirstSpotDefault(InteractionSpotFinder.INSTANCE, armorStand.position(), vec3, 0.0F, 4, null);
                  if (vec4 == null) {
                     this.applyLabel("no reachable spot in front of it.");
                     return;
                  }

                  Vec3 vec5 = vec4;
                  this.handlePestTraps(AutoPestTrapsFeature.BuyOption.TRAVEL);
                  SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec5);
                  MacroTravelSettings travelConfig = PestMacroFeature.INSTANCE.getTravelConfig();
                  Runnable task = AutoPestTrapsFeature::updateStateNext;
                  PathfindingEngine.handlePathfindingEngineExtra(
                     PathfindingEngine.INSTANCE,
                     spatialTarget,
                     travelConfig,
                     new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> AutoPestTrapsFeature.onLabel((java.lang.String) str)), vec3),
                     null,
                     8,
                     null
                  );
                  return;
               }
            }
         }

         this.applyLabel("its position is unknown.");
      }
   }

   private void applyTrapPrimary(AutoPestTrapsFeature.Trap trap) {
      if (!trap.isFull() && enabled) {
         processEmptyTrapsFeature(this, null, 1, null);
      } else if (MinecraftAccessor.getInstance().gui.screen() == null || MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen) {
         int idx = PestVacuumController.INSTANCE
            .computeCount(WorldUtils.topCenterOf(((FarmingPosition)FarmingRouteStore.INSTANCE.getLookupMap().get(trap.getId())).getBlockPos()));
         if (idx > 0 && idx != PestVacuumController.INSTANCE.getCount() && !FarmingMacroFeature.INSTANCE.canHandleCount(idx)) {
            NebulaChatLogger.logText("Pest Traps", "Teleporting to Plot " + idx + " for Pest Trap #" + trap.getId());
            NebulaChatLogger.valueWithDefaults("/tptoplot " + idx, false, 2, null);
            this.handlePestTraps(AutoPestTrapsFeature.BuyOption.WAIT_TELEPORT);
         } else {
            this.handlePestTraps(AutoPestTrapsFeature.BuyOption.FIND);
         }
      }
   }

   public static final boolean isReady() {
      return !FarmingMacroFeature.INSTANCE.getHandlePests();
   }


   private void handlePestTraps(AutoPestTrapsFeature.BuyOption buyOption2) {
      if (buyOption != buyOption2) {
         NebulaChatLogger.logText("Pest Traps", buyOption + " -> " + buyOption2);
      }

      buyOption = buyOption2;
      contextPrimary.reset();
   }

   public static void processEmptyTrapsFeature(AutoPestTrapsFeature emptyTrapsFeature, String str, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = null;
      }

      emptyTrapsFeature.applyLabel(str);
   }

   public static final Integer resolveReleaseAll() {
      String[] strs = new String[]{"Release All"};
      return SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return execute;
   }


   private AutoPestTrapsFeature.Trap getTrap() {
      return (AutoPestTrapsFeature.Trap)queue.firstOrNull();
   }

   public static final boolean isReadyPrimary() {
      return !FarmingMacroFeature.INSTANCE.getHandlePests() || !INSTANCE.getRefillBait();
   }










   private boolean getRefillBait() {
      return (Boolean)refillBaitSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final Pair parseText(ArmorStand armorStand) {
      MatchResult match = PEST_MOUSE_PATTERN.matchEntire(StringsKt.trim(NebulaRuntime.parseTextSecondary(armorStand.getName().getString())).toString());
      Pair pair;
      if (match != null) {
         MatchResult match2 = match;
         pair = TuplesKt.to(Integer.parseInt((String)match2.getGroupValues().get(1)), armorStand);
      } else {
         pair = null;
      }

      return pair;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(AutoPestTrapsFeature.class, "emptyTraps", "getEmptyTraps()Z", 0),
         new PropertyReference1Impl(AutoPestTrapsFeature.class, "refillBait", "getRefillBait()Z", 0),
         new PropertyReference1Impl(AutoPestTrapsFeature.class, "baitSetting", "getBaitSetting()I", 0),
         new PropertyReference1Impl(AutoPestTrapsFeature.class, "buyAmount", "getBuyAmount()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      Double[] doubleVals = new Double[]{0.0, -0.3, 0.3};
      items = CollectionsKt.listOf(doubleVals);
      FeatureBase featureBase = INSTANCE;
      Iterable entries = PestTrapBaitType.getEntries();
      Object obj = null;
      String str = "Pest Trap Bait";
      byte byteVal = 4;
      FeatureBase featureBase2 = featureBase;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

      for (Object item : entries) {
         PestTrapBaitType pestTrapBaitType = (PestTrapBaitType)item;
         list.add(pestTrapBaitType.getLabelPrimary());
      }

      List list2 = (List)list;
      Collection collection = list2;
      baitSettingDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase2, byteVal, str, (String)obj, (String[])collection.toArray(new String[0]), ((kotlin.jvm.functions.Function0) AutoPestTrapsFeature::isReadyPrimary), null, 36, null
      );
      buyAmountDelegate = FeatureBase.numberSettingWithDefaults(
         INSTANCE,
         64,
         "Bait Buy Amount",
         "Bait bought when you run out. Needs an active Booster Cookie.",
         1,
         640,
         0,
         null,
         ((kotlin.jvm.functions.Function0) AutoPestTrapsFeature::isReadySecondary),
         null,
         352,
         null
      );
      SubTaskBase[] subTaskBases = new SubTaskBase[]{BazaarAutomationManager.INSTANCE, RotationController.INSTANCE};
      itemsPrimary = CollectionsKt.listOf(subTaskBases);
      context = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
      contextPrimary = new CooldownTimer(KotlinStdlib.durationZero());
      contextSecondary = new CooldownTimer(
         DurationKt.toDuration(450, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(250, DurationUnit.MILLISECONDS),
         null
      );
      queue = new ArrayDeque();
      itemSet = new LinkedHashSet();
      queuePrimary = new ArrayDeque();
      buyOption = AutoPestTrapsFeature.BuyOption.BUY;
   }

   private Set resolveItemSetForLabel(String str) {
      Iterable strippedLines = TabListManager.INSTANCE.getStrippedLines();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(strippedLines, 10));

      for (Object item : strippedLines) {
         String text = (String)item;
         list.add(StringsKt.trim(text).toString());
      }

      strippedLines = (List)list;
      Iterator it = strippedLines.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item2 = it.next();
            String text2 = (String)item2;
            if (!text2.startsWith(str)) {
               continue;
            }

            obj = (Set)item2;
            break;
         }

      String text3 = (String)obj;
      if (text3 != null) {
         obj = SequencesKt.toSet(
            SequencesKt.map(KotlinReflectBridge.Regex_findAll$default(MATCH_PATTERN, text3, 0, 2, null), ((kotlin.jvm.functions.Function1) match -> AutoPestTrapsFeature.parseTextAlt((kotlin.text.MatchResult) match)))
         );
      } else {
         obj = null;
      }

      if (obj == null) {
         obj = SetsKt.emptySet();
      }

      return ((java.util.Set)(obj));
   }

   public static final CharSequence resolveTextForTrap(AutoPestTrapsFeature.Trap trap) {
      return "#" + trap.getId();
   }

   public static final void updateStateExtra() {
      if (INSTANCE.isRunning() && buyOption == AutoPestTrapsFeature.BuyOption.OPEN) {
         INSTANCE.updateStateSecondary();
      }
   }

   @Subscribe
   private void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (this.isRunning()
         && buyOption == AutoPestTrapsFeature.BuyOption.WAIT_MENU
         && inventoryOpened.getInventory().getText().endsWith("Trap")) {
         AutoPestTrapsFeature.Trap trap = this.getTrap();
         if (trap != null) {
            AutoPestTrapsFeature.Trap trap2 = trap;
            queuePrimary.clear();
            if (trap2.isFull()) {
               queuePrimary.add(((kotlin.jvm.functions.Function0) AutoPestTrapsFeature::resolveReleaseAll));
            }

            if (trap2.isNoBait() && !enabled) {
               queuePrimary.add(((kotlin.jvm.functions.Function0) AutoPestTrapsFeature::getIndex));
               queuePrimary.add(((kotlin.jvm.functions.Function0) AutoPestTrapsFeature::resolveTrapBait));
            }

            contextSecondary.reset();
            this.handlePestTraps(AutoPestTrapsFeature.BuyOption.MENU);
         }
      }
   }

   private Number getBuyAmount() {
      return (Number)buyAmountDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private PestTrapBaitType getPestTrapBaitType() {
      return (PestTrapBaitType)PestTrapBaitType.getEntries().get(this.getBaitSetting());
   }

   public static final boolean isReadySecondary() {
      return !FarmingMacroFeature.INSTANCE.getHandlePests() || !INSTANCE.getRefillBait();
   }

   public static final void updateStateAux() {
      if (INSTANCE.isRunning()) {
         INSTANCE.handlePestTraps(AutoPestTrapsFeature.BuyOption.FIND);
      }
   }

   private void applyTrapSecondary(AutoPestTrapsFeature.Trap trap) {
      if (MinecraftAccessor.getInstance().gui.screen() == null || MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen) {
         if (!RotationController.INSTANCE.isRunning()) {
            ArmorStand armorStand = (ArmorStand)this.getLookupMap().get(trap.getId());
            if (armorStand == null) {
               this.applyLabel("it disappeared.");
            } else {
               ArmorStand armorStand2 = armorStand;
               PositionAim positionAim = new PositionAim(this.resolveVecForArmorStand(armorStand2, ((Number)items.get(tickCounter)).doubleValue()), 0.2);
               if (!positionAim.isAimWithinTolerance(MinecraftAccessor.getPlayer().getEyePosition(), Rotation.COMPANION.getRotationAlt())) {
                  RotationController.invokeWithDefaults(
                     RotationController.INSTANCE,
                     positionAim,
                     new AimSettings(0.5, true, false, ((Runnable) AutoPestTrapsFeature::updateStateExtra)),
                     false,
                     4,
                     null
                  );
               } else if (contextSecondary.hasElapsed(true)) {
                  InputController.INSTANCE.rightClick();
                  this.handlePestTraps(AutoPestTrapsFeature.BuyOption.WAIT_MENU);
               }
            }
         }
      }
   }

   public static final Unit onLabelPrimary(String str) {
      if (INSTANCE.isRunning()) {
         INSTANCE.applyLabel("couldn't get to it.");
      }

      return Unit.INSTANCE;
   }


   public static final boolean isReadyFallback() {
      return !FarmingMacroFeature.INSTANCE.getHandlePests();
   }

   public static final int parseTextAlt(MatchResult match) {
      return Integer.parseInt((String)match.getGroupValues().get(1));
   }

   public static final void updateStateNext() {
      if (INSTANCE.isRunning()) {
         INSTANCE.handlePestTraps(AutoPestTrapsFeature.BuyOption.OPEN);
      }
   }

   private void updateStateAlt() {
      if (!BazaarAutomationManager.INSTANCE.isRunning()) {
         Iterable iterable = queue;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               AutoPestTrapsFeature.Trap trap = (AutoPestTrapsFeature.Trap)obj;
               if (trap.isNoBait()) {
                  flag = true;
                  break;
               }
            }
         }

         boolean matched = flag;
         if (!matched || SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, this.getPestTrapBaitType().getLabel(), false, 2, null) > 0) {
            this.handlePestTraps(AutoPestTrapsFeature.BuyOption.TELEPORT);
         } else if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            NebulaChatLogger.processTextPrimary(
               "Pest Traps", "Out of " + this.getPestTrapBaitType().getLabelPrimary() + " and no Booster Cookie to buy more, skipping refills."
            );
            enabled = true;
            this.handlePestTraps(AutoPestTrapsFeature.BuyOption.TELEPORT);
         } else {
            NebulaChatLogger.processText(
               "Pest Traps", "Out of " + this.getPestTrapBaitType().getLabelPrimary() + ", buying " + this.getBuyAmount().intValue() + " from the Bazaar"
            );
            BazaarAutomationManager.INSTANCE
               .start(
                  new BazaarTarget(this.getPestTrapBaitType().getLabelPrimary(), BazaarOrderSide.BUY, this.getBuyAmount().intValue()),
                  new BazaarSettings(((Runnable) AutoPestTrapsFeature::updateState), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> AutoPestTrapsFeature.resolvePestTraps((BazaarFailureReason) bazaarFailureReason)))
               );
         }
      }
   }

   public static enum BuyOption {
      BUY,
      TELEPORT,
      WAIT_TELEPORT,
      FIND,
      TRAVEL,
      OPEN,
      WAIT_MENU,
      MENU;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class Trap {
      public final int id;
      public final boolean full;
      public final boolean noBait;

      public Trap(int id2, boolean full2, boolean noBait2) {
         this.id = id2;
         this.full = full2;
         this.noBait = noBait2;
      }

      public final int getId() {
         return this.id;
      }

      public final boolean isFull() {
         return this.full;
      }

      public final boolean isNoBait() {
         return this.noBait;
      }

      @Override
      public String toString() {
         boolean noBait2 = this.noBait;
         boolean full2 = this.full;
         int id2 = this.id;
         return "Trap(id=" + id2 + ", full=" + full2 + ", noBait=" + noBait2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.id);
         idx = idx * 31 + Boolean.hashCode(this.full);
         return idx * 31 + Boolean.hashCode(this.noBait);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AutoPestTrapsFeature.Trap)) {
            return false;
         } else {
            AutoPestTrapsFeature.Trap trap = (AutoPestTrapsFeature.Trap)other;
            if (this.id != trap.id) {
               return false;
            } else {
               return !(this.full != trap.full) && (this.noBait == trap.noBait);
            }
         }
      }
   }

   public static final class ConsumerCallback implements Function1 {
      public static final AutoPestTrapsFeature.ConsumerCallback INSTANCE = new AutoPestTrapsFeature.ConsumerCallback();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   
}
