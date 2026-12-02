package zip.nebula.client.feature.foraging;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.BlockCentroidUtil;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;

/** Extracted helper routines for {@link FigTreeHarvester}. */
final class FigTreeHarvesterTasks {
    private FigTreeHarvesterTasks() {}

    static void resetState(FigTreeHarvester self) {
        ForagingAxeManager.HitPlan hitPlan = null;
        BlockPos pos = null;
        Object obj = null;
        ForagingTreeCluster activeTreeTarget = self.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            if (!self.matchesTreeArea("JUMP_MINE")) {
                MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
                if (self.internalCount >= 20) {
                    self.processText("JUMP_MINE: 20 jumps without progress");
                } else {
                    if (foragingTreeCluster.getBlockPos() != null && !ForagingMacroFeature.INSTANCE.canHandleBlockPos(foragingTreeCluster.getBlockPos())) {
                        Iterable primaryItemSet2 = foragingTreeCluster.getPrimaryItemSet();
                        int idx;
                        if (primaryItemSet2 instanceof Collection && ((Collection) primaryItemSet2).isEmpty()) {
                            idx = 0;
                        } else {
                            int index = 0;
                            for (Object item : primaryItemSet2) {
                                BlockPos pos2 = (BlockPos) item;
                                if (WorldUtils.getLoadedBlockState(pos2).isAir()) {
                                    if (++index < 0) {
                                        CollectionsKt.throwCountOverflow();
                                    }
                                }
                            }
                            idx = index;
                        }
                        int index2 = idx;
                        int count2 = foragingTreeCluster.getPrimaryItemSet().size();
                        BlockPos blockPos2 = foragingTreeCluster.getBlockPos();
                        ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: target " + blockPos2 + " mined/cleared, " + index2 + "/" + count2 + " sweep blocks destroyed");
                        ForagingMacroFeature.INSTANCE.getCache().put(foragingTreeCluster.getBlockPos(), Unit.INSTANCE);
                        primaryItemSet2 = foragingTreeCluster.getPrimaryItemSet();
                        Collection list = new ArrayList();
                        for (Object item2 : primaryItemSet2) {
                            BlockPos pos3 = (BlockPos) item2;
                            if (!ForagingMacroFeature.INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos3))) {
                                list.add(item2);
                            }
                        }
                        ForagingMacroFeature.INSTANCE.applyIterablePrimary((List) list);
                        foragingTreeCluster.setBlockPos(null);
                        foragingTreeCluster.getPrimaryItemSet().clear();
                        self.internalCount = 0;
                        self.items = CollectionsKt.emptyList();
                        self.primaryNestedState = null;
                        self.extendedCount = 0;
                    }
                    if (foragingTreeCluster.getBlockPos() == null && self.getTargetClusterLogs().isEmpty()) {
                        ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: tree complete, all blocks mined");
                        ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
                        self.clearActiveTreeLogs();
                    } else {
                        if (foragingTreeCluster.getBlockPos() == null) {
                            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                            self.resetStatePrimary();
                            List list2 = self.resolveItems();
                            if (MinecraftAccessor.getPlayer().onGround()) {
                                BlockPos pos4 = self.resolveBlockPos(list2);
                                if (pos4 != null) {
                                    int y = pos4.getY();
                                    Object orDefault = self.lookupMap.getOrDefault(pos4, 0);
                                    int index3 = y;
                                    ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: new target " + pos4 + " (Y=" + index3 + ", attempts=" + orDefault + ")");
                                    self.processBlockPos(pos4);
                                    self.items = CollectionsKt.emptyList();
                                    self.primaryNestedState = null;
                                    self.extendedCount = 0;
                                    return;
                                }
                                List targetClusterLogs = self.getTargetClusterLogs();
                                Iterable iterable = targetClusterLogs;
                                int index4;
                                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                                    index4 = 0;
                                } else {
                                    int index5 = 0;
                                    for (Object item3 : iterable) {
                                        BlockPos pos5 = (BlockPos) item3;
                                        if (((Number) self.lookupMap.getOrDefault(pos5, 0)).intValue() >= 4) {
                                            if (++index5 < 0) {
                                                CollectionsKt.throwCountOverflow();
                                            }
                                        }
                                    }
                                    index4 = index5;
                                }
                                int index6 = index4;
                                Iterable iterable2 = targetClusterLogs;
                                int index7;
                                if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                                    index7 = 0;
                                } else {
                                    int index8 = 0;
                                    for (Object item4 : iterable2) {
                                        BlockPos pos6 = (BlockPos) item4;
                                        if (WorldUtils.horizontalDistance(WorldUtils.centerOf(pos6), MinecraftAccessor.getPlayer().position()) > 4.0) {
                                            if (++index8 < 0) {
                                                CollectionsKt.throwCountOverflow();
                                            }
                                        }
                                    }
                                    index7 = index8;
                                }
                                int index9 = index7;
                                int count3 = targetClusterLogs.size();
                                int count4 = list2.size();
                                int internalCount2 = self.internalCount;
                                int index10 = count4;
                                int index11 = count3;
                                self.processText("JUMP_MINE: no jump from here reaches the " + index11 + " blocks left (candidates=" + index10 + ", ignored=" + index6 + ", tooFarH=" + index9 + ", totalJumps=" + internalCount2 + ")");
                                return;
                            }
                            Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
                            Iterable iterable3 = list2;
                            label265: {
                                for (BlockPos pos7 : ((Iterable<BlockPos>)(CollectionsKt.sortedWith(iterable3, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         BlockPos cmpPos = (BlockPos)_cmpA2;
         Comparable cmpComparable = Rotation.Companion.invokeWithDefaultsSecondary(
               Rotation.COMPANION, WorldUtils.centerOf(cmpPos), null, 2, null
            )
            .computeDistance(Rotation.COMPANION.getRotationSecondary());
         cmpPos = (BlockPos)_cmpB2;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(
            cmpComparable2,
            Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(cmpPos), null, 2, null)
               .computeDistance(Rotation.COMPANION.getRotationSecondary())
         );
      }))))) {
                                    Vec3 vec = ForagingAxeManager.invokeWithDefaults(ForagingAxeManager.INSTANCE, pos7, eyePosition, 4.4, null, 8, null);
                                    ForagingAxeManager.HitPlan hitPlan2;
                                    if (vec != null) {
                                        Vec3 vec2 = vec;
                                        hitPlan2 = new ForagingAxeManager.HitPlan(pos7, vec2);
                                    } else {
                                        hitPlan2 = null;
                                    }
                                    ForagingAxeManager.HitPlan hitPlan3 = hitPlan2;
                                    if (hitPlan3 != null) {
                                        hitPlan = hitPlan3;
                                        break label265;
                                    }
                                }
                                hitPlan = null;
                            }
                            ForagingAxeManager.HitPlan hitPlan4 = hitPlan;
                            if (hitPlan4 == null) {
                                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                                return;
                            }
                            BlockPos block = hitPlan4.getBlock();
                            int y2 = hitPlan4.getBlock().getY();
                            Object orDefault2 = self.lookupMap.getOrDefault(hitPlan4.getBlock(), 0);
                            int index12 = y2;
                            BlockPos pos8 = block;
                            ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: new target " + pos8 + " (Y=" + index12 + ", attempts=" + orDefault2 + ", seen mid-air)");
                            self.processBlockPos(hitPlan4.getBlock());
                            self.items = CollectionsKt.emptyList();
                            self.primaryNestedState = hitPlan4;
                            self.extendedCount = 0;
                        }
                        BlockPos blockPos3 = foragingTreeCluster.getBlockPos();
                        if (blockPos3 != null) {
                            BlockPos pos9 = blockPos3;
                            AABB boundingBox = MinecraftAccessor.getPlayer().getBoundingBox();
                            AABB bounds = new AABB(boundingBox.minX, boundingBox.maxY, boundingBox.minZ, boundingBox.maxX, boundingBox.maxY + 2.0, boundingBox.maxZ);
                            boolean matched = MinecraftAccessor.getLevel().noBlockCollision(MinecraftAccessor.getPlayer(), bounds);
                            if (MinecraftAccessor.getPlayer().onGround()) {
                                self.items = ForagingAxeManager.INSTANCE.resolveItems(MinecraftAccessor.getPlayer().position(), false);
                                self.extendedCount = 0;
                                int index13 = ((Number) self.lookupMap.getOrDefault(pos9, 0)).intValue();
                                if (index13 >= 4) {
                                    ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: skipping " + pos9 + " after " + index13 + " jump attempts");
                                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                                    foragingTreeCluster.setBlockPos(null);
                                    foragingTreeCluster.getPrimaryItemSet().clear();
                                    return;
                                }
                                self.lookupMap.put(pos9, index13 + 1);
                                int index14 = self.internalCount++;
                                List list3 = self.resolveItems();
                                ForagingAxeManager.HitPlan hitPlan5 = ForagingAxeManager.INSTANCE.resolveItemsPrimary(self.items, list3, 4.4);
                                if (hitPlan5 == null) {
                                    self.primaryNestedState = null;
                                    ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: no reachable hit plan for " + pos9 + " from current jump arc, skipping jump");
                                    self.lookupMap.put(pos9, 4);
                                    foragingTreeCluster.setBlockPos(null);
                                    foragingTreeCluster.getPrimaryItemSet().clear();
                                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                                    return;
                                }
                                self.primaryNestedState = hitPlan5;
                                if (!Objects.equals(hitPlan5.getBlock(), pos9)) {
                                    ForagingMacroFeature.INSTANCE.applyLabel("JUMP_MINE: hit plan switched target " + pos9 + " -> " + hitPlan5.getBlock());
                                    self.processBlockPos(hitPlan5.getBlock());
                                    Map lookupMap2 = self.lookupMap;
                                    BlockPos block2 = hitPlan5.getBlock();
                                    Integer intVal = (Integer) self.lookupMap.get(hitPlan5.getBlock());
                                    Integer intVal2 = (intVal != null ? intVal : 0) + 1;
                                    lookupMap2.put(block2, intVal2);
                                }
                                if (!matched) {
                                    foragingTreeCluster.setBlockPos(null);
                                    foragingTreeCluster.getPrimaryItemSet().clear();
                                    self.processText("JUMP_MINE: no headroom above the player");
                                    return;
                                }
                                InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
                            } else {
                                int index15 = self.extendedCount++;
                                if (matched) {
                                    InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
                                } else {
                                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                                }
                            }
                            if (!MinecraftAccessor.getPlayer().onGround()) {
                                int index16;
                                label250: {
                                    index16 = ((Number) self.lookupMap.getOrDefault(foragingTreeCluster.getBlockPos(), 0)).intValue();
                                    HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                                    BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null;
                                    if (hitResult instanceof BlockHitResult) {
                                        BlockPos blockPos4 = blockHitResult.getBlockPos();
                                        if (blockPos4 != null) {
                                            BlockPos pos10 = blockPos4;
                                            pos = foragingTreeCluster.getItemSet().contains(pos10) && ForagingMacroFeature.INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos10)) ? pos10 : null;
                                            break label250;
                                        }
                                    }
                                    pos = null;
                                }
                                BlockPos pos11 = pos;
                                if (index16 >= 2) {
                                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                                    InputController.INSTANCE.rightClick();
                                } else if (pos11 != null) {
                                    foragingTreeCluster.processBlockPos(pos11, ForagingMacroFeature.INSTANCE.getForagingBlock());
                                    InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
                                } else {
                                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                                }
                            }
                            RotationController rotationController;
                            BlockPos pos12;
                            Vec3 vec3;
                            label240: {
                                BlockPos blockPos5 = foragingTreeCluster.getBlockPos();
                                obj = self;
                                rotationController = RotationController.INSTANCE;
                                pos12 = blockPos5;
                                if (self.primaryNestedState != null) {
                                    ForagingAxeManager.HitPlan primaryNestedState2 = self.primaryNestedState;
                                    boolean matched2 = Objects.equals(primaryNestedState2.getBlock(), blockPos5);
                                    obj = self;
                                    rotationController = RotationController.INSTANCE;
                                    pos12 = blockPos5;
                                    if ((matched2 ? primaryNestedState2 : null) != null) {
                                        vec3 = (matched2 ? primaryNestedState2 : null).getPoint();
                                        break label240;
                                    }
                                }
                                vec3 = null;
                            }
                            Object item5 = null;
                            byte sizeDp = 60;
                            boolean matched3 = false;
                            boolean matched4 = false;
                            Object item6 = null;
                            double value = 0.0;
                            Vec3 vec4 = vec3;
                            BlockPos pos13 = pos12;
                            ((FigTreeHarvester) obj).rotationHandle = RotationController.invokeWithDefaults(rotationController, new BlockAim(pos13, vec4, value, (Double) item6, matched4, matched3, sizeDp, (DefaultConstructorMarker) item5), new AimSettings(ForagingMacroFeature.INSTANCE.getRotationDurationMultiplier().doubleValue()), false, 4, null);
                        }
                    }
                }
            }
        }
    }

    static void onTreeFinished(FigTreeHarvester self, ForagingTreeCluster foragingTreeCluster) {
        Object obj = null;
        ForagingAxeManager.INSTANCE.hasState();
        Iterable itemSet2 = foragingTreeCluster.getItemSet();
        Iterator it = itemSet2.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        } else {
            BlockPos pos = (BlockPos) it.next();
            int idx = 0;
            int y = pos.getY();
            while (it.hasNext()) {
                BlockPos pos2 = (BlockPos) it.next();
                idx = pos2.getY();
                if (y > idx) {
                    y = idx;
                }
            }
            self.count = y;
            BlockPos pos3 = self.resolveBlockPos();
            if (pos3 == null) {
                Iterable itemSet3 = foragingTreeCluster.getItemSet();
                Collection list = new ArrayList();
                int index = 0;
                for (Object item : itemSet3) {
                    BlockPos pos4 = (BlockPos) item;
                    if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos4)) {
                        list.add(item);
                    }
                }
                Iterable iterable = (List) list;
                Iterator it2 = iterable.iterator();
                if (!it2.hasNext()) {
                    pos3 = null;
                } else {
                    Object item2 = it2.next();
                    if (!it2.hasNext()) {
                        pos3 = (BlockPos) item2;
                    } else {
                        BlockPos pos5 = (BlockPos) item2;
                        index = pos5.getY();
                        do {
                            Object item3 = it2.next();
                            BlockPos pos6 = (BlockPos) item3;
                            int y2 = pos6.getY();
                            if (index > y2) {
                                item2 = item3;
                                index = y2;
                            }
                        } while (it2.hasNext());
                        pos3 = (BlockPos) item2;
                    }
                }
            }
            BlockPos pos7 = pos3;
            if (pos7 == null) {
                ForagingTreeScanner.MappedTree targetCluster = self.getTargetCluster();
                ForagingMacroFeature.INSTANCE.applyLabel("No valid target in tree " + (targetCluster != null ? targetCluster.getBlockName() : null));
                self.skipCurrentTree("it has no reachable logs left");
                self.clearActiveTreeLogs();
            } else {
                self.processBlockPos(pos7);
                Iterator it3 = foragingTreeCluster.getItemSet().iterator();
                if (!it3.hasNext()) {
                    throw new NoSuchElementException();
                } else {
                    BlockPos pos8 = (BlockPos) it3.next();
                    int index2 = 0;
                    int y3 = pos8.getY();
                    while (it3.hasNext()) {
                        BlockPos pos9 = (BlockPos) it3.next();
                        index2 = pos9.getY();
                        if (y3 < index2) {
                            y3 = index2;
                        }
                    }
                    String str;
                    Integer intVal;
                    int index3;
                    label79: {
                        self.processFigPhase(FigTreeHarvester.Mode.APPROACH_ROOTS);
                        obj = ForagingMacroFeature.INSTANCE;
                        ForagingTreeScanner.MappedTree targetCluster2 = self.getTargetCluster();
                        str = targetCluster2 != null ? targetCluster2.getBlockName() : null;
                        index3 = foragingTreeCluster.getItemSet().size();
                        ForagingTreeScanner.MappedTree targetCluster3 = self.getTargetCluster();
                        if (targetCluster3 != null) {
                            List groundPositions = targetCluster3.getGroundPositions();
                            if (groundPositions != null) {
                                intVal = groundPositions.size();
                                break label79;
                            }
                        }
                        intVal = null;
                    }
                    int count2 = self.count;
                    BlockPos blockPos2 = foragingTreeCluster.getBlockPos();
                    int index4 = count2;
                    Integer intVal2 = intVal;
                    int index5 = index3;
                    String text = str;
                    ((ForagingMacroFeature)(obj)).applyLabel("Tree " + text + " found -> APPROACH_ROOTS, blocks: " + index5 + ", groundPositions: " + intVal2 + ", minY=" + index4 + ", maxY=" + y3 + ", target=" + blockPos2);
                }
            }
        }
    }

    static BlockPos findNextReachableLog(FigTreeHarvester self) {
        ForagingTreeCluster activeTree = self.getActiveTreeTarget();
        ForagingTreeScanner.MappedTree targetCluster = self.getTargetCluster();
        List blocks = targetCluster != null ? targetCluster.getBlocks() : (activeTree != null ? CollectionsKt.toList(activeTree.getItemSet()) : CollectionsKt.emptyList());
        if (blocks.isEmpty()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            BlockPos fallbackPos = player != null ? player.blockPosition() : BlockPos.ZERO;
            ForagingMacroFeature.INSTANCE.applyLabel("Fig center: " + fallbackPos + " via player_fallback (no blocks)");
            return fallbackPos;
        }

        Vec3 searchOrigin = BlockCentroidUtil.resolveVecForCollection(blocks);
        AABB searchBounds = new AABB(
            searchOrigin.x - 16.0,
            searchOrigin.y - 16.0,
            searchOrigin.z - 16.0,
            searchOrigin.x + 16.0,
            searchOrigin.y + 16.0,
            searchOrigin.z + 16.0
        );
        Sequence standSequence = MobHeadTextureUtil.resolveSequenceForBounds(searchBounds);
        standSequence = SequencesKt.filter(standSequence, FigTreeHarvester.Holder.INSTANCE);
        standSequence = SequencesKt.filter(standSequence, new FigTreeHarvester.PositionEntry(searchOrigin, 15.0));
        standSequence = SequencesKt.filter(standSequence, (Function1) entity -> FigTreeHarvester.isArmorStand((ArmorStand) entity));
        standSequence = SequencesKt.filter(standSequence, (Function1) entity -> FigTreeHarvester.matchesArmorStand((ArmorStand) entity));

        ArmorStand bestStand = null;
        double bestStandDistSq = Double.MAX_VALUE;
        Iterator standIt = standSequence.iterator();
        while (standIt.hasNext()) {
            ArmorStand candidateStand = (ArmorStand) standIt.next();
            double distSq = candidateStand.position().distanceToSqr(searchOrigin);
            if (bestStand == null || Double.compare(bestStandDistSq, distSq) > 0) {
                bestStand = candidateStand;
                bestStandDistSq = distSq;
            }
        }

        int baseX;
        int baseZ;
        String source;
        if (bestStand != null) {
            BlockPos standPos = BlockPos.containing(bestStand.getX(), bestStand.getY(), bestStand.getZ());
            baseX = standPos.getX();
            baseZ = standPos.getZ();
            source = "armor stand";
        } else {
            List<BlockPos> trunkLogs = new ArrayList<>();
            for (Object item : blocks) {
                BlockPos pos = (BlockPos) item;
                int y = pos.getY();
                if (self.count + 4 <= y && y <= self.count + 6) {
                    trunkLogs.add(pos);
                }
            }
            List sampleLogs = trunkLogs.isEmpty() ? blocks : trunkLogs;
            List<Integer> xCoords = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(sampleLogs, 10));
            for (Object item : sampleLogs) {
                xCoords.add(((BlockPos) item).getX());
            }
            baseX = (int) CollectionsKt.averageOfInt(xCoords);

            List<Integer> zCoords = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(sampleLogs, 10));
            for (Object item : sampleLogs) {
                zCoords.add(((BlockPos) item).getZ());
            }
            baseZ = (int) CollectionsKt.averageOfInt(zCoords);
            source = "trunk average";
        }

        int groundSearchY = self.count - 1;
        BlockPos bestPos = null;
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                BlockPos columnPos = null;
                for (int y = self.count - 6; y <= self.count + 2; y++) {
                    BlockPos candidate = new BlockPos(baseX + dx, y, baseZ + dz);
                    if (PlayerSpatialUtil.isStandableBlock(candidate)) {
                        columnPos = candidate;
                        break;
                    }
                }
                if (columnPos != null && (bestPos == null || columnPos.getY() < bestPos.getY())) {
                    bestPos = columnPos;
                }
            }
        }
        if (bestPos == null) {
            bestPos = new BlockPos(baseX, groundSearchY, baseZ);
        }
        ForagingMacroFeature.INSTANCE.applyLabel("Fig center: " + bestPos + " via " + source + " (groundSearch from Y=" + groundSearchY + ")");
        return bestPos;
    }

    static FigTreeHarvester.PrimaryPositionEntry selectFigStandPosition(FigTreeHarvester self) {
        ForagingTreeCluster activeTree = self.getActiveTreeTarget();
        BlockPos center = self.blockPos;
        if (activeTree == null || center == null) {
            return null;
        }

        List<BlockPos> remainingLogs = new ArrayList<>();
        for (Object item : activeTree.getItemSet()) {
            BlockPos pos = (BlockPos) item;
            if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos)) {
                remainingLogs.add(pos);
            }
        }
        if (remainingLogs.isEmpty()) {
            return null;
        }

        ForagingTreeScanner.MappedTree targetCluster = self.getTargetCluster();
        Set treeBlocks = targetCluster != null ? CollectionsKt.toHashSet(targetCluster.getBlocks()) : SetsKt.emptySet();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Level level = MinecraftAccessor.getLevel();
        if (player == null || level == null) {
            return null;
        }

        double jumpHeight = MobHeadTextureUtil.resolveDistanceForPlayerPrimary(player);
        Vec3 playerPos = player.position();
        List<FigTreeHarvester.SecondaryPositionEntry> candidates = new ArrayList<>();
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                if (dx * dx + dz * dz <= 25) {
                    for (int dy = -3; dy <= 3; dy++) {
                        BlockPos candidatePos = center.offset(dx, dy, dz);
                        if (!self.itemSet.contains(candidatePos)
                                && !treeBlocks.contains(candidatePos)
                                && PlayerSpatialUtil.isStandableBlock(candidatePos)
                                && PathGeometryHelper.INSTANCE.findAdjacentDropOffs(candidatePos).isEmpty()) {
                            VoxelShape collisionShape = WorldUtils.getBlockStateOrCached(candidatePos).getCollisionShape(level, candidatePos);
                            double shapeTop = collisionShape.max(Direction.Axis.Y);
                            if (Double.isInfinite(shapeTop) || Double.isNaN(shapeTop) || shapeTop <= 0.0) {
                                shapeTop = 1.0;
                            }
                            Vec3 feetPos = new Vec3(candidatePos.getX() + 0.5, candidatePos.getY() + shapeTop, candidatePos.getZ() + 0.5);
                            List nearbyLogs = FigTreeHarvester.resolveItems(remainingLogs, jumpHeight, feetPos);
                            if (!nearbyLogs.isEmpty()) {
                                candidates.add(new FigTreeHarvester.SecondaryPositionEntry(candidatePos, feetPos, nearbyLogs));
                            }
                        }
                    }
                }
            }
        }

        if (candidates.isEmpty()) {
            return null;
        }

        Comparator<FigTreeHarvester.SecondaryPositionEntry> candidateComparator = (a, b) -> {
            int cmp = ComparisonsKt.compareValues(b.getItems().size(), a.getItems().size());
            if (cmp != 0) {
                return cmp;
            }
            return ComparisonsKt.compareValues(a.getPosition().distanceToSqr(playerPos), b.getPosition().distanceToSqr(playerPos));
        };
        List<FigTreeHarvester.SecondaryPositionEntry> topCandidates = CollectionsKt.take(CollectionsKt.sortedWith(candidates, candidateComparator), 5);
        List<FigTreeHarvester.PrimaryPositionEntry> evaluated = new ArrayList<>();

        for (FigTreeHarvester.SecondaryPositionEntry candidate : topCandidates) {
            Vec3 feetPos = candidate.getPosition();
            List trajectory = ForagingAxeManager.valueWithDefaults(ForagingAxeManager.INSTANCE, feetPos, false, 2, null);
            if (trajectory.isEmpty()) {
                continue;
            }
            Vec3 standingEyePos = ((ForagingAxeManager.TrajectoryPoint) CollectionsKt.first(trajectory)).getEyePos();
            List hitPlans = ForagingAxeManager.INSTANCE.resolveItems(trajectory, candidate.getItems(), 4.4);
            HashSet<BlockPos> jumpReachable = new HashSet<>();
            for (Object item : hitPlans) {
                jumpReachable.add(((ForagingAxeManager.HitPlan) item).getBlock());
            }

            List<Pair<BlockPos, Vec3>> standingHits = new ArrayList<>();
            for (Object item : candidate.getItems()) {
                BlockPos logPos = (BlockPos) item;
                Vec3 aimVec = ForagingAxeManager.invokeWithDefaults(ForagingAxeManager.INSTANCE, logPos, standingEyePos, 4.4, null, 8, null);
                if (aimVec != null) {
                    standingHits.add(TuplesKt.to(logPos, aimVec));
                }
            }

            List<BlockPos> standingBlocks = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(standingHits, 10));
            for (Pair<BlockPos, Vec3> hit : standingHits) {
                standingBlocks.add(hit.getFirst());
            }

            int totalReachable = SetsKt.plus(jumpReachable, standingBlocks).size();
            if (totalReachable > 0) {
                Vec3 firstHitVec = !standingHits.isEmpty()
                    ? standingHits.get(0).getSecond()
                    : (!hitPlans.isEmpty() ? ((ForagingAxeManager.HitPlan) hitPlans.get(0)).getPoint() : WorldUtils.centerOf((BlockPos) candidate.getItems().get(0)));
                evaluated.add(new FigTreeHarvester.PrimaryPositionEntry(candidate.getBlockPos(), totalReachable, firstHitVec));
            }
        }

        Comparator<FigTreeHarvester.PrimaryPositionEntry> resultComparator = (a, b) -> {
            int cmp = ComparisonsKt.compareValues(a.getCount(), b.getCount());
            if (cmp != 0) {
                return cmp;
            }
            return ComparisonsKt.compareValues(
                WorldUtils.centerOf(b.getBlockPos()).distanceToSqr(playerPos),
                WorldUtils.centerOf(a.getBlockPos()).distanceToSqr(playerPos)
            );
        };
        FigTreeHarvester.PrimaryPositionEntry best = (FigTreeHarvester.PrimaryPositionEntry) CollectionsKt.maxWithOrNull(evaluated, resultComparator);
        if (best != null) {
            ForagingMacroFeature.INSTANCE.applyLabel(
                "REPOSITION: "
                    + best.getCount()
                    + " blocks reachable from "
                    + best.getBlockPos()
                    + ", first hit at "
                    + NebulaRuntime.resolveTextEntry(best.getPosition())
                    + " ("
                    + candidates.size()
                    + " spots with blocks around)"
            );
        }
        return best;
    }

    static BlockPos findBestRootBreakPos(FigTreeHarvester self) {
        List targetLogs = self.getTargetClusterLogs();
        BlockPos centerPos = self.blockPos;
        ForagingTreeCluster activeTree = self.getActiveTreeTarget();
        if (targetLogs == null || centerPos == null || activeTree == null) {
            return null;
        }
        Set itemSet = activeTree.getItemSet();
        if (itemSet == null || itemSet.isEmpty()) {
            return null;
        }

        Iterator maxIt = itemSet.iterator();
        int maxY = ((BlockPos) maxIt.next()).getY();
        while (maxIt.hasNext()) {
            int y = ((BlockPos) maxIt.next()).getY();
            if (y > maxY) {
                maxY = y;
            }
        }

        Iterator minIt = itemSet.iterator();
        int minY = ((BlockPos) minIt.next()).getY();
        while (minIt.hasNext()) {
            int y = ((BlockPos) minIt.next()).getY();
            if (y < minY) {
                minY = y;
            }
        }

        int clearanceDepth = (maxY - minY) + 10;
        List<BlockPos> viable = new ArrayList<>();
        for (Object item : targetLogs) {
            BlockPos pos = (BlockPos) item;
            if (RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos)
                    && ForagingMacroFeature.INSTANCE.getCache().getIfPresent(pos) == null
                    && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, null, false, 0.0, 0.0F, 30, null) != null
                    && self.hasVerticalClearance(pos, clearanceDepth)) {
                viable.add(pos);
            }
        }

        if (viable.isEmpty()) {
            return null;
        }

        Iterator<BlockPos> it = viable.iterator();
        BlockPos bestPos = it.next();
        if (!it.hasNext()) {
            return bestPos;
        }

        double bestScore = scoreEtherwarpTarget(bestPos, centerPos);
        while (it.hasNext()) {
            BlockPos candidate = it.next();
            double candidateScore = scoreEtherwarpTarget(candidate, centerPos);
            if (Double.compare(bestScore, candidateScore) > 0) {
                bestPos = candidate;
                bestScore = candidateScore;
            }
        }
        return bestPos;
    }

    private static double scoreEtherwarpTarget(BlockPos pos, BlockPos centerPos) {
        double horizDist = WorldUtils.horizontalBlockDistance(pos, centerPos);
        float rotDist = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null)
            .computeDistance(Rotation.COMPANION.getRotationSecondary());
        return (double) rotDist * 0.5 + horizDist * 2.0 + (double) pos.getY();
    }

    static boolean hasRemainingFigTargets(FigTreeHarvester self) {
        ForagingTreeCluster activeTree = self.getActiveTreeTarget();
        ForagingTreeScanner.MappedTree currentCluster = self.getTargetCluster();
        if (activeTree == null || currentCluster == null) {
            return false;
        }

        List candidateClusters = self.findCandidateClusters();
        if (candidateClusters == null || candidateClusters.isEmpty()) {
            return false;
        }

        List<ForagingTreeScanner.MappedTree> otherClusters = new ArrayList<>();
        for (Object item : candidateClusters) {
            ForagingTreeScanner.MappedTree cluster = (ForagingTreeScanner.MappedTree) item;
            if (!Objects.equals(cluster, currentCluster)) {
                otherClusters.add(cluster);
            }
        }
        if (otherClusters.isEmpty()) {
            return false;
        }

        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        Vec3 playerPos = player.position();
        double currentDist = self.computeDistanceToCluster(currentCluster, playerPos);

        ForagingTreeScanner.MappedTree closestCluster = null;
        double closestDist = Double.MAX_VALUE;
        for (ForagingTreeScanner.MappedTree cluster : otherClusters) {
            double dist = self.computeDistanceToCluster(cluster, playerPos);
            if (closestCluster == null || Double.compare(closestDist, dist) > 0) {
                closestCluster = cluster;
                closestDist = dist;
            }
        }
        if (closestCluster == null || self.hasValidStandSpot(closestCluster)) {
            return false;
        }

        if (!(closestDist < currentDist * 0.4 || (closestDist < 10.0 && currentDist > 25.0))) {
            return false;
        }

        String formattedCurrent = String.format("%.1f", Arrays.copyOf(new Object[]{currentDist}, 1));
        String formattedNew = String.format("%.1f", Arrays.copyOf(new Object[]{closestDist}, 1));
        ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: switching tree, currentDist=" + formattedCurrent + ", newDist=" + formattedNew);
        ForagingMacroFeature.INSTANCE.applyIterable(activeTree.getItemSet());
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        self.primaryBlockPos = null;
        self.primaryCount = 0;
        self.secondaryCount = 0;
        self.alternateCount = 0;

        ForagingTreeCluster nextTree = self.selectTreeFromCluster(closestCluster);
        self.ensureWalkStarted();
        Set nextItems = nextTree.getItemSet();
        if (nextItems.isEmpty()) {
            self.clearActiveTreeLogs();
            return true;
        }

        Iterator minIt = nextItems.iterator();
        int minY = ((BlockPos) minIt.next()).getY();
        while (minIt.hasNext()) {
            int y = ((BlockPos) minIt.next()).getY();
            if (y < minY) {
                minY = y;
            }
        }
        self.count = minY;
        BlockPos nextRoot = self.resolveBlockPos();
        if (nextRoot != null) {
            self.processBlockPos(nextRoot);
        } else {
            self.clearActiveTreeLogs();
        }
        return true;
    }
}
