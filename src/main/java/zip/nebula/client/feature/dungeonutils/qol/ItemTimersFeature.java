package zip.nebula.client.feature.dungeonutils.qol;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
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
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.event.RenderEvents.RenderScreenEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
public final class ItemTimersFeature implements FeatureBase, SettingsOwner {

    public static final ItemTimersFeature INSTANCE = new ItemTimersFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory itemTimersCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Item Timers", null, 2, null);

    public static final List ITEMS = CollectionsKt.listOf(new HudPanelEntry("Item Timers", ((kotlin.jvm.functions.Function0) ItemTimersFeature::shouldTimersReadyAuxiliary), ((kotlin.jvm.functions.Function0) ItemTimersFeature::shouldTimersReadyAlt), ItemTimersFeature.HudContentHolder.INSTANCE.getComposableContent()));

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Item Timers", "Tracks Bonzo's Mask, Spirit Mask, and Phoenix pet cooldowns.", null, ((kotlin.jvm.functions.Function1) boolVal -> ItemTimersFeature.resolveSecondaryActiveAlt(((java.lang.Boolean) boolVal).booleanValue())), 8, null);

    public static final ToggleSetting announceProcsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Announce Item Procs", "Announces item procs in party chat.", ((kotlin.jvm.functions.Function0) ItemTimersFeature::shouldTimersReadyFallback), null, 16, null);

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Item Timers HUD", "Shows cooldowns and invincibility time on the HUD.", ((kotlin.jvm.functions.Function0) ItemTimersFeature::shouldTimersReadyExtended), null, 16, null);

