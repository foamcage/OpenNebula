package zip.nebula.client.feature.foraging;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.Direction;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ForagingAxeManager {
   public static final ForagingAxeManager INSTANCE = new ForagingAxeManager();
   public static final Comparator ENTRY_COMPARATOR;
   public static boolean ENABLED;


   public static final boolean matchesItemSet(Set set, BlockPos pos, BlockState blockState) {
      return !set.contains(pos);
   }

   public static void setENABLED(boolean flag) {
      ENABLED = flag;
   }

   public final BlockPos resolveBlockPos(BlockPos pos2, double doubleVal, Set set, Set set2, Function1 callback) {
      Vec3 vec = WorldUtils.centerOf(pos2);
      Set set3 = set;
      BlockPos pos3 = null;
      double value = 0.0;
      value = Double.MAX_VALUE;
      Vec3 vec2 = vec;
      int idx = (int)doubleVal + 1;
      int x = (int)vec.x;
      int y = (int)vec.y;
      int z = (int)vec.z;
      double value2 = doubleVal * doubleVal;
      int index = x - idx;
      int index2 = y - idx;
      int index3 = z - idx;
      int index4 = x + idx;
      int index5 = y + idx;
      int index6 = z + idx;
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      final double[] doubleVal2Box = new double[]{ value };
      final BlockPos[] pos3Box = new BlockPos[]{ pos3 };
      BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
          boolean flag;
          label223: {
             BlockState blockState2 = mutableBlockEntry.state;

             BlockPos pos4 = mutableBlockEntry.pos;
             double value3 = (double)pos4.getX() + 0.5 - vec2.x;
             double value4 = (double)pos4.getY() + 0.5 - vec2.y;
             double value5 = (double)pos4.getZ() + 0.5 - vec2.z;
             if (value3 * value3 + value4 * value4 + value5 * value5 <= value2) {
                if (!blockState2.getCollisionShape(MinecraftAccessor.getLevel(), pos4).isEmpty()
                   && !set3.contains(pos4)
                   && !blockState2.isAir()
                   && !(blockState2.getBlock() instanceof LeavesBlock)
                   && !(blockState2.getBlock() instanceof RotatedPillarBlock)) {
                   if (!PathGeometryHelper.INSTANCE.hasStandingClearance(WorldUtils.topCenterOf(pos4))
                      && !PathGeometryHelper.INSTANCE.hasStandingClearance(WorldUtils.centerOf(pos4))) {
                      flag = false;
                   } else if (!PathGeometryHelper.INSTANCE.isDirectlyOverSurface(WorldUtils.topCenterOf(pos4))) {
                      flag = false;
                   } else if (!PathGeometryHelper.INSTANCE.findAdjacentDropOffs(pos4).isEmpty()) {
                      flag = false;
                   } else if (Objects.equals(WorldUtils.getLoadedBlockState(pos4).getBlock(), Blocks.SLIME_BLOCK)) {
                      flag = false;
                   } else {
                      Vec3 vec3 = (blockState2.getBlock() instanceof SlabBlock
                            ? WorldUtils.centerOf(pos4)
                            : WorldUtils.topCenterOf(pos4))
                         .add(
                            0.0,
                            MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer()).y
                               - MinecraftAccessor.getPlayer().getY(),
                            0.0
                         );
                      BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(
                         RaycastUtil.INSTANCE,
                         vec3,
                         WorldUtils.centerOf(pos2),
                         false,
                         false,
                         false,
                         false,
                         ((kotlin.jvm.functions.Function2) (pos, blockState) -> ForagingAxeManager.matchesItemSet(set2, (BlockPos) pos, (BlockState) blockState)),
                         48,
                         null
                      );
                      flag = blockHitResult.getLocation().distanceTo(vec3) <= doubleVal && Objects.equals(blockHitResult.getBlockPos(), pos2);
                   }
                } else {
                   flag = false;
                }

                if (flag) {
                   flag = true;
                   break label223;
                }
             }

             flag = false;
          }
          if (flag) {
             BlockPos pos5 = mutableBlockEntry.pos;
             int index7 = 0;
             Vec3 vec4 = WorldUtils.centerOf(pos5);
             double value6 = 2.0;
             int index8 = (int)value6 + 1;
             int x2 = (int)vec4.x;
             int y2 = (int)vec4.y;
             int z2 = (int)vec4.z;
             double value7 = value6 * value6;
             int index9 = x2 - index8;
             int index10 = y2 - index8;
             int index11 = z2 - index8;
             int index12 = x2 + index8;
             int index13 = y2 + index8;
             int index14 = z2 + index8;
             CachedBlockAccessor cachedBlockAccessor2 = new CachedBlockAccessor(MinecraftAccessor.getLevel());
             final int[] hazardCount = new int[]{ index7 };
             final Vec3 centerPos = vec4;
             final double radiusSq = value7;
             BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor2, index9, index10, index11, index12, index13, index14, entry -> {
                BlockState blockState3 = entry.state;
                BlockPos pos6 = entry.pos;
                double dx = (double)pos6.getX() + 0.5 - centerPos.x;
                double dy = (double)pos6.getY() + 0.5 - centerPos.y;
                double dz = (double)pos6.getZ() + 0.5 - centerPos.z;
                if (dx * dx + dy * dy + dz * dz <= radiusSq
                   && (Objects.equals(blockState3.getBlock(), Blocks.WATER)
                      || Objects.equals(blockState3.getBlock(), Blocks.SLIME_BLOCK))) {
                   hazardCount[0]++;
                }
             });
             index7 = hazardCount[0];

             double value8 = WorldUtils.distanceFromCorner(pos5, MinecraftAccessor.getPlayer().position())
                + (double)(index7 * 10)
                + ((Number)callback.invoke(pos5)).doubleValue();
             if (value8 < doubleVal2Box[0]) {
                doubleVal2Box[0] = value8;
                pos3Box[0] = mutableBlockEntry.toImmutablePos();
             }
          }
      });
      value = doubleVal2Box[0];
      pos3 = pos3Box[0];

      return pos3;
   }

   public static ForagingAxeManager.HitPlan invokeWithDefaults(ForagingAxeManager foragingAxeManager, List list, List list2, double doubleVal, int idx, Object obj) {
      if ((idx & 4) != 0) {
         doubleVal = 4.4;
      }

      return foragingAxeManager.resolveItemsPrimary(list, list2, doubleVal);
   }

   public final Comparator getENTRY_COMPARATOR() {
      return ENTRY_COMPARATOR;
   }

   public final Integer getIndex() {
      int idx = -1;
      double value = -1.0;

      for (int i = 0; i < 9; i++) {
         ItemStack itemStack = MinecraftAccessor.getPlayer().getInventory().getItem(i);
         if (!itemStack.isEmpty() && itemStack.getItem() instanceof AxeItem) {
            double value2 = this.resolveDistance(itemStack);
            if (value2 > value) {
               value = value2;
               idx = i;
            }
         }
      }

      Integer intVal;
      if (idx != -1) {
         intVal = idx;
      } else {
         String[] strs = new String[]{"_AXE"};
         intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
      }

      return intVal;
   }

   private IntRange resolveIndexRange(List list, int idx, BlockPos pos, Vec3 vec, double doubleVal) {
      if (!isItems(list, vec, pos, doubleVal, idx)) {
         return null;
      } else {
         int index = idx;

         while (index > 0 && isItems(list, vec, pos, doubleVal, index - 1)) {
            index--;
         }

         int index2 = idx;

         while (index2 < CollectionsKt.getLastIndex(list) && isItems(list, vec, pos, doubleVal, index2 + 1)) {
            index2++;
         }

         return new IntRange(index, index2);
      }
   }

   private double resolveDistance(ItemStack stack) {

      for (String str : ((Iterable<java.lang.String>)(SkyBlockItemUtils.resolveItems(stack)))) {
         String text = StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString();
         if (text.startsWith("Sweep:")) {
            CharSequence text2 = StringsKt.trim(StringsKt.removePrefix(text, "Sweep:")).toString();
            String[] strs = new String[]{" "};
            String text3 = (String)KotlinStdlib.splitStrings(text2, strs, false, 0, 6).get(0);
            Double parsedDouble = StringsKt.toDoubleOrNull(text3);
            return parsedDouble != null ? parsedDouble : -1.0;
         }
      }

      return -1.0;
   }

   public static BlockPos invokeWithDefaults(
      ForagingAxeManager foragingAxeManager, BlockPos pos2, double doubleVal, Set set, Set set2, Function1 callback, int idx, Object obj
   ) {
      if ((idx & 16) != 0) {
         callback = ((kotlin.jvm.functions.Function1) pos -> ForagingAxeManager.resolveDistanceAlt((BlockPos) pos));
      }

      return foragingAxeManager.resolveBlockPos(pos2, doubleVal, set, set2, callback);
   }

   public static ForagingAxeManager.Mode invokeWithDefaultsAlt(
      ForagingAxeManager foragingAxeManager,
      BlockPos pos,
      CooldownTimer cooldownTimer,
      com.github.benmanes.caffeine.cache.Cache cache,
      int idx,
      boolean flag,
      int index,
      Object obj
   ) {
      if ((index & 8) != 0) {
         idx = 3;
      }

      if ((index & 16) != 0) {
         flag = true;
      }

      return foragingAxeManager.resolveBlockPosAlt(pos, cooldownTimer, cache, idx, flag);
   }

   public final boolean hasState() {
      Integer index = this.getIndex();
      if (index != null) {
         int idx = index;
         HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "foraging-axe", null, 4, null);
         ForagingMacroFeature.INSTANCE
            .applyLabel("Selected axe with Sweep: " + this.resolveDistance(MinecraftAccessor.getPlayer().getInventory().getItem(idx)));
         return true;
      } else {
         return false;
      }
   }

   private static final boolean isItems(List list, Vec3 vec, BlockPos pos, double doubleVal, int idx) {
      return INSTANCE.isPosition(((ForagingAxeManager.TrajectoryPoint)list.get(idx)).getEyePos(), vec, pos, doubleVal);
   }

   public final List resolveItems(List list, List list2, double doubleVal) {
      ForagingAxeManager.HitPlan hitPlan = null;
      Iterable iterable = list;
      Collection list3 = new ArrayList();
      int idx = 0;

      for (Object item : iterable) {
         ForagingAxeManager.TrajectoryPoint trajectoryPoint = (ForagingAxeManager.TrajectoryPoint)item;
         if (trajectoryPoint.getTick() > 0 && !trajectoryPoint.isOnGround()) {
            list3.add(item);
         }
      }

      List list4 = (List)list3;
      if (!list4.isEmpty() && !list2.isEmpty()) {
         Iterable indices = CollectionsKt.getIndices(list4);
         Iterator it = indices.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            idx = ((IntIterator)it).nextInt();
            int index;
            if (!it.hasNext()) {
               index = idx;
            } else {
               int index2 = 0;
               double y = ((ForagingAxeManager.TrajectoryPoint)list4.get(idx)).getEyePos().y;

               do {
                  index2 = ((IntIterator)it).nextInt();
                  double y2 = ((ForagingAxeManager.TrajectoryPoint)list4.get(index2)).getEyePos().y;
                  if (Double.compare(y, y2) < 0) {
                     idx = index2;
                     y = y2;
                  }
               } while (it.hasNext());

               index = idx;
            }

            int index3 = index;
            Iterable iterable2 = list2;
            Collection list5 = new ArrayList();

            for (Object item2 : iterable2) {
               BlockPos pos = (BlockPos)item2;
               Integer[] intVals = new Integer[]{index3, index3 - 2, index3 + 2};
               Iterable iterable3 = CollectionsKt.listOf(intVals);
               Collection list6 = new ArrayList();
               int index4 = 0;

               for (Object item3 : iterable3) {
                  int index5 = ((Number)item3).intValue();
                  if ((0 <= index5) && (index5 < list4.size())) {
                     list6.add(item3);
                  }
               }

               Iterable iterable4 = (List)list6;
               list6 = new ArrayList();
               index4 = 0;
               int index6 = 0;

               for (Object item4 : iterable4) {
                  int index7 = ((Number)item4).intValue();
                  Vec3 vec = invokeWithDefaults(INSTANCE, pos, ((ForagingAxeManager.TrajectoryPoint)list4.get(index7)).getEyePos(), doubleVal, null, 8, null);
                  if (vec != null) {
                     Vec3 vec2 = vec;
                     list6.add(vec2);
                  }
               }

               Iterable iterable5 = (List)list6;
               list6 = new ArrayList();
               index4 = 0;
               index6 = 0;

               for (Object item5 : iterable5) {
                  Vec3 vec3 = (Vec3)item5;
                  IntRange intRange = INSTANCE.resolveIndexRange(list4, index3, pos, vec3, doubleVal);
                  Pair pair;
                  if (intRange != null) {
                     IntRange intRange2 = intRange;
                     pair = TuplesKt.to(vec3, intRange2);
                  } else {
                     pair = null;
                  }

                  if (pair != null) {
                     Pair pair2 = pair;
                     list6.add(pair2);
                  }
               }

               Iterable iterable6 = (List)list6;
               Iterator it2 = iterable6.iterator();
               Object obj;
               if (!it2.hasNext()) {
                  obj = null;
               } else {
                  Object item6 = it2.next();
                  if (!it2.hasNext()) {
                     obj = item6;
                  } else {
                     Pair pair3 = (Pair)item6;
                     IntRange intRange3 = (IntRange)pair3.component2();
                     index4 = CollectionsKt.count(intRange3);

                     do {
                        Object item7 = it2.next();
                        Pair pair4 = (Pair)item7;
                        IntRange intRange4 = (IntRange)pair4.component2();
                        index6 = CollectionsKt.count(intRange4);
                        if (index4 < index6) {
                           item6 = item7;
                           index4 = index6;
                        }
                     } while (it2.hasNext());

                     obj = item6;
                  }
               }

               label145: {
                  Pair pair5 = (Pair)obj;
                  if (pair5 != null) {
                     IntRange intRange5 = (IntRange)pair5.component2();
                     Pair pair6 = CollectionsKt.count(intRange5) >= 3 ? pair5 : null;
                     if (pair6 != null) {
                        Vec3 vec4 = (Vec3)pair6.component1();
                        IntRange intRange6 = (IntRange)pair6.component2();
                        hitPlan = new ForagingAxeManager.HitPlan(
                           pos, vec4, CollectionsKt.count(intRange6), ((ForagingAxeManager.TrajectoryPoint)list4.get(intRange6.getFirst())).getTick()
                        );
                        break label145;
                     }
                  }

                  hitPlan = null;
               }

               if (hitPlan != null) {
                  ForagingAxeManager.HitPlan hitPlan2 = hitPlan;
                  list5.add(hitPlan2);
               }
            }

            return (List)list5;
         }
      } else {
         return CollectionsKt.emptyList();
      }
   }

   public final NamedSettingOption resolveTarget(SkyBlockProfileTracker.Stage stage, String str) {
      SkyBlockProfileTracker.Stage entry = SkyBlockProfileTracker.INSTANCE.getEntry();
      String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
      if (entry != stage) {
         ForagingMacroFeature.INSTANCE.applyLabel("Foraging: Warping from " + entry.getSecondaryText() + " to " + stage.getSecondaryText());

         return switch (stage) {
            case HUB -> (NamedSettingOption)(new WarpRoute("Foraging_To_Hub", "hub", SkyBlockProfileTracker.Stage.HUB, CollectionsKt.emptyList()));
            case THE_PARK -> (NamedSettingOption)(new WarpRoute("Foraging_To_Park", "park", SkyBlockProfileTracker.Stage.THE_PARK, CollectionsKt.emptyList()));
            case GALATEA -> (NamedSettingOption)(new WarpRoute("Foraging_To_Galatea", "galatea", SkyBlockProfileTracker.Stage.GALATEA, CollectionsKt.emptyList()));
            case TORRHUS_CANYON -> (NamedSettingOption)(new WarpRoute("Foraging_To_Torrhus", "torrhus", SkyBlockProfileTracker.Stage.TORRHUS_CANYON, CollectionsKt.emptyList()));
            default -> null;
         };
      } else if (entry == SkyBlockProfileTracker.Stage.THE_PARK && str != null) {
         NamedSettingOption namedSettingOption = this.resolveForagingTravelRoute(deferred_text, str);
         if (namedSettingOption != null) {
            ForagingMacroFeature.INSTANCE.applyLabel("Foraging: Walking from " + deferred_text + " to " + str + " in The Park");
         }

         return namedSettingOption;
      } else if (entry == SkyBlockProfileTracker.Stage.HUB && str != null) {
         return new SimpleRoute(
            "Foraging_To_Hub", CollectionsKt.listOf(new WalkWaypoint(new BlockPos(-145, 72, -24)))
         );
      } else if (entry == SkyBlockProfileTracker.Stage.GALATEA) {
         return new WarpRoute("Foraging_To_Galatea", "galatea", SkyBlockProfileTracker.Stage.GALATEA, CollectionsKt.emptyList());
      } else {
         return entry == SkyBlockProfileTracker.Stage.TORRHUS_CANYON
            ? new WarpRoute("Foraging_To_Torrhus", "torrhus", SkyBlockProfileTracker.Stage.TORRHUS_CANYON, CollectionsKt.emptyList())
            : null;
      }
   }

   public final ForagingAxeManager.HitPlan resolveItemsPrimary(List list, List list2, double doubleVal) {
      return (ForagingAxeManager.HitPlan)CollectionsKt.minWithOrNull(this.resolveItems(list, list2, doubleVal), ENTRY_COMPARATOR);
   }

   static {
      setENABLED(true);
      Comparator axeSweepComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         ForagingAxeManager.HitPlan _c1_hitPlan = (ForagingAxeManager.HitPlan)_cmpB1;
         Comparable _c1_visibleTicks = _c1_hitPlan.getVisibleTicks();
         _c1_hitPlan = (ForagingAxeManager.HitPlan)_cmpA1;
         Comparable _c1_comparable = _c1_visibleTicks;
         return ComparisonsKt.compareValues(_c1_comparable, _c1_hitPlan.getVisibleTicks());
      });
      axeSweepComparator = new ForagingAxeManager.EntryComparator(axeSweepComparator);
      ENTRY_COMPARATOR = new ForagingAxeManager.PrimaryEntryComparator(axeSweepComparator);
   }

