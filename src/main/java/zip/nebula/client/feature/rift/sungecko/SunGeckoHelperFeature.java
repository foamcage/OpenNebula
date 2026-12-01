package zip.nebula.client.feature.rift.sungecko;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.graphics.ColorKt;
import java.util.Arrays;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import zip.nebula.client.feature.rift.SunGeckoMacroFeature;
public final class SunGeckoHelperFeature implements FeatureBase {

    public static final SunGeckoHelperFeature INSTANCE = new SunGeckoHelperFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory sunGeckoMacroCategory = ConfigManager.getOrCreateCategoryWithDefaults(RiftModule.INSTANCE.getConfigManager(), "Sun Gecko Macro", null, 2, null);

    public static final ToggleSetting showOverlaySetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Arena Overlay", "Highlights hazards, pickups, the Spirit Beam and the real Sun Gecko in the Time Chamber.", null, null, 24, null);

    public static SunGeckoArenaMap sunGeckoArenaMap;

    public static RemotePlayer remotePlayer;

    public static Vec3 targetPosition;

    public static List items = CollectionsKt.emptyList();

    public static Entity entity;

    public static List activeItems = CollectionsKt.emptyList();

    public static final Set TRACKED_SET = new LinkedHashSet();

    public static final Set ACTIVE_TRACKED_SET = TRACKED_SET;

    public static Long timestamp;

    public static boolean active;

    public static Long activeTimestamp;

    public static Vec3 activeTargetPosition;

    public static Long currentTimestamp;

    public static List currentItems = CollectionsKt.emptyList();

    public static Guardian guardian;

    public static Long primaryTimestamp;

    public static final HashMap cacheMap = new HashMap();

    public static boolean currentActive;

    public static boolean primaryActive;

    public static int counter;

    public static boolean secondaryActive;

    public static int activeCounter;

    public static final Regex MATCH_REGEX = new Regex("Sun Gecko used (.+)!");

    public static final Map ENTRIES_BY_KEY;

    public static final List ITEMS;

    public static final Color HIGHLIGHT_COLOR;

    public static final Color ACTIVE_HIGHLIGHT_COLOR;

    public static final Color CURRENT_HIGHLIGHT_COLOR;

    public static final Color PRIMARY_HIGHLIGHT_COLOR;

