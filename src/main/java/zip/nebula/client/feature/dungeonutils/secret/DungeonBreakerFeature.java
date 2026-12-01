package zip.nebula.client.feature.dungeonutils.secret;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.world.MixinMultiPlayerGameMode;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.io.BlockPosSerializer;
import zip.nebula.client.util.io.ClientFileStore;
import zip.nebula.client.util.io.ManagedDirectory;
import zip.nebula.client.util.io.ManagedFile;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonCoordSyncHelper;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCategory;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.RoomData;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteExecutor;
public final class DungeonBreakerFeature implements FeatureBase {

    public static final DungeonBreakerFeature INSTANCE = new DungeonBreakerFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory dungeonBreakerCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Dungeon Breaker", null, 2, null);

    public static final ToggleSetting blockBlacklistedBlocksSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Block Breaking Blacklisted Blocks", "Prevents manually mining blacklisted blocks with the Dungeon Breaker in dungeons.", null, null, 24, null);

    public static final ToggleSetting blockWithoutChargesSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Block Breaking Without Charges", "Stops digs with the Dungeon Breaker while it has no charges left, so blocks don't vanish and pop back. Digs the server hasn't answered yet are counted, so it holds when the item updates late.", null, null, 24, null);

    public static final ToggleSetting dungeonBreakerNukerSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Dungeon Breaker Nuker", null, null, null, 28, null);

    public static final ToggleSetting nukerThroughWallsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Allow Through Walls", null, ((kotlin.jvm.functions.Function0) DungeonBreakerFeature::shouldBreakerReadySecondary), null, 20, null);

    public static final boolean enabled = false;

    public static final ColorSetting nukerBlocksColorSetting = FeatureBase.colorSettingWithDefaults(INSTANCE, ColorUtil.withAlpha(Color.YELLOW, 85), "Marked Blocks Color", null, ((kotlin.jvm.functions.Function0) DungeonBreakerFeature::shouldBreakerReady), null, 20, null);

    public static final Set entries;

    public static final ManagedDirectory entry = ClientFileStore.INSTANCE.resolveDirectory(DungeonUtilsModule.INSTANCE.getConfigManager().getBaseDir(), "db");

    public static final ManagedFile secondaryEntry = ClientFileStore.INSTANCE.resolveChildFile(entry, "rooms.json");

    public static final LinkedHashMap entriesMap = new LinkedHashMap();

    public static final KSerializer serializer = BuiltinSerializersKt.MapSerializer(BuiltinSerializersKt.serializer(StringCompanionObject.INSTANCE), BuiltinSerializersKt.SetSerializer(BlockPosSerializer.INSTANCE));

    public static boolean active;

    public static boolean secondaryActive;

    public static final LinkedHashMap secondaryEntriesMap = new LinkedHashMap();

    public static final LinkedList pendingQueue = new LinkedList();

    public static final Regex CHARGES_PATTERN = new Regex("Charges: (\\d+)/");

    public static final ArrayDeque secondaryPendingQueue = new ArrayDeque();

    public static BlockPos blockPos;

