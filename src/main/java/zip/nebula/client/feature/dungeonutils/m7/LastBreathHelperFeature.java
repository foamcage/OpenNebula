package zip.nebula.client.feature.dungeonutils.m7;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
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
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.puzzle.M7DragonCoordinates;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
public final class LastBreathHelperFeature implements FeatureBase {

    public static final LastBreathHelperFeature INSTANCE = new LastBreathHelperFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory lastBreathHelperCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Last Breath Helper", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Last Breath Helper", null, null, null, 28, null);

    public static final ToggleSetting semiAutoSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Semi Auto", "Releases and redraws Last Breath in F7/M7 boss regions while you hold the use key.", ((kotlin.jvm.functions.Function0) LastBreathHelperFeature::shouldBreathReadyFallback), null, 16, null);

    public static final ToggleSetting readySoundSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Charge Ready Sound", null, ((kotlin.jvm.functions.Function0) LastBreathHelperFeature::shouldBreathReadyExtended), null, 20, null);

    public static final ToggleSetting progressSoundSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Charge Progress Sounds", null, ((kotlin.jvm.functions.Function0) LastBreathHelperFeature::shouldBreathReadySecondary), null, 20, null);

    public static final SliderSetting generalTicksSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 8, "Dungeon Charge Ticks", "Charge ticks for sound feedback in dungeons outside the boss regions below. 0 disables it.", 0, 20, 0, null, ((kotlin.jvm.functions.Function0) LastBreathHelperFeature::shouldBreathReadyAuxiliary), null, 352, null);

    public static final List items;

    public static final Map entries;

    public static final LastBreathHelperFeature.StateSnapshot entry;

    public static Long timestamp;

    public static boolean active;

    public static Integer count;

    public static boolean secondaryActive;

    public static long secondaryTimestamp;

    public static long altTimestamp;

    public static final Map secondaryEntries;

    @Subscribe(priority = -100)
    private void onPost(PacketProcessEvent.Post post) {
        label65: {
            Packet packet = post.getPacket();
            switch ((Object) (packet)) {
               case ClientboundBlockChangedAckPacket _ -> {
      if (entry.getCount() == null) {
                        return;
                    }
      if (!this.shouldBreathReady()) {
                        this.updateEntry("guard changed before acknowledgement");
                        return;
                    }
      if (entry.shouldCount(((ClientboundBlockChangedAckPacket) packet).sequence(), ServerTickTracker.INSTANCE.getTotalServerTicks())) {
                        int idx = ((ClientboundBlockChangedAckPacket) packet).sequence();
                        long totalServerTicks = ServerTickTracker.INSTANCE.getTotalServerTicks();
                        int index = idx;
                        NebulaChatLogger.logText("LastBreath", "Charge acknowledged sequence=" + index + " serverTick=" + totalServerTicks);
                    } else {
                        int index2 = ((ClientboundBlockChangedAckPacket) packet).sequence();
                        Long timestamp2 = entry.getTimestamp();
                        Integer count2 = entry.getCount();
                        int index3 = index2;
                        this.recordSecondaryEntries("ack", "Ignored sequence=" + index3 + "; expected=" + count2 + ", started=" + timestamp2);
                    }
               }
               case ClientboundPingPacket _ -> {
      if (entry.getTimestamp() == null) {
                        return;
                    }
      if (!this.shouldBreathReady()) {
                        break label65;
                    }
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (!(player != null) || (!player.isUsingItem())) {
                        break label65;
                    }
      long val = ServerTickTracker.INSTANCE.getTotalServerTicks() - entry.getTimestamp();
      if (this.getProgressSound() && val != secondaryTimestamp) {
                        secondaryTimestamp = val;
                        player = MinecraftAccessor.getPlayer();
                        if (player != null) {
                            player.playSound((SoundEvent) SoundEvents.NOTE_BLOCK_PLING.value(), 0.3F, RangesKt.coerceAtMost(0.5F + (float) val / (float) this.resolveCount(), 2.0F));
                        }
                    }
      if (entry.shouldTimestamp(ServerTickTracker.INSTANCE.getTotalServerTicks(), this.resolveCount())) {
                        this.updateTimestamp(val);
                    }
               }
               case null, default -> {}
            }
            return;
        }
        this.updateEntry("charge interrupted");
    }


    private void updateEntry(String str) {
        Integer count2 = entry.getCount();
        Long val = timestamp;
        Integer intVal = count2;
        NebulaChatLogger.logText("LastBreath", "Reset: " + str + " sequence=" + intVal + " redraw=" + val);
        entry.updateCount();
        timestamp = null;
        count = null;
        if (active) {
            MinecraftAccessor.getInstance().options.keyUse.setDown(MinecraftAccessor.getInstance().gui.screen() == null && InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyUse));
        }
        active = false;
    }

    private boolean shouldBreathReady() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        String str;
        if (!this.getEnabled()) {
            str = "disabled";
        } else if (!DungeonBossPhaseTracker.INSTANCE.isActive()) {
            str = "outside dungeons";
        } else if (MinecraftAccessor.getInstance().gui.screen() != null) {
            str = "screen open";
        } else {
            label100: {
                if (player != null && player.isAlive()) {
                    Iterable values = DungeonScannerFeature.INSTANCE.getEntriesMap().values();
                    boolean flag;
                    if (values instanceof Collection && ((Collection) values).isEmpty()) {
                        flag = false;
                    } else {
                        Iterator it = values.iterator();
                        flag = false;
                        while (it.hasNext()) {
                            Object obj = it.next();
                            DungeonPlayer dungeonPlayer = (DungeonPlayer) obj;
                            if (dungeonPlayer.isExtraEnabled() && dungeonPlayer.isFallbackEnabled()) {
                                flag = true;
                                break;
                            }
                        }
                    }
                    if (!flag) {
                        String[] strs = new String[] { "LAST_BREATH", "STARRED_LAST_BREATH" };
                        if (!SetsKt.setOf(strs).contains(SkyBlockItemUtils.resolveText(player.getMainHandItem()))) {
                            str = "not holding Last Breath";
                        } else {
                            label117: {
                                if (entry.getCount() != null || active) {
                                    Integer intVal = count;
                                    int selectedSlot = player.getInventory().getSelectedSlot();
                                    if (intVal == null) {
                                        break label117;
                                    }
                                    if (intVal != selectedSlot) {
                                        break label117;
                                    }
                                }
                                str = !InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyUse) ? "use key released" : (this.resolveCount() == 0 ? "region disabled/outside region" : "ready");
                                break label100;
                            }
                            str = "selected slot changed";
                        }
                        break label100;
                    }
                }
                str = "player unavailable/dead";
            }
        }
        String text = str;
        if (this.getEnabled() || entry.getCount() != null || active) {
            this.recordSecondaryEntries("guard", text);
        }
        return Objects.equals(text, "ready");
    }

    private void recordSecondaryEntries(String str, String str2) {
        if (!Objects.equals(secondaryEntries.put(str, str2), str2)) {
            NebulaChatLogger.logText("LastBreath/" + str, str2);
        }
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        long val = altTimestamp;
        altTimestamp = val + 1L;
        if (!this.shouldBreathReady()) {
            if (!InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyUse)) {
                secondaryActive = false;
            }
            if (entry.getCount() != null || active || timestamp != null) {
                this.updateEntry("tick guard");
            }
        } else if (entry.getCount() != null && entry.getTimestamp() == null && altTimestamp - entry.getSecondaryTimestamp() >= 20L) {
            this.updateEntry("acknowledgement missing after 20 client ticks; leaving manual charge intact");
        } else if (timestamp != null) {
            val = timestamp;
            if (this.getSemiAuto()) {
                Integer intVal = this.resolveCountSecondary();
                if ((intVal != null ? intVal : 0) > 0) {
                    if (altTimestamp < val) {
                        return;
                    }
                    timestamp = null;
                    active = false;
                    MinecraftAccessor.getInstance().options.keyUse.setDown(true);
                    InteractionResult interactionResult = PlayerInteractionUtil.useItemDefault(null, 1, null);
                    long val2 = altTimestamp;
                    NebulaChatLogger.logText("LastBreath", "Redraw requested clientTick=" + val2 + " result=" + interactionResult);
                    return;
                }
            }
            this.updateEntry("left semi-auto region");
        }
    }


    public static final boolean shouldBreathReadySecondary() {
        return !INSTANCE.getEnabled();
    }



    private boolean getSemiAuto() {
        return (Boolean) semiAutoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public static final boolean shouldBreathReadyAlt() {
        return !INSTANCE.getEnabled();
    }

    private boolean getReadySound() {
        return (Boolean) readySoundSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private Number getGeneralTicks() {
        return (Number) generalTicksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private boolean getProgressSound() {
        return (Boolean) progressSoundSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public static final boolean shouldBreathReadyFallback() {
        return !INSTANCE.getEnabled();
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }


    private int resolveCount() {
        Integer intVal = this.resolveCountSecondary();
        return intVal != null ? intVal : this.getGeneralTicks().intValue();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return lastBreathHelperCategory;
    }











    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(LastBreathHelperFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(LastBreathHelperFeature.class, "semiAuto", "getSemiAuto()Z", 0), new PropertyReference1Impl(LastBreathHelperFeature.class, "readySound", "getReadySound()Z", 0), new PropertyReference1Impl(LastBreathHelperFeature.class, "progressSound", "getProgressSound()Z", 0), new PropertyReference1Impl(LastBreathHelperFeature.class, "generalTicks", "getGeneralTicks()Ljava/lang/Number;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        Iterable intRange = new IntRange(1, 4);
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
        Iterator it = intRange.iterator();
        while (it.hasNext()) {
            int idx = ((IntIterator) it).nextInt();
            list.add(FeatureBase.numberSettingWithDefaults(INSTANCE, 8, "P" + idx + " Charge Ticks", "0 disables this phase.", 0, 20, 0, null, ((kotlin.jvm.functions.Function0) LastBreathHelperFeature::shouldBreathReadyExtra), null, 352, null));
        }
        items = (List) list;
        Iterable entries2 = M7DragonType.getEntries();
        LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries2, 10)), 16));
        Map map2 = map;
        for (Object item : entries2) {
            M7DragonType m7DragonType = (M7DragonType) item;
            SliderSetting sliderSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 8, m7DragonType.getLabel() + " Charge Ticks", "0 disables this region.", 0, 20, 0, null, ((kotlin.jvm.functions.Function0) LastBreathHelperFeature::shouldBreathReadyAlt), null, 352, null);
            map2.put(item, sliderSetting);
        }
        entries = map2;
        entry = new LastBreathHelperFeature.StateSnapshot();
        secondaryTimestamp = -1L;
        secondaryEntries = new LinkedHashMap();
    }

    public static final boolean shouldBreathReadyExtra() {
        return !INSTANCE.getEnabled();
    }

    private Integer resolveCountSecondary() {
        if (DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) {
            Object secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
            int idx = 7;
            if (secondaryUi != null && ((Integer) secondaryUi) == idx) {
                secondaryUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
                if (secondaryUi != null) {
                    idx = ((Integer) secondaryUi);
                    if ((1 <= idx) && (idx < 5)) {
                        return ((Number) ((SliderSetting) items.get(idx - 1)).getValue()).intValue();
                    }
                    if (idx == 5 && Objects.equals(DungeonBossPhaseTracker.INSTANCE.getText(), "M7")) {
                        LocalPlayer player = MinecraftAccessor.getPlayer();
                        if (player != null) {
                            Vec3 vec = player.position();
                            if (vec != null) {
                                Vec3 vec2 = vec;
                                Iterable entries2 = M7DragonType.getEntries();
                                Iterator it = entries2.iterator();
                                secondaryUi = null;
                                while (it.hasNext()) {
                                        Object obj = it.next();
                                        M7DragonType m7DragonType = (M7DragonType) obj;
                                        if (!M7DragonCoordinates.resolveBoundingBoxPrimary(m7DragonType).contains(vec2)) {
                                            continue;
                                        }
                                        secondaryUi = obj;
                                        break;
                                    }
                                Object m7DragonType2 = (secondaryUi);
                                if ((M7DragonType)(secondaryUi) != null) {
                                    M7DragonType m7DragonType3 = ((M7DragonType) m7DragonType2);
                                    secondaryUi = ((Number) ((SliderSetting) MapsKt.getValue(entries, m7DragonType3)).getValue()).intValue();
                                } else {
                                    secondaryUi = null;
                                }
                                return ((Integer) secondaryUi);
                            }
                        }
                        return null;
                    }
                    return null;
                }
                return null;
            }
        }
        return null;
    }

    private void updateTimestamp(long longVal) {
        boolean flag;
        label48: {
            if (this.getSemiAuto()) {
                Integer intVal = this.resolveCountSecondary();
                if ((intVal != null ? intVal : 0) > 0) {
                    flag = true;
                    break label48;
                }
            }
            flag = false;
        }
        boolean matched = flag;
        int idx = this.resolveCount();
        Integer count2 = entry.getCount();
        int index = idx;
        NebulaChatLogger.logText("LastBreath", "Charge ready ticks=" + longVal + " threshold=" + index + " semiAuto=" + matched + " sequence=" + count2);
        entry.updateCount();
        if (this.getReadySound()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.4F);
            }
        }
        if (matched) {
            LocalPlayer player2 = MinecraftAccessor.getPlayer();
            if (player2 != null) {
                LocalPlayer player3 = player2;
                MinecraftAccessor.getInstance().options.keyUse.setDown(false);
                active = true;
                MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
                if (gameMode != null) {
                    gameMode.releaseUsingItem(player3);
                }
                timestamp = altTimestamp + (long) 2;
                if (!secondaryActive) {
                    NebulaChatLogger.processTextSecondary("Last Breath: released after " + longVal + " ticks, redrawing while held.");
                    secondaryActive = true;
                }
                NebulaChatLogger.logText("LastBreath", "Released; redraw scheduled clientTick=" + timestamp);
            }
        }
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    private void onSend(PacketEvent.Send send) {
        Object obj = null;
        if (!send.isCancelled()) {
            Packet packet = send.getPacket();
            if (packet instanceof ServerboundUseItemPacket) {
                ServerboundUseItemPacket serverboundUseItemPacket = (packet instanceof ServerboundUseItemPacket ? (ServerboundUseItemPacket) packet : null);
                if (serverboundUseItemPacket.getHand() == InteractionHand.MAIN_HAND && this.shouldBreathReady()) {
                    label31: {
                        entry.updateCount(serverboundUseItemPacket.getSequence(), altTimestamp);
                        LocalPlayer player = MinecraftAccessor.getPlayer();
                        if (player != null) {
                            Inventory inventory = player.getInventory();
                            if (inventory != null) {
                                obj = inventory.getSelectedSlot();
                                break label31;
                            }
                        }
                        obj = null;
                    }
                    count = ((java.lang.Integer)(obj));
                    secondaryTimestamp = -1L;
                    int sequence = serverboundUseItemPacket.getSequence();
                    int idx = this.resolveCount();
                    long val = altTimestamp;
                    int index = idx;
                    int index2 = sequence;
                    NebulaChatLogger.logText("LastBreath", "Use sent sequence=" + index2 + " threshold=" + index + " clientTick=" + val);
                }
            }
        }
    }

    public static final boolean shouldBreathReadyAuxiliary() {
        return !INSTANCE.getEnabled();
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateEntry("world changed");
        secondaryActive = false;
        altTimestamp = 0L;
        secondaryEntries.clear();
    }


    public static final boolean shouldBreathReadyExtended() {
        return !INSTANCE.getEnabled();
    }

    public static final class StateSnapshot {

        public Integer count;

        public Long timestamp;

        public long secondaryTimestamp;

        public final boolean shouldCount(int idx, long longVal) {
            if (this.count != null && this.count == idx && this.timestamp == null) {
                this.timestamp = longVal;
                return true;
            } else {
                return false;
            }
        }

        public final void updateCount(int count2, long secondaryTimestamp2) {
            this.count = count2;
            this.secondaryTimestamp = secondaryTimestamp2;
            this.timestamp = null;
        }

        public final Long getTimestamp() {
            return this.timestamp;
        }

        public final void updateCount() {
            this.count = null;
            this.timestamp = null;
        }

        public final Integer getCount() {
            return this.count;
        }

        public final long getSecondaryTimestamp() {
            return this.secondaryTimestamp;
        }

        public final boolean shouldTimestamp(long longVal, int idx) {
            if (idx > 0) {
                boolean flag;
                if (this.timestamp != null) {
                    long val = this.timestamp.longValue();
                    flag = longVal - val >= (long) idx;
                } else {
                    flag = false;
                }
                if (flag) {
                    return true;
                }
            }
            return false;
        }
    }
}
