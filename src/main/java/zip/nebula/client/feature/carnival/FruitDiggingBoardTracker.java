package zip.nebula.client.feature.carnival;

import com.mojang.authlib.GameProfile;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class FruitDiggingBoardTracker {
    private FruitDiggingBoardTracker() {
    }

    public static BoardCell[] createEmptyBoard() {
        BoardCell[] cells = new BoardCell[49];
        for (int i = 0; i < 49; i++) {
            cells[i] = new BoardCell();
        }
        return cells;
    }

    public static Integer blockPosToCellIndex(BlockPos pos) {
        int col = pos.getX() - -112;
        int row = pos.getZ() - 19;
        return col >= 0 && col < 7 && row >= 0 && row < 7 ? row * 7 + col : null;
    }

    public static BlockPos gridCoordsToBlockPos(int row, int col) {
        return new BlockPos(-112 + col, 72, 19 + row);
    }

    public static BlockPos cellIndexToBlockPos(int cellIndex) {
        return gridCoordsToBlockPos(cellIndex / 7, cellIndex % 7);
    }

    public static String formatCellIndex(int cellIndex) {
        return "r" + (cellIndex / 7) + "c" + (cellIndex % 7);
    }

    public static boolean isSandBlock(BlockPos pos) {
        return Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos).getBlock(), Blocks.SAND);
    }

    public static boolean isCellUndug(BoardCell[] boardCells, int cellIndex) {
        return !boardCells[cellIndex].isTntPending() && isSandBlock(cellIndexToBlockPos(cellIndex));
    }

    public static void logDebug(String message) {
        NebulaChatLogger.logText("Fruit Digging", message);
    }

    public static FruitDiggingTileType readShovelDowsingMode(ItemStack stack) {
        CompoundTag tag = SkyBlockItemUtils.resolveCompoundTag(stack);
        Optional<String> modeOpt = tag != null ? tag.getString("dowsing_mode") : null;
        String modeName = modeOpt != null ? OptionalsKt.getOrNull(modeOpt) : null;
        if (modeName == null) {
            return null;
        }
        for (Object entry : FruitDiggingTileType.getEntries()) {
            FruitDiggingTileType tileType = (FruitDiggingTileType) entry;
            if (Objects.equals(tileType.name(), modeName)) {
                return tileType;
            }
        }
        return null;
    }

    public static void renderBoardWorld(
        Render3DEvent event,
        BoardCell[] boardCells,
        FruitDiggingRecommendation move,
        boolean solverOnlyMode,
        boolean dowsingEnabled
    ) {
        if (move != null) {
            BlockPos pos = gridCoordsToBlockPos(move.getRow(), move.getCol());
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE, event, new AABB(pos), ColorUtil.withAlpha(Color.GREEN, 60), ColorUtil.withAlpha(Color.GREEN, 160), 0.0, false, false, 8, null
            );
            if (solverOnlyMode && dowsingEnabled) {
                Component modeComp = Component.literal(move.getDowsingMode().getDisplayName());
                WorldRender3D.handleWorldRender(
                    WorldRender3D.INSTANCE, event, Vec3.atCenterOf(pos).add(0.0, 1.2, 0.0), modeComp, Color.GREEN, false, 0.4, false, 0.0F, null, 224, null
                );
            }
        }

        for (int idx = 0; idx < boardCells.length; idx++) {
            BlockPos cellPos = cellIndexToBlockPos(idx);
            List<Pair<String, Color>> labels = buildCellOverlayLabels(boardCells[idx], cellPos);
            for (int lineIdx = 0; lineIdx < labels.size(); lineIdx++) {
                Pair<String, Color> label = labels.get(lineIdx);
                WorldRender3D.handleWorldRender(
                    WorldRender3D.INSTANCE, event, Vec3.atCenterOf(cellPos).add(0.0, 0.7, 0.0),
                    Component.literal(label.component1()), label.component2(), false, 0.3, false, lineIdx * 10.0F, null, 160, null
                );
            }
        }
    }

    public static void logSolverSelection(
        FruitDiggingRecommendation rec,
        boolean dowsingActive,
        boolean shieldActive,
        int completedDigs,
        double multiplier,
        long elapsedMs,
        String summary
    ) {
        String coord = formatCellIndex(rec.getRow() * 7 + rec.getCol());
        Object dowsingText = dowsingActive ? rec.getDowsingMode() : "no dowsing (Rum)";
        String worth = String.format("%.0f", rec.getExpectedValue());
        String bombPct = String.format("%.0f", rec.getBombProbability() * 100.0);
        String rumPct = String.format("%.0f", rec.getRumProbability() * 100.0);
        String shieldSuffix = shieldActive ? ", Coconut" : "";
        logDebug(
            "Dig " + (completedDigs + 1) + ": " + coord + " with " + dowsingText
                + ", worth " + worth + ", bomb " + bombPct + "%, rum " + rumPct + "%, x" + multiplier
                + shieldSuffix + ", " + rec.getSampleCount() + " samples in " + elapsedMs + " ms, board: " + summary
        );
    }

    public static void expirePendingTnt(BoardCell[] boardCells) {
        for (int idx = 0; idx < boardCells.length; idx++) {
            BoardCell cell = boardCells[idx];
            if (cell.isTntPending()
                    && KotlinStdlib.durationCompare(
                        KotlinStdlib.timeMarkElapsedNow(cell.getTntSpawnedAt()),
                        DurationKt.toDuration(1500, DurationUnit.MILLISECONDS)
                    ) >= 0
                    && isSandBlock(cellIndexToBlockPos(idx))) {
                cell.setTntPending(false);
                FruitDiggingGame.boardVersion++;
                logDebug(formatCellIndex(idx) + " had TNT over it and is still in the ground");
            }
        }
    }

    public static void scanRevealedLabels(
        AABB boardBounds, BoardCell[] boardCells, HashSet<Integer> seenLabelEntityIds, Regex revealLabelRegex
    ) {
        Iterable<Entity> entities = KotlinResultUtils.iterable(MobHeadTextureUtil.resolveSequenceForBounds(boardBounds));
        for (Entity entity : entities) {
            if (entity instanceof ArmorStand stand && !seenLabelEntityIds.contains(stand.getId())) {
                processArmorStandLabel(stand, boardCells, seenLabelEntityIds, revealLabelRegex);
            }
        }
    }

    private static void processArmorStandLabel(
        ArmorStand stand, BoardCell[] boardCells, HashSet<Integer> seenLabelEntityIds, Regex revealLabelRegex
    ) {
        BlockPos pos = new BlockPos(stand.getBlockX(), 72, stand.getBlockZ());
        Integer cellIdx = blockPosToCellIndex(pos);
        if (cellIdx == null) {
            return;
        }
        Component customName = stand.getCustomName();
        String rawText = customName != null ? customName.getString() : null;
        String parsed = rawText != null ? NebulaRuntime.parseTextSecondary(rawText) : null;
        if (parsed == null) {
            return;
        }

        seenLabelEntityIds.add(stand.getId());
        MatchResult match = revealLabelRegex.matchEntire(parsed);
        if (match == null) {
            return;
        }
        CarnivalFruitType fruitType = CarnivalFruitType.Companion.computeCarnivalFruitType(match.getGroupValues().get(1));
        if (fruitType == null) {
            return;
        }

        BoardCell cell = boardCells[cellIdx];
        cell.setRevealedFruit(fruitType);
        cell.setRevealedDigIndex(FruitDiggingGame.digCount);
        FruitDiggingGame.boardVersion++;

        Integer points = StringsKt.toIntOrNull(match.getGroupValues().get(2).replace(",", ""));
        FruitDiggingGame.totalScore += points != null ? points : 0;

        String blastSuffix = Objects.equals(pos, FruitDiggingGame.lastDugPos) ? "" : ", blown up by a Watermelon";
        Long elapsedMs = FruitDiggingGame.lastDigCompletedAt != null
            ? KotlinStdlib.durationInWholeMillis(KotlinStdlib.timeMarkElapsedNow(FruitDiggingGame.lastDigCompletedAt))
            : null;
        logDebug(formatCellIndex(cellIdx) + " is " + parsed + blastSuffix + ", " + elapsedMs + " ms after the dig, score " + FruitDiggingGame.totalScore);
    }

    public static void handleAddEntityPacket(
        ClientboundAddEntityPacket packet, BoardCell[] boardCells, HashMap<Integer, Integer> headEntityToCellIndex
    ) {
        if (packet.getY() < 72.0 || packet.getY() > 76.0) {
            return;
        }
        Integer cellIdx = blockPosToCellIndex(BlockPos.containing(packet.getX(), 72.0, packet.getZ()));
        if (cellIdx == null) {
            return;
        }
        EntityType<?> type = packet.getType();
        if (Objects.equals(type, EntityTypes.TNT)) {
            if (FruitDiggingGame.coconutShieldActive) {
                logDebug("TNT over " + formatCellIndex(cellIdx) + ", held by the Coconut");
            } else {
                boardCells[cellIdx].setTntPending(true);
                boardCells[cellIdx].setTntSpawnedAt(KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
                FruitDiggingGame.boardVersion++;
                Long elapsedMs = FruitDiggingGame.lastDigCompletedAt != null
                    ? KotlinStdlib.durationInWholeMillis(KotlinStdlib.timeMarkElapsedNow(FruitDiggingGame.lastDigCompletedAt))
                    : null;
                logDebug("TNT over " + formatCellIndex(cellIdx) + ", " + elapsedMs + " ms after the dig");
            }
        } else if (Objects.equals(type, EntityTypes.ITEM) && packet.getY() > 73.25) {
            headEntityToCellIndex.put(packet.getId(), cellIdx);
        }
    }

    public static void handleEntityDataPacket(
        ClientboundSetEntityDataPacket packet, BoardCell[] boardCells, HashMap<Integer, Integer> headEntityToCellIndex
    ) {
        Integer cellIdx = headEntityToCellIndex.get(packet.id());
        if (cellIdx == null) {
            return;
        }
        ItemStack stack = findFirstItemStack(packet.packedItems());
        if (stack == null) {
            return;
        }
        headEntityToCellIndex.remove(packet.id());

        UUID profileUuid = extractSkullProfileUuid(stack);
        if (profileUuid == null) {
            return;
        }
        CarnivalFruitType fruitType = CarnivalFruitType.Companion.computeCarnivalFruitTypePrimary(profileUuid.toString());
        if (fruitType == null) {
            logDebug("Unknown fruit head " + profileUuid + " over " + formatCellIndex(cellIdx));
            return;
        }
        if (!isCellUndug(boardCells, cellIdx)) {
            return;
        }

        BoardCell targetCell = boardCells[cellIdx];
        if (targetCell.getAnchoredFruit() == null) {
            targetCell.setAnchoredFruit(fruitType);
        }
        if (FruitDiggingGame.lastDugPos == null) {
            return;
        }
        Integer dugIdx = blockPosToCellIndex(FruitDiggingGame.lastDugPos);
        if (dugIdx == null || boardCells[dugIdx] == null) {
            return;
        }
        BoardCell dugCell = boardCells[dugIdx];
        if (dugCell.getLowestNearbyFruit() == null && dugCell.getClueDigIndex() != FruitDiggingGame.digCount) {
            dugCell.setLowestNearbyFruit(fruitType);
            recordClueForCell(boardCells, dugCell, "lowest is " + fruitType.getLabel() + " at " + formatCellIndex(cellIdx));
        }
    }

    private static ItemStack findFirstItemStack(List<DataValue<?>> packedItems) {
        for (DataValue<?> dataValue : packedItems) {
            if (dataValue.value() instanceof ItemStack stack) {
                return stack;
            }
        }
        return null;
    }

    private static UUID extractSkullProfileUuid(ItemStack stack) {
        ResolvableProfile profile = stack.get(DataComponents.PROFILE);
        GameProfile gameProfile = profile != null ? profile.partialProfile() : null;
        return gameProfile != null ? gameProfile.id() : null;
    }

    public static void handleClueChatMessage(
        String message, BoardCell[] boardCells, Regex minesRegex, Regex treasureRegex, Regex noFruitsRegex
    ) {
        if (FruitDiggingGame.lastDugPos == null) {
            return;
        }
        Integer dugIdx = blockPosToCellIndex(FruitDiggingGame.lastDugPos);
        if (dugIdx == null || boardCells[dugIdx] == null) {
            return;
        }
        BoardCell cell = boardCells[dugIdx];

        MatchResult minesMatch = KotlinStringUtils.regexFind(minesRegex, message);
        if (minesMatch != null) {
            cell.setNearbyBombCount(Integer.parseInt(minesMatch.getGroupValues().get(1)));
            recordClueForCell(boardCells, cell, cell.getNearbyBombCount() + " bombs");
        }
        MatchResult treasureMatch = KotlinStringUtils.regexFind(treasureRegex, message);
        if (treasureMatch != null) {
            String fruitName = treasureMatch.getGroupValues().get(1);
            cell.setHighestNearbyFruit(CarnivalFruitType.Companion.computeCarnivalFruitType(fruitName));
            recordClueForCell(boardCells, cell, "highest is " + fruitName);
        }
        if (noFruitsRegex.matches(message)) {
            cell.setNoNearbyFruits(true);
            recordClueForCell(boardCells, cell, "no fruit");
        }
    }

    public static void recordClueForCell(BoardCell[] boardCells, BoardCell cell, String clueText) {
        int cellIdx = ArraysKt.indexOf(boardCells, cell);
        int[] neighbors = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[cellIdx];
        List<Integer> undugNeighbors = new ArrayList<>();
        for (int neighbor : neighbors) {
            if (isCellUndug(boardCells, neighbor)) {
                undugNeighbors.add(neighbor);
            }
        }

        cell.setClueNeighborIndices(CollectionsKt.toIntArray(undugNeighbors));
        cell.setClueDigIndex(FruitDiggingGame.digCount);
        FruitDiggingGame.lastClueReceivedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        FruitDiggingGame.boardVersion++;

        Long elapsedMs = FruitDiggingGame.lastDigCompletedAt != null
            ? KotlinStdlib.durationInWholeMillis(KotlinStdlib.timeMarkElapsedNow(FruitDiggingGame.lastDigCompletedAt))
            : null;
        String neighborStr = KotlinReflectBridge.ArraysKt_joinToString$default_3(
            cell.getClueNeighborIndices(), " ", null, null, 0, null,
            (Function1) number -> FruitDiggingGame.formatCellCoordForLog(KotlinReflectBridge.unboxInt(number)), 30, null
        );
        logDebug("Clue for " + formatCellIndex(cellIdx) + " " + elapsedMs + " ms after the dig: " + clueText + ", about " + neighborStr);
    }

    public static boolean isDigFeedbackReady(BoardCell[] boardCells) {
        if (FruitDiggingGame.lastDigCompletedAt == null || FruitDiggingGame.lastDugPos == null) {
            return true;
        }
        Integer cellIdx = blockPosToCellIndex(FruitDiggingGame.lastDugPos);
        if (cellIdx == null || boardCells[cellIdx] == null) {
            return true;
        }

        BoardCell cell = boardCells[cellIdx];
        CarnivalFruitType revealed = cell.getRevealedFruit();
        boolean missingClue = FruitDiggingGame.lastClueReceivedAt == null && FruitDiggingGame.dowsingEnabled;
        if (revealed != null && !missingClue) {
            return true;
        }

        long elapsed = KotlinStdlib.timeMarkElapsedNow(FruitDiggingGame.lastDigCompletedAt);
        if (KotlinStdlib.durationCompare(elapsed, DurationKt.toDuration(400, DurationUnit.MILLISECONDS)) < 0) {
            return false;
        }

        String missingWhat = revealed == null ? "the reveal" : "a clue";
        String revealedLabel = revealed != null ? revealed.getLabel() : null;
        logDebug("Went on without " + missingWhat + " " + KotlinStdlib.durationInWholeMillis(elapsed) + " ms after the dig (dug " + revealedLabel + ")");
        return true;
    }

    public static void logBombDetonation(BoardCell[] boardCells) {
        if (FruitDiggingGame.lastDugPos == null) {
            return;
        }
        Integer cellIdx = blockPosToCellIndex(FruitDiggingGame.lastDugPos);
        if (cellIdx == null || boardCells[cellIdx].getRevealedFruit() != CarnivalFruitType.BOMB) {
            return;
        }

        int[] neighbors = FruitDiggingSolver.INSTANCE.getNEIGHBORS_7X7()[cellIdx];
        List<Integer> tntTargets = new ArrayList<>();
        List<Integer> undugSurvivors = new ArrayList<>();
        for (int neighbor : neighbors) {
            if (boardCells[neighbor].isTntPending()) {
                tntTargets.add(neighbor);
            }
            if (isCellUndug(boardCells, neighbor)) {
                undugSurvivors.add(neighbor);
            }
        }

        String shieldText = FruitDiggingGame.coconutShieldActive ? " held by a Coconut" : "";
        String destroyedStr = KotlinStringUtils.joinToString(
            tntTargets, " ", (Function1) number -> FruitDiggingGame.formatBombCellCoord(KotlinReflectBridge.unboxInt(number))
        );
        String remainingStr = KotlinStringUtils.joinToString(
            undugSurvivors, " ", (Function1) number -> FruitDiggingGame.formatNeighborCoord(KotlinReflectBridge.unboxInt(number))
        );
        logDebug("Bomb at " + formatCellIndex(cellIdx) + shieldText + ": takes out " + destroyedStr + ", leaves " + remainingStr);
    }

    public static List<CarnivalFruitType> getFruitsRevealedOnLastDig(BoardCell[] boardCells, int digCount) {
        List<CarnivalFruitType> fruits = new ArrayList<>();
        if (digCount <= 0) {
            return fruits;
        }
        for (BoardCell cell : boardCells) {
            if (cell.getRevealedDigIndex() == digCount && cell.getRevealedFruit() != null) {
                fruits.add(cell.getRevealedFruit());
            }
        }
        return fruits;
    }

    public static int countRevealedBeforeClue(BoardCell[] boardCells, BoardCell targetCell, CarnivalFruitType fruitType) {
        int count = 0;
        for (BoardCell cell : boardCells) {
            if (cell.getRevealedFruit() == fruitType
                    && (cell == targetCell || cell.getRevealedDigIndex() < targetCell.getClueDigIndex())) {
                count++;
            }
        }
        return count;
    }

    public static ArrayList<FruitDiggingSolver.FruitDiggingCell> buildSolverObservations(BoardCell[] cellsSnapshot) {
        ArrayList<FruitDiggingSolver.FruitDiggingCell> observations = new ArrayList<>(cellsSnapshot.length);
        for (int i = 0; i < cellsSnapshot.length; i++) {
            BoardCell cell = cellsSnapshot[i];
            observations.add(
                new FruitDiggingSolver.FruitDiggingCell(
                    cell.getKnownFruit(),
                    isCellUndug(cellsSnapshot, i),
                    cell.getRevealedFruit() != null,
                    cell.getNearbyBombCount(),
                    cell.getHighestNearbyFruit(),
                    cell.getLowestNearbyFruit(),
                    cell.isNoNearbyFruits(),
                    cell.getClueNeighborIndices(),
                    countRevealedBeforeClue(cellsSnapshot, cell, CarnivalFruitType.APPLE),
                    countRevealedBeforeClue(cellsSnapshot, cell, CarnivalFruitType.CHERRY),
                    cell.isTntPending()
                )
            );
        }
        return observations;
    }

    public static String formatBoardSummary(BoardCell[] boardCells) {
        List<String> entries = new ArrayList<>();
        for (int idx = 0; idx < boardCells.length; idx++) {
            String cellSummary = formatSingleCellSummary(boardCells, idx);
            if (cellSummary != null) {
                entries.add(cellSummary);
            }
        }
        return KotlinStringUtils.joinToString(entries, ", ");
    }

    private static String formatSingleCellSummary(BoardCell[] boardCells, int idx) {
        BoardCell cell = boardCells[idx];
        List<String> parts = new ArrayList<>(4);
        if (cell.getRevealedFruit() != null) {
            parts.add(cell.getRevealedFruit().getLabel());
        }
        if (cell.getAnchoredFruit() != null) {
            parts.add("anchored " + cell.getAnchoredFruit().getLabel());
        }
        if (cell.getKnownFruit() == null && !isCellUndug(boardCells, idx)) {
            parts.add("?");
        }
        if (cell.getNearbyBombCount() != null) {
            parts.add("mines " + cell.getNearbyBombCount());
        }
        if (cell.getHighestNearbyFruit() != null) {
            parts.add("<= " + cell.getHighestNearbyFruit().getLabel());
        }
        if (cell.getLowestNearbyFruit() != null) {
            parts.add(">= " + cell.getLowestNearbyFruit().getLabel());
        }
        if (cell.isNoNearbyFruits()) {
            parts.add("no fruit");
        }
        return parts.isEmpty() ? null : formatCellIndex(idx) + " " + KotlinStringUtils.joinToString(parts, " ");
    }

    public static List<Pair<String, Color>> buildCellOverlayLabels(BoardCell cell, BlockPos pos) {
        List<Pair<String, Color>> labels = new ArrayList<>(4);
        CarnivalFruitType known = cell.getKnownFruit();
        if (known != null && (isSandBlock(pos) || cell.getRevealedFruit() == null)) {
            labels.add(TuplesKt.to(known.getLabel(), Color.CYAN));
        }
        if (cell.getNearbyBombCount() != null) {
            labels.add(TuplesKt.to(String.valueOf(cell.getNearbyBombCount()), Color.RED));
        }
        if (cell.getHighestNearbyFruit() != null) {
            labels.add(TuplesKt.to("\u2264 " + cell.getHighestNearbyFruit().getLabel(), Color.ORANGE));
        }
        if (cell.getLowestNearbyFruit() != null) {
            labels.add(TuplesKt.to("\u2265 " + cell.getLowestNearbyFruit().getLabel(), Color.ORANGE));
        }
        return labels;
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

        public final void setAnchoredFruit(CarnivalFruitType anchoredFruit) {
            this.anchoredFruit = anchoredFruit;
        }

        public final void setClueNeighborIndices(int[] clueNeighborIndices) {
            this.clueNeighborIndices = clueNeighborIndices;
        }

        public final int[] getClueNeighborIndices() {
            return this.clueNeighborIndices;
        }

        public final int getRevealedDigIndex() {
            return this.revealedDigIndex;
        }

        public final void setRevealedDigIndex(int revealedDigIndex) {
            this.revealedDigIndex = revealedDigIndex;
        }

        public final void setNearbyBombCount(Integer nearbyBombCount) {
            this.nearbyBombCount = nearbyBombCount;
        }

        public final Integer getNearbyBombCount() {
            return this.nearbyBombCount;
        }

        public final CarnivalFruitType getLowestNearbyFruit() {
            return this.lowestNearbyFruit;
        }

        public final void setLowestNearbyFruit(CarnivalFruitType lowestNearbyFruit) {
            this.lowestNearbyFruit = lowestNearbyFruit;
        }

        public final CarnivalFruitType getHighestNearbyFruit() {
            return this.highestNearbyFruit;
        }

        public final void setHighestNearbyFruit(CarnivalFruitType highestNearbyFruit) {
            this.highestNearbyFruit = highestNearbyFruit;
        }

        public final CarnivalFruitType getRevealedFruit() {
            return this.revealedFruit;
        }

        public final void setRevealedFruit(CarnivalFruitType revealedFruit) {
            this.revealedFruit = revealedFruit;
        }

        public final TimeMark getTntSpawnedAt() {
            return this.tntSpawnedAt;
        }

        public final void setTntSpawnedAt(TimeMark tntSpawnedAt) {
            this.tntSpawnedAt = tntSpawnedAt;
        }

        public final boolean isNoNearbyFruits() {
            return this.noNearbyFruits;
        }

        public final void setNoNearbyFruits(boolean noNearbyFruits) {
            this.noNearbyFruits = noNearbyFruits;
        }

        public final int getClueDigIndex() {
            return this.clueDigIndex;
        }

        public final void setClueDigIndex(int clueDigIndex) {
            this.clueDigIndex = clueDigIndex;
        }

        public final boolean isTntPending() {
            return this.tntPending;
        }

        public final void setTntPending(boolean tntPending) {
            this.tntPending = tntPending;
        }

        public final CarnivalFruitType getKnownFruit() {
            return this.revealedFruit != null ? this.revealedFruit : this.anchoredFruit;
        }
    }
}
