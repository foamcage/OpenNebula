package zip.nebula.client.feature.miningqol.metaldetector;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.mining.core.MetalDetectorSample;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.miningqol.MetalDetectorMacroFeature;
import zip.nebula.client.feature.miningqol.core.TriStateAnswer;
public final class MetalDetectorSolver {
   public static final MetalDetectorSolver INSTANCE;
   public static MetalDetectorSolver.TriangulationEstimate triangulationEstimate;
   public static Vec3 TARGET_POSITION;
   public static MetalDetectorSample detectorReading;
   public static final Regex MATCH_REGEX;
   public static final Regex ACTIVE_MATCH_REGEX;
   public static final Color HIGHLIGHT_COLOR;
   public static final ArrayDeque queue;
   public static final List ITEMS;
   public static final LinkedHashSet orderedSet;
   public static BlockPos targetPos;
   public static BlockPos activeTargetPos;
   public static long lastTimestamp;
   public static long activeLastTimestamp;
   public static BlockPos currentTargetPos;

   public final boolean isMetalDetector() {
      if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
         if (!Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Mines of Divan")) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
               return false;
            }

            Vec3 vec = player.position();
            if (vec == null) {
               return false;
            }

            if (!DivanChestRepository.INSTANCE.isPosition(vec)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Subscribe
   public final void onEnd(ClientTickEvent.End end) {
      if (this.isMetalDetectorNow() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
         DivanChestRepository.INSTANCE.updateChestRepositorySafe();
         if (!Objects.equals(DivanChestRepository.INSTANCE.getTargetPos(), targetPos)) {
            targetPos = DivanChestRepository.INSTANCE.getTargetPos();
            if (!ITEMS.isEmpty()) {
               this.updateMetalDetectorDirect();
            }
         }

         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            if (player.tickCount % 10 == 0) {
               this.updateMetalDetector();
               TARGET_POSITION = triangulationEstimate.getEstimateConfidence() == MetalDetectorSolver.EstimateConfidence.AMBIGUOUS ? this.resolvePosition() : null;
            }

            if (this.shouldMetalDetector() && MetalDetectorMacroFeature.INSTANCE.getAnnounceTreasure() && this.isMetalDetector()) {
               this.updateMetalDetectorNow();
            }
         }
      }
   }

   private void updateMetalDetector() {
      if (ITEMS.size() >= 2 && triangulationEstimate.getEstimateConfidence() != MetalDetectorSolver.EstimateConfidence.CONFIRMED) {
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level != null) {
            ClientLevel level2 = level;
            Iterable iterable = CollectionsKt.distinct(CollectionsKt.plus(triangulationEstimate.getItems(), CollectionsKt.listOfNotNull(triangulationEstimate.getTargetPos())));
            Collection list = new ArrayList();

            for (Object item : iterable) {
               BlockPos pos = (BlockPos)item;
               if (level2.isLoaded(pos)
                  && level2.getBlockState(pos).getBlock() instanceof ChestBlock
                  && MetalDetectorTriangulator.resolveMetalDetectorTriangulator(MetalDetectorTriangulator.INSTANCE, ITEMS, pos, 0, 4, null) == 0) {
                  list.add(item);
               }
            }

            List list2 = (List)list;
            if (list2.size() == 1 && orderedSet.add(list2.get(0))) {
               this.updateMetalDetectorDirect();
            }
         }
      }
   }

