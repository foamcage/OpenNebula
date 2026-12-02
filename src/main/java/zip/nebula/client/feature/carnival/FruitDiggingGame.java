package zip.nebula.client.feature.carnival;

import com.mojang.authlib.GameProfile;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.Job;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class FruitDiggingGame implements CarnivalMinigame {

    public static final FruitDiggingGame INSTANCE = new FruitDiggingGame();

    public static final String GAME_NAME = "Fruit Digging";

    public static final String NPC_NAME = "Carnival Pirateman";

    public static final Vec3 NPC_POSITION = new Vec3(-107.0, 73.0, 28.0);

    public static final String DIALOGUE_ACCEPT = "[Aye sure do!]";

    public static final String SHOVEL_ITEM_ID = "CARNIVAL_SHOVEL";

    public static final AABB BOARD_BOUNDS = new AABB(-112.0, 72.0, 19.0, -105.0, 76.0, 26.0);

    public static final Vec3 BOARD_CENTER = new Vec3(-108.5, 73.0, 22.5);

    public static final Regex MINES_CLUE_REGEX = new Regex("^MINES! There (?:is|are) (\\d+) bombs? hidden nearby\\.$");

    public static final Regex TREASURE_CLUE_REGEX = new Regex("^TREASURE! There is an? (.+) nearby\\.$");

    public static final Regex NO_FRUITS_CLUE_REGEX = new Regex("^(?:TREASURE|ANCHOR)! There are no fruits nearby!$");

    public static final Regex REVEAL_LABEL_REGEX = new Regex("^([A-Za-z ]+?)(?: \\(\\+([\\d,]+)\\))?$");

    public static FruitDiggingGame.BoardCell[] boardCells;

    public static final HashSet seenLabelEntityIds;

    public static BlockPos lastDugPos;

    public static int digCount;

    public static int totalScore;

    public static FruitDiggingRecommendation recommendedMove;

    public static BlockPos activeDigPos;

    public static RotationHandle activeRotation;

    public static boolean walkingToBoard;

    public static boolean solverOnlyMode;

    public static TimeMark lastDigCompletedAt;

    public static boolean awaitingDigFeedback;

    public static TimeMark lastClueReceivedAt;

    public static boolean coconutShieldActive;

    public static boolean dowsingEnabled;

    public static TimeMark digStartedAt;

    public static Job solverJob;

    public static int gameGeneration;

    public static int boardVersion;

    public static int solvedBoardVersion;

    public static final HashMap headEntityToCellIndex;

    public static FruitDiggingTileType currentShovelMode;

    public static TimeMark lastShovelToggleAt;

    public static ItemStack lastMainHandStack;

    public static long mainHandChangedAt;

    public static TimeMark gameStartedAt;

    @Override
    public void onGameStart() {
        solverOnlyMode = false;
        FruitDiggingRecommendation fruitDiggingRecommendation = this.updateAndSelectMove(true);
        if (fruitDiggingRecommendation != null) {
            FruitDiggingRecommendation fruitDiggingRecommendation2;
            BlockPos pos;
            label106: {
                fruitDiggingRecommendation2 = fruitDiggingRecommendation;
                LocalPlayer player = MinecraftAccessor.getPlayer();
                pos = this.gridCoordsToBlockPos(fruitDiggingRecommendation2.getRow(), fruitDiggingRecommendation2.getCol());
                if ((activeRotation != null) && (activeRotation.isStateSecondary())) {
                    RotationTarget rotationTarget = activeRotation != null ? activeRotation.getClientInterface() : null;
                    if (Objects.equals(rotationTarget instanceof BlockAim ? (rotationTarget instanceof BlockAim ? (BlockAim) rotationTarget : null).getPos() : null, pos)) {
                        break label106;
                    }
                }
                activeRotation = RotationController.invokeWithDefaults(RotationController.INSTANCE, new BlockAim(pos, player.blockInteractionRange()), new AimSettings(CarnivalMacroFeature.INSTANCE.getRotationSpeed().doubleValue()), false, 4, null);
            }
            boolean flag = digCount == 14;
            boolean matched = activeDigPos != null || !dowsingEnabled || flag || this.ensureShovelMode(fruitDiggingRecommendation2.getDowsingMode());
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            boolean matched2 = Objects.equals(hitResult instanceof BlockHitResult ? (hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null).getBlockPos() : null, pos) && MinecraftAccessor.getInstance().gui.screen() == null;
            if (matched2 && matched) {
                if (activeDigPos == null) {
                    digStartedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
                }
                activeDigPos = pos;
                InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
            } else {
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            }
        }
    }

    private Integer blockPosToCellIndex(BlockPos pos) {
        int idx = pos.getX() - -112;
        int index = pos.getZ() - 19;
        return ((0 <= idx) && (idx < 7)) && ((0 <= index) && (index < 7)) ? index * 7 + idx : null;
    }


    @Override
    public void onBlockUpdate(BlockUpdateEvent.Changed changed) {
        if (Objects.equals(changed.getPos(), activeDigPos) && Objects.equals(changed.getNewState().getBlock(), Blocks.SANDSTONE)) {
            this.onDigBlockCompleted(changed.getPos());
        }
    }

    public static final void setCoconutShieldActive(boolean flag) {
        coconutShieldActive = flag;
    }

    private BlockPos gridCoordsToBlockPos(int idx, int index) {
        return new BlockPos(-112 + index, 72, 19 + idx);
    }

    private String formatBoardSummary() {
        Iterable indices = ArraysKt.getIndices(boardCells);
        Collection list = new ArrayList();
        Iterator it = indices.iterator();
        while (it.hasNext()) {
            int idx = ((IntIterator) it).nextInt();
            FruitDiggingGame.BoardCell boardCell = boardCells[idx];
            String[] strs = new String[7];
            CarnivalFruitType revealedFruit = boardCell.getRevealedFruit();
            strs[0] = revealedFruit != null ? revealedFruit.getLabel() : null;
            String[] strs2 = strs;
            byte sizeDp = 1;
            revealedFruit = boardCell.getAnchoredFruit();
            String str;
            if (revealedFruit != null) {
                CarnivalFruitType carnivalFruitType = revealedFruit;
                byte sizeDp2 = 1;
                String text = "anchored " + carnivalFruitType.getLabel();
                strs2 = strs;
                sizeDp = sizeDp2;
                str = text;
            } else {
                str = null;
            }
            strs2[sizeDp] = str;
            String text2 = "?";
            byte sizeDp3 = 2;
            int index = 0;
            boolean flag = boardCell.getKnownFruit() == null && !INSTANCE.isCellUndug(idx);
            strs[sizeDp3] = flag ? text2 : null;
            strs2 = strs;
            sizeDp = 3;
            Integer nearbyBombCount = boardCell.getNearbyBombCount();
            String text3;
            if (nearbyBombCount != null) {
                index = nearbyBombCount.intValue();
                sizeDp3 = 3;
                String text4 = "mines " + index;
                strs2 = strs;
                sizeDp = sizeDp3;
                text3 = text4;
            } else {
                text3 = null;
            }
            strs2[sizeDp] = text3;
            strs2 = strs;
            sizeDp = 4;
            revealedFruit = boardCell.getHighestNearbyFruit();
            String text5;
            if (revealedFruit != null) {
                CarnivalFruitType carnivalFruitType2 = revealedFruit;
                sizeDp3 = 4;
                String text6 = "<= " + carnivalFruitType2.getLabel();
                strs2 = strs;
                sizeDp = sizeDp3;
                text5 = text6;
            } else {
                text5 = null;
            }
            strs2[sizeDp] = text5;
            strs2 = strs;
            sizeDp = 5;
            revealedFruit = boardCell.getLowestNearbyFruit();
            String text7;
            if (revealedFruit != null) {
                CarnivalFruitType carnivalFruitType3 = revealedFruit;
                sizeDp3 = 5;
                String text8 = ">= " + carnivalFruitType3.getLabel();
                strs2 = strs;
                sizeDp = sizeDp3;
                text7 = text8;
            } else {
                text7 = null;
            }
            strs2[sizeDp] = text7;
            text2 = "no fruit";
            sizeDp3 = 6;
            flag = boardCell.isNoNearbyFruits();
            strs[sizeDp3] = flag ? text2 : null;
            List list2 = CollectionsKt.listOfNotNull(strs);
            String text9 = list2.isEmpty() ? null : INSTANCE.formatCellIndex(idx) + " " + KotlinStringUtils.joinToString(list2, " ");
            if (text9 != null) {
                String text10 = text9;
                list.add(text10);
            }
        }
        return KotlinStringUtils.joinToString((List) list, ", ");
    }

    private boolean isDigFeedbackReady() {
        if (lastDigCompletedAt == null) {
            return true;
        } else {
            long val = KotlinStdlib.timeMarkElapsedNow(lastDigCompletedAt);
            if (lastDugPos != null) {
                BlockPos pos = lastDugPos;
                int idx = 0;
                Integer intVal = INSTANCE.blockPosToCellIndex(pos);
                if (intVal != null) {
                    idx = intVal.intValue();
                    FruitDiggingGame.BoardCell boardCell = boardCells[idx];
                    if (boardCells[idx] != null) {
                        FruitDiggingGame.BoardCell boardCell2 = boardCell;
                        CarnivalFruitType revealedFruit = boardCell2.getRevealedFruit();
                        if (revealedFruit == null || lastClueReceivedAt == null && dowsingEnabled) {
                            if (KotlinStdlib.durationCompare(val, DurationKt.toDuration(400, DurationUnit.MILLISECONDS)) < 0) {
                                return false;
                            }
                            String str = revealedFruit == null ? "the reveal" : "a clue";
                            long val2 = KotlinStdlib.durationInWholeMillis(val);
                            String text = revealedFruit != null ? revealedFruit.getLabel() : null;
                            long val3 = val2;
                            String text2 = str;
                            this.logDebug("Went on without " + text2 + " " + val3 + " ms after the dig (dug " + text + ")");
                            return true;
                        }
                        return true;
                    }
                }
            }
            return true;
        }
    }

    @Override
    public String getGameName() {
        return GAME_NAME;
    }

    public static final BlockPos getActiveDigPos() {
        return activeDigPos;
    }

    public final void tickSolverOnly() {
        solverOnlyMode = true;
        this.updateAndSelectMove(false);
    }

    @Override
    public Vec3 getStartPosition() {
        return NPC_POSITION;
    }

    public static final CharSequence formatCellCoordForLog(int idx) {
        return INSTANCE.formatCellIndex(idx);
    }

    private List getFruitsRevealedOnLastDig() {
        FruitDiggingGame.BoardCell[] boardCells2 = boardCells;
        FruitDiggingGame.BoardCell[] boardCells3 = boardCells2;
        Collection list = new ArrayList();
        int idx = 0;
        for (int i = boardCells2.length; idx < i; idx++) {
            FruitDiggingGame.BoardCell boardCell = boardCells3[idx];
            if (boardCell.getRevealedDigIndex() == digCount && digCount > 0) {
                list.add(boardCell);
            }
        }
        Iterable iterable = (List) list;
        list = new ArrayList();
        for (Object item : iterable) {
            FruitDiggingGame.BoardCell boardCell2 = (FruitDiggingGame.BoardCell) item;
            CarnivalFruitType revealedFruit = boardCell2.getRevealedFruit();
            if (revealedFruit != null) {
                CarnivalFruitType carnivalFruitType = revealedFruit;
                list.add(carnivalFruitType);
            }
        }
        return (List) list;
    }

    private FruitDiggingRecommendation updateAndSelectMove(boolean flag) {
        if (gameStartedAt == null) {
            gameStartedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
            FruitDiggingTileType fruitDiggingTileType = this.readShovelDowsingMode(MinecraftAccessor.getPlayer().getMainHandItem());
            if (fruitDiggingTileType == null) {
                fruitDiggingTileType = FruitDiggingTileType.MINES;
            }
            currentShovelMode = fruitDiggingTileType;
            lastShovelToggleAt = null;
        }
        this.scanRevealedLabels();
        if (digCount >= 15) {
            this.stopDiggingAndRotation();
            return null;
        } else if (flag && MinecraftAccessor.getPlayer().position().distanceToSqr(BOARD_CENTER) > 0.25) {
            if (!walkingToBoard || !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                this.stopDiggingAndRotation();
                walkingToBoard = true;
                PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(BOARD_CENTER), null, new PathfindingEngine.Settings(0.3), null, 10, null);
            }
            return null;
        } else {
            walkingToBoard = false;
            int idx = 0;
            for (int i = boardCells.length; idx < i; idx++) {
                FruitDiggingGame.BoardCell boardCell = boardCells[idx];
                if (boardCell.isTntPending() && KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(boardCell.getTntSpawnedAt()), DurationKt.toDuration(1500, DurationUnit.MILLISECONDS)) >= 0 && this.isSandBlock(this.cellIndexToBlockPos(idx))) {
                    boardCell.setTntPending(false);
                    int index = boardVersion++;
                    this.logDebug(this.formatCellIndex(idx) + " had TNT over it and is still in the ground");
                }
            }
            if (awaitingDigFeedback) {
                if (!this.isDigFeedbackReady()) {
                    return null;
                }
                awaitingDigFeedback = false;
                this.logBombDetonation();
            }
            if (recommendedMove == null) {
                if (solverJob == null) {
                    this.launchSolverAsync();
                }
                return null;
            } else {
                FruitDiggingRecommendation fruitDiggingRecommendation = recommendedMove;
                if (solvedBoardVersion != boardVersion && solverJob == null) {
                    this.launchSolverAsync();
                }
                BlockPos pos = this.gridCoordsToBlockPos(fruitDiggingRecommendation.getRow(), fruitDiggingRecommendation.getCol());
                Block block = MinecraftAccessor.getLevel().getBlockState(pos).getBlock();
                if (Objects.equals(block, Blocks.SAND) && !boardCells[this.blockPosToCellIndex(pos)].isTntPending()) {
                    return fruitDiggingRecommendation;
                } else {
                    this.releaseAttackKey();
                    if (Objects.equals(pos, activeDigPos) && Objects.equals(block, Blocks.SANDSTONE)) {
                        this.onDigBlockCompleted(pos);
                    } else if (!Objects.equals(pos, activeDigPos) || !Objects.equals(block, Blocks.AIR) || KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(digStartedAt), DurationKt.toDuration(3000, DurationUnit.MILLISECONDS)) >= 0) {
                        if (Objects.equals(pos, activeDigPos)) {
                            this.logDebug("No answer to the dig at " + this.formatCellIndex(this.blockPosToCellIndex(pos)) + ", choosing again");
                        }
                        activeDigPos = null;
                        recommendedMove = null;
                    }
                    return null;
                }
            }
        }
    }

    private FruitDiggingTileType readShovelDowsingMode(ItemStack stack) {
        Object obj = null;
        CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
        if (compoundTag != null) {
            Optional text = compoundTag.getString("dowsing_mode");
            if (text != null) {
                String orNull = (String) OptionalsKt.getOrNull(text);
                if (orNull != null) {
                    String str = orNull;
                    Iterable entries = FruitDiggingTileType.getEntries();
                    Iterator it = entries.iterator();
                    obj = null;
                    while (it.hasNext()) {
                            Object item = it.next();
                            FruitDiggingTileType fruitDiggingTileType = (FruitDiggingTileType) item;
                            if (!Objects.equals(fruitDiggingTileType.name(), str)) {
                                continue;
                            }
                            obj = item;
                            break;
                        }
                    return (FruitDiggingTileType) obj;
                }
            }
        }
        return null;
    }

    private boolean isSandBlock(BlockPos pos) {
        return Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos).getBlock(), Blocks.SAND);
    }

    private BlockPos cellIndexToBlockPos(int idx) {
        return this.gridCoordsToBlockPos(idx / 7, idx % 7);
    }

    public static final CharSequence formatNeighborCoord(int idx) {
        return INSTANCE.formatCellIndex(idx);
    }

    @Override
    public String getNpcName() {
        return NPC_NAME;
    }

    private void releaseAttackKey() {
        if (!solverOnlyMode) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        }
    }

    private void recordClueForCell(FruitDiggingGame.BoardCell boardCell, String str) {
        int idx = ArraysKt.indexOf(boardCells, boardCell);
        int[] idxs = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[idx];
        int[] idxs2 = idxs;
        Collection list = new ArrayList();
        int index = 0;
        for (int i = idxs.length; index < i; index++) {
            int index2 = idxs2[index];
            if (INSTANCE.isCellUndug(index2)) {
                list.add(index2);
            }
        }
        boardCell.setClueNeighborIndices(CollectionsKt.toIntArray((List) list));
        boardCell.setClueDigIndex(digCount);
        lastClueReceivedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        int index3 = boardVersion++;
        String text = this.formatCellIndex(idx);
        Long val = lastDigCompletedAt != null ? KotlinStdlib.durationInWholeMillis(KotlinStdlib.timeMarkElapsedNow(lastDigCompletedAt)) : null;
        String text2 = KotlinReflectBridge.ArraysKt_joinToString$default_3(boardCell.getClueNeighborIndices(), " ", null, null, 0, null, ((kotlin.jvm.functions.Function1) number -> FruitDiggingGame.formatCellCoordForLog(KotlinReflectBridge.unboxInt(number))), 30, null);
        Long val2 = val;
        String text3 = text;
        this.logDebug("Clue for " + text3 + " " + val2 + " ms after the dig: " + str + ", about " + text2);
    }

    @Override
    public String getStartChatTrigger() {
        return SHOVEL_ITEM_ID;
    }

    private void stopDiggingAndRotation() {
        if (activeDigPos != null) {
            this.releaseAttackKey();
        }
        activeDigPos = null;
        if (activeRotation != null) {
            activeRotation.processTarget();
        }
        activeRotation = null;
    }

    private void scanRevealedLabels() {
        for (Entity entity : ((Iterable<Entity>)(KotlinResultUtils.iterable(MobHeadTextureUtil.resolveSequenceForBounds(BOARD_BOUNDS))))) {
            if (entity instanceof ArmorStand && !seenLabelEntityIds.contains(((ArmorStand) entity).getId())) {
                BlockPos pos = new BlockPos(((ArmorStand) entity).getBlockX(), 72, ((ArmorStand) entity).getBlockZ());
                Integer intVal = this.blockPosToCellIndex(pos);
                if (intVal != null) {
                    int idx = intVal;
                    FruitDiggingGame.BoardCell boardCell = boardCells[idx];
                    Component customName = ((ArmorStand) entity).getCustomName();
                    if (customName != null) {
                        String text = customName.getString();
                        if (text != null) {
                            String str = NebulaRuntime.parseTextSecondary(text);
                            if (str != null) {
                                String text2 = str;
                                seenLabelEntityIds.add(((ArmorStand) entity).getId());
                                MatchResult match = REVEAL_LABEL_REGEX.matchEntire(text2);
                                if (match != null) {
                                    MatchResult match2 = match;
                                    CarnivalFruitType carnivalFruitType = CarnivalFruitType.Companion.computeCarnivalFruitType((String) match2.getGroupValues().get(1));
                                    if (carnivalFruitType != null) {
                                        CarnivalFruitType carnivalFruitType2 = carnivalFruitType;
                                        boardCell.setRevealedFruit(carnivalFruitType2);
                                        boardCell.setRevealedDigIndex(digCount);
                                        int index = boardVersion++;
                                        intVal = StringsKt.toIntOrNull(((String) match2.getGroupValues().get(2)).replace(",", ""));
                                        index = intVal != null ? intVal : 0;
                                        totalScore += index;
                                        boolean flag = Objects.equals(pos, lastDugPos);
                                        String text3 = this.formatCellIndex(idx);
                                        String text4 = flag ? "" : ", blown up by a Watermelon";
                                        Long val = lastDigCompletedAt != null ? KotlinStdlib.durationInWholeMillis(KotlinStdlib.timeMarkElapsedNow(lastDigCompletedAt)) : null;
                                        int index2 = totalScore;
                                        Long val2 = val;
                                        String text5 = text4;
                                        this.logDebug(text3 + " is " + text2 + text5 + ", " + val2 + " ms after the dig, score " + index2);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onGameStop() {
        if (digCount > 0) {
            this.logDebug("Game over after " + digCount + " digs, " + totalScore + " points counted");
        }
        int idx = 0;
        int length = boardCells.length;
        FruitDiggingGame.BoardCell[] boardCells2;
        for (boardCells2 = new FruitDiggingGame.BoardCell[length]; idx < length; idx++) {
            boardCells2[idx] = new FruitDiggingGame.BoardCell();
        }
        boardCells = boardCells2;
        seenLabelEntityIds.clear();
        lastDugPos = null;
        digCount = 0;
        totalScore = 0;
        recommendedMove = null;
        lastDigCompletedAt = null;
        awaitingDigFeedback = false;
        lastClueReceivedAt = null;
        if (solverJob != null) {
            KotlinStdlib.cancelJob(solverJob, null, 1);
        }
        solverJob = null;
        idx = gameGeneration++;
        boardVersion = 0;
        solvedBoardVersion = -1;
        headEntityToCellIndex.clear();
        lastShovelToggleAt = null;
        gameStartedAt = null;
        this.stopDiggingAndRotation();
        if (walkingToBoard) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        walkingToBoard = false;
    }

    private void onDigBlockCompleted(BlockPos pos) {
        this.releaseAttackKey();
        activeDigPos = null;
        recommendedMove = null;
        int idx = boardVersion;
        boardVersion = idx + 1;
        long val = KotlinStdlib.timeMarkElapsedNow(digStartedAt);
        if (KotlinStdlib.durationCompare(val, DurationKt.toDuration(900, DurationUnit.MILLISECONDS)) < 0) {
            this.logDebug(this.formatCellIndex(this.blockPosToCellIndex(pos)) + " was blown up " + KotlinStdlib.durationInWholeMillis(val) + " ms into its dig");
        } else {
            lastDugPos = pos;
            int index = digCount++;
            lastDigCompletedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
            awaitingDigFeedback = true;
            lastClueReceivedAt = null;
            int index2 = digCount;
            String str = this.formatCellIndex(this.blockPosToCellIndex(pos));
            long val2 = KotlinStdlib.durationInWholeMillis(val);
            String text = str;
            int index3 = index2;
            this.logDebug("Dig " + index3 + " at " + text + " done " + val2 + " ms after it began");
        }
    }

    @Override
    public void onPacketReceive(PacketProcessEvent.Pre pre) {
        Packet packet = pre.getPacket();
        switch ((Object) (packet)) {
           case ClientboundAddEntityPacket _ -> {
      if (((ClientboundAddEntityPacket) packet).getY() < 72.0 || ((ClientboundAddEntityPacket) packet).getY() > 76.0) {
                    return;
                }
      Integer intVal = this.blockPosToCellIndex(BlockPos.containing(((ClientboundAddEntityPacket) packet).getX(), 72.0, ((ClientboundAddEntityPacket) packet).getZ()));
      if (intVal == null) {
                    return;
                }
      int idx = intVal;
      EntityType type = ((ClientboundAddEntityPacket) packet).getType();
      if (Objects.equals(type, EntityTypes.TNT)) {
                    if (coconutShieldActive) {
                        this.logDebug("TNT over " + this.formatCellIndex(idx) + ", held by the Coconut");
                    } else {
                        boardCells[idx].setTntPending(true);
                        boardCells[idx].setTntSpawnedAt(KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
                        int index = boardVersion++;
                        this.logDebug("TNT over " + this.formatCellIndex(idx) + ", " + (lastDigCompletedAt != null ? KotlinStdlib.durationInWholeMillis(KotlinStdlib.timeMarkElapsedNow(lastDigCompletedAt)) : null) + " ms after the dig");
                    }
                } else if (Objects.equals(type, EntityTypes.ITEM) && ((ClientboundAddEntityPacket) packet).getY() > 73.25) {
                    headEntityToCellIndex.put(((ClientboundAddEntityPacket) packet).getId(), idx);
                }
           }
           case ClientboundSetEntityDataPacket _ -> {
      Integer intVal2 = (Integer) headEntityToCellIndex.get(((ClientboundSetEntityDataPacket) packet).id());
      if (intVal2 == null) {
                    return;
                }
      int index2 = intVal2;
      Iterator it = ((ClientboundSetEntityDataPacket) packet).packedItems().iterator();
      while (true) {
                    ItemStack stack;
                    if (it.hasNext()) {
                        DataValue dataValue = (DataValue) it.next();
                        Object obj = dataValue.value();
                        ItemStack stack2 = obj instanceof ItemStack ? (ItemStack) obj : null;
                        if (stack2 == null) {
                            continue;
                        }
                        stack = stack2;
                    } else {
                        stack = null;
                    }
                    if (stack == null) {
                        return;
                    }
                    ItemStack stack3 = stack;
                    headEntityToCellIndex.remove(((ClientboundSetEntityDataPacket) packet).id());
                    ResolvableProfile resolvableProfile = (ResolvableProfile) stack3.get(DataComponents.PROFILE);
                    if (resolvableProfile == null) {
                        return;
                    }
                    GameProfile gameProfile = resolvableProfile.partialProfile();
                    if (gameProfile == null) {
                        return;
                    }
                    java.util.UUID uuid = gameProfile.id();
                    if (uuid == null) {
                        return;
                    }
                    java.util.UUID uuid2 = uuid;
                    CarnivalFruitType carnivalFruitType = CarnivalFruitType.Companion.computeCarnivalFruitTypePrimary(uuid2.toString());
                    if (carnivalFruitType == null) {
                        this.logDebug("Unknown fruit head " + uuid2 + " over " + this.formatCellIndex(index2));
                        return;
                    }
                    if (!this.isCellUndug(index2)) {
                        return;
                    }
                    FruitDiggingGame.BoardCell boardCell = boardCells[index2];
                    if (boardCell.getAnchoredFruit() == null) {
                        boardCell.setAnchoredFruit(carnivalFruitType);
                    }
                    if (lastDugPos == null) {
                        return;
                    }
                    BlockPos pos = lastDugPos;
                    int index3 = 0;
                    intVal2 = INSTANCE.blockPosToCellIndex(pos);
                    if (intVal2 == null) {
                        return;
                    }
                    index3 = intVal2.intValue();
                    FruitDiggingGame.BoardCell boardCell2 = boardCells[index3];
                    if (boardCells[index3] == null) {
                        return;
                    }
                    FruitDiggingGame.BoardCell boardCell3 = boardCell2;
                    if (boardCell3.getLowestNearbyFruit() == null && boardCell3.getClueDigIndex() != digCount) {
                        boardCell3.setLowestNearbyFruit(carnivalFruitType);
                        this.recordClueForCell(boardCell3, "lowest is " + carnivalFruitType.getLabel() + " at " + this.formatCellIndex(index2));
                    }
                    break;
                }
           }
           case null, default -> {}
        }
    }

    public static final void setSolvedBoardVersion(int idx) {
        solvedBoardVersion = idx;
    }

    static {
        int idx = 0;
        FruitDiggingGame.BoardCell[] boardCells2;
        for (boardCells2 = new FruitDiggingGame.BoardCell[49]; idx < 49; idx++) {
            boardCells2[idx] = new FruitDiggingGame.BoardCell();
        }
        boardCells = boardCells2;
        seenLabelEntityIds = new HashSet();
        dowsingEnabled = true;
        solvedBoardVersion = -1;
        headEntityToCellIndex = new HashMap();
        currentShovelMode = FruitDiggingTileType.MINES;
        mainHandChangedAt = KotlinStdlib.monotonicMarkNow();
    }

private void logBombDetonation() {
        if (lastDugPos != null) {
            BlockPos pos = lastDugPos;
            Integer intVal = INSTANCE.blockPosToCellIndex(pos);
            if (intVal != null) {
                int idx = intVal;
                if (boardCells[idx].getRevealedFruit() != CarnivalFruitType.BOMB) {
                    return;
                }
                int[] idxs = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[idx];
                int[] idxs2 = idxs;
                Collection list = new ArrayList();
                int index = 0;
                for (int i = idxs.length; index < i; index++) {
                    int index2 = idxs2[index];
                    if (boardCells[index2].isTntPending()) {
                        list.add(index2);
                    }
                }
                List list2 = (List) list;
                int[] idxs3 = idxs;
                Collection list3 = new ArrayList();
                int index3 = 0;
                for (int j = idxs.length; index3 < j; index3++) {
                    int index4 = idxs3[index3];
                    if (INSTANCE.isCellUndug(index4)) {
                        list3.add(index4);
                    }
                }
                List list4 = (List) list3;
                String str = this.formatCellIndex(idx);
                String text = coconutShieldActive ? " held by a Coconut" : "";
                String formatted = KotlinStringUtils.joinToString(list2, " ", ((kotlin.jvm.functions.Function1) number -> FruitDiggingGame.formatBombCellCoord(KotlinReflectBridge.unboxInt(number))));
                String formatted2 = KotlinStringUtils.joinToString(list4, " ", ((kotlin.jvm.functions.Function1) number -> FruitDiggingGame.formatNeighborCoord(KotlinReflectBridge.unboxInt(number))));
                String text2 = formatted;
                String text3 = text;
                String text4 = str;
                this.logDebug("Bomb at " + text4 + text3 + ": takes out " + text2 + ", leaves " + formatted2);
                return;
            }
        }
    }

    public static final FruitDiggingRecommendation getRecommendedMove() {
        return recommendedMove;
    }

    public static final String formatCellIndexBridge(FruitDiggingGame fruitDiggingGame, int idx) {
        return fruitDiggingGame.formatCellIndex(idx);
    }

    public static final void setSolverJob(Job job) {
        solverJob = job;
    }

    public static final void setDowsingEnabled(boolean flag) {
        dowsingEnabled = flag;
    }

    public static final void setActiveDigPos(BlockPos pos) {
        activeDigPos = pos;
    }

    private int countRevealedBeforeClue(FruitDiggingGame.BoardCell boardCell, CarnivalFruitType carnivalFruitType) {
        FruitDiggingGame.BoardCell[] boardCells2 = boardCells;
        int idx = 0;
        int index = 0;
        for (int i = boardCells2.length; index < i; index++) {
            FruitDiggingGame.BoardCell boardCell2 = boardCells2[index];
            if (boardCell2.getRevealedFruit() == carnivalFruitType && (boardCell2 == boardCell || boardCell2.getRevealedDigIndex() < boardCell.getClueDigIndex())) {
                idx++;
            }
        }
        return idx;
    }

    private String formatCellIndex(int idx) {
        return "r" + idx / 7 + "c" + idx % 7;
    }

    private void logDebug(String str) {
        NebulaChatLogger.logText("Fruit Digging", str);
    }

    private boolean isCellUndug(int idx) {
        return !boardCells[idx].isTntPending() && this.isSandBlock(this.cellIndexToBlockPos(idx));
    }

    private final void launchSolverAsync() {
        FruitDiggingGame.BoardCell[] cellsSnapshot = boardCells;
        ArrayList<FruitDiggingSolver.FruitDiggingCell> observations = new ArrayList<>(cellsSnapshot.length);
        for (int i = 0; i < cellsSnapshot.length; i++) {
            FruitDiggingGame.BoardCell cell = cellsSnapshot[i];
            observations.add(
                new FruitDiggingSolver.FruitDiggingCell(
                    cell.getKnownFruit(),
                    this.isCellUndug(i),
                    cell.getRevealedFruit() != null,
                    cell.getNearbyBombCount(),
                    cell.getHighestNearbyFruit(),
                    cell.getLowestNearbyFruit(),
                    cell.isNoNearbyFruits(),
                    cell.getClueNeighborIndices(),
                    this.countRevealedBeforeClue(cell, CarnivalFruitType.APPLE),
                    this.countRevealedBeforeClue(cell, CarnivalFruitType.CHERRY),
                    cell.isTntPending()
                )
            );
        }
        List lastFruits = this.getFruitsRevealedOnLastDig();
        DoubleRef scoreMultiplier = new DoubleRef();
        scoreMultiplier.element = 1.0;
        for (Object item : lastFruits) {
            CarnivalFruitType fruitType = (CarnivalFruitType) item;
            if (fruitType == CarnivalFruitType.POMEGRANATE) {
                scoreMultiplier.element *= 1.5;
            }
            if (fruitType == CarnivalFruitType.DURIAN) {
                scoreMultiplier.element *= 0.5;
            }
        }
        boolean hasCoconutShield = lastFruits.contains(CarnivalFruitType.COCONUT);
        boolean dowsingActive = !lastFruits.contains(CarnivalFruitType.RUM);
        int completedDigs = digCount;
        int snapshotGeneration = ++gameGeneration;
        int snapshotVersion = boardVersion;
        FruitDiggingRecommendation currentRec = recommendedMove;
        Integer preferredCell = currentRec != null ? Integer.valueOf(currentRec.getRow() * 7 + currentRec.getCol()) : null;
        String summary = this.formatBoardSummary();
        long startedAtMark = KotlinStdlib.monotonicMarkNow();
        solverJob = CoroutineUtils.launch(
            NebulaRuntime.getCLIENT_SCOPE(),
            Dispatchers.getDefault(),
            new FruitDiggingGame.SolverTask(
                startedAtMark,
                observations,
                completedDigs,
                scoreMultiplier,
                hasCoconutShield,
                preferredCell,
                snapshotGeneration,
                snapshotVersion,
                dowsingActive,
                summary,
                null
            )
        );
    }

    private boolean ensureShovelMode(FruitDiggingTileType fruitDiggingTileType) {
        ItemStack mainHandItem = MinecraftAccessor.getPlayer().getMainHandItem();
        if (mainHandItem != lastMainHandStack) {
            lastMainHandStack = mainHandItem;
            mainHandChangedAt = KotlinStdlib.monotonicMarkNow();
        }
        TimeMark timeMark = lastShovelToggleAt;
        FruitDiggingTileType fruitDiggingTileType2 = this.readShovelDowsingMode(mainHandItem);
        boolean flag = timeMark == null || KotlinStdlib.durationCompare(KotlinStdlib.durationMinus(KotlinStdlib.timeMarkElapsedNow(timeMark), KotlinStdlib.valueTimeMarkElapsedNow(mainHandChangedAt)), DurationKt.toDuration(ServerPingTracker.INSTANCE.getDistancePrimary() + (double) 50, DurationUnit.MILLISECONDS)) > 0;
        if (fruitDiggingTileType2 != null && fruitDiggingTileType2 != currentShovelMode && flag) {
            this.logDebug("Shovel shows " + fruitDiggingTileType2 + ", the uses sent made it " + currentShovelMode);
            currentShovelMode = fruitDiggingTileType2;
        }
        if (currentShovelMode == fruitDiggingTileType) {
            return true;
        } else if (KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(gameStartedAt), DurationKt.toDuration(450, DurationUnit.MILLISECONDS)) < 0) {
            return false;
        } else if (timeMark != null && KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), DurationKt.toDuration(150, DurationUnit.MILLISECONDS)) < 0) {
            return false;
        } else {
            InputController.INSTANCE.rightClick();
            return false;
        }
    }

    @Override
    public String getEndChatTrigger() {
        return DIALOGUE_ACCEPT;
    }

    public static final CharSequence formatBombCellCoord(int idx) {
        return INSTANCE.formatCellIndex(idx);
    }

    public static final void setRecommendedMove(FruitDiggingRecommendation fruitDiggingRecommendation) {
        recommendedMove = fruitDiggingRecommendation;
    }

    @Override
    public void onClientTick(PacketEvent.Send send) {
        Object obj = null;
        Packet packet = send.getPacket();
        ServerboundPlayerActionPacket serverboundPlayerActionPacket = packet instanceof ServerboundPlayerActionPacket ? (ServerboundPlayerActionPacket) packet : null;
        if (solverOnlyMode && (serverboundPlayerActionPacket != null ? serverboundPlayerActionPacket.getAction() : null) == Action.START_DESTROY_BLOCK && this.blockPosToCellIndex(serverboundPlayerActionPacket.getPos()) != null) {
            activeDigPos = serverboundPlayerActionPacket.getPos();
            digStartedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        }
        Packet packet2 = send.getPacket();
        if (packet2 instanceof ServerboundUseItemPacket) {
            ServerboundUseItemPacket serverboundUseItemPacket = (packet2 instanceof ServerboundUseItemPacket ? (ServerboundUseItemPacket) packet2 : null);
            if (gameStartedAt != null && serverboundUseItemPacket.getHand() == InteractionHand.MAIN_HAND) {
                label50: {
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    if (player != null) {
                        ItemStack mainHandItem = player.getMainHandItem();
                        if (mainHandItem != null) {
                            obj = SkyBlockItemUtils.resolveText(mainHandItem);
                            break label50;
                        }
                    }
                    obj = null;
                }
                if (Objects.equals(obj, this.getStartChatTrigger())) {
                    currentShovelMode = (FruitDiggingTileType) FruitDiggingTileType.getEntries().get((currentShovelMode.ordinal() + 1) % FruitDiggingTileType.getEntries().size());
                    lastShovelToggleAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
                }
            }
        }
    }

    @Override
    public void onRenderWorld(Render3DEvent render3DEvent) {
        if (recommendedMove != null) {
            FruitDiggingRecommendation fruitDiggingRecommendation = recommendedMove;
            BlockPos pos = INSTANCE.gridCoordsToBlockPos(fruitDiggingRecommendation.getRow(), fruitDiggingRecommendation.getCol());
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), ColorUtil.withAlpha(Color.GREEN, 60), ColorUtil.withAlpha(Color.GREEN, 160), 0.0, false, false, 8, null);
            if (solverOnlyMode && dowsingEnabled) {
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, Vec3.atCenterOf(pos).add(0.0, 1.2, 0.0), Component.literal(fruitDiggingRecommendation.getDowsingMode().getDisplayName()), Color.GREEN, false, 0.4, false, 0.0F, null, 224, null);
            }
        }
        int idx = 0;
        for (int i = boardCells.length; idx < i; idx++) {
            FruitDiggingGame.BoardCell boardCell = boardCells[idx];
            BlockPos pos2 = this.cellIndexToBlockPos(idx);
            List listBuilder = CollectionsKt.createListBuilder();
            int index = 0;
            CarnivalFruitType knownFruit = boardCell.getKnownFruit();
            if (knownFruit != null) {
                CarnivalFruitType carnivalFruitType = knownFruit;
                if (INSTANCE.isSandBlock(pos2) || boardCell.getRevealedFruit() == null) {
                    listBuilder.add(TuplesKt.to(carnivalFruitType.getLabel(), Color.CYAN));
                }
            }
            Integer nearbyBombCount = boardCell.getNearbyBombCount();
            if (nearbyBombCount != null) {
                int index2 = nearbyBombCount.intValue();
                listBuilder.add(TuplesKt.to(String.valueOf(index2), Color.RED));
            }
            knownFruit = boardCell.getHighestNearbyFruit();
            if (knownFruit != null) {
                CarnivalFruitType carnivalFruitType2 = knownFruit;
                listBuilder.add(TuplesKt.to("\u2264 " + carnivalFruitType2.getLabel(), Color.ORANGE));
            }
            knownFruit = boardCell.getLowestNearbyFruit();
            if (knownFruit != null) {
                CarnivalFruitType carnivalFruitType3 = knownFruit;
                listBuilder.add(TuplesKt.to("\u2265 " + carnivalFruitType3.getLabel(), Color.ORANGE));
            }
            List list = CollectionsKt.build(listBuilder);
            Iterable iterable = list;
            index = 0;
            for (Object item : iterable) {
                int index3 = index++;
                if (index3 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                Pair pair = (Pair) item;
                String str = (String) pair.component1();
                Color color = (Color) pair.component2();
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, Vec3.atCenterOf(pos2).add(0.0, 0.7, 0.0), Component.literal(str), color, false, 0.3, false, (float) index3 * 10.0F, null, 160, null);
            }
        }
    }

    public static final void logDebugBridge(FruitDiggingGame fruitDiggingGame, String str) {
        fruitDiggingGame.logDebug(str);
    }

    @Override
    public void onChatMessage(ChatEvent.Receive receive) {
        if (lastDugPos != null) {
            BlockPos pos = lastDugPos;
            int idx = 0;
            Integer intVal = INSTANCE.blockPosToCellIndex(pos);
            if (intVal != null) {
                idx = intVal.intValue();
                FruitDiggingGame.BoardCell boardCell = boardCells[idx];
                if (boardCells[idx] != null) {
                    FruitDiggingGame.BoardCell boardCell2 = boardCell;
                    String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
                    MatchResult match = KotlinStringUtils.regexFind(MINES_CLUE_REGEX, str);
                    if (match != null) {
                        MatchResult match2 = match;
                        boardCell2.setNearbyBombCount(Integer.parseInt((String) match2.getGroupValues().get(1)));
                        INSTANCE.recordClueForCell(boardCell2, boardCell2.getNearbyBombCount() + " bombs");
                    }
                    MatchResult match3 = KotlinStringUtils.regexFind(TREASURE_CLUE_REGEX, str);
                    if (match3 != null) {
                        MatchResult match4 = match3;
                        boardCell2.setHighestNearbyFruit(CarnivalFruitType.Companion.computeCarnivalFruitType((String) match4.getGroupValues().get(1)));
                        INSTANCE.recordClueForCell(boardCell2, "highest is " + match4.getGroupValues().get(1));
                    }
                    if (NO_FRUITS_CLUE_REGEX.matches(str)) {
                        boardCell2.setNoNearbyFruits(true);
                        this.recordClueForCell(boardCell2, "no fruit");
                    }
                    return;
                }
            }
        }
    }

    public static final int getGameGeneration() {
        return gameGeneration;
    }

    public static final class SolverTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public Object receiver;

        public final long startedAtMark;

        public final List cellObservations;

        public final int completedDigs;

        public final DoubleRef scoreMultiplier;

        public final boolean hasCoconutShield;

        public final Integer preferredCell;

        public final int snapshotGeneration;

        public final int snapshotVersion;

        public final boolean dowsingActive;

        public final String boardSummary;

        public SolverTask(long startedAtMark2, List cellObservations2, int completedDigs2, DoubleRef scoreMultiplier2, boolean hasCoconutShield2, Integer preferredCell2, int snapshotGeneration2, int snapshotVersion2, boolean dowsingActive2, String boardSummary2, Continuation continuation) {
            super(2, continuation);
            this.startedAtMark = startedAtMark2;
            this.cellObservations = cellObservations2;
            this.completedDigs = completedDigs2;
            this.scoreMultiplier = scoreMultiplier2;
            this.hasCoconutShield = hasCoconutShield2;
            this.preferredCell = preferredCell2;
            this.snapshotGeneration = snapshotGeneration2;
            this.snapshotVersion = snapshotVersion2;
            this.dowsingActive = dowsingActive2;
            this.boardSummary = boardSummary2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            CoroutineScope receiver2 = (CoroutineScope) this.receiver;
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ArrayList list = new ArrayList();
                    List cellObservations2 = this.cellObservations;
                    int completedDigs2 = this.completedDigs;
                    DoubleRef scoreMultiplier2 = this.scoreMultiplier;
                    boolean hasCoconutShield2 = this.hasCoconutShield;
                    Integer preferredCell2 = this.preferredCell;
                    Object item;
                    try {
                        item = KotlinResultUtils.of(FruitDiggingSolver.INSTANCE.recommendNextDig(cellObservations2, completedDigs2, scoreMultiplier2.element, hasCoconutShield2, preferredCell2, ((kotlin.jvm.functions.Function1) str -> FruitDiggingGame.SolverTask.collectSolverLog(list, (java.lang.String) str))));
                    } catch (Throwable throwable) {
                        item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                    }
                    Throwable ex = KotlinResultUtils.exceptionOrNull(item);
                    if (ex != null) {
                        Throwable ex2 = ex;
                        list.add("The solver failed: " + ex2);
                    }
                    FruitDiggingRecommendation fruitDiggingRecommendation = (FruitDiggingRecommendation) (KotlinResultUtils.isFailure(item) ? null : item);
                    long val = KotlinStdlib.durationInWholeMillis(KotlinStdlib.valueTimeMarkElapsedNow(this.startedAtMark));
                    NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> FruitDiggingGame.SolverTask.applySolverResult(this.snapshotGeneration, list, fruitDiggingRecommendation, this.snapshotVersion, this.hasCoconutShield, this.dowsingActive, this.completedDigs, this.scoreMultiplier, val, this.boardSummary)));
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            FruitDiggingGame.SolverTask solverTask = new FruitDiggingGame.SolverTask(this.startedAtMark, this.cellObservations, this.completedDigs, this.scoreMultiplier, this.hasCoconutShield, this.preferredCell, this.snapshotGeneration, this.snapshotVersion, this.dowsingActive, this.boardSummary, continuation);
            solverTask.receiver = obj;
            return solverTask;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((FruitDiggingGame.SolverTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit collectSolverLog(ArrayList list, String str) {
            list.add(str);
            return Unit.INSTANCE;
        }

        public static final void applySolverResult(int idx, ArrayList list, FruitDiggingRecommendation fruitDiggingRecommendation, int offset, boolean flag, boolean flag2, int step, DoubleRef doubleRef, long longVal, String str) {
            if (idx == FruitDiggingGame.getGameGeneration()) {
                FruitDiggingGame.setSolverJob(null);
                Iterable iterable = list;
                for (Object item : iterable) {
                    String text = (String) item;
                    FruitDiggingGame.logDebugBridge(FruitDiggingGame.INSTANCE, text);
                }
                if (fruitDiggingRecommendation != null) {
                    FruitDiggingGame.setSolvedBoardVersion(offset);
                    FruitDiggingGame.setCoconutShieldActive(flag);
                    FruitDiggingGame.setDowsingEnabled(flag2);
                    FruitDiggingRecommendation recommendedMove2 = FruitDiggingGame.getRecommendedMove();
                    FruitDiggingGame.setRecommendedMove(fruitDiggingRecommendation);
                    if (recommendedMove2 == null || recommendedMove2.getRow() != fruitDiggingRecommendation.getRow() || recommendedMove2.getCol() != fruitDiggingRecommendation.getCol()) {
                        if (recommendedMove2 != null) {
                            if (FruitDiggingGame.getActiveDigPos() != null) {
                                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                            }
                            FruitDiggingGame.setActiveDigPos(null);
                            FruitDiggingGame.logDebugBridge(FruitDiggingGame.INSTANCE, "Left " + FruitDiggingGame.formatCellIndexBridge(FruitDiggingGame.INSTANCE, recommendedMove2.getRow() * 7 + recommendedMove2.getCol()) + " for a better cell");
                        }
                        int index = step + 1;
                        String text2 = FruitDiggingGame.formatCellIndexBridge(FruitDiggingGame.INSTANCE, fruitDiggingRecommendation.getRow() * 7 + fruitDiggingRecommendation.getCol());
                        Object obj = flag2 ? fruitDiggingRecommendation.getDowsingMode() : "no dowsing (Rum)";
                        String text3 = "%.0f";
                        Object[] objs = new Object[] { fruitDiggingRecommendation.getExpectedValue() };
                        String formatted = String.format(text3, objs);
                        String text4 = "%.0f";
                        objs = new Object[] { fruitDiggingRecommendation.getBombProbability() * (double) 100 };
                        String formatted2 = String.format(text4, objs);
                        String text5 = "%.0f";
                        objs = new Object[] { fruitDiggingRecommendation.getRumProbability() * (double) 100 };
                        String formatted3 = String.format(text5, objs);
                        double element = doubleRef.element;
                        String text6 = flag ? ", Coconut" : "";
                        int sampleCount = fruitDiggingRecommendation.getSampleCount();
                        String text7 = text6;
                        double value = element;
                        String text8 = formatted3;
                        String text9 = formatted2;
                        String text10 = formatted;
                        Object item2 = obj;
                        String text11 = text2;
                        int index2 = index;
                        FruitDiggingGame.logDebugBridge(FruitDiggingGame.INSTANCE, "Dig " + index2 + ": " + text11 + " with " + item2 + ", worth " + text10 + ", bomb " + text9 + "%, rum " + text8 + "%, x" + value + text7 + ", " + sampleCount + " samples in " + longVal + " ms, board: " + str);
                    }
                }
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class BoardCell {

        public CarnivalFruitType revealedFruit;

        public CarnivalFruitType anchoredFruit;

        public Integer nearbyBombCount;

        public CarnivalFruitType highestNearbyFruit;

        public CarnivalFruitType lowestNearbyFruit;

        public boolean noNearbyFruits;

        public int[] clueNeighborIndices;

        public int clueDigIndex = -1;

        public boolean tntPending;

        public TimeMark tntSpawnedAt;

        public int revealedDigIndex = -1;

        public final CarnivalFruitType getAnchoredFruit() {
            return this.anchoredFruit;
        }

        public final void setClueNeighborIndices(int[] clueNeighborIndices2) {
            this.clueNeighborIndices = clueNeighborIndices2;
        }

        public final int getRevealedDigIndex() {
            return this.revealedDigIndex;
        }

        public final void setNearbyBombCount(Integer nearbyBombCount2) {
            this.nearbyBombCount = nearbyBombCount2;
        }

        public final int[] getClueNeighborIndices() {
            return this.clueNeighborIndices;
        }

        public final Integer getNearbyBombCount() {
            return this.nearbyBombCount;
        }

        public final CarnivalFruitType getLowestNearbyFruit() {
            return this.lowestNearbyFruit;
        }

        public final void setLowestNearbyFruit(CarnivalFruitType lowestNearbyFruit2) {
            this.lowestNearbyFruit = lowestNearbyFruit2;
        }

        public final void setHighestNearbyFruit(CarnivalFruitType highestNearbyFruit2) {
            this.highestNearbyFruit = highestNearbyFruit2;
        }

        public final void setRevealedFruit(CarnivalFruitType revealedFruit2) {
            this.revealedFruit = revealedFruit2;
        }

        public final void setRevealedDigIndex(int revealedDigIndex2) {
            this.revealedDigIndex = revealedDigIndex2;
        }

        public final void setTntSpawnedAt(TimeMark tntSpawnedAt2) {
            this.tntSpawnedAt = tntSpawnedAt2;
        }

        public final void setNoNearbyFruits(boolean noNearbyFruits2) {
            this.noNearbyFruits = noNearbyFruits2;
        }

        public final TimeMark getTntSpawnedAt() {
            return this.tntSpawnedAt;
        }

        public final CarnivalFruitType getHighestNearbyFruit() {
            return this.highestNearbyFruit;
        }

        public final CarnivalFruitType getRevealedFruit() {
            return this.revealedFruit;
        }

        public final void setClueDigIndex(int clueDigIndex2) {
            this.clueDigIndex = clueDigIndex2;
        }

        public final boolean isTntPending() {
            return this.tntPending;
        }

        public final void setAnchoredFruit(CarnivalFruitType anchoredFruit2) {
            this.anchoredFruit = anchoredFruit2;
        }

        public final int getClueDigIndex() {
            return this.clueDigIndex;
        }

        public final boolean isNoNearbyFruits() {
            return this.noNearbyFruits;
        }

        public final CarnivalFruitType getKnownFruit() {
            CarnivalFruitType revealedFruit2 = this.revealedFruit;
            if (this.revealedFruit == null) {
                revealedFruit2 = this.anchoredFruit;
            }
            return revealedFruit2;
        }

        public final void setTntPending(boolean tntPending2) {
            this.tntPending = tntPending2;
        }
    }
}
