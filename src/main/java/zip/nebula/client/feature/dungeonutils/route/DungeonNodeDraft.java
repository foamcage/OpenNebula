package zip.nebula.client.feature.dungeonutils.route;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.core.BlockPos;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.feature.dungeonutils.qol.DungeonTunnelValidator;
import zip.nebula.client.feature.dungeonutils.qol.WalkDirection;
import zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerDungeonNode;
import zip.nebula.client.feature.dungeonutils.secret.EtherwarpDungeonNode;
import zip.nebula.client.feature.routes.engine.MovementRecordingCodec;
import zip.nebula.client.util.rotation.core.Rotation;

public final class DungeonNodeDraft {
    public static final Companion COMPANION = new Companion(null);
    @JvmField
    public static final int COMPOSE_STABILITY = 8;

    private static final String ITEM_NAME_HINT =
        "Match part of a hotbar item's name. Wither Blade or any blade's name matches all wither blades";
    private static final Regex WHITESPACE_OR_COMMA_REGEX = new Regex("[\\s,]+");

    public final ConfigManager client;
    public final SettingCategory settingGroup;
    public final TextSetting textSetting;
    public final SliderSetting numberSetting;
    public final ToggleSetting toggleSetting;
    public final SliderSetting secondaryNumberSetting;
    public final ToggleSetting secondaryToggleSetting;
    public final ToggleSetting altToggleSetting;
    public final ToggleSetting fallbackToggleSetting;
    public final ToggleSetting extraToggleSetting;
    public final Map entries;
    public final SettingCategory secondarySettingGroup;
    public TextSetting secondaryTextSetting;
    public final ToggleSetting auxToggleSetting;
    public final ToggleSetting extendedToggleSetting;
    public final SliderSetting altNumberSetting;
    public final SliderSetting fallbackNumberSetting;
    public final SettingCategory altSettingGroup;
    public final DropdownSetting selectSetting;
    public final SliderSetting extraNumberSetting;
    public final SliderSetting auxNumberSetting;
    public TextSetting altTextSetting;
    public final TextSetting fallbackTextSetting;
    public final TextSetting extraTextSetting;
    public final ToggleSetting deferredToggleSetting;
    public final TextSetting auxTextSetting;
    public final ToggleSetting pendingToggleSetting;
    public String text;
    public Rotation rotation;
    public final DropdownSetting secondarySelectSetting;
    public final SliderSetting extendedNumberSetting;
    public StringListSetting entry;
    public final ToggleSetting cachedToggleSetting;
    public final TextSetting extendedTextSetting;