   private Vec3 resolvePosition() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Vec3 vec = player.position();
         if (vec != null) {
            Vec3 vec2 = vec;
            List items = triangulationEstimate.getItems();
            if (items.size() < 2) {
               return null;
            }

            MetalDetectorTriangulator.SearchBounds chestOffsets = DivanChestRepository.INSTANCE.getChestOffsets();
            Vec3 vec3 = null;
            double value = this.resolvePosition(vec2, items);
            double value2 = 0.0;
            int[] idxs = new int[]{3, 5, 7, 9};
            int[] idxs2 = idxs;
            int idx = 0;

            for (int i = idxs.length; idx < i; idx++) {
               int index = idxs2[idx];

               for (int j = 0; j < 16; j++) {
                  int index2 = (int)Math.floor(vec2.x + Math.cos((double)j * Math.PI / (double)8) * (double)index);
                  int index3 = (int)Math.floor(vec2.z + Math.sin((double)j * Math.PI / (double)8) * (double)index);
                  int currentCounter = chestOffsets.getCurrentCounter();
                  if ((index2 <= chestOffsets.getPrimaryCounter()) && (currentCounter <= index2)) {
                     currentCounter = chestOffsets.getSecondaryCounter();
                     if ((index3 <= chestOffsets.getCachedCounter()) && (currentCounter <= index3)) {
                        Vec3 vec4 = this.resolvePosition(index2, (int)Math.floor(vec2.y), index3);
                        if (vec4 != null) {
                           Vec3 vec5 = vec4;
                           double value3 = this.resolvePosition(vec5, items);
                           double distance = vec5.distanceTo(vec2);
                           if (value3 > value + 1.0E-9 || vec3 != null && value3 >= value - 1.0E-9 && distance < value2) {
                              vec3 = vec5;
                              value = value3;
                              value2 = distance;
                           }
                        }
                     }
                  }
               }
            }

            return vec3;
         }
      }

      return null;
   }

   public final Vec3 getTARGET_POSITION() {
      return TARGET_POSITION;
   }

   public static final Unit handleMetalDetector(double doubleVal) {
      NebulaChatLogger.processTextAlternate("Metal Detector", "\u00a7aYou found the treasure in \u00a7e" + doubleVal + "\u00a7a seconds.");
      return Unit.INSTANCE;
   }

   // $VF: Extended synchronized range to monitorexit
   private List collectItems() {
      Double distancePrimary = ServerPingTracker.INSTANCE.getDistancePrimary();
      double value = distancePrimary.doubleValue();
      double value2 = (value > 0.0 ? distancePrimary : null) != null ? value > 0.0 ? distancePrimary : null : 150.0;
      long val = System.nanoTime() - (long)((value2 + 1200.0) * (double)1000000);
      ArrayDeque arrayDeque = queue;
      Object list;
      synchronized (arrayDeque) {
         List list2 = queue;
         ListIterator listIterator = list2.listIterator(list2.size());

         while (true) {
            if (listIterator.hasPrevious()) {
               Object obj = listIterator.previous();
               MetalDetectorSolver.DistanceSample distanceSample = (MetalDetectorSolver.DistanceSample)obj;
               if (distanceSample.getLastTimestamp() > val) {
                  continue;
               }

               list = obj;
               break;
            }

            list = null;
            break;
         }

         Collection collection = CollectionsKt.listOfNotNull((MetalDetectorSolver.DistanceSample)(list) != null ? ((MetalDetectorSolver.DistanceSample)(list)).getTargetPosition() : null);
         Iterable iterable = queue;
         Collection collection2 = collection;
         Collection list3 = new ArrayList();

         for (Object item : iterable) {
            MetalDetectorSolver.DistanceSample distanceSample2 = (MetalDetectorSolver.DistanceSample)item;
            if (distanceSample2.getLastTimestamp() > val) {
               list3.add(item);
            }
         }

         iterable = (List)list3;
         Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item2 : iterable) {
            MetalDetectorSolver.DistanceSample distanceSample3 = (MetalDetectorSolver.DistanceSample)item2;
            list4.add(distanceSample3.getTargetPosition());
         }

         List list5 = CollectionsKt.plus(collection2, (List)list4);
         list = list5;
      }

      Object collection3 = ((List) list);
      if (((Collection) collection3).isEmpty()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         list = CollectionsKt.listOfNotNull(player != null ? player.position() : null);
      } else {
         list = ((collection3));
      }

      List list6 = ((List) list);
      List list7 = new ArrayList();

      for (Vec3 vec : ((Iterable<Vec3>)(list6))) {
         Iterable iterable2 = list7;
         boolean matched;
         if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
            matched = true;
         } else {
            label145: {
               for (Object item3 : iterable2) {
                  Vec3 vec2 = (Vec3)item3;
                  if (vec2.distanceToSqr(vec) < 1.0E-6) {
                     matched = false;
                     break label145;
                  }
               }

               matched = true;
            }
         }

         if (matched) {
            list7.add(vec);
         }
      }

      return list7;
   }

   private boolean isMetalDetectorNow() {
      return this.shouldMetalDetector() || MacroLifecycleManager.INSTANCE.getActiveMacro() == MetalDetectorMacroFeature.INSTANCE || MetalDetectorMacroTask.INSTANCE.isRunning();
   }

   private boolean shouldMetalDetector() {
      return MetalDetectorMacroFeature.INSTANCE.getSolverOverlay();
   }

   private void updateMetalDetectorNow() {
      BlockPos targetPos2 = triangulationEstimate.getTargetPos();
      if (targetPos2 != null) {
         BlockPos pos = targetPos2;
         if (triangulationEstimate.isTriangulationEstimate() && !Objects.equals(currentTargetPos, pos)) {
            currentTargetPos = pos;
            NebulaChatLogger.processTextAlternate("Metal Detector", "Treasure at \u00a7e" + pos.toShortString());
         }
      }
   }

   @Subscribe
   public final void onChanged(BlockUpdateEvent.Changed changed) {
      if (this.shouldMetalDetectorNow()) {
         boolean flag = changed.getNewState().getBlock() instanceof ChestBlock;
         if (changed.getOldState().getBlock() instanceof ChestBlock != flag) {
            if (flag) {
               orderedSet.add(changed.getPos().immutable());
            } else {
               orderedSet.remove(changed.getPos());
            }

            this.updateMetalDetectorDirect();
         }
      }
   }

   public final MetalDetectorSolver.TriangulationEstimate getTriangulationEstimate() {
      return triangulationEstimate;
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.isMetalDetectorNow() && this.isMetalDetector()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            BlockPos targetPos2 = triangulationEstimate.getTargetPos();
            if (triangulationEstimate.isTriangulationEstimate() && targetPos2 != null) {
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  new AABB(targetPos2),
                  ColorUtil.withAlpha(HIGHLIGHT_COLOR, 80),
                  ColorUtil.withAlpha(HIGHLIGHT_COLOR, 190),
                  0.0,
                  false,
                  false,
                  8,
                  null
               );
               Vec3 vec = WorldUtils.centerOf(targetPos2);
               if (MetalDetectorMacroFeature.INSTANCE.getShowTracer()) {
                  WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, vec, HIGHLIGHT_COLOR, 0.0, false, 12, null);
               }

               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  vec.add(0.0, 1.5, 0.0),
                  NebulaChatLogger.resolveLabelComponent("Treasure \u00a7f" + NebulaRuntime.computeDistance(vec.distanceTo(player2.position()), 1) + "m"),
                  HIGHLIGHT_COLOR,
                  false,
                  0.0,
                  false,
                  0.0F,
                  null,
                  240,
                  null
               );
            }
         }
      }
   }

   public final Vec3 resolvePosition(int idx, int offset, int step) {
      Integer[] intVals = new Integer[]{0, 1, -1, 2, -2};
      Iterator it = CollectionsKt.listOf(intVals).iterator();

      Vec3 vec;
      vec = null;
      while (it.hasNext()) {
            int index = ((Number)it.next()).intValue();
            Vec3 vec2 = INSTANCE.resolvePosition(new BlockPos(idx, offset + index, step));
            if (vec2 == null) {
               continue;
            }

            vec = vec2;
            break;
         }

      return vec;
   }

   @Subscribe
   public final void onActionBarTitle(OverlayTitleEvent.ActionBarTitle actionBarTitle) {
      if (this.shouldMetalDetectorNow()) {
         MatchResult match = KotlinStringUtils.regexFind(MATCH_REGEX, NebulaRuntime.parseTextSecondary(actionBarTitle.getText().getString()));
         if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
               String str = (String)groups.get(1);
               if (str != null) {
                  Double parsedDouble = StringsKt.toDoubleOrNull(str);
                  if (parsedDouble != null) {
                     double value = parsedDouble;
                     List list = this.collectItems();
                     if (!list.isEmpty()) {
                        this.handleDetectorReading(new MetalDetectorSample(value, list, System.currentTimeMillis()));
                     }

                     return;
                  }
               }
            }
         }
      }
   }

   // $VF: Extended synchronized range to monitorexit
   @Subscribe
   public final void onSend(PacketEvent.Send send) {
      Packet packet = send.getPacket();
      if (packet instanceof ServerboundMovePlayerPacket) {
         ServerboundMovePlayerPacket serverboundMovePlayerPacket = (packet instanceof ServerboundMovePlayerPacket ? (ServerboundMovePlayerPacket)packet : null);
         if (serverboundMovePlayerPacket.hasPosition()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               LocalPlayer player2 = player;
               long nowNanos = System.nanoTime();
               ArrayDeque arrayDeque = queue;
               synchronized (arrayDeque) {
                  queue.addLast(new MetalDetectorSolver.DistanceSample(nowNanos, new Vec3(serverboundMovePlayerPacket.getX(player2.getX()), serverboundMovePlayerPacket.getY(player2.getY()), serverboundMovePlayerPacket.getZ(player2.getZ()))));

                  while (nowNanos - ((MetalDetectorSolver.DistanceSample)queue.first()).getLastTimestamp() > 5000000000L) {
                     queue.removeFirst();
                  }

               }
            }
         }
      }
   }

   private boolean shouldMetalDetectorNow() {
      return this.isMetalDetectorNow() && this.isMetalDetector();
   }

   public final Vec3 resolvePosition(BlockPos pos) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return null;
      } else {
         ClientLevel level2 = level;
         if (!level2.isLoaded(pos)) {
            return null;
         } else {
            BlockState blockState = level2.getBlockState(pos);
            VoxelShape collisionShape = blockState.getCollisionShape(level2, pos);
            Vec3 vec;
            if (!collisionShape.isEmpty()) {
               if (blockState.getBlock() instanceof ChestBlock) {
                  return null;
               }

               Vec3 vec2 = new Vec3((double)pos.getX() + 0.5, (double)pos.getY() + collisionShape.max(Axis.Y), (double)pos.getZ() + 0.5);
               vec = vec2.y - (double)pos.getY() <= 0.5 ? vec2 : null;
               if (vec == null) {
                  return null;
               }
            } else {
               BlockState blockState2 = level2.getBlockState(pos.below());
               VoxelShape collisionShape2 = blockState2.getCollisionShape(level2, pos.below());
               if (collisionShape2.isEmpty() || blockState2.getBlock() instanceof ChestBlock) {
                  return null;
               }

               Vec3 vec3 = new Vec3((double)pos.getX() + 0.5, (double)(pos.getY() - 1) + collisionShape2.max(Axis.Y), (double)pos.getZ() + 0.5);
               vec = vec3.y >= (double)pos.getY() ? vec3 : null;
               if (vec == null) {
                  return null;
               }
            }

            Vec3 vec4 = vec;
            return PathGeometryHelper.INSTANCE.hasStandingClearance(vec4) ? vec4 : null;
         }
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (this.isMetalDetector() && ACTIVE_MATCH_REGEX.matches(StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString())) {
         this.updateMetalDetectorSafe();
      }
   }

   static {

      INSTANCE = new MetalDetectorSolver();
      triangulationEstimate = new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.NO_DATA);
      MATCH_REGEX = new Regex("TREASURE: (\\d+(?:\\.\\d+)?)m");
      ACTIVE_MATCH_REGEX = new Regex("^You found .+ with your Metal Detector!$");
      HIGHLIGHT_COLOR = new Color(60, 220, 90);
      queue = new ArrayDeque();
      ITEMS = new ArrayList();
      orderedSet = new LinkedHashSet();
   }

   public static final TriStateAnswer resolveTriStateAnswer(MetalDetectorSolver metalDetectorSolver, BlockPos pos) {
      return metalDetectorSolver.resolveTriStateAnswer(pos);
   }

   private void updateMetalDetectorSafe() {
      double value = 0.0;
      double value2 = 0.0;
      long val;
      BlockPos pos;
      label86: {
         val = System.currentTimeMillis();
         pos = triangulationEstimate.getTargetPos();
         if (pos != null) {
            BlockPos pos2 = pos;
            pos = triangulationEstimate.isTriangulationEstimate() ? pos2 : null;
            if (pos != null) {
               break label86;
            }
         }

         Iterable iterable = orderedSet;
         Iterator it = iterable.iterator();
         if (!it.hasNext()) {
            pos = null;
         } else {
            Object obj = it.next();
            if (!it.hasNext()) {
               pos = (BlockPos)obj;
            } else {
               label67: {
                  BlockPos pos3 = (BlockPos)obj;
                  LocalPlayer player = MinecraftAccessor.getPlayer();
                  if (player != null) {
                     Vec3 vec = player.position();
                     if (vec != null) {
                        value = vec.distanceToSqr(WorldUtils.centerOf(pos3));
                        break label67;
                     }
                  }

                  value = 0.0;
               }

               double value3 = value;

               do {
                  Object item;
                  label60: {
                     item = it.next();
                     BlockPos pos4 = (BlockPos)item;
                     LocalPlayer player2 = MinecraftAccessor.getPlayer();
                     if (player2 != null) {
                        Vec3 vec2 = player2.position();
                        if (vec2 != null) {
                           value2 = vec2.distanceToSqr(WorldUtils.centerOf(pos4));
                           break label60;
                        }
                     }

                     value2 = 0.0;
                  }

                  double value4 = value2;
                  if (Double.compare(value3, value4) > 0) {
                     obj = item;
                     value3 = value4;
                  }
               } while (it.hasNext());

               pos = (BlockPos)obj;
            }
         }

      }

      activeTargetPos = pos;
      if (this.shouldMetalDetector() && MetalDetectorMacroFeature.INSTANCE.getShowTimeTaken() && activeLastTimestamp != 0L) {
         double value5 = NebulaRuntime.computeDistance((double)(val - activeLastTimestamp) / 1000.0, 1);
         TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(1, ((kotlin.jvm.functions.Function0) () -> MetalDetectorSolver.handleMetalDetector(value5)));
      }

      lastTimestamp = val;
      activeLastTimestamp = val;
      ITEMS.clear();
      orderedSet.clear();
      triangulationEstimate = new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.NO_DATA);
      TARGET_POSITION = null;
      detectorReading = null;
      currentTargetPos = null;
   }

   // $VF: Extended synchronized range to monitorexit
   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      ITEMS.clear();
      orderedSet.clear();
      triangulationEstimate = new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.NO_DATA);
      TARGET_POSITION = null;
      detectorReading = null;
      targetPos = null;
      activeTargetPos = null;
      lastTimestamp = 0L;
      activeLastTimestamp = 0L;
      currentTargetPos = null;
      ArrayDeque arrayDeque = queue;
      synchronized (arrayDeque) {
         queue.clear();
      }

      DivanChestRepository.INSTANCE.updateChestRepositoryNow();
   }

   private MetalDetectorSolver.TriangulationEstimate resolveTriangulationEstimate() {
      List items = DivanChestRepository.INSTANCE.getItems();
      MetalDetectorSolver.TriangulationEstimate triangulationEstimate2 = MetalDetectorTriangulator.INSTANCE
         .resolveComponent(ITEMS, DivanChestRepository.INSTANCE.getChestOffsets(), items, orderedSet, ((kotlin.jvm.functions.Function1) (_a0) -> MetalDetectorSolver.resolveTriStateAnswer((MetalDetectorSolver)(this), ((BlockPos) _a0))));
      if (triangulationEstimate2 == null) {
         triangulationEstimate2 = MetalDetectorTriangulator.INSTANCE
            .resolveComponent(ITEMS, MetalDetectorTriangulator.SearchBounds.COMPANION.getSearchBounds(), items, orderedSet, ((kotlin.jvm.functions.Function1) (_a0) -> MetalDetectorSolver.resolveTriStateAnswer((MetalDetectorSolver)(this), ((BlockPos) _a0))));
         if (triangulationEstimate2 == null) {
            triangulationEstimate2 = new MetalDetectorSolver.TriangulationEstimate(MetalDetectorSolver.EstimateConfidence.NO_DATA);
         }
      }

      return triangulationEstimate2;
   }


   private TriStateAnswer resolveTriStateAnswer(BlockPos pos) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return TriStateAnswer.UNKNOWN;
      } else {
         ClientLevel level2 = level;
         if (!level2.isLoaded(pos)) {
            return TriStateAnswer.UNKNOWN;
         } else {
            BlockState blockState = level2.getBlockState(pos.above());
            if (!blockState.getCollisionShape(level2, pos.above()).isEmpty() && !(blockState.getBlock() instanceof ChestBlock)) {
               return TriStateAnswer.NO;
            } else {
               return level2.getBlockState(pos).isAir() ? TriStateAnswer.UNKNOWN : TriStateAnswer.YES;
            }
         }
      }
   }

   private double resolvePosition(Vec3 vec, List list) {
      Iterable iterable = list;
      int idx = 0;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      int index = 0;

      for (Object item : iterable) {
         BlockPos pos = (BlockPos)item;
         list2.add(MetalDetectorSample.COMPANION.distanceToCandidate(vec, pos));
      }

      List list3 = (List)list2;
      int index2 = 0;
      idx = 0;
      int index3 = 0;

      for (int i = list3.size(); index3 < i; index3++) {
         index = index3 + 1;

         for (int j = list3.size(); index < j; index++) {
            idx++;
            if (Math.abs(((Number)list3.get(index3)).doubleValue() - ((Number)list3.get(index)).doubleValue()) > 0.15) {
               index2++;
            }
         }
      }

      return idx == 0 ? 0.0 : (double)index2 / (double)idx;
   }

   private void handleDetectorReading(MetalDetectorSample metalDetectorSample) {
      long val = metalDetectorSample.getTimestampMs() - lastTimestamp;
      if (val < 3000L) {
         boolean flag;
         if (activeTargetPos != null) {
            BlockPos pos = activeTargetPos;
            flag = metalDetectorSample.isConsistentWithCandidate(pos);
         } else {
            flag = false;
         }

         if (flag) {
            return;
         }
      }

      detectorReading = metalDetectorSample;
      Iterable iterable = ITEMS;
      boolean matched;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         matched = false;
      } else {
         Iterator it = iterable.iterator();

         matched = false;
         while (it.hasNext()) {

            Object obj = it.next();
            MetalDetectorSample metalDetectorSample2 = (MetalDetectorSample)obj;
            if (metalDetectorSample2.matchesSample(metalDetectorSample)) {
               matched = true;
               break;
            }
         }
      }

      if (!matched) {
         if (activeLastTimestamp == 0L) {
            activeLastTimestamp = metalDetectorSample.getTimestampMs();
         }

         ITEMS.add(metalDetectorSample);
         if (ITEMS.size() > 40) {
            ITEMS.remove(0);
         }

         this.updateMetalDetectorDirect();
      }
   }


   private void updateMetalDetectorDirect() {
      triangulationEstimate = this.resolveTriangulationEstimate();
      if (triangulationEstimate.getActiveCounter() >= 2 && ITEMS.size() > 2) {
         List list = CollectionsKt.takeLast(ITEMS, 2);
         ITEMS.clear();
         ITEMS.addAll(list);
         triangulationEstimate = this.resolveTriangulationEstimate();
      }
   }

   public final MetalDetectorSample getDetectorReading() {
      return detectorReading;
   }



   public static final class TriangulationEstimate {
      public final MetalDetectorSolver.EstimateConfidence estimateConfidence;
      public final BlockPos targetPos;
      public final List items;
      public final int counter;
      public final int activeCounter;

      public final int getActiveCounter() {
         return this.activeCounter;
      }

      public final MetalDetectorSolver.EstimateConfidence getEstimateConfidence() {
         return this.estimateConfidence;
      }

      public final List getItems() {
         return this.items;
      }

      public TriangulationEstimate(MetalDetectorSolver.EstimateConfidence estimateConfidence2, BlockPos targetPos2, List items2, int counter2, int activeCounter2) {
         this.estimateConfidence = estimateConfidence2;
         this.targetPos = targetPos2;
         this.items = items2;
         this.counter = counter2;
         this.activeCounter = activeCounter2;
      }

      public TriangulationEstimate(MetalDetectorSolver.EstimateConfidence estimateConfidence2, BlockPos pos, List list, int idx, int index, int offset, DefaultConstructorMarker defaultMarker) {
         if ((offset & 2) != 0) {
            pos = null;
         }

         if ((offset & 4) != 0) {
            list = CollectionsKt.emptyList();
         }

         if ((offset & 8) != 0) {
            idx = 0;
         }

         if ((offset & 16) != 0) {
            index = 0;
         }

         this(estimateConfidence2, pos, list, idx, index);
      }

      public final boolean isTriangulationEstimate() {
         return this.estimateConfidence == MetalDetectorSolver.EstimateConfidence.LIKELY || this.estimateConfidence == MetalDetectorSolver.EstimateConfidence.CONFIRMED;
      }

      public final int getCounter() {
         return this.counter;
      }

      public final BlockPos getTargetPos() {
         return this.targetPos;
      }
   
      public TriangulationEstimate(MetalDetectorSolver.EstimateConfidence estimateConfidence2) {
         this(estimateConfidence2, (BlockPos) null, (java.util.List) null, 0, 0, 30, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public TriangulationEstimate(MetalDetectorSolver.EstimateConfidence estimateConfidence2, BlockPos pos, java.util.List list, int idx) {
         this(estimateConfidence2, pos, list, idx, 0, 16, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static enum EstimateConfidence {
      NO_DATA,
      AMBIGUOUS,
      LIKELY,
      CONFIRMED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class DistanceSample {
      public final long lastTimestamp;
      public final Vec3 targetPosition;

      public final long getLastTimestamp() {
         return this.lastTimestamp;
      }

      public DistanceSample(long lastTimestamp2, Vec3 targetPosition2) {
         this.lastTimestamp = lastTimestamp2;
         this.targetPosition = targetPosition2;
      }

      public final Vec3 getTargetPosition() {
         return this.targetPosition;
      }
   }
}
