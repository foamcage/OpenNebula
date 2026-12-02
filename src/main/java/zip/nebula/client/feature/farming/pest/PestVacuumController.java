package zip.nebula.client.feature.farming.pest;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.CharsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.hunting.AutoLassoFeature;
import zip.nebula.client.mixins.world.MixinEntity;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.flight.FlightSegmentExecutor;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.human.IdleLookHandle;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.rotation.core.RotationTargetKind;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.farming.PestMacroFeature;
public final class PestVacuumController extends SubTaskBase {
   public static final PestVacuumController INSTANCE = new PestVacuumController();
   public static final PathfindingEngine.FlySettings nestedState = new PathfindingEngine.FlySettings(true);
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);
   public static final List items;
   public static final List primaryItems;
   public static PestVacuumController.Settings primaryNestedState = new PestVacuumController.Settings(null, false, 0.0, 7, null);
   public static PestVacuumController.Mode secondaryNestedState = PestVacuumController.Mode.IDLE;
   public static Pair pair;
   public static ArmorStand armorStand;
   public static Vec3 position;
   public static Instant lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   public static Integer index;
   public static final List secondaryItems = new ArrayList();
   public static Vec3 primaryPosition;
   public static Instant primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   public static Instant secondaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   public static Instant alternateLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   public static Instant fallbackLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   public static Instant extendedLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   public static final CooldownTimer cooldownTimer;
   public static Instant internalLastUpdateInstant;
   public static boolean enabled;
   public static List alternateItems;
   public static int count;
   public static int primaryCount = -1;
   public static double distance;
   public static boolean primaryEnabled;
   public static final Set itemSet = new LinkedHashSet();
   public static int secondaryCount;
   public static Vec3 secondaryPosition;
   public static Pair primaryPair;
   public static Pair secondaryPair;
   public static final Map lookupMap = new LinkedHashMap();
   public static final Regex MATCH_PATTERN = new Regex("^\\w+! (A|\\d+) .{0,3}Pests? (?:has appeared|have spawned) in ");
   public static final Regex PRIMARY_MATCH_PATTERN = new Regex("You caught (?:an?|x(\\d+)) .+ Shards?!");
   public static int alternateCount;
   public static Set primaryItemSet = SetsKt.emptySet();

   public final List getItems() {
      return items;
   }

   public static final Unit resolvePosition(Vec3 vec, PathPlan pathPlan) {
      INSTANCE.processTarget(pathPlan, vec);
      return Unit.INSTANCE;
   }

   public final int getCount() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Vec3 vec = player.position();
         if (vec != null) {
            Vec3 vec2 = vec;
            return this.computeCount(vec2);
         }
      }

      return -1;
   }

   public final double resolveDistance(ItemStack stack) {
      String str = SkyBlockItemUtils.resolveText(stack);
      switch (str.hashCode()) {
         case -1091864815:
            if (str.equals("INFINI_VACUUM")) {
               return 12.5;
            }
            break;
         case -634427202:
            if (str.equals("INFINI_VACUUM_HOOVERIUS")) {
               return 15.0;
            }
            break;
         case 1471103230:
            if (str.equals("SKYMART_TURBO_VACUUM")) {
               return 7.5;
            }
            break;
         case 1523334384:
            if (str.equals("SKYMART_HYPER_VACUUM")) {
               return 10.0;
            }
      }

      return 5.0;
   }

   public final Integer getINFINIVACUUM() {
      String[] strs = new String[]{"INFINI_VACUUM_HOOVERIUS", "INFINI_VACUUM", "SKYMART_HYPER_VACUUM", "SKYMART_TURBO_VACUUM", "SKYMART_VACUUM"};
      return SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
   }

   public static final Integer resolveIndex(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   void processCount(int idx) {
      boolean flag = (index == null || index != idx)
         && this.computeCount(MinecraftAccessor.getPlayer().position()) != idx
         && !FarmingMacroFeature.INSTANCE.canHandleCount(idx);
      index = idx;
      if (flag) {
         this.logPestMacroExtra(PestVacuumController.Mode.WAITING_FOR_TELEPORT);
         secondaryLastUpdateInstant = System.INSTANCE.now();
         NebulaChatLogger.logText("Pest Macro", "Teleporting to infested Plot " + idx);
         NebulaChatLogger.valueWithDefaults("/tptoplot " + idx, false, 2, null);
      } else {
         this.logPestMacroExtra(PestVacuumController.Mode.FLYING_TO_PLOT);
         NebulaChatLogger.logText("Pest Macro", "Flying to center of infested Plot " + idx);
         SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(this.createPosition(idx));
         MacroTravelSettings travelConfig = PestMacroFeature.INSTANCE.getTravelConfig();
         PathfindingEngine.FlySettings flySettings = nestedState;
         Runnable task = PestVacuumController::processTargetAlternate;
         PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            travelConfig,
            new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> PestVacuumController.resolveInfestedPlot(idx, (java.lang.String) str)), ((kotlin.jvm.functions.Function1) pathPlan -> PestVacuumController.resolveCount(idx, (PathPlan) pathPlan)), flySettings),
            null,
            8,
            null
         );
      }
   }

   boolean hasState() {
      return !this.isState() && invokeWithDefaults(this, 0.0, distance, 1, null) != null;
   }

   public static final Unit resolvePositionPrimary(Vec3 vec, PathPlan pathPlan) {
      INSTANCE.processTarget(pathPlan, vec);
      return Unit.INSTANCE;
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         this.resolveTargetPrimary();
         InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
         InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
         HotbarSlotStack.INSTANCE.applyText("pest-macro");
      }

      this.setRunning(false);
      this.resolveMACROREOCCURRINGSTATS().processTargetAlternate();
      this.logPestMacroExtra(PestVacuumController.Mode.IDLE);
      pair = null;
      armorStand = null;
      if (secondaryPair != null) {
         Pair pair2 = secondaryPair;
         RotationController.INSTANCE.applyTarget((IdleLookHandle)pair2.getFirst());
      }

      secondaryPair = null;
      position = null;
      lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      index = null;
      secondaryItems.clear();
      primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      secondaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      alternateLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      fallbackLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      internalLastUpdateInstant = null;
      this.logPestMacro(false);
      primaryCount = -1;
      distance = 0.0;
      primaryEnabled = false;
      itemSet.clear();
      secondaryCount = 0;
      lookupMap.clear();
      super.stopTask();
   }

   public static final Pair resolvePair(ArmorStand armorStand2) {
      PestType pestType = INSTANCE.resolveBeetleEnum(armorStand2);
      Pair pair2;
      if (pestType != null) {
         PestType pestType2 = pestType;
         pair2 = TuplesKt.to(armorStand2, pestType2);
      } else {
         pair2 = null;
      }

      return pair2;
   }

   public static final Comparable resolveComparable(Pair pair2) {
      return ((ArmorStand)pair2.getFirst()).distanceToSqr(MinecraftAccessor.getPlayer());
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.processUnit((Unit)obj, (PestVacuumController.Settings)obj2);
   }

   @Override
   public List getActiveListeners() {
      return primaryItems;
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN) {
         Sequence sequence = MobHeadTextureUtil.getSequence();
         sequence = SequencesKt.filter(sequence, PestVacuumController.Holder.INSTANCE);

         for (Object item : KotlinResultUtils.iterable(sequence)) {
            ArmorStand armorStand2 = (ArmorStand)item;
            if (INSTANCE.resolveBeetleEnum(armorStand2) != null) {
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  MobHeadTextureUtil.resolveVecForEntity(armorStand2, render3DEvent.getTickDelta()).add(0.0, (double)armorStand2.getBbHeight() - 0.3, 0.0),
                  INSTANCE.resolveAccentColor(armorStand2),
                  2.0,
                  false,
                  8,
                  null
               );
            }
         }
      }
   }

   void processTarget() {
      Runnable callback = primaryNestedState.getCallback();
      this.stopTask();
      if (callback != null) {
         callback.run();
      }
   }

   MacroStatsTracker.NamedEntry resolveTarget() {
      return LassoPestsFeature.INSTANCE.getEnabled() ? this.resolvePestShards() : this.resolvePestsKilled();
   }

   double resolveDistance() {
      return this.isState() ? 10.0 : distance;
   }

   void processTargetPrimary() {
      this.logPestMacroExtra(PestVacuumController.Mode.WAITING_FOR_TELEPORT);
      secondaryLastUpdateInstant = System.INSTANCE.now();
      NebulaChatLogger.valueWithDefaults("/tptoplot barn", false, 2, null);
   }

   MacroStatsTracker.NamedEntry resolvePestsKilled() {
      return this.resolveMACROREOCCURRINGSTATS().getText("Pests Killed");
   }

   public static final Unit resolveCount(int idx, PathPlan pathPlan) {
      INSTANCE.processTarget(pathPlan, INSTANCE.createPosition(idx));
      return Unit.INSTANCE;
   }

   @Subscribe
   public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent scoreboardUpdateEvent) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN) {
         Iterable primaryItems2 = scoreboardUpdateEvent.getPrimaryItems();
         boolean matched;
         if (primaryItems2 instanceof Collection && ((Collection)primaryItems2).isEmpty()) {
            matched = true;
         } else {
            Iterator it = primaryItems2.iterator();

            matched = true;
            while (it.hasNext()) {

               Object obj = it.next();
               String str = (String)obj;
               if (KotlinStdlib.containsChar(str, '\ue07f', false, 2)) {
                  matched = false;
                  break;
               }
            }
         }

         if (!matched) {
            primaryItems2 = TabListStateTracker.INSTANCE.getSecondaryItems();
            if (primaryItems2 instanceof Collection && ((Collection)primaryItems2).isEmpty()) {
               matched = true;
            } else {
               Iterator it2 = primaryItems2.iterator();

               matched = true;
               while (it2.hasNext()) {

                  Object item = it2.next();
                  String text = (String)item;
                  if (KotlinStdlib.containsChar(text, '\ue067', false, 2)) {
                     matched = false;
                     break;
                  }
               }
            }

            if (!matched) {
               primaryItems2 = TabListStateTracker.INSTANCE.getSecondaryItems();
               if (primaryItems2 instanceof Collection && ((Collection)primaryItems2).isEmpty()) {
                  matched = false;
               } else {
                  Iterator it3 = primaryItems2.iterator();

                  matched = false;
                  while (it3.hasNext()) {

                     Object item2 = it3.next();
                     String text2 = (String)item2;
                     if (KotlinStdlib.containsChar(text2, '\ue07f', false, 2)) {
                        matched = true;
                        break;
                     }
                  }
               }

               if (!matched) {
                  NebulaChatLogger.logText("Pest Macro", "Scoreboard cleared the last pest indicator");
                  alternateCount = 0;
                  primaryItemSet = SetsKt.emptySet();
                  return;
               }
            }
         }
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
        PestVacuumTasks.onStart(this, start);
    }

   void processText(String str, boolean flag) {
      String text = null;
      if (this.isRunning()) {
         this.resetStateSecondary();
         this.resetState();
         Object instant = internalLastUpdateInstant;
         if (internalLastUpdateInstant == null) {
            Instant instant2 = System.INSTANCE.now();
            internalLastUpdateInstant = instant2;
            instant = instant2;
         }

         Instant instant3 = ((Instant) instant);
         if (!flag
            && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), instant3), DurationKt.toDuration(2, DurationUnit.SECONDS))
               < 0) {
            this.logPestMacroExtra(PestVacuumController.Mode.TRACKING);
         } else {
            if (enabled) {
               extendedLastUpdateInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(30, DurationUnit.SECONDS));
               this.processText("Unable to reach " + str + ". Retrying in 30 seconds.");
            } else {
               this.logPestMacro(true);
               internalLastUpdateInstant = null;
               int idx = this.computeCount(MinecraftAccessor.getPlayer().position());
               Iterable iterable = primaryItemSet;
               Collection list = new ArrayList();
               int index2 = 0;

               for (Object item : iterable) {
                  int index3 = ((Number)item).intValue();
                  if (index3 != idx && (index == null || index3 != index) && !FarmingMacroFeature.INSTANCE.canHandleCount(index3)) {
                     list.add(item);
                  }
               }

               iterable = (List)list;
               Iterator it = iterable.iterator();
               if (!it.hasNext()) {
                  instant = null;
               } else {
                  Object obj = it.next();
                  if (!it.hasNext()) {
                     instant = obj;
                  } else {
                     index2 = ((Number)obj).intValue();
                     double distSq = INSTANCE.createPosition(index2).distanceToSqr(MinecraftAccessor.getPlayer().position());

                     do {
                        Object item2 = it.next();
                        int index4 = ((Number)item2).intValue();
                        double distSq2 = INSTANCE.createPosition(index4).distanceToSqr(MinecraftAccessor.getPlayer().position());
                        if (Double.compare(distSq, distSq2) > 0) {
                           obj = item2;
                           distSq = distSq2;
                        }
                     } while (it.hasNext());

                     instant = obj;
                  }
               }

               Object intVal;
               label79: {
                  intVal = (instant);
                  if (intVal != null) {
                     int index5 = KotlinReflectBridge.unboxInt(intVal);
                     text = "Plot " + index5;
                     if ("Plot " + index5 != null) {
                        break label79;
                     }
                  }

                  text = "Barn";
               }

               String text2 = text;
               NebulaChatLogger.logText(
                  "Pest Macro", flag ? "Unable to reach " + str + ", teleporting to " + text2 : "Unable to fly for 2s, teleporting to " + text2
               );
               if (!this.isStateSecondary()) {
                  NebulaChatLogger.processTextPrimary(
                     "Pest Macro", "Cannot escape beneath the farm ceiling. Teleporting to " + text2 + " to continue pest cleanup."
                  );
               }

               if (intVal != null) {
                  this.processCount(((Integer) intVal));
                  return;
               }

               this.processTargetPrimary();
            }
         }
      }
   }

   boolean isArmorStand(ArmorStand armorStand2, double doubleVal, double doubleVal2) {
      return MinecraftAccessor.getPlayer().getEyePosition().distanceTo(armorStand2.position().add(0.0, (double)armorStand2.getBbHeight() - 0.3, 0.0)) < doubleVal2 - 1.4
         && (double)Rotation.COMPANION
               .getRotationSecondary()
               .computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, armorStand2.position(), null, 2, null))
            <= doubleVal / 2.0;
   }

   public final int getAlternateCount() {
      return alternateCount;
   }

   public static final boolean isArmorStand(ArmorStand armorStand2) {
      return armorStand2.tickCount >= 5;
   }

   public final boolean isCount(int idx) {
      if (MinecraftAccessor.getPlayer() == null
         || System.INSTANCE.now().compareTo(extendedLastUpdateInstant) < 0
         || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN
         || alternateCount < idx
         || PestMacroFeature.INSTANCE.getTravelConfig().getText() != null) {
         return false;
      } else if (this.getINFINIVACUUM() == null) {
         if (cooldownTimer.hasElapsed(true)) {
            NebulaChatLogger.processTextPrimary(
               "Pest Macro", "Pest cleanup skipped! Put your vacuum in the hotbar. It is needed to track pests even when Lasso Pests is enabled."
            );
         }

         return false;
      } else {
         return LassoPestsFeature.INSTANCE.getText() == null;
      }
   }

   void processText(String str) {
      Runnable callback = primaryNestedState.getCallback();
      NebulaChatLogger.processTextSecondary("Pest Macro", str);
      this.stopTask();
      if (callback != null) {
         callback.run();
      }
   }

   void resetState() {
      pair = null;
      position = null;
      secondaryItems.clear();
      primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      this.resolveTargetPrimary();
   }

   void processTargetSecondary() {
      if (MinecraftAccessor.getPlayer() != null && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN) {
         List strippedLines = TabListManager.INSTANCE.getStrippedLines();
         if (strippedLines != alternateItems) {
            GardenPestTabSnapshot gardenPestTabSnapshot = GardenPestTracker.resolveEntry(strippedLines);
            Integer alive = gardenPestTabSnapshot.getAlive();
            if (alive != null) {
               int idx = alive;
               if (alternateCount == 0 && idx > 0) {
                  List list = alternateItems;
                  if (alternateItems == null) {
                     list = CollectionsKt.emptyList();
                  }

                  Integer alive2 = GardenPestTracker.resolveEntry(list).getAlive();
                  if (alive2 != null && idx == alive2) {
                     Iterable secondaryItems2 = TabListStateTracker.INSTANCE.getSecondaryItems();
                     boolean matched;
                     if (secondaryItems2 instanceof Collection && ((Collection)secondaryItems2).isEmpty()) {
                        matched = false;
                     } else {
                        Iterator it = secondaryItems2.iterator();

                        matched = false;
                        while (it.hasNext()) {

                           Object obj = it.next();
                           String str = (String)obj;
                           if (KotlinStdlib.containsChar(str, '\ue067', false, 2)) {
                              matched = true;
                              break;
                           }
                        }
                     }

                     if (matched) {
                        secondaryItems2 = TabListStateTracker.INSTANCE.getSecondaryItems();
                        boolean matched2;
                        if (secondaryItems2 instanceof Collection && ((Collection)secondaryItems2).isEmpty()) {
                           matched2 = true;
                        } else {
                           Iterator it2 = secondaryItems2.iterator();

                           matched2 = true;
                           while (it2.hasNext()) {

                              Object item = it2.next();
                              String text = (String)item;
                              if (KotlinStdlib.containsChar(text, '\ue07f', false, 2)) {
                                 matched2 = false;
                                 break;
                              }
                           }
                        }

                        if (matched2) {
                           return;
                        }
                     }
                  }
               }

               alternateItems = strippedLines;
               alternateCount = idx;
               primaryItemSet = alternateCount == 0 ? SetsKt.emptySet() : gardenPestTabSnapshot.getPlots();
            }
         }
      } else {
         alternateItems = null;
         alternateCount = 0;
         primaryItemSet = SetsKt.emptySet();
      }
   }

   public static final boolean isDistance(double doubleVal, double doubleVal2, Pair pair2) {
      Integer intVal = (Integer)lookupMap.get(((ArmorStand)pair2.getFirst()).getId());
      return (intVal != null ? intVal : 0) < 2 && INSTANCE.isArmorStand((ArmorStand)pair2.getFirst(), doubleVal, doubleVal2);
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (this.isRunning()) {
         this.processText("World changed.");
      }
   }

   Vec3 resolvePosition() {
      List list = CollectionsKt.takeLast(secondaryItems, 5);
      List list2 = list.size() == 5 ? list : null;
      if (list2 == null) {
         return null;
      } else {
         List list3 = list2;
         Iterable iterable = list3;
         Iterator it = iterable.iterator();
         if (!it.hasNext()) {
            throw new UnsupportedOperationException("Empty collection can't be reduced.");
         } else {
            Object obj = it.next();

            while (it.hasNext()) {
               Vec3 vec = (Vec3)it.next();
               Vec3 vec2 = (Vec3)obj;
               obj = vec2.add(vec);
            }

            Vec3 vec3 = ((Vec3)obj).scale(1.0 / (double)list3.size());
            Vec3 vec4 = ((Vec3)list3.get(0)).add((Vec3)list3.get(1)).scale(0.5);
            Vec3 vec5 = ((Vec3)list3.get(3)).add((Vec3)list3.get(4)).scale(0.5);
            return vec3.add(vec5.subtract(vec4).scale(1.25));
         }
      }
   }

   @Subscribe
   public final void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
      Entity entity = entityRenderStateEvent.getEntity();
      if (entity instanceof ArmorStand) {
         ArmorStand armorStand2 = (entity instanceof ArmorStand ? (ArmorStand)entity : null);
         if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN && this.resolveBeetleEnum(armorStand2) != null) {
            EntityOutlineRenderer.processEntityRenderState(
               entityRenderStateEvent.getRenderState(), new EntityOutlineStyle(this.resolveAccentColor(armorStand2).getRGB(), new EntityOutlineEffect.Stroke(3.0F), true, false)
            );
         }
      }
   }

   Pair resolvePair(double doubleVal, double doubleVal2) {
      Sequence sequence = MobHeadTextureUtil.getSequence();
      Sequence sequence2 = SequencesKt.filter(
         SequencesKt.mapNotNull(
            SequencesKt.filter(SequencesKt.filter(sequence, PestVacuumController.PrimaryHolder.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> PestVacuumController.isArmorStand((ArmorStand) armorStand))),
            ((kotlin.jvm.functions.Function1) armorStand -> PestVacuumController.resolvePair((ArmorStand) armorStand))
         ),
         ((kotlin.jvm.functions.Function1) pair -> PestVacuumController.isDistance(doubleVal, doubleVal2, (kotlin.Pair) pair))
      );
      Function1[] callbacks = new Function1[]{((kotlin.jvm.functions.Function1) pair -> PestVacuumController.getComparable((kotlin.Pair) pair)), ((kotlin.jvm.functions.Function1) pair -> PestVacuumController.resolveComparable((kotlin.Pair) pair))};
      return (Pair)SequencesKt.minWithOrNull(sequence2, ComparisonsKt.compareBy(callbacks));
   }

   PestType resolveBeetleEnum(ArmorStand armorStand2) {
      Iterable entries = PestType.getEntries();
      Iterator it = entries.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         PestType pestType = (PestType)item;
         if (ArraysKt.contains(pestType.getSkinTextures(), MobHeadTextureUtil.resolveLabelForEntity(armorStand2, null, 1, null))
            || ArraysKt.contains(pestType.getSkinTextures(), SkyBlockItemUtils.resolveText(armorStand2.getItemBySlot(EquipmentSlot.HEAD)))) {
            obj = item;
            break;
         }
      }

      return (PestType)obj;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN) {
         String text = receive.getMessage().getString();
         if (text.contains("for killing a")) {
            this.resolvePestsKilled().applyDistance(1.0);
         }

         if (this.isRunning()) {
            MatchResult match = KotlinStringUtils.regexFind(PRIMARY_MATCH_PATTERN, NebulaRuntime.parseTextSecondary(text));
            if (match != null) {
               MatchResult match2 = match;
               MacroStatsTracker.NamedEntry namedEntry = INSTANCE.resolvePestShards();
               Double parsedDouble = StringsKt.toDoubleOrNull((String)match2.getGroupValues().get(1));
               namedEntry.applyDistance(parsedDouble != null ? parsedDouble : 1.0);
            }
         }

         MatchResult match3 = KotlinStringUtils.regexFind(MATCH_PATTERN, NebulaRuntime.parseTextSecondary(text));
         if (match3 != null) {
            MatchResult match4 = match3;
            int idx = alternateCount;
            Integer parsedInt = StringsKt.toIntOrNull((String)match4.getGroupValues().get(1));
            alternateCount = idx + (parsedInt != null ? parsedInt : 1);
            extendedLastUpdateInstant = (Instant)ComparisonsKt.maxOf(
               extendedLastUpdateInstant,
               KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(Random.Default.nextLong(500L, 3000L), DurationUnit.MILLISECONDS))
            );
         }

         if (secondaryNestedState == PestVacuumController.Mode.WAITING_FOR_TELEPORT) {
            if (text.contains("Teleported you to The Barn!")) {
               NebulaChatLogger.logText("Pest Macro", "Barn teleport complete");
               alternateLastUpdateInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(2, DurationUnit.SECONDS));
               this.logPestMacroExtra(PestVacuumController.Mode.TRACKING);
            } else if (text.startsWith("Teleported you to Plot")) {
               NebulaChatLogger.logText("Pest Macro", "Plot teleport complete");
               alternateLastUpdateInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(2, DurationUnit.SECONDS));
               this.logPestMacroExtra(PestVacuumController.Mode.TRACKING);
            }
         }
      }
   }

   public static final Unit resolvePestType(PestType pestType, ArmorStand armorStand2, String str) {
      if (!INSTANCE.isStateSecondary()) {
         INSTANCE.processText(pestType.getDisplayName(), true);
      } else {
         Integer intVal = (Integer)lookupMap.merge(armorStand2.getId(), 1, ((java.util.function.BiFunction) (arg, obj) -> PestVacuumController.resolveIndex(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)));
         String displayName = pestType.getDisplayName();
         int id = armorStand2.getId();
         String text = displayName;
         NebulaChatLogger.logText("Pest Macro", "Failed to approach " + text + " #" + id + " (" + intVal + "/2)");
         pair = null;
         position = null;
      }

      return Unit.INSTANCE;
   }

   public static final void processPosition(Vec3 vec) {
      if (INSTANCE.isRunning()
         && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), primaryLastUpdateInstant), DurationKt.toDuration(2.5, DurationUnit.SECONDS))
            < 0) {
         Vec3 vec2 = MinecraftAccessor.getPlayer().position();
         Vec3 vec3 = INSTANCE.resolvePositionPrimary();
         if (vec3 == null) {
            if (vec.distanceTo(vec2) > 5.0) {
               return;
            }

            NebulaChatLogger.logText("Pest Macro", "Pest Tracker found " + vec);
         } else {
            Vec3 vec4 = vec.subtract(vec3);
            double count2 = vec4.length();
            if ((!(0.02 <= count2) || (!(count2 <= 3.0))) || vec4.normalize().dot(vec3.subtract(vec2).normalize()) < -0.25) {
               return;
            }
         }

         secondaryItems.add(vec);
      }
   }

   boolean isState() {
      if (primaryEnabled) {
         Integer intVal;
         Iterable iterable;
         label23: {
            iterable = itemSet;
            if (pair != null) {
               ArmorStand first = (ArmorStand)pair.getFirst();
               if (first != null) {
                  intVal = first.getId();
                  break label23;
               }
            }

            intVal = null;
         }

         if (!CollectionsKt.contains(iterable, intVal)) {
            return true;
         }
      }

      return false;
   }

   public static final void resetStatePrimary() {
      secondaryItems.clear();
      primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      INSTANCE.logPestMacroExtra(PestVacuumController.Mode.TRACKING);
   }

   public final boolean isState(PestVacuumController.Settings settings) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         if (LassoPestsFeature.INSTANCE.getEnabled()) {
            return false;
         } else {
            Integer infinivacuum = this.getINFINIVACUUM();
            if (infinivacuum != null) {
               int idx = infinivacuum;
               if (this.resolvePair(settings.getFov(), this.resolveDistance(player2.getInventory().getItem(idx))) == null) {
                  return false;
               } else {
                  this.processUnit(Unit.INSTANCE, PestVacuumController.Settings.copyWithDefaults(settings, null, true, 0.0, 5, null));
                  return this.isRunning();
               }
            } else {
               return false;
            }
         }
      }
   }

   public static final Unit resolvePestTracker(String str) {
      if (!INSTANCE.isStateSecondary()) {
         INSTANCE.processText("Pest Tracker", true);
      } else {
         INSTANCE.processText("Unable to follow the Pest Tracker.");
      }

      return Unit.INSTANCE;
   }

   Vec3 resolvePosition(Vec3 vec) {
        return PestVacuumTasks.resolvePosition(this, vec);
    }

   public static final Unit resolveInfestedPlot(int idx, String str) {
      INSTANCE.resetStateSecondary();
      INSTANCE.processText("infested Plot " + idx, true);
      return Unit.INSTANCE;
   }

   public static final Comparable getComparable(Pair pair2) {
      Integer intVal = (Integer)lookupMap.get(((ArmorStand)pair2.getFirst()).getId());
      return intVal != null ? intVal : 0;
   }

   void registerArmorStand(ArmorStand armorStand2, PestType pestType) {
        PestVacuumTasks.registerArmorStand(this, armorStand2, pestType);
    }

   public static Pair invokeWithDefaults(PestVacuumController pestVacuumController, double doubleVal, double doubleVal2, int idx, Object obj) {
      if ((idx & 1) != 0) {
         doubleVal = 360.0;
      }

      if ((idx & 2) != 0) {
         doubleVal2 = Double.MAX_VALUE;
      }

      return pestVacuumController.resolvePair(doubleVal, doubleVal2);
   }

   public final String getPestShards() {
      return LassoPestsFeature.INSTANCE.getEnabled() ? "Pest Shards" : "Pests Killed";
   }

   static {
      Integer[] intVals = new Integer[]{21, 13, 9, 14, 22, 15, 5, 1, 6, 16, 10, 2, 0, 3, 11, 17, 7, 4, 8, 18, 23, 19, 12, 20, 24};
      items = CollectionsKt.listOf(intVals);
      SubTaskBase[] subTaskBases = new SubTaskBase[]{FlightSegmentExecutor.INSTANCE, RotationController.INSTANCE};
      primaryItems = CollectionsKt.listOf(subTaskBases);
      CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(30, DurationUnit.SECONDS));
      cooldownTimer2.rewindByDuration(KotlinStdlib.durationZero());
      cooldownTimer = cooldownTimer2;
   }

   boolean isStatePrimary() {
      Sequence sequence = BlockQueryUtil.boxPositions(
         WorldUtils.toBlockPos(MinecraftAccessor.getPlayer().getEyePosition()).offset(-1, 0, -1),
         WorldUtils.toBlockPos(MinecraftAccessor.getPlayer().getEyePosition()).offset(1, 3, 1)
      );
      Iterator it = sequence.iterator();

      boolean flag;
      flag = false;
      while (it.hasNext()) {
            Object obj = it.next();
            BlockPos pos = (BlockPos)obj;
            if (!(WorldUtils.getBlockStateOrCached(pos).getBlock() instanceof TrapDoorBlock)) {
               continue;
            }

            flag = true;
            break;
         }

      return flag;
   }

   void logPestMacro(PestVacuumController.Settings settings, String str) {
      NebulaChatLogger.processTextSecondary("Pest Macro", str);
      Runnable callback = settings.getCallback();
      if (callback != null) {
         callback.run();
      }
   }

   @Subscribe
   public final void onReceiveAlt(PacketEvent.Receive receive) {
      Packet packet = receive.getPacket();
      if (packet instanceof ClientboundLevelParticlesPacket) {
         ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = (packet instanceof ClientboundLevelParticlesPacket ? (ClientboundLevelParticlesPacket)packet : null);
         if (Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.ANGRY_VILLAGER.getType())
            && clientboundLevelParticlesPacket.getCount() == 1
            && clientboundLevelParticlesPacket.getMaxSpeed() == 0.0F
            && clientboundLevelParticlesPacket.getXDist() == 0.0F
            && clientboundLevelParticlesPacket.getYDist() == 0.0F
            && clientboundLevelParticlesPacket.getZDist() == 0.0F) {
            Vec3 vec = new Vec3(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ());
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> PestVacuumController.processPosition(vec)));
         }
      }
   }

   Unit resolveTargetPrimary() {
      RotationHandle rotationHandle = RotationController.INSTANCE.getRotationHandle();
      if (rotationHandle != null) {
         RotationHandle rotationHandle2 = rotationHandle;
         rotationHandle = rotationHandle2.getClientInterface() instanceof PositionAim ? rotationHandle2 : null;
         if (rotationHandle != null) {
            rotationHandle.processTarget();
            return Unit.INSTANCE;
         }
      }

      return null;
   }

   void processArmorStand(ArmorStand armorStand2, Vec3 vec) {
      Vec3 vec2 = null;
      boolean flag;
      boolean matched;
      boolean matched2;
      label84: {
         flag = armorStand2 != armorStand;
         armorStand = armorStand2;
         matched = PathfindingEngine.INSTANCE.hasPathfindingEngine();
         if (!flag) {
            if (secondaryPair != null) {
               Pair pair2 = secondaryPair;
               matched2 = RotationController.INSTANCE.isState((IdleLookHandle)pair2.getFirst());
            } else {
               matched2 = false;
            }

            if (matched2) {
               matched2 = true;
               break label84;
            }
         }

         matched2 = false;
      }

      boolean matched3 = matched2;
      if (!matched3
         || matched
         || !(
            ((Rotation)secondaryPair.getSecond())
                  .computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null))
               < 6.0F
         )) {
         label77: {
            if (primaryPair != null) {
               Pair pair3 = primaryPair;
               Pair pair4 = !flag && !matched3 && ((Vec3)pair3.getFirst()).distanceTo(vec) <= 3.0 ? pair3 : null;
               if (pair4 != null) {
                  vec2 = (Vec3)pair4.getSecond();
                  if (vec2 != null) {
                     break label77;
                  }
               }
            }

            Vec3 vec3 = vec.add(
               Random.Default.nextDouble(-1.0, 1.0) * 0.4, Random.Default.nextDouble(-0.5, 1.0) * 0.4, Random.Default.nextDouble(-1.0, 1.0) * 0.4
            );
            primaryPair = TuplesKt.to(vec, vec3);
            vec2 = vec3;
         }

         Vec3 vec4 = vec2;
         Runnable task = () -> PestVacuumController.processArmorStand(armorStand2);
         RotationTarget positionAim = new PositionAim(vec4, 0.25);
         Object obj = null;
         Object item = null;
         boolean matched4 = false;
         double value = 0.7;
         RotationTarget rotationTarget = positionAim;
         Runnable task2 = !matched ? task : null;
         Object item2 = null;
         byte sizeDp = 26;
         Runnable task3 = task2;
         RotationHandle rotationHandle = RotationController.INSTANCE.computeRotationHandle(
            rotationTarget, new AimSettings(value, matched4, matched, (RotationTargetKind)item, (Runnable)obj, task3, sizeDp, (DefaultConstructorMarker)item2), flag
         );
         if (!matched && rotationHandle.isState()) {
            task.run();
         }
      }
   }

   void resetStateSecondary() {
      Integer intVal = null;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2;
         label51: {
            player2 = player;
            int idx = this.computeCount(player2.position());
            if (index != null) {
               Integer intVal2 = index;
               int index2 = intVal2.intValue();
               Integer intVal3 = index2 == idx ? intVal2 : null;
               if ((index2 == idx ? intVal2 : null) != null) {
                  intVal = intVal3;
                  break label51;
               }
            }

            intVal = idx;
         }

         int index3 = intVal;
         if (index3 > 0
            && !FarmingMacroFeature.INSTANCE.canHandleCount(index3)
            && (!(WorldUtils.horizontalDistance(player2.position(), this.createPosition(index3)) > 2.5) || !this.isStateSecondary())) {
            FarmingMacroFeature.INSTANCE.applyCount(index3);
            NebulaChatLogger.logText("Pest Macro", "Automatically blacklisted plot " + index3);
         }
      }
   }

   public final String getText() {
      String str = KotlinStdlib.replaceChar(secondaryNestedState.name().toLowerCase(Locale.ROOT), '_', ' ', false, 4);
      String text;
      if (str.length() > 0) {
         StringBuilder sb = new StringBuilder();
         char ch = str.charAt(0);
         StringBuilder stringBuilder = sb;
         byte sizeDp = 0;
         StringBuilder stringBuilder2 = stringBuilder.append(CharsKt.titlecase(ch));
         sizeDp = 1;
         text = stringBuilder2.append(str.substring(sizeDp)).toString();
      } else {
         text = str;
      }

      return text;
   }

   void logPestMacro(boolean flag) {
      if (enabled != flag) {
         NebulaChatLogger.logText("Pest Macro", "Barn escape used: " + flag);
      }

      enabled = flag;
   }

   public final String getTextPrimary() {
      if (pair != null) {
         PestType second = (PestType)pair.getSecond();
         if (second != null) {
            String displayName = second.getDisplayName();
            if (displayName != null) {
               return displayName;
            }
         }
      }

      return "Searching";
   }

   public final double getDistance() {
      return this.resolveTarget().getDistancePrimary();
   }

   public static final void processArmorStand(ArmorStand armorStand2) {
      secondaryPair = TuplesKt.to(
         RotationController.invokeWithDefaults(RotationController.INSTANCE, 3.0F, 0.5, 0.0, null, 0.0, 28, null),
         Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION, armorStand2.position().add(0.0, (double)armorStand2.getBbHeight() - 0.3, 0.0), null, 2, null
         )
      );
   }

   Vec3 createPosition(int idx) {
      int index2 = items.indexOf(idx);
      return new Vec3((double)(index2 % 5 - 2) * 96.0, 80.0, (double)(index2 / 5 - 2) * 96.0);
   }

   MacroStatsTracker.NamedEntry resolvePestShards() {
      return this.resolveMACROREOCCURRINGSTATS().getText("Pest Shards");
   }

   public void processUnit(Unit unit, PestVacuumController.Settings settings) {
      this.stopIfRunning();
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         Runnable callback = settings.getCallback();
         if (callback != null) {
            callback.run();
         }
      } else {
         LocalPlayer player2 = player;
         if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            this.logPestMacro(settings, "Not in the garden!");
         } else {
            String text = PestMacroFeature.INSTANCE.getTravelConfig().getText();
            if (text != null) {
               INSTANCE.logPestMacro(settings, text);
            } else {
               Integer infinivacuum = this.getINFINIVACUUM();
               if (infinivacuum == null) {
                  this.logPestMacro(settings, "You don't have any vacuum in the hotbar!");
               } else {
                  primaryCount = infinivacuum;
                  distance = this.resolveDistance(player2.getInventory().getItem(primaryCount));
                  primaryEnabled = LassoPestsFeature.INSTANCE.getEnabled() && !settings.isPathOnly();
                  if (primaryEnabled) {
                     text = LassoPestsFeature.INSTANCE.getText();
                     if (text != null) {
                        INSTANCE.logPestMacro(settings, text);
                        return;
                     }

                     LassoPestsFeature.INSTANCE.processTarget();
                  }

                  primaryNestedState = settings;
                  count = alternateCount;
                  this.resolveMACROREOCCURRINGSTATS().processTargetSecondary();
                  MacroStatsTracker.invokeWithDefaults(this.resolveMACROREOCCURRINGSTATS(), false, 1, null);
                  secondaryLastUpdateInstant = System.INSTANCE.now();
                  this.logPestMacroExtra(settings.isPathOnly() ? PestVacuumController.Mode.KILLING : PestVacuumController.Mode.TRACKING);
                  this.setRunning(true);
                  HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, primaryCount, "pest-macro", null, 4, null);
                  double value = distance;
                  int idx = alternateCount;
                  NebulaChatLogger.logText("Pest Macro", "Starting with " + idx + " pests, vacuum range " + value);
               }
            }
         }
      }
   }

   public final int getCountPrimary() {
      return (int)this.resolveTarget().getDistance();
   }

   boolean isPosition(Vec3 vec, Vec3 vec2) {
      return LassoPestsFeature.INSTANCE.isPosition(vec, vec2);
   }

   boolean isStateSecondary() {
      return !this.isStatePrimary()
         && MinecraftAccessor.getLevel()
            .noCollision(MinecraftAccessor.getPlayer(), MinecraftAccessor.getPlayer().getBoundingBox().expandTowards(0.0, 3.0, 0.0));
   }

   public final float getFactor() {
      return count == 0
         ? 0.0F
         : RangesKt.coerceIn(
            (float)(LassoPestsFeature.INSTANCE.getEnabled() ? count - alternateCount : this.getCountPrimary()) / (float)count, 0.0F, 1.0F
         );
   }

   public final long getTimestamp() {
      return this.resolveMACROREOCCURRINGSTATS().getTimestamp();
   }

   public static boolean invokeWithDefaults(PestVacuumController pestVacuumController, ArmorStand armorStand2, double doubleVal, double doubleVal2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         doubleVal2 = distance;
      }

      return pestVacuumController.isArmorStand(armorStand2, doubleVal, doubleVal2);
   }

   MacroStatsTracker resolveMACROREOCCURRINGSTATS() {
      return PestMacroFeature.INSTANCE.getSessionStats();
   }

   public static void invokeWithDefaultsAlt(PestVacuumController pestVacuumController, String str, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      pestVacuumController.processText(str, flag);
   }

   public static final void logPestMacroAlt(Vec3 vec) {
      NebulaChatLogger.logText("Pest Macro", "Reached approach position " + vec);
      position = null;
      internalLastUpdateInstant = null;
      INSTANCE.logPestMacro(false);
   }

   Vec3 resolvePositionPrimary() {
      return (Vec3)CollectionsKt.lastOrNull(secondaryItems);
   }

   void logPestMacroExtra(PestVacuumController.Mode mode) {
      if (secondaryNestedState != mode) {
         NebulaChatLogger.logText("Pest Macro", secondaryNestedState + " -> " + mode);
      }

      secondaryNestedState = mode;
   }

   void processTarget(PathPlan pathPlan, Vec3 vec) {
      if (this.isRunning() && !enabled && pathPlan.isFound() && this.computeCount(MinecraftAccessor.getPlayer().position()) != 0) {
         double value = this.createPosition(0).distanceTo(vec) * 1.05 + 120.0;
         if (!((double)pathPlan.getTicks() <= value)) {
            int ticks = (int)pathPlan.getTicks();
            int idx = (int)value;
            int index2 = ticks;
            NebulaChatLogger.logText(
               "Pest Macro", "Plan to " + vec + " takes " + index2 + " ticks, about " + idx + " through the Barn, teleporting there"
            );
            this.logPestMacro(true);
            Integer intVal = this.computeCount(vec);
            int index3 = intVal.intValue();
            Integer intVal2 = index3 > 0 ? intVal : null;
            if ((index3 > 0 ? intVal : null) == null) {
               intVal2 = index;
            }

            index = intVal2;
            this.resetState();
            this.processTargetPrimary();
         }
      }
   }

   public final Set getPrimaryItemSet() {
      return primaryItemSet;
   }

   public final int computeCount(Vec3 vec) {
      int idx = (int)Math.floor(vec.x / 16.0);
      int index2 = (int)Math.floor(vec.z / 16.0);
      IntRange[] intRanges = new IntRange[]{new IntRange(-15, -10), new IntRange(-9, -4), new IntRange(-3, 2), null, null};
      intRanges[3] = new IntRange(3, 8);
      intRanges[4] = new IntRange(9, 14);
      List list = CollectionsKt.listOf(intRanges);
      int index3 = 0;
      Iterator it = list.iterator();

      int index4;
      index4 = -1;
      while (it.hasNext()) {

         Object obj = it.next();
         IntRange intRange = (IntRange)obj;
         int first = intRange.getFirst();
         if ((idx <= intRange.getLast()) && (first <= idx)) {
            index4 = index3;
            break;
         }

         index3++;
      }

      int index5 = index4;
      IntRange[] intRanges2 = new IntRange[]{new IntRange(-15, -10), new IntRange(-9, -4), new IntRange(-3, 2), new IntRange(3, 8), new IntRange(9, 14)};
      List list2 = CollectionsKt.listOf(intRanges2);
      int index6 = 0;
      Iterator it2 = list2.iterator();

      index4 = -1;
      while (it2.hasNext()) {

         Object item = it2.next();
         IntRange intRange2 = (IntRange)item;
         int first2 = intRange2.getFirst();
         if ((index2 <= intRange2.getLast()) && (first2 <= index2)) {
            index4 = index6;
            break;
         }

         index6++;
      }

      int index7 = index4;
      return index7 >= 0 && index5 >= 0 ? ((Number)items.get(index7 * 5 + index5)).intValue() : -1;
   }

   Color resolveAccentColor(ArmorStand armorStand2) {
      return Objects.equals(pair != null ? (ArmorStand)pair.getFirst() : null, armorStand2) ? Color.MAGENTA : Color.LIGHT_GRAY;
   }

   public static final void processTargetAlternate() {
      index = null;
      INSTANCE.logPestMacroExtra(PestVacuumController.Mode.TRACKING);
      primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      internalLastUpdateInstant = null;
   }

   public static final class Holder implements Function1 {
      public static final PestVacuumController.Holder INSTANCE = new PestVacuumController.Holder();

      public final Boolean resolveActive(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive(obj);
      }
   }

   public static final class Settings {
      public final Runnable callback;
      public final boolean pathOnly;
      public final double fov;

      public final boolean isPathOnly() {
         return this.pathOnly;
      }

      public Settings() {
         this(null, false, 0.0, 7, null);
      }

      public Settings(Runnable callback2, boolean pathOnly2, double fov2) {
         this.callback = callback2;
         this.pathOnly = pathOnly2;
         this.fov = fov2;
      }

      public Settings(Runnable task, boolean flag, double doubleVal, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            task = null;
         }

         if ((idx & 2) != 0) {
            flag = false;
         }

         if ((idx & 4) != 0) {
            doubleVal = 90.0;
         }

         this(task, flag, doubleVal);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PestVacuumController.Settings)) {
            return false;
         } else {
            PestVacuumController.Settings settings = (PestVacuumController.Settings)other;
            if (!Objects.equals(this.callback, settings.callback)) {
               return false;
            } else {
               return !(this.pathOnly != settings.pathOnly) && (Double.compare(this.fov, settings.fov) == 0);
            }
         }
      }

      @Override
      public String toString() {
         double fov2 = this.fov;
         boolean pathOnly2 = this.pathOnly;
         Runnable callback2 = this.callback;
         return "Settings(callback=" + callback2 + ", pathOnly=" + pathOnly2 + ", fov=" + fov2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.callback == null ? 0 : this.callback.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.pathOnly);
         return idx * 31 + Double.hashCode(this.fov);
      }

      public static PestVacuumController.Settings copyWithDefaults(
         PestVacuumController.Settings settings, Runnable task, boolean flag, double doubleVal, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            task = settings.callback;
         }

         if ((idx & 2) != 0) {
            flag = settings.pathOnly;
         }

         if ((idx & 4) != 0) {
            doubleVal = settings.fov;
         }

         return settings.createCompletionCallback(task, flag, doubleVal);
      }

      public final PestVacuumController.Settings createCompletionCallback(Runnable task, boolean flag, double doubleVal) {
         return new PestVacuumController.Settings(task, flag, doubleVal);
      }

      public final Runnable getCallback() {
         return this.callback;
      }

      public final double getFov() {
         return this.fov;
      }
   
      public Settings(Runnable task) {
         this(task, false, 0.0, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static enum Mode {
      IDLE,
      WAITING_FOR_TELEPORT,
      FLYING_TO_PLOT,
      TRACKING,
      FLYING_TO_GUESS,
      KILLING;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }


   public static final class PrimaryHolder implements Function1 {
      public static final PestVacuumController.PrimaryHolder INSTANCE = new PestVacuumController.PrimaryHolder();

      public final Boolean resolveActive(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive(obj);
      }
   }

}
