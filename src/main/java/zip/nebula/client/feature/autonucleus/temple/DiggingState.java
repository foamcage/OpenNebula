package zip.nebula.client.feature.autonucleus.temple;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusTravelFallback;
import zip.nebula.client.feature.failsafes.reaction.BlocksNotBreakingFailsafeFeature;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.feature.routes.engine.ObstacleRenderingFeature;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class DiggingState extends NucleusTaskStep {
    public static final DiggingState.Companion COMPANION = new DiggingState.Companion(null);
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(4, DurationUnit.SECONDS);
    public static final List secondaryItems;
    public static final long timestamp;
    public static final long secondaryTimestamp;
    public static final long altTimestamp;
    public static final long fallbackTimestamp;
    public static final long extraTimestamp;
    public static final long auxTimestamp;
    public static final List altItems;
    public static final List fallbackItems;
    public static final List extraItems;

    public final String text;
    public final Function0 callback;
    public final MacroTravelSettings travelMode;
    public final Function0 secondaryCallback;
    public final boolean enabled;
    public final Function0 altCallback;
    public final boolean secondaryEnabled;
    public final Function0 fallbackCallback;
    public final Function0 extraCallback;
    public List items;
    public int count;
    public Set entries;
    public Vec3 position;
    public BlockPos blockPos;
    public Vec3 secondaryPosition;
    public int secondaryCount;
    public Set secondaryEntries;
    public boolean altEnabled;
    public int altCount;
    public int fallbackCount;
    public int extraCount;
    public final HashMap lookupMap;
    public final HashSet trackedSet;
    public BlockPos secondaryBlockPos;
    public BlockPos altBlockPos;
    public final HashMap secondaryLookupMap;
    public final NucleusTravelFallback nucleusTravelFallback;
    public boolean fallbackEnabled;
    public final HashSet secondaryTrackedSet;
    public Vec3 altPosition;
    public final CooldownTimer cooldownTimer;
    public int auxCount;
    public boolean extraEnabled;
    public BlockPos fallbackBlockPos;
    public final CooldownTimer secondaryCooldownTimer;
    public final CooldownTimer altCooldownTimer;
    public boolean auxEnabled;
    public BlockPos extraBlockPos;
    public final CooldownTimer fallbackCooldownTimer;
    public final HashMap altLookupMap;
    public final CooldownTimer extraCooldownTimer;
    public RotationHandle entry;
    public boolean extendedEnabled;
    public String secondaryText;
    public final CooldownTimer auxCooldownTimer;
    public int extendedCount;

    public DiggingState(
            String text,
            Function0 callback,
            MacroTravelSettings travelMode,
            Function0 secondaryCallback,
            boolean enabled,
            Function0 altCallback,
            boolean secondaryEnabled,
            Function0 fallbackCallback,
            Function0 extraCallback
    ) {
        super("Digging to " + text);
        this.text = text;
        this.callback = callback;
        this.travelMode = travelMode;
        this.secondaryCallback = secondaryCallback;
        this.enabled = enabled;
        this.altCallback = altCallback;
        this.secondaryEnabled = secondaryEnabled;
        this.fallbackCallback = fallbackCallback;
        this.extraCallback = extraCallback;
        this.items = CollectionsKt.emptyList();
        this.entries = SetsKt.emptySet();
        this.secondaryEntries = SetsKt.emptySet();
        this.lookupMap = new HashMap();
        this.trackedSet = new HashSet();
        this.secondaryLookupMap = new HashMap();
        this.nucleusTravelFallback = new NucleusTravelFallback(reason -> DiggingState.resolveWalk(this, (String) reason));
        this.secondaryTrackedSet = new HashSet();
        this.cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
        this.secondaryCooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
        this.altCooldownTimer = new CooldownTimer(timestamp);
        this.fallbackCooldownTimer = new CooldownTimer(secondaryTimestamp);
        this.altLookupMap = new HashMap();
        this.extraCooldownTimer = new CooldownTimer(altTimestamp);
        this.auxCooldownTimer = new CooldownTimer(fallbackTimestamp);
    }

    public DiggingState(
            String str,
            Function0 action,
            MacroTravelSettings macroTravelSettings,
            Function0 action2,
            boolean flag,
            Function0 action3,
            boolean flag2,
            Function0 action4,
            Function0 action5,
            int idx,
            DefaultConstructorMarker defaultMarker
    ) {
        this(
                str,
                action,
                macroTravelSettings,
                action2,
                (idx & 16) == 0 && flag,
                maskDefaultAction(action3, idx, 32),
                (idx & 64) == 0 && flag2,
                maskDefaultAction(action4, idx, 128),
                maskDefaultAction(action5, idx, 256)
        );
    }

    public DiggingState(
            String str,
            Function0 action,
            MacroTravelSettings macroTravelSettings,
            Function0 action2,
            boolean flag,
            Function0 action3
    ) {
        this(str, action, macroTravelSettings, action2, flag, action3, false, null, null, 448, null);
    }

    public DiggingState(
            String str,
            Function0 action,
            MacroTravelSettings macroTravelSettings,
            Function0 action2,
            boolean flag,
            Function0 action3,
            Function0 action4
    ) {
        this(str, action, macroTravelSettings, action2, false, null, flag, action3, action4, 48, null);
    }

    private static Function0 maskDefaultAction(Function0 action, int mask, int bit) {
        return (mask & bit) != 0 ? null : action;
    }

    @Override
    public void onStepStart() {
        TempleSkipController.updateTempleSkip(TempleSkipController.INSTANCE, (BlockPos) this.secondaryCallback.invoke());
        DiggingEtherwarpScanner.initializeEtherwarpView(this);
        if (this.secondaryPosition == null) {
            this.shouldStateReady();
        }
    }

    boolean shouldStateReady() {
        return DiggingStateTasks.shouldStateReady(this);
    }

    List resolveCount() {
        return DiggingEtherwarpScanner.collectPendingActions(this);
    }

    @Override
    public void onChatMessage(String str) {
        if (str.startsWith("A magical force surrounding this area prevents you from breaking blocks!")
                && this.extraBlockPos != null) {
            this.extendedEnabled = true;
        }
    }

    @SuppressWarnings("unchecked")
    void recordSecondaryText(BlockPos pos, String str, boolean flag) {
        TempleSkipController.getTrackedSet().add(pos);
        this.secondaryText = str + " " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
        if (!flag) {
            return;
        }
        TempleSkipController.getEntriesMap().merge(
                BlockPos.asLong(pos.getX(), 0, pos.getZ()),
                pos.getY(),
                (arg, obj) -> DiggingState.resolveCount(
                        (first, second) -> Math.max(KotlinReflectBridge.unboxInt(first), KotlinReflectBridge.unboxInt(second)),
                        arg,
                        obj
                )
        );
        BlocksNotBreakingFailsafeFeature.INSTANCE.resetDetector();
        if (!this.altEnabled || !this.secondaryEntries.contains(pos)) {
            return;
        }
        this.fallbackCount++;
        if (this.fallbackCount >= 3) {
            NebulaChatLogger.logText(
                    this.getStepName(),
                    "Hypixel refused " + this.fallbackCount + " blocks in the etherwarp's view, on to " + this.text + " without it"
            );
            this.altEnabled = false;
        }
    }

    public static void invokeWithDefaults(DiggingState diggingState, BlockPos pos, String str, boolean flag, int idx, Object obj) {
        diggingState.recordSecondaryText(pos, str, (idx & 4) == 0 && flag);
    }

    @Override
    public void tickStep() {
        DiggingStateTasks.tickStep(this);
    }

    void updateNucleusTravel(DiggingState.SecondaryPositionState secondaryPositionState, int idx) {
        DiggingBlockInteractor.mineTargetBlock(this, secondaryPositionState, idx);
    }

    void updateNucleusTravelAlt(DiggingState.SecondaryPositionState secondaryPositionState, DiggingState.PositionState positionState) {
        DiggingBlockInteractor.placeTargetBlock(this, secondaryPositionState, positionState);
    }

    void updateText(String str, Function1 callback2) {
        DiggingBlockInteractor.moveItemToHotbar(this, str, callback2);
    }

    DiggingState.PositionState resolveEntry(BlockPos pos) {
        return DiggingBlockInteractor.findPlacementFace(pos);
    }

    List resolveItems(BlockPos pos2, BlockPos pos3, boolean flag) {
        return DiggingStateTasks.resolveItems(this, pos2, pos3, flag);
    }

    void updateExtraBlock() {
        if (this.extraBlockPos != null) {
            this.extraBlockPos = null;
            BlockMiningController.INSTANCE.updateState();
            BlockMiningController.INSTANCE.stopIfRunning();
        }
    }

    void updateEntry() {
        if (this.entry != null) {
            this.entry.processTarget();
        }
        this.entry = null;
        if (this.secondaryBlockPos != null || this.altBlockPos != null) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        }
        this.secondaryBlockPos = null;
        this.altBlockPos = null;
    }

    void updateDiggingState() {
        this.updateExtraBlock();
        this.updateEntry();
    }

    @Override
    public String describeProgress() {
        List pendingActions = this.items.isEmpty() ? CollectionsKt.emptyList() : this.resolveCount();
        String viewPrefix = this.altEnabled ? " opening the etherwarp's view" : "";
        BlockPos goalPos = (BlockPos) CollectionsKt.lastOrNull(this.items);
        String goalText = formatBlockPosOrNull(goalPos);
        int mineCount = countActionsByPlacementFlag(pendingActions, false);
        int placeCount = countActionsByPlacementFlag(pendingActions, true);
        String miningText = formatBlockPosOrNull(this.extraBlockPos);
        String walkText = formatBlockPosOrNull(this.nucleusTravelFallback.getBlockPos());
        String etherwarpText = this.secondaryPosition != null
                ? PowderMacroLogger.INSTANCE.resolveText(this.secondaryPosition)
                : null;
        return "plan " + this.extendedCount + viewPrefix
                + ", step " + this.count + " of " + this.items.size() + " to " + goalText
                + ", " + mineCount + " to mine and " + placeCount + " to place"
                + ", mining " + miningText
                + ", walking to " + walkText
                + ", etherwarp from " + etherwarpText
                + ", planning again: " + this.secondaryText;
    }

    private static String formatBlockPosOrNull(BlockPos pos) {
        return pos != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(pos) : null;
    }

    private static int countActionsByPlacementFlag(List actions, boolean placement) {
        int count = 0;
        for (Object item : actions) {
            DiggingState.SecondaryPositionState action = (DiggingState.SecondaryPositionState) item;
            if (action.isEnabled() == placement) {
                count++;
            }
        }
        return count;
    }

    @Override
    public void onStepStop() {
        this.updateDiggingState();
        this.nucleusTravelFallback.updateBlockPos();
        if (this.extraEnabled) {
            EtherwarpExecutorTask.INSTANCE.stopIfRunning();
        }
        if (this.auxEnabled) {
            this.auxEnabled = false;
            InventoryTaskManager.INSTANCE.stopIfRunning();
        }
        HotbarSlotStack.INSTANCE.applyText("Auto Nucleus Dig");
    }

    public static final Unit resolveWalk(DiggingState diggingState, String str) {
        if (diggingState.secondaryPosition != null) {
            String originText = PowderMacroLogger.INSTANCE.resolveText(diggingState.secondaryPosition);
            NebulaChatLogger.logText(
                    diggingState.getStepName(),
                    "No walk to " + originText + " for the etherwarp (" + str + "), taking the way"
            );
            diggingState.secondaryPosition = null;
            return Unit.INSTANCE;
        }
        diggingState.fallbackEnabled = true;
        diggingState.secondaryText = "the walk failed (" + str + ")";
        return Unit.INSTANCE;
    }

    public static final boolean matchesBlockPos(BlockPos pos, LocalPlayer player, BlockPos pos2) {
        return Objects.equals(pos2, pos)
                || PathfindingEngine.canPathfindingEngine(
                        PathfindingEngine.INSTANCE, player.position(), Vec3.atBottomCenterOf(pos2), 0, 0.0F, false, 28, null
                );
    }

    public static final CharSequence resolveText(BlockPos pos) {
        return COMPANION.resolveBlockState(pos).getBlock().getName().getString();
    }

    public static final Integer resolveCount(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final void updateExtraEnabled(DiggingState diggingState) {
        diggingState.extraEnabled = false;
        diggingState.secondaryPosition = null;
    }

    public static final void updateEtherwarpOnto(DiggingState diggingState, BlockPos pos) {
        NebulaChatLogger.logText(
                diggingState.getStepName(),
                "The etherwarp onto " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " didn't land, taking the way"
        );
        diggingState.extraEnabled = false;
        diggingState.secondaryPosition = null;
    }

    public static final CharSequence resolveTextSecondary(BlockPos pos) {
        return COMPANION.resolveBlockState(pos).getBlock().getName().getString();
    }

    public static final Integer resolveCountSecondary(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final Integer resolveCountAlt(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final Integer resolveCountFallback(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final Unit resolveAuxEnabled(DiggingState diggingState, String str, boolean flag) {
        if (!diggingState.auxEnabled) {
            return Unit.INSTANCE;
        }
        diggingState.auxEnabled = false;
        if (!flag) {
            diggingState.failStep("Couldn't move the " + str + " to the hotbar.");
        }
        return Unit.INSTANCE;
    }

    public static final int resolveCount(List list, BlockPos pos) {
        Iterator it = list.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        int minDistance = ((BlockPos) it.next()).distManhattan(pos);
        while (it.hasNext()) {
            int distance = ((BlockPos) it.next()).distManhattan(pos);
            if (distance < minDistance) {
                minDistance = distance;
            }
        }
        return minDistance;
    }

    public static final double resolveAmount(Function1 callback2, BlockPos pos, BlockPos pos2) {
        int rawDistance = ((Number) callback2.invoke(pos2)).intValue();
        int slack = pos == null ? 2 : 0;
        return (double) RangesKt.coerceAtLeast(rawDistance - slack, 0) * 1.5;
    }

    public static final Long resolveTimestamp(HashMap map, long longVal) {
        return (Long) map.get(longVal);
    }

    public static final List getAltItems() {
        return altItems;
    }

    public static final DiggingState.Companion getCOMPANION() {
        return COMPANION;
    }

    static {
        secondaryItems = DiggingEtherwarpScanner.buildDirectionalRayOffsets();
        timestamp = DurationKt.toDuration(4, DurationUnit.SECONDS);
        secondaryTimestamp = DurationKt.toDuration(8, DurationUnit.SECONDS);
        altTimestamp = DurationKt.toDuration(300, DurationUnit.MILLISECONDS);
        fallbackTimestamp = DurationKt.toDuration(300, DurationUnit.MILLISECONDS);
        extraTimestamp = DurationKt.toDuration(3, DurationUnit.SECONDS);
        auxTimestamp = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);

        Vec3i[] cardinals = new Vec3i[]{new Vec3i(1, 0, 0), new Vec3i(-1, 0, 0), new Vec3i(0, 0, 1), new Vec3i(0, 0, -1)};
        altItems = CollectionsKt.listOf(cardinals);
        fallbackItems = DiggingEtherwarpScanner.buildHorizontalStandingOffsets(altItems);

        Pair[] faceOffsets = new Pair[]{
                TuplesKt.to(0.0, 0.0),
                TuplesKt.to(0.25, 0.25),
                TuplesKt.to(-0.25, 0.25),
                TuplesKt.to(0.25, -0.25),
                TuplesKt.to(-0.25, -0.25)
        };
        extraItems = CollectionsKt.listOf(faceOffsets);
    }

    public record PositionState(BlockPos blockPos, Direction direction, Vec3 position) {
        public BlockPos getBlockPos() {
            return this.blockPos;
        }

        public Direction getDirection() {
            return this.direction;
        }

        public Vec3 getPosition() {
            return this.position;
        }
    }

    public record SecondaryPositionState(
            BlockPos blockPos,
            BlockPos secondaryBlockPos,
            boolean enabled,
            boolean secondaryEnabled,
            boolean altEnabled
    ) {
        public SecondaryPositionState(
                BlockPos pos,
                BlockPos pos2,
                boolean flag,
                boolean flag2,
                boolean flag3,
                int idx,
                DefaultConstructorMarker defaultMarker
        ) {
            this(pos, pos2, flag, (idx & 8) != 0 || flag2, (idx & 16) == 0 && flag3);
        }

        public SecondaryPositionState(BlockPos pos, BlockPos pos2, boolean flag) {
            this(pos, pos2, flag, true, false);
        }

        public SecondaryPositionState(BlockPos pos, BlockPos pos2, boolean flag, boolean flag2) {
            this(pos, pos2, flag, true, flag2);
        }

        public BlockPos getBlockPos() {
            return this.blockPos;
        }

        public BlockPos getSecondaryBlockPos() {
            return this.secondaryBlockPos;
        }

        public boolean isEnabled() {
            return this.enabled;
        }

        public boolean isSecondaryEnabled() {
            return this.secondaryEnabled;
        }

        public boolean isAltEnabled() {
            return this.altEnabled;
        }
    }

    public static final class OfRef extends FunctionReferenceImpl implements Function1 {
        public static final DiggingState.OfRef INSTANCE = new DiggingState.OfRef();

        public OfRef() {
            super(1, BlockPos.class, "of", "of(J)Lnet/minecraft/core/BlockPos;", 0);
        }

        public final BlockPos resolveBlockPos(long longVal) {
            return BlockPos.of(longVal);
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveBlockPos(((Number) obj).longValue());
        }
    }

    public static final class Companion {
        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final List getItems() {
            return DiggingState.getAltItems();
        }

        public final BlockState resolveBlockState(BlockPos pos) {
            return MinecraftAccessor.getLevel().getBlockState(pos);
        }

        public final boolean matchesBlockPos(BlockPos pos) {
            BlockState blockState = this.resolveBlockState(pos);
            return blockState.getCollisionShape(MinecraftAccessor.getLevel(), pos).isEmpty()
                    && blockState.getFluidState().isEmpty();
        }

        public final boolean matchesBlockPosSecondary(BlockPos pos) {
            return this.resolveBlockState(pos).isCollisionShapeFullBlock(MinecraftAccessor.getLevel(), pos);
        }

        public final boolean matchesBlockPosAlt(BlockPos pos) {
            return this.matchesBlock(this.resolveBlockState(pos).getBlock())
                    && !TempleSkipController.getTrackedSet().contains(pos)
                    && !TempleSkipController.getSecondaryEntries().contains(pos)
                    && !TempleSkipController.canHandleTempleSkip(TempleSkipController.INSTANCE, pos);
        }

        public final boolean matchesBlock(Block block) {
            boolean skipAllowedBlock = TempleSkipController.getEntries().contains(block)
                    && !TempleSkipController.getSecondaryTrackedSet().contains(block);
            return ObstacleRenderingFeature.INSTANCE.getItemSet().contains(block)
                    || skipAllowedBlock
                    || block instanceof StainedGlassBlock
                    || block instanceof StainedGlassPaneBlock;
        }

        public final List resolveItems(BlockPos pos) {
            return DiggingEtherwarpScanner.collectSurroundingVolume(pos, this.getItems());
        }

        public final boolean matchesBlockPosFallback(BlockPos pos) {
            return this.matchesBlockPos(pos)
                    && !TempleSkipController.getTrackedSet().contains(pos)
                    && !TempleSkipController.canHandleTempleSkip(TempleSkipController.INSTANCE, pos);
        }

        public final boolean matchesBlockPosExtra(BlockPos pos) {
            return DiggingEtherwarpScanner.hasNoSolidSideOrBottomSupport(pos);
        }

        public final List resolveItems(BlockPos pos, BlockPos pos2) {
            return DiggingEtherwarpScanner.collectStepClearanceVolume(pos, pos2);
        }

        public static final class Entry {
            public static final EnumEntries enumEntries = EnumEntriesKt.enumEntries(Direction.values());
        }
    }

    public static final class PlusRef3 extends FunctionReferenceImpl implements Function2 {
        public static final DiggingState.PlusRef3 INSTANCE = new DiggingState.PlusRef3();

        public PlusRef3() {
            super(2, int.class, "plus", "plus(I)I", 0);
        }

        public final Integer resolveCount(int idx, int index) {
            return idx + index;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCount(((Number) obj).intValue(), ((Number) obj2).intValue());
        }
    }

    public static final class Entry {
        public static final EnumEntries enumEntries = EnumEntriesKt.enumEntries(Direction.values());
    }
}
