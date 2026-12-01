package zip.nebula.client.feature.dungeonutils.qol;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.quoted.Quoted;
import java.awt.Color;
import java.util.List;
import kotlin.Pair;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.dungeonutils.leap.SpiritLeapFeature;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.RoomData;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerFeature;
import zip.nebula.client.feature.dungeonutils.secret.RoomEtherwarpFeature;
@Command(name = "nebula dungeonUtils", aliases = { "nebula dungeons" })
public final class DungeonUtilsCommand {

    public static final DungeonUtilsCommand INSTANCE = new DungeonUtilsCommand();

    private String resolveRotationUnknown(RoomTransform roomTransform) {
        if (roomTransform == null) {
            return "rotation: unknown";
        } else {
            String str = switch(roomTransform.getRotation()) {
                case 0 ->
                    "northwest (-X, -Z)";
                case 90 ->
                    "northeast (+X, -Z)";
                case 180 ->
                    "southeast (+X, +Z)";
                case 270 ->
                    "southwest (-X, +Z)";
                default ->
                    "unknown";
            };
            int rotation = roomTransform.getRotation();
            int z = roomTransform.getOrigin().getZ();
            int x = roomTransform.getOrigin().getX();
            int idx = rotation;
            return "rotation: " + idx + "\u00b0, origin corner: " + str + ", origin: X=" + x + ", Z=" + z;
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "dungeonBreaker", aliases = { "db" })
    public final void executeDungeonbreaker() {
        DungeonBreakerFeature.INSTANCE.updateActive();
        DungeonBreakerFeature.INSTANCE.setSecondaryActive(!DungeonBreakerFeature.INSTANCE.isSecondaryActive());
        if (DungeonBreakerFeature.INSTANCE.isSecondaryActive()) {
            NebulaChatLogger.processTextAlternate("Dungeon Breaker", "Enabled edit mode");
        } else {
            NebulaChatLogger.processTextSecondary("Dungeon Breaker", "Disabled edit mode");
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "dungeonBreakerRotate", aliases = { "dbRotate" })
    public final void executeDungeonbreakerrotate(@Arg("degrees") int idx) {
        if (!DungeonBossPhaseTracker.INSTANCE.isActive()) {
            NebulaChatLogger.processTextSecondary("Dungeon Breaker", "You must be in a dungeon");
        } else if (idx % 90 != 0) {
            NebulaChatLogger.processTextSecondary("Dungeon Breaker", "Degrees must be a multiple of 90");
        } else {
            DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
            if (dungeonRoom != null) {
                RoomData data = dungeonRoom.getData();
                if (data != null) {
                    String name = data.getName();
                    if (name != null) {
                        String str = name;
                        DungeonBreakerFeature.INSTANCE.updateEntriesMap(str, idx);
                        DungeonBreakerFeature.INSTANCE.updateActive();
                        DungeonBreakerFeature.INSTANCE.clearStateSecondary();
                        NebulaChatLogger.processTextAlternate("Dungeon Breaker", "Rotated blocks by " + idx + "\u00b0 in " + str);
                        return;
                    }
                }
            }
            NebulaChatLogger.processTextSecondary("Dungeon Breaker", "Not in a dungeon room");
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "leap")
    public final void executeLeap(@Arg("playerOrClass") String str) {
        ClientLevel level = MinecraftAccessor.getInstance().level;
        if (level != null) {
            ClientLevel level2 = level;
            NebulaRuntime.processCompletionCallbackPrimary(((Runnable) () -> DungeonUtilsCommand.updateClientLevel(level2, str)));
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "pf")
    public final void executePf(@Arg("roomName") @Quoted String str) {
        if (!DungeonBossPhaseTracker.INSTANCE.isActive()) {
            NebulaChatLogger.processTextPrimary("You must be in a dungeon");
        } else {
            DungeonRoomNameUtil dungeonRoomNameUtil = (DungeonRoomNameUtil) DungeonScannerFeature.CannotRenameState.INSTANCE.getPrintDungeonInfo().get(str);
            if (dungeonRoomNameUtil != null) {
                RoomEtherwarpFeature.invokeWithDefaults(RoomEtherwarpFeature.INSTANCE, dungeonRoomNameUtil, false, 2, null);
            } else {
                NebulaChatLogger.processTextPrimary("Room '" + str + "' not found. Available rooms:");
                Iterable printDungeon = DungeonScannerFeature.CannotRenameState.INSTANCE.getPrintDungeon();
                for (Object item : printDungeon) {
                    DungeonRoomNameUtil dungeonRoomNameUtil2 = (DungeonRoomNameUtil) item;
                    NebulaChatLogger.processTextSecondary(" - " + dungeonRoomNameUtil2.getUnknown());
                }
            }
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "debug")
    public final void executeDebug() {
        String str = null;
        Object obj = null;
        String text2 = null;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            NebulaChatLogger.processTextSecondary("Dungeon Debug", "You must be in a world");
        } else {
            LocalPlayer player2 = player;
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level == null) {
                NebulaChatLogger.processTextSecondary("Dungeon Debug", "You must be in a world");
            } else {
                ClientLevel level2 = level;
                ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
                chatComponentBuilder.setColor(Color.gray);
                chatComponentBuilder.appendText("Debug Message\n");
                int idx = ((SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) ? 1 : 0);
                String text = DungeonBossPhaseTracker.INSTANCE.getText();
                boolean isActive = DungeonBossPhaseTracker.INSTANCE.isActive();
                boolean flag = ((idx) != 0);
                chatComponentBuilder.appendText("On Skyblock: " + flag + ", In Dungeon: " + isActive + ", Current Floor: " + text + "\n");
                BlockPos pos = player2.blockPosition();
                idx = pos.getX();
                int z = pos.getZ();
                int y = pos.getY();
                int index = idx;
                chatComponentBuilder.appendText("Player position: " + index + " " + y + " " + z + "\n");
                DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos);
                if (dungeonRoom == null) {
                    Pair pair = DungeonRoomCatalog.INSTANCE.resolvePair(pos.getX(), pos.getZ());
                    int index2 = ((Number) pair.component1()).intValue();
                    int index3 = ((Number) pair.component2()).intValue();
                    chatComponentBuilder.appendText("No room found. Core: " + DungeonRoomCatalog.INSTANCE.resolveCount(index2, index3) + "\n");
                } else {
                    Integer intVal;
                    int index4;
                    label97: {
                        str = dungeonRoom.getData().getName();
                        index4 = dungeonRoom.getCount();
                        DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
                        if (unknown != null) {
                            List items = unknown.getItems();
                            if (items != null) {
                                intVal = items.size();
                                break label97;
                            }
                        }
                        intVal = null;
                    }
                    Integer intVal2 = intVal;
                    int index5 = index4;
                    String text3 = str;
                    chatComponentBuilder.appendText("Current room: " + text3 + " " + index5 + " " + intVal2 + "\n" + dungeonRoom + "\n");
                    DungeonRoomNameUtil unknown2 = dungeonRoom.getUnknown();
                    chatComponentBuilder.appendText("Room " + INSTANCE.resolveRotationUnknown(unknown2 != null ? unknown2.getRoomTransform() : null) + "\n");
                }
                HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null;
                BlockHitResult blockHitResult2;
                if (hitResult instanceof BlockHitResult) {
                    BlockHitResult blockHitResult3 = blockHitResult;
                    blockHitResult2 = blockHitResult3.getType() == HitResult.Type.BLOCK ? blockHitResult3 : null;
                } else {
                    blockHitResult2 = null;
                }
                BlockHitResult blockHitResult4 = blockHitResult2;
                if (blockHitResult4 == null) {
                    chatComponentBuilder.appendText("Looking at block: none\n");
                } else {
                    RoomTransform roomTransform;
                    BlockPos pos2;
                    label88: {
                        pos2 = blockHitResult4.getBlockPos();
                        chatComponentBuilder.appendText("Looking at block: " + BuiltInRegistries.BLOCK.getKey(level2.getBlockState(pos2).getBlock()) + "\n");
                        idx = pos2.getX();
                        int y2 = pos2.getY();
                        int z2 = pos2.getZ();
                        Direction direction = blockHitResult4.getDirection();
                        int index6 = z2;
                        int index7 = y2;
                        int index8 = idx;
                        chatComponentBuilder.appendText("Block world coordinates: " + index8 + " " + index7 + " " + index6 + ", Face: " + direction + "\n");
                        DungeonRoom dungeonRoom2 = DungeonRoomCatalog.INSTANCE.resolveEntry(pos2);
                        obj = dungeonRoom2 != null ? dungeonRoom2.getUnknown() : null;
                        roomTransform = obj != null ? ((DungeonRoomNameUtil)(obj)).getRoomTransform() : null;
                        if (obj != null) {
                            text2 = ((DungeonRoomNameUtil)(obj)).getUnknown();
                            if (text2 != null) {
                                break label88;
                            }
                        }
                        text2 = "Unknown";
                    }
                    chatComponentBuilder.appendText("Block room: " + text2 + "\n");
                    if (obj != (dungeonRoom != null ? dungeonRoom.getUnknown() : null)) {
                        chatComponentBuilder.appendText("Block room " + INSTANCE.resolveRotationUnknown(roomTransform) + "\n");
                    }
                    if (roomTransform == null) {
                        chatComponentBuilder.appendText("Block room coordinates: unknown (room rotation not resolved yet)\n");
                    } else {
                        BlockPos pos3 = roomTransform.worldToLocalPos(pos2);
                        idx = pos3.getX();
                        int z3 = pos3.getZ();
                        int y3 = pos3.getY();
                        int index9 = idx;
                        chatComponentBuilder.appendText("Block room coordinates: " + index9 + " " + y3 + " " + z3 + "\n");
                    }
                }
                NebulaChatLogger.processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
            }
        }
    }

    public static final void updateClientLevel(ClientLevel level, String str) {
        if (MinecraftAccessor.getInstance().level == level) {
            SpiritLeapFeature.applyWithDefaults(SpiritLeapFeature.INSTANCE, str, "command", false, null, 12, null);
        }
    }
}
