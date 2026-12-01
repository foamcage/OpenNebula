package zip.nebula.client.feature.mining.powder;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequenceScope;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsRegion;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Extracted helper routines for {@link PowderTunnelScanner}. */
final class PowderTunnelScannerTasks {
    private PowderTunnelScannerTasks() {}

    static PowderTunnelScanner.SliceKind classifyTunnelSlice(PowderTunnelScanner self, CachedBlockAccessor cachedBlockAccessor, Vec3 vec, Vec3 vec2, Vec3 vec3, int idx, Function1 callback, StringBuilder stringBuilder, int[] idxs, boolean flag) {
      int index = (int)Math.floor(vec3.y);
      byte sizeDp = 2;
      Vec3 vec4 = vec3.add(vec.scale((double)idx));
      int index2 = 0;
      int index3 = 0;
      int index4 = 0;
      String str = null;
      if (idxs != null) {
         idxs[0] = 0;
      }

      int index5 = -sizeDp;
      for (; index5 <= sizeDp; index5++) {
            Vec3 vec5 = vec4.add(vec2.scale((double)index5));
            int index6 = (int)Math.floor(vec5.x);
            int index7 = (int)Math.floor(vec5.z);
            if (!(Boolean)callback.invoke(vec5)) {
               if (stringBuilder != null) {
                  stringBuilder.append("outside area at " + index6 + " " + index7);
               }

               return PowderTunnelScanner.SliceKind.BLOCKED;
            }

            if (PowderBlockClassifier.isLava(cachedBlockAccessor.getBlockState(index6, index - 1, index7))) {
               if (stringBuilder != null) {
                  int index8 = index - 1;
                  stringBuilder.append("lava floor at " + index6 + " " + index8 + " " + index7);
               }

               return PowderTunnelScanner.SliceKind.BLOCKED;
            }

            for (int i = 0; i < 2; i++) {
               BlockState blockState = cachedBlockAccessor.getBlockState(index6, index + i, index7);
               if (PowderBlockClassifier.isSolidNonWeb(blockState) && !(blockState.getBlock() instanceof ChestBlock)) {
                  if (self.isInRefusedCell(index6, index + i, index7)) {
                     index4++;
                     if (str == null) {
                        int index9 = index + i;
                        str = "structure, refused by the server at " + index6 + " " + index9 + " " + index7;
                     }
                  } else if (!flag || i != 0 || !self.isStepUpHalfBlock(blockState, index6, index, index7)) {
                     if (self.isMineableBlock(blockState)) {
                        index2++;
                     } else if (!flag || index5 == 0 || self.isStructureBlock(blockState)) {
                        index4++;
                        if (str == null) {
                           String text = self.isStructureBlock(blockState) ? "structure, " : "";
                           String text2 = PowderMacroLogger.INSTANCE.resolveTextSecondary(blockState);
                           int index10 = index + i;
                           String text3 = text2;
                           str = text + text3 + " at " + index6 + " " + index10 + " " + index7;
                        }
                     }
                  }
               }
            }

            int[] idxs2 = new int[]{-1, 2, 3};
            int[] idxs3 = idxs2;
            int index11 = 0;

            for (int j = idxs2.length; index11 < j; index11++) {
               int index12 = idxs3[index11];
               if (self.isStructureBlock(cachedBlockAccessor.getBlockState(index6, index + index12, index7))) {
                  index3++;
               }
            }

                  }

      if (idxs != null) {
         idxs[0] = index4;
      }

      if (str != null) {
         if (stringBuilder != null) {
            stringBuilder.append(str);
         }

         return PowderTunnelScanner.SliceKind.BLOCKED;
      } else if (index3 >= 2 && index2 < 6) {
         if (stringBuilder != null) {
            stringBuilder.append("structure, " + index3 + " built blocks in its floor and ceiling");
         }

         return PowderTunnelScanner.SliceKind.BLOCKED;
      } else {
         Iterable intRange = new IntRange(1, 2);
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
         Iterator it = intRange.iterator();

         while (it.hasNext()) {
            int index13 = ((IntIterator)it).nextInt();
            list.add(cachedBlockAccessor.getBlockState((int)Math.floor(vec4.x), index - index13, (int)Math.floor(vec4.z)));
         }

         intRange = (List)list;
         Iterator it2 = intRange.iterator();

         Object obj;
         obj = null;
         while (it2.hasNext()) {
               Object item = it2.next();
               BlockState blockState2 = (BlockState)item;
               if (PowderBlockClassifier.isOpenOrWater(blockState2)) {
                  continue;
               }

               obj = item;
               break;
            }

         BlockState blockState3 = (BlockState)obj;
         if (blockState3 != null && !PowderBlockClassifier.isLava(blockState3)) {
            return index2 >= 6 ? PowderTunnelScanner.SliceKind.STONE : PowderTunnelScanner.SliceKind.OPEN;
         } else if (blockState3 != null) {
            if (stringBuilder != null) {
               stringBuilder.append(index2 + " stone, lava floor under " + (int)Math.floor(vec4.x) + " " + (int)Math.floor(vec4.z));
            }

            return PowderTunnelScanner.SliceKind.BLOCKED;
         } else {
            Iterable intRange2 = new IntRange(-sizeDp, sizeDp);
            int index14;
            if (intRange2 instanceof Collection && ((Collection)intRange2).isEmpty()) {
               index14 = 0;
            } else {
               int index15 = 0;
               Iterator it3 = intRange2.iterator();

               while (it3.hasNext()) {
                  int index16 = ((IntIterator)it3).nextInt();
                  Vec3 vec6 = vec4.add(vec2.scale((double)index16));
                  if (PowderTunnelScanner.INSTANCE.isVoidDropColumn(cachedBlockAccessor, (int)Math.floor(vec6.x), index, (int)Math.floor(vec6.z))) {
                     if (++index15 < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               index14 = index15;
            }

            int index17 = index14;
            if (stringBuilder != null) {
               int index18 = (int)Math.floor(vec4.x);
               int index19 = (int)Math.floor(vec4.z);
               int index20 = index18;
               stringBuilder.append(index2 + " stone, no floor under " + index20 + " " + index19 + ", " + index17 + " of 5 columns fall more than 3");
            }

            return index17 >= 3 ? PowderTunnelScanner.SliceKind.VOID : PowderTunnelScanner.SliceKind.BLOCKED;
         }
      }
   }

    static PowderTunnelScanner.TunnelCandidate findBestTunnelFromPos(PowderTunnelScanner self, BlockPos pos, List list, boolean flag, Function1 callback) {
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      Vec3 vec = WorldUtils.bottomCenterOf(pos);
      boolean matched = CrystalHollowsRegion.CompanionHandler.matchesContext(CrystalHollowsRegion.Companion, vec, 0.0, 2, null);
      if (!matched && (Boolean)callback.invoke(vec)) {
         IntRef intRef = new IntRef();

         for (int i = -2; i < 3; i++) {
            for (int j = -2; j < 3; j++) {
               for (int k = 0; k < 2; k++) {
                  if (self.isMineableBlock(cachedBlockAccessor.getBlockState(pos.getX() + i, pos.getY() + k, pos.getZ() + j))) {
                     int idx = intRef.element++;
                  }
               }
            }
         }

         if (intRef.element < 6) {
            if (flag) {
               PowderMacroLogger.INSTANCE
                  .registerText("stoneAround", PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " " + intRef.element, ((kotlin.jvm.functions.Function0) () -> PowderTunnelScanner.formatTooFewMineableLog(pos, intRef)));
            }

            return null;
         } else {
            ArrayList list2 = flag && PowderMacroLogger.INSTANCE.isENABLED() ? new ArrayList() : null;
            Iterable iterable = list;
            Collection list3 = new ArrayList();

            for (Object item : iterable) {
               double value = ((Number)item).doubleValue();
               StringBuilder stringBuilder;
               if (list2 != null) {
                  stringBuilder = new StringBuilder();
               } else {
                  stringBuilder = null;
               }

               StringBuilder stringBuilder2 = stringBuilder;
               PowderTunnelScanner.TunnelCandidate tunnelCandidate = PowderTunnelScanner.INSTANCE.measureTunnelHeading(cachedBlockAccessor, value, vec, callback, stringBuilder2);
               ArrayList list4 = list2;
               if (list2 != null) {
                  String str;
                  StringBuilder stringBuilder3;
                  String text;
                  label100: {
                     str = PowderMacroLogger.INSTANCE.resolveTextAlt(value);
                     stringBuilder3 = stringBuilder2;
                     if (tunnelCandidate != null) {
                        String text2 = str;
                        String text3 = tunnelCandidate.getGap() + "/" + tunnelCandidate.getDepth();
                        list4 = list2;
                        str = text2;
                        stringBuilder3 = stringBuilder2;
                        text = text3;
                        if (text3 != null) {
                           break label100;
                        }
                     }

                     text = "-";
                  }

                  list4.add(str + ":" + stringBuilder3 + "=" + text);
               }

               if (tunnelCandidate != null) {
                  list3.add(tunnelCandidate);
               }
            }

            iterable = (List)list3;
            list3 = new ArrayList();

            for (Object item2 : iterable) {
               PowderTunnelScanner.TunnelCandidate tunnelCandidate2 = (PowderTunnelScanner.TunnelCandidate)item2;
               if (tunnelCandidate2.getGap() <= 1) {
                  list3.add(item2);
               }
            }

            Iterable iterable2 = (List)list3;
            Comparator veinSizeComparator = ((java.util.Comparator) (_cmpA4, _cmpB4) -> {
         PowderTunnelScanner.TunnelCandidate cmpTunnelCandidate = (PowderTunnelScanner.TunnelCandidate)_cmpA4;
         Comparable cmpDepth = cmpTunnelCandidate.getDepth();
         cmpTunnelCandidate = (PowderTunnelScanner.TunnelCandidate)_cmpB4;
         Comparable cmpComparable = cmpDepth;
         return ComparisonsKt.compareValues(cmpComparable, cmpTunnelCandidate.getDepth());
      });
            PowderTunnelScanner.TunnelCandidate tunnelCandidate3 = (PowderTunnelScanner.TunnelCandidate)CollectionsKt.maxWithOrNull(iterable2, ((java.util.Comparator) (_cmpA5, _cmpB5) -> {
         int cmpIdx = (veinSizeComparator).compare(_cmpA5, _cmpB5);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            PowderTunnelScanner.TunnelCandidate cmpTunnelCandidate2 = (PowderTunnelScanner.TunnelCandidate)_cmpA5;
            Comparable cmpComparable2 = -cmpTunnelCandidate2.getGap();
            cmpTunnelCandidate2 = (PowderTunnelScanner.TunnelCandidate)_cmpB5;
            Comparable cmpComparable22 = cmpComparable2;
            cmpIdx2 = ComparisonsKt.compareValues(cmpComparable22, -cmpTunnelCandidate2.getGap());
         }

         return cmpIdx2;
      }));
            if (list2 != null) {
               String text4 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
               int element = intRef.element;
               Object obj = tunnelCandidate3;
               if (tunnelCandidate3 == null) {
                  obj = "none";
               }

               String formatted = KotlinStringUtils.joinToString(list2, "  ");
               Object item3 = obj;
               int index = element;
               String text5 = text4;
               String text6 = "Stone around " + text5 + ": " + index + " of 50 mineable, best " + item3 + " (gap <= 1 only): " + formatted;
               PowderMacroLogger.INSTANCE.registerText("stoneAround", text6, ((kotlin.jvm.functions.Function0) () -> PowderTunnelScanner.identityFloorLog(text6)));
            }

            return tunnelCandidate3;
         }
      } else {
         if (flag) {
            PowderMacroLogger.INSTANCE
               .registerText("stoneAround", PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " " + matched, ((kotlin.jvm.functions.Function0) () -> PowderTunnelScanner.formatInvalidStartLog(pos, matched)));
         }

         return null;
      }
   }

    static BlockPos findDigDownFloorBlock(PowderTunnelScanner self, Double doubleVal) {
      Object obj = null;
      Object item = null;
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      AABB boundingBox = MinecraftAccessor.getPlayer().getBoundingBox();
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      int idx = (int)Math.floor(boundingBox.minY);
      int index = (int)Math.floor(boundingBox.minY - 0.001);
      int index2;
      if (doubleVal != null) {
         double value = doubleVal.doubleValue();
         index2 = (int)Math.floor(value);
      } else {
         index2 = idx;
      }

      int index3 = index2 - 5 - 1;
      BlockPos pos = null;
      int MAX_VALUE = Integer.MAX_VALUE;
      double MAX_VALUE2 = Double.MAX_VALUE;
      boolean flag = false;
      ArrayList list = PowderMacroLogger.INSTANCE.isENABLED() ? new ArrayList() : null;
      int index4 = (int)Math.floor(boundingBox.minX);
      int index5 = (int)Math.floor(boundingBox.maxX);
      for (; index4 <= index5; index4++) {
            int index6 = (int)Math.floor(boundingBox.minZ);
            int index7 = (int)Math.floor(boundingBox.maxZ);
            for (; index6 <= index7; index6++) {
                  String str = "no ground down to y " + (index - 2);

                  for (int i = 1; i < 4; i++) {
                     int index8 = index + 1 - i;
                     BlockState blockState = cachedBlockAccessor.getBlockState(index4, index8, index6);
                     if (PowderBlockClassifier.isSolidNonWeb(blockState)) {
                        Iterable iterable = RangesKt.downTo(index8 - 1, Math.min(index3, index8 - 1));
                        Iterator it = iterable.iterator();

                        obj = null;
                        while (it.hasNext()) {

                           Object item2 = it.next();
                           int index9 = ((Number)item2).intValue();
                           BlockState blockState2 = cachedBlockAccessor.getBlockState(index4, index9, index6);
                           if (!PowderBlockClassifier.isSolidNonWeb(blockState2) || PowderBlockClassifier.isLava(blockState2)) {
                              obj = item2;
                              break;
                           }
                        }

                        Integer intVal = (Integer)obj;
                        String text;
                        if (!self.isMineableBlock(blockState)) {
                           text = PowderMacroLogger.INSTANCE.resolveTextSecondary(blockState) + " at " + index8 + ", not mineable";
                        } else if (intVal != null) {
                           String text2 = PowderMacroLogger.INSTANCE.resolveTextSecondary(blockState);
                           String text3 = PowderMacroLogger.INSTANCE.resolveTextSecondary(cachedBlockAccessor.getBlockState(index4, intVal, index6));
                           text = text2 + " at " + index8 + " but " + text3 + " at " + intVal + ", dig needs ground to " + index3;
                        } else {
                           text = PowderMacroLogger.INSTANCE.resolveTextSecondary(blockState) + " at " + index8 + ", diggable";
                        }

                        str = text;
                        if (!self.isMineableBlock(blockState)) {
                           flag = true;
                        }

                        if (!self.isMineableBlock(blockState) || intVal != null) {
                           break;
                        }

                        BlockPos pos2 = new BlockPos(index4, index8, index6);
                        double value2 = WorldUtils.distanceFromCorner(pos2, vec);
                        if (i < MAX_VALUE || i == MAX_VALUE && value2 < MAX_VALUE2) {
                           pos = pos2;
                           MAX_VALUE = i;
                           MAX_VALUE2 = value2;
                        }
                        break;
                     }
                  }

                  if (list != null) {
                     list.add(index4 + "," + index6 + ": " + str);
                  }

            }

      }

      if (flag) {
         pos = null;
      }

      boolean matched;
      if (pos != null) {
         matched = PowderTunnelScanner.INSTANCE.hasRefusedCellNearby(pos.getX(), pos.getZ(), index3, pos.getY());
      } else {
         matched = false;
      }

      boolean matched2 = matched;
      if (matched2) {
         pos = null;
      }

      if (list != null) {
         String text4;
         label104: {
            item = flag ? ", held up by an unmineable column" : (matched2 ? ", refused ground within 8 blocks of the dig" : "");
            if (pos != null) {
               text4 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
               if (text4 != null) {
                  break label104;
               }
            }

            text4 = "none";
         }

         String formatted = KotlinStringUtils.joinToString(list, ", ");
         String text5 = text4;
         String text6 = "Floor under feet y " + idx + " (dig ends on y " + index3 + "): best " + text5 + item + ". " + formatted;
         PowderMacroLogger.INSTANCE.registerText("floor", text6, ((kotlin.jvm.functions.Function0) () -> PowderTunnelScanner.identityStoneAroundLog(text6)));
      }

      return pos;
   }

    static PowderTunnelScanner.ForwardHazard detectHazardAhead(PowderTunnelScanner self, Vec3 vec, boolean flag, boolean flag2) {
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      LocalPlayer player = MinecraftAccessor.getPlayer();
      int y = player.blockPosition().getY();
      boolean matched = !flag;

      for (int i = 1; i < 5; i++) {
         int idx = (int)Math.floor(player.getX() + vec.x * (double)i);
         int index = (int)Math.floor(player.getZ() + vec.z * (double)i);
         Iterable intRange = new IntRange(-1, 1);
         Iterator it = intRange.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item = it.next();
            int index2 = ((Number)item).intValue();
            if (PowderBlockClassifier.isLava(cachedBlockAccessor.getBlockState(idx, y + index2, index))) {
               obj = item;
               break;
            }
         }

         Integer intVal = (Integer)obj;
         if (intVal != null) {
            if (flag2) {
               if (PowderMacroLogger.INSTANCE.isENABLED()) {
                  String str = "Powder Macro";
                  int index3 = y + intVal;
                  NebulaChatLogger.logText(str, "Lava " + i + " blocks ahead at " + idx + " " + index3 + " " + index + " (feet y " + y + ")");
               }
            }

            return PowderTunnelScanner.ForwardHazard.LAVA;
         }

         if (matched && i <= 2) {
            if (PowderBlockClassifier.isSolidNonWeb(cachedBlockAccessor.getBlockState(idx, y, index))) {
               matched = false;
            } else {
               Iterable intRange2 = new IntRange(1, 4);
               Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange2, 10));
               Iterator it2 = intRange2.iterator();

               while (it2.hasNext()) {
                  int index4 = ((IntIterator)it2).nextInt();
                  list.add(cachedBlockAccessor.getBlockState(idx, y - index4, index));
               }

               Iterable iterable = (List)list;
               Iterator it3 = iterable.iterator();

               obj = null;
               while (it3.hasNext()) {
                     Object item2 = it3.next();
                     BlockState blockState = (BlockState)item2;
                     if (blockState.isAir()) {
                        continue;
                     }

                     obj = item2;
                     break;
                  }

               BlockState blockState2 = (BlockState)obj;
               if (blockState2 == null) {
                  if (flag2) {
                     if (PowderMacroLogger.INSTANCE.isENABLED()) {
                        String text = "Powder Macro";
                        int index5 = y - 3 - 1;
                        NebulaChatLogger.logText(
                           text, "Drop " + i + " blocks ahead at " + idx + " " + index + ": nothing to land on down to y " + index5
                        );
                     }
                  }

                  return PowderTunnelScanner.ForwardHazard.DROP;
               }

               if (PowderBlockClassifier.isLava(blockState2)) {
                  if (flag2) {
                     if (PowderMacroLogger.INSTANCE.isENABLED()) {
                        String text2 = "Powder Macro";
                        NebulaChatLogger.logText(text2, "Drop " + i + " blocks ahead at " + idx + " " + index + " lands in lava");
                     }
                  }

                  return PowderTunnelScanner.ForwardHazard.LAVA;
               }
            }
         }
      }

