package zip.nebula.client.feature.foraging;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.BlockCentroidUtil;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Extracted helper routines for {@link MangroveTreeHarvester}. */
final class MangroveTreeHarvesterTasks {
    private MangroveTreeHarvesterTasks() {}

    static boolean hasAlternativeTree(MangroveTreeHarvester self) {
        ForagingMacroFeature.INSTANCE.updateStateAux();
        List list = self.findCandidateClusters();
        if (list.isEmpty()) {
            return false;
        } else {
            Iterable iterable = list;
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                ForagingTreeScanner.MappedTree mappedTree = (ForagingTreeScanner.MappedTree) item;
                boolean matched;
                if (self.hasValidStandSpot(mappedTree)) {
                    matched = false;
                } else if (self.isClusterReachable(mappedTree)) {
                    ForagingMacroFeature.INSTANCE.applyLabel("Route: " + mappedTree.getBlockName() + " tree has a honey block near its center, ignoring");
                    ForagingMacroFeature.INSTANCE.applyIterablePrimary(mappedTree.getBlocks());
                    matched = false;
                } else {
                    Iterable groundPositions = mappedTree.getGroundPositions();
                    if (groundPositions instanceof Collection && ((Collection) groundPositions).isEmpty()) {
                        matched = false;
                    } else {
                        label161: {
                            for (Object item2 : groundPositions) {
                                BlockPos pos = (BlockPos) item2;
                                if (ForagingMacroFeature.INSTANCE.getCache().getIfPresent(pos) == null) {
                                    matched = true;
                                    break label161;
                                }
                            }
                            matched = false;
                        }
                    }
                }
                if (matched) {
                    list2.add(item);
                }
            }
            List list3 = (List) list2;
            if (list3.isEmpty()) {
                return false;
            } else {
                ForagingTreeScanner.MappedTree mappedTree2;
                label159: {
                    BlockPos blockPos2 = ForagingMacroFeature.INSTANCE.getBlockPos();
                    if (blockPos2 != null) {
                        BlockPos pos2 = blockPos2;
                        Iterable iterable2 = list3;
                        Iterator it = iterable2.iterator();
                        if (!it.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        Object obj = it.next();
                        if (!it.hasNext()) {
                            mappedTree2 = (ForagingTreeScanner.MappedTree) obj;
                        } else {
                            ForagingTreeScanner.MappedTree mappedTree3 = (ForagingTreeScanner.MappedTree) obj;
                            double distSq = self.computeClusterCenter(mappedTree3).distanceToSqr(WorldUtils.centerOf(pos2));
                            do {
                                Object item3 = it.next();
                                ForagingTreeScanner.MappedTree mappedTree4 = (ForagingTreeScanner.MappedTree) item3;
                                double distSq2 = self.computeClusterCenter(mappedTree4).distanceToSqr(WorldUtils.centerOf(pos2));
                                if (Double.compare(distSq, distSq2) > 0) {
                                    obj = item3;
                                    distSq = distSq2;
                                }
                            } while (it.hasNext());
                            mappedTree2 = (ForagingTreeScanner.MappedTree) obj;
                        }
                        if (mappedTree2 != null) {
                            break label159;
                        }
                    }
                    Iterable iterable3 = list3;
                    Iterator it2 = iterable3.iterator();
                    if (!it2.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    Object item4 = it2.next();
                    if (!it2.hasNext()) {
                        mappedTree2 = (ForagingTreeScanner.MappedTree) item4;
                    } else {
                        ForagingTreeScanner.MappedTree mappedTree5 = (ForagingTreeScanner.MappedTree) item4;
                        Iterator it3 = mappedTree5.getGroundPositions().iterator();
                        if (!it3.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        BlockPos pos3 = (BlockPos) it3.next();
                        double distSq3 = MinecraftAccessor.getPlayer().position().distanceToSqr(WorldUtils.centerOf(pos3));
                        while (it3.hasNext()) {
                            BlockPos pos4 = (BlockPos) it3.next();
                            double distSq4 = MinecraftAccessor.getPlayer().position().distanceToSqr(WorldUtils.centerOf(pos4));
                            distSq3 = Math.min(distSq3, distSq4);
                        }
                        double value = distSq3;
                        do {
                            Object item5 = it2.next();
                            ForagingTreeScanner.MappedTree mappedTree6 = (ForagingTreeScanner.MappedTree) item5;
                            Iterator it4 = mappedTree6.getGroundPositions().iterator();
                            if (!it4.hasNext()) {
                                throw new NoSuchElementException();
                            }
                            BlockPos pos5 = (BlockPos) it4.next();
                            double distSq5 = MinecraftAccessor.getPlayer().position().distanceToSqr(WorldUtils.centerOf(pos5));
                            while (it4.hasNext()) {
                                BlockPos pos6 = (BlockPos) it4.next();
                                double distSq6 = MinecraftAccessor.getPlayer().position().distanceToSqr(WorldUtils.centerOf(pos6));
                                distSq5 = Math.min(distSq5, distSq6);
                            }
                            if (Double.compare(value, distSq5) > 0) {
                                item4 = item5;
                                value = distSq5;
                            }
                        } while (it2.hasNext());
                        mappedTree2 = (ForagingTreeScanner.MappedTree) item4;
                    }
                }
                ForagingTreeScanner.MappedTree mappedTree7 = mappedTree2;
                self.selectTreeFromCluster(mappedTree7);
                self.ensureWalkStarted();
                self.blockPos = null;
                self.primaryBlockPos = null;
                self.count = 0;
                self.nestedState = MangroveTreeHarvester.Mode.APPROACHING;
                ForagingMacroFeature.INSTANCE.applyLabel("Route: found nearby tree " + mappedTree7.getBlockName() + " -> APPROACHING nearest ground");
                return true;
            }
        }
    }

    static void processTargetDirect(MangroveTreeHarvester self) {
        if (self.getActiveTreeTarget() != null) {
            BlockMiningController.INSTANCE.updateState();
            BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
            BlockMiningController.INSTANCE.stopTask();
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
            if (!MinecraftAccessor.getPlayer().isInWater()) {
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
            }
            if (!self.matchesTreeArea("APPROACH_ROOTS")) {
                List list = self.resolveItemsAlternate();
                List list2 = self.resolveItemsSecondary();
                List list3 = self.resolveItemsFallback();
                BlockPos pos2 = MinecraftAccessor.getPlayer().blockPosition();
                BlockPos fallbackBlockPos2 = self.fallbackBlockPos;
                int count2 = list.size();
                int count3 = list2.size();
                int count4 = list3.size();
                boolean enabled2 = self.enabled;
                int secondaryCount2 = self.secondaryCount;
                int idx = count4;
                int index = count3;
                int index2 = count2;
                BlockPos pos3 = fallbackBlockPos2;
                BlockPos pos4 = pos2;
                ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: player=" + pos4 + ", center=" + pos3 + ", lower=" + index2 + ", upper=" + index + ", throw=" + idx + ", attempts=" + secondaryCount2 + ", fellToRoots=" + enabled2);
                if (!list3.isEmpty()) {
                    ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS -> TOP_AXE_THROW, " + list2.size() + " upper blocks remain and " + list3.size() + " are throwable");
                    self.extendedBlockPos = null;
                    self.nestedState = MangroveTreeHarvester.Mode.TOP_AXE_THROW;
                } else if (!self.enabled && !self.hasStatePrimary()) {
                    ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS -> MINE_DOWN_REACHABLE, player is still above root level");
                    self.extendedBlockPos = null;
                    self.nestedState = MangroveTreeHarvester.Mode.MINE_DOWN_REACHABLE;
                } else if (list.isEmpty()) {
                    if (list2.isEmpty()) {
                        ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: no lower blocks remain");
                        ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
                    } else {
                        ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: " + list2.size() + " upper blocks remain but none are reachable or throwable, abandoning");
                        self.skipCurrentTree("the remaining " + list2.size() + " upper blocks could not be reached or thrown at");
                    }
                    self.clearActiveTreeLogs();
                } else {
                    BlockPos pos5 = (BlockPos) CollectionsKt.minWithOrNull(list, self.resolveEntryComparatorAlternate());
                    if (pos5 != null) {
                        BlockPos pos6 = pos5;
                        BlockPos fallbackBlockPos3 = self.fallbackBlockPos;
                        if (self.fallbackBlockPos == null) {
                            BlockPos pos7 = self.findNextLogTarget();
                            self.fallbackBlockPos = pos7;
                            fallbackBlockPos3 = pos7;
                        }
                        BlockPos pos8 = fallbackBlockPos3;
                        BlockMiningController.MiningSettings activeWalkHandle = self.getActiveWalkHandle();
                        double value = activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2;
                        if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos6, value, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                            self.extendedBlockPos = null;
                            self.secondaryCount = 0;
                            self.nestedState = MangroveTreeHarvester.Mode.MINE_ROOTS;
                            ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS -> MINE_ROOTS, nearest root already reachable: " + pos6);
                        } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                            if (self.secondaryCount >= 3) {
                                ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: attempts exhausted for " + pos6 + ", ignoring root branch");
                                ForagingMacroFeature.INSTANCE.getCache().put(pos6, Unit.INSTANCE);
                                self.extendedBlockPos = null;
                                self.secondaryCount = 0;
                            } else {
                                if (self.extendedBlockPos == null) {
                                    Iterable activeTreeLogs = self.getActiveTreeLogs();
                                    Collection list4 = new ArrayList();
                                    for (Object item : activeTreeLogs) {
                                        BlockPos pos9 = (BlockPos) item;
                                        if (pos9.getY() < self.resolveCount() && pos9.getY() <= pos6.getY() + 3) {
                                            list4.add(item);
                                        }
                                    }
                                    activeTreeLogs = (List) list4;
                                    list4 = new ArrayList();
                                    for (Object item2 : activeTreeLogs) {
                                        BlockPos pos10 = (BlockPos) item2;
                                        if (self.secondaryCount == 0 || pos10.distSqr(pos6) < 16.0) {
                                            list4.add(item2);
                                        }
                                    }
                                    activeTreeLogs = (List) list4;
                                    List list5 = CollectionsKt.sortedWith(activeTreeLogs, ((java.util.Comparator) (first, second) -> zip.nebula.client.feature.foraging.MangroveTreeHarvester.compareSecondaryEntryEntries(self, pos6, first, second)));
                                    self.extendedBlockPos = (BlockPos) CollectionsKt.getOrNull(list5, RangesKt.coerceAtMost(self.secondaryCount, CollectionsKt.getLastIndex(list5)));
                                    if (self.extendedBlockPos == null) {
                                        self.extendedBlockPos = ForagingAxeManager.INSTANCE.resolveBlockPos(pos6, value - 1.0, SetsKt.emptySet(), ForagingMacroFeature.INSTANCE.getCache().asMap().keySet(), ((kotlin.jvm.functions.Function1) pos -> MangroveTreeHarvester.resolveDistance(self, pos6, (BlockPos) pos)));
                                    }
                                    if (self.extendedBlockPos == null) {
                                        ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: no walkable block near root " + pos6 + ", ignoring root branch");
                                        ForagingMacroFeature.INSTANCE.getCache().put(pos6, Unit.INSTANCE);
                                        self.secondaryCount = 0;
                                        return;
                                    }
                                    ForagingMacroFeature.INSTANCE.applyLabel("APPROACH_ROOTS: walking to " + self.extendedBlockPos + " for root " + pos6);
                                }
                                SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(self.extendedBlockPos);
                                PathTravelModes pathTravelModes = new PathTravelModes(false, false, false, false, false, false, 63, null);
                                long val = DurationKt.toDuration(5, DurationUnit.SECONDS);
                                WalkSettings walkSettings = new WalkSettings(Math.min(pos8.getY() + 4, self.resolveCount() - 1));
                                Runnable task = () -> MangroveTreeHarvester.processMangroveTreeHarvesterAlt(self, value);
                                PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, pathTravelModes, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> MangroveTreeHarvester.resolveMangroveTreeHarvester(self, (java.lang.String) str)), 1.0, val, walkSettings), null, 8, null);
                            }
                        }
                    }
                }
            }
        }
    }

    static void processTargetPrimary(MangroveTreeHarvester self) {
        Object targetCluster = self.getTargetCluster();
        if (targetCluster == null) {
            self.clearActiveTreeLogs();
        } else {
            ForagingTreeScanner.MappedTree mappedTree = ((ForagingTreeScanner.MappedTree) targetCluster);
            List groundPositions = mappedTree.getGroundPositions();
            if (self.getTargetClusterLogs().isEmpty()) {
                ForagingMacroFeature.INSTANCE.applyLabel("APPROACHING: no remaining blocks, abandoning tree");
                self.skipCurrentTree("it has already been chopped");
                self.clearActiveTreeLogs();
            } else if (groundPositions.isEmpty()) {
                ForagingMacroFeature.INSTANCE.applyLabel("APPROACHING: no ground positions (etherwarp targets) for this tree, abandoning");
                self.skipCurrentTree("there are no etherwarp spots for it");
                self.clearActiveTreeLogs();
            } else {
                if (self.blockPos == null) {
                    Iterable iterable = groundPositions;
                    Collection list = new ArrayList();
                    for (Object item : iterable) {
                        BlockPos pos = (BlockPos) item;
                        if (ForagingMacroFeature.INSTANCE.getCache().getIfPresent(pos) == null) {
                            list.add(item);
                        }
                    }
                    iterable = (List) list;
                    Iterator it = iterable.iterator();
                    if (!it.hasNext()) {
                        targetCluster = null;
                    } else {
                        Object obj = it.next();
                        if (!it.hasNext()) {
                            targetCluster = obj;
                        } else {
                            BlockPos pos2 = (BlockPos) obj;
                            double distSq = WorldUtils.centerOf(pos2).distanceToSqr(MinecraftAccessor.getPlayer().position());
                            do {
                                Object item2 = it.next();
                                BlockPos pos3 = (BlockPos) item2;
                                double distSq2 = WorldUtils.centerOf(pos3).distanceToSqr(MinecraftAccessor.getPlayer().position());
                                if (Double.compare(distSq, distSq2) > 0) {
                                    obj = item2;
                                    distSq = distSq2;
                                }
                            } while (it.hasNext());
                            targetCluster = obj;
                        }
                    }
                    self.blockPos = (BlockPos)(targetCluster);
                }
                if (self.blockPos == null) {
                    ForagingMacroFeature.INSTANCE.applyLabel("APPROACHING: no unignored ground positions remain, abandoning tree");
                    self.skipCurrentTree("all etherwarp spots for it have already failed");
                    self.clearActiveTreeLogs();
                } else {
                    BlockPos blockPos2 = self.blockPos;
                    if (self.matchesBlockPos(blockPos2)) {
                        self.processBlockPos(blockPos2, "APPROACHING: already standing on etherwarp target");
                    } else if (self.isBlockPos(blockPos2)) {
                        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                        self.primaryBlockPos = null;
                        self.nestedState = MangroveTreeHarvester.Mode.ETHERWARP_TO_TOP;
                        ForagingMacroFeature.INSTANCE.applyLabel("APPROACHING -> ETHERWARP_TO_TOP from current ground, target=" + blockPos2);
                    } else if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                        BlockPos primaryBlockPos2 = self.primaryBlockPos;
                        if (primaryBlockPos2 != null) {
                            BlockPos pos4 = !self.isBlockPos(primaryBlockPos2, Objects.equals(WorldUtils.getBlockStateOrCached(primaryBlockPos2).getBlock(), Blocks.WATER)) ? primaryBlockPos2 : null;
                            if (pos4 != null) {
                                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                                self.itemSet.add(pos4);
                                self.primaryBlockPos = null;
                                ForagingMacroFeature.INSTANCE.applyLabel("APPROACHING: approach position " + pos4 + " became obstructed, selecting another");
                            }
                        }
                    } else if (self.count > 3) {
                        ForagingMacroFeature.INSTANCE.applyLabel("APPROACHING: exhausted approach attempts, abandoning tree");
                        self.skipCurrentTree("it could not get close enough to etherwarp");
                        self.clearActiveTreeLogs();
                    } else {
                        if (self.primaryBlockPos == null) {
                            self.primaryBlockPos = self.resolveBlockPos(mappedTree, blockPos2);
                            if (self.primaryBlockPos == null) {
                                ForagingMacroFeature.INSTANCE.getCache().put(blockPos2, Unit.INSTANCE);
                                self.blockPos = null;
                                int idx = self.count++;
                                ForagingMacroFeature.INSTANCE.applyLabel("APPROACHING: no walkable approach position found near tree for " + blockPos2 + " (attempt " + self.count + "/3)");
                                if (self.count > 3) {
                                    self.skipCurrentTree("it could not find a safe place to walk near the etherwarp spot");
                                    self.clearActiveTreeLogs();
                                }
                                return;
                            }
                            ForagingMacroFeature.INSTANCE.applyLabel("APPROACHING: walking to approach position " + self.primaryBlockPos + " before etherwarp target=" + blockPos2);
                        }
                        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(self.primaryBlockPos);
                        MacroTravelSettings travelConfig = ForagingMacroFeature.INSTANCE.getTravelConfig();
                        long val = DurationKt.toDuration(5, DurationUnit.SECONDS);
                        Runnable task = () -> MangroveTreeHarvester.processMangroveTreeHarvester(self, blockPos2);
                        PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, spatialTarget, travelConfig, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> MangroveTreeHarvester.resolveMangroveTreeHarvester(self, blockPos2, (java.lang.String) str)), 2.0, val), null, 8, null);
                    }
                }
            }
        }
    }

    static void processTargetCached(MangroveTreeHarvester self) {
        ForagingTreeCluster activeTreeTarget = self.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            if (!self.matchesTreeArea("MINE_ROOTS")) {
                if (MinecraftAccessor.getPlayer().isUnderWater()) {
                    InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
                } else {
                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                }
                int y = MinecraftAccessor.getPlayer().blockPosition().getY();
                double y2 = MinecraftAccessor.getPlayer().getEyePosition().y;
                double value = self.resolveDistance();
                int idx = self.resolveCount();
                int count2 = self.resolveItemsAlternate().size();
                int count3 = self.resolveItemsSecondary().size();
                BlockPos blockPos2 = foragingTreeCluster.getBlockPos();
                int index = count3;
                int index2 = count2;
                int index3 = idx;
                double value2 = value;
                double value3 = y2;
                int index4 = y;
                ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS: playerY=" + index4 + ", eyeY=" + value3 + ", upperCutoffY=" + value2 + ", upperMinY=" + index3 + ", lower=" + index2 + ", upper=" + index + ", target=" + blockPos2);
                BlockMiningController.MiningSettings activeWalkHandle = self.getActiveWalkHandle();
                double value4 = activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2;
                List list = self.resolveItemsSecondary();
                List list2 = self.resolveItemsFallback();
                if (!list2.isEmpty()) {
                    ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS -> TOP_AXE_THROW, " + list.size() + " upper blocks remain and " + list2.size() + " are throwable");
                    foragingTreeCluster.setBlockPos(null);
                    foragingTreeCluster.getPrimaryItemSet().clear();
                    self.secondaryBlockPos = null;
                    self.nestedState = MangroveTreeHarvester.Mode.TOP_AXE_THROW;
                } else {
                    if (foragingTreeCluster.getBlockPos() != null && ForagingMacroFeature.INSTANCE.canHandleBlockPos(foragingTreeCluster.getBlockPos())) {
                        Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, foragingTreeCluster.getBlockPos(), value4, null, false, false, false, false, false, false, false, null, 2044, null);
                        if (rotation != null) {
                            self.stopText("MINE_ROOTS");
                            BlockMiningController.INSTANCE.applyBlockPos(foragingTreeCluster.getBlockPos(), self.getActiveWalkHandle());
                            return;
                        }
                        ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS: target " + foragingTreeCluster.getBlockPos() + " no longer reachable, ignoring");
                        ForagingMacroFeature.INSTANCE.getCache().put(foragingTreeCluster.getBlockPos(), Unit.INSTANCE);
                        foragingTreeCluster.setBlockPos(null);
                        foragingTreeCluster.getPrimaryItemSet().clear();
                    }
                    List list3 = self.resolveItemsAlternate();
                    if (list3.isEmpty()) {
                        if (list.isEmpty()) {
                            ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS: tree complete");
                            ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
                        } else {
                            ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS: " + list.size() + " upper blocks remain but none are reachable or throwable, abandoning");
                            self.skipCurrentTree("the remaining " + list.size() + " upper blocks could not be reached or thrown at");
                        }
                        self.clearActiveTreeLogs();
                    } else {
                        Iterable iterable = list3;
                        Collection list4 = new ArrayList();
                        for (Object item : iterable) {
                            BlockPos pos = (BlockPos) item;
                            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, value4, null, false, false, false, false, false, false, false, null, 2044, null) != null) {
                                list4.add(item);
                            }
                        }
                        BlockPos pos2 = (BlockPos) CollectionsKt.minWithOrNull((List) list4, self.resolveEntryComparatorAlternate());
                        if (pos2 == null) {
                            ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS -> APPROACH_ROOTS, no reachable lower blocks");
                            foragingTreeCluster.setBlockPos(null);
                            foragingTreeCluster.getPrimaryItemSet().clear();
                            self.nestedState = MangroveTreeHarvester.Mode.APPROACH_ROOTS;
                        } else {
                            ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS: selected lower mining target " + pos2);
                            self.processForagingTreeCluster(foragingTreeCluster, pos2);
                            self.stopText("MINE_ROOTS");
                            Rotation rotation2 = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos2, value4, null, false, false, false, false, false, false, false, null, 2044, null);
                            if (rotation2 != null) {
                                Rotation rotation3 = rotation2;
                                ForagingMacroFeature.INSTANCE.applyLabel("MINE_ROOTS: selected target handoff details, " + self.resolveText(pos2, rotation3, value4));
                            }
                            BlockMiningController.INSTANCE.applyBlockPos(pos2, self.getActiveWalkHandle());
                        }
                    }
                }
            }
        }
    }

    static void processTargetAlternate(MangroveTreeHarvester self) {
        ForagingTreeCluster activeTreeTarget = self.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            if (!self.matchesTreeArea("TOP_REACHABLE")) {
                if (!self.isText("TOP_REACHABLE")) {
                    if (MinecraftAccessor.getPlayer().isUnderWater()) {
                        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
                    } else {
                        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                    }
                    int y = MinecraftAccessor.getPlayer().blockPosition().getY();
                    double y2 = MinecraftAccessor.getPlayer().getEyePosition().y;
                    double value = self.resolveDistance();
                    int idx = self.resolveCount();
                    int count2 = self.resolveItems().size();
                    int count3 = self.resolveItemsSecondary().size();
                    int count4 = self.resolveItemsAlternate().size();
                    BlockPos blockPos2 = foragingTreeCluster.getBlockPos();
                    int index = count4;
                    int index2 = count3;
                    int index3 = count2;
                    int index4 = idx;
                    double value2 = value;
                    double value3 = y2;
                    int index5 = y;
                    ForagingMacroFeature.INSTANCE.applyLabel("TOP_REACHABLE: playerY=" + index5 + ", eyeY=" + value3 + ", upperCutoffY=" + value2 + ", upperMinY=" + index4 + ", aboveFeet=" + index3 + ", upper=" + index2 + ", lower=" + index + ", target=" + blockPos2);
                    double value4 = 4.5;
                    if (foragingTreeCluster.getBlockPos() != null && !self.isBlockPosSecondary(foragingTreeCluster.getBlockPos())) {
                        ForagingMacroFeature.INSTANCE.applyLabel("TOP_REACHABLE: clearing below-feet target " + foragingTreeCluster.getBlockPos() + "; top phase only mines above feet");
                        MangroveTreeHarvester.invokeWithDefaults(self, foragingTreeCluster, false, 2, null);
                    }
                    if (foragingTreeCluster.getBlockPos() != null && ForagingMacroFeature.INSTANCE.canHandleBlockPos(foragingTreeCluster.getBlockPos())) {
                        Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, foragingTreeCluster.getBlockPos(), value4, null, false, false, false, false, false, false, false, null, 2044, null);
                        if (self.isState() && rotation != null) {
                            if (!MinecraftAccessor.getPlayer().isInWater()) {
                                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                            }
                            self.stopText("TOP_REACHABLE");
                            BlockMiningController.INSTANCE.applyBlockPos(foragingTreeCluster.getBlockPos(), self.resolveTarget());
                        } else {
                            self.processEnabled(false);
                            ForagingMacroFeature.INSTANCE.applyLabel("TOP_REACHABLE: target " + foragingTreeCluster.getBlockPos() + " is not reachable now, ignoring only that block and rescanning");
                            ForagingMacroFeature.INSTANCE.getCachePrimary().put(foragingTreeCluster.getBlockPos(), Unit.INSTANCE);
                            self.resetForagingTreeCluster(foragingTreeCluster, false);
                            BlockPos pos = self.resolveBlockPos();
                            if (pos != null) {
                                ForagingMacroFeature.INSTANCE.applyLabel("TOP_REACHABLE: recovered reachable above-feet target after rescan: " + pos);
                                self.processForagingTreeCluster(foragingTreeCluster, pos);
                            } else {
                                if (!self.resolveItemsFallback().isEmpty()) {
                                    self.processText("TOP_REACHABLE: above-feet blocks remain but direct mining cannot reach them");
                                } else {
                                    self.processTextPrimary("TOP_REACHABLE: no above-feet blocks remain after rescan");
                                }
                            }
                        }
                    } else {
                        self.processEnabled(false);
                        BlockPos blockPos3 = foragingTreeCluster.getBlockPos();
                        if (blockPos3 != null) {
                            BlockPos pos2 = blockPos3;
                            ForagingMacroFeature.INSTANCE.getCache().put(pos2, Unit.INSTANCE);
                        }
                        self.resetForagingTreeCluster(foragingTreeCluster, false);
                        BlockPos pos3 = self.resolveBlockPos();
                        if (pos3 != null) {
                            int y3 = pos3.getY();
                            int y4 = MinecraftAccessor.getPlayer().blockPosition().getY();
                            int index6 = self.resolveCount();
                            int index7 = y4;
                            int index8 = y3;
                            ForagingMacroFeature.INSTANCE.applyLabel("TOP_REACHABLE: selected above-feet mining target " + pos3 + " (targetY=" + index8 + ", playerY=" + index7 + ", upperMinY=" + index6 + ")");
                            self.processForagingTreeCluster(foragingTreeCluster, pos3);
                        } else {
                            if (!self.resolveItemsFallback().isEmpty()) {
                                self.processText("TOP_REACHABLE: no directly reachable above-feet target");
                            } else {
                                self.processTextPrimary("TOP_REACHABLE: all above-feet blocks are done");
                            }
                        }
                    }
                }
            }
        }
    }

    static void processTargetExtended(MangroveTreeHarvester self) {
        ForagingTreeCluster activeTreeTarget = self.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            if (!self.matchesTreeArea("MINE_DOWN_REACHABLE")) {
                if (!self.isText("MINE_DOWN_REACHABLE")) {
                    if (MinecraftAccessor.getPlayer().isUnderWater()) {
                        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
                    } else {
                        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                    }
                    int y = MinecraftAccessor.getPlayer().blockPosition().getY();
                    double y2 = MinecraftAccessor.getPlayer().getEyePosition().y;
                    int count2 = self.resolveItemsPrimary().size();
                    int count3 = self.resolveItems().size();
                    BlockPos pos = self.resolveBlockPosSecondary();
                    BlockPos blockPos2 = foragingTreeCluster.getBlockPos();
                    BlockPos pos2 = pos;
                    int idx = count3;
                    int index = count2;
                    double value = y2;
                    int index2 = y;
                    ForagingMacroFeature.INSTANCE.applyLabel("MINE_DOWN_REACHABLE: playerY=" + index2 + ", eyeY=" + value + ", below=" + index + ", aboveFeet=" + idx + ", support=" + pos2 + ", target=" + blockPos2);
                    if (!self.enabled && !self.hasStatePrimary() && foragingTreeCluster.getBlockPos() == null) {
                        BlockPos pos3 = self.resolveBlockPos();
                        if (pos3 != null) {
                            ForagingMacroFeature.INSTANCE.applyLabel("MINE_DOWN_REACHABLE -> TOP_REACHABLE, above-feet target became reachable: " + pos3);
                            self.resetForagingTreeCluster(foragingTreeCluster, false);
                            self.processForagingTreeCluster(foragingTreeCluster, pos3);
                            self.nestedState = MangroveTreeHarvester.Mode.TOP_REACHABLE;
                            return;
                        }
                    }
                    if (!self.resolveItemsFallback().isEmpty()) {
                        self.processText("MINE_DOWN_REACHABLE: top blocks still remain");
                    } else {
                        BlockPos pos4 = self.resolveBlockPosSecondary();
                        if (foragingTreeCluster.getBlockPos() != null && (self.isBlockPosSecondary(foragingTreeCluster.getBlockPos()) || Objects.equals(foragingTreeCluster.getBlockPos(), pos4))) {
                            ForagingMacroFeature.INSTANCE.applyLabel("MINE_DOWN_REACHABLE: clearing non-lower target " + foragingTreeCluster.getBlockPos() + " (support=" + pos4 + ")");
                            self.resetForagingTreeCluster(foragingTreeCluster, false);
                        }
                        BlockMiningController.MiningSettings activeWalkHandle = self.getActiveWalkHandle();
                        double value2 = activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2;
                        if (foragingTreeCluster.getBlockPos() != null && ForagingMacroFeature.INSTANCE.canHandleBlockPos(foragingTreeCluster.getBlockPos())) {
                            Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, foragingTreeCluster.getBlockPos(), value2, null, false, false, false, false, false, false, false, null, 2044, null);
                            if (rotation != null) {
                                if (!MinecraftAccessor.getPlayer().isInWater()) {
                                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                                }
                                self.stopText("MINE_DOWN_REACHABLE");
                                BlockMiningController.INSTANCE.applyBlockPos(foragingTreeCluster.getBlockPos(), self.resolveTarget());
                            } else {
                                self.processEnabled(false);
                                ForagingMacroFeature.INSTANCE.applyLabel("MINE_DOWN_REACHABLE: target " + foragingTreeCluster.getBlockPos() + " is no longer reachable, ignoring and rescanning below-feet targets");
                                ForagingMacroFeature.INSTANCE.getCache().put(foragingTreeCluster.getBlockPos(), Unit.INSTANCE);
                                self.resetForagingTreeCluster(foragingTreeCluster, false);
                                BlockPos pos5 = self.resolveBlockPosPrimary();
                                if (pos5 != null) {
                                    ForagingMacroFeature.INSTANCE.applyLabel("MINE_DOWN_REACHABLE: recovered below-feet target after rescan: " + pos5);
                                    self.processForagingTreeCluster(foragingTreeCluster, pos5);
                                } else {
                                    self.processTextSecondary("MINE_DOWN_REACHABLE: no reachable below-feet target after rescan");
                                }
                            }
                        } else {
                            self.processEnabled(false);
                            BlockPos blockPos3 = foragingTreeCluster.getBlockPos();
                            if (blockPos3 != null) {
                                BlockPos pos6 = blockPos3;
                                ForagingMacroFeature.INSTANCE.getCache().put(pos6, Unit.INSTANCE);
                            }
                            self.resetForagingTreeCluster(foragingTreeCluster, false);
                            BlockPos pos7 = self.resolveBlockPosPrimary();
                            if (pos7 != null) {
                                ForagingMacroFeature.INSTANCE.applyLabel("MINE_DOWN_REACHABLE: selected nearby reachable below-feet target " + pos7 + " (support=" + pos4 + ")");
                                self.processForagingTreeCluster(foragingTreeCluster, pos7);
                            } else {
                                self.processTextSecondary("MINE_DOWN_REACHABLE: no reachable below-feet blocks remain");
                            }
                        }
                    }
                }
            }
        }
    }

    static void processTargetFallback(MangroveTreeHarvester self) {
        BlockPos pos = null;
        ForagingTreeCluster activeTreeTarget = self.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            if (!self.matchesTreeArea("TOP_AXE_THROW")) {
                if (!self.isText("TOP_AXE_THROW")) {
                    BlockMiningController.INSTANCE.updateState();
                    BlockMiningController.INSTANCE.applyEnabled(false);
                    BlockMiningController.INSTANCE.stopTask();
                    InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
                    if (MinecraftAccessor.getPlayer().isUnderWater()) {
                        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
                    } else {
                        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                    }
                    BlockPos pos2 = self.resolveBlockPos();
                    if (pos2 != null) {
                        ForagingMacroFeature.INSTANCE.applyLabel("TOP_AXE_THROW -> TOP_REACHABLE, recovered reachable above-feet target " + pos2);
                        MangroveTreeHarvester.invokeWithDefaults(self, foragingTreeCluster, false, 2, null);
                        self.processForagingTreeCluster(foragingTreeCluster, pos2);
                        self.nestedState = MangroveTreeHarvester.Mode.TOP_REACHABLE;
                    } else if (self.getActionTimer().hasElapsed(false)) {
                        label96: {
                            BlockPos blockPos2 = foragingTreeCluster.getBlockPos();
                            if (blockPos2 != null) {
                                BlockPos pos3 = self.resolveItemsFallback().contains(blockPos2) && ForagingMacroFeature.INSTANCE.canHandleBlockPos(blockPos2) ? blockPos2 : null;
                                if (pos3 != null) {
                                    pos = pos3;
                                    break label96;
                                }
                            }
                            pos = (BlockPos) CollectionsKt.minWithOrNull(self.resolveItemsFallback(), self.resolveEntryComparatorPrimary());
                        }
                        pos2 = pos;
                        if (pos2 != null) {
                            self.markLogBroken(foragingTreeCluster, pos2, ForagingMacroFeature.INSTANCE.getForagingBlock());
                            self.secondaryBlockPos = null;
                            int count2 = self.resolveItemsFallback().size();
                            int count3 = self.resolveItemsSecondary().size();
                            int y = MinecraftAccessor.getPlayer().blockPosition().getY();
                            int idx = count3;
                            int index = count2;
                            ForagingMacroFeature.INSTANCE.applyLabel("TOP_AXE_THROW: throwing at top target " + pos2 + " (throwRemaining=" + index + ", upper=" + idx + ", playerY=" + y + ")");
                            ForagingAxeManager.Mode mode = ForagingAxeManager.INSTANCE.resolveBlockPosAlt(pos2, self.getActionTimer(), self.getBlacklistCache(), 2, false);
                            if (mode == ForagingAxeManager.Mode.OBSTRUCTED) {
                                ForagingMacroFeature.INSTANCE.applyLabel("TOP_AXE_THROW: obstructed ray to " + pos2 + ", ignoring and changing target");
                                ForagingMacroFeature.INSTANCE.getCachePrimary().put(pos2, Unit.INSTANCE);
                                foragingTreeCluster.setBlockPos(null);
                            } else {
                                if (mode == ForagingAxeManager.Mode.MAX_ATTEMPTS) {
                                    ForagingMacroFeature.INSTANCE.applyLabel("TOP_AXE_THROW: max attempts on " + pos2 + ", ignoring and continuing top cleanup");
                                    ForagingMacroFeature.INSTANCE.getCache().put(pos2, Unit.INSTANCE);
                                    foragingTreeCluster.setBlockPos(null);
                                }
                            }
                        } else {
                            MangroveTreeHarvester.invokeWithDefaults(self, foragingTreeCluster, false, 2, null);
                            MangroveTreeHarvester.invokeWithDefaults(self, false, 1, null);
                            if (!self.enabled && !self.hasStatePrimary()) {
                                self.processTextPrimary("TOP_AXE_THROW: no unobstructed throw targets remain");
                            } else {
                                List list = self.resolveItemsAlternate();
                                if (!list.isEmpty()) {
                                    ForagingMacroFeature.INSTANCE.applyLabel("TOP_AXE_THROW: no unobstructed throw targets remain -> APPROACH_ROOTS (lower=" + list.size() + ")");
                                    self.processTargetResolved();
                                } else if (self.getTargetClusterLogs().isEmpty()) {
                                    ForagingMacroFeature.INSTANCE.applyLabel("TOP_AXE_THROW: no unobstructed throw targets remain: tree complete");
                                    ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
                                    self.clearActiveTreeLogs();
                                } else {
                                    ForagingMacroFeature.INSTANCE.applyLabel("TOP_AXE_THROW: no unobstructed throw targets remain: " + self.getTargetClusterLogs().size() + " blocks remain but no top or root targets are usable, abandoning");
                                    self.skipCurrentTree("the remaining " + self.getTargetClusterLogs().size() + " blocks could not be reached or thrown at");
                                    self.clearActiveTreeLogs();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    static void processTargetInternal(MangroveTreeHarvester self) {
        ForagingTreeCluster activeTreeTarget = self.getActiveTreeTarget();
        if (activeTreeTarget != null) {
            ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
            if (!self.matchesTreeArea("MINE_SUPPORT")) {
                if (!self.isText("MINE_SUPPORT")) {
                    if (MinecraftAccessor.getPlayer().isUnderWater()) {
                        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
                    } else {
                        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                    }
                    if (!self.enabled && !self.hasStatePrimary()) {
                        BlockPos pos = self.resolveBlockPos();
                        if (pos != null) {
                            ForagingMacroFeature.INSTANCE.applyLabel("MINE_SUPPORT -> TOP_REACHABLE, above-feet target became reachable: " + pos);
                            MangroveTreeHarvester.invokeWithDefaults(self, foragingTreeCluster, false, 2, null);
                            self.processForagingTreeCluster(foragingTreeCluster, pos);
                            self.nestedState = MangroveTreeHarvester.Mode.TOP_REACHABLE;
                            return;
                        }
                    }
                    if (!self.resolveItemsFallback().isEmpty()) {
                        self.processText("MINE_SUPPORT: top blocks still remain");
                    } else {
                        BlockPos pos2 = self.resolveBlockPosPrimary();
                        if (pos2 != null) {
                            ForagingMacroFeature.INSTANCE.applyLabel("MINE_SUPPORT -> MINE_DOWN_REACHABLE, lower target became reachable before support: " + pos2);
                            MangroveTreeHarvester.invokeWithDefaults(self, foragingTreeCluster, false, 2, null);
                            self.processForagingTreeCluster(foragingTreeCluster, pos2);
                            self.nestedState = MangroveTreeHarvester.Mode.MINE_DOWN_REACHABLE;
                        } else {
                            pos2 = self.resolveBlockPosSecondary();
                            int y = MinecraftAccessor.getPlayer().blockPosition().getY();
                            int count2 = self.resolveItemsAlternate().size();
                            BlockPos blockPos2 = foragingTreeCluster.getBlockPos();
                            int idx = count2;
                            int index = y;
                            ForagingMacroFeature.INSTANCE.applyLabel("MINE_SUPPORT: playerY=" + index + ", support=" + pos2 + ", lower=" + idx + ", target=" + blockPos2);
                            if (pos2 == null) {
                                MangroveTreeHarvester.invokeWithDefaults(self, foragingTreeCluster, false, 2, null);
                                if (!self.isState()) {
                                    ForagingMacroFeature.INSTANCE.applyLabel("MINE_SUPPORT: no support and player is falling, waiting to land");
                                } else {
                                    ForagingMacroFeature.INSTANCE.applyLabel("MINE_SUPPORT: no support under player -> APPROACH_ROOTS");
                                    self.processTargetResolved();
                                }
                            } else {
                                BlockMiningController.MiningSettings activeWalkHandle = self.getActiveWalkHandle();
                                double value = activeWalkHandle != null ? activeWalkHandle.getReach() : 4.2;
                                if (!Objects.equals(foragingTreeCluster.getBlockPos(), pos2)) {
                                    MangroveTreeHarvester.invokeWithDefaults(self, foragingTreeCluster, false, 2, null);
                                    ForagingMacroFeature.INSTANCE.applyLabel("MINE_SUPPORT: selected support block below player " + pos2);
                                    self.processForagingTreeCluster(foragingTreeCluster, pos2);
                                } else if (!ForagingMacroFeature.INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos2))) {
                                    ForagingMacroFeature.INSTANCE.applyLabel("MINE_SUPPORT: support " + pos2 + " disappeared, waiting for fall");
                                    MangroveTreeHarvester.invokeWithDefaults(self, foragingTreeCluster, false, 2, null);
                                } else {
                                    Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos2, value, null, false, false, false, false, false, false, false, null, 2044, null);
                                    if (rotation != null) {
                                        if (!MinecraftAccessor.getPlayer().isInWater()) {
                                            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                                        }
                                        self.stopText("MINE_SUPPORT");
                                        BlockMiningController.INSTANCE.applyBlockPos(pos2, self.getActiveWalkHandle());
                                    } else {
                                        MangroveTreeHarvester.invokeWithDefaults(self, false, 1, null);
                                        ForagingMacroFeature.INSTANCE.applyLabel("MINE_SUPPORT: support " + pos2 + " is not directly reachable, moving to roots");
                                        ForagingMacroFeature.INSTANCE.getCache().put(pos2, Unit.INSTANCE);
                                        MangroveTreeHarvester.invokeWithDefaults(self, foragingTreeCluster, false, 2, null);
                                        self.processTargetResolved();
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