    public static final ToggleSetting hudOnlyInBossSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "HUD Only in Boss", null, ((kotlin.jvm.functions.Function0) ItemTimersFeature::shouldTimersReadyExtra), null, 20, null);

    public static final ToggleSetting autoMaskSwapSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Mask Swap", null, ((kotlin.jvm.functions.Function0) ItemTimersFeature::shouldTimersReady), null, 20, null);

    public static final ToggleSetting autoRodSwapSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Rod Swap", "After a proc, swaps to the fishing rod in your hotbar, right clicks it and swaps back, so an Autopet rule can equip Phoenix.", ((kotlin.jvm.functions.Function0) ItemTimersFeature::shouldTimersReadySecondary), null, 16, null);

    public static final SliderSetting textSizeSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Title Text Size", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) ItemTimersFeature::shouldTimersReadyDeferred), null, 324, null);

    public static final Regex COOLDOWN_PATTERN = new Regex("^Cooldown: (\\d+)s$");

    public static final ItemTimersFeature.Entry TIMEOUT_DURATION = new ItemTimersFeature.Entry(DurationKt.toDuration(60, DurationUnit.SECONDS), null);

    public static final ItemTimersFeature.Entry ALT_TIMEOUT_DURATION = new ItemTimersFeature.Entry(DurationKt.toDuration(360, DurationUnit.SECONDS), null);

    public static final ItemTimersFeature.Entry SECONDARY_TIMEOUT_DURATION = new ItemTimersFeature.Entry(DurationKt.toDuration(60, DurationUnit.SECONDS), null);

    public static boolean active;

    public static String text;

    public static int count;

    public static ItemTimersFeature.BonzoKind entry;

    public static boolean secondaryActive;

    public static final boolean shouldTimersReady() {
        return !INSTANCE.getEnabled();
    }

    public final ItemTimersFeature.TimerSnapshot getTimeoutDuration() {
        return TIMEOUT_DURATION.getEntry();
    }

    public static final boolean shouldTimersReadySecondary() {
        return !INSTANCE.getEnabled();
    }

    private int resolveCount(double doubleVal) {
        int idx = RangesKt.coerceIn(MathKt.roundToInt((double) 255 * (1.0 - doubleVal)), 0, 255);
        int index = RangesKt.coerceIn(MathKt.roundToInt((double) 255 * doubleVal), 0, 255);
        return 0xFF000000 | idx << 16 | index << 8;
    }

    public final ItemTimersFeature.TimerSnapshot getAltTimeout() {
        return ALT_TIMEOUT_DURATION.getEntry();
    }

    public final boolean getHudOnlyInBoss() {
        return (Boolean) hudOnlyInBossSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public static final Unit resolveEntry(ItemTimersFeature.BonzoKind bonzoKind) {
        if (INSTANCE.getEnabled() && INSTANCE.getAutoMaskSwap() && entry == bonzoKind) {
            NebulaChatLogger.valueWithDefaults("/stats", false, 2, null);
        }
        return Unit.INSTANCE;
    }

    private boolean getAutoMaskSwap() {
        return (Boolean) autoMaskSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public static final boolean shouldTimersReadyAlt() {
        return DungeonBossPhaseTracker.INSTANCE.isActive() && (!INSTANCE.getHudOnlyInBoss() || DungeonBossPhaseTracker.INSTANCE.isSecondaryActive());
    }

    private Integer resolveCount() {
        Object obj = null;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            Inventory inventory = player.getInventory();
            if (inventory != null) {
                Inventory inventory2 = inventory;
                Iterable intRange = new IntRange(0, 7);
                Iterator it = intRange.iterator();
                obj = null;
                while (it.hasNext()) {
                        Object item = it.next();
                        int idx = ((Number) item).intValue();
                        if (!(inventory2.getItem(idx).getItem() instanceof FishingRodItem)) {
                            continue;
                        }
                        obj = item;
                        break;
                    }
                return (Integer) obj;
            }
        }
        return null;
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateTimeoutDuration();
        active = false;
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        if (this.getEnabled() && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            String str;
            label43: {
                String text2 = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
                switch(text2.hashCode()) {
                    case -1758983425:
                        if (!text2.equals("Second Wind Activated! Your Spirit Mask saved your life!")) {
                            return;
                        }
                        SECONDARY_TIMEOUT_DURATION.setTimestamp(this.resolveTimestamp());
                        str = "Spirit Mask";
                        break label43;
                    case -1353290968:
                        if (!text2.equals("Your Phoenix Pet saved you from certain death!")) {
                            return;
                        }
                        ItemTimersFeature.Entry.applyWithDefaults(TIMEOUT_DURATION, 0L, 1, null);
                        str = "Phoenix";
                        break label43;
                    case 486039906:
                        if (!text2.equals("Your \ue068 Bonzo's Mask saved your life!")) {
                            return;
                        }
                        break;
                    case 1273373658:
                        if (!text2.equals("Your Bonzo's Mask saved your life!")) {
                            return;
                        }
                        break;
                    default:
                        return;
                }
                ALT_TIMEOUT_DURATION.setTimestamp(this.resolveTimestampSecondary());
                str = "Bonzo's Mask";
            }
            String text3 = str;
            this.updateItemTimers();
            count = 60;
            text = text3 + " procced";
            if (this.getAnnounceProcs()) {
                TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, ((kotlin.jvm.functions.Function0) () -> ItemTimersFeature.resolveText(text3)));
            }
        }
    }


    @Subscribe
    private void onRender2DEvent(Render2DEvent render2DEvent) {
        if (this.getEnabled() && count > 0) {
            if (text == null) {
                ScreenTitleManager.INSTANCE.removeTitle(this);
            } else {
                String str = text;
                ScreenTitleManager.showTitleDefault(ScreenTitleManager.INSTANCE, this, "\u00a7c" + str + "\n\u00a76Invincibility: " + count + " ticks", ScreenTitleManager.TitlePosition.ABOVE, null, this.getTextSize().floatValue(), 0, false, null, 232, null);
            }
        } else {
            if (count <= 0) {
                text = null;
            }
            ScreenTitleManager.INSTANCE.removeTitle(this);
        }
    }

    private boolean getAutoRodSwap() {
        return (Boolean) autoRodSwapSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public static final Unit resolveEntrySecondary(ItemTimersFeature.BonzoKind bonzoKind) {
        if (entry == bonzoKind) {
            entry = null;
        }
        return Unit.INSTANCE;
    }

    private long resolveTimestamp() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ItemStack stack = player != null ? player.getItemBySlot(EquipmentSlot.HEAD) : null;
        if (stack != null && ItemTimersFeature.BonzoKind.SPIRIT.matchesItemStack(stack)) {
            return stack.getHoverName().getString().contains("\ue068") ? DurationKt.toDuration(30, DurationUnit.SECONDS) : DurationKt.toDuration(60, DurationUnit.SECONDS);
        } else {
            NebulaChatLogger.processTextSecondary("Item Timers", "Couldn't identify the Spirit Mask, using a 60 second cooldown.");
            return DurationKt.toDuration(60, DurationUnit.SECONDS);
        }
    }




    public static final Unit resolveText(String str) {
        if (INSTANCE.getEnabled() && INSTANCE.getAnnounceProcs()) {
            NebulaChatLogger.valueWithDefaults("/pc " + str + " procced", false, 2, null);
        }
        return Unit.INSTANCE;
    }

    public final ItemTimersFeature.TimerSnapshot getSecondaryTimeout() {
        return SECONDARY_TIMEOUT_DURATION.getEntry();
    }

    public static final boolean shouldTimersReadyFallback() {
        return !INSTANCE.getEnabled();
    }

    public final int getCount() {
        return count;
    }

    private ItemTimersFeature.Entry resolveEntryAlt(ItemStack stack) {
        String str = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
        return str.contains("Bonzo's Mask") ? ALT_TIMEOUT_DURATION : (str.contains("Spirit Mask") ? SECONDARY_TIMEOUT_DURATION : (str.contains("] Phoenix") ? TIMEOUT_DURATION : null));
    }


    public static final Unit resolveSecondaryActive(ItemTimersFeature.BonzoKind bonzoKind) {
        secondaryActive = false;
        if (bonzoKind != null) {
            INSTANCE.updateEntry(bonzoKind);
        }
        return Unit.INSTANCE;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return itemTimersCategory;
    }

    private void updateItemTimers() {
        boolean flag = StringsKt.equals(SkyBlockProfileTracker.INSTANCE.getText(), "Phoenix", true);
        Integer intVal = this.getAutoRodSwap() && TIMEOUT_DURATION.isEntryReady() && !flag ? this.resolveCount() : null;
        boolean matched = this.getAutoRodSwap() && TIMEOUT_DURATION.isEntryReady() && (flag || intVal != null);
        ItemTimersFeature.BonzoKind bonzoKind = this.getAutoMaskSwap() ? this.resolveSecondaryTimeout(matched) : null;
        if (intVal == null) {
            if (bonzoKind != null) {
                this.updateEntry(bonzoKind);
            }
        } else {
            int pendingQueue = DungeonSwapQueue.INSTANCE.getPendingQueue();
            secondaryActive = true;
            DungeonSwapQueue.INSTANCE.updatePendingQueue(intVal, ((kotlin.jvm.functions.Function0) ItemTimersFeature::resolveItemTimers));
            DungeonSwapQueue.INSTANCE.updatePendingQueue(pendingQueue, ((kotlin.jvm.functions.Function0) () -> ItemTimersFeature.resolveSecondaryActive(bonzoKind)));
        }
    }











    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    public static final Unit resolveCountAlt(int idx) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if ((player != null && player.containerMenu != null) && (player.containerMenu.containerId == idx)) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
        return Unit.INSTANCE;
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(ItemTimersFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(ItemTimersFeature.class, "announceProcs", "getAnnounceProcs()Z", 0), new PropertyReference1Impl(ItemTimersFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(ItemTimersFeature.class, "hudOnlyInBoss", "getHudOnlyInBoss()Z", 0), new PropertyReference1Impl(ItemTimersFeature.class, "autoMaskSwap", "getAutoMaskSwap()Z", 0), new PropertyReference1Impl(ItemTimersFeature.class, "autoRodSwap", "getAutoRodSwap()Z", 0), new PropertyReference1Impl(ItemTimersFeature.class, "textSize", "getTextSize()Ljava/lang/Number;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    public static final Unit resolveSecondaryActiveAlt(boolean flag) {
        if (!flag) {
            INSTANCE.updateEntry();
            secondaryActive = false;
            ScreenTitleManager.INSTANCE.removeTitle(INSTANCE);
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveItemTimers() {
        if (INSTANCE.getEnabled() && INSTANCE.getAutoRodSwap()) {
            InputController.INSTANCE.rightClick();
        }
        return Unit.INSTANCE;
    }

    private boolean getAnnounceProcs() {
        return (Boolean) announceProcsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public static final boolean shouldTimersReadyExtra() {
        return !INSTANCE.getEnabled() || !INSTANCE.getShowHud();
    }

    public static final String resolveTextSecondary(String str) {
        return StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString();
    }

    private void updateCount(int idx) {
        TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(3, ((kotlin.jvm.functions.Function0) () -> ItemTimersFeature.resolveCountAlt(idx)));
    }

    private void updateTimeoutDuration() {
        ScreenTitleManager.INSTANCE.removeTitle(this);
        TIMEOUT_DURATION.updateTimeMark();
        ALT_TIMEOUT_DURATION.updateTimeMark();
        SECONDARY_TIMEOUT_DURATION.updateTimeMark();
        text = null;
        count = 0;
        entry = null;
        secondaryActive = false;
    }

    @Subscribe
    private void onRenderScreenEvent(RenderScreenEvent renderScreenEvent) {
        Screen screen = renderScreenEvent.getScreen();
        if (this.getEnabled() && SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && screen instanceof AbstractContainerScreen) {
            for (Slot slot : ((AbstractContainerScreen) screen).getMenu().slots) {
                if (slot.hasItem()) {
                    ItemTimersFeature.Entry entry2 = this.resolveEntryAlt(slot.getItem());
                    if (entry2 != null) {
                        ItemTimersFeature.Entry entry3 = entry2;
                        long timeMark = entry3.getTimeMark();
                        if (KotlinStdlib.durationCompare(timeMark, KotlinStdlib.durationZero()) > 0) {
                            double value = entry3.resolveTimestamp(timeMark);
                            int idx = renderScreenEvent.getLeftPos() + slot.x + 2;
                            int index = renderScreenEvent.getTopPos() + slot.y + 13;
                            int index2 = RangesKt.coerceIn(MathKt.roundToInt((double) 13 * value), 0, 13);
                            renderScreenEvent.getDrawContext().fill(idx - 1, index - 1, idx + 13 + 1, index + 1 + 1, -301989888);
                            renderScreenEvent.getDrawContext().fill(idx, index, idx + 13, index + 1, -869265392);
                            if (index2 > 0) {
                                renderScreenEvent.getDrawContext().fill(idx, index, idx + index2, index + 1, this.resolveCount(value));
                            }
                        }
                    }
                }
            }
        }
    }

    private ItemTimersFeature.BonzoKind resolveSecondaryTimeout(boolean flag) {
        return SECONDARY_TIMEOUT_DURATION.isEntryReady() ? ItemTimersFeature.BonzoKind.SPIRIT : (flag ? ItemTimersFeature.BonzoKind.SPIRIT : (KotlinStdlib.durationCompare(ALT_TIMEOUT_DURATION.getTimeMark(), SECONDARY_TIMEOUT_DURATION.getTimeMark()) <= 0 ? ItemTimersFeature.BonzoKind.BONZO : ItemTimersFeature.BonzoKind.SPIRIT));
    }

    private void updateEntry() {
        entry = null;
    }

    public static final Unit resolveEntry(ItemTimersFeature.BonzoKind bonzoKind, InventoryEvent.InventoryOpened inventoryOpened) {
        INSTANCE.updateEntry(bonzoKind, inventoryOpened.getInventory().getCount());
        return Unit.INSTANCE;
    }

    private void updateEntry(ItemTimersFeature.BonzoKind bonzoKind) {
        Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        boolean flag;
        if (itemsFallback instanceof Collection && ((Collection) itemsFallback).isEmpty()) {
            flag = true;
        } else {
            Iterator it = itemsFallback.iterator();
            flag = true;
            while (it.hasNext()) {
                Object obj = it.next();
                ItemStack stack = (ItemStack) obj;
                if (bonzoKind.matchesItemStack(stack)) {
                    flag = false;
                    break;
                }
            }
        }
        if (!flag) {
            entry = bonzoKind;
            TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(1, ((kotlin.jvm.functions.Function0) () -> ItemTimersFeature.resolveEntry(bonzoKind)));
            TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(60, ((kotlin.jvm.functions.Function0) () -> ItemTimersFeature.resolveEntrySecondary(bonzoKind)));
        }
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public static final boolean shouldTimersReadyAuxiliary() {
        return INSTANCE.getEnabled() && INSTANCE.getShowHud();
    }

    @Subscribe
    private void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (entry != null) {
            ItemTimersFeature.BonzoKind bonzoKind = entry;
            if (this.getEnabled() && this.getAutoMaskSwap()) {
                if (Objects.equals(inventoryOpened.getInventory().getText(), "Stats & Equipment")) {
                    TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(0, ((kotlin.jvm.functions.Function0) () -> ItemTimersFeature.resolveEntry(bonzoKind, inventoryOpened)));
                }
            } else {
                this.updateEntry();
            }
        }
    }

    public final boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private Number getTextSize() {
        return (Number) textSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public final boolean isSecondaryActive() {
        return secondaryActive || entry != null;
    }

    private void updateEntry(ItemTimersFeature.BonzoKind bonzoKind, int idx) {
        int index = 0;
        if (this.getEnabled() && this.getAutoMaskSwap() && entry == bonzoKind) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            AbstractContainerMenu abstractContainerMenu = player != null ? player.containerMenu : null;
            if (abstractContainerMenu != null && abstractContainerMenu.containerId == idx) {
                List slots = abstractContainerMenu.slots;
                int index2 = 0;
                Iterator it = slots.iterator();
                index = -1;
                while (it.hasNext()) {
                    Object obj = it.next();
                    Slot slot = (Slot) obj;
                    if (slot.hasItem() && bonzoKind.matchesItemStack(slot.getItem())) {
                        index = index2;
                        break;
                    }
                    index2++;
                }
                int index3 = index;
                if (index3 < 0) {
                    this.updateEntry();
                    this.updateCount(idx);
                } else {
                    entry = null;
                    SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index3, ClickAction.PRIMARY, null, 4, null);
                    this.updateCount(idx);
                }
            } else {
                this.updateEntry();
            }
        }
    }

    @Subscribe
    private void onPre(MinecraftTickEvent.Pre pre) {
        if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            if (count > 0) {
                int idx = count;
                count = idx + -1;
            }
            if (DungeonBossPhaseTracker.INSTANCE.isActive() && DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() && !active) {
                this.updateTimeoutDuration();
                active = true;
            }
        }
    }


    private long resolveTimestampSecondary() {
        Integer intVal;
        label66: {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            ItemStack stack = player != null ? player.getItemBySlot(EquipmentSlot.HEAD) : null;
            if (stack != null) {
                ItemStack stack2 = ItemTimersFeature.BonzoKind.BONZO.matchesItemStack(stack) ? stack : null;
                if (stack2 != null) {
                    List list = SkyBlockItemUtils.resolveItems(stack2);
                    if (list != null) {
                        Sequence sequence = CollectionsKt.asSequence(list);
                        if (sequence != null) {
                            Sequence sequence2 = SequencesKt.map(sequence, ((kotlin.jvm.functions.Function1) str -> ItemTimersFeature.resolveTextSecondary((java.lang.String) str)));
                            if (sequence2 != null) {
                                for (String text2 : ((Iterable<java.lang.String>)(KotlinResultUtils.iterable(sequence2)))) {
                                    label54: {
                                        MatchResult match = COOLDOWN_PATTERN.matchEntire(text2);
                                        if (match != null) {
                                            List groups = match.getGroupValues();
                                            if (groups != null) {
                                                String text3 = (String) groups.get(1);
                                                if (text3 != null) {
                                                    intVal = StringsKt.toIntOrNull(text3);
                                                    break label54;
                                                }
                                            }
                                        }
                                        intVal = null;
                                    }
                                    Integer intVal2 = intVal;
                                    if (intVal2 != null) {
                                        intVal = intVal2;
                                        break label66;
                                    }
                                }
                                intVal = null;
                                break label66;
                            }
                        }
                    }
                }
            }
            intVal = null;
        }
        Integer intVal3 = intVal;
        if (intVal3 != null) {
            return DurationKt.toDuration(intVal3, DurationUnit.SECONDS);
        } else {
            NebulaChatLogger.processTextSecondary("Item Timers", "Couldn't read the Bonzo's Mask cooldown, using 360 seconds.");
            return DurationKt.toDuration(360, DurationUnit.SECONDS);
        }
    }

    public static final boolean shouldTimersReadyExtended() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldTimersReadyDeferred() {
        return !INSTANCE.getEnabled();
    }

    public static final class TimerSnapshot {

        public final double remainingSeconds;

        public final double getRemainingSeconds() {
            return this.remainingSeconds;
        }

        public TimerSnapshot(double remainingSeconds2) {
            this.remainingSeconds = remainingSeconds2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof ItemTimersFeature.TimerSnapshot)) {
                return false;
            } else {
                ItemTimersFeature.TimerSnapshot timerSnapshot = (ItemTimersFeature.TimerSnapshot) other;
                return Double.compare(this.remainingSeconds, timerSnapshot.remainingSeconds) == 0;
            }
        }

        @Override
        public String toString() {
            return "TimerSnapshot(remainingSeconds=" + this.remainingSeconds + ")";
        }

        @Override
        public int hashCode() {
            return Double.hashCode(this.remainingSeconds);
        }
    }

    public static enum BonzoKind {

        BONZO("Bonzo's Mask"), SPIRIT("Spirit Mask");

        public final String text;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        public final boolean matchesItemStack(ItemStack stack) {
            return NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()).contains(this.text);
        }


        private BonzoKind(String text2) {
            this.text = text2;
        }
    }

    public static final class Entry {

        public long timestamp;

        public TimeMark timeMark;

        public final double resolveTimestamp(long longVal) {
            return KotlinStdlib.durationCompare(this.timestamp, KotlinStdlib.durationZero()) <= 0 ? 1.0 : RangesKt.coerceIn(1.0 - (double) KotlinStdlib.durationInWholeMillis(longVal) / (double) KotlinStdlib.durationInWholeMillis(this.timestamp), 0.0, 1.0);
        }

        public final long getTimeMark() {
            if (this.timeMark != null) {
                long val = KotlinStdlib.timeMarkElapsedNow(this.timeMark);
                return KotlinStdlib.durationUnbox((Duration) RangesKt.coerceAtLeast(KotlinStdlib.durationBox(KotlinStdlib.durationMinus(this.timestamp, val)), KotlinStdlib.durationBox(KotlinStdlib.durationZero())));
            } else {
                return KotlinStdlib.durationZero();
            }
        }

        public final void setTimestamp(long timestamp2) {
            this.timestamp = timestamp2;
            this.timeMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        }

        public final void updateTimeMark() {
            this.timeMark = null;
        }

        public final boolean isEntryReady() {
            return KotlinStdlib.durationCompare(this.getTimeMark(), KotlinStdlib.durationZero()) <= 0;
        }

        public Entry(long longVal, DefaultConstructorMarker defaultMarker) {
            this(longVal);
        }

        public Entry(long timestamp2) {
            this.timestamp = timestamp2;
        }

        public final ItemTimersFeature.TimerSnapshot getEntry() {
            return new ItemTimersFeature.TimerSnapshot((double) KotlinStdlib.durationInWholeMillis(this.getTimeMark()) / 1000.0);
        }

        public static void applyWithDefaults(ItemTimersFeature.Entry entry2, long longVal, int idx, Object obj) {
            if ((idx & 1) != 0) {
                longVal = entry2.timestamp;
            }
            entry2.setTimestamp(longVal);
        }
    }

   public final static class HudContentHolder {
      public static final ItemTimersFeature.HudContentHolder INSTANCE = new ItemTimersFeature.HudContentHolder();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(1165244025, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ItemTimersFeature.HudContentHolder.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            MaskTimersHud.renderContent(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }
}