    public DungeonNodeDraft(BlockPos fallbackPos, Rotation defaultRotation, DungeonNode existingNode) {
        this.client = new ConfigManager("Dungeon Node Draft");
        this.settingGroup = new SettingCategory(this.client, "Behavior");

        BlockPos initialPos = (existingNode != null && existingNode.getPos() != null) ? existingNode.getPos() : fallbackPos;
        int initialSecrets = existingNode != null ? existingNode.getSecretCounter() : 0;
        int initialDelay = existingNode != null ? existingNode.getNextDelay() : 0;

        this.textSetting = SettingCategory.invokeWithDefaults(
            this.settingGroup, COMPANION.resolveVarGet(initialPos), "Position", "World coordinates: x y z", 0, null, null, 56, null
        );
        this.numberSetting = SettingCategory.invokeWithDefaults(
            this.settingGroup, initialSecrets, "Secret Counter", null, 0, Math.max(100, initialSecrets), 0, null, null, null, 484, null
        );
        this.toggleSetting = SettingCategory.invokeWithDefaults(
            this.settingGroup, existingNode != null && existingNode.isAwaitBat(), "Await Bat", null, null, null, 28, null
        );
        this.secondaryNumberSetting = SettingCategory.invokeWithDefaults(
            this.settingGroup, initialDelay, "Next Delay", "Additional delay in ticks", 0, Math.max(1200, initialDelay), 0, null, null, null, 480, null
        );
        this.secondaryToggleSetting = SettingCategory.invokeWithDefaults(
            this.settingGroup, existingNode != null && existingNode.isManual(), "Manual", null, null, null, 28, null
        );
        this.altToggleSetting = SettingCategory.invokeWithDefaults(
            this.settingGroup, existingNode != null && existingNode.isChain(), "Chain", null, null, null, 28, null
        );
        this.fallbackToggleSetting = SettingCategory.invokeWithDefaults(
            this.settingGroup, existingNode != null && existingNode.isStart(), "Start", "Allow starting the route at this node", null, null, 24, null
        );
        this.extraToggleSetting = SettingCategory.invokeWithDefaults(
            this.settingGroup,
            existingNode != null && existingNode.isEnd(),
            "End",
            "Mark the room as done after this node runs, then move on to the next queued room",
            null,
            null,
            24,
            null
        );

        this.entries = buildNodeTypeCategories(this.client);
        EtherwarpDungeonNode etherNode = existingNode instanceof EtherwarpDungeonNode e ? e : null;
        this.secondarySettingGroup = (SettingCategory) MapsKt.getValue(this.entries, DungeonNodeType.ETHERWARP);
        this.secondaryTextSetting = SettingCategory.invokeWithDefaults(
            this.secondarySettingGroup, formatOptionalPos(etherNode != null ? etherNode.getTargetPos() : null), "Target Block", "World coordinates: x y z", 0, null, null, 56, null
        );
        this.auxToggleSetting = SettingCategory.invokeWithDefaults(
            this.secondarySettingGroup, etherNode != null && etherNode.isAwaitLOS(), "Await Line of Sight", null, null, null, 28, null
        );
        Rotation etherRot = etherNode != null ? etherNode.getRotation() : null;
        this.extendedToggleSetting = SettingCategory.invokeWithDefaults(
            this.secondarySettingGroup, etherRot != null, "Use Recorded Rotation", null, null, null, 28, null
        );
        float etherYaw = etherRot != null ? etherRot.getYaw() : defaultRotation.getYaw();
        float etherPitch = etherRot != null ? etherRot.getPitch() : defaultRotation.getPitch();
        this.altNumberSetting = SettingCategory.invokeWithDefaults(
            this.secondarySettingGroup, Rotation.COMPANION.resolveFactorAlt(etherYaw), "Yaw", null, -180, 180, 2, null, () -> shouldExtendedToggle(this), null, 324, null
        );
        this.fallbackNumberSetting = SettingCategory.invokeWithDefaults(
            this.secondarySettingGroup, etherPitch, "Pitch", null, -90, 90, 2, null, () -> shouldExtendedToggleSecondary(this), null, 324, null
        );

        RotateDungeonNode rotateNode = existingNode instanceof RotateDungeonNode r ? r : null;
        this.altSettingGroup = (SettingCategory) MapsKt.getValue(this.entries, DungeonNodeType.ROTATE);
        int lookAtMode = (rotateNode != null && rotateNode.getTargetPos() != null) ? 1 : 0;
        this.selectSetting = SettingCategory.invokeWithDefaultsExtra(
            this.altSettingGroup, lookAtMode, "Look At", null, new String[]{"Rotation", "Block"}, null, null, 52, null
        );
        Rotation rotateRot = rotateNode != null ? rotateNode.getRotation() : null;
        float rotateYaw = rotateRot != null ? rotateRot.getYaw() : defaultRotation.getYaw();
        float rotatePitch = rotateRot != null ? rotateRot.getPitch() : defaultRotation.getPitch();
        this.extraNumberSetting = SettingCategory.invokeWithDefaults(
            this.altSettingGroup, Rotation.COMPANION.resolveFactorAlt(rotateYaw), "Yaw", null, -180, 180, 2, null, () -> shouldSelectSetting(this), null, 324, null
        );
        this.auxNumberSetting = SettingCategory.invokeWithDefaults(
            this.altSettingGroup, rotatePitch, "Pitch", null, -90, 90, 2, null, () -> shouldSelectSettingSecondary(this), null, 324, null
        );
        this.altTextSetting = SettingCategory.invokeWithDefaults(
            this.altSettingGroup, formatOptionalPos(rotateNode != null ? rotateNode.getTargetPos() : null), "Target Block", "World coordinates: x y z", 0, () -> shouldSelectSettingAlt(this), null, 40, null
        );

        String leftClickItem = existingNode instanceof LeftClickItemDungeonNode lc ? orEmpty(lc.getItemName()) : "";
        this.fallbackTextSetting = SettingCategory.invokeWithDefaults(
            (SettingCategory) MapsKt.getValue(this.entries, DungeonNodeType.LEFT_CLICK), leftClickItem, "Item Name", ITEM_NAME_HINT, 0, null, null, 56, null
        );

        RightClickItemDungeonNode rightClickNode = existingNode instanceof RightClickItemDungeonNode rc ? rc : null;
        SettingCategory rightClickCat = (SettingCategory) MapsKt.getValue(this.entries, DungeonNodeType.RIGHT_CLICK);
        this.extraTextSetting = SettingCategory.invokeWithDefaults(
            rightClickCat, rightClickNode != null ? orEmpty(rightClickNode.getItemName()) : "", "Item Name", ITEM_NAME_HINT, 0, null, null, 56, null
        );
        this.deferredToggleSetting = SettingCategory.invokeWithDefaults(
            rightClickCat,
            rightClickNode != null && rightClickNode.isAwaitSecret(),
            "Await Secret",
            "Wait until you are looking at a secret block before right-clicking (like chest, essence, etc.)",
            null,
            null,
            24,
            null
        );

        String swapItem = existingNode instanceof SwapItemDungeonNode sw ? orEmpty(sw.getItemName()) : "";
        this.auxTextSetting = SettingCategory.invokeWithDefaults(
            (SettingCategory) MapsKt.getValue(this.entries, DungeonNodeType.SWAP_ITEM), swapItem, "Item Name", ITEM_NAME_HINT, 0, null, null, 56, null
        );

        MovementRecorderDungeonNode recorderNode = existingNode instanceof MovementRecorderDungeonNode mr ? mr : null;
        this.pendingToggleSetting = SettingCategory.invokeWithDefaults(
            (SettingCategory) MapsKt.getValue(this.entries, DungeonNodeType.MOVEMENT_RECORDER),
            recorderNode != null && recorderNode.isRecordRotation(),
            "Record Rotation",
            "Re-record after changing this. When off, your camera is locked while recording.",
            null,
            null,
            24,
            null
        );
        this.text = recorderNode != null ? orEmpty(recorderNode.getRecording()) : "";
        this.rotation = recorderNode != null ? recorderNode.getStartRotation() : null;

        WalkDungeonNode walkNode = existingNode instanceof WalkDungeonNode w ? w : null;
        SettingCategory walkCat = (SettingCategory) MapsKt.getValue(this.entries, DungeonNodeType.WALK);
        WalkDirection initialDir = (walkNode != null && walkNode.getDirection() != null) ? walkNode.getDirection() : WalkDirection.Forward;
        this.secondarySelectSetting = SettingCategory.invokeWithDefaultsExtra(
            walkCat, initialDir.ordinal(), "Direction", "Movement relative to where you are facing", buildWalkDirectionNames(), null, null, 48, null
        );
        double walkDist = walkNode != null ? walkNode.getDistance() : 1.0;
        this.extendedNumberSetting = SettingCategory.invokeWithDefaults(
            walkCat, walkDist, "Distance", "Blocks to walk from the node", 0.01, 1000, 2, null, null, null, 448, null
        );

        DungeonBreakerDungeonNode breakerNode = existingNode instanceof DungeonBreakerDungeonNode db ? db : null;
        SettingCategory breakerCat = (SettingCategory) MapsKt.getValue(this.entries, DungeonNodeType.DUNGEON_BREAKER);
        this.entry = SettingCategory.invokeWithDefaults(
            breakerCat, formatBreakerBlocks(breakerNode), "Blocks", "One world position per entry: x y z", 4096, 64, null, null, 96, null
        );
        this.cachedToggleSetting = SettingCategory.invokeWithDefaults(
            breakerCat,
            breakerNode != null && breakerNode.isTunnel(),
            "Tunnel",
            "Mine and walk through a straight, two-block-high tunnel. Ignores the Legit Dungeon Breaker setting.",
            null,
            null,
            24,
            null
        );

        String chatMsg = existingNode instanceof ChatDungeonNode ch ? orEmpty(ch.getMessage()) : "";
        this.extendedTextSetting = SettingCategory.invokeWithDefaults(
            (SettingCategory) MapsKt.getValue(this.entries, DungeonNodeType.CHAT), chatMsg, "Message", "Start with / to run a command", 256, null, null, 48, null
        );
    }