    public final Integer matchesGeckoMacro() {
        if (primaryTimestamp != null) {
            long val = primaryTimestamp;
            int idx = 100 + (ACTIVE_TRACKED_SET.contains(SunGeckoHelperFeature.GeckoModifier.COLLECTIVE) ? 4 * ACTIVE_TRACKED_SET.size() : 0);
            return (int) (val + (long) idx - MinecraftAccessor.getLevel().getGameTime());
        } else {
            return null;
        }
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
            String str;
            str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
            label125: if (counter > 0) {
                int idx = counter;
                counter = idx + -1;
                if (str.length() > 0) {
                    CharSequence text = str;
                    boolean flag;
                    label119: {
                        for (int i = 0; i < text.length(); i++) {
                            char ch = text.charAt(i);
                            if (ch != 9644) {
                                flag = false;
                                break label119;
                            }
                        }
                        flag = true;
                    }
                    if (flag) {
                        counter = 0;
                        break label125;
                    }
                }
                Iterable entries = SunGeckoHelperFeature.GeckoModifier.getEntries();
                Collection collection = TRACKED_SET;
                for (Object item : entries) {
                    SunGeckoHelperFeature.GeckoModifier geckoModifier = (SunGeckoHelperFeature.GeckoModifier) item;
                    String[] textArray = geckoModifier.getTextArray();
                    int index = 0;
                    int length = textArray.length;
                    boolean matched;
                    matched = false;
                    for (; index < length; index++) {
                        String text2 = textArray[index];
                        CharSequence text3 = text2;
                        if (str.contains(text3)) {
                            matched = true;
                            break;
                        }
                        }
                    if (matched) {
                        collection.add(item);
                    }
                }
            }
            if (str.contains("ACTIVE MODIFIERS!") && !str.contains(":")) {
                TRACKED_SET.clear();
                counter = 12;
            } else if (str.contains("SUN GECKO DOWN!") && !str.contains(":")) {
                active = true;
            } else if (str.startsWith("REVIVAL! Defeat the Sun Gecko once more")) {
                remotePlayer = null;
            } else if (str.contains("You picked up a Combo Multiplier buff")) {
                ClientLevel level = MinecraftAccessor.getLevel();
                primaryTimestamp = level != null ? level.getGameTime() : null;
            } else {
                MatchResult match = MATCH_REGEX.matchEntire(str);
                if (match != null) {
                    MatchResult match2 = match;
                    Long val;
                    if (Objects.equals(match2.getGroupValues().get(1), "Spirit Beam")) {
                        ClientLevel level2 = MinecraftAccessor.getLevel();
                        val = level2 != null ? level2.getGameTime() : null;
                    } else {
                        val = null;
                    }
                    timestamp = val;
                }
            }
        }
    }

    private boolean getShowOverlay() {
        return (Boolean) showOverlaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private void resetGeckoMacro() {
        this.updateGeckoMacroNow();
        TRACKED_SET.clear();
        counter = 0;
        primaryTimestamp = null;
        timestamp = null;
        active = false;
        activeTimestamp = null;
        activeTargetPosition = null;
        currentTimestamp = null;
    }


    public final Vec3 getActiveTargetPosition() {
        return activeTargetPosition;
    }

    @Subscribe
    private void onChanged(BlockUpdateEvent.Changed changed) {
        SunGeckoHelperFeature.TimedFloorTile timedFloorTile = null;
        if (sunGeckoArenaMap != null) {
            AABB cell = sunGeckoArenaMap.getCell();
            if (cell != null) {
                AABB bounds = cell;
                if (!bounds.inflate(1.0).contains(Vec3.atCenterOf(changed.getPos()))) {
                    return;
                }
                Integer intVal = (Integer) ENTRIES_BY_KEY.get(changed.getNewState().getBlock());
                SunGeckoHelperFeature.TimedFloorTile timedFloorTile2 = (SunGeckoHelperFeature.TimedFloorTile) cacheMap.get(changed.getPos());
                if (timedFloorTile2 == null && intVal == null) {
                    return;
                }
                if (intVal != null && !Objects.equals(changed.getNewState().getBlock(), timedFloorTile2 != null ? timedFloorTile2.getBlock() : null)) {
                    long val;
                    Map map;
                    BlockPos pos;
                    Block block;
                    label45: {
                        val = timedFloorTile2 != null ? timedFloorTile2.getLastTimestamp() : changed.getLevel().getGameTime() - (long) (intVal * 20);
                        map = cacheMap;
                        pos = changed.getPos().immutable();
                        if (timedFloorTile2 != null) {
                            block = timedFloorTile2.getBlock();
                            if (block != null) {
                                break label45;
                            }
                        }
                        block = changed.getOldState().getBlock();
                    }
                    timedFloorTile = new SunGeckoHelperFeature.TimedFloorTile(block, intVal, val);
                    SunGeckoHelperFeature.TimedFloorTile timedFloorTile3 = timedFloorTile;
                    map.put(pos, timedFloorTile3);
                } else {
                    cacheMap.remove(changed.getPos());
                }
                currentActive = true;
                return;
            }
        }
    }




    public final Vec3 getTargetPosition() {
        return targetPosition;
    }

    public static final SunGeckoHelperFeature.ArenaBuffOrb resolveArenaBuffOrb(ArmorStand armorStand) {
        Object obj = null;
        Component customName = armorStand.getCustomName();
        if (customName != null) {
            String text = customName.getString();
            if (text != null) {
                String str = NebulaRuntime.parseTextSecondary(text);
                if (str != null) {
                    String text2 = StringsKt.trim(str).toString();
                    if (text2 != null) {
                        String text3 = text2;
                        Iterable entries = SunGeckoHelperFeature.ArenaBuffType.getEntries();
                        Iterator it = entries.iterator();
                        obj = null;
                        while (it.hasNext()) {
                                Object item = it.next();
                                SunGeckoHelperFeature.ArenaBuffType arenaBuffType = (SunGeckoHelperFeature.ArenaBuffType) item;
                                if (!Objects.equals(arenaBuffType.getLabel(), text3)) {
                                    continue;
                                }
                                obj = item;
                                break;
                            }
                        SunGeckoHelperFeature.ArenaBuffType arenaBuffType2 = (SunGeckoHelperFeature.ArenaBuffType) obj;
                        SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb;
                        if ((SunGeckoHelperFeature.ArenaBuffType) obj != null) {
                            SunGeckoHelperFeature.ArenaBuffType arenaBuffType3 = arenaBuffType2;
                            arenaBuffOrb = new SunGeckoHelperFeature.ArenaBuffOrb(armorStand, arenaBuffType3);
                        } else {
                            arenaBuffOrb = null;
                        }
                        return arenaBuffOrb;
                    }
                }
            }
        }
        return null;
    }

    private void updateGeckoMacro() {
        Pair pair = null;
        AABB bounds;
        List list;
        RemotePlayer remotePlayer2;
        label122: {
            bounds = sunGeckoArenaMap.getCell().inflate(4.0);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            list = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(sequence, SunGeckoHelperFeature.RemotePlayerFilter.INSTANCE), ((kotlin.jvm.functions.Function1) remotePlayer -> SunGeckoHelperFeature.canRemotePlayer((RemotePlayer) remotePlayer))));
            if (remotePlayer != null) {
                RemotePlayer remotePlayer3 = remotePlayer;
                remotePlayer2 = MobHeadTextureUtil.matchesEntityAlt(remotePlayer3) && remotePlayer3.isAlive() ? remotePlayer3 : null;
                if (remotePlayer2 != null) {
                    break label122;
                }
            }
            Iterable iterable = list;
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
                remotePlayer2 = null;
            } else {
                Object obj = it.next();
                if (!it.hasNext()) {
                    remotePlayer2 = (RemotePlayer) obj;
                } else {
                    RemotePlayer remotePlayer4 = (RemotePlayer) obj;
                    int id = remotePlayer4.getId();
                    do {
                        Object item2 = it.next();
                        RemotePlayer remotePlayer5 = (RemotePlayer) item2;
                        int id2 = remotePlayer5.getId();
                        if (id > id2) {
                            obj = item2;
                            id = id2;
                        }
                    } while (it.hasNext());
                    remotePlayer2 = (RemotePlayer) obj;
                }
            }
        }
        remotePlayer = remotePlayer2;
        if (targetPosition == null) {
            targetPosition = remotePlayer != null ? remotePlayer.position() : null;
        }
        Iterable iterable2 = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable2) {
            RemotePlayer remotePlayer6 = (RemotePlayer) item;
            if (remotePlayer6 != remotePlayer) {
                list2.add(item);
            }
        }
        currentItems = (List) list2;
        Sequence sequence2 = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        items = SequencesKt.toList(SequencesKt.mapNotNull(SequencesKt.filter(sequence2, SunGeckoHelperFeature.ArmorStandFilter.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> SunGeckoHelperFeature.resolveArenaBuffOrb((ArmorStand) armorStand))));
        Sequence sequence3 = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Iterator it2 = SequencesKt.filter(sequence3, SunGeckoHelperFeature.GuardianFilter.INSTANCE).iterator();
        pair = null;
        while (it2.hasNext()) {
                Guardian guardian2 = (Guardian) it2.next();
                LivingEntity activeAttackTarget = guardian2.getActiveAttackTarget();
                Pair pair2;
                if (activeAttackTarget != null) {
                    LivingEntity livingEntity = activeAttackTarget;
                    pair2 = TuplesKt.to(guardian2, livingEntity);
                } else {
                    pair2 = null;
                }
                Pair pair3 = pair2;
                if (pair3 == null) {
                    continue;
                }
                pair = pair3;
                break;
            }
        Pair pair4 = pair;
        guardian = pair4 != null ? (Guardian) pair4.getFirst() : null;
        entity = pair4 != null ? (LivingEntity) pair4.getSecond() : null;
    }

    public static final HashMap getCacheMap() {
        return cacheMap;
    }

    public final Set getACTIVE_TRACKED_SET() {
        return ACTIVE_TRACKED_SET;
    }

    @Subscribe
    private void onTitle(OverlayTitleEvent.Title title) {
        if (this.isGeckoMacro() && title.getText().getString().contains("COMBO EXPIRED")) {
            primaryTimestamp = null;
        }
    }


    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.resetGeckoMacro();
        secondaryActive = false;
    }

    public final Long getTimestamp() {
        return timestamp;
    }

    public final boolean isGeckoMacro() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT && Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Time Chamber");
    }

    public final RemotePlayer getRemotePlayer() {
        return remotePlayer;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return sunGeckoMacroCategory;
    }





    public final Long getCurrentTimestamp() {
        return currentTimestamp;
    }







    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        if (sunGeckoArenaMap != null) {
            AABB cell = sunGeckoArenaMap.getCell();
            if (cell != null) {
                AABB bounds = cell;
                if (this.getShowOverlay() && this.isGeckoMacro()) {
                    WorldRender3D.handleWorldRenderAlt(WorldRender3D.INSTANCE, render3DEvent, bounds, HIGHLIGHT_COLOR, 0.0, false, 12, null);
                    for (SunGeckoHelperFeature.HazardZoneBox hazardZoneBox : ((Iterable<SunGeckoHelperFeature.HazardZoneBox>)(activeItems))) {
                        Color color = (Color) ITEMS.get(hazardZoneBox.getCounter());
                        AABB regionBounds = hazardZoneBox.getRegionBounds();
                        WorldRender3D.handleWorldRenderAlt(WorldRender3D.INSTANCE, render3DEvent, regionBounds, ColorUtil.withAlpha(color, 200), 2.0, false, 8, null);
                        WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(regionBounds.minX, regionBounds.minY + 1.0, regionBounds.minZ, regionBounds.maxX, regionBounds.minY + 1.06, regionBounds.maxZ), ColorUtil.withAlpha(color, 70), false, 4, null);
                    }
                    if (remotePlayer != null) {
                        RemotePlayer remotePlayer2 = remotePlayer;
                        WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, MobHeadTextureUtil.resolveBoundsForEntity(remotePlayer2, render3DEvent.getTickDelta()), ColorUtil.withAlpha(ACTIVE_HIGHLIGHT_COLOR, 50), ACTIVE_HIGHLIGHT_COLOR, 2.0, false, false, 48, null);
                    }
                    Iterable iterable = currentItems;
                    for (Object item : iterable) {
                        RemotePlayer remotePlayer3 = (RemotePlayer) item;
                        WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, MobHeadTextureUtil.resolveBoundsForEntity(remotePlayer3, render3DEvent.getTickDelta()), ColorUtil.withAlpha(CURRENT_HIGHLIGHT_COLOR, 40), CURRENT_HIGHLIGHT_COLOR, 1.5, false, false, 48, null);
                    }
                    iterable = items;
                    for (Object item2 : iterable) {
                        SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb = (SunGeckoHelperFeature.ArenaBuffOrb) item2;
                        WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, MobHeadTextureUtil.resolveBoundsForEntity(arenaBuffOrb.getArmorStand(), render3DEvent.getTickDelta()).inflate(0.4), ColorUtil.withAlpha(arenaBuffOrb.getArenaBuffType().getColor(), 40), arenaBuffOrb.getArenaBuffType().getColor(), 1.5, false, false, 48, null);
                    }
                    if (guardian == null) {
                        return;
                    }
                    Guardian guardian2 = guardian;
                    if (entity == null) {
                        return;
                    }
                    Entity entity2 = entity;
                    WorldRender3D.INSTANCE.handleRenderDEventExtra(render3DEvent, MobHeadTextureUtil.resolveVecForEntity(guardian2, render3DEvent.getTickDelta()), MobHeadTextureUtil.resolveVecForEntity(entity2, render3DEvent.getTickDelta()), PRIMARY_HIGHLIGHT_COLOR, 3.0, false);
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, MobHeadTextureUtil.resolveBoundsForEntity(entity2, render3DEvent.getTickDelta()).inflate(0.3), ColorUtil.withAlpha(PRIMARY_HIGHLIGHT_COLOR, 50), PRIMARY_HIGHLIGHT_COLOR, 2.0, false, false, 48, null);
                    return;
                }
                return;
            }
        }
    }

    public final List getActiveItems() {
        return activeItems;
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        if (secondaryActive && !this.isGeckoMacro()) {
            this.resetGeckoMacro();
        }
        secondaryActive = this.isGeckoMacro();
        if (this.isGeckoMacro()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                SunGeckoArenaMap sunGeckoArenaMap2;
                if (sunGeckoArenaMap != null) {
                    SunGeckoArenaMap sunGeckoArenaMap3 = sunGeckoArenaMap;
                    sunGeckoArenaMap2 = sunGeckoArenaMap3.getCell().contains(player2.position()) ? sunGeckoArenaMap3 : null;
                } else {
                    sunGeckoArenaMap2 = null;
                }
                SunGeckoArenaMap sunGeckoArenaMap4 = sunGeckoArenaMap2;
                if (sunGeckoArenaMap4 == null) {
                    if (sunGeckoArenaMap != null) {
                        this.updateGeckoMacroNow();
                    }
                    if (!active) {
                        activeCounter += -1;
                        if (activeCounter <= 0) {
                            activeCounter = 10;
                            SunGeckoArenaMap.Companion COMPANION = SunGeckoArenaMap.COMPANION;
                            ClientLevel level = MinecraftAccessor.getLevel();
                            if (level == null) {
                                return;
                            }
                            sunGeckoArenaMap = COMPANION.resolveSunGeckoArenaMap(level, player2);
                            return;
                        }
                    }
                } else {
                    this.updateGeckoMacro();
                    boolean flag = entity != null;
                    if (currentActive || flag != primaryActive) {
                        currentActive = false;
                        primaryActive = flag;
                        activeItems = this.collectItems();
                    }
                }
            }
        }
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(SunGeckoHelperFeature.class, "showOverlay", "getShowOverlay()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        List[] lists = new List[3];
        ColorCollection DYED_TERRACOTTA = Blocks.DYED_TERRACOTTA;
        byte byteVal = 0;
        Block[] blocks = new Block[] { (Block) DYED_TERRACOTTA.green(), (Block) DYED_TERRACOTTA.lime(), (Block) DYED_TERRACOTTA.yellow(), (Block) DYED_TERRACOTTA.orange(), (Block) DYED_TERRACOTTA.red() };
        List list = CollectionsKt.listOf(blocks);
        lists[byteVal] = list;
        DYED_TERRACOTTA = Blocks.CARPET;
        byteVal = 1;
        blocks = new Block[] { (Block) DYED_TERRACOTTA.green(), (Block) DYED_TERRACOTTA.lime(), (Block) DYED_TERRACOTTA.yellow(), (Block) DYED_TERRACOTTA.orange(), (Block) DYED_TERRACOTTA.red() };
        list = CollectionsKt.listOf(blocks);
        lists[byteVal] = list;
        Block[] blocks2 = new Block[] { Blocks.SPRUCE_SLAB, Blocks.OAK_SLAB, Blocks.RED_SANDSTONE_SLAB, Blocks.ACACIA_SLAB, Blocks.BRICK_SLAB };
        lists[2] = CollectionsKt.listOf(blocks2);
        Iterable iterable = CollectionsKt.listOf(lists);
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            List list3 = (List) item;
            Iterable iterable2 = CollectionsKt.withIndex(list3);
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            for (Object item2 : iterable2) {
                IndexedValue indexed = (IndexedValue) item2;
                int idx = indexed.component1();
                Block block = (Block) indexed.component2();
                list4.add(TuplesKt.to(block, idx));
            }
            Iterable iterable3 = (List) list4;
            CollectionsKt.addAll(list2, iterable3);
        }
        ENTRIES_BY_KEY = MapsKt.toMap((List) list2);
        Color[] colors = new Color[] { new Color(70, 220, 90), new Color(160, 235, 60), new Color(245, 220, 60), new Color(245, 150, 40), new Color(235, 60, 50) };
        ITEMS = CollectionsKt.listOf(colors);
        HIGHLIGHT_COLOR = new Color(255, 255, 255, 90);
        ACTIVE_HIGHLIGHT_COLOR = new Color(80, 230, 120);
        CURRENT_HIGHLIGHT_COLOR = new Color(240, 70, 70);
        PRIMARY_HIGHLIGHT_COLOR = new Color(220, 90, 255);
    }

    private List collectItems() {
        double maxY = sunGeckoArenaMap.getCell().maxY;
        List list = new ArrayList();
        HashSet set = new HashSet();
        for (BlockPos pos : ((Iterable<BlockPos>)(cacheMap.keySet()))) {
            if (set.add(pos)) {
                BlockPos[] posArr = new BlockPos[] { pos };
                List list2 = CollectionsKt.mutableListOf(posArr);
                int idx = 0;
                while (idx < list2.size()) {
                    BlockPos pos2 = (BlockPos) list2.get(idx++);
                    long lastTimestamp = ((SunGeckoHelperFeature.TimedFloorTile) MapsKt.getValue(cacheMap, pos2)).getLastTimestamp();
                    for (int i = -1; i < 2; i++) {
                        for (int j = -1; j < 2; j++) {
                            for (int k = -1; k < 2; k++) {
                                BlockPos pos3 = pos2.offset(i, j, k);
                                SunGeckoHelperFeature.TimedFloorTile timedFloorTile = (SunGeckoHelperFeature.TimedFloorTile) cacheMap.get(pos3);
                                if (timedFloorTile != null) {
                                    SunGeckoHelperFeature.TimedFloorTile timedFloorTile2 = timedFloorTile;
                                    if (Math.abs(timedFloorTile2.getLastTimestamp() - lastTimestamp) <= 2L && set.add(pos3)) {
                                        list2.add(pos3);
                                    }
                                }
                            }
                        }
                    }
                }
                if (list2.size() >= 120) {
                    Iterable iterable = list2;
                    Iterable entries = GroupingKt.eachCount(new SunGeckoHelperFeature.ArenaCellGrouping(iterable)).entrySet();
                    Iterator it = entries.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    Object obj = it.next();
                    Object item;
                    if (!it.hasNext()) {
                        item = obj;
                    } else {
                        Entry entry = (Entry) obj;
                        int index = ((Number) entry.getValue()).intValue();
                        do {
                            Object item2 = it.next();
                            Entry entry2 = (Entry) item2;
                            int index2 = ((Number) entry2.getValue()).intValue();
                            if (index < index2) {
                                obj = item2;
                                index = index2;
                            }
                        } while (it.hasNext());
                        item = obj;
                    }
                    int index3 = ((Number) ((Entry) item).getKey()).intValue();
                    double value = 0.8 + (primaryActive ? 0.0 : 2.5);
                    AABB bounds = AABB.of((BoundingBox) BoundingBox.encapsulatingPositions(list2).get());
                    obj = new AABB(bounds.minX - value, bounds.minY, bounds.minZ - value, bounds.maxX + value, maxY, bounds.maxZ + value);
                    Iterable iterable2 = list2;
                    Iterator it2 = iterable2.iterator();
                    if (!it2.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    BlockPos pos4 = (BlockPos) it2.next();
                    long lastTimestamp2 = ((SunGeckoHelperFeature.TimedFloorTile) MapsKt.getValue(cacheMap, pos4)).getLastTimestamp();
                    while (it2.hasNext()) {
                        BlockPos pos5 = (BlockPos) it2.next();
                        long lastTimestamp3 = ((SunGeckoHelperFeature.TimedFloorTile) MapsKt.getValue(cacheMap, pos5)).getLastTimestamp();
                        if (lastTimestamp2 > lastTimestamp3) {
                            lastTimestamp2 = lastTimestamp3;
                        }
                    }
                    long val = lastTimestamp2 + (long) 98;
                    list.add(new SunGeckoHelperFeature.HazardZoneBox((AABB) obj, index3, val));
                }
            }
        }
        return list;
    }

    @Subscribe
    private void onPre(PacketProcessEvent.Pre pre) {
        Packet packet = pre.getPacket();
        switch ((Object) (packet)) {
           case ClientboundHurtAnimationPacket _ -> {
      RemotePlayer remotePlayer2 = remotePlayer;
      if ((remotePlayer2 != null) && (((ClientboundHurtAnimationPacket) packet).id() == remotePlayer2.getId())) {
                    ClientLevel level = MinecraftAccessor.getLevel();
                    primaryTimestamp = level != null ? level.getGameTime() : null;
                }
           }
           case ClientboundPlayerPositionPacket _ -> {
      ClientLevel level2 = MinecraftAccessor.getLevel();
      activeTimestamp = level2 != null ? level2.getGameTime() : null;
           }
           case ClientboundSetEntityMotionPacket _ -> {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if ((player != null) && (((ClientboundSetEntityMotionPacket) packet).id() == player.getId())) {
                    activeTargetPosition = ((ClientboundSetEntityMotionPacket) packet).movement();
                    ClientLevel level3 = MinecraftAccessor.getLevel();
                    currentTimestamp = level3 != null ? level3.getGameTime() : null;
                }
           }
           case null, default -> {}
        }
    }

    public static final boolean canRemotePlayer(RemotePlayer remotePlayer2) {
        return MobHeadTextureUtil.matchesPlayerSecondary(remotePlayer2) && remotePlayer2.isAlive() && Objects.equals(remotePlayer2.getGameProfile().name(), "Sun Gecko") && sunGeckoArenaMap.resolveBlockPosAlt(remotePlayer2.position()) != null;
    }

    public final List getItems() {
        return items;
    }

    public final SunGeckoArenaMap getSunGeckoArenaMap() {
        return sunGeckoArenaMap;
    }

    private void updateGeckoMacroNow() {
        sunGeckoArenaMap = null;
        remotePlayer = null;
        targetPosition = null;
        currentItems = CollectionsKt.emptyList();
        items = CollectionsKt.emptyList();
        guardian = null;
        entity = null;
        activeItems = CollectionsKt.emptyList();
        cacheMap.clear();
        currentActive = false;
        primaryActive = false;
        activeCounter = 0;
    }

    public final boolean isActive() {
        return active;
    }

    public final List collectItems(BlockPos pos) {
        if (sunGeckoArenaMap != null) {
            SunGeckoArenaMap sunGeckoArenaMap2 = sunGeckoArenaMap;
            SunGeckoArenaMap sunGeckoArenaMap3 = sunGeckoArenaMap2.canBlockPos(pos) ? sunGeckoArenaMap2 : null;
            if (sunGeckoArenaMap3 != null) {
                Vec3 vec = sunGeckoArenaMap3.resolvePosition(pos);
                if (vec != null) {
                    Vec3 vec2 = vec;
                    Iterable iterable = activeItems;
                    Collection list = new ArrayList();
                    for (Object item : iterable) {
                        SunGeckoHelperFeature.HazardZoneBox hazardZoneBox = (SunGeckoHelperFeature.HazardZoneBox) item;
                        if (hazardZoneBox.getRegionBounds().contains(vec2)) {
                            list.add(item);
                        }
                    }
                    return (List) list;
                }
            }
        }
        return CollectionsKt.emptyList();
    }

    public final Entity getEntity() {
        return entity;
    }

    public final Long getActiveTimestamp() {
        return activeTimestamp;
    }

    public final boolean hasBlockPos(BlockPos pos) {
        if (sunGeckoArenaMap != null) {
            SunGeckoArenaMap sunGeckoArenaMap2 = sunGeckoArenaMap;
            SunGeckoArenaMap sunGeckoArenaMap3 = sunGeckoArenaMap2.canBlockPos(pos) ? sunGeckoArenaMap2 : null;
            if (sunGeckoArenaMap3 != null) {
                Vec3 vec = sunGeckoArenaMap3.resolvePosition(pos);
                if (vec != null) {
                    Vec3 vec2 = vec;
                    Iterable iterable = items;
                    boolean flag;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        flag = false;
                    } else {
                        Iterator it = iterable.iterator();
                        flag = false;
                        while (it.hasNext()) {
                            Object obj = it.next();
                            SunGeckoHelperFeature.ArenaBuffOrb arenaBuffOrb = (SunGeckoHelperFeature.ArenaBuffOrb) obj;
                            if (arenaBuffOrb.getArenaBuffType() == SunGeckoHelperFeature.ArenaBuffType.TRAP && Math.abs(arenaBuffOrb.getArmorStand().getY() - vec2.y) < 1.0 && WorldUtils.horizontalDistance(arenaBuffOrb.getArmorStand().position(), vec2) < 2.5) {
                                flag = true;
                                break;
                            }
                        }
                    }
                    return flag;
                }
            }
        }
        return false;
    }


    public static enum GeckoModifier {

        REVIVAL(new String[] { "Revival" }),
        COMBO_MANIC(new String[] { "Combo Manic", "Combo Maniac" }),
        TIME_SLICED(new String[] { "Time Sliced" }),
        BUFFANTICS(new String[] { "Buffantics" }),
        COLLECTIVE(new String[] { "Collective" }),
        BRAND_NEW_DANCE(new String[] { "Brand New Dance" }),
        CULMINATION(new String[] { "Culmination" });

        public final String[] textArray;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries getEntries() {
            return ENTRIES;
        }


        private GeckoModifier(String... textArray2) {
            this.textArray = textArray2;
        }


        public final String[] getTextArray() {
            return this.textArray;
        }
    }

    public static final class ArenaBuffOrb {

        public final ArmorStand armorStand;

        public final SunGeckoHelperFeature.ArenaBuffType arenaBuffType;


        public final ArmorStand getArmorStand() {
            return this.armorStand;
        }

        public ArenaBuffOrb(ArmorStand armorStand2, SunGeckoHelperFeature.ArenaBuffType arenaBuffType2) {
            this.armorStand = armorStand2;
            this.arenaBuffType = arenaBuffType2;
        }

        public final SunGeckoHelperFeature.ArenaBuffType getArenaBuffType() {
            return this.arenaBuffType;
        }
    }

    public static final class ArenaCellGrouping implements Grouping {

        public final Iterable iterable;

        public ArenaCellGrouping(Iterable iterable2) {
            this.iterable = iterable2;
        }

        @Override
        public Iterator sourceIterator() {
            return this.iterable.iterator();
        }

        @Override
        public Object keyOf(Object obj) {
            BlockPos pos = (BlockPos) obj;
            return ((SunGeckoHelperFeature.TimedFloorTile) MapsKt.getValue(SunGeckoHelperFeature.getCacheMap(), pos)).getCounter();
        }
    }

    public static final class TimedFloorTile {

        public final Block block;

        public final int counter;

        public final long lastTimestamp;

        public TimedFloorTile(Block block2, int counter2, long lastTimestamp2) {
            this.block = block2;
            this.counter = counter2;
            this.lastTimestamp = lastTimestamp2;
        }

        public final Block getBlock() {
            return this.block;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final long getLastTimestamp() {
            return this.lastTimestamp;
        }
    }

    public static final class GuardianFilter implements Function1 {

        public static final SunGeckoHelperFeature.GuardianFilter INSTANCE = new SunGeckoHelperFeature.GuardianFilter();

        public final Boolean canGuardianFilter(Object obj) {
            return obj instanceof Guardian;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canGuardianFilter(obj);
        }
    }

    public static final class ArmorStandFilter implements Function1 {

        public static final SunGeckoHelperFeature.ArmorStandFilter INSTANCE = new SunGeckoHelperFeature.ArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }

    public static final class RemotePlayerFilter implements Function1 {

        public static final SunGeckoHelperFeature.RemotePlayerFilter INSTANCE = new SunGeckoHelperFeature.RemotePlayerFilter();

        public final Boolean canPlayerFilter(Object obj) {
            return obj instanceof RemotePlayer;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canPlayerFilter(obj);
        }
    }

    public static final class HazardZoneBox {

        public final AABB regionBounds;

        public final int counter;

        public final long lastTimestamp;


        public HazardZoneBox(AABB regionBounds2, int counter2, long lastTimestamp2) {
            this.regionBounds = regionBounds2;
            this.counter = counter2;
            this.lastTimestamp = lastTimestamp2;
        }

        public final AABB getRegionBounds() {
            return this.regionBounds;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final long getLastTimestamp() {
            return this.lastTimestamp;
        }
    }

    public static enum ArenaBuffType {

        TRAP("Instant Damage", new Color(240, 70, 70)), COMBO("Combo Buff", new Color(80, 230, 120)), SPEED("Speed Buff", new Color(255, 210, 70)), HEAL("Heal Buff", new Color(255, 130, 200));

        public final String label;

        public final Color color;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        private ArenaBuffType(String label2, Color color2) {
            this.label = label2;
            this.color = color2;
        }

        public final String getLabel() {
            return this.label;
        }

        public final Color getColor() {
            return this.color;
        }

        public static EnumEntries getEntries() {
            return ENTRIES;
        }

    }

   public final static class SunGeckoHudSingletons {
      public static final SunGeckoHelperFeature.SunGeckoHudSingletons INSTANCE = new SunGeckoHelperFeature.SunGeckoHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(1346488251, false, ((kotlin.jvm.functions.Function2) (composer, number) -> SunGeckoHelperFeature.SunGeckoHudSingletons.renderGeckoHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderGeckoHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            SunGeckoHudOverlay.renderSunGecko(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }

    public static final class SunGeckoHudOverlay {
       public static final long LAST_TIMESTAMP = ColorKt.Color(4294947131L);

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderSunGecko(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(-589389791);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             MacroStatsTracker.NamedEntry killsStat = SunGeckoMacroFeature.INSTANCE.getKillsStat();
             MacroHudComponents.renderSection(
                SunGeckoMacroFeature.INSTANCE.getMacroName(),
                "sunflower_front.png",
                null,
                SunGeckoMacroFeature.INSTANCE.getLeavingThe(),
                LAST_TIMESTAMP,
                null,
                null,
                0.0F,
                false,
                false,
                ComposableLambdaKt.rememberComposableLambda(1071194624, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> SunGeckoHudOverlay.renderSunGecko(killsStat, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                composer2,
                24624,
                6,
                996
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SunGeckoHudOverlay.renderSunGecko(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderSunGecko(MacroStatsTracker.NamedEntry namedEntry, ColumnScope columnScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             String str = "%,.0f";
             Object[] objs = new Object[]{namedEntry.getDistancePrimary()};
             MacroHudComponents.renderSection("Kills / HR", String.format(str, objs), 0L, composer, 6, 4);
             HudStat[] hudStats = new HudStat[3];
             String text = "%,d";
             Object[] objs2 = new Object[]{(int)namedEntry.getDistance()};
             hudStats[0] = new HudStat("Kills", String.format(text, objs2));
             String text2 = "%,.0f";
             objs2 = new Object[]{SunGeckoMacroFeature.INSTANCE.getEssenceStat().getDistancePrimary()};
             hudStats[1] = new HudStat("Essence / HR", String.format(text2, objs2));
             hudStats[2] = new HudStat("Average Kill", SunGeckoMacroFeature.INSTANCE.getText());
             List list = CollectionsKt.listOf(hudStats);
             HudStat[] hudStats2 = new HudStat[]{MacroHudComponents.createSessionTime(SunGeckoMacroFeature.INSTANCE.getSessionStats()), null, null};
             String text3 = "%,d";
             objs2 = new Object[]{(int)SunGeckoMacroFeature.INSTANCE.getFailsStat().getDistance()};
             hudStats2[1] = new HudStat("Fails", String.format(text3, objs2));
             hudStats2[2] = MacroHudComponents.resolveTarget();
             MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOfNotNull(hudStats2), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
          } else {
             composer.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       public static final Unit renderSunGecko(int idx, Composer composer, int changed) {
          renderSunGecko(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }
    }
}