private boolean isPosition(Vec3 vec, Vec3 vec2, BlockPos pos, double doubleVal) {
      BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
         RaycastUtil.INSTANCE, vec, Rotation.COMPANION.resolveRotationSecondary(vec2, vec), doubleVal, false, false, false, false, null, 240, null
      );
      return blockHitResult.getType() == HitResult.Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos);
   }

   public final Vec3 resolvePosition(BlockPos pos, Vec3 vec, double doubleVal, Vec3 vec2) {
      if (vec2 != null && this.isPosition(vec, vec2, pos, doubleVal)) {
         return vec2;
      } else {
         Rotation rotation = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, pos, doubleVal, vec, false, false, false, false, false, true, false, null, 1784, null
         );
         if (rotation == null) {
            return null;
         } else {
            Rotation rotation2 = rotation;
            BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, vec, rotation2, doubleVal, false, false, false, false, null, 240, null);
            return blockHitResult.getType() == HitResult.Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos)
               ? blockHitResult.getLocation()
               : null;
         }
      }
   }


   public static Vec3 invokeWithDefaults(ForagingAxeManager foragingAxeManager, BlockPos pos, Vec3 vec, double doubleVal, Vec3 vec2, int idx, Object obj) {
      if ((idx & 8) != 0) {
         vec2 = null;
      }

      return foragingAxeManager.resolvePosition(pos, vec, doubleVal, vec2);
   }

   public final Vec3 resolvePosition(BlockPos pos) {
      Vec3 vec = WorldUtils.centerOf(pos);
      double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().getEyePosition(), vec);
      double value = (double)0.005F * Math.pow(horizDist, 2.0) / 2.0;
      return vec.add(0.0, value, 0.0);
   }

   public static List valueWithDefaults(ForagingAxeManager foragingAxeManager, Vec3 vec, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         vec = MinecraftAccessor.getPlayer().position();
      }

      if ((idx & 2) != 0) {
         flag = true;
      }

      return foragingAxeManager.resolveItems(vec, flag);
   }

   public final List resolveItems(Vec3 vec, boolean flag) {
      PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
      playerPhysicsSimulator.applyPlayer(MinecraftAccessor.getPlayer());
      playerPhysicsSimulator.applyPosition(vec);
      if (flag) {
         playerPhysicsSimulator.setSecondaryPosition(Vec3.ZERO);
         playerPhysicsSimulator.setEnabled(true);
      }

      playerPhysicsSimulator.setSecondaryFactor(0.0F);
      playerPhysicsSimulator.setAlternateFactor(0.0F);
      playerPhysicsSimulator.setInternalEnabled(false);
      double value = MobHeadTextureUtil.resolveDistanceForPlayerPrimary(MinecraftAccessor.getPlayer());
      List list = new ArrayList();
      list.add(new ForagingAxeManager.TrajectoryPoint(0, playerPhysicsSimulator.getPosition(), playerPhysicsSimulator.getPosition().add(0.0, value, 0.0), true));
      boolean matched = false;

      for (int i = 1; i < 61; i++) {
         playerPhysicsSimulator.setExtendedEnabled(true);
         playerPhysicsSimulator.processTargetExtended();
         list.add(new ForagingAxeManager.TrajectoryPoint(i, playerPhysicsSimulator.getPosition(), playerPhysicsSimulator.getPosition().add(0.0, value, 0.0), playerPhysicsSimulator.isEnabled()));
         if (!playerPhysicsSimulator.isEnabled()) {
            matched = true;
         }

         if (matched && playerPhysicsSimulator.isEnabled()) {
            break;
         }
      }

      return list;
   }

   private final NamedSettingOption resolveForagingTravelRoute(String str, String str2) {
      if (Objects.equals(str2, "Jungle Island") && ForagingMacroFeature.INSTANCE.getJungleWarpUnlocked()) {
         WaitForPositionWaypoint arrivalWaypoint = new WaitForPositionWaypoint(
            new BlockPos(-467, 121, -34), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS), null, false, 24, null
         );
         return new WarpRoute(
            "Foraging_To_Jungle_Island", "jungle", SkyBlockProfileTracker.Stage.THE_PARK, CollectionsKt.listOf(arrivalWaypoint)
         );
      }

      Pair[] islandEntries = new Pair[]{
         TuplesKt.to(
            "Birch Park",
            new ForagingAxeManager.ForagingIslandData(new BlockPos(-315, 80, -10), null, new BlockPos(-349, 90, -5), null)
         ),
         TuplesKt.to(
            "Spruce Woods",
            new ForagingAxeManager.ForagingIslandData(
               new BlockPos(-365, 89, -19), new BlockPos(-343, 89, -5), new BlockPos(-381, 98, -39), new BlockPos(-308, 81, -6)
            )
         ),
         TuplesKt.to(
            "Dark Thicket",
            new ForagingAxeManager.ForagingIslandData(
               new BlockPos(-401, 97, -34), new BlockPos(-377, 96, -33), new BlockPos(-419, 110, -13), new BlockPos(-361, 90, -14)
            )
         ),
         TuplesKt.to(
            "Savanna Woodland",
            new ForagingAxeManager.ForagingIslandData(
               new BlockPos(-440, 110, -18), new BlockPos(-416, 108, -17), new BlockPos(-463, 121, -33), new BlockPos(-398, 98, -38)
            )
         ),
         TuplesKt.to(
            "Jungle Island",
            new ForagingAxeManager.ForagingIslandData(null, new BlockPos(-462, 120, -29), null, new BlockPos(-436, 110, -14))
         )
      };
      List<Pair> islands = CollectionsKt.listOf(islandEntries);

      int fromIndex = -1;
      for (int i = 0; i < islands.size(); i++) {
         String islandName = (String)islands.get(i).getFirst();
         if (str != null && StringsKt.contains(str, islandName, true)) {
            fromIndex = i;
            break;
         }
      }

      int toIndex = -1;
      for (int i = 0; i < islands.size(); i++) {
         String islandName = (String)islands.get(i).getFirst();
         if (str2 != null && StringsKt.contains(str2, islandName, true)) {
            toIndex = i;
            break;
         }
      }

      if (fromIndex == -1 || toIndex == -1 || fromIndex == toIndex) {
         return null;
      }

      List<RouteWaypoint> waypoints = new ArrayList<>();
      if (fromIndex < toIndex) {
         for (int i = fromIndex; i < toIndex; i++) {
            ForagingAxeManager.ForagingIslandData data = (ForagingAxeManager.ForagingIslandData)islands.get(i).getSecond();
            BlockPos pad = data.getForwardPad();
            BlockPos destination = data.getForwardDestination();
            if (pad == null || destination == null) {
               return null;
            }
            waypoints.add(new WalkWaypoint(pad, null, null, null, 0.0, 30, null));
            waypoints.add(new WaitForPositionWaypoint(destination, 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS), null, false, 24, null));
         }
      } else {
         for (int i = fromIndex; i > toIndex; i--) {
            ForagingAxeManager.ForagingIslandData data = (ForagingAxeManager.ForagingIslandData)islands.get(i).getSecond();
            BlockPos pad = data.getBackwardPad();
            BlockPos destination = data.getBackwardDestination();
            if (pad == null || destination == null) {
               return null;
            }
            waypoints.add(new WalkWaypoint(pad, null, null, null, 0.0, 30, null));
            waypoints.add(new WaitForPositionWaypoint(destination, 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS), null, false, 24, null));
         }
      }

      return new SimpleRoute("Foraging_Park_" + str + "_to_" + str2, waypoints);
   }

   public static final double resolveDistanceAlt(BlockPos pos) {
      return 0.0;
   }

   public final ForagingAxeManager.Mode resolveBlockPosAlt(
      BlockPos pos, CooldownTimer cooldownTimer, com.github.benmanes.caffeine.cache.Cache cache, int idx, boolean flag
   ) {
      InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
      InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
      Vec3 vec = this.resolvePosition(pos);
      Rotation rotationAlt = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null).getRotationAlt();
      float amount = RangesKt.coerceAtMost((float)Math.toDegrees(Math.atan2(0.25, MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec))), 2.0F);
      float amount2 = rotationAlt.computeDistance(Rotation.COMPANION.getRotationSecondary());
      ForagingMacroFeature foragingMacroFeature = ForagingMacroFeature.INSTANCE;
      String str = NebulaRuntime.resolveTextEntry(vec);
      String text = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().getEyePosition());
      String text2 = NebulaRuntime.formatTextAlt(amount2);
      String text3 = NebulaRuntime.formatTextAlt(amount);
      boolean isRunning = RotationController.INSTANCE.isRunning();
      boolean hasElapsed = cooldownTimer.hasElapsed(false);
      boolean isDown = MinecraftAccessor.getInstance().options.keyUse.isDown();
      int clickCount = InputController.INSTANCE.getClickCount(MinecraftAccessor.getInstance().options.keyUse);
      boolean matched = isDown;
      boolean matched2 = hasElapsed;
      boolean matched3 = isRunning;
      String text4 = text3;
      String text5 = text2;
      String text6 = text;
      String text7 = str;
      foragingMacroFeature.applyLabel(
         "RightClickAttack: target="
            + pos
            + " adjusted="
            + text7
            + " eye="
            + text6
            + " currentDelta="
            + text5
            + " tolerance="
            + text4
            + " rotating="
            + matched3
            + " cooldownReady="
            + matched2
            + " usePressed="
            + matched
            + " useTimes="
            + clickCount
      );
      if (amount2 > amount && !RotationController.INSTANCE.isRunning()) {
         foragingMacroFeature = ForagingMacroFeature.INSTANCE;
         str = NebulaRuntime.formatTextAlt(amount2);
         Number rotationDurationMultiplier = ForagingMacroFeature.INSTANCE.getRotationDurationMultiplier();
         String text8 = str;
         foragingMacroFeature.applyLabel("RightClickAttack: requesting rotation target=" + pos + " currentDelta=" + text8 + " durationMod=" + rotationDurationMultiplier);
         RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ViewAim(rotationAlt, amount, amount * 2.0F),
            new AimSettings(ForagingMacroFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(), true, false),
            false,
            4,
            null
         );
      }

      if (RotationController.INSTANCE.isRunning()) {
         ForagingMacroFeature.INSTANCE.applyLabel("RightClickAttack: still rotating target=" + pos + " currentDelta=" + NebulaRuntime.formatTextAlt(amount2));
         return ForagingAxeManager.Mode.ROTATING;
      } else if (!cooldownTimer.hasElapsed(false)) {
         return ForagingAxeManager.Mode.WAITING;
      } else {
         BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            MinecraftAccessor.getPlayer().getEyePosition(),
            Rotation.COMPANION.getRotationSecondary(),
            MinecraftAccessor.getPlayer().getEyePosition().distanceTo(WorldUtils.centerOf(pos)) + 2.0,
            false,
            false,
            false,
            false,
            null,
            224,
            null
         );
         if (blockHitResult.getType() == HitResult.Type.BLOCK && !Objects.equals(blockHitResult.getBlockPos(), pos)) {
            if (!flag) {
               foragingMacroFeature = ForagingMacroFeature.INSTANCE;
               HitResult.Type type = blockHitResult.getType();
               BlockPos blockPos = blockHitResult.getBlockPos();
               Direction direction = blockHitResult.getDirection();
               text3 = NebulaRuntime.resolveTextEntry(blockHitResult.getLocation());
               String text9 = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().getEyePosition());
               String text10 = NebulaRuntime.formatTextAlt(amount2);
               String text11 = text9;
               String text12 = text3;
               Direction direction2 = direction;
               BlockPos pos2 = blockPos;
               HitResult.Type type2 = type;
               foragingMacroFeature.applyLabel(
                  "RightClickAttack: ray obstructed, not clicking target="
                     + pos
                     + " hitType="
                     + type2
                     + " hitBlock="
                     + pos2
                     + " hitSide="
                     + direction2
                     + " hitPos="
                     + text12
                     + " eye="
                     + text11
                     + " currentDelta="
                     + text10
               );
               return ForagingAxeManager.Mode.OBSTRUCTED;
            }

            foragingMacroFeature = ForagingMacroFeature.INSTANCE;
            HitResult.Type type3 = blockHitResult.getType();
            BlockPos blockPos2 = blockHitResult.getBlockPos();
            Direction direction3 = blockHitResult.getDirection();
            text3 = NebulaRuntime.resolveTextEntry(blockHitResult.getLocation());
            String text13 = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().getEyePosition());
            String text14 = NebulaRuntime.formatTextAlt(amount2);
            String text15 = text13;
            String text16 = text3;
            Direction direction4 = direction3;
            BlockPos pos3 = blockPos2;
            HitResult.Type type4 = type3;
            foragingMacroFeature.applyLabel(
               "RightClickAttack: ray obstructed but clicking anyway target="
                  + pos
                  + " hitType="
                  + type4
                  + " hitBlock="
                  + pos3
                  + " hitSide="
                  + direction4
                  + " hitPos="
                  + text16
                  + " eye="
                  + text15
                  + " currentDelta="
                  + text14
            );
         }

         cooldownTimer.reset();
         InputController.INSTANCE.rightClick();
         Integer ifPresent = (Integer)cache.getIfPresent(pos);
         int index = (ifPresent != null ? ifPresent : 0) + 1;
         cache.put(pos, index);
         foragingMacroFeature = ForagingMacroFeature.INSTANCE;
         HitResult.Type type5 = blockHitResult.getType();
         BlockPos blockPos3 = blockHitResult.getBlockPos();
         Direction direction5 = blockHitResult.getDirection();
         String text17 = NebulaRuntime.resolveTextEntry(blockHitResult.getLocation());
         isDown = MinecraftAccessor.getInstance().options.keyUse.isDown();
         int clickCount2 = InputController.INSTANCE.getClickCount(MinecraftAccessor.getInstance().options.keyUse);
         boolean matched4 = isDown;
         String text18 = text17;
         Direction direction6 = direction5;
         BlockPos pos4 = blockPos3;
         HitResult.Type type6 = type5;
         foragingMacroFeature.applyLabel(
            "RightClickAttack: clicked target="
               + pos
               + " attempts="
               + index
               + "/"
               + idx
               + " hitType="
               + type6
               + " hitBlock="
               + pos4
               + " hitSide="
               + direction6
               + " hitPos="
               + text18
               + " usePressed="
               + matched4
               + " useTimes="
               + clickCount2
         );
         if (index >= idx) {
            cache.invalidate(pos);
            ForagingMacroFeature.INSTANCE.applyLabel("RightClickAttack: max attempts reached target=" + pos + " attempts=" + index + "/" + idx);
            return ForagingAxeManager.Mode.MAX_ATTEMPTS;
         } else {
            return ForagingAxeManager.Mode.CLICKED;
         }
      }
   }

   

   public static final class HitPlan {
      public final BlockPos block;
      public final Vec3 point;
      public final int visibleTicks;
      public final int firstTick;

      public HitPlan(BlockPos block2, Vec3 point2, int visibleTicks2, int firstTick2) {
         this.block = block2;
         this.point = point2;
         this.visibleTicks = visibleTicks2;
         this.firstTick = firstTick2;
      }

      public HitPlan(BlockPos pos, Vec3 vec, int idx, int index, int offset, DefaultConstructorMarker defaultMarker) {
         if ((offset & 4) != 0) {
            idx = 0;
         }

         if ((offset & 8) != 0) {
            index = 0;
         }

         this(pos, vec, idx, index);
      }

      public final BlockPos getBlock() {
         return this.block;
      }

      public final Vec3 getPoint() {
         return this.point;
      }

      public final int getVisibleTicks() {
         return this.visibleTicks;
      }

      public final int getFirstTick() {
         return this.firstTick;
      }

      @Override
      public String toString() {
         int firstTick2 = this.firstTick;
         int visibleTicks2 = this.visibleTicks;
         Vec3 point2 = this.point;
         BlockPos block2 = this.block;
         return "HitPlan(block=" + block2 + ", point=" + point2 + ", visibleTicks=" + visibleTicks2 + ", firstTick=" + firstTick2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.block.hashCode();
         idx = idx * 31 + this.point.hashCode();
         idx = idx * 31 + Integer.hashCode(this.visibleTicks);
         return idx * 31 + Integer.hashCode(this.firstTick);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ForagingAxeManager.HitPlan)) {
            return false;
         } else {
            ForagingAxeManager.HitPlan hitPlan = (ForagingAxeManager.HitPlan)other;
            if (!Objects.equals(this.block, hitPlan.block)) {
               return false;
            } else if (!Objects.equals(this.point, hitPlan.point)) {
               return false;
            } else {
               return !(this.visibleTicks != hitPlan.visibleTicks) && (this.firstTick == hitPlan.firstTick);
            }
         }
      }
   
      public HitPlan(BlockPos pos, Vec3 vec) {
         this(pos, vec, 0, 0, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class EntryComparator implements Comparator {
      public final Comparator entryComparator;

      public EntryComparator(Comparator entryComparator2) {
         this.entryComparator = entryComparator2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.entryComparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            ForagingAxeManager.HitPlan hitPlan = (ForagingAxeManager.HitPlan)obj;
            Comparable firstTick = hitPlan.getFirstTick();
            hitPlan = (ForagingAxeManager.HitPlan)obj2;
            Comparable comparable = firstTick;
            index = ComparisonsKt.compareValues(comparable, hitPlan.getFirstTick());
         }

         return index;
      }
   }

   public static final class PrimaryEntryComparator implements Comparator {
      public final Comparator entryComparator;

      public PrimaryEntryComparator(Comparator entryComparator2) {
         this.entryComparator = entryComparator2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.entryComparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            ForagingAxeManager.HitPlan hitPlan = (ForagingAxeManager.HitPlan)obj;
            Comparable y = hitPlan.getBlock().getY();
            hitPlan = (ForagingAxeManager.HitPlan)obj2;
            Comparable comparable = y;
            index = ComparisonsKt.compareValues(comparable, hitPlan.getBlock().getY());
         }

         return index;
      }
   }

   public static final class TrajectoryPoint {
      public final int tick;
      public final Vec3 feetPos;
      public final Vec3 eyePos;
      public final boolean onGround;

      public TrajectoryPoint(int tick2, Vec3 feetPos2, Vec3 eyePos2, boolean onGround2) {
         this.tick = tick2;
         this.feetPos = feetPos2;
         this.eyePos = eyePos2;
         this.onGround = onGround2;
      }

      public final int getTick() {
         return this.tick;
      }

      public final Vec3 getEyePos() {
         return this.eyePos;
      }

      public final boolean isOnGround() {
         return this.onGround;
      }

      @Override
      public String toString() {
         boolean onGround2 = this.onGround;
         Vec3 eyePos2 = this.eyePos;
         Vec3 feetPos2 = this.feetPos;
         int tick2 = this.tick;
         return "TrajectoryPoint(tick=" + tick2 + ", feetPos=" + feetPos2 + ", eyePos=" + eyePos2 + ", onGround=" + onGround2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.tick);
         idx = idx * 31 + this.feetPos.hashCode();
         idx = idx * 31 + this.eyePos.hashCode();
         return idx * 31 + Boolean.hashCode(this.onGround);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ForagingAxeManager.TrajectoryPoint)) {
            return false;
         } else {
            ForagingAxeManager.TrajectoryPoint trajectoryPoint = (ForagingAxeManager.TrajectoryPoint)other;
            if (this.tick != trajectoryPoint.tick) {
               return false;
            } else if (!Objects.equals(this.feetPos, trajectoryPoint.feetPos)) {
               return false;
            } else {
               return (Objects.equals(this.eyePos, trajectoryPoint.eyePos)) && (this.onGround == trajectoryPoint.onGround);
            }
         }
      }
   }

   public static enum Mode {
      ROTATING,
      WAITING,
      OBSTRUCTED,
      CLICKED,
      MAX_ATTEMPTS;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class ForagingIslandData {
      public final BlockPos forwardPad;
      public final BlockPos backwardPad;
      public final BlockPos forwardDestination;
      public final BlockPos backwardDestination;

      public ForagingIslandData(BlockPos forwardPad2, BlockPos backwardPad2, BlockPos forwardDestination2, BlockPos backwardDestination2) {
         this.forwardPad = forwardPad2;
         this.backwardPad = backwardPad2;
         this.forwardDestination = forwardDestination2;
         this.backwardDestination = backwardDestination2;
      }

      public final BlockPos getForwardPad() {
         return this.forwardPad;
      }

      public final BlockPos getBackwardPad() {
         return this.backwardPad;
      }

      public final BlockPos getForwardDestination() {
         return this.forwardDestination;
      }

      public final BlockPos getBackwardDestination() {
         return this.backwardDestination;
      }

      @Override
      public String toString() {
         BlockPos backwardDestination2 = this.backwardDestination;
         BlockPos forwardDestination2 = this.forwardDestination;
         BlockPos backwardPad2 = this.backwardPad;
         BlockPos forwardPad2 = this.forwardPad;
         return "ForagingIslandData(forwardPad=" + forwardPad2 + ", backwardPad=" + backwardPad2 + ", forwardDestination=" + forwardDestination2 + ", backwardDestination=" + backwardDestination2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.forwardPad == null ? 0 : this.forwardPad.hashCode();
         idx = idx * 31 + (this.backwardPad == null ? 0 : this.backwardPad.hashCode());
         idx = idx * 31 + (this.forwardDestination == null ? 0 : this.forwardDestination.hashCode());
         return idx * 31 + (this.backwardDestination == null ? 0 : this.backwardDestination.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ForagingAxeManager.ForagingIslandData)) {
            return false;
         } else {
            ForagingAxeManager.ForagingIslandData foragingIslandData = (ForagingAxeManager.ForagingIslandData)other;
            if (!Objects.equals(this.forwardPad, foragingIslandData.forwardPad)) {
               return false;
            } else if (!Objects.equals(this.backwardPad, foragingIslandData.backwardPad)) {
               return false;
            } else {
               return (Objects.equals(this.forwardDestination, foragingIslandData.forwardDestination)) && (Objects.equals(this.backwardDestination, foragingIslandData.backwardDestination));
            }
         }
      }
   }

}