    public DungeonNodeDraft(BlockPos pos, Rotation rotation, DungeonNode dungeonNode, int mask, DefaultConstructorMarker defaultMarker) {
        this(pos, rotation, (mask & 4) != 0 ? null : dungeonNode);
    }

    public DungeonNodeDraft(BlockPos pos, Rotation rotation) {
        this(pos, rotation, null, 4, null);
    }

    private static Map<DungeonNodeType, SettingCategory> buildNodeTypeCategories(ConfigManager configManager) {
        List<DungeonNodeType> types = DungeonNodeType.getEntries();
        Map<DungeonNodeType, SettingCategory> map = new LinkedHashMap<>(RangesKt.coerceAtLeast(MapsKt.mapCapacity(types.size()), 16));
        for (DungeonNodeType type : types) {
            map.put(type, new SettingCategory(configManager, type.getLabel()));
        }
        return map;
    }

    private static String formatOptionalPos(BlockPos pos) {
        return pos != null ? COMPANION.resolveVarGet(pos) : "";
    }

    private static String orEmpty(String value) {
        return value != null ? value : "";
    }

    private static String[] buildWalkDirectionNames() {
        List<WalkDirection> dirs = WalkDirection.getEntries();
        String[] names = new String[dirs.size()];
        for (int i = 0; i < dirs.size(); i++) {
            names[i] = dirs.get(i).name();
        }
        return names;
    }

