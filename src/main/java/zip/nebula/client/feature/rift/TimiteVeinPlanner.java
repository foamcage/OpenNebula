package zip.nebula.client.feature.rift;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.InventoryEvents.AutoItemUseEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.inventoryqol.custom.AutoCrafter;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.CraftingIngredient;
import zip.nebula.client.skyblock.item.CraftingRecipe;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.Direction;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftStorageDepositTask;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZone;
import zip.nebula.client.feature.rift.snake.TimiteHudOverlay;

public final class TimiteVeinPlanner {
      public final List pos;
      public final Rotation nextIndex;
      public final Map entriesByKey;
      public final Map activeEntriesByKey;
      public final Map currentEntriesByKey;
      public final int counter;
      public List items;
      public double threshold;
      public int activeCounter;
      public double activeThreshold;
      public int currentCounter;
      public boolean active;

      public TimiteVeinPlanner(List list, int idx) {
         Iterable iterable = list;
         Comparator timiteNodeComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         BlockPos cmpPos = (BlockPos)_cmpA1;
         Comparable cmpX = cmpPos.getX();
         cmpPos = (BlockPos)_cmpB1;
         Comparable cmpComparable = cmpX;
         return ComparisonsKt.compareValues(cmpComparable, cmpPos.getX());
      });
         timiteNodeComparator = new TimiteVeinPlanner.PrimaryHeightComparator(timiteNodeComparator);
         this.pos = CollectionsKt.sortedWith(iterable, new TimiteVeinPlanner.CoordinateComparator(timiteNodeComparator));
         this.nextIndex = Rotation.COMPANION.getRotationSecondary();
         Iterable iterable2 = list;
         LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable2, 10)), 16));
         Map map2 = map;

         for (Object item : iterable2) {
            BlockPos pos2 = (BlockPos)item;
            Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(
               Rotation.COMPANION, WorldUtils.centerOf(pos2), null, 2, null
            );
            map2.put(item, rotation);
         }

         this.entriesByKey = map2;
         Iterable iterable3 = list;
         map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable3, 10)), 16));
         map2 = map;

         for (Object item2 : iterable3) {
            BlockPos pos3 = (BlockPos)item2;
            Iterable iterable4 = list;
            Collection list2 = new ArrayList();

            for (Object item3 : iterable4) {
               BlockPos pos4 = (BlockPos)item3;
               if (this.canBlockPos(pos3, pos4)) {
                  list2.add(item3);
               }
            }

            List list3 = (List)list2;
            map2.put(item2, list3);
         }

         this.activeEntriesByKey = map2;
         Map activeEntriesByKey2 = this.activeEntriesByKey;
         Map map3 = new LinkedHashMap(MapsKt.mapCapacity(activeEntriesByKey2.size()));
         Iterable entries = activeEntriesByKey2.entrySet();
         Map map4 = map3;

         for (Object item4 : entries) {
            Entry entry = (Entry)item4;
            iterable = (Iterable)entry.getKey();
            Entry entry2 = (Entry)item4;
            Object obj = iterable;
            BlockPos key = (BlockPos)entry2.getKey();
            List value = (List)entry2.getValue();
            Iterable iterable5 = value;
            Comparator currentEntryComparator = ((java.util.Comparator) (first, second) -> TimiteVeinPlanner.compareCurrentEntryEntries(this, key, first, second));
            currentEntryComparator = new TimiteVeinPlanner.ActiveEntryComparator(currentEntryComparator, this, key);
            currentEntryComparator = new TimiteVeinPlanner.CurrentHeightComparator(currentEntryComparator);
            currentEntryComparator = new TimiteVeinPlanner.SecondaryHeightComparator(currentEntryComparator);
            List list4 = CollectionsKt.sortedWith(iterable5, new TimiteVeinPlanner.HeightComparator(currentEntryComparator));
            map4.put(obj, list4);
         }

         this.currentEntriesByKey = map4;
         this.counter = Math.min(idx, list.size());
         this.items = CollectionsKt.emptyList();
         this.threshold = Double.MAX_VALUE;
         this.activeCounter = Integer.MAX_VALUE;
         this.activeThreshold = Double.MAX_VALUE;
      }

      public final List getItems() {
         if (this.pos.size() <= 1) {
            return this.pos;
         } else {
            Iterable pos2 = this.pos;
            Comparator sizeComparator = ((java.util.Comparator) (first, second) -> TimiteVeinPlanner.compareSizeEntries(this, first, second));
            sizeComparator = new TimiteVeinPlanner.EntryComparator(sizeComparator, this);
            sizeComparator = new TimiteVeinPlanner.ActiveCoordinateComparator(sizeComparator);
            sizeComparator = new TimiteVeinPlanner.ActiveHeightComparator(sizeComparator);

            for (BlockPos pos3 : ((Iterable<BlockPos>)(CollectionsKt.sortedWith(pos2, new TimiteVeinPlanner.CurrentCoordinateComparator(sizeComparator))))) {
               this.handleBlockPos(pos3);
               if (this.active || this.currentCounter >= 100000) {
                  break;
               }
            }

            return this.items;
         }
      }

      private void handleBlockPos(BlockPos pos2) {
         BlockPos[] posArr = new BlockPos[]{pos2};
         List list = CollectionsKt.mutableListOf(posArr);
         BlockPos[] posArr2 = new BlockPos[]{pos2};
         Set set = SetsKt.mutableSetOf(posArr2);
         ArrayDeque arrayDeque = new ArrayDeque();
         int idx = this.currentCounter++;
         this.handleItems(list);
         if (list.size() == this.counter) {
            this.active = true;
         } else {
            arrayDeque.addLast(new TimiteVeinPlanner.SearchFrame(pos2));

            while (!arrayDeque.isEmpty() && this.currentCounter < 100000) {
               TimiteVeinPlanner.SearchFrame searchFrame = (TimiteVeinPlanner.SearchFrame)arrayDeque.last();
               List value = (List)MapsKt.getValue(this.currentEntriesByKey, searchFrame.getPos());
               if (searchFrame.getNextIndex() >= value.size()) {
                  arrayDeque.removeLast();
                  set.remove(list.removeLast());
               } else {
                  int nextIndex2 = searchFrame.getNextIndex();
                  searchFrame.setNextIndex(nextIndex2 + 1);
                  BlockPos pos3 = (BlockPos)value.get(nextIndex2);
                  if (set.add(pos3)) {
                     list.add(pos3);
                     nextIndex2 = this.currentCounter++;
                     this.handleItems(list);
                     if (list.size() == this.counter) {
                        this.active = true;
                        return;
                     }

                     arrayDeque.addLast(new TimiteVeinPlanner.SearchFrame(pos3));
                  }
               }
            }
         }
      }

      private void handleItems(List list) {
         double value = (double)((Rotation)MapsKt.getValue(this.entriesByKey, CollectionsKt.first(list))).computeDistance(this.nextIndex);
         int idx = 0;
         double value2 = value;
         int index = 1;

         for (int i = list.size(); index < i; index++) {
            BlockPos pos2 = (BlockPos)list.get(index - 1);
            BlockPos pos3 = (BlockPos)list.get(index);
            idx += this.resolveBlockPos(pos2, pos3);
            value2 += (double)((Rotation)MapsKt.getValue(this.entriesByKey, pos3)).computeDistance((Rotation)MapsKt.getValue(this.entriesByKey, pos2));
         }

         boolean flag = list.size() > this.items.size()
            || list.size() == this.items.size() && value < this.threshold
            || list.size() == this.items.size() && value == this.threshold && idx < this.activeCounter
            || list.size() == this.items.size() && value == this.threshold && idx == this.activeCounter && value2 < this.activeThreshold;
         if (flag) {
            this.items = CollectionsKt.toList(list);
            this.threshold = value;
            this.activeCounter = idx;
            this.activeThreshold = value2;
         }
      }

      private boolean canBlockPos(BlockPos pos2, BlockPos pos3) {
         return !Objects.equals(pos2, pos3)
            && Math.abs(pos2.getX() - pos3.getX()) <= 1
            && Math.abs(pos2.getY() - pos3.getY()) <= 1
            && Math.abs(pos2.getZ() - pos3.getZ()) <= 1;
      }

      private int resolveBlockPos(BlockPos pos2, BlockPos pos3) {
         int idx = pos2.getX() - pos3.getX();
         int index = pos2.getY() - pos3.getY();
         int index2 = pos2.getZ() - pos3.getZ();
         return idx * idx + index * index + index2 * index2;
      }

      public static final int resolveTimiteVeinPlanner(TimiteVeinPlanner timiteVeinPlanner, BlockPos pos2, BlockPos pos3) {
         return timiteVeinPlanner.resolveBlockPos(pos2, pos3);
      }

      public static final Map buildMapEntriesByKey(TimiteVeinPlanner timiteVeinPlanner) {
         return timiteVeinPlanner.entriesByKey;
      }

      public static final Map buildMapEntriesByKeyNow(TimiteVeinPlanner timiteVeinPlanner) {
         return timiteVeinPlanner.activeEntriesByKey;
      }

      public static final Rotation resolveRotation(TimiteVeinPlanner timiteVeinPlanner) {
         return timiteVeinPlanner.nextIndex;
      }

      public static final class EntryComparator implements Comparator {
         public final Comparator comparator;
         public final TimiteVeinPlanner this$0;

         public EntryComparator(Comparator comparator2, TimiteVeinPlanner this0) {
            this.comparator = comparator2;
            this.this$0 = this0;
         }

         @Override
         public final int compare(Object obj, Object obj2) {
            int idx = this.comparator.compare(obj, obj2);
            int index;
            if (idx != 0) {
               index = idx;
            } else {
               BlockPos pos2 = (BlockPos)obj;
               Comparable comparable = ((Rotation)MapsKt.getValue(TimiteVeinPlanner.buildMapEntriesByKey(this.this$0), pos2))
                  .computeDistance(TimiteVeinPlanner.resolveRotation(this.this$0));
               pos2 = (BlockPos)obj2;
               Comparable comparable2 = comparable;
               index = ComparisonsKt.compareValues(
                  comparable2,
                  ((Rotation)MapsKt.getValue(TimiteVeinPlanner.buildMapEntriesByKey(this.this$0), pos2))
                     .computeDistance(TimiteVeinPlanner.resolveRotation(this.this$0))
               );
            }

            return index;
         }
      }

      public static final class CoordinateComparator implements Comparator {
         public final Comparator comparator;

         public CoordinateComparator(Comparator comparator2) {
            this.comparator = comparator2;
         }

         @Override
         public final int compare(Object obj, Object obj2) {
            int idx = this.comparator.compare(obj, obj2);
            int index;
            if (idx != 0) {
               index = idx;
            } else {
               BlockPos pos2 = (BlockPos)obj;
               Comparable z = pos2.getZ();
               pos2 = (BlockPos)obj2;
               Comparable comparable = z;
               index = ComparisonsKt.compareValues(comparable, pos2.getZ());
            }

            return index;
         }
      }

      public static final class HeightComparator implements Comparator {
         public final Comparator comparator;

         public HeightComparator(Comparator comparator2) {
            this.comparator = comparator2;
         }

         @Override
         public final int compare(Object obj, Object obj2) {
            int idx = this.comparator.compare(obj, obj2);
            int index;
            if (idx != 0) {
               index = idx;
            } else {
               BlockPos pos2 = (BlockPos)obj;
               Comparable z = pos2.getZ();
               pos2 = (BlockPos)obj2;
               Comparable comparable = z;
               index = ComparisonsKt.compareValues(comparable, pos2.getZ());
            }

            return index;
         }
      }

      public static final class ActiveHeightComparator implements Comparator {
         public final Comparator comparator;

         public ActiveHeightComparator(Comparator comparator2) {
            this.comparator = comparator2;
         }

         @Override
         public final int compare(Object obj, Object obj2) {
            int idx = this.comparator.compare(obj, obj2);
            int index;
            if (idx != 0) {
               index = idx;
            } else {
               BlockPos pos2 = (BlockPos)obj;
               Comparable y = pos2.getY();
               pos2 = (BlockPos)obj2;
               Comparable comparable = y;
               index = ComparisonsKt.compareValues(comparable, pos2.getY());
            }

            return index;
         }
      }

      public static final class CurrentHeightComparator implements Comparator {
         public final Comparator comparator;

         public CurrentHeightComparator(Comparator comparator2) {
            this.comparator = comparator2;
         }

         @Override
         public final int compare(Object obj, Object obj2) {
            int idx = this.comparator.compare(obj, obj2);
            int index;
            if (idx != 0) {
               index = idx;
            } else {
               BlockPos pos2 = (BlockPos)obj;
               Comparable x = pos2.getX();
               pos2 = (BlockPos)obj2;
               Comparable comparable = x;
               index = ComparisonsKt.compareValues(comparable, pos2.getX());
            }

            return index;
         }
      }

      public static final class PrimaryHeightComparator implements Comparator {
         public final Comparator comparator;

         public PrimaryHeightComparator(Comparator comparator2) {
            this.comparator = comparator2;
         }

         @Override
         public final int compare(Object obj, Object obj2) {
            int idx = this.comparator.compare(obj, obj2);
            int index;
            if (idx != 0) {
               index = idx;
            } else {
               BlockPos pos2 = (BlockPos)obj;
               Comparable y = pos2.getY();
               pos2 = (BlockPos)obj2;
               Comparable comparable = y;
               index = ComparisonsKt.compareValues(comparable, pos2.getY());
            }

            return index;
         }
      }

      public static final class SearchFrame {
         public final BlockPos pos;
         public int nextIndex;

         public SearchFrame(BlockPos pos2, int nextIndex2) {
            this.pos = pos2;
            this.nextIndex = nextIndex2;
         }

         public SearchFrame(BlockPos pos2, int idx, int index, DefaultConstructorMarker defaultMarker) {
            if ((index & 2) != 0) {
               idx = 0;
            }

            this(pos2, idx);
         }

         public final BlockPos getPos() {
            return this.pos;
         }

         public final int getNextIndex() {
            return this.nextIndex;
         }

         public final void setNextIndex(int nextIndex2) {
            this.nextIndex = nextIndex2;
         }

         @Override
         public String toString() {
            return "SearchFrame(pos=" + this.pos + ", nextIndex=" + this.nextIndex + ")";
         }

         @Override
         public int hashCode() {
            int idx = this.pos.hashCode();
            return idx * 31 + Integer.hashCode(this.nextIndex);
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof TimiteVeinPlanner.SearchFrame)) {
               return false;
            } else {
               TimiteVeinPlanner.SearchFrame searchFrame = (TimiteVeinPlanner.SearchFrame)other;
               return (Objects.equals(this.pos, searchFrame.pos)) && (this.nextIndex == searchFrame.nextIndex);
            }
         }
      
         public SearchFrame(BlockPos pos2) {
            this(pos2, 0, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
         }
}

      public static final class ActiveCoordinateComparator implements Comparator {
         public final Comparator comparator;

         public ActiveCoordinateComparator(Comparator comparator2) {
            this.comparator = comparator2;
         }

         @Override
         public final int compare(Object obj, Object obj2) {
            int idx = this.comparator.compare(obj, obj2);
            int index;
            if (idx != 0) {
               index = idx;
            } else {
               BlockPos pos2 = (BlockPos)obj;
               Comparable x = pos2.getX();
               pos2 = (BlockPos)obj2;
               Comparable comparable = x;
               index = ComparisonsKt.compareValues(comparable, pos2.getX());
            }

            return index;
         }
      }

      public static final class ActiveEntryComparator implements Comparator {
         public final Comparator comparator;
         public final TimiteVeinPlanner this$0;
         public final BlockPos targetPos;

         public ActiveEntryComparator(Comparator comparator2, TimiteVeinPlanner this0, BlockPos targetPos2) {
            this.comparator = comparator2;
            this.this$0 = this0;
            this.targetPos = targetPos2;
         }

         @Override
         public final int compare(Object obj, Object obj2) {
            int idx = this.comparator.compare(obj, obj2);
            int index;
            if (idx != 0) {
               index = idx;
            } else {
               BlockPos pos2 = (BlockPos)obj;
               Comparable comparable = ((Rotation)MapsKt.getValue(TimiteVeinPlanner.buildMapEntriesByKey(this.this$0), pos2))
                  .computeDistance((Rotation)MapsKt.getValue(TimiteVeinPlanner.buildMapEntriesByKey(this.this$0), this.targetPos));
               pos2 = (BlockPos)obj2;
               Comparable comparable2 = comparable;
               index = ComparisonsKt.compareValues(
                  comparable2,
                  ((Rotation)MapsKt.getValue(TimiteVeinPlanner.buildMapEntriesByKey(this.this$0), pos2))
                     .computeDistance((Rotation)MapsKt.getValue(TimiteVeinPlanner.buildMapEntriesByKey(this.this$0), this.targetPos))
               );
            }

            return index;
         }
      }

      public static final class SecondaryHeightComparator implements Comparator {
         public final Comparator comparator;

         public SecondaryHeightComparator(Comparator comparator2) {
            this.comparator = comparator2;
         }

         @Override
         public final int compare(Object obj, Object obj2) {
            int idx = this.comparator.compare(obj, obj2);
            int index;
            if (idx != 0) {
               index = idx;
            } else {
               BlockPos pos2 = (BlockPos)obj;
               Comparable y = pos2.getY();
               pos2 = (BlockPos)obj2;
               Comparable comparable = y;
               index = ComparisonsKt.compareValues(comparable, pos2.getY());
            }

            return index;
         }
      }

      public static final class CurrentCoordinateComparator implements Comparator {
         public final Comparator comparator;

         public CurrentCoordinateComparator(Comparator comparator2) {
            this.comparator = comparator2;
         }

         @Override
         public final int compare(Object obj, Object obj2) {
            int idx = this.comparator.compare(obj, obj2);
            int index;
            if (idx != 0) {
               index = idx;
            } else {
               BlockPos pos2 = (BlockPos)obj;
               Comparable z = pos2.getZ();
               pos2 = (BlockPos)obj2;
               Comparable comparable = z;
               index = ComparisonsKt.compareValues(comparable, pos2.getZ());
            }

            return index;
         }
      }

   public static int compareSizeEntries(TimiteVeinPlanner capTarget, Object obj, Object obj2) {
      BlockPos pos2 = (BlockPos)obj;
            Comparable count = ((List)MapsKt.getValue(TimiteVeinPlanner.buildMapEntriesByKeyNow(capTarget), pos2)).size();
            pos2 = (BlockPos)obj2;
            Comparable comparable = count;
            return ComparisonsKt.compareValues(comparable, ((List)MapsKt.getValue(TimiteVeinPlanner.buildMapEntriesByKeyNow(capTarget), pos2)).size());
   }

   public static int compareCurrentEntryEntries(TimiteVeinPlanner capTarget, BlockPos capExtra, Object obj, Object obj2) {
      BlockPos pos2 = (BlockPos)obj;
            Comparable comparable = TimiteVeinPlanner.resolveTimiteVeinPlanner(capTarget, capExtra, pos2);
            pos2 = (BlockPos)obj2;
            Comparable comparable2 = comparable;
            return ComparisonsKt.compareValues(comparable2, TimiteVeinPlanner.resolveTimiteVeinPlanner(capTarget, capExtra, pos2));
   }
   }
