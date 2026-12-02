package zip.nebula.client.feature.slayer;

import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.slayer.inferno.InfernoMovementSimulator;
public final class InfernoHazardTracker {
   public static final InfernoHazardTracker INSTANCE = new InfernoHazardTracker();
   public static final IntRange INDEX_RANGE = new IntRange(1, 2);
   public static final Block DYED_TERRACOTTA_BLOCK = (Block)Blocks.DYED_TERRACOTTA.red();
   public static final Block PRIMARY_DYED_TERRACOTTA_BLOCK = (Block)Blocks.DYED_TERRACOTTA.black();
   public static final List items;
   public static final List primaryItems;
   public static final List secondaryItems;
   public static final Color accentColor = ColorUtil.withAlpha(Color.RED, 200);
   public static final Color primaryAccentColor = ColorUtil.withAlpha(Color.ORANGE, 200);
   public static final Color secondaryAccentColor = ColorUtil.withAlpha(Color.GRAY, 200);
   public static final InfernoHazardTracker.AlternateStateData nestedState = new InfernoHazardTracker.AlternateStateData(5, 7, 8, 22);
   public static final InfernoHazardTracker.AlternateStateData primaryNestedState = new InfernoHazardTracker.AlternateStateData(39, 44, 45, 70);
   public static final HashMap entryMap = new HashMap();
   public static final HashMap primaryEntryMap = new HashMap();
   public static final ArrayList entries = new ArrayList();
   public static final ArrayList primaryEntries = new ArrayList();
   public static final ArrayList secondaryEntries = new ArrayList();
   public static final ArrayDeque pendingQueue = new ArrayDeque();
   public static int count;
   public static LivingEntity targetEntity;
   public static double distance;
   public static double primaryDistance;
   public static double secondaryDistance;
   public static boolean enabled;
   public static List alternateItems = CollectionsKt.emptyList();
   public static long timestamp = -1L;
   public static long primaryTimestamp = -1L;
   public static InfernoHazardTracker.AlternateStateData secondaryNestedState = nestedState;
   public static InfernoHazardTracker.SecondaryStateData alternateNestedState;
   public static InfernoHazardTracker.SecondaryStateData fallbackNestedState;
   public static List fallbackItems = CollectionsKt.emptyList();
   public static boolean primaryEnabled;
   public static long secondaryTimestamp;
   public static long alternateTimestamp = -1L;
   public static long fallbackTimestamp = -1L;
   public static double alternateDistance;
   public static Double value;
   public static double fallbackDistance = 2.9;

   public final boolean isState() {
      return fallbackTimestamp >= 0L;
   }

   public final Double getValue() {
      return value;
   }

   private double resolveDistance() {
      Double distancePrimary = ServerPingTracker.INSTANCE.getDistancePrimary();
      double value2 = distancePrimary.doubleValue();
      return ((value2 > 0.0 ? distancePrimary : null) != null ? value2 > 0.0 ? distancePrimary : null : 170.0) / 50.0;
   }

   public final void processBlockPos(
      BlockPos pos, BlockState blockState, BlockState blockState2
   ) {
      long timestamp2 = InfernoBossController.INSTANCE.getTimestamp();
      long val = this.resolveTimestamp(pos.getX(), pos.getZ());
      if (Objects.equals(blockState2.getBlock(), DYED_TERRACOTTA_BLOCK)) {
         if (!blockState.isAir()) {
            entries.add(TuplesKt.to(pos.immutable(), timestamp2));
         }
      } else if (blockState2.getBlock() instanceof BaseFireBlock) {
         InfernoHazardTracker.PositionEntry positionEntry = (InfernoHazardTracker.PositionEntry)entryMap.get(val);
         if (positionEntry == null) {
            positionEntry = null;
         } else {
            InfernoHazardTracker.PositionEntry positionEntry2 = positionEntry;
            positionEntry = !positionEntry2.isPrimaryEnabled() && positionEntry2.getBlockPos().getY() == pos.getY() - 1 ? positionEntry2 : null;
         }

         InfernoHazardTracker.PositionEntry positionEntry3 = positionEntry;
         if (positionEntry3 != null) {
            this.registerTimestamp(val, positionEntry3, timestamp2);
         } else {
            Map map = primaryEntryMap;
            Long val2 = val;
            InfernoHazardTracker.PositionEntry positionEntry4 = new InfernoHazardTracker.PositionEntry(pos.below().immutable(), (double)timestamp2, (double)(timestamp2 + (long)65), true, false);
            map.put(val2, positionEntry4);
         }
      } else if (blockState.getBlock() instanceof BaseFireBlock) {
         boolean flag;
         label89: {
            InfernoHazardTracker.PositionEntry positionEntry5 = (InfernoHazardTracker.PositionEntry)primaryEntryMap.get(val);
            if (positionEntry5 != null) {
               BlockPos blockPos = positionEntry5.getBlockPos();
               if (blockPos != null) {
                  flag = blockPos.getY() == pos.getY() - 1;
                  break label89;
               }
            }

            flag = false;
         }

         if (flag) {
            primaryEntryMap.remove(val);
         }
      } else if (Objects.equals(blockState.getBlock(), PRIMARY_DYED_TERRACOTTA_BLOCK) && !Objects.equals(blockState2.getBlock(), PRIMARY_DYED_TERRACOTTA_BLOCK)) {
         InfernoHazardTracker.PositionEntry positionEntry6 = (InfernoHazardTracker.PositionEntry)entryMap.get(val);
         if (positionEntry6 != null) {
            InfernoHazardTracker.PositionEntry positionEntry7 = positionEntry6;
            positionEntry6 = !positionEntry7.isPrimaryEnabled() && positionEntry7.getBlockPos().getY() == pos.getY() ? positionEntry7 : null;
            if (positionEntry6 != null) {
               InfernoHazardTracker.PositionEntry positionEntry8 = positionEntry6;
               INSTANCE.registerTimestamp(val, positionEntry8, timestamp2);
            }
         }
      }
   }

   public final void applyDamageQuazii(String str) {
      if (str.contains("true damage from Quazii's beam")) {
         alternateTimestamp = InfernoBossController.INSTANCE.getTimestamp();
         LocalPlayer player = MinecraftAccessor.getPlayer();
         String text = ((player != null) && (player.onGround())) ? "on the ground" : "in the air";
         String text2 = "Inferno Hazards";
         String text3 = text;
         LocalPlayer player2 = MinecraftAccessor.getPlayer();
         Double value2;
         if (player2 != null) {
            LocalPlayer player3 = player2;
            String text4 = "Inferno Hazards";
            Double value3 = NebulaRuntime.computeDistance(player3.getY() - distance, 2);
            text2 = text4;
            text3 = text;
            value2 = value3;
         } else {
            value2 = null;
         }

         NebulaChatLogger.logText(text2, "Hit by the beam " + text3 + " with the feet " + value2 + " over its floor, ignoring it for 25t");
      }
   }