    private static List<String> formatBreakerBlocks(DungeonBreakerDungeonNode breakerNode) {
        if (breakerNode == null || breakerNode.getBlocks() == null) {
            return CollectionsKt.emptyList();
        }
        List<?> blocks = breakerNode.getBlocks();
        List<String> formatted = new ArrayList<>(blocks.size());
        for (Object item : blocks) {
            formatted.add(COMPANION.resolveVarGet((BlockPos) item));
        }
        return formatted;
    }

    public final SettingCategory getSettingGroup() {
        return this.settingGroup;
    }

    public final TextSetting getText() {
        return this.textSetting;
    }

    public final SliderSetting getNumber() {
        return this.numberSetting;
    }

    public final ToggleSetting getToggle() {
        return this.toggleSetting;
    }

    public final SliderSetting getSecondaryNumber() {
        return this.secondaryNumberSetting;
    }

    public final ToggleSetting getSecondaryToggle() {
        return this.secondaryToggleSetting;
    }

    public final ToggleSetting getAltToggle() {
        return this.altToggleSetting;
    }

    public final Map getEntries() {
        return this.entries;
    }

    public final TextSetting getSecondaryText() {
        return this.secondaryTextSetting;
    }

    public final ToggleSetting getAuxToggle() {
        return this.auxToggleSetting;
    }

    public final ToggleSetting getExtendedToggle() {
        return this.extendedToggleSetting;
    }

    public final SliderSetting getAltNumber() {
        return this.altNumberSetting;
    }

    public final SliderSetting getFallbackNumber() {
        return this.fallbackNumberSetting;
    }

    public final ToggleSetting getPendingToggle() {
        return this.pendingToggleSetting;
    }

    public final void setText(String text) {
        this.text = text;
    }

    public final void setRotation(Rotation rotation) {
        this.rotation = rotation;
    }

    public final int getCount() {
        try {
            return MovementRecordingCodec.INSTANCE.decodeRecording(this.text).getFrames().size();
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to decode movement recording frame count", ex);
            return 0;
        }
    }