    public static final boolean canHandleHandler(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public final void clearState() {
        secondaryEntriesMap.clear();
        pendingQueue.clear();
    }

    public final void clearStateSecondary() {
        secondaryEntriesMap.clear();
        Iterable printDungeon = DungeonScannerFeature.CannotRenameState.INSTANCE.getPrintDungeon();
        for (Object item : printDungeon) {
            DungeonRoomNameUtil dungeonRoomNameUtil = (DungeonRoomNameUtil) item;
            this.pruneSecondaryEntries(dungeonRoomNameUtil);
        }
    }

    @Subscribe
    private void onPost(HandleKeybindsEvent.Post post) {
        BlockHitResult blockHitResult = null;
        if (DungeonBossPhaseTracker.INSTANCE.isActive() && !pendingQueue.isEmpty()) {
            if (DungeonRouteExecutor.INSTANCE.isExtraActive()) {
                final kotlin.jvm.functions.Function1 captured1 = pos -> DungeonBreakerFeature.matchesBlockPos((BlockPos) pos);
                pendingQueue.removeIf(((java.util.function.Predicate) arg -> DungeonBreakerFeature.canHandleHandler(captured1, arg)));
                if (!pendingQueue.isEmpty()) {
                    ItemStack selectedItem = MinecraftAccessor.getPlayer().getInventory().getSelectedItem();
                    if (!selectedItem.isEmpty() && Objects.equals(SkyBlockItemUtils.resolveText(selectedItem), "DUNGEONBREAKER")) {
                        List list;
                        if (!enabled) {
                            Iterator it = pendingQueue.iterator();
                            blockHitResult = null;
                            while (it.hasNext()) {
                                BlockPos pos2 = (BlockPos) it.next();
                                BlockHitResult blockHitResult2 = this.resolveBlockHit(pos2);
                                if (blockHitResult2 != null) {
                                    blockHitResult = blockHitResult2;
                                    break;
                                }
                            }
                            if (blockHitResult == null) {
                                return;
                            }
                            list = CollectionsKt.listOf(blockHitResult);
                        } else {
                            Iterable iterable = pendingQueue;
                            Collection list2 = new ArrayList();
                            for (Object item : iterable) {
                                BlockPos pos3 = (BlockPos) item;
                                BlockHitResult blockHitResult3 = this.resolveBlockHit(pos3);
                                if (blockHitResult3 != null) {
                                    BlockHitResult blockHitResult4 = blockHitResult3;
                                    list2.add(blockHitResult4);
                                }
                            }
                            list = (List) list2;
                        }
                        List list3 = list;
                        ((MixinMultiPlayerGameMode) MinecraftAccessor.getInstance().gameMode).invokeEnsureHasSentCarriedItem();
                        for (BlockHitResult blockHitResult5 : ((Iterable<BlockHitResult>)(list3))) {
                            if (this.getBlockWithoutCharges()) {
                                Integer intVal = this.resolveCount();
                                if (intVal != null && intVal == 0) {
                                    break;
                                }
                            }
                            pendingQueue.remove(blockHitResult5.getBlockPos());
                            blockPos = blockHitResult5.getBlockPos();
                            MinecraftAccessor.getInstance().gameMode.startDestroyBlock(blockHitResult5.getBlockPos(), blockHitResult5.getDirection());
                            MinecraftAccessor.getPlayer().swing(InteractionHand.MAIN_HAND);
                        }
                    }
                }
            }
        }
    }


    private BlockPos resolveBlockPos(ClickInteractionEvent clickInteractionEvent) {
        if (DungeonBossPhaseTracker.INSTANCE.isActive() && clickInteractionEvent.getHitResult().getType() == Type.BLOCK) {
            ItemStack selectedItem = MinecraftAccessor.getPlayer().getInventory().getSelectedItem();
            return !selectedItem.isEmpty() && Objects.equals(SkyBlockItemUtils.resolveText(selectedItem), "DUNGEONBREAKER") ? ((BlockHitResult) clickInteractionEvent.getHitResult()).getBlockPos() : null;
        } else {
            return null;
        }
    }

    public final void updateActive() {
        if (active) {
            KotlinStdlib.writeText(secondaryEntry, NebulaRuntime.getJSON().encodeToString(serializer, entriesMap), null, 2);
        }
    }

    private Color getNukerBlocksColor() {
        return (Color) nukerBlocksColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public final void setSecondaryActive(boolean flag) {
        secondaryActive = flag;
    }

    public static final boolean shouldBreakerReady() {
        return !INSTANCE.getDungeonBreakerNuker();
    }




    private boolean getBlockBlacklistedBlocks() {
        return (Boolean) blockBlacklistedBlocksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static final boolean canHandlePacket(Packet packet, DungeonBreakerFeature.PositionState positionState) {
        return Objects.equals(positionState.getBlockPos(), ((ClientboundBlockUpdatePacket) packet).getPos());
    }

    private boolean getNukerThroughWalls() {
        return (Boolean) nukerThroughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private void updateEntry(ClickInteractionEvent clickInteractionEvent, BlockPos pos) {
        BlockState loadedBlockState = WorldUtils.getLoadedBlockState(pos);
        if (!loadedBlockState.isAir()) {
            if (entries.contains(loadedBlockState.getBlock())) {
                if (this.getBlockBlacklistedBlocks()) {
                    clickInteractionEvent.cancel();
                }
            } else {
                DungeonRoomCategory dungeonRoomCategory;
                label40: {
                    DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos);
                    if (dungeonRoom != null) {
                        RoomData data = dungeonRoom.getData();
                        if (data != null) {
                            dungeonRoomCategory = data.getType();
                            break label40;
                        }
                    }
                    dungeonRoomCategory = null;
                }
                if (dungeonRoomCategory != DungeonRoomCategory.PUZZLE) {
                    if (this.getBlockWithoutCharges()) {
                        Integer intVal = this.resolveCount();
                        if (intVal != null && intVal == 0) {
                            clickInteractionEvent.cancel();
                            return;
                        }
                    }
                    blockPos = pos;
                }
            }
        }
    }

    private void pruneSecondaryEntries(DungeonRoomNameUtil dungeonRoomNameUtil) {
        String unknown = dungeonRoomNameUtil.getUnknown();
        secondaryEntriesMap.remove(dungeonRoomNameUtil.getUnknown());
        RoomTransform roomTransform = dungeonRoomNameUtil.getRoomTransform();
        if (roomTransform != null) {
            RoomTransform roomTransform2 = roomTransform;
            LinkedHashSet set = (LinkedHashSet) entriesMap.get(unknown);
            if (set != null) {
                LinkedHashSet set2 = set;
                Map map = secondaryEntriesMap;
                Iterable iterable = set2;
                Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    BlockPos pos = (BlockPos) item;
                    list.add(roomTransform2.localToWorldPos(pos));
                }
                List list2 = (List) list;
                map.put(unknown, list2);
            }
        }
    }

    @Subscribe
    private void onPostAlt(PacketProcessEvent.Post post) {
        if (!secondaryPendingQueue.isEmpty()) {
            Packet packet = post.getPacket();
            switch ((Object) (packet)) {
               case ClientboundBlockChangedAckPacket _ -> {
      while (!secondaryPendingQueue.isEmpty() && ((DungeonBreakerFeature.PositionState) secondaryPendingQueue.peekFirst()).getCount() <= ((ClientboundBlockChangedAckPacket) packet).sequence()) {
                        secondaryPendingQueue.pollFirst();
                    }
               }
               case ClientboundBlockUpdatePacket _ -> {
      if (!((ClientboundBlockUpdatePacket) packet).getBlockState().isAir()) {
                        final kotlin.jvm.functions.Function1 captured2 = positionState -> DungeonBreakerFeature.canHandlePacket(packet, (DungeonBreakerFeature.PositionState) positionState);
                        secondaryPendingQueue.removeIf(((java.util.function.Predicate) arg -> DungeonBreakerFeature.canHandleHandlerSecondary(captured2, arg)));
                    }
               }
               case null, default -> {}
            }
        }
    }

    private boolean getBlockWithoutCharges() {
        return (Boolean) blockWithoutChargesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final void updateActiveSecondary() {
        DungeonCoordSyncHelper.INSTANCE.updateTimestamp();
        active = false;
        ManagedFile managedFile = secondaryEntry;
        if (managedFile.exists()) {
            String str = KotlinStdlib.readText(managedFile, null, 1);
            Object obj;
            try {
                this.updateText(str);
                obj = KotlinResultUtils.of(Unit.INSTANCE);
            } catch (Throwable throwable) {
                obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
            if (ex != null) {
                obj = ex;
                NebulaClient.INSTANCE.getLOGGER().error("Failed to read " + managedFile.getName() + " file!", (Throwable) obj);
            }
            if (KotlinResultUtils.isFailure(obj)) {
            }
        }
    }


    public final boolean isSecondaryActive() {
        return secondaryActive;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return dungeonBreakerCategory;
    }


    private Integer resolveCount() {
        Iterator it = SkyBlockItemUtils.resolveItems(MinecraftAccessor.getPlayer().getInventory().getSelectedItem()).iterator();
        Integer intVal;
        while (true) {
            if (!it.hasNext()) {
                intVal = null;
                break;
            }
            label51: {
                String str = (String) it.next();
                MatchResult match = KotlinStringUtils.regexFind(CHARGES_PATTERN, str);
                if (match != null) {
                    List groups = match.getGroupValues();
                    if (groups != null) {
                        String text = (String) groups.get(1);
                        if (text != null) {
                            intVal = StringsKt.toIntOrNull(text);
                            break label51;
                        }
                    }
                }
                intVal = null;
            }
            Integer intVal2 = intVal;
            if (intVal2 != null) {
                intVal = intVal2;
                break;
            }
        }
        if (intVal == null) {
            return null;
        } else {
            int idx = intVal;
            long nowMs = System.currentTimeMillis();
            while (!secondaryPendingQueue.isEmpty() && nowMs - ((DungeonBreakerFeature.PositionState) secondaryPendingQueue.peekFirst()).getTimestamp() > 2000L) {
                secondaryPendingQueue.pollFirst();
            }
            return RangesKt.coerceAtLeast(idx - secondaryPendingQueue.size(), 0);
        }
    }










    @Subscribe
    private void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
        if (!startUseItem.isCancelled()) {
            if (secondaryActive && DungeonBossPhaseTracker.INSTANCE.isActive() && startUseItem.getHitResult().getType() == Type.BLOCK) {
                ItemStack selectedItem = MinecraftAccessor.getPlayer().getInventory().getSelectedItem();
                if (!selectedItem.isEmpty() && Objects.equals(SkyBlockItemUtils.resolveText(selectedItem), "DUNGEONBREAKER")) {
                    BlockPos blockPos2 = ((BlockHitResult) startUseItem.getHitResult()).getBlockPos();
                    DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(blockPos2);
                    if (dungeonRoom != null) {
                        DungeonRoom dungeonRoom2 = dungeonRoom;
                        if (dungeonRoom2.getData().getType() != DungeonRoomCategory.PUZZLE) {
                            BlockState loadedBlockState = WorldUtils.getLoadedBlockState(blockPos2);
                            if (!loadedBlockState.isAir() && !entries.contains(loadedBlockState.getBlock())) {
                                DungeonRoomNameUtil unknown = dungeonRoom2.getUnknown();
                                if (unknown != null) {
                                    RoomTransform roomTransform = unknown.getRoomTransform();
                                    if (roomTransform != null) {
                                        RoomTransform roomTransform2 = roomTransform;
                                        BlockPos pos = roomTransform2.worldToLocalPos(blockPos2);
                                        LinkedHashSet set = (LinkedHashSet) entriesMap.get(dungeonRoom2.getData().getName());
                                        if (set != null) {
                                            set.remove(pos);
                                        }
                                        NebulaChatLogger.logText("Removed block " + blockPos2 + " from the list via " + pos);
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    private void onSend(PacketEvent.Send send) {
        Packet packet = send.getPacket();
        if (packet instanceof ServerboundPlayerActionPacket) {
            ServerboundPlayerActionPacket serverboundPlayerActionPacket = (packet instanceof ServerboundPlayerActionPacket ? (ServerboundPlayerActionPacket) packet : null);
            if (serverboundPlayerActionPacket.getAction() == Action.START_DESTROY_BLOCK) {
                if (Objects.equals(serverboundPlayerActionPacket.getPos(), blockPos)) {
                    secondaryPendingQueue.addLast(new DungeonBreakerFeature.PositionState(serverboundPlayerActionPacket.getPos(), serverboundPlayerActionPacket.getSequence(), System.currentTimeMillis()));
                }
                blockPos = null;
            }
        }
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(DungeonBreakerFeature.class, "blockBlacklistedBlocks", "getBlockBlacklistedBlocks()Z", 0), new PropertyReference1Impl(DungeonBreakerFeature.class, "blockWithoutCharges", "getBlockWithoutCharges()Z", 0), new PropertyReference1Impl(DungeonBreakerFeature.class, "dungeonBreakerNuker", "getDungeonBreakerNuker()Z", 0), new PropertyReference1Impl(DungeonBreakerFeature.class, "nukerThroughWalls", "getNukerThroughWalls()Z", 0), new PropertyReference1Impl(DungeonBreakerFeature.class, "nukerBlocksColor", "getNukerBlocksColor()Ljava/awt/Color;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        Block[] blocks = new Block[] { Blocks.BEDROCK, Blocks.STICKY_PISTON, Blocks.PISTON, Blocks.PISTON_HEAD, Blocks.MOVING_PISTON, Blocks.TNT, Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.ENDER_CHEST, Blocks.LEVER, Blocks.END_PORTAL, Blocks.END_PORTAL_FRAME, Blocks.COMMAND_BLOCK, Blocks.SKELETON_SKULL, Blocks.SKELETON_WALL_SKULL, Blocks.WITHER_SKELETON_SKULL, Blocks.WITHER_SKELETON_WALL_SKULL, Blocks.PLAYER_HEAD, Blocks.PLAYER_WALL_HEAD, Blocks.ZOMBIE_HEAD, Blocks.ZOMBIE_WALL_HEAD, Blocks.BARRIER, Blocks.STONE_BUTTON, Blocks.OAK_BUTTON, Blocks.SPRUCE_BUTTON, Blocks.BIRCH_BUTTON, Blocks.JUNGLE_BUTTON, Blocks.ACACIA_BUTTON, Blocks.CHERRY_BUTTON, Blocks.DARK_OAK_BUTTON, Blocks.PALE_OAK_BUTTON, Blocks.MANGROVE_BUTTON, Blocks.BAMBOO_BUTTON, Blocks.CRIMSON_BUTTON, Blocks.WARPED_BUTTON };
        entries = SetsKt.setOf(blocks);
    }

    private void updateBlockPos(BlockPos pos) {
        BlockState loadedBlockState = WorldUtils.getLoadedBlockState(pos);
        if (!loadedBlockState.isAir() && !entries.contains(loadedBlockState.getBlock())) {
            Object dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos);
            if (dungeonRoom != null) {
                DungeonRoom dungeonRoom2 = ((DungeonRoom) dungeonRoom);
                if (dungeonRoom2.getData().getType() != DungeonRoomCategory.PUZZLE) {
                    DungeonRoomNameUtil unknown = dungeonRoom2.getUnknown();
                    if (unknown != null) {
                        RoomTransform roomTransform = unknown.getRoomTransform();
                        if (roomTransform != null) {
                            RoomTransform roomTransform2 = roomTransform;
                            BlockPos pos2 = roomTransform2.worldToLocalPos(pos);
                            Map map = entriesMap;
                            String name = dungeonRoom2.getData().getName();
                            Object obj = map.get(name);
                            if (obj == null) {
                                Object set = new LinkedHashSet();
                                map.put(name, ((LinkedHashSet) set));
                                dungeonRoom = ((set));
                            } else {
                                dungeonRoom = obj;
                            }
                            ((java.util.LinkedHashSet)(dungeonRoom)).add(pos2);
                            NebulaChatLogger.logText("Added block " + pos + " to the list via " + pos2);
                            return;
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        pendingQueue.clear();
        secondaryPendingQueue.clear();
        blockPos = null;
    }

    public final void extractPendingQueue(BlockPos pos) {
        if (!WorldUtils.getLoadedBlockState(pos).isAir() && !pendingQueue.contains(pos)) {
            pendingQueue.add(pos);
        }
    }

    private BlockHitResult resolveBlockHit(BlockPos pos2) {
        Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos2, 4.5, null, false, false, false, false, false, false, false, null, 2044, null);
        BlockHitResult blockHitResult;
        if (rotation == null) {
            if (!this.getNukerThroughWalls()) {
                return null;
            }
            Rotation rotation2 = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos2, 4.5, null, false, false, false, false, false, false, false, ((kotlin.jvm.functions.Function2) (pos, blockState) -> DungeonBreakerFeature.matchesBlockPosSecondary(pos2, (BlockPos) pos, (BlockState) blockState)), 1020, null);
            if (rotation2 == null) {
                rotation2 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos2), null, 2, null);
            }
            rotation = rotation2;
            blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), rotation, 4.5, false, false, false, false, ((kotlin.jvm.functions.Function2) (pos, blockState) -> DungeonBreakerFeature.matchesBlockPos(pos2, (BlockPos) pos, (BlockState) blockState)), 120, null);
        } else {
            blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), rotation, 4.5, false, false, false, false, null, 248, null);
        }
        BlockHitResult blockHitResult2 = blockHitResult;
        return blockHitResult2.getType() != Type.MISS && Objects.equals(blockHitResult2.getBlockPos(), pos2) ? blockHitResult2 : null;
    }

    @Subscribe
    private void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
        if (!startAttack.isCancelled()) {
            BlockPos pos = this.resolveBlockPos(startAttack);
            if (pos != null) {
                BlockPos pos2 = pos;
                if (secondaryActive) {
                    this.updateBlockPos(pos2);
                }
                this.updateEntry(startAttack, pos2);
            }
        }
    }

    public static final boolean matchesBlockPos(BlockPos pos) {
        return WorldUtils.getLoadedBlockState(pos).isAir();
    }

    public final boolean getDungeonBreakerNuker() {
        return (Boolean) dungeonBreakerNukerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public final void updateEntriesMap(String str, int idx) {
        LinkedHashSet set = (LinkedHashSet) entriesMap.get(str);
        if (set != null) {
            LinkedHashSet set2 = set;
            RoomTransform roomTransform = new RoomTransform(BlockPos.ZERO, idx);
            Iterable iterable = set2;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                BlockPos pos = (BlockPos) item;
                list.add(roomTransform.localToWorldPos(pos));
            }
            LinkedHashSet set3 = (LinkedHashSet) CollectionsKt.toCollection((List) list, new LinkedHashSet());
            entriesMap.put(str, set3);
        }
    }

    private void updateText(String str) {
        Map map;
        if (StringsKt.isBlank(str)) {
            map = MapsKt.emptyMap();
        } else {
            Map map2 = (Map) NebulaRuntime.getJSON().decodeFromString(serializer, str);
            Map map3 = new LinkedHashMap(MapsKt.mapCapacity(map2.size()));
            Iterable entries2 = map2.entrySet();
            Map map4 = map3;
            for (Object item : entries2) {
                Entry entry2 = (Entry) item;
                Object key = entry2.getKey();
                Entry entry3 = (Entry) item;
                Object obj = key;
                LinkedHashSet set = new LinkedHashSet((Collection) entry3.getValue());
                map4.put(obj, set);
            }
            map = map4;
        }
        Map map5 = map;
        entriesMap.clear();
        entriesMap.putAll(map5);
        active = true;
    }

    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        if (this.getDungeonBreakerNuker() && DungeonBossPhaseTracker.INSTANCE.isActive() && DungeonBossPhaseTracker.INSTANCE.getText() != null) {
            DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
            if (dungeonRoom != null) {
                DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
                if (unknown != null) {
                    DungeonRoomNameUtil dungeonRoomNameUtil = unknown;
                    if (secondaryActive) {
                        this.pruneSecondaryEntries(dungeonRoomNameUtil);
                    }
                    List list = (List) secondaryEntriesMap.get(dungeonRoomNameUtil.getUnknown());
                    if (list != null) {
                        List list2 = list;
                        Iterable iterable = list2;
                        for (Object item : iterable) {
                            BlockPos pos = (BlockPos) item;
                            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), INSTANCE.getNukerBlocksColor(), INSTANCE.getNukerBlocksColor(), 0.0, false, false, 56, null);
                        }
                    }
                    return;
                }
            }
        }
    }

    @Subscribe
    private void onContinueAttack(ClickInteractionEvent.ContinueAttack continueAttack) {
        if (!continueAttack.isCancelled()) {
            ClickInteractionEvent clickInteractionEvent = continueAttack;
            BlockPos pos = this.resolveBlockPos(continueAttack);
            if (pos != null) {
                this.updateEntry(clickInteractionEvent, pos);
            }
        }
    }

    public static final boolean canHandleHandlerSecondary(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    @Subscribe
    private void onPre(HandleKeybindsEvent.Pre pre) {
        if (this.getDungeonBreakerNuker() && !secondaryActive && DungeonBossPhaseTracker.INSTANCE.isActive()) {
            ItemStack selectedItem = MinecraftAccessor.getPlayer().getInventory().getSelectedItem();
            if (!selectedItem.isEmpty() && Objects.equals(SkyBlockItemUtils.resolveText(selectedItem), "DUNGEONBREAKER")) {
                Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
                double value = 4.5;
                BlockPos pos = null;
                double value2 = 0.0;
                value2 = Double.MAX_VALUE;
                Vec3 vec = eyePosition;
                int idx = (int) value + 1;
                int x = (int) eyePosition.x;
                int y = (int) eyePosition.y;
                int z = (int) eyePosition.z;
                double value3 = value * value;
                int index = x - idx;
                int index2 = y - idx;
                int index3 = z - idx;
                int index4 = x + idx;
                int index5 = y + idx;
                int index6 = z + idx;
                CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
                final double[] doubleVal2Box = new double[]{ value2 };
                final BlockPos[] posBox = new BlockPos[]{ pos };
                BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
                    boolean flag;
                    label109: {
                        BlockState blockState = mutableBlockEntry.state;

                        BlockPos pos2 = mutableBlockEntry.pos;
                        double value4 = (double) pos2.getX() + 0.5 - vec.x;
                        double value5 = (double) pos2.getY() + 0.5 - vec.y;
                        double value6 = (double) pos2.getZ() + 0.5 - vec.z;
                        if (value4 * value4 + value5 * value5 + value6 * value6 <= value3) {
                            if (!blockState.isAir() && !entries.contains(blockState.getBlock())) {
                                DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos2);
                                if (dungeonRoom == null) {
                                    flag = false;
                                } else {
                                    DungeonRoom dungeonRoom2 = dungeonRoom;
                                    List list = (List) secondaryEntriesMap.get(dungeonRoom2.getData().getName());
                                    flag = ((list != null) && (list.contains(pos2)));
                                }
                            } else {
                                flag = false;
                            }
                            if (flag) {
                                flag = true;
                                break label109;
                            }
                        }
                        flag = false;
                    }
                    if (flag) {
                        BlockPos pos3 = mutableBlockEntry.pos;
                        double distance = eyePosition.distanceTo(WorldUtils.centerOf(pos3));
                        if (distance < doubleVal2Box[0]) {
                            doubleVal2Box[0] = distance;
                            posBox[0] = mutableBlockEntry.toImmutablePos();
                        }
                    }
                });
                value2 = doubleVal2Box[0];
                pos = posBox[0];
                if (pos != null) {
                    this.extractPendingQueue(pos);
                }
            }
        }
    }

    public static final boolean shouldBreakerReadySecondary() {
        return !INSTANCE.getDungeonBreakerNuker();
    }

    public static final boolean matchesBlockPos(BlockPos pos, BlockPos pos2, BlockState blockState) {
        return Objects.equals(pos2, pos);
    }

    public static final boolean matchesBlockPosSecondary(BlockPos pos, BlockPos pos2, BlockState blockState) {
        return Objects.equals(pos2, pos);
    }


    public static final class PositionState {

        public final BlockPos blockPos;

        public final int count;

        public final long timestamp;

        public final BlockPos getBlockPos() {
            return this.blockPos;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final int getCount() {
            return this.count;
        }

        public PositionState(BlockPos blockPos2, int count2, long timestamp2) {
            this.blockPos = blockPos2;
            this.count = count2;
            this.timestamp = timestamp2;
        }
    }
}