   public final void processTarget() {
      secondaryTimestamp = InfernoBossController.INSTANCE.getTimestamp();
      alternateDistance = this.resolveDistance() + 2.4;
      final kotlin.jvm.functions.Function1 captured1 = positionEntry -> InfernoHazardTracker.isState((InfernoHazardTracker.PositionEntry) positionEntry);
      entryMap.values().removeIf(((java.util.function.Predicate) arg -> InfernoHazardTracker.isTransformCallback(captured1, arg)));
      final kotlin.jvm.functions.Function1 captured2 = positionEntry -> InfernoHazardTracker.isStatePrimary((InfernoHazardTracker.PositionEntry) positionEntry);
      primaryEntryMap.values().removeIf(((java.util.function.Predicate) arg -> InfernoHazardTracker.isTransformCallbackPrimary(captured2, arg)));
      final kotlin.jvm.functions.Function1 captured3 = primaryPositionEntry -> InfernoHazardTracker.isStateAlt((InfernoHazardTracker.PrimaryPositionEntry) primaryPositionEntry);
      secondaryEntries.removeIf(((java.util.function.Predicate) arg -> InfernoHazardTracker.isTransformCallbackSecondary(captured3, arg)));
      this.processTargetPrimary();
      if (count > 0) {
         NebulaChatLogger.logText("Inferno Hazards", count + " pit cells ignited");
      }

      count = 0;
      IntRange intRange = INDEX_RANGE;
      int first = intRange.getFirst();
      int last = intRange.getLast();
      int count2 = SlayerQuestTracker.INSTANCE.getCount();
      if (!(first <= count2) || (count2 > last)) {
         this.processTargetSecondary();
         this.processTargetAlternate();
      }
   }

   public final void applyWorldRenderer(Render3DEvent render3DEvent) {
      if (InfernoBossController.INSTANCE.getTimestamp() - secondaryTimestamp <= 2L) {
         double value2 = alternateDistance + (double)render3DEvent.getTickDelta();
         Color color = value != null ? accentColor : primaryAccentColor;
         Iterable iterable = this.resolveItemsAlt(value2);

         for (Object item : iterable) {
            InfernoHazardTracker.PrimaryStateData primaryStateData = (InfernoHazardTracker.PrimaryStateData)item;
            INSTANCE.processWorldRenderer(render3DEvent, primaryStateData, color);
         }

         iterable = this.resolveItemsPrimary(value2);

         for (Object item2 : iterable) {
            InfernoHazardTracker.PrimaryStateData primaryStateData2 = (InfernoHazardTracker.PrimaryStateData)item2;
            INSTANCE.processWorldRenderer(render3DEvent, primaryStateData2, secondaryAccentColor);
         }
      }
   }