    public final StringListSetting getEntry() {
        return this.entry;
    }

    public final DungeonNode resolveDungeonNode(DungeonNodeType nodeType, BlockPos overridePos) {
        BlockPos nodePos = overridePos != null
            ? overridePos
            : COMPANION.extractBlockPos((String) this.textSetting.getValue(), "Position");
        DungeonNode node = switch (nodeType) {
            case ETHERWARP -> this.buildEtherwarpNode(nodePos);
            case ROTATE -> this.buildRotateNode(nodePos);
            case LEFT_CLICK -> new LeftClickItemDungeonNode(
                this.requireNonBlank((String) this.fallbackTextSetting.getValue(), "Item Name"),
                nodePos, 0, false, 0, false, false
            );
            case RIGHT_CLICK -> new RightClickItemDungeonNode(
                this.requireNonBlank((String) this.extraTextSetting.getValue(), "Item Name"),
                (Boolean) this.deferredToggleSetting.getValue(),
                nodePos, 0, false, 0, false, false
            );
            case SWAP_ITEM -> new SwapItemDungeonNode(
                this.requireNonBlank((String) this.auxTextSetting.getValue(), "Item Name"),
                nodePos, 0, false, 0, false, false
            );
            case MOVEMENT_RECORDER -> this.buildMovementRecorderNode(nodePos);
            case WALK -> new WalkDungeonNode(
                WalkDirection.values()[((Number) this.secondarySelectSetting.getValue()).intValue()],
                ((Number) this.extendedNumberSetting.getValue()).doubleValue(),
                nodePos, 0, false, 0, false, false
            );
            case DUNGEON_BREAKER -> this.buildDungeonBreakerNode(nodePos);
            case CHAT -> new ChatDungeonNode(
                this.requireNonBlank((String) this.extendedTextSetting.getValue(), "Message"),
                nodePos, 0, false, 0, false, false
            );
            default -> throw new NoWhenBranchMatchedException();
        };
        node.setSecretCounter(((Number) this.numberSetting.getValue()).intValue());
        node.setAwaitBat((Boolean) this.toggleSetting.getValue());
        node.setNextDelay(((Number) this.secondaryNumberSetting.getValue()).intValue());
        node.setManual((Boolean) this.secondaryToggleSetting.getValue());
        node.setChain((Boolean) this.altToggleSetting.getValue());
        node.setStart((Boolean) this.fallbackToggleSetting.getValue());
        node.setEnd((Boolean) this.extraToggleSetting.getValue());
        return node;
    }

    private EtherwarpDungeonNode buildEtherwarpNode(BlockPos nodePos) {
        BlockPos targetPos = COMPANION.extractBlockPos((String) this.secondaryTextSetting.getValue(), "Target Block");
        if (Objects.equals(targetPos, nodePos)) {
            throw new IllegalArgumentException("Etherwarp target must differ from the node position.");
        }
        Rotation recordedRot = (Boolean) this.extendedToggleSetting.getValue()
            ? new Rotation(
                ((Number) this.altNumberSetting.getValue()).floatValue(),
                ((Number) this.fallbackNumberSetting.getValue()).floatValue()
            )
            : null;
        return new EtherwarpDungeonNode(
            targetPos, recordedRot, (Boolean) this.auxToggleSetting.getValue(), nodePos, 0, false, 0, false, false
        );
    }

    private RotateDungeonNode buildRotateNode(BlockPos nodePos) {
        int mode = ((Number) this.selectSetting.getValue()).intValue();
        Rotation lookRotation = mode == 0
            ? new Rotation(
                ((Number) this.extraNumberSetting.getValue()).floatValue(),
                ((Number) this.auxNumberSetting.getValue()).floatValue()
            )
            : null;
        BlockPos lookBlock = mode == 1
            ? COMPANION.extractBlockPos((String) this.altTextSetting.getValue(), "Target Block")
            : null;
        return new RotateDungeonNode(lookRotation, lookBlock, nodePos, 0, false, 0, false, false);
    }

