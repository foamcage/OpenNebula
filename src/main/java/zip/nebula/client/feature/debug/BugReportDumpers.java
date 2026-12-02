package zip.nebula.client.feature.debug;

import java.util.ArrayList;
import java.util.List;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlinx.coroutines.CompletableDeferred;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.core.CombatDebugCommand;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;


public final class BugReportDumpers {

    private static final int BLOCK_DUMP_MIN_XZ_OFFSET = -10;
    private static final int BLOCK_DUMP_MAX_XZ_OFFSET = 9;
    private static final int BLOCK_DUMP_MIN_Y_OFFSET = -10;
    private static final int BLOCK_DUMP_MAX_Y_OFFSET = 19;
    private static final int PLAYER_INVENTORY_LAST_SLOT = 40;

    private BugReportDumpers() {
    }

    public static final class NearbyBlocksDumper implements Runnable {

        public final CompletableDeferred resultDeferred;

        public NearbyBlocksDumper(CompletableDeferred resultDeferred) {
            this.resultDeferred = resultDeferred;
        }

        @Override
        public void run() {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            ClientLevel level = MinecraftAccessor.getLevel();
            if (player == null || level == null) {
                this.resultDeferred.complete("");
                return;
            }

            Object outcome;
            try {
                outcome = KotlinResultUtils.of(buildBlocksDump(player, level));
            } catch (Throwable throwable) {
                outcome = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            Throwable failure = KotlinResultUtils.exceptionOrNull(outcome);
            String payload = failure == null ? (String) outcome : "Failed to dump nearby blocks: " + failure;
            this.resultDeferred.complete(payload);
        }

        private static String buildBlocksDump(LocalPlayer player, ClientLevel level) {
            StringBuilder sb = new StringBuilder();
            BlockPos origin = player.blockPosition();
            sb.append("Player block: ")
                    .append(origin.getX())
                    .append(' ')
                    .append(origin.getY())
                    .append(' ')
                    .append(origin.getZ())
                    .append(" (air omitted)\n");

            CachedBlockAccessor accessor = new CachedBlockAccessor(level);
            BlockQueryUtil.forEachBlockInBox(
                    accessor,
                    origin.getX() + BLOCK_DUMP_MIN_XZ_OFFSET,
                    origin.getY() + BLOCK_DUMP_MIN_Y_OFFSET,
                    origin.getZ() + BLOCK_DUMP_MIN_XZ_OFFSET,
                    origin.getX() + BLOCK_DUMP_MAX_XZ_OFFSET,
                    origin.getY() + BLOCK_DUMP_MAX_Y_OFFSET,
                    origin.getZ() + BLOCK_DUMP_MAX_XZ_OFFSET,
                    entry -> {
                        if (!entry.state.isAir()) {
                            BlockPos pos = entry.getPos();
                            BlockState state = entry.getState();
                            sb.append(pos.getX())
                                    .append(' ')
                                    .append(pos.getY())
                                    .append(' ')
                                    .append(pos.getZ())
                                    .append(": ")
                                    .append(state)
                                    .append('\n');
                        }
                    });
            return sb.toString();
        }
    }

    public static final class PlayerStateDumper implements Runnable {

        public final CompletableDeferred resultDeferred;

        public PlayerStateDumper(CompletableDeferred resultDeferred) {
            this.resultDeferred = resultDeferred;
        }

        @Override
        public void run() {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                this.resultDeferred.complete("");
                return;
            }

            Object outcome;
            try {
                outcome = KotlinResultUtils.of(buildPlayerStateReport(player));
            } catch (Throwable throwable) {
                outcome = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            Throwable failure = KotlinResultUtils.exceptionOrNull(outcome);
            String payload = failure == null ? (String) outcome : "Failed to dump the player state: " + failure;
            this.resultDeferred.complete(payload);
        }

        private static String buildPlayerStateReport(LocalPlayer player) {
            StringBuilder sb = new StringBuilder();
            double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
            String velocity = NebulaRuntime.resolveTextEntry(player.getDeltaMovement());
            sb.append("Minecraft speed: ")
                    .append(speed)
                    .append(", sprinting=")
                    .append(player.isSprinting())
                    .append(", velocity=")
                    .append(velocity)
                    .append('\n');
            sb.append("Hypixel speed: ").append(ActionBarStatsParser.INSTANCE.getCount()).append("\n\n");

            appendInventoryAndContainer(sb, player);
            appendNearbyEntities(sb);
            appendScoreboardSection(sb);
            appendTabListSection(sb);
            return sb.toString();
        }

        private static void appendInventoryAndContainer(StringBuilder sb, LocalPlayer player) {
            sb.append("===== Inventory =====\n");
            Inventory inventory = player.getInventory();
            List<Object> items = new ArrayList<>(PLAYER_INVENTORY_LAST_SLOT + 1);
            for (int slot = 0; slot <= PLAYER_INVENTORY_LAST_SLOT; slot++) {
                items.add(inventory.getItem(slot));
            }
            sb.append(InventoryDumperFeature.INSTANCE.transformLabel("Inventory", items)).append('\n');

            AbstractContainerMenu menu = player.containerMenu;
            if (menu instanceof ChestMenu chestMenu) {
                sb.append("===== Container =====\n");
                Screen screen = MinecraftAccessor.getInstance().gui.screen();
                Component title = screen != null ? screen.getTitle() : null;
                String titleText = title != null && title.getString() != null ? title.getString() : "";
                sb.append(InventoryDumperFeature.INSTANCE.transformLabel(
                                titleText, CollectionsKt.toList(chestMenu.getContainer())))
                        .append('\n');
            }
        }

        private static void appendNearbyEntities(StringBuilder sb) {
            sb.append("===== Nearby entities =====\n");
            String nearbyText = CombatDebugCommand.INSTANCE.getText();
            sb.append(nearbyText != null ? nearbyText : "None within 5 blocks.").append("\n\n");
        }

        private static void appendScoreboardSection(StringBuilder sb) {
            sb.append("===== Scoreboard =====\n");
            TabListStateTracker.Sidebar sidebar = TabListStateTracker.INSTANCE.getNestedState();
            String sidebarTitle = extractCleanedComponentText(sidebar != null ? sidebar.getTitle() : null);
            if (sidebarTitle != null) {
                sb.append(sidebarTitle).append('\n');
            }
            for (Object item : TabListStateTracker.INSTANCE.getSecondaryItems()) {
                sb.append((String) item).append('\n');
            }
            sb.append('\n');
        }

        private static void appendTabListSection(StringBuilder sb) {
            sb.append("===== Tab list =====\n");
            String header = extractCleanedComponentText(TabListManager.INSTANCE.getCurrentHeader());
            if (header != null) {
                sb.append("Header: ").append(header).append('\n');
            }
            for (Object item : TabListManager.INSTANCE.getStrippedLines()) {
                sb.append((String) item).append('\n');
            }
            String footer = extractCleanedComponentText(TabListManager.INSTANCE.getCurrentFooter());
            if (footer != null) {
                sb.append("Footer: ").append(footer);
            }
        }

        private static String extractCleanedComponentText(Component component) {
            if (component == null) {
                return null;
            }
            String raw = component.getString();
            return raw != null ? NebulaRuntime.parseTextSecondary(raw) : null;
        }
    }
}