   private void processWorldRenderer(Render3DEvent render3DEvent, InfernoHazardTracker.PrimaryStateData primaryStateData, Color color) {
      if (!primaryStateData.isEnabled()) {
         double value2 = Math.toRadians((primaryStateData.getExtendedDistance() + primaryStateData.getInternalDistance()) / (double)2);
         double value3 = primaryStateData.getDistance() + Math.cos(value2) * primaryStateData.getDirectDistance();
         double value4 = primaryStateData.getPrimaryDistance() + Math.sin(value2) * primaryStateData.getDirectDistance();
         Vec3[] vecs = new Vec3[]{
            new Vec3(primaryStateData.getDistance(), primaryStateData.getAlternateDistance(), primaryStateData.getPrimaryDistance()),
            new Vec3(value3, primaryStateData.getAlternateDistance(), value4),
            new Vec3(value3, primaryStateData.getFallbackDistance(), value4),
            new Vec3(primaryStateData.getDistance(), primaryStateData.getFallbackDistance(), primaryStateData.getPrimaryDistance()),
            new Vec3(primaryStateData.getDistance(), primaryStateData.getAlternateDistance(), primaryStateData.getPrimaryDistance())
         };
         WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, CollectionsKt.listOf(vecs), color, 2.0, false);
      }
   }

   private List resolveItems(int idx) {
      double value2 = (double)idx + alternateDistance;
      return CollectionsKt.plus(INSTANCE.resolveItemsAlt(value2), INSTANCE.resolveItemsPrimary(value2));
   }

   private List resolveItemsAlt(double doubleVal) {
      if (targetEntity != null) {
         LivingEntity livingEntity = targetEntity;
         LivingEntity livingEntity2 = primaryTimestamp >= 0L
               && (double)secondaryTimestamp + doubleVal - (double)primaryTimestamp >= (double)secondaryNestedState.getCount()
               && (fallbackTimestamp < 0L || (double)secondaryTimestamp + doubleVal <= (double)(fallbackTimestamp + (long)24))
            ? livingEntity
            : null;
         if (livingEntity2 != null) {
            LivingEntity livingEntity3 = livingEntity2;
            Iterable iterable = this.resolveItemsAlt(doubleVal, (double)secondaryTimestamp + doubleVal - (double)primaryTimestamp);
            Collection list = new ArrayList();

            for (Object item : iterable) {
               Pair pair = (Pair)item;
               double value2 = ((Number)pair.component1()).doubleValue();
               double value3 = ((Number)pair.component2()).doubleValue();
               Iterable iterable2 = INSTANCE.resolveItems(livingEntity3.getX(), livingEntity3.getZ(), distance, primaryDistance, secondaryDistance, value2, value3);
               CollectionsKt.addAll(list, iterable2);
            }

            return (List)list;
         }
      }

      return CollectionsKt.emptyList();
   }

   private List resolveItemsPrimary(double doubleVal) {
      Iterable iterable = alternateItems;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         InfernoHazardTracker.StateData stateData = (InfernoHazardTracker.StateData)item;
         Iterable iterable2 = INSTANCE.resolveItems(
            stateData.getDistance(),
            stateData.getPrimaryDistance(),
            stateData.getSecondaryDistance(),
            stateData.getAlternateDistance(),
            stateData.getFallbackDistance(),
            stateData.getExtendedDistance() + 2.5 * doubleVal - 3.0,
            stateData.getExtendedDistance() + 3.3 * doubleVal + 3.0
         );
         CollectionsKt.addAll(list, iterable2);
      }

      return (List)list;
   }

   private List resolveItems(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5, double doubleVal6, double doubleVal7) {
      InfernoHazardTracker.PrimaryStateData[] primaryStateDatas = new InfernoHazardTracker.PrimaryStateData[]{
         new InfernoHazardTracker.PrimaryStateData(doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5, doubleVal6, doubleVal7, false),
         new InfernoHazardTracker.PrimaryStateData(doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5, doubleVal6 + 180.0, doubleVal7 + 180.0, true)
      };
      return CollectionsKt.listOf(primaryStateDatas);
   }

   public final boolean isBoundingBox(AABB bounds, AABB bounds2, int idx, boolean flag) {
      if (alternateTimestamp >= 0L && secondaryTimestamp + (long)idx < alternateTimestamp + (long)25) {
         return false;
      } else {
         AABB bounds3 = bounds.minmax(bounds2);
         double value2 = Math.max(bounds.minY, bounds2.minY);
         Iterable iterable = this.resolveItems(idx);
         boolean matched;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = false;
         } else {
            Iterator it = iterable.iterator();

            matched = false;
            while (it.hasNext()) {

               Object obj = it.next();
               InfernoHazardTracker.PrimaryStateData primaryStateData = (InfernoHazardTracker.PrimaryStateData)obj;
               if ((flag || !primaryStateData.isEnabled())
                  && value2 > primaryStateData.getSecondaryDistance() - 1.8
                  && bounds3.minY < primaryStateData.getSecondaryDistance() + 2.3
                  && INSTANCE.resolveDistance(bounds3, primaryStateData, 0.1 + 0.08 * Math.min((double)idx + alternateDistance, 8.0)) < 0.4) {
                  matched = true;
                  break;
               }
            }
         }

         return matched;
      }
   }

   public static boolean invokeWithDefaults(InfernoHazardTracker infernoHazardTracker, AABB bounds, AABB bounds2, int idx, boolean flag, int index, Object obj) {
      if ((index & 8) != 0) {
         flag = true;
      }

      return infernoHazardTracker.isBoundingBox(bounds, bounds2, idx, flag);
   }

   public final boolean isBoundingBox(AABB bounds, AABB bounds2, int idx) {
      if (alternateTimestamp >= 0L && secondaryTimestamp + (long)idx < alternateTimestamp + (long)25) {
         return false;
      } else {
         AABB bounds3 = bounds.minmax(bounds2);
         double value2 = Math.max(bounds.minY, bounds2.minY);
         Iterable iterable = this.resolveItems(idx);
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               InfernoHazardTracker.PrimaryStateData primaryStateData = (InfernoHazardTracker.PrimaryStateData)obj;
               if (value2 > primaryStateData.getSecondaryDistance() - 1.8 && bounds3.minY < primaryStateData.getSecondaryDistance() + 0.75 && INSTANCE.resolveDistance(bounds3, primaryStateData, 0.1) < 0.1) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      }
   }

   public final Vec3 resolvePosition(double doubleVal, double doubleVal2) {
      if (targetEntity != null) {
         LivingEntity livingEntity = targetEntity;
         if ((value != null ? livingEntity : null) != null) {
            LivingEntity livingEntity2 = (value != null ? livingEntity : null);
            double value2 = Math.atan2(doubleVal2 - livingEntity2.getZ(), doubleVal - livingEntity2.getX());
            return new Vec3(Math.sin(value2), 0.0, -Math.cos(value2));
         }
      }

      return null;
   }

   public final boolean isBoundingBox(AABB bounds, AABB bounds2, double doubleVal, double doubleVal2, AABB bounds3) {
      return invokeWithDefaults(this, bounds, bounds2, doubleVal, doubleVal2, bounds3, false, 32, null) || invokeWithDefaultsPrimary(this, bounds, bounds2, doubleVal, doubleVal2, bounds3, false, 32, null);
   }

   public static boolean invokeWithDefaults(InfernoHazardTracker infernoHazardTracker, AABB bounds, AABB bounds2, double doubleVal, double doubleVal2, AABB bounds3, int idx, Object obj) {
      if ((idx & 16) != 0) {
         bounds3 = null;
      }

      return infernoHazardTracker.isBoundingBox(bounds, bounds2, doubleVal, doubleVal2, bounds3);
   }

   public final boolean isBoundingBox(AABB bounds, AABB bounds2, double doubleVal, double doubleVal2, AABB bounds3, boolean flag) {
      return this.isLookupMap(entryMap, bounds, bounds2, doubleVal, doubleVal2, bounds3, flag);
   }

   public static boolean invokeWithDefaults(InfernoHazardTracker infernoHazardTracker, AABB bounds, AABB bounds2, double doubleVal, double doubleVal2, AABB bounds3, boolean flag, int idx, Object obj) {
      if ((idx & 16) != 0) {
         bounds3 = null;
      }

      if ((idx & 32) != 0) {
         flag = false;
      }

      return infernoHazardTracker.isBoundingBox(bounds, bounds2, doubleVal, doubleVal2, bounds3, flag);
   }

   public final boolean isBoundingBoxPrimary(AABB bounds, AABB bounds2, double doubleVal, double doubleVal2, AABB bounds3, boolean flag) {
      return this.isLookupMap(primaryEntryMap, bounds, bounds2, doubleVal, doubleVal2, bounds3, flag);
   }

   public static boolean invokeWithDefaultsPrimary(InfernoHazardTracker infernoHazardTracker, AABB bounds, AABB bounds2, double doubleVal, double doubleVal2, AABB bounds3, boolean flag, int idx, Object obj) {
      if ((idx & 16) != 0) {
         bounds3 = null;
      }

      if ((idx & 32) != 0) {
         flag = false;
      }

      return infernoHazardTracker.isBoundingBoxPrimary(bounds, bounds2, doubleVal, doubleVal2, bounds3, flag);
   }

   public final BlockPos resolveBlockPos(AABB bounds) {
      Iterable iterable = this.computeItems(bounds, entryMap);
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         InfernoHazardTracker.PositionEntry positionEntry = (InfernoHazardTracker.PositionEntry)item;
         if (!positionEntry.isPrimaryEnabled() && positionEntry.getPrimaryDistance() > (double)secondaryTimestamp) {
            obj = item;
            break;
         }
      }

      return (InfernoHazardTracker.PositionEntry)obj != null ? ((InfernoHazardTracker.PositionEntry)obj).getBlockPos() : null;
   }

   public final boolean isBoundingBox(AABB bounds) {
      Iterable iterable = this.computeItems(bounds, primaryEntryMap);
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            InfernoHazardTracker.PositionEntry positionEntry = (InfernoHazardTracker.PositionEntry)obj;
            if (positionEntry.getDistance() <= (double)secondaryTimestamp && positionEntry.getPrimaryDistance() > (double)secondaryTimestamp) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   public final BlockPos resolveBlockPos(int idx, int offset) {
      Object obj = null;
      boolean flag = false;
      Iterable iterable = primaryItems;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      int index = 0;

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         int index2 = ((Number)pair.component1()).intValue();
         int index3 = ((Number)pair.component2()).intValue();
         list.add(TuplesKt.to(idx + index2, offset + index3));
      }

      iterable = (List)list;
      Iterator it = iterable.iterator();

      Object item3;
      item3 = null;
      while (it.hasNext()) {

         label58: {
            obj = it.next();
            Pair pair2 = (Pair)obj;
            int index4 = ((Number)pair2.component1()).intValue();
            int index5 = ((Number)pair2.component2()).intValue();
            if (INSTANCE.isCount(index4, index5)) {
               Iterable iterable2 = items;
               int index6;
               if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                  index6 = 0;
               } else {
                  int index7 = 0;

                  for (Object item2 : iterable2) {
                     Pair pair3 = (Pair)item2;
                     int index8 = ((Number)pair3.component1()).intValue();
                     int index9 = ((Number)pair3.component2()).intValue();
                     if (INSTANCE.isCount(index4 + index8, index5 + index9)) {
                        if (++index7 < 0) {
                           CollectionsKt.throwCountOverflow();
                        }
                     }
                  }

                  index6 = index7;
               }

               if (index6 >= 2) {
                  flag = true;
                  break label58;
               }
            }

            flag = false;
         }

         if (flag) {
            item3 = obj;
            break;
         }
      }

      Pair pair4 = (Pair)item3;
      if (pair4 != null) {
         int index10 = ((Number)pair4.component1()).intValue();
         index = ((Number)pair4.component2()).intValue();
         item3 = ((InfernoHazardTracker.PositionEntry)entryMap.get(INSTANCE.resolveTimestamp(index10, index))).getBlockPos();
      } else {
         item3 = null;
      }

      return ((BlockPos)(item3));
   }

   public final List resolveItems(int idx, Vec3 vec) {
      Iterable iterable = CollectionsKt.plus(entryMap.values(), primaryEntryMap.values());
      Collection list = new ArrayList();

      for (Object item : iterable) {
         InfernoHazardTracker.PositionEntry positionEntry = (InfernoHazardTracker.PositionEntry)item;
         if (positionEntry.getPrimaryDistance() > (double)secondaryTimestamp && positionEntry.getDistance() < (double)(secondaryTimestamp + (long)idx)) {
            list.add(item);
         }
      }

      iterable = (List)list;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item2 : iterable) {
         InfernoHazardTracker.PositionEntry positionEntry2 = (InfernoHazardTracker.PositionEntry)item2;
         double value2 = positionEntry2.isPrimaryEnabled() ? 1.5 : 0.0;
         list.add(
            new AABB(
               (double)positionEntry2.getBlockPos().getX() - 0.3,
               (double)positionEntry2.getBlockPos().getY() + 0.4 - value2,
               (double)positionEntry2.getBlockPos().getZ() - 0.3,
               (double)(positionEntry2.getBlockPos().getX() + 1) + 0.3,
               (double)positionEntry2.getBlockPos().getY() + 2.0 + value2,
               (double)(positionEntry2.getBlockPos().getZ() + 1) + 0.3
            )
         );
      }

      iterable = (List)list;
      list = new ArrayList();

      for (Object item3 : iterable) {
         AABB bounds = (AABB)item3;
         if (!bounds.contains(vec)) {
            list.add(item3);
         }
      }

      iterable = (List)list;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item4 : iterable) {
         AABB bounds2 = (AABB)item4;
         list.add(new SpatialRegion.Box(bounds2));
      }

      return (List)list;
   }

   public final void resetState() {
      entryMap.clear();
      primaryEntryMap.clear();
      entries.clear();
      primaryEntries.clear();
      secondaryEntries.clear();
      count = 0;
      alternateTimestamp = -1L;
      alternateItems = CollectionsKt.emptyList();
      this.processTargetFallback();
   }

   private boolean isLookupMap(Map map, AABB bounds, AABB bounds2, double doubleVal, double doubleVal2, AABB bounds3, boolean flag) {
      AABB bounds4 = bounds.minmax(bounds2);
      double value2 = Math.max(bounds.minY, bounds2.minY);
      int idx = (int)Math.floor(bounds4.minX);
      int index = (int)Math.floor(bounds4.maxX - 1.0E-6);
      for (; idx <= index; idx++) {
            int index2 = (int)Math.floor(bounds4.minZ);
            int index3 = (int)Math.floor(bounds4.maxZ - 1.0E-6);
            for (; index2 <= index3; index2++) {
                  boolean matched;
                  label82: {
                     label62:
                     if (!flag) {
                        if (bounds3 != null) {
                           int index4 = (int)Math.floor(bounds3.minX);
                           if ((idx <= (int)Math.floor(bounds3.maxX - 1.0E-6)) && (index4 <= idx)) {
                              index4 = (int)Math.floor(bounds3.minZ);
                              if ((index2 <= (int)Math.floor(bounds3.maxZ - 1.0E-6)) && (index4 <= index2)) {
                                 break label62;
                              }
                           }
                        }

                        matched = false;
                        break label82;
                     }

                     matched = true;
                  }

                  boolean matched2 = matched;
                  if (this.hasState((InfernoHazardTracker.PositionEntry)map.get(this.resolveTimestamp(idx, index2)), matched2, value2, bounds4.minY, doubleVal, doubleVal2)) {
                     return true;
                  }

            }

      }

      return false;
   }

   private boolean hasState(InfernoHazardTracker.PositionEntry positionEntry, boolean flag, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      if (positionEntry != null && (!flag || !(positionEntry.getDistance() <= (double)secondaryTimestamp)) && !(doubleVal4 <= positionEntry.getDistance()) && !(doubleVal3 >= positionEntry.getPrimaryDistance())) {
         double value2 = positionEntry.isPrimaryEnabled() ? 1.5 : 0.0;
         return doubleVal >= (double)positionEntry.getBlockPos().getY() + 0.4 - value2 && doubleVal2 < (double)positionEntry.getBlockPos().getY() + 2.0 + value2;
      } else {
         return false;
      }
   }

   private List computeItems(AABB bounds, Map map) {
      ArrayList list = new ArrayList();
      int idx = (int)Math.floor(bounds.minX);
      int index = (int)Math.floor(bounds.maxX - 1.0E-6);
      for (; idx <= index; idx++) {
            int index2 = (int)Math.floor(bounds.minZ);
            int index3 = (int)Math.floor(bounds.maxZ - 1.0E-6);
            for (; index2 <= index3; index2++) {
                  InfernoHazardTracker.PositionEntry positionEntry = (InfernoHazardTracker.PositionEntry)map.get(this.resolveTimestamp(idx, index2));
                  if (positionEntry != null) {
                     InfernoHazardTracker.PositionEntry positionEntry2 = positionEntry;
                     if (bounds.minY >= (double)positionEntry2.getBlockPos().getY() + 0.4 && bounds.minY < (double)positionEntry2.getBlockPos().getY() + 2.0) {
                        list.add(positionEntry2);
                     }
                  }

            }

      }

      return list;
   }

   private boolean isCount(int idx, int index) {
      InfernoHazardTracker.PositionEntry positionEntry = (InfernoHazardTracker.PositionEntry)entryMap.get(this.resolveTimestamp(idx, index));
      boolean flag;
      if (positionEntry != null) {
         InfernoHazardTracker.PositionEntry positionEntry2 = positionEntry;
         flag = !positionEntry2.isPrimaryEnabled() && positionEntry2.getPrimaryDistance() > (double)secondaryTimestamp;
      } else {
         flag = false;
      }

      return flag;
   }

   private void registerTimestamp(long longVal, InfernoHazardTracker.PositionEntry positionEntry, long longVal2) {
      if (!positionEntry.isEnabled()) {
         entryMap.put(
            longVal, new InfernoHazardTracker.PositionEntry(positionEntry.getBlockPos(), (double)longVal2 - this.resolveDistance() - (double)1, (double)(longVal2 + (long)55), true, false)
         );
         int idx = count++;
      }
   }

   private void processTargetPrimary() {
      Iterable iterable = entries;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         Pair pair2 = (Pair)item;
         if (secondaryTimestamp - ((Number)pair2.getSecond()).longValue() <= 95L) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      entries.clear();
      iterable = list2;

      for (Object item2 : iterable) {
         Pair pair3 = (Pair)item2;
         BlockPos pos = (BlockPos)pair3.component1();
         long val = ((Number)pair3.component2()).longValue();
         entryMap.put(
            INSTANCE.resolveTimestamp(pos.getX(), pos.getZ()),
            new InfernoHazardTracker.PositionEntry(pos, (double)(val + (long)19), (double)(val + (long)95), false, false)
         );
      }

      CollectionsKt.addAll(primaryEntries, list2);
      final kotlin.jvm.functions.Function1 captured4 = pair -> InfernoHazardTracker.isPair((kotlin.Pair) pair);
      primaryEntries.removeIf(((java.util.function.Predicate) arg -> InfernoHazardTracker.isTransformCallbackAlternate(captured4, arg)));
      Iterable iterable2 = primaryEntries;
      Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

      for (Object item3 : iterable2) {
         Pair pair4 = (Pair)item3;
         list3.add(INSTANCE.resolveTimestamp(((BlockPos)pair4.getFirst()).getX(), ((BlockPos)pair4.getFirst()).getZ()));
      }

      HashSet set = CollectionsKt.toHashSet((List)list3);
      Iterable iterable3 = primaryEntries;

      for (Object item4 : iterable3) {
         Pair pair5 = (Pair)item4;
         BlockPos pos2 = (BlockPos)pair5.component1();
         long val2 = ((Number)pair5.component2()).longValue();
         Iterable iterable4 = items;
         int idx;
         if (iterable4 instanceof Collection && ((Collection)iterable4).isEmpty()) {
            idx = 0;
         } else {
            int index = 0;

            for (Object item5 : iterable4) {
               Pair pair6 = (Pair)item5;
               int index2 = ((Number)pair6.component1()).intValue();
               int index3 = ((Number)pair6.component2()).intValue();
               if (set.contains(INSTANCE.resolveTimestamp(pos2.getX() + index2, pos2.getZ() + index3))) {
                  if (++index < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            idx = index;
         }

         if (idx >= 2) {
            iterable4 = secondaryEntries;
            boolean matched;
            if (iterable4 instanceof Collection && ((Collection)iterable4).isEmpty()) {
               matched = true;
            } else {
               Iterator it = iterable4.iterator();

               matched = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  InfernoHazardTracker.PrimaryPositionEntry primaryPositionEntry = (InfernoHazardTracker.PrimaryPositionEntry)obj;
                  if (INSTANCE.isState(primaryPositionEntry, pos2)) {
                     matched = false;
                     break;
                  }
               }
            }

            if (matched) {
               INSTANCE.recordIgnitedPitCell(pos2, val2);
            }
         }
      }
   }

   private final void recordIgnitedPitCell(BlockPos pos, long longVal) {
      secondaryEntries.add(new InfernoHazardTracker.PrimaryPositionEntry(pos, longVal));
      for (Object outer : secondaryItems) {
         Pair p1 = (Pair) outer;
         int dx = ((Number) p1.component1()).intValue();
         int dz = ((Number) p1.component2()).intValue();
         for (Object inner : primaryItems) {
            Pair p2 = (Pair) inner;
            int ox = ((Number) p2.component1()).intValue();
            int oz = ((Number) p2.component2()).intValue();
            int x = pos.getX() + dx + ox;
            int z = pos.getZ() + dz + oz;
            long key = this.resolveTimestamp(x, z);
            InfernoHazardTracker.PositionEntry existing = (InfernoHazardTracker.PositionEntry) entryMap.get(key);
            if (existing == null || existing.isPrimaryEnabled()) {
               entryMap.put(
                  key,
                  new InfernoHazardTracker.PositionEntry(new BlockPos(x, pos.getY(), z), (double) (longVal + 23L), (double) (longVal + 105L), false, true)
               );
            }
         }
      }
      NebulaChatLogger.logText("Inferno Hazards", "Wave at " + pos.toShortString() + ": " + (secondaryItems.size() * primaryItems.size()) + " corner cells predicted");
   }

   private boolean isState(InfernoHazardTracker.PrimaryPositionEntry primaryPositionEntry, BlockPos pos) {
      Iterable iterable = CollectionsKt.plus(CollectionsKt.listOf(TuplesKt.to(0, 0)), secondaryItems);
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            Pair pair = (Pair)obj;
            int idx = ((Number)pair.component1()).intValue();
            int index = ((Number)pair.component2()).intValue();
            if (Math.abs(pos.getX() - primaryPositionEntry.getBlockPos().getX() - idx) <= 2 && Math.abs(pos.getZ() - primaryPositionEntry.getBlockPos().getZ() - index) <= 2) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   private void processTargetSecondary() {
      LivingEntity livingEntity = (LivingEntity)InfernoBossController.INSTANCE.getEntries().get(InfernoBossController.QuaziiKind.QUAZII);
      if (livingEntity != null) {
         LivingEntity livingEntity2 = livingEntity;
         livingEntity = !Objects.equals(livingEntity2, targetEntity) ? livingEntity2 : null;
         if (livingEntity != null) {
            LivingEntity livingEntity3 = livingEntity;
            INSTANCE.processTargetFallback();
            targetEntity = livingEntity3;
            timestamp = secondaryTimestamp;
         }
      }

      if (targetEntity != null) {
         LivingEntity livingEntity4 = targetEntity;
         if (!MobHeadTextureUtil.matchesEntityAlt(livingEntity4)) {
            NebulaChatLogger.logText("Inferno Hazards", "Beam ended (Quazii #" + livingEntity4.getId() + " removed)");
            this.processTargetFallback();
         } else {
            if (fallbackTimestamp < 0L && livingEntity4.isDeadOrDying()) {
               fallbackTimestamp = secondaryTimestamp;
               NebulaChatLogger.logText("Inferno Hazards", "Quazii #" + livingEntity4.getId() + " died, its beam sweeps on for about 24t");
            }

            if (primaryTimestamp < 0L) {
               if (livingEntity4.getVehicle() != null) {
                  return;
               }

               secondaryNestedState = secondaryTimestamp == timestamp ? primaryNestedState : nestedState;
               primaryTimestamp = secondaryTimestamp;
            }

            Double value2 = InfernoMovementSimulator.INSTANCE.findStandableFloorY(livingEntity4.getX(), livingEntity4.getZ(), livingEntity4.getY(), 3.5);
            distance = value2 != null ? value2 : livingEntity4.getY();
            primaryDistance = distance + 0.425;
            secondaryDistance = distance + 2.3;
            this.processTargetEntity(livingEntity4);
            value = this.resolveValue();
            if (alternateNestedState == null) {
               this.processTargetEntityPrimary(livingEntity4);
            }
         }
      }
   }

   private void processTargetEntity(LivingEntity livingEntity) {
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(livingEntity.getBoundingBox().inflate(1.5));
      List list = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(sequence, InfernoHazardTracker.Holder.INSTANCE), ((kotlin.jvm.functions.Function1) guardian -> InfernoHazardTracker.hasGuardian((Guardian) guardian))));
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         Guardian guardian2 = (Guardian)item;
         LivingEntity activeAttackTarget = guardian2.getActiveAttackTarget();
         if (activeAttackTarget != null) {
            LivingEntity livingEntity2 = activeAttackTarget;
            list2.add(livingEntity2);
         }
      }

      List list3 = (List)list2;
      InfernoHazardTracker.SecondaryStateData secondaryStateData = (InfernoHazardTracker.SecondaryStateData)pendingQueue.lastOrNull();
      if (list3.isEmpty()) {
         if (secondaryStateData != null && secondaryTimestamp - secondaryStateData.getTimestamp() == 5L) {
            NebulaChatLogger.logText("Inferno Hazards", "Beam lost, predicting");
         }
      } else {
         List list4 = this.resolveItemsPrimaryAlt(list);
         primaryDistance = CollectionsKt.minOrThrow((Iterable<Double>) list4);
         secondaryDistance = CollectionsKt.maxOrThrow((Iterable<Double>) list4);
         Iterable iterable2 = list3;
         Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item2 : iterable2) {
            LivingEntity livingEntity3 = (LivingEntity)item2;
            list5.add(livingEntity3.getZ());
         }

         double value2 = CollectionsKt.averageOfDouble((List)list5) - livingEntity.getZ();
         Iterable iterable3 = list3;
         Collection list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));

         for (Object item3 : iterable3) {
            LivingEntity livingEntity4 = (LivingEntity)item3;
            list6.add(livingEntity4.getX());
         }

         double value3 = CollectionsKt.averageOfDouble((List)list6) - livingEntity.getX();
         double value4 = Math.toDegrees(Math.atan2(value2, value3));
         Double value5 = this.resolveValue();
         double value6 = value5 != null ? value5 : value4;
         InfernoHazardTracker.SecondaryStateData secondaryStateData2 = new InfernoHazardTracker.SecondaryStateData(secondaryTimestamp, value6 + Mth.wrapDegrees(value4 - value6));
         if (secondaryStateData != null && secondaryTimestamp - secondaryStateData.getTimestamp() > 5L) {
            long val = secondaryTimestamp - secondaryStateData.getTimestamp();
            double value7 = NebulaRuntime.computeDistance(secondaryStateData2.getDistance() - value6, 1);
            long val2 = val;
            NebulaChatLogger.logText("Inferno Hazards", "Beam back after " + val2 + "t, " + value7 + " degrees off the prediction");
         }

         pendingQueue.addLast(secondaryStateData2);
         if (pendingQueue.size() > 6) {
            pendingQueue.removeFirst();
         }

         InfernoHazardTracker.SecondaryStateData secondaryStateData3 = alternateNestedState;
         if (alternateNestedState == null) {
            alternateNestedState = secondaryStateData2;
            double value8 = NebulaRuntime.computeDistance(secondaryStateData2.getDistance(), 1);
            long val3 = secondaryTimestamp - timestamp;
            List list7 = INSTANCE.resolveItemsExtra(list);
            List list8 = INSTANCE.resolveItemsExtra(list3);
            double value9 = NebulaRuntime.computeDistance(primaryDistance - distance, 2);
            double value10 = NebulaRuntime.computeDistance(secondaryDistance - distance, 2);
            double value11 = value9;
            List list9 = list8;
            List list10 = list7;
            long val4 = val3;
            double value12 = value8;
            NebulaChatLogger.logText(
               "Inferno Hazards",
               "Beam seen at "
                  + value12
                  + " degrees, "
                  + val4
                  + "t after the spawn, guardians "
                  + list10
                  + ", stands "
                  + list9
                  + ", beams "
                  + value11
                  + " to "
                  + value10
                  + " over its floor"
            );
            secondaryStateData3 = secondaryStateData2;
         }

         InfernoHazardTracker.SecondaryStateData secondaryStateData4 = secondaryStateData3;
         if (fallbackNestedState == null && Math.abs(secondaryStateData2.getDistance() - secondaryStateData4.getDistance()) > 1.0) {
            fallbackNestedState = secondaryStateData2;
         }

         if (fallbackNestedState != null) {
            InfernoHazardTracker.SecondaryStateData secondaryStateData5 = fallbackNestedState;
            InfernoHazardTracker.SecondaryStateData secondaryStateData6 = secondaryTimestamp - secondaryStateData5.getTimestamp() >= 10L ? secondaryStateData5 : null;
            if (secondaryStateData6 != null) {
               InfernoHazardTracker.SecondaryStateData secondaryStateData7 = secondaryStateData6;
               fallbackDistance = RangesKt.coerceIn((secondaryStateData2.getDistance() - secondaryStateData7.getDistance()) / (double)(secondaryTimestamp - secondaryStateData7.getTimestamp()), 2.5, 3.3);
               enabled = true;
            }
         }
      }
   }

   private List resolveItemsExtra(List list) {
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         LivingEntity livingEntity = (LivingEntity)item;
         list2.add(NebulaRuntime.computeDistance(livingEntity.getY() - distance, 2));
      }

      return CollectionsKt.sorted(CollectionsKt.distinct((List)list2));
   }

   private List resolveItemsPrimaryAlt(List list) {
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         Guardian guardian = (Guardian)item;
         Double[] doubleVals = new Double[]{guardian.getEyeY(), null};
         Double[] doubleVals2 = doubleVals;
         byte sizeDp = 1;
         LivingEntity activeAttackTarget = guardian.getActiveAttackTarget();
         Double value2;
         if (activeAttackTarget != null) {
            LivingEntity livingEntity = activeAttackTarget;
            byte sizeDp2 = 1;
            Double value3 = livingEntity.getY() + (double)(livingEntity.getBbHeight() / (float)2);
            doubleVals2 = doubleVals;
            sizeDp = sizeDp2;
            value2 = value3;
         } else {
            value2 = null;
         }

         doubleVals2[sizeDp] = value2;
         Iterable iterable2 = CollectionsKt.listOfNotNull(doubleVals);
         CollectionsKt.addAll(list2, iterable2);
      }

      return (List)list2;
   }

   private Double resolveValue() {
      Double value2;
      if (pendingQueue.isEmpty()) {
         value2 = null;
      } else {
         Iterable iterable = pendingQueue;
         double value3 = 0.0;

         for (Object item : iterable) {
            InfernoHazardTracker.SecondaryStateData secondaryStateData = (InfernoHazardTracker.SecondaryStateData)item;
            double value4 = secondaryStateData.getDistance() + fallbackDistance * (double)(secondaryTimestamp - secondaryStateData.getTimestamp());
            value3 += value4;
         }

         value2 = value3 / (double)pendingQueue.size();
      }

      return value2;
   }

   private void processTargetEntityPrimary(LivingEntity livingEntity) {
      double value2 = MinecraftAccessor.getPlayer().getX() - livingEntity.getX();
      List list;
      if (Math.abs(value2) < 0.3) {
         Double[] doubleVals = new Double[]{-90.0, 90.0};
         list = CollectionsKt.listOf(doubleVals);
      } else {
         list = value2 < 0.0 ? CollectionsKt.listOf(Double.valueOf(-90.0)) : CollectionsKt.listOf(Double.valueOf(90.0));
      }

      fallbackItems = list;
      if (!primaryEnabled && secondaryTimestamp >= primaryTimestamp + (long)secondaryNestedState.getCount()) {
         primaryEnabled = true;
         String str = fallbackItems.size() == 2 ? "north or south" : (((Number)fallbackItems.get(0)).doubleValue() == -90.0 ? "north" : "south");
         String text = secondaryNestedState == primaryNestedState ? "spawned unmounted" : "dismounted";
         int id = livingEntity.getId();
         NebulaChatLogger.logText("Inferno Hazards", "Beam start predicted " + str + " of Quazii #" + id + " (" + text + ")");
      }
   }

   private void processTargetAlternate() {
      LivingEntity livingEntity = targetEntity;
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(MinecraftAccessor.getPlayer().getBoundingBox().inflate(12.0));
      sequence = SequencesKt.filter(SequencesKt.filter(sequence, InfernoHazardTracker.PrimaryHolder.INSTANCE), ((kotlin.jvm.functions.Function1) guardian -> InfernoHazardTracker.hasTargetEntity(livingEntity, (Guardian) guardian)));
      Map map = new LinkedHashMap();

      for (Object item : KotlinResultUtils.iterable(sequence)) {
         Guardian guardian2 = (Guardian)item;
         Long val = INSTANCE.resolveTimestamp((int)Math.floor(guardian2.getX() * (double)2), (int)Math.floor(guardian2.getZ() * (double)2));
         Object obj = map.get(val);
         Object item3;
         if (obj == null) {
            List list = new ArrayList();
            map.put(val, list);
            item3 = list;
         } else {
            item3 = obj;
         }

         List list2 = (List)item3;
         list2.add(item);
      }

      Iterable values = map.values();
      Collection list3 = new ArrayList();

      for (Object item2 : values) {
         List list4 = (List)item2;
         Iterable iterable = list4;
         Iterator it = iterable.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         }

         Object item4 = it.next();
         Object item5;
         if (!it.hasNext()) {
            item5 = item4;
         } else {
            Guardian guardian3 = (Guardian)item4;
            Comparable y = guardian3.getY();

            do {
               Object item6 = it.next();
               Guardian guardian4 = (Guardian)item6;
               Comparable y2 = guardian4.getY();
               if (y.compareTo(y2) > 0) {
                  item4 = item6;
                  y = y2;
               }
            } while (it.hasNext());

            item5 = item4;
         }

         Guardian guardian5 = (Guardian)item5;
         item5 = guardian5.getActiveAttackTarget();
         if (item5 == null) {
            item5 = null;
         } else {
            LivingEntity livingEntity2 = (LivingEntity)item5;
            Double value2 = Math.hypot(livingEntity2.getX() - guardian5.getX(), livingEntity2.getZ() - guardian5.getZ());
            double value3 = value2.doubleValue();
            item5 = value3 > 0.0 ? value2 : null;
            if ((value3 > 0.0 ? value2 : null) != null) {
               double value4 = ((Number)(item5)).doubleValue();
               double value5 = (livingEntity2.getX() - guardian5.getX()) / value4;
               value3 = (livingEntity2.getZ() - guardian5.getZ()) / value4;
               List list5 = INSTANCE.resolveItemsPrimaryAlt(list4);
               item5 = new InfernoHazardTracker.StateData(
                  guardian5.getX() - value5,
                  guardian5.getZ() - value3,
                  guardian5.getY(),
                  CollectionsKt.minOrThrow((Iterable<Double>) list5),
                  CollectionsKt.maxOrThrow((Iterable<Double>) list5),
                  Math.toDegrees(Math.atan2(value3, value5))
               );
            } else {
               item5 = null;
            }
         }

         if (item5 != null) {
            InfernoHazardTracker.StateData stateData = (InfernoHazardTracker.StateData)item5;
            list3.add(stateData);
         }
      }

      List list6 = (List)list3;
      if (list6.size() > alternateItems.size()) {
         NebulaChatLogger.logText("Inferno Hazards", "Unowned beam seen (" + list6.size() + " near)");
      }

      alternateItems = list6;
   }

   private void processTargetFallback() {
      targetEntity = null;
      enabled = false;
      timestamp = -1L;
      primaryTimestamp = -1L;
      secondaryNestedState = nestedState;
      pendingQueue.clear();
      alternateNestedState = null;
      fallbackNestedState = null;
      fallbackItems = CollectionsKt.emptyList();
      primaryEnabled = false;
      value = null;
      fallbackDistance = 2.9;
      fallbackTimestamp = -1L;
   }

   private List resolveItemsAlt(double doubleVal, double doubleVal2) {
      Double value2 = value;
      if (value2 != null) {
         double value3 = value2.doubleValue();
         double value4 = enabled ? RangesKt.coerceAtLeast(fallbackDistance - 0.2, 2.5) : 2.5;
         double value5 = enabled ? RangesKt.coerceAtMost(fallbackDistance + 0.2, 3.3) : 3.3;
         return CollectionsKt.listOf(TuplesKt.to(value3 + value4 * doubleVal - 3.0, value3 + value5 * doubleVal + 3.0));
      } else if (doubleVal2 < (double)secondaryNestedState.getPrimaryCount()) {
         return CollectionsKt.emptyList();
      } else {
         Iterable iterable = fallbackItems;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            double value6 = ((Number)item).doubleValue();
            list.add(
               TuplesKt.to(
                  value6 - 3.0 + 2.5 * Math.max(0.0, doubleVal2 - (double)secondaryNestedState.getAlternateCount()),
                  value6 + 3.0 + 3.3 * Math.max(0.0, doubleVal2 - (double)secondaryNestedState.getSecondaryCount())
               )
            );
         }

         return (List)list;
      }
   }

   private double resolveDistance(AABB bounds, InfernoHazardTracker.PrimaryStateData primaryStateData, double doubleVal) {
      double distance2 = primaryStateData.getDistance();
      double primaryDistance2 = primaryStateData.getPrimaryDistance();
      double value2 = this.computeDistance(bounds, distance2, primaryDistance2);
      if (value2 == 0.0) {
         return -0.4;
      } else {
         double value3 = Math.toDegrees(Math.atan2(bounds.getCenter().z - primaryDistance2, bounds.getCenter().x - distance2));
         DoubleRef doubleRef = new DoubleRef();
         doubleRef.element = Double.POSITIVE_INFINITY;
         DoubleRef doubleRef2 = new DoubleRef();
         doubleRef2.element = Double.NEGATIVE_INFINITY;
         processDistance(primaryDistance2, distance2, value3, doubleRef, doubleRef2, bounds.minX, bounds.minZ);
         processDistance(primaryDistance2, distance2, value3, doubleRef, doubleRef2, bounds.minX, bounds.maxZ);
         processDistance(primaryDistance2, distance2, value3, doubleRef, doubleRef2, bounds.maxX, bounds.minZ);
         processDistance(primaryDistance2, distance2, value3, doubleRef, doubleRef2, bounds.maxX, bounds.maxZ);
         double value4 = Math.toDegrees(Math.asin(Math.min(1.0, doubleVal / value2)));
         double value5 = value3 + (doubleRef.element + doubleRef2.element) / (double)2;
         double value6 = Math.abs(Mth.wrapDegrees(value5 - (primaryStateData.getExtendedDistance() + primaryStateData.getInternalDistance()) / (double)2))
            - (primaryStateData.getInternalDistance() - primaryStateData.getExtendedDistance()) / (double)2
            - value4
            - (doubleRef2.element - doubleRef.element) / (double)2;
         return Math.max(value2 - primaryStateData.getDirectDistance(), Math.toRadians(value6) * value2);
      }
   }

   private double computeDistance(AABB bounds, double doubleVal, double doubleVal2) {
      return Math.hypot(Math.max(0.0, Math.max(bounds.minX - doubleVal, doubleVal - bounds.maxX)), Math.max(0.0, Math.max(bounds.minZ - doubleVal2, doubleVal2 - bounds.maxZ)));
   }

   private long resolveTimestamp(int idx, int index) {
      return (long)idx << 32 | (long)index & 4294967295L;
   }

   private static final void processDistance(double doubleVal, double doubleVal2, double doubleVal3, DoubleRef doubleRef, DoubleRef doubleRef2, double doubleVal4, double doubleVal5) {
      double value2 = Mth.wrapDegrees(Math.toDegrees(Math.atan2(doubleVal5 - doubleVal, doubleVal4 - doubleVal2)) - doubleVal3);
      doubleRef.element = Math.min(doubleRef.element, value2);
      doubleRef2.element = Math.max(doubleRef2.element, value2);
   }

   public static final boolean isState(InfernoHazardTracker.PositionEntry positionEntry) {
      return positionEntry.getPrimaryDistance() < (double)secondaryTimestamp;
   }

   public static final boolean isTransformCallback(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean isStatePrimary(InfernoHazardTracker.PositionEntry positionEntry) {
      return positionEntry.getPrimaryDistance() < (double)secondaryTimestamp;
   }

   public static final boolean isTransformCallbackPrimary(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean isStateAlt(InfernoHazardTracker.PrimaryPositionEntry primaryPositionEntry) {
      return secondaryTimestamp - primaryPositionEntry.getTimestamp() > 30L;
   }

   public static final boolean isTransformCallbackSecondary(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean isPair(Pair pair) {
      return secondaryTimestamp - ((Number)pair.getSecond()).longValue() > 3L;
   }

   public static final boolean isTransformCallbackAlternate(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean hasGuardian(Guardian guardian) {
      return guardian.getActiveAttackTarget() != null;
   }

   public static final boolean hasTargetEntity(LivingEntity livingEntity, Guardian guardian) {
      return guardian.getActiveAttackTarget() != null && (livingEntity == null || Math.hypot(guardian.getX() - livingEntity.getX(), guardian.getZ() - livingEntity.getZ()) > 2.5);
   }

   static {
      Pair[] pairs = new Pair[]{TuplesKt.to(1, 0), TuplesKt.to(-1, 0), TuplesKt.to(0, 1), TuplesKt.to(0, -1)};
      items = CollectionsKt.listOf(pairs);
      primaryItems = CollectionsKt.plus(CollectionsKt.listOf(TuplesKt.to(0, 0)), items);
      pairs = new Pair[]{TuplesKt.to(-3, -3), TuplesKt.to(-3, 3), TuplesKt.to(3, -3), TuplesKt.to(3, 3)};
      secondaryItems = CollectionsKt.listOf(pairs);
   }

public static final class Holder implements Function1 {
      public static final InfernoHazardTracker.Holder INSTANCE = new InfernoHazardTracker.Holder();

      public final Boolean resolveActive(Object obj) {
         return obj instanceof Guardian;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive(obj);
      }
   }

   public static final class PrimaryHolder implements Function1 {
      public static final InfernoHazardTracker.PrimaryHolder INSTANCE = new InfernoHazardTracker.PrimaryHolder();

      public final Boolean resolveActive(Object obj) {
         return obj instanceof Guardian;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive(obj);
      }
   }

   public static final class StateData {
      public final double distance;
      public final double primaryDistance;
      public final double secondaryDistance;
      public final double alternateDistance;
      public final double fallbackDistance;
      public final double extendedDistance;

      public StateData(double distance2, double primaryDistance2, double secondaryDistance2, double alternateDistance2, double fallbackDistance2, double extendedDistance2) {
         this.distance = distance2;
         this.primaryDistance = primaryDistance2;
         this.secondaryDistance = secondaryDistance2;
         this.alternateDistance = alternateDistance2;
         this.fallbackDistance = fallbackDistance2;
         this.extendedDistance = extendedDistance2;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final double getPrimaryDistance() {
         return this.primaryDistance;
      }

      public final double getSecondaryDistance() {
         return this.secondaryDistance;
      }

      public final double getAlternateDistance() {
         return this.alternateDistance;
      }

      public final double getFallbackDistance() {
         return this.fallbackDistance;
      }

      public final double getExtendedDistance() {
         return this.extendedDistance;
      }
   }

   public static final class PositionEntry {
      public final BlockPos blockPos;
      public final double distance;
      public final double primaryDistance;
      public final boolean enabled;
      public final boolean primaryEnabled;

      public PositionEntry(BlockPos blockPos2, double distance2, double primaryDistance2, boolean enabled2, boolean primaryEnabled2) {
         this.blockPos = blockPos2;
         this.distance = distance2;
         this.primaryDistance = primaryDistance2;
         this.enabled = enabled2;
         this.primaryEnabled = primaryEnabled2;
      }

      public final BlockPos getBlockPos() {
         return this.blockPos;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final double getPrimaryDistance() {
         return this.primaryDistance;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final boolean isPrimaryEnabled() {
         return this.primaryEnabled;
      }
   }

   public static final class PrimaryStateData {
      public final double distance;
      public final double primaryDistance;
      public final double secondaryDistance;
      public final double alternateDistance;
      public final double fallbackDistance;
      public final double extendedDistance;
      public final double internalDistance;
      public final boolean enabled;
      public final double directDistance;

      public PrimaryStateData(double distance2, double primaryDistance2, double secondaryDistance2, double alternateDistance2, double fallbackDistance2, double extendedDistance2, double internalDistance2, boolean enabled2) {
         super();
         this.distance = distance2;
         this.primaryDistance = primaryDistance2;
         this.secondaryDistance = secondaryDistance2;
         this.alternateDistance = alternateDistance2;
         this.fallbackDistance = fallbackDistance2;
         this.extendedDistance = extendedDistance2;
         this.internalDistance = internalDistance2;
         this.enabled = enabled2;
         this.directDistance = this.enabled ? 1.2 : 9.5;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final double getPrimaryDistance() {
         return this.primaryDistance;
      }

      public final double getSecondaryDistance() {
         return this.secondaryDistance;
      }

      public final double getAlternateDistance() {
         return this.alternateDistance;
      }

      public final double getFallbackDistance() {
         return this.fallbackDistance;
      }

      public final double getExtendedDistance() {
         return this.extendedDistance;
      }

      public final double getInternalDistance() {
         return this.internalDistance;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final double getDirectDistance() {
         return this.directDistance;
      }
   }

   public static final class SecondaryStateData {
      public final long timestamp;
      public final double distance;

      public SecondaryStateData(long timestamp2, double distance2) {
         this.timestamp = timestamp2;
         this.distance = distance2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final double getDistance() {
         return this.distance;
      }
   }

   public static final class AlternateStateData {
      public final int count;
      public final int primaryCount;
      public final int secondaryCount;
      public final int alternateCount;

      public AlternateStateData(int count2, int primaryCount2, int secondaryCount2, int alternateCount2) {
         this.count = count2;
         this.primaryCount = primaryCount2;
         this.secondaryCount = secondaryCount2;
         this.alternateCount = alternateCount2;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      public final int getAlternateCount() {
         return this.alternateCount;
      }
   }

   public static final class PrimaryPositionEntry {
      public final BlockPos blockPos;
      public final long timestamp;

      public PrimaryPositionEntry(BlockPos blockPos2, long timestamp2) {
         this.blockPos = blockPos2;
         this.timestamp = timestamp2;
      }

      public final BlockPos getBlockPos() {
         return this.blockPos;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }
   }
}