    private MovementRecorderDungeonNode buildMovementRecorderNode(BlockPos nodePos) {
        if (this.text.isEmpty()) {
            throw new IllegalArgumentException("Record movement before saving this node.");
        }
        MovementRecorderDungeonNode recorderNode = new MovementRecorderDungeonNode(
            (Boolean) this.pendingToggleSetting.getValue(),
            this.rotation,
            this.text,
            nodePos,
            0,
            false,
            0,
            false,
            false
        );
        recorderNode.getText();
        return recorderNode;
    }

    private DungeonBreakerDungeonNode buildDungeonBreakerNode(BlockPos nodePos) {
        Collection<?> rawEntries = (Collection<?>) this.entry.getValue();
        if (rawEntries.isEmpty()) {
            throw new IllegalArgumentException("Add or record at least one block.");
        }
        List<BlockPos> parsedBlocks = new ArrayList<>(rawEntries.size());
        int idx = 0;
        for (Object item : rawEntries) {
            parsedBlocks.add(COMPANION.extractBlockPos((String) item, "Block " + (++idx)));
        }
        List<BlockPos> uniqueBlocks = CollectionsKt.distinct(parsedBlocks);
        boolean isTunnel = (Boolean) this.cachedToggleSetting.getValue();
        DungeonBreakerDungeonNode breakerNode = new DungeonBreakerDungeonNode(
            uniqueBlocks, isTunnel, nodePos, 0, false, 0, false, false, false, false, 768, null
        );
        if (breakerNode.isTunnel()) {
            new DungeonTunnelValidator(breakerNode);
        }
        return breakerNode;
    }

    public static DungeonNode invokeWithDefaults(
        DungeonNodeDraft draft,
        DungeonNodeType nodeType,
        BlockPos pos,
        int mask,
        Object marker
    ) {
        if ((mask & 2) != 0) {
            pos = null;
        }
        return draft.resolveDungeonNode(nodeType, pos);
    }

    private String requireNonBlank(String value, String fieldName) {
        if (StringsKt.isBlank(value)) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value;
    }

    public static final boolean shouldExtendedToggle(DungeonNodeDraft draft) {
        return !(Boolean) draft.extendedToggleSetting.getValue();
    }

    public static final boolean shouldExtendedToggleSecondary(DungeonNodeDraft draft) {
        return !(Boolean) draft.extendedToggleSetting.getValue();
    }

    public static final boolean shouldSelectSetting(DungeonNodeDraft draft) {
        return ((Number) draft.selectSetting.getValue()).intValue() != 0;
    }

    public static final boolean shouldSelectSettingSecondary(DungeonNodeDraft draft) {
        return ((Number) draft.selectSetting.getValue()).intValue() != 0;
    }

    public static final boolean shouldSelectSettingAlt(DungeonNodeDraft draft) {
        return ((Number) draft.selectSetting.getValue()).intValue() != 1;
    }

    public static final class Companion {
        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final String resolveVarGet(BlockPos pos) {
            return pos.getX() + " " + pos.getY() + " " + pos.getZ();
        }

        public final BlockPos extractBlockPos(String input, String fieldName) {
            List<String> parts = WHITESPACE_OR_COMMA_REGEX.split(StringsKt.trim(input).toString(), 0);
            if (parts.size() != 3) {
                throw new IllegalArgumentException(fieldName + " must contain three whole numbers: x y z.");
            }
            Integer x = StringsKt.toIntOrNull(parts.get(0));
            Integer y = StringsKt.toIntOrNull(parts.get(1));
            Integer z = StringsKt.toIntOrNull(parts.get(2));
            if (x == null || y == null || z == null) {
                throw new IllegalArgumentException(fieldName + " must contain three whole numbers: x y z.");
            }
            return new BlockPos(x, y, z);
        }

        public static BlockPos invokeWithDefaults(
            Companion companion,
            String input,
            String fieldName,
            int mask,
            Object marker
        ) {
            if ((mask & 2) != 0) {
                fieldName = "Position";
            }
            return companion.extractBlockPos(input, fieldName);
        }
    }
}