      return null;
   }

    static PowderTunnelScanner.MiningSpot findNearestMiningSpot(PowderTunnelScanner self, BlockPos pos, Function1 callback, Function1 callback2) {
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      Iterable iterable = RangesKt.step(RangesKt.until(0, 360), 15);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      Iterator it = iterable.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         list.add((double)idx);
      }

      List list2 = (List)list;
      int index = 0;
      Boolean[] boolVals = new Boolean[]{false, true};

      for (boolean flag : CollectionsKt.listOf(boolVals)) {
         Boolean[] boolVals2 = new Boolean[]{true, false};

         for (boolean matched : CollectionsKt.listOf(boolVals2)) {
            for (Pair pair : ((Iterable<kotlin.Pair>)(self.getSearchRingOffsets()))) {
               int index2 = ((Number)pair.component1()).intValue();
               int index3 = ((Number)pair.component2()).intValue();

               for (int i = 0; i < 11; i++) {
                  int index4 = i % 2 == 0 ? i / 2 : -(i + 1) / 2;
                  if (((-3 <= index4) && (index4 < 2)) == matched) {
                     BlockPos pos2 = pos.offset(index2, index4, index3);
                     if (!(Boolean)callback.invoke(pos2) && self.isStandableMiningSpot(cachedBlockAccessor, pos2)) {
                        if (!flag) {
                           index++;
                        }

                        BlockPos pos3;
                        if (flag) {
                           pos3 = self.findDigDownTarget(cachedBlockAccessor, pos2);
                           if (pos3 == null) {
                              continue;
                           }
                        } else {
                           pos3 = pos2;
                        }

                        BlockPos pos4 = pos3;
                        PowderTunnelScanner.TunnelCandidate tunnelCandidate = self.findBestTunnelFromPos(pos4, list2, false, callback2);
                        if (tunnelCandidate != null) {
                           PowderTunnelScanner.TunnelCandidate tunnelCandidate2 = tunnelCandidate;
                           if (PowderMacroLogger.INSTANCE.isENABLED()) {
                              String str = "Powder Macro";
                              String text = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                              String text2 = flag ? "to dig down from" : "with stone around";
                              String text3 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos2);
                              String text4 = flag ? " at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos4) : "";
                              String text5 = text3;
                              String text6 = text2;
                              String text7 = text;
                              NebulaChatLogger.logText(
                                 str,
                                 "Mining spot search within 24 of "
                                    + text7
                                    + ": nearest "
                                    + text6
                                    + " at "
                                    + text5
                                    + ", "
                                    + tunnelCandidate2
                                    + text4
                                    + " ("
                                    + index
                                    + " standable spots checked)"
                              );
                           }

                           return new PowderTunnelScanner.MiningSpot(pos2, tunnelCandidate2, flag);
                        }
                     }
                  }
               }
            }
         }
      }

      if (PowderMacroLogger.INSTANCE.isENABLED()) {
         String text8 = "Powder Macro";
         NebulaChatLogger.logText(
            text8,
            "Mining spot search within 24 of "
               + PowderMacroLogger.INSTANCE.resolveVarGetY(pos)
               + ": none with stone around or to dig down from ("
               + index
               + " standable spots checked)"
         );
      }

      return null;
   }

    static PowderTunnelScanner.StepDirection detectStepChangeAhead(PowderTunnelScanner self, Vec3 vec) {
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      LocalPlayer player = MinecraftAccessor.getPlayer();
      int y = player.blockPosition().getY();
      Vec3 vec2 = new Vec3(-vec.z, 0.0, vec.x);
      Double[] doubleVals = new Double[]{-0.29, 0.0, 0.29};
      Iterable iterable = CollectionsKt.listOf(doubleVals);
      boolean flag = false;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      int idx = 0;

      for (Object item : iterable) {
         double value = ((Number)item).doubleValue();
         list.add(TuplesKt.to((int)Math.floor(player.getX() + vec.x * 0.8 + vec2.x * value), (int)Math.floor(player.getZ() + vec.z * 0.8 + vec2.z * value)));
      }

      Iterable iterable2 = CollectionsKt.distinct((List)list);
      flag = false;
      list = new ArrayList();
      idx = 0;

      for (Object item2 : iterable2) {
         Pair pair = (Pair)item2;
         int index = ((Number)pair.component1()).intValue();
         int index2 = ((Number)pair.component2()).intValue();
         if (index != player.getBlockX() || index2 != player.getBlockZ()) {
            list.add(item2);
         }
      }

      List list2 = (List)list;
      boolean matched = false;
      flag = false;

      for (Pair pair2 : ((Iterable<kotlin.Pair>)(list2))) {
         idx = ((Number)pair2.component1()).intValue();
         int index3 = ((Number)pair2.component2()).intValue();
         if (!PowderBlockClassifier.isOpenOrWater(cachedBlockAccessor.getBlockState(idx, y + 1, index3))) {
            return null;
         }

         if (!PowderBlockClassifier.isOpenOrWater(cachedBlockAccessor.getBlockState(idx, y, index3))) {
            if (!PowderBlockClassifier.isOpenOrWater(cachedBlockAccessor.getBlockState(idx, y + 2, index3))
               || !PowderBlockClassifier.isOpenOrWater(cachedBlockAccessor.getBlockState(player.getBlockX(), y + 2, player.getBlockZ()))) {
               return null;
            }

            matched = true;
         } else if (!PowderBlockClassifier.isSolidNonWeb(cachedBlockAccessor.getBlockState(idx, y - 1, index3))) {
            Iterable intRange = new IntRange(2, 4);
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
            Iterator it = intRange.iterator();

            while (it.hasNext()) {
               int index4 = ((IntIterator)it).nextInt();
               list3.add(cachedBlockAccessor.getBlockState(idx, y - index4, index3));
            }

            intRange = (List)list3;
            Iterator it2 = intRange.iterator();

            Object obj;
            obj = null;
            while (it2.hasNext()) {
                  Object item3 = it2.next();
                  BlockState blockState = (BlockState)item3;
                  if (blockState.isAir()) {
                     continue;
                  }

                  obj = item3;
                  break;
               }

            obj = (BlockState)obj;
            if ((BlockState)obj == null) {
               return null;
            }

            BlockState blockState2 = (BlockState)obj;
            if (!PowderBlockClassifier.isSolidNonWeb(blockState2) || PowderBlockClassifier.isLava(blockState2)) {
               return null;
            }

            flag = true;
         }
      }

      return matched ? PowderTunnelScanner.StepDirection.UP : (flag ? PowderTunnelScanner.StepDirection.DOWN : null);
   }
}
