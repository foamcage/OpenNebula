package zip.nebula.client.feature.dungeonutils.qol;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.Keybind;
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
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
public final class AutoMageGyroFeature implements FeatureBase {

    public static final AutoMageGyroFeature INSTANCE = new AutoMageGyroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory autoMageGyroCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Auto Mage Gyro", null, 2, null);

    public static AutoMageGyroFeature.TimingWindowState entry = new AutoMageGyroFeature.TimingWindowState();

    public static final HashMap entriesMap = new HashMap();

    public static boolean active;

    public static TimeMark timeMark;

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Auto Mage Gyro", "Automatically left clicks Gyro three times during F6/M6 terracottas.", null, ((kotlin.jvm.functions.Function1) boolVal -> AutoMageGyroFeature.resolveDisabled(((java.lang.Boolean) boolVal).booleanValue())), 8, null);

    public static final SliderSetting clickEarlySetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 500, "Click Early", "Milliseconds before terracottas spawn to click Gyro.", 0, 1000, -1, null, ((kotlin.jvm.functions.Function0) AutoMageGyroFeature::shouldGyroReadyExtra), null, 320, null);

    public static final SliderSetting textSizeSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Title Text Size", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) AutoMageGyroFeature::shouldGyroReadyAlt), null, 324, null);

    public static final KeybindSetting cancelKeyDelegate;

    @Subscribe
    private void onRender2DEvent(Render2DEvent render2DEvent) {
        if (MinecraftAccessor.getPlayer() != null && !MinecraftAccessor.getInstance().gui.hud.isHidden()) {
            String str;
            if (entry.isEntrySecondary()) {
                String text2;
                label54: {
                    text2 = this.getCancelKey().isState() ? "" : " [" + this.getCancelKey().getText() + " to cancel]";
                    Long val = entry.resolveTimestamp(this.resolveTimestamp(), this.getClickEarly().longValue());
                    if (val != null) {
                        long val2 = val.longValue();
                        long val3 = (val2 + (long) 99) / (long) 100;
                        String text3 = entry.getCount() == 0 ? "" : "~";
                        long val4 = val3 % (long) 10;
                        long val5 = val3 / (long) 10;
                        str = "Next click in " + text3 + val5 + "." + val4 + "s";
                        if ("Next click in " + text3 + val5 + "." + val4 + "s" != null) {
                            break label54;
                        }
                    }
                    str = "Waiting for respawns";
                }
                String text4 = str;
                int count = entry.getCount();
                str = "Auto Mage Gyro: " + text4 + " (" + count + "/3)" + text2;
            } else {
                if (timeMark == null) {
                    ScreenTitleManager.INSTANCE.removeTitle(this);
                    return;
                }
                TimeMark timeMark2 = timeMark;
                if (KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark2), DurationKt.toDuration(3, DurationUnit.SECONDS)) >= 0) {
                    ScreenTitleManager.INSTANCE.removeTitle(this);
                    return;
                }
                str = entry.getText();
                if (str == null) {
                    str = "Complete (3/3)";
                }
                str = "Auto Mage Gyro: " + str;
            }
            String text5 = str;
            ScreenTitleManager.showTitleDefault(ScreenTitleManager.INSTANCE, this, text5, ScreenTitleManager.TitlePosition.BELOW, null, this.getTextSize().floatValue(), entry.getEntry() == AutoMageGyroFeature.TimingWindowState.Phase.STOPPED ? Color.RED.getRGB() : Color.CYAN.getRGB(), false, null, 200, null);
        } else {
            ScreenTitleManager.INSTANCE.removeTitle(this);
        }
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private void updateActive() {
        if (active) {
            active = false;
            if (InputController.INSTANCE.getClickCount(MinecraftAccessor.getInstance().options.keyAttack) > 0) {
                KeyMapping keyAttack = MinecraftAccessor.getInstance().options.keyAttack;
                int clickCount = InputController.INSTANCE.getClickCount(keyAttack);
                InputController.INSTANCE.setClickCount(keyAttack, clickCount + -1);
            }
        }
    }

    public static final boolean shouldGyroReady() {
        return !INSTANCE.getEnabled();
    }


    private Number getTextSize() {
        return (Number) textSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public static final Unit resolveDisabled(boolean flag) {
        if (!flag && entry.isEntrySecondary() && INSTANCE.shouldGyroReadyFallback()) {
            INSTANCE.updateEntry("Disabled");
        }
        return Unit.INSTANCE;
    }

    private boolean shouldGyroReadySecondary() {
        boolean flag = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            if (MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null && MinecraftAccessor.getInstance().gameMode != null && !player2.isHandsBusy() && !player2.isUsingItem() && !DungeonSwapQueue.INSTANCE.isEntry() && !HotbarSwapManager.INSTANCE.isState() && InputController.INSTANCE.getClickCount(MinecraftAccessor.getInstance().options.keyAttack) == 0 && InputController.INSTANCE.getClickCount(MinecraftAccessor.getInstance().options.keyUse) == 0) {
                Object[] keyHotbarSlots = MinecraftAccessor.getInstance().options.keyHotbarSlots;
                int idx = 0;
                label59: {
                    for (int i = keyHotbarSlots.length; idx < i; idx++) {
                        Object obj = keyHotbarSlots[idx];
                        KeyMapping keyMapping = (KeyMapping) obj;
                        if (InputController.INSTANCE.getClickCount(keyMapping) > 0) {
                            flag = false;
                            break label59;
                        }
                    }
                    flag = true;
                }
                if (flag) {
                    return true;
                }
            }
            return false;
        }
    }


    public static final boolean canHandleInstant(Instant instant, Entry entry2) {
        return NebulaRuntime.resolveTimestamp(KotlinStdlib.instantMinus(instant, (Instant) entry2.getValue())) > 500L;
    }



    public static final boolean shouldGyroReadyAlt() {
        return !INSTANCE.getEnabled();
    }

    private Keybind getCancelKey() {
        return (Keybind) cancelKeyDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public static final boolean canHandleLocalPlayer(LocalPlayer player, Entry entry2) {
        BlockPos key = (BlockPos) entry2.getKey();
        return WorldUtils.distanceFromCorner(key, player.position()) < 3.0;
    }


    public static final long resolveTimestamp(Entry entry2) {
        Instant value = (Instant) entry2.getValue();
        return NebulaRuntime.resolveTimestamp(KotlinStdlib.instantMinus(value, DungeonBossPhaseTracker.INSTANCE.getInstant()));
    }

    private boolean shouldGyroReadyFallback() {
        if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
            Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
            byte sizeDp = 6;
            if (secondaryUi != null && secondaryUi == sizeDp && DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() && DungeonBossPhaseTracker.INSTANCE.isAltActive()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return autoMageGyroCategory;
    }











    public static final boolean shouldGyroReadyExtra() {
        return !INSTANCE.getEnabled();
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    private void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
        if (active) {
            active = false;
            if (!startAttack.isCancelled()) {
                if (this.shouldDisabled()) {
                    String str;
                    label29: {
                        LocalPlayer player = MinecraftAccessor.getPlayer();
                        if (player != null) {
                            ItemStack mainHandItem = player.getMainHandItem();
                            if (mainHandItem != null) {
                                str = SkyBlockItemUtils.resolveText(mainHandItem);
                                break label29;
                            }
                        }
                        str = null;
                    }
                    if (Objects.equals(str, "GYROKINETIC_WAND") && this.resolveEntry() == AutoMageGyroFeature.TimingWindowState.WaitKind.CAST) {
                        entry.setCount(this.resolveTimestamp());
                        entriesMap.clear();
                        this.updateTimeMark();
                        return;
                    }
                }
                startAttack.cancel();
            }
        }
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(AutoMageGyroFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(AutoMageGyroFeature.class, "clickEarly", "getClickEarly()Ljava/lang/Number;", 0), new PropertyReference1Impl(AutoMageGyroFeature.class, "textSize", "getTextSize()Ljava/lang/Number;", 0), new PropertyReference1Impl(AutoMageGyroFeature.class, "cancelKey", "getCancelKey()Lzip/nebula/client/config/setting/Keybind;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        Key keyFromCode = InputController.INSTANCE.getKeyFromCode(-1);
        cancelKeyDelegate = FeatureBase.keybindSettingWithDefaults(INSTANCE, keyFromCode, "Cancel Auto Mage Gyro Keybind", "Cancels Auto Mage Gyro for the current dungeon run.", ((kotlin.jvm.functions.Function1) boolVal -> AutoMageGyroFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), ((kotlin.jvm.functions.Function0) AutoMageGyroFeature::shouldGyroReady), null, 32, null);
    }

    private void updateEntry(String str) {
        entry.setEntry(str);
        this.updateActive();
        this.updateTimeMark();
    }

    @Subscribe
    private void onPre(MinecraftTickEvent.Pre pre) {
        if (this.getEnabled() && this.shouldGyroReadyFallback()) {
            if (!entry.isEntry()) {
                if (this.shouldDisabled()) {
                    this.resolveEntry();
                }
            }
        } else {
            if (entry.isEntrySecondary()) {
                this.updateEntry(!this.getEnabled() ? "Disabled" : "Terracotta phase ended");
            }
        }
    }

    private Number getClickEarly() {
        return (Number) clickEarlySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    @Subscribe
    private void onPost(HandleKeybindsEvent.Post post) {
        this.updateActive();
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        ScreenTitleManager.INSTANCE.removeTitle(this);
        this.updateActive();
        entry = new AutoMageGyroFeature.TimingWindowState();
        entriesMap.clear();
        timeMark = null;
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    private void onPreAlt(HandleKeybindsEvent.Pre pre) {
        if (this.getEnabled() && this.shouldGyroReadyFallback()) {
            if (!entry.isEntry()) {
                if (this.shouldDisabled()) {
                    AutoMageGyroFeature.TimingWindowState.WaitKind waitKind = this.resolveEntry();
                    if (waitKind != AutoMageGyroFeature.TimingWindowState.WaitKind.WAIT) {
                        String[] strs = new String[] { "GYROKINETIC_WAND" };
                        Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
                        if (intVal != null) {
                            int idx = intVal;
                            if (this.shouldGyroReadySecondary()) {
                                LocalPlayer player = MinecraftAccessor.getPlayer();
                                if (player != null) {
                                    LocalPlayer player2 = player;
                                    if (player2.getInventory().getSelectedSlot() == idx || DungeonSwapQueue.INSTANCE.shouldPendingQueue(idx)) {
                                        if (Objects.equals(SkyBlockItemUtils.resolveText(player2.getMainHandItem()), "GYROKINETIC_WAND")) {
                                            if (waitKind == AutoMageGyroFeature.TimingWindowState.WaitKind.CAST) {
                                                if (((zip.nebula.client.mixins.accessor.MinecraftAccessor) MinecraftAccessor.getInstance()).getMissTime() <= 0 && MinecraftAccessor.getInstance().hitResult != null) {
                                                    active = true;
                                                    InputController.INSTANCE.leftClick();
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            this.updateEntry("Gyro missing from hotbar");
                        }
                    }
                }
            }
        }
    }

    public static final Unit resolveEnabled(boolean flag) {
        if (flag && MinecraftAccessor.getInstance().gui.screen() == null && INSTANCE.getEnabled() && entry.isEntrySecondary() && INSTANCE.shouldGyroReadyFallback()) {
            INSTANCE.updateEntry("Cancelled");
        }
        return Unit.INSTANCE;
    }

    private AutoMageGyroFeature.TimingWindowState.WaitKind resolveEntry() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return AutoMageGyroFeature.TimingWindowState.WaitKind.WAIT;
        } else {
            LocalPlayer player2 = player;
            Instant instant = System.INSTANCE.now();
            entriesMap.putAll(DungeonBossPhaseTracker.INSTANCE.getLookupMap());
            CollectionsKt.removeAll(entriesMap.entrySet(), ((kotlin.jvm.functions.Function1) entry -> AutoMageGyroFeature.canHandleInstant(instant, (java.util.Map.Entry) entry)));
            Sequence sequence = SequencesKt.filter(CollectionsKt.asSequence(entriesMap.entrySet()), ((kotlin.jvm.functions.Function1) entry -> AutoMageGyroFeature.canHandleLocalPlayer(player2, (java.util.Map.Entry) entry)));
            List list = SequencesKt.toList(SequencesKt.map(SequencesKt.take(SequencesKt.sortedWith(sequence, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Entry cmpEntry2 = (Entry)_cmpA1;
         Comparable cmpValue = (Instant)cmpEntry2.getValue();
         cmpEntry2 = (Entry)_cmpB1;
         Comparable cmpComparable = cmpValue;
         return ComparisonsKt.compareValues(cmpComparable, (Instant)cmpEntry2.getValue());
      })), 3), ((kotlin.jvm.functions.Function1) entry -> AutoMageGyroFeature.resolveTimestamp((java.util.Map.Entry) entry))));
            List list2 = !list.isEmpty() ? list : null;
            Long val;
            if (list2 != null) {
                List list3 = list2;
                val = CollectionsKt.sumOfLong(list3) / (long) list3.size();
            } else {
                val = null;
            }
            Long val2 = val;
            AutoMageGyroFeature.TimingWindowState.WaitKind waitKind = entry.resolveEntry(NebulaRuntime.resolveTimestamp(KotlinStdlib.instantMinus(instant, DungeonBossPhaseTracker.INSTANCE.getInstant())), val2, this.getClickEarly().longValue());
            INSTANCE.updateTimeMark();
            return waitKind;
        }
    }

    private long resolveTimestamp() {
        return NebulaRuntime.resolveTimestamp(KotlinStdlib.instantMinus(System.INSTANCE.now(), DungeonBossPhaseTracker.INSTANCE.getInstant()));
    }

    private boolean shouldDisabled() {
        if (!this.getEnabled()) {
            this.updateEntry("Disabled");
            return false;
        } else if (!this.shouldGyroReadyFallback()) {
            this.updateEntry("Terracotta phase ended");
            return false;
        } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return false;
            } else {
                LocalPlayer player2 = player;
                DungeonPlayer dungeonPlayer = DungeonScannerFeature.INSTANCE.getDungeonPlayer();
                if ((dungeonPlayer != null ? dungeonPlayer.getEntry() : null) != DungeonPlayer.ArcherKind.Mage) {
                    this.updateEntry("Mage class required");
                    return false;
                } else if (!dungeonPlayer.isFallbackEnabled() && player2.isAlive() && !player2.isSpectator()) {
                    entry.updateEntry();
                    return entry.isEntrySecondary();
                } else {
                    this.updateEntry("Player is dead");
                    return false;
                }
            }
        }
    }


    private void updateTimeMark() {
        if (timeMark == null && entry.isEntry()) {
            timeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        }
    }

    public static final class TimingWindowState {

        public AutoMageGyroFeature.TimingWindowState.Phase entry = AutoMageGyroFeature.TimingWindowState.Phase.IDLE;

        public int count;

        public String text;

        public long timestamp;

        public Long secondaryTimestamp;

        public Long altTimestamp;

        public final boolean isEntry() {
            return this.entry == AutoMageGyroFeature.TimingWindowState.Phase.COMPLETE || this.entry == AutoMageGyroFeature.TimingWindowState.Phase.STOPPED;
        }

        public final void setEntry(String str) {
            if (this.isEntrySecondary()) {
                this.entry = AutoMageGyroFeature.TimingWindowState.Phase.STOPPED;
                this.text = str;
            }
        }

        public final void updateEntry() {
            if (this.entry == AutoMageGyroFeature.TimingWindowState.Phase.IDLE) {
                this.entry = AutoMageGyroFeature.TimingWindowState.Phase.FIRST_CAST;
            }
        }

        public final AutoMageGyroFeature.TimingWindowState.Phase getEntry() {
            return this.entry;
        }

        private AutoMageGyroFeature.TimingWindowState.WaitKind resolveTimingWindow() {
            this.setEntry("Timing window missed");
            return AutoMageGyroFeature.TimingWindowState.WaitKind.WAIT;
        }

        public final Long resolveTimestamp(long longVal, long longVal2) {
            long val;
            switch(this.entry) {
                case FIRST_CAST:
                    val = 13500L - longVal2;
                    break;
                case RESPAWN_CAST:
                    if (this.altTimestamp == null) {
                        return null;
                    }
                    long val2 = this.altTimestamp - longVal2;
                    long timestamp2 = this.timestamp;
                    val = Math.max(val2, timestamp2);
                    break;
                default:
                    return null;
            }
            long val3 = val;
            return RangesKt.coerceAtLeast(val3 - longVal, 0L);
        }

        public final AutoMageGyroFeature.TimingWindowState.WaitKind resolveEntry(long longVal, Long longVal2, long longVal3) {
            if (!this.isEntrySecondary()) {
                return AutoMageGyroFeature.TimingWindowState.WaitKind.WAIT;
            } else if (this.entry == AutoMageGyroFeature.TimingWindowState.Phase.FIRST_CAST) {
                return this.resolveEntryAlt(longVal, 13500L, longVal3);
            } else if (longVal < this.timestamp) {
                return AutoMageGyroFeature.TimingWindowState.WaitKind.WAIT;
            } else {
                boolean flag;
                if (this.secondaryTimestamp != null) {
                    long val = this.secondaryTimestamp.longValue();
                    flag = longVal > val - longVal3 + 500L;
                } else {
                    flag = false;
                }
                if (flag) {
                    return this.resolveTimingWindow();
                } else {
                    this.altTimestamp = longVal2;
                    if (longVal2 == null) {
                        return AutoMageGyroFeature.TimingWindowState.WaitKind.WAIT;
                    } else {
                        this.secondaryTimestamp = longVal2;
                        return this.resolveEntryAlt(longVal, longVal2, longVal3);
                    }
                }
            }
        }

        public final int getCount() {
            return this.count;
        }

        public final void setCount(long longVal) {
            if (this.isEntrySecondary()) {
                int idx = this.count++;
                this.secondaryTimestamp = null;
                this.altTimestamp = null;
                this.timestamp = longVal + 3000L;
                this.entry = this.count == 3 ? AutoMageGyroFeature.TimingWindowState.Phase.COMPLETE : AutoMageGyroFeature.TimingWindowState.Phase.RESPAWN_CAST;
            }
        }

        private AutoMageGyroFeature.TimingWindowState.WaitKind resolveEntryAlt(long longVal, long longVal2, long longVal3) {
            long val = longVal2 - longVal3;
            return longVal > val + 500L ? this.resolveTimingWindow() : (longVal >= val ? AutoMageGyroFeature.TimingWindowState.WaitKind.CAST : (longVal >= val - 1000L ? AutoMageGyroFeature.TimingWindowState.WaitKind.PREPARE : AutoMageGyroFeature.TimingWindowState.WaitKind.WAIT));
        }

        public final boolean isEntrySecondary() {
            return this.entry == AutoMageGyroFeature.TimingWindowState.Phase.FIRST_CAST || this.entry == AutoMageGyroFeature.TimingWindowState.Phase.RESPAWN_CAST;
        }

        public final String getText() {
            return this.text;
        }

        

        public static enum Phase {

            IDLE, FIRST_CAST, RESPAWN_CAST, COMPLETE, STOPPED;

            public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        }

        public static enum WaitKind {

            WAIT, PREPARE, CAST;

            public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        }
    }

}
