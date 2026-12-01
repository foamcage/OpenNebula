package zip.nebula.client.feature.combat.bal;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.autonucleus.crystal.CrystalChamberDetector;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsConstants;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver;
import zip.nebula.client.feature.mining.HeatManagementTask;
import zip.nebula.client.feature.miningqol.core.StructureScannerFeature;
import zip.nebula.client.feature.slayer.VoidgloomSummonController;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
public final class BalBossFightTask extends SubTaskBase {
   public static final BalBossFightTask INSTANCE = new BalBossFightTask();
   public static final List ITEMS;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);
   public static final Regex BAL_BITS_REGEX = new Regex("^You gained \\+\\d+ Bits for killing Bal!$");
   public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(BalBossFightTask.FightPhase.WALKING);
   public static long lastTimestamp;
   public static long activeLastTimestamp;
   public static BalBossFightTask.Settings settings;
   public static CrystalChamberDetector.ChamberBox activeMagmaCubeFilter;
   public static BlockPos targetPos;
   public static boolean active;
   public static boolean currentActive;
   public static BlockPos activeTargetPos;
   public static BlockPos currentTargetPos;
   public static boolean primaryActive;
   public static boolean secondaryActive;
   public static int counter;
   public static long currentLastTimestamp;
   public static boolean cachedActive;
   public static long primaryLastTimestamp;
   public static boolean nextActive;
   public static LivingEntity livingEntity;
   public static boolean pendingActive;
   public static boolean targetActive;
   public static int activeCounter;
   public static boolean latestActive;
   public static boolean previousActive;
   public static int currentCounter;
   public static int primaryCounter;
   public static long secondaryLastTimestamp;
   public static Function0 actionCallback;
   public static long cachedLastTimestamp;
   public static long nextLastTimestamp;
   public static Vec3 targetPosition;
   public static RotationHandle rotationHandle;
   public static int secondaryCounter;
   public static long pendingLastTimestamp;

   private void handleBlockPos(BlockPos pos, double doubleVal) {
      primaryActive = true;
      long val = TIMEOUT_DURATION;
      WalkSettings walkSettings = new WalkSettings(PathfindingEngine.SneakPolicy.NEAR_END);
      Runnable task = BalBossFightTask::updateBossFightDirect;
      PathfindingEngine.Settings settings2 = new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> BalBossFightTask.handleText((java.lang.String) str)), doubleVal, val, walkSettings);
      MacroTravelSettings macroTravelSettings = settings != null ? settings.getTravel() : null;
      boolean flag;
      if (activeMagmaCubeFilter != null) {
         CrystalChamberDetector.ChamberBox chamberBox = activeMagmaCubeFilter;
         flag = INSTANCE.canBox(chamberBox);
      } else {
         flag = false;
      }

      MacroTravelSettings macroTravelSettings2 = !flag ? macroTravelSettings : null;
      if (macroTravelSettings2 != null) {
         PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos), macroTravelSettings2, settings2, null, 8, null);
      } else {
         PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos), null, settings2, null, 10, null);
      }
   }

   public static final String formatText(ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            String str = NebulaRuntime.parseTextSecondary(text);
            if (str != null) {
               return StringsKt.trim(str).toString();
            }
         }
      }

      return null;
   }

   public void handleResult(Unit unit, BalBossFightTask.Settings settings2) {
      this.stopTask();
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Inventory inventory = player.getInventory();
         if (inventory != null) {
            ItemStack itemStack = inventory.getItem(settings2.getShortbowSlot());
            if (itemStack != null) {
               ItemStack stack = itemStack;
               if (!ShortbowEtherwarpSolver.COMPANION.isShortbow(stack)) {
                  Function1 failCallback = settings2.getFailCallback();
                  if (failCallback != null) {
                     failCallback.invoke("Put a shortbow in slot " + (settings2.getShortbowSlot() + 1) + ".");
                  }

                  return;
               }

               settings = settings2;
               this.setRunning(true);
               this.handleFightPhase(BalBossFightTask.FightPhase.WALKING);
               return;
            }
         }
      }
   }

   @Override
   public void stopTask() {
      super.stopTask();
      this.updateBossFightCached();
      if (primaryActive) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      if (secondaryActive) {
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null);
      }

      secondaryActive = false;
      if (currentActive) {
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 111, null);
      }

      currentActive = false;
      active = false;
      if (settings != null) {
         BalBossFightTask.Settings settings2 = settings;
         HotbarSlotStack.INSTANCE.applyText(settings2.getOwner());
      }

      if (rotationHandle != null) {
         rotationHandle.processTarget();
      }

      rotationHandle = null;
      settings = null;
      this.setRunning(false);
      activeMagmaCubeFilter = null;
      targetPos = null;
      currentTargetPos = null;
      primaryActive = false;
      counter = 0;
      primaryCounter = 0;
      cachedActive = false;
      primaryLastTimestamp = 0L;
      nextActive = false;
      livingEntity = null;
      pendingActive = false;
      targetActive = false;
      activeCounter = 0;
      actionCallback = null;
      lastTimestamp = 0L;
      this.handleFightPhase(BalBossFightTask.FightPhase.WALKING);
   }

   public static final boolean canBalBossFightTask(BalBossFightTask balBossFightTask, ArmorStand armorStand) {
      return balBossFightTask.canArmorStand(armorStand);
   }

   public static final void handleBalBossFightTask(BalBossFightTask balBossFightTask, String str) {
      balBossFightTask.handleTextNow(str);
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleResult((Unit)obj, (BalBossFightTask.Settings)obj2);
   }

   @Override
   public List getActiveListeners() {
      return ITEMS;
   }

   private boolean hasSettings(BalBossFightTask.Settings settings2) {
      ArrowQuiverRefillTask.Settings arrows = settings2.getArrows();
      if (arrows != null) {
         ArrowQuiverRefillTask.Settings settings3 = arrows;
         int shortbowSlot = settings2.getShortbowSlot();
         kotlin.jvm.functions.Function1 failRef = ((kotlin.jvm.functions.Function1) obj -> { BalBossFightTask.handleBalBossFightTask((BalBossFightTask)INSTANCE, ((String)obj)); return kotlin.Unit.INSTANCE; });
         ArrowQuiverRefillTask.INSTANCE.canHandleSettings(ArrowQuiverRefillTask.Settings.copyWithDefaults(settings3, null, null, (Function1)failRef, shortbowSlot, false, 19, null));
      }

      HeatManagementTask.Settings heat = settings2.getHeat();
      if (heat != null) {
         HeatManagementTask.Settings settings4 = heat;
         if (HeatManagementTask.INSTANCE.canHandleCount(settings4.getHeatThreshold())) {
            HeatManagementTask.INSTANCE.executeNativeUnit(Unit.INSTANCE, settings4);
         }
      }

      if (!ArrowQuiverRefillTask.INSTANCE.isRunning() && !HeatManagementTask.INSTANCE.isRunning()) {
         return false;
      } else {
         this.handleFightPhase(BalBossFightTask.FightPhase.COOLING);
         return true;
      }
   }

   public final String getText() {
      String text = null;
      String text2 = null;
      Object player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return this.getFightPhase().name();
      } else {
         LocalPlayer player2;
         label77: {
            player2 = ((LocalPlayer) player);
            if (activeMagmaCubeFilter != null) {
               CrystalChamberDetector.ChamberBox chamberBox = activeMagmaCubeFilter;
               String text3 = chamberBox.getCrystal().toShortString();
               int top = chamberBox.getTop();
               Float amount;
               if (targetPos != null) {
                  BlockPos pos = targetPos;
                  int idx = top;
                  String text4 = text3;
                  Float horizDist = (float)WorldUtils.horizontalDistance(player2.position(), Vec3.atBottomCenterOf(pos));
                  text3 = text4;
                  top = idx;
                  amount = horizDist;
               } else {
                  amount = null;
               }

               String text5 = targetPos != null ? targetPos.toShortString() : null;
               float y = (float)player2.getY();
               String text6 = text5;
               Float amount2 = amount;
               int index = top;
               String text7 = text3;
               text = "box " + text7 + " top y " + index + ", " + amount2 + " sideways from the spot " + text6 + ", feet " + y;
               if ("box " + text7 + " top y " + index + ", " + amount2 + " sideways from the spot " + text6 + ", feet " + y != null) {
                  break label77;
               }
            }

            text = "no box (anchor " + (currentTargetPos != null ? currentTargetPos.toShortString() : null) + ")";
         }

         String text8;
         label67: {
            text8 = text;
            if (livingEntity != null) {
               LivingEntity livingEntity2 = livingEntity;
               int id = livingEntity2.getId();
               String text9 = livingEntity2.blockPosition().toShortString();
               boolean isAlive = livingEntity2.isAlive();
               float health = livingEntity2.getHealth();
               String text10 = text9;
               int index2 = id;
               text2 = "#" + index2 + " at " + text10 + " " + health + "hp alive " + isAlive;
               if ("#" + index2 + " at " + text10 + " " + health + "hp alive " + isAlive != null) {
                  break label67;
               }
            }

            text2 = "none";
         }

         String text11 = text2;
         long nowMs = System.currentTimeMillis();
         Function1 callback = number -> BalBossFightTask.formatNever(nowMs, ((java.lang.Number) number).longValue());
         AABB bounds = WorldUtils.cubeAround(player2.position(), 48.0);
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         Object text12 = KotlinReflectBridge.SequencesKt_joinToString$default(
            SequencesKt.filter(SequencesKt.filter(sequence, BalBossFightTask.ActiveArmorStandFilter.INSTANCE), ((kotlin.jvm.functions.Function1) (_a0) -> BalBossFightTask.canBalBossFightTask((BalBossFightTask)(this), ((ArmorStand) _a0)))),
            null,
            null,
            null,
            0,
            null,
            ((kotlin.jvm.functions.Function1) armorStand -> BalBossFightTask.formatCharSequence((ArmorStand) armorStand)),
            31,
            null
         );
         if (((CharSequence) text12).length() == 0) {
            player = (("none"));
         } else {
            player = ((text12));
         }

         Object text13 = (player);
         Sequence sequence2 = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         Sequence sequence3 = SequencesKt.filter(sequence2, BalBossFightTask.MagmaCubeFilter.INSTANCE);
         Object text14 = KotlinReflectBridge.SequencesKt_joinToString$default(
            SequencesKt.take(SequencesKt.sortedWith(sequence3, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         MagmaCube cmpMagmaCube = (MagmaCube)_cmpB1;
         Comparable cmpSize = cmpMagmaCube.getSize();
         cmpMagmaCube = (MagmaCube)_cmpA1;
         Comparable cmpComparable = cmpSize;
         return ComparisonsKt.compareValues(cmpComparable, cmpMagmaCube.getSize());
      })), 3),
            null,
            null,
            null,
            0,
            null,
            ((kotlin.jvm.functions.Function1) magmaCube -> BalBossFightTask.formatCharSequenceAlt((MagmaCube) magmaCube)),
            31,
            null
         );
         if (((CharSequence) text14).length() == 0) {
            player = (("none"));
         } else {
            player = ((text14));
         }

         Object text15 = (player);
         String text16;
         if (livingEntity != null) {
            LivingEntity livingEntity3 = livingEntity;
            AABB bounds2 = livingEntity3.getBoundingBox().inflate(4.0);
            Sequence sequence4 = MobHeadTextureUtil.resolveSequenceForBounds(bounds2);
            text16 = KotlinReflectBridge.SequencesKt_joinToString$default(
               SequencesKt.take(
                  SequencesKt.filter(
                     SequencesKt.mapNotNull(SequencesKt.filter(sequence4, BalBossFightTask.ArmorStandFilter.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> BalBossFightTask.formatText((ArmorStand) armorStand))),
                     ((kotlin.jvm.functions.Function1) str -> BalBossFightTask.findBestText((java.lang.String) str))
                  ),
                  3
               ),
               null,
               null,
               null,
               0,
               null,
               null,
               63,
               null
            );
         } else {
            text16 = null;
         }

         String text17 = text16;
         BalBossFightTask.FightPhase fightPhase = this.getFightPhase();
         boolean matched = cachedActive;
         Object obj = callback.invoke(primaryLastTimestamp);
         Object item = callback.invoke(cachedLastTimestamp);
         Object item2 = callback.invoke(nextLastTimestamp);
         Object item3 = callback.invoke(currentLastTimestamp);
         boolean matched2 = pendingActive;
         boolean matched3 = targetActive;
         boolean matched4 = primaryActive;
         boolean isRunning = FireVeilController.INSTANCE.isRunning();
         boolean isRunning2 = ArrowQuiverRefillTask.INSTANCE.isRunning();
         boolean isRunning3 = HeatManagementTask.INSTANCE.isRunning();
         boolean matched5 = isRunning2;
         boolean matched6 = isRunning;
         boolean matched7 = matched4;
         boolean matched8 = matched3;
         boolean matched9 = matched2;
         Object item4 = item3;
         Object item5 = item2;
         Object item6 = item;
         Object item7 = obj;
         boolean matched10 = matched;
         return fightPhase
            + ", "
            + text8
            + ", tags "
            + text13
            + ", biggest cubes "
            + text15
            + ", fought "
            + text11
            + ", hit "
            + matched10
            + ", hurt "
            + item7
            + ", damage shown ["
            + text17
            + "], defeated "
            + item6
            + ", spawned "
            + item5
            + ", waiting "
            + item4
            + ", knocked off "
            + matched9
            + ", recovered "
            + matched8
            + ", walking "
            + matched7
            + ", combat "
            + matched6
            + ", arrows refill "
            + matched5
            + ", heat "
            + isRunning3;
      }
   }

   public final long getActiveLastTimestamp() {
      return activeLastTimestamp;
   }

   private void updateBossFight() {
      BlockPos pos = targetPos;
      if (pos != null && this.canBlockPos(pos) && !Objects.equals(MinecraftAccessor.getPlayer().blockPosition(), pos)) {
         NebulaChatLogger.logText("Bal", "Someone stands on " + pos.toShortString() + ", picking another block");
         if (primaryActive) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         }

         primaryActive = false;
         targetPos = null;
      }

      if (!primaryActive) {
         if (activeMagmaCubeFilter == null) {
            this.updateBossFightInternal();
         } else {
            CrystalChamberDetector.ChamberBox chamberBox = activeMagmaCubeFilter;
            BlockPos pos2 = targetPos;
            if (targetPos == null) {
               pos2 = this.resolveBlockPos(chamberBox);
               if (pos2 == null) {
                  this.handleTextNow("No free block on top of the Topaz pedestal to shoot Bal from.");
                  return;
               }
            }

            BlockPos pos3 = pos2;
            if (this.canBox(chamberBox) && Objects.equals(MinecraftAccessor.getPlayer().blockPosition(), pos3)) {
               if (lastTimestamp != 0L) {
                  this.updateBossFightSafe();
               } else {
                  this.updateBossFightNow();
               }
            } else {
               this.handleBlockPos(pos3, 0.3);
            }
         }
      }
   }

   public final boolean shouldBossFight() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         BlockPos pos = player.blockPosition();
         if (pos != null) {
            CrystalChamberDetector.ChamberBox chamberBox = CrystalChamberDetector.INSTANCE.findNearestChamber(pos, 16);
            if (chamberBox == null) {
               return false;
            }

            CrystalChamberDetector.ChamberBox chamberBox2 = chamberBox;
            return this.canBox(chamberBox2);
         }
      }

      return false;
   }

   private void updateBossFightNow() {
      if (settings != null) {
         BalBossFightTask.Settings settings2 = settings;
         if (!this.hasSettings(settings2)) {
            this.updateBossFightSafe();
         }
      }
   }

   public final int getBossFight() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         AABB bounds = WorldUtils.cubeAround(player2.position(), 48.0);
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         Iterator it = SequencesKt.filter(SequencesKt.filter(sequence, BalBossFightTask.CurrentMagmaCubeFilter.INSTANCE), ((kotlin.jvm.functions.Function1) magmaCube -> BalBossFightTask.canMagmaCube((MagmaCube) magmaCube))).iterator();
         Comparable comparable;
         if (!it.hasNext()) {
            comparable = null;
         } else {
            MagmaCube magmaCube2 = (MagmaCube)it.next();
            Comparable size = magmaCube2.getSize();

            while (it.hasNext()) {
               MagmaCube magmaCube3 = (MagmaCube)it.next();
               Comparable size2 = magmaCube3.getSize();
               if (size.compareTo(size2) < 0) {
                  size = size2;
               }
            }

            comparable = size;
         }

         Integer intVal = (Integer)comparable;
         if ((Integer)comparable != null) {
            return intVal;
         }
      }

      return 0;
   }

   public static final void handleBalBossFightTask(BalBossFightTask balBossFightTask) {
      balBossFightTask.updateBossFightSafe();
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      latestActive = false;
   }

   public static final CharSequence formatCharSequence(ArmorStand armorStand) {
      String str = armorStand.blockPosition().toShortString();
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            String text2 = NebulaRuntime.parseTextSecondary(text);
            if (text2 != null) {
               return str + " \"" + StringsKt.trim(text2).toString() + "\"";
            }
         }
      }

      return str + " \"" + null + "\"";
   }

   private boolean hasBossFight() {
      boolean flag;
      if (activeMagmaCubeFilter != null) {
         CrystalChamberDetector.ChamberBox chamberBox = activeMagmaCubeFilter;
         flag = !INSTANCE.canBox(chamberBox);
      } else {
         flag = false;
      }

      return flag;
   }

   private void updateBossFightSafe() {
      this.handleFightPhase(BalBossFightTask.FightPhase.WAITING);
      rotationHandle = null;
      currentLastTimestamp = System.currentTimeMillis();
      lastTimestamp = 0L;
   }

   public final Long getBossFightNow() {
      Long val = 27000L - (System.currentTimeMillis() - nextLastTimestamp);
      long val2 = val.longValue();
      return val2 > 0L && nextLastTimestamp > cachedLastTimestamp ? val : null;
   }

   public static final boolean canBossFight(boolean flag) {
      return flag;
   }

   public static final boolean canMagmaCube(MagmaCube magmaCube) {
      return magmaCube.isAlive();
   }

   private boolean canBox(CrystalChamberDetector.ChamberBox chamberBox) {
      return MinecraftAccessor.getPlayer().getY() >= (double)chamberBox.getTop() + 0.5
         && chamberBox.getBounds()
            .inflate(0.3, 0.0, 0.3)
            .contains(MinecraftAccessor.getPlayer().getX(), (double)chamberBox.getTop() + 0.5, MinecraftAccessor.getPlayer().getZ());
   }

   private Vec3 collectPosition(LivingEntity livingEntity2) {
      return livingEntity2.position().add(0.0, 0.5, 0.0);
   }

   public static final Unit handleBal(BalBossFightTask.Settings settings2) {
      if (!cachedActive) {
         NebulaChatLogger.logText("Bal", "Bal died without our hits, waiting for the next one");
         livingEntity = null;
         INSTANCE.updateBossFightNow();
      } else {
         activeLastTimestamp = System.currentTimeMillis() - lastTimestamp;
         Runnable callback = settings2.getCallback();
         INSTANCE.stopTask();
         if (callback != null) {
            callback.run();
         }
      }

      return Unit.INSTANCE;
   }

   public static final void handleBalBossFightTaskNow(BalBossFightTask balBossFightTask) {
      balBossFightTask.updateBossFightActive();
   }

   private Vec3 resolvePosition(CrystalChamberDetector.ChamberBox chamberBox) {
      Vec3 vec = targetPosition;
      if (targetPosition == null) {
         vec = Vec3.atCenterOf(chamberBox.getCrystal().south(16));
      }

      return vec;
   }

   private void handleSettings(BalBossFightTask.Settings settings2) {
      this.updateBossFightCached();
      HotbarSlotStack.INSTANCE.processCount(settings2.getShortbowSlot(), settings2.getOwner());
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      MatchResult match = this.getFightPhase() == BalBossFightTask.FightPhase.CLOAKING && previousActive
         ? VoidgloomSummonController.INSTANCE.getMATCH_PATTERN().matchEntire(str)
         : null;
      if (str.contains("Creeper Veil Activated!")) {
         latestActive = true;
      } else if (str.contains("Creeper Veil De-activated!")) {
         latestActive = false;
         secondaryLastTimestamp = System.currentTimeMillis() + 10000L;
      } else if (match != null) {
         secondaryLastTimestamp = System.currentTimeMillis() + Long.parseLong((String)match.getGroupValues().get(1)) * (long)1000;
         currentCounter = 3;
         primaryCounter = counter;
      } else if (BAL_BITS_REGEX.matches(str) || Objects.equals(str, "The boss looks weak and tired and retreats into the lava...")) {
         cachedLastTimestamp = System.currentTimeMillis();
         NebulaChatLogger.logText("Bal", "Bal defeated (hit this fight: " + cachedActive + ")");
         if (this.isRunning()) {
            this.updateBossFightActive();
         }
      } else if (Objects.equals(str, "The ground starts to shake and the lava bubbles...")) {
         nextLastTimestamp = System.currentTimeMillis();
         cachedActive = false;
         if (this.isRunning()) {
            currentLastTimestamp = nextLastTimestamp;
         }
      }
   }

   public static final CharSequence formatCharSequenceAlt(MagmaCube magmaCube) {
      int id = magmaCube.getId();
      int size = magmaCube.getSize();
      String str = magmaCube.blockPosition().toShortString();
      boolean isAlive = magmaCube.isAlive();
      String text = str;
      int idx = size;
      int index = id;
      return "#" + index + " size " + idx + " at " + text + " alive " + isAlive;
   }

   public final BalBossFightTask.FightPhase getFightPhase() {
      androidx.compose.runtime.State state = mutableState;
      return (BalBossFightTask.FightPhase)state.getValue();
   }

   public static final void updateBossFightDirect() {
      primaryActive = false;
   }

   public static final boolean canBossFightNow(boolean flag) {
      return !flag;
   }

   private void handleSettingsNow(BalBossFightTask.Settings settings2) {
      this.handleFightPhase(BalBossFightTask.FightPhase.SHOOTING);
      HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, settings2.getShortbowSlot(), settings2.getOwner(), null, 4, null);
   }

   public static final Unit handleSettingsSafe(BalBossFightTask.Settings settings2) {
      INSTANCE.handleSettingsNow(settings2);
      return Unit.INSTANCE;
   }

   private boolean canSettings(BalBossFightTask.Settings settings2) {
      return settings2.isWitherCloak() && !latestActive && System.currentTimeMillis() >= secondaryLastTimestamp;
   }

   private boolean collectBox(CrystalChamberDetector.ChamberBox chamberBox, Vec3 vec, double doubleVal, Vec3 vec2) {
      return !chamberBox.getBounds().clip(vec.add(0.0, 1.27 + doubleVal, 0.0), vec2).isPresent();
   }

   public static final boolean shouldBossFightNow() {
      return true;
   }

   private void handleLivingEntity(LivingEntity livingEntity2, BalBossFightTask.Settings settings2) {
      if (livingEntity2 != livingEntity) {
         cachedActive = false;
      }

      if (rotationHandle != null) {
         rotationHandle.processTarget();
      }

      rotationHandle = null;
      String str = livingEntity2.getType().toShortString();
      int id = livingEntity2.getId();
      Integer intVal = livingEntity2 instanceof MagmaCube ? (livingEntity2 instanceof MagmaCube ? (MagmaCube)livingEntity2 : null).getSize() : null;
      String text = livingEntity2.blockPosition().toShortString();
      Integer intVal2 = intVal;
      int idx = id;
      String text2 = str;
      NebulaChatLogger.logText("Bal", "Fighting " + text2 + " #" + idx + " size " + intVal2 + " at " + text);
      livingEntity = livingEntity2;
      lastTimestamp = System.currentTimeMillis();
      primaryLastTimestamp = 0L;
      nextActive = false;
      if (this.canSettings(settings2)) {
         this.handleSettings(true, settings2, ((kotlin.jvm.functions.Function0) () -> BalBossFightTask.handleSettingsFast(settings2)));
      } else {
         this.handleSettingsNow(settings2);
      }
   }

   public static final void updateBossFightFast() {
      cachedActive = true;
   }

   static {
      SubTaskBase[] subTaskBases = new SubTaskBase[]{ArrowQuiverRefillTask.INSTANCE, HeatManagementTask.INSTANCE};
      ITEMS = CollectionsKt.listOf(subTaskBases);
   }

   public static final boolean findBestText(String str) {
      Character character = StringsKt.firstOrNull(str);
      return (character != null) && (Character.isDigit(character));
   }

   public static final Unit handleText(String str) {
      primaryActive = false;
      INSTANCE.handleTextNow("Couldn't walk there: " + str);
      return Unit.INSTANCE;
   }

   private void handleLivingEntityNow(LivingEntity livingEntity2, BalBossFightTask.Settings settings2) {
      boolean flag = Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem()), "TERMINATOR");
      CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(livingEntity2);
      BowWeaponHandler.AimBodyPart FEET = BowWeaponHandler.AimBodyPart.FEET;
      FireVeilController.INSTANCE.executeFireVeilCycle(
         combatTarget,
         new FireVeilController.CombatSettings(new BowWeaponHandler(
               new BowWeaponHandler.BowWeaponSettings(
                  0.0,
                  0.0,
                  ((kotlin.jvm.functions.Function0) () -> BalBossFightTask.canBossFightNow(flag)),
                  false,
                  ((kotlin.jvm.functions.Function0) () -> BalBossFightTask.canBossFight(flag)),
                  FEET,
                  false,
                  false,
                  false,
                  false,
                  ((kotlin.jvm.functions.Function0) BalBossFightTask::shouldBossFightNow),
                  false,
                  971,
                  null
               )
            ), true, ((Runnable) BalBossFightTask::updateBossFightFast), ((Runnable) () -> BalBossFightTask.handleBalBossFightTaskNow(this)))
      );
   }

   private void handleTextNow(String str) {
      Function1 callback = settings != null ? settings.getFailCallback() : null;
      this.stopTask();
      if (callback != null) {
         callback.invoke(str);
      }
   }

   private void updateBossFightCached() {
      if (FireVeilController.INSTANCE.isRunning()) {
         CombatTarget fb = FireVeilController.INSTANCE.getFB();
         if ((fb != null ? fb.getTargetEntity() : null) == livingEntity) {
            FireVeilController.INSTANCE.stopTask();
         }
      }
   }

   private void handleFightPhase(BalBossFightTask.FightPhase fightPhase) {
      MutableState state = mutableState;
      state.setValue(fightPhase);
   }

   private void updateBossFightActive() {
      if (settings != null) {
         BalBossFightTask.Settings settings2 = settings;
         if (this.getFightPhase() == BalBossFightTask.FightPhase.SHOOTING
            || this.getFightPhase() == BalBossFightTask.FightPhase.WAITING
            || this.getFightPhase() == BalBossFightTask.FightPhase.CLOAKING) {
            if (this.getFightPhase() == BalBossFightTask.FightPhase.SHOOTING) {
               this.handleSettings(settings2);
            }

            this.dispatchSettings(settings2, ((kotlin.jvm.functions.Function0) () -> BalBossFightTask.handleBal(settings2)));
         }
      }
   }

   private void handleSettingsDirect(BalBossFightTask.Settings settings2) {
      if (this.hasBossFight()) {
         this.updateBossFightNext();
      } else {
         LivingEntity livingEntity2 = this.resolveLivingEntity();
         if (livingEntity2 != null) {
            this.handleLivingEntity(livingEntity2, settings2);
         } else if (settings2.isEndOnSink() && cachedActive) {
            this.updateBossFightActive();
         } else if (activeMagmaCubeFilter != null) {
            CrystalChamberDetector.ChamberBox chamberBox = activeMagmaCubeFilter;
            if (rotationHandle == null) {
               Vec3 vec = this.resolvePosition(chamberBox)
                  .add(Random.Default.nextDouble(-4.0, 4.0), 3.0 + Random.Default.nextDouble(4.0), Random.Default.nextDouble(-4.0, 4.0));
               rotationHandle = RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new PositionAim(vec, 1.0),
                  new AimSettings(false),
                  false,
                  4,
                  null
               );
            }

            if (counter % 20 != 0 || !this.hasSettings(settings2)) {
               long val = currentLastTimestamp == nextLastTimestamp ? 30000L : 90000L;
               if (System.currentTimeMillis() - currentLastTimestamp >= val) {
                  if (targetActive) {
                     this.handleTextNow("Bal isn't respawning.");
                  } else {
                     targetActive = true;
                     NebulaChatLogger.processTextPrimary("Bal", "Bal hasn't spawned for " + val / (long)1000 + "s, warping out of Khazad-d\u00fbm to reset it.");
                     this.handleFightPhase(BalBossFightTask.FightPhase.RECOVERING);
                  }
               }
            }
         }
      }
   }

   public static final Unit handleSettingsFast(BalBossFightTask.Settings settings2) {
      INSTANCE.handleSettingsNow(settings2);
      return Unit.INSTANCE;
   }

   private void updateBossFightNext() {
      if (settings != null) {
         BalBossFightTask.Settings settings2 = settings;
         if (pendingActive) {
            this.handleTextNow("Knocked off the Topaz pedestal.");
         } else {
            pendingActive = true;
            this.handleSettings(settings2);
            this.handleFightPhase(BalBossFightTask.FightPhase.WALKING);
         }
      }
   }

   public static final String formatNever(long longVal, long longVal2) {
      return longVal2 == 0L ? "never" : (longVal - longVal2) / (long)1000 + "s ago";
   }

   public static final boolean canMagmaCubeNow(MagmaCube magmaCube) {
      return magmaCube.isAlive();
   }

   private boolean canBlockPos(BlockPos pos) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 vec = Vec3.atBottomCenterOf(pos);
      Iterable iterable = MinecraftAccessor.getLevel().players();
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)obj;
            if (abstractClientPlayer != player
               && abstractClientPlayer.isAlive()
               && !abstractClientPlayer.isSpectator()
               && Math.abs(abstractClientPlayer.getY() - vec.y) < 1.5
               && WorldUtils.horizontalDistance(abstractClientPlayer.position(), vec) < 0.8) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   private void updateBossFightFallback() {
      if (settings != null) {
         BalBossFightTask.Settings settings2 = settings;
         Integer witherCloak = VoidgloomSummonController.INSTANCE.getWitherCloak();
         boolean flag = currentCounter >= 3 && counter >= primaryCounter;
         if (latestActive != previousActive && witherCloak != null && !flag) {
            if (counter >= primaryCounter
               && currentCounter < 3
               && HotbarSlotStack.INSTANCE.isState()
               && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == witherCloak) {
               int idx = currentCounter++;
               primaryCounter = counter + 20;
               NebulaChatLogger.logText("Bal", "Creeper Veil click " + currentCounter + ", turning it " + (previousActive ? "on" : "off"));
               InputController.INSTANCE.rightClick();
            }
         } else {
            if (latestActive != previousActive) {
               NebulaChatLogger.logText("Bal", "Creeper Veil stays " + (latestActive ? "on" : "off") + " after " + currentCounter + " clicks");
               if (previousActive) {
                  secondaryLastTimestamp = Math.max(secondaryLastTimestamp, System.currentTimeMillis() + 10000L);
               }
            }

            HotbarSlotStack.INSTANCE.applyText(settings2.getOwner() + " Veil");
            Function0 action = actionCallback;
            actionCallback = null;
            if (action != null) {
               action.invoke();
            }
         }
      }
   }

   private void updateBossFightInternal() {
      if (counter % 20 == 1) {
         LivingEntity livingEntity2 = this.resolveLivingEntity();
         BlockPos pos = livingEntity2 != null ? livingEntity2.blockPosition() : null;
         BlockPos pos2 = StructureScannerFeature.INSTANCE.resolveBlockPos("Khazad-d\u00fbm");
         BlockPos[] posArr = new BlockPos[]{MinecraftAccessor.getPlayer().blockPosition(), pos, pos2};

         for (BlockPos pos3 : CollectionsKt.listOfNotNull(posArr)) {
            activeMagmaCubeFilter = CrystalChamberDetector.INSTANCE.findNearestChamber(pos3, 16);
            if (activeMagmaCubeFilter != null) {
               NebulaChatLogger.logText(
                  "Bal", "Topaz pedestal at " + activeMagmaCubeFilter.getCrystal().toShortString() + " (searched around " + pos3.toShortString() + ")"
               );
               return;
            }
         }

         BlockPos pos4 = pos;
         if (pos == null) {
            pos4 = pos2;
            if (pos2 == null) {
               pos4 = currentTargetPos;
            }
         }

         currentTargetPos = pos4;
         if (currentTargetPos == null) {
            this.handleTextNow("Khazad-d\u00fbm's position isn't known. Turn on the Structure Scanner or get close to Bal.");
         } else {
            BlockPos pos5 = currentTargetPos;
            if (MinecraftAccessor.getPlayer().blockPosition().closerThan(pos5, 4.0)) {
               this.handleTextNow("No Topaz pedestal near Khazad-d\u00fbm.");
            } else {
               this.handleBlockPos(pos5, 3.0);
            }
         }
      }
   }

   private void handleSettingsCached(BalBossFightTask.Settings settings2) {
      LivingEntity livingEntity2 = livingEntity;
      if (livingEntity2 instanceof MagmaCube) {
         MagmaCube magmaCube = (livingEntity2 instanceof MagmaCube ? (MagmaCube)livingEntity2 : null);
         long nowMs = System.currentTimeMillis();
         if (magmaCube.hurtTime > 0) {
            if (primaryLastTimestamp == 0L) {
               NebulaChatLogger.logText("Bal", "Bal flashed from a hit " + (nowMs - lastTimestamp) / (long)1000 + "s into the fight");
            }

            primaryLastTimestamp = nowMs;
         } else if (primaryLastTimestamp == 0L && cachedActive && !nextActive && nowMs - lastTimestamp > 5000L) {
            nextActive = true;
            String text = this.getText();
            LocalPlayer player = MinecraftAccessor.getPlayer();
            Vec3 vec = player != null ? player.getEyePosition() : null;
            LocalPlayer player2 = MinecraftAccessor.getPlayer();
            Float amount = player2 != null ? player2.getYRot() : null;
            LocalPlayer player3 = MinecraftAccessor.getPlayer();
            Float amount2 = player3 != null ? player3.getXRot() : null;
            AABB boundingBox = magmaCube.getBoundingBox();
            Float amount3 = amount2;
            Float amount4 = amount;
            Vec3 vec2 = vec;
            String str = text;
            NebulaChatLogger.logText(
               "Bal", "Firing without a hurt flash: " + str + ", eye " + vec2 + ", view " + amount4 + " " + amount3 + ", Bal's box " + boundingBox
            );
         }

         if (magmaCube.getSize() < secondaryCounter) {
            int idx = secondaryCounter;
            int size = magmaCube.getSize();
            String text2 = magmaCube.blockPosition().toShortString();
            boolean flag = cachedActive;
            String text3 = text2;
            int index = size;
            int index2 = idx;
            NebulaChatLogger.logText("Bal", "Bal shrinks (size " + index2 + " to " + index + ") at " + text3 + ": defeated, hit this fight: " + flag);
            cachedLastTimestamp = nowMs;
            this.updateBossFightActive();
         } else {
            secondaryCounter = magmaCube.getSize();
            if (magmaCube.isAlive() && magmaCube.getSize() >= 10) {
               if (this.canSettings(settings2)) {
                  this.handleSettings(settings2);
                  this.handleSettings(true, settings2, ((kotlin.jvm.functions.Function0) () -> BalBossFightTask.handleSettingsSafe(settings2)));
               } else {
                  if (FireVeilController.INSTANCE.isRunning()) {
                     CombatTarget fb = FireVeilController.INSTANCE.getFB();
                     if ((fb != null ? fb.getTargetEntity() : null) == magmaCube) {
                        if (counter % 20 == 0) {
                           if (activeMagmaCubeFilter == null) {
                              return;
                           }

                           CrystalChamberDetector.ChamberBox chamberBox = activeMagmaCubeFilter;
                           if (targetPos == null) {
                              return;
                           }

                           BlockPos pos = targetPos;
                           boolean matched = this.collectBox(chamberBox, Vec3.atBottomCenterOf(pos), 0.0, this.collectPosition(magmaCube));
                           if (active == matched) {
                              NebulaChatLogger.logText(
                                 "Bal", matched ? "Bal is in sight standing, no more jumping" : "The box's edge is in the way standing, jumping while shooting"
                              );
                           }

                           active = !matched;
                        }

                        return;
                     }
                  }

                  if (HotbarSlotStack.INSTANCE.isState() && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == settings2.getShortbowSlot()) {
                     this.handleLivingEntityNow(magmaCube, settings2);
                  }
               }
            } else {
               NebulaChatLogger.logText("Bal", "Bal sank (size " + magmaCube.getSize() + "), waiting for it to rise");
               this.handleSettings(settings2);
               this.dispatchSettings(settings2, ((kotlin.jvm.functions.Function0) () -> { BalBossFightTask.handleBalBossFightTask((BalBossFightTask)(this)); return kotlin.Unit.INSTANCE; }));
            }
         }
      }
   }

   private void dispatchSettings(BalBossFightTask.Settings settings2, Function0 action) {
      if (!latestActive && this.getFightPhase() != BalBossFightTask.FightPhase.CLOAKING) {
         action.invoke();
      } else {
         this.handleSettings(false, settings2, action);
      }
   }

   private void handleSettings(boolean flag, BalBossFightTask.Settings settings2, Function0 action) {
      previousActive = flag;
      currentCounter = 0;
      actionCallback = action;
      this.handleFightPhase(BalBossFightTask.FightPhase.CLOAKING);
      Integer witherCloak = VoidgloomSummonController.INSTANCE.getWitherCloak();
      if (witherCloak != null) {
         int idx = witherCloak.intValue();
         HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, settings2.getOwner() + " Veil", null, 4, null);
      }
   }

   private BlockPos resolveBlockPos(CrystalChamberDetector.ChamberBox chamberBox) {
      Iterable barriers = chamberBox.getBarriers();
      Collection list = new ArrayList();

      for (Object item : barriers) {
         BlockPos pos = (BlockPos)item;
         if (pos.getY() == chamberBox.getTop()) {
            list.add(item);
         }
      }

      barriers = (List)list;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(barriers, 10));

      for (Object item2 : barriers) {
         BlockPos pos2 = (BlockPos)item2;
         list.add(pos2.above());
      }

      List list2 = (List)list;
      Iterable iterable = list2;
      Collection list3 = new ArrayList();

      for (Object item3 : iterable) {
         BlockPos pos3 = (BlockPos)item3;
         if (!INSTANCE.canBlockPos(pos3)) {
            list3.add(item3);
         }
      }

      List list4 = (List)list3;
      Iterable iterable2 = list4;
      Collection list5 = new ArrayList();

      for (Object item4 : iterable2) {
         BlockPos pos4 = (BlockPos)item4;
         if (!Objects.equals(pos4, activeTargetPos)) {
            list5.add(item4);
         }
      }

      BlockPos pos5 = (BlockPos)CollectionsKt.randomOrNull((List)list5, Random.Default);
      if (pos5 == null) {
         pos5 = (BlockPos)CollectionsKt.randomOrNull(list4, Random.Default);
         if (pos5 == null) {
            return null;
         }
      }

      BlockPos pos6 = pos5;
      active = !this.collectBox(chamberBox, Vec3.atBottomCenterOf(pos6), 0.0, this.resolvePosition(chamberBox));
      String str = pos6.toShortString();
      String text = active ? ", jumping" : "";
      int count = list4.size();
      int count2 = list2.size();
      String text2 = activeTargetPos != null ? activeTargetPos.toShortString() : null;
      int idx = count2;
      int index = count;
      String text3 = text;
      String text4 = str;
      NebulaChatLogger.logText("Bal", "Shooting from " + text4 + text3 + ", " + index + " of " + idx + " blocks free, last fight from " + text2);
      targetPos = pos6;
      activeTargetPos = pos6;
      return pos6;
   }

   private boolean canArmorStand(ArmorStand armorStand) {
      Regex bal_name_regex = CrystalHollowsConstants.getBAL_NAME_REGEX();
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            String str = NebulaRuntime.parseTextSecondary(text);
            if (str != null) {
               String text2 = StringsKt.trim(str).toString();
               if (text2 != null) {
                  return bal_name_regex.containsMatchIn(text2);
               }
            }
         }
      }

      return bal_name_regex.containsMatchIn("");
   }

   private LivingEntity resolveLivingEntity() {
      Object player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = ((LocalPlayer) player);
         AABB bounds = WorldUtils.cubeAround(player2.position(), 48.0);
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, BalBossFightTask.ActiveMagmaCubeFilter.INSTANCE), ((kotlin.jvm.functions.Function1) magmaCube -> BalBossFightTask.canMagmaCubeNow((MagmaCube) magmaCube)));
         Iterator it = sequence2.iterator();
         if (!it.hasNext()) {
            player = null;
         } else {
            Object obj = it.next();
            if (!it.hasNext()) {
               player = obj;
            } else {
               MagmaCube magmaCube2 = (MagmaCube)obj;
               int size = magmaCube2.getSize();

               do {
                  Object item = it.next();
                  MagmaCube magmaCube3 = (MagmaCube)item;
                  int size2 = magmaCube3.getSize();
                  if (size < size2) {
                     obj = item;
                     size = size2;
                  }
               } while (it.hasNext());

               player = obj;
            }
         }

         Object magmaCube4 = (player);
         MagmaCube magmaCube5;
         if ((MagmaCube)(player) != null) {
            MagmaCube magmaCube6 = ((MagmaCube) magmaCube4);
            magmaCube5 = magmaCube6.getSize() >= 10 ? magmaCube6 : null;
         } else {
            magmaCube5 = null;
         }

         MagmaCube magmaCube7 = magmaCube5;
         if (magmaCube7 == null) {
            secondaryCounter = 0;
            if (rotationHandle == null) {
               sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
               sequence2 = SequencesKt.filter(sequence, BalBossFightTask.CurrentArmorStandFilter.INSTANCE);
               Iterator it2 = sequence2.iterator();

               player = null;
               while (it2.hasNext()) {

                  Object item2 = it2.next();
                  ArmorStand armorStand = (ArmorStand)item2;
                  if (this.canArmorStand(armorStand)) {
                     player = item2;
                     break;
                  }
               }

               Object armorStand2 = (player);
               if ((ArmorStand)(player) != null) {
                  ArmorStand armorStand3 = ((ArmorStand) armorStand2);
                  targetPosition = armorStand3.position().subtract(0.0, 15.0, 0.0);
               }
            }

            return null;
         } else {
            targetPosition = magmaCube7.position();
            long nowMs = System.currentTimeMillis();
            if (magmaCube7.getSize() > secondaryCounter && (secondaryCounter > 0 || this.getBossFightNow() != null)) {
               pendingLastTimestamp = nowMs;
            }

            if (magmaCube7.getSize() < secondaryCounter && cachedLastTimestamp <= nextLastTimestamp) {
               NebulaChatLogger.logText("Bal", "Bal shrinks (size " + secondaryCounter + " to " + magmaCube7.getSize() + ") with no defeat told, it's sinking");
               cachedLastTimestamp = nowMs;
            }

            secondaryCounter = magmaCube7.getSize();
            if (nowMs - pendingLastTimestamp < 1500L) {
               return null;
            } else {
               return cachedLastTimestamp > nextLastTimestamp && nowMs - cachedLastTimestamp < 90000L ? null : magmaCube7;
            }
         }
      }
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (settings != null) {
         BalBossFightTask.Settings settings2 = settings;
         if (MinecraftAccessor.getPlayer() != null) {
            int idx = counter++;
            boolean flag = this.getFightPhase() != BalBossFightTask.FightPhase.WALKING && this.getFightPhase() != BalBossFightTask.FightPhase.RECOVERING;
            if (flag || secondaryActive) {
               Boolean boolVal = true;
               Object obj = null;
               Object item = null;
               Object item2 = null;
               Object item3 = null;
               Object item4 = null;
               MovementController.OverrideClientInput.setOverridesDefault(
                  MovementController.OverrideClientInput.INSTANCE, (Boolean)item4, (Boolean)item3, (Boolean)item2, (Boolean)item, (Boolean)obj, flag ? boolVal : null, null, 95, null
               );
            }

            secondaryActive = flag;
            boolean matched = this.getFightPhase() == BalBossFightTask.FightPhase.SHOOTING && active;
            if (matched || currentActive) {
               Boolean boolVal2 = true;
               Object item5 = null;
               Object item6 = null;
               Object item7 = null;
               Object item8 = null;
               MovementController.OverrideClientInput.setOverridesDefault(
                  MovementController.OverrideClientInput.INSTANCE, (Boolean)item8, (Boolean)item7, (Boolean)item6, (Boolean)item5, matched ? boolVal2 : null, null, null, 111, null
               );
            }

            currentActive = matched;
            switch (this.getFightPhase()) {
               case WALKING:
                  this.updateBossFight();
                  break;
               case COOLING:
                  if (!ArrowQuiverRefillTask.INSTANCE.isRunning() && !HeatManagementTask.INSTANCE.isRunning()) {
                     this.updateBossFightSafe();
                  }
                  break;
               case WAITING:
                  this.handleSettingsDirect(settings2);
                  break;
               case SHOOTING:
                  if (this.hasBossFight()) {
                     this.updateBossFightNext();
                  } else {
                     this.handleSettingsCached(settings2);
                  }
                  break;
               case RECOVERING:
                  this.updateBossFightLocal();
                  break;
               case CLOAKING:
                  this.updateBossFightFallback();
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   private void updateBossFightLocal() {
      if (!Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Khazad-d\u00fbm")) {
         this.handleFightPhase(BalBossFightTask.FightPhase.WALKING);
      } else if (counter % 60 == 0) {
         int idx = activeCounter++;
         if (idx >= 3) {
            this.handleTextNow("Couldn't warp out of Khazad-d\u00fbm to reset Bal.");
         } else {
            NebulaChatLogger.valueWithDefaults("/warp nucleus", false, 2, null);
         }
      }
   }

   public static final class MagmaCubeFilter implements Function1 {
      public static final BalBossFightTask.MagmaCubeFilter INSTANCE = new BalBossFightTask.MagmaCubeFilter();

      public final Boolean canCubeFilter(Object obj) {
         return obj instanceof MagmaCube;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canCubeFilter(obj);
      }
   }


   public static final class ArmorStandFilter implements Function1 {
      public static final BalBossFightTask.ArmorStandFilter INSTANCE = new BalBossFightTask.ArmorStandFilter();

      public final Boolean canStandFilter(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canStandFilter(obj);
      }
   }


   public static final class ActiveMagmaCubeFilter implements Function1 {
      public static final BalBossFightTask.ActiveMagmaCubeFilter INSTANCE = new BalBossFightTask.ActiveMagmaCubeFilter();

      public final Boolean canCubeFilter(Object obj) {
         return obj instanceof MagmaCube;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canCubeFilter(obj);
      }
   }

   public static final class Settings {
      public final int shortbowSlot;
      public final String owner;
      public final HeatManagementTask.Settings heat;
      public final MacroTravelSettings travel;
      public final boolean witherCloak;
      public final ArrowQuiverRefillTask.Settings arrows;
      public final boolean endOnSink;
      public final Runnable callback;
      public final Function1 failCallback;

      public Settings(
         int shortbowSlot2,
         String owner2,
         HeatManagementTask.Settings heat2,
         MacroTravelSettings travel2,
         boolean witherCloak2,
         ArrowQuiverRefillTask.Settings arrows2,
         boolean endOnSink2,
         Runnable callback2,
         Function1 failCallback2
      ) {
         this.shortbowSlot = shortbowSlot2;
         this.owner = owner2;
         this.heat = heat2;
         this.travel = travel2;
         this.witherCloak = witherCloak2;
         this.arrows = arrows2;
         this.endOnSink = endOnSink2;
         this.callback = callback2;
         this.failCallback = failCallback2;
      }

      public Settings(
         int idx,
         String str,
         HeatManagementTask.Settings settings2,
         MacroTravelSettings macroTravelSettings,
         boolean flag,
         ArrowQuiverRefillTask.Settings settings3,
         boolean flag2,
         Runnable task,
         Function1 callback2,
         int index,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((index & 4) != 0) {
            settings2 = null;
         }

         if ((index & 8) != 0) {
            macroTravelSettings = null;
         }

         if ((index & 16) != 0) {
            flag = false;
         }

         if ((index & 32) != 0) {
            settings3 = null;
         }

         if ((index & 64) != 0) {
            flag2 = false;
         }

         if ((index & 128) != 0) {
            task = null;
         }

         if ((index & 256) != 0) {
            callback2 = null;
         }

         this(idx, str, settings2, macroTravelSettings, flag, settings3, flag2, task, callback2);
      }

      public final int getShortbowSlot() {
         return this.shortbowSlot;
      }

      public final String getOwner() {
         return this.owner;
      }

      public final HeatManagementTask.Settings getHeat() {
         return this.heat;
      }

      public final MacroTravelSettings getTravel() {
         return this.travel;
      }

      public final boolean isWitherCloak() {
         return this.witherCloak;
      }

      public final ArrowQuiverRefillTask.Settings getArrows() {
         return this.arrows;
      }

      public final boolean isEndOnSink() {
         return this.endOnSink;
      }

      public final Runnable getCallback() {
         return this.callback;
      }

      public final Function1 getFailCallback() {
         return this.failCallback;
      }

      @Override
      public String toString() {
         Function1 failCallback2 = this.failCallback;
         Runnable callback2 = this.callback;
         boolean endOnSink2 = this.endOnSink;
         ArrowQuiverRefillTask.Settings arrows2 = this.arrows;
         boolean witherCloak2 = this.witherCloak;
         MacroTravelSettings travel2 = this.travel;
         HeatManagementTask.Settings heat2 = this.heat;
         String owner2 = this.owner;
         int shortbowSlot2 = this.shortbowSlot;
         return "Settings(shortbowSlot="
            + shortbowSlot2
            + ", owner="
            + owner2
            + ", heat="
            + heat2
            + ", travel="
            + travel2
            + ", witherCloak="
            + witherCloak2
            + ", arrows="
            + arrows2
            + ", endOnSink="
            + endOnSink2
            + ", callback="
            + callback2
            + ", failCallback="
            + failCallback2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.shortbowSlot);
         idx = idx * 31 + this.owner.hashCode();
         idx = idx * 31 + (this.heat == null ? 0 : this.heat.hashCode());
         idx = idx * 31 + (this.travel == null ? 0 : this.travel.hashCode());
         idx = idx * 31 + Boolean.hashCode(this.witherCloak);
         idx = idx * 31 + (this.arrows == null ? 0 : this.arrows.hashCode());
         idx = idx * 31 + Boolean.hashCode(this.endOnSink);
         idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
         return idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof BalBossFightTask.Settings)) {
            return false;
         } else {
            BalBossFightTask.Settings settings2 = (BalBossFightTask.Settings)other;
            if (this.shortbowSlot != settings2.shortbowSlot) {
               return false;
            } else if (!Objects.equals(this.owner, settings2.owner)) {
               return false;
            } else if (!Objects.equals(this.heat, settings2.heat)) {
               return false;
            } else if (!Objects.equals(this.travel, settings2.travel)) {
               return false;
            } else if (this.witherCloak != settings2.witherCloak) {
               return false;
            } else if (!Objects.equals(this.arrows, settings2.arrows)) {
               return false;
            } else if (this.endOnSink != settings2.endOnSink) {
               return false;
            } else {
               return (Objects.equals(this.callback, settings2.callback)) && (Objects.equals(this.failCallback, settings2.failCallback));
            }
         }
      }
   
      public Settings(int idx, String str, HeatManagementTask.Settings settings2, boolean flag, ArrowQuiverRefillTask.Settings settings3, Runnable task, kotlin.jvm.functions.Function1 callback2) {
         this(idx, str, settings2, (MacroTravelSettings) null, flag, settings3, false, task, callback2, 72, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(int idx, String str, MacroTravelSettings macroTravelSettings, boolean flag, ArrowQuiverRefillTask.Settings settings2, boolean flag2, Runnable task, kotlin.jvm.functions.Function1 callback2) {
         this(idx, str, (HeatManagementTask.Settings) null, macroTravelSettings, flag, settings2, flag2, task, callback2, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}


   

   public static enum FightPhase {
      WALKING("Walking to the spot"),
      WAITING("Waiting for Bal"),
      SHOOTING("Shooting"),
      COOLING("Cooling down"),
      RECOVERING("Bal is stuck, warping out and coming back"),
      CLOAKING("Using the Wither Cloak");

      public final String label;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public final String getLabel() {
         return this.label;
      }



      private FightPhase(String label2) {
         this.label = label2;
      }

      static {
      }


   }

   public static final class ActiveArmorStandFilter implements Function1 {
      public static final BalBossFightTask.ActiveArmorStandFilter INSTANCE = new BalBossFightTask.ActiveArmorStandFilter();

      public final Boolean canStandFilter(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canStandFilter(obj);
      }
   }

   public static final class CurrentMagmaCubeFilter implements Function1 {
      public static final BalBossFightTask.CurrentMagmaCubeFilter INSTANCE = new BalBossFightTask.CurrentMagmaCubeFilter();

      public final Boolean canCubeFilter(Object obj) {
         return obj instanceof MagmaCube;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canCubeFilter(obj);
      }
   }

   public static final class CurrentArmorStandFilter implements Function1 {
      public static final BalBossFightTask.CurrentArmorStandFilter INSTANCE = new BalBossFightTask.CurrentArmorStandFilter();

      public final Boolean canStandFilter(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canStandFilter(obj);
      }
   }

}
