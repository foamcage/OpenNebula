package zip.nebula.client.feature.dungeonsolvers.puzzle;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.world.MixinMultiPlayerGameMode;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockPredictionHelper;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

public final class IceBoardGraph {
      public final Set trackedSet;
      public final BlockPos targetPos;
      public final BlockPos activeTargetPos;
      public final List items;
      public final Map entriesByKey;
      public final List activeItems;
      public final List currentItems;
      public final List primaryItems;
      public static final int COUNTER;

      public final List collectItems(Function0 action) {
         if (!this.items.isEmpty() && this.items.size() <= 63) {
            Integer intVal = (Integer)this.entriesByKey.get(this.targetPos);
            if (intVal != null) {
               int idx = intVal;
               intVal = (Integer)this.entriesByKey.get(this.activeTargetPos);
               if (intVal == null) {
                  return CollectionsKt.emptyList();
               } else {
                  int index = intVal;
                  Iterable items2 = this.items;
                  int index2 = 0;
                  int index3;
                  if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
                     index3 = 0;
                  } else {
                     int index4 = 0;

                     for (Object item : items2) {
                        BlockPos pos = (BlockPos)item;
                        if ((pos.getX() + pos.getZ() & 1) == 1) {
                           if (++index4 < 0) {
                              CollectionsKt.throwCountOverflow();
                           }
                        }
                     }

                     index3 = index4;
                  }

                  int index5 = index3;
                  int index6 = this.items.size() - index5;
                  index2 = this.targetPos.getX() + this.targetPos.getZ() & 1;
                  int index7 = this.activeTargetPos.getX() + this.activeTargetPos.getZ() & 1;
                  if (Math.abs(index5 - index6) <= 1 && (index5 != index6 || index2 != index7) && (index5 == index6 || index2 == index7 && index2 == 1 == index5 > index6)) {
                     long val = (1L << this.items.size()) - 1L;
                     int index8 = 0;
                     int count = this.items.size();

                     long[] longVals;
                     for (longVals = new long[count]; index8 < count; index8++) {
                        int[] idxs = (int[])this.currentItems.get(index8);
                        int[] idxs2 = idxs;
                        Collection list = new ArrayList();
                        int index9 = 0;

                        for (int i = idxs.length; index9 < i; index9++) {
                           int index10 = idxs2[index9];
                           if (index10 >= 0) {
                              list.add(index10);
                           }
                        }

                        List list2 = (List)list;
                        Iterable iterable = list2;
                        long val2 = 0L;
                        long val3 = val2;

                        for (Object item2 : iterable) {
                           int index11 = ((Number)item2).intValue();
                           val3 |= 1L << index11;
                        }

                        longVals[index8] = val3;
                     }

                     int[] idxs3 = new int[this.items.size()];
                     ObjectRef objectRef = new ObjectRef();
                     objectRef.element = CollectionsKt.emptyList();
                     IntRef intRef = new IntRef();
                     intRef.element = Integer.MAX_VALUE;
                     IntRef intRef2 = new IntRef();
                     long val4 = System.nanoTime() + 1000000000L;
                     BooleanRef booleanRef = new BooleanRef();
                     handleBooleanRef(booleanRef, intRef, intRef2, action, val4, idxs3, val, index, objectRef, this, longVals, idx, 1L << idx, 1, -1, false, 0);
                     return (List)objectRef.element;
                  } else {
                     return CollectionsKt.emptyList();
                  }
               }
            } else {
               return CollectionsKt.emptyList();
            }
         } else {
            return CollectionsKt.emptyList();
         }
      }

      private static final boolean canTimestampArray(long longVal, long[] longVals, int idx, long longVal2) {
         long val = longVal ^ longVal2 | 1L << idx;
         long val2 = 0L;
         long val3 = 1L << idx;

         while (val3 != 0L) {
            int index = Long.numberOfTrailingZeros(val3);
            val3 &= val3 - 1L;
            val2 |= 1L << index;
            val3 |= longVals[index] & val & ~val2;
         }

         return val2 == val;
      }

      public static final List collectItemsAlt(IceBoardGraph iceBoardGraph) {
         return iceBoardGraph.currentItems;
      }

      private static final void handleBooleanRef(
         BooleanRef booleanRef,
         IntRef intRef,
         IntRef intRef2,
         Function0 action,
         long longVal,
         int[] idxs,
         long longVal2,
         int idx,
         ObjectRef objectRef,
         IceBoardGraph iceBoardGraph,
         long[] longVals,
         int offset,
         long longVal3,
         int step,
         int cursor,
         boolean flag,
         int count
      ) {
         if (!booleanRef.element && count < intRef.element) {
            int index = intRef2.element++;
            if ((index & 1023) == 0) {
               action.invoke();
               if (System.nanoTime() >= longVal) {
                  booleanRef.element = true;
                  return;
               }
            }

            idxs[step - 1] = offset;
            if (longVal3 == longVal2) {
               if (offset == idx) {
                  intRef.element = count;
                  int[] idxs2 = idxs;
                  Collection list = new ArrayList(idxs.length);
                  int index2 = 0;

                  for (int i = idxs.length; index2 < i; index2++) {
                     int index3 = idxs2[index2];
                     list.add((BlockPos)iceBoardGraph.items.get(index3));
                  }

                  objectRef.element = (List)list;
               }
            } else if (offset != idx && canTimestampArray(longVal2, longVals, offset, longVal3)) {
               Iterable indices = CollectionsKt.getIndices(iceBoardGraph.activeItems);
               int index4 = 0;
               Collection list2 = new ArrayList();
               int index5 = 0;

               for (Object item : indices) {
                  int index6 = ((Number)item).intValue();
                  int index7 = ((int[])iceBoardGraph.currentItems.get(offset))[index6];
                  if (index7 >= 0 && (longVal3 & 1L << index7) == 0L) {
                     list2.add(item);
                  }
               }

               Iterable iterable = (List)list2;
               Comparator activeEntryComparator = ((java.util.Comparator) (first, second) -> IceBoardGraph.compareActiveEntryEntries(longVals, iceBoardGraph, offset, longVal3, first, second));
               List list3 = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            int cmpIdx = (activeEntryComparator).compare(_cmpA1, _cmpB1);
            int cmpIdx2;
            if (cmpIdx != 0) {
               cmpIdx2 = cmpIdx;
            } else {
               int cmpIdx3 = ((Number)_cmpA1).intValue();
               Comparable cmpComparable = cmpIdx3 == (cursor) ? 0 : 1;
               cmpIdx3 = ((Number)_cmpB1).intValue();
               Comparable cmpComparable2 = cmpComparable;
               cmpIdx2 = ComparisonsKt.compareValues(cmpComparable2, cmpIdx3 == (cursor) ? 0 : 1);
            }

            return cmpIdx2;
         }));
               Iterator it = list3.iterator();

               while (it.hasNext()) {
                  index4 = ((Number)it.next()).intValue();
                  int index8 = ((int[])iceBoardGraph.currentItems.get(offset))[index4];
                  boolean matched = cursor >= 0 && index4 != cursor;
                  index5 = matched ? 1 + (((Boolean)(((List)iceBoardGraph.primaryItems.get(offset)).get(cursor))).booleanValue() ? 0 : 5) + (flag ? 2 : 0) : 0;
                  handleBooleanRef(
                     booleanRef, intRef, intRef2, action, longVal, idxs, longVal2, idx, objectRef, iceBoardGraph, longVals, index8, longVal3 | 1L << index8, step + 1, index4, matched, count + index5
                  );
               }
            }
         }
      }



      public IceBoardGraph(Set set, Set trackedSet2, BlockPos targetPos2, BlockPos activeTargetPos2) {
         this.trackedSet = trackedSet2;
         this.targetPos = targetPos2;
         this.activeTargetPos = activeTargetPos2;
         this.items = CollectionsKt.toList(this.trackedSet);
         Iterable iterable = CollectionsKt.withIndex(this.items);
         int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16);
         Map map = new LinkedHashMap(idx);

         for (Object item : iterable) {
            IndexedValue indexed = (IndexedValue)item;
            Pair pair = TuplesKt.to(indexed.getValue(), indexed.getIndex());
            map.put(pair.getFirst(), pair.getSecond());
         }

         this.entriesByKey = map;
         this.activeItems = CollectionsKt.toList(Plane.HORIZONTAL);
         iterable = this.items;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item2 : iterable) {
            BlockPos pos = (BlockPos)item2;
            Iterable activeItems2 = this.activeItems;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(activeItems2, 10));

            for (Object item3 : activeItems2) {
               Direction direction = (Direction)item3;
               Integer intVal = (Integer)this.entriesByKey.get(pos.relative(direction));
               list2.add(intVal != null ? intVal : -1);
            }

            list.add(CollectionsKt.toIntArray((List)list2));
         }

         this.currentItems = (List)list;
         iterable = this.items;
         list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item4 : iterable) {
            BlockPos pos2 = (BlockPos)item4;
            Iterable activeItems3 = this.activeItems;
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(activeItems3, 10));

            for (Object item5 : activeItems3) {
               Direction direction2 = (Direction)item5;
               list3.add(!set.contains(pos2.relative(direction2)));
            }

            list.add((List)list3);
         }

         this.primaryItems = (List)list;
      }

      static {
         if (resolveBoardGraph() != 0) {
         }

         COUNTER = 8;
      }

      public static int resolveBoardGraph() {
         return 0;
      }


   public static int compareActiveEntryEntries(long[] capTarget, IceBoardGraph capExtra, int capArgC, long capArgD, Object obj, Object obj2) {
      int idx = ((Number)obj).intValue();
            Comparable comparable = Long.bitCount(
               capTarget[((int[])IceBoardGraph.collectItemsAlt(capExtra).get(capArgC))[idx]] & ~capArgD
            );
            idx = ((Number)obj2).intValue();
            Comparable comparable2 = comparable;
            return ComparisonsKt.compareValues(
               comparable2, Long.bitCount(capTarget[((int[])IceBoardGraph.collectItemsAlt(capExtra).get(capArgC))[idx]] & ~capArgD)
            );
   }
   }
