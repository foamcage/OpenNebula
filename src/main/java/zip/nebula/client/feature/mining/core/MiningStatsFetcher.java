package zip.nebula.client.feature.mining.core;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchGroup;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.text.jdk8.RegexExtensionsJDK8Kt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.SkyBlockEvents.PickaxeAbilityEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
public final class MiningStatsFetcher {

    public static final MiningStatsFetcher INSTANCE;

    public static final com.github.benmanes.caffeine.cache.Cache cache;

    public static final com.github.benmanes.caffeine.cache.Cache cachePrimary;

    public static final Regex PATTERN;

    public static final Regex PATTERN_PRIMARY;

    public static final Regex PATTERN_SECONDARY;

    public static boolean enabled;

    public static int count;

    public static MiningStatsFetcher.NoneOption noneOption;

    public static Runnable task;

    public static boolean enabledPrimary;

    public static boolean enabledSecondary;

    public static boolean enabledFallback;

    public static ItemStack itemStack;

    public static int countPrimary;

    public static double distance;

    public static int countSecondary;

    public static double distancePrimary;

    public static int countFallback;

    public static boolean enabledExtra;

    public static double distanceSecondary;

    public static double distanceFallback;

    public static double distanceExtra;

    public static double distanceAux;

    public static boolean enabledAux;

    public static boolean enabledNext;

    public static int countExtra;

    public static int countAux;

    public static Double score;

    public static Instant startedAt;

    public static boolean enabledAlt;

    public static final CooldownTimer context;

    public static List items;

    public static boolean enabledActive;


    public final boolean isEnabledNext() {
        return enabledNext;
    }

    public final int getCountPrimary() {
        return countPrimary;
    }

    public final int getCount() {
        if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), startedAt), DurationKt.toDuration(10, DurationUnit.SECONDS)) > 0) {
            countExtra = 0;
            return countExtra;
        } else {
            return Math.min(200, countExtra);
        }
    }


    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (noneOption != MiningStatsFetcher.NoneOption.None) {
            int idx = count;
            count = idx + -1;
            if (idx <= 0) {
                count = 5;
                switch(noneOption) {
                    case None:
                        return;
                    case OpenStats:
                        if (!Objects.equals(SkyBlockMenuHelper.INSTANCE.getTextAlt(), "Stats & Equipment")) {
                            NebulaChatLogger.valueWithDefaults("/stats", false, 2, null);
                            return;
                        }
                        this.setNoneOption(MiningStatsFetcher.NoneOption.ScanStats);
                        break;
                    case ScanStats:
                        if (this.canHandleNoneOption(MiningStatsFetcher.NoneOption.OpenStats)) {
                            return;
                        }
                        if (!enabledSecondary) {
                            return;
                        }
                        if (!enabledFallback) {
                            return;
                        }
                        this.setNoneOption(MiningStatsFetcher.NoneOption.OpenMiningStats);
                        break;
                    case OpenMiningStats:
                        if (this.canHandleNoneOption(MiningStatsFetcher.NoneOption.ScanStats)) {
                            return;
                        }
                        SkyBlockMenuHelper skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
                        String[] strs = new String[] { "Mining Stats" };
                        Integer intVal = skyBlockMenuHelper.resolveCountFallback(strs);
                        if (intVal == null) {
                            return;
                        }
                        int index = intVal;
                        SkyBlockMenuHelper.INSTANCE.updateCount(index, 0, ContainerInput.PICKUP);
                        enabledFallback = false;
                        this.setNoneOption(MiningStatsFetcher.NoneOption.ScanMiningStats);
                        break;
                    case ScanMiningStats:
                        if (this.canHandleNoneOption(MiningStatsFetcher.NoneOption.OpenMiningStats)) {
                            return;
                        }
                        if (!enabledSecondary) {
                            return;
                        }
                        if (!enabledFallback) {
                            return;
                        }
                        if (enabledPrimary) {
                            this.updateState();
                            return;
                        }
                        this.setNoneOption(MiningStatsFetcher.NoneOption.OpenHotm);
                        break;
                    case OpenHotm:
                        if (this.canHandleNoneOption(MiningStatsFetcher.NoneOption.ScanMiningStats)) {
                            return;
                        }
                        if (!Objects.equals(SkyBlockMenuHelper.INSTANCE.getTextAlt(), "Heart of the Mountain")) {
                            NebulaChatLogger.valueWithDefaults("/hotm", false, 2, null);
                        }
                        this.setNoneOption(MiningStatsFetcher.NoneOption.ScrollToBottom);
                        break;
                    case ScrollToBottom:
                        if (this.canHandleNoneOption(MiningStatsFetcher.NoneOption.OpenHotm)) {
                            return;
                        }
                        if (!this.isReady()) {
                            return;
                        }
                        SkyBlockMenuHelper skyBlockMenuHelper2 = SkyBlockMenuHelper.INSTANCE;
                        String[] strs2 = new String[] { "Scroll Down" };
                        Integer intVal2 = skyBlockMenuHelper2.resolveCountFallback(strs2);
                        if (intVal2 != null) {
                            int index2 = intVal2.intValue();
                            SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, index2, 1, null, 4, null);
                        }
                        this.setNoneOption(MiningStatsFetcher.NoneOption.ScanBottomPage);
                        break;
                    case ScanBottomPage:
                        if (this.canHandleNoneOption(MiningStatsFetcher.NoneOption.ScrollToBottom)) {
                            return;
                        }
                        if (!this.canHandleLabel("Scroll Down", "Mining Speed Boost")) {
                            return;
                        }
                        this.setNoneOption(MiningStatsFetcher.NoneOption.ScrollToTop);
                        break;
                    case ScrollToTop:
                        if (this.canHandleNoneOption(MiningStatsFetcher.NoneOption.ScanBottomPage)) {
                            return;
                        }
                        if (!this.isReady()) {
                            return;
                        }
                        SkyBlockMenuHelper skyBlockMenuHelper3 = SkyBlockMenuHelper.INSTANCE;
                        String[] strs3 = new String[] { "Scroll Up" };
                        Integer intVal3 = skyBlockMenuHelper3.resolveCountFallback(strs3);
                        if (intVal3 != null) {
                            int index3 = intVal3.intValue();
                            SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, index3, 1, null, 4, null);
                        }
                        this.setNoneOption(MiningStatsFetcher.NoneOption.ScanTopPage);
                        break;
                    case ScanTopPage:
                        if (this.canHandleNoneOption(MiningStatsFetcher.NoneOption.ScrollToTop)) {
                            return;
                        }
                        if (!this.canHandleLabel("Scroll Up", "Eager Adventurer")) {
                            return;
                        }
                        this.updateState();
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
                return;
            }
        }
    }

    private boolean canHandleLabel(String str, String str2) {
        if (this.isReady()) {
            SkyBlockMenuHelper skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
            String[] strs = new String[] { str };
            if (skyBlockMenuHelper.resolveCountFallback(strs) == null) {
                skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
                strs = new String[] { str2 };
                if (skyBlockMenuHelper.resolveCountFallback(strs) != null) {
                    return true;
                }
            }
        }
        return false;
    }

    @Subscribe
    public final void onInventoryUpdated(InventoryEvent.InventoryUpdated inventoryUpdated) {
        if (Objects.equals(inventoryUpdated.getInventory().getText(), "Heart of the Mountain")) {
            this.applyNoneOption(inventoryUpdated.getInventory());
        }
    }

    private int getCountPrimaryAlt() {
        return countSecondary * 250;
    }

    private boolean canHandleItemStack(ItemStack stack) {
        return !Objects.equals(stack.getItem(), Items.REDSTONE_BLOCK) && !Objects.equals(stack.getItem(), Items.COAL);
    }

    public final double resolveDistanceForMiningBlock(MiningBlock miningBlock) {
        double value = distancePrimary;
        if (enabledAlt) {
            value -= (double) 800;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GLACITE_MINESHAFT) {
            value += distanceExtra;
        }
        if (MiningBlockPresets.HighMithril.INSTANCE.getPureRedstonePreset().contains(miningBlock)) {
            if (Objects.equals(SkyBlockProfileTracker.INSTANCE.getText(), "Mithril Golem")) {
                value += (double) 200;
            }
            value += distanceFallback;
        }
        if (MiningBlockPresets.Ruby.INSTANCE.getItemSet().contains(miningBlock)) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return 0.0;
            }
            Inventory inventory = player.getInventory();
            if (inventory == null) {
                return 0.0;
            }
            ItemStack selectedItem = inventory.getSelectedItem();
            if (selectedItem == null) {
                return 0.0;
            }
            ItemStack stack = selectedItem;
            Map map = SkyBlockItemUtils.resolveEntriesSecondary(stack);
            Integer intVal = map != null ? (Integer) map.get("lapidary") : null;
            if (intVal != null) {
                value += (double) (intVal * 20);
            }
            value += distanceSecondary;
        }
        if (Objects.equals(SkyBlockProfileTracker.INSTANCE.getText(), "Goblin") && MiningBlockPresets.PureCoal.INSTANCE.getAquamarinePreset().contains(miningBlock)) {
            value += 250.0;
        }
        if (enabledAux) {
            value *= distanceAux;
        }
        value += (double) (this.getCount() * countAux);
        value += (double) this.getCountPrimaryAlt();
        return value * this.getDistance();
    }

    private void applyCount(int idx) {
        if (idx != countPrimary) {
            NebulaChatLogger.logText("Current Cold: " + idx);
        }
        countPrimary = idx;
    }

    public final Double getScore() {
        return score;
    }

    private void applyDistance(double doubleVal) {
        if (doubleVal != distanceFallback) {
            NebulaChatLogger.logText("Dwarven Metals Mining Speed: " + doubleVal);
        }
        distanceFallback = doubleVal;
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        this.setNoneOption(MiningStatsFetcher.NoneOption.None);
        if (enabledAlt) {
            enabledAlt = false;
            enabled = false;
        }
    }

    @Subscribe
    public final void onCountHolder(PickaxeAbilityEvent.CountHolder countHolder) {
        switch(countHolder.getMiningAbilityKind()) {
            case MiningSpeedBoost:
                enabledAux = true;
                break;
            case SheerForce:
                enabledExtra = true;
        }
    }

    private boolean isReady() {
        return enabledSecondary && Objects.equals(SkyBlockMenuHelper.INSTANCE.getTextAlt(), "Heart of the Mountain");
    }

    private void applyDistancePrimary(double doubleVal) {
        if (doubleVal != distanceAux) {
            NebulaChatLogger.logText("Mining Speed Boost Multiplier: " + doubleVal);
        }
        distanceAux = doubleVal;
    }

    private void applyDistanceSecondary(double doubleVal) {
        if (doubleVal != distanceSecondary) {
            NebulaChatLogger.logText("Gemstone Mining Speed: " + doubleVal);
        }
        distanceSecondary = doubleVal;
    }

    @Subscribe
    public final void onStartAlt(ClientTickEvent.Start start) {
        boolean flag;
        label68: {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                Collection activeEffects = player.getActiveEffects();
                if (activeEffects != null) {
                    Iterable iterable = activeEffects;
                    if (((Collection) iterable).isEmpty()) {
                        flag = true;
                    } else {
                        Iterator it = iterable.iterator();
                        flag = true;
                        while (it.hasNext()) {
                            Object obj = it.next();
                            MobEffectInstance mobEffectInstance = (MobEffectInstance) obj;
                            if (Objects.equals(mobEffectInstance.getEffect(), MobEffects.MINING_FATIGUE)) {
                                flag = false;
                                break;
                            }
                        }
                    }
                    break label68;
                }
            }
            flag = false;
        }
        if (!flag) {
            if (itemStack == null || !ItemStack.isSameItemSameComponents(MinecraftAccessor.getPlayer().getMainHandItem(), itemStack)) {
                itemStack = MinecraftAccessor.getPlayer().getMainHandItem();
                CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(MinecraftAccessor.getPlayer().getMainHandItem());
                if (compoundTag != null) {
                    Optional compound = compoundTag.getCompound("enchantments");
                    if (compound != null) {
                        CompoundTag orNull = (CompoundTag) OptionalsKt.getOrNull(compound);
                        if (orNull != null) {
                            Optional intVal = orNull.getInt("ultimate_flowstate");
                            if (intVal != null) {
                                Integer orNull2 = (Integer) OptionalsKt.getOrNull(intVal);
                                if (orNull2 != null) {
                                    int idx = orNull2;
                                    countAux = idx;
                                    NebulaChatLogger.logText("Flowstate level: " + idx);
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public final void onContinueAttack(ClickInteractionEvent.ContinueAttack continueAttack) {
        if (continueAttack.getHitResult() instanceof BlockHitResult && !Objects.equals(WorldUtils.getBlockStateOrCached(((BlockHitResult) continueAttack.getHitResult()).getBlockPos()).getBlock(), Blocks.BEDROCK)) {
            cache.put(((BlockHitResult) continueAttack.getHitResult()).getBlockPos(), Unit.INSTANCE);
        }
    }

    public final void setEnabled(boolean flag) {
        enabled = flag;
    }

    public static final CharSequence resolveTextForLabel(String str) {
        return NebulaRuntime.parseTextSecondary(str);
    }

    public final int getCountSecondary() {
        return countFallback + (enabledExtra ? 200 : 0);
    }

    public final void applyTask(Runnable task2) {
        if (!enabled && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            this.applyTask(task2, false);
        } else {
            if (task2 != null) {
                task2.run();
            }
        }
    }

    public final void setEnabledAlt(boolean flag) {
        enabledAlt = flag;
    }

    private double getDistance() {
        return RangesKt.coerceIn(1.0 - ((double) countPrimary - distance) / 200.0, 0.0, 1.0);
    }

    private void applyCountPrimary(int idx) {
        if (idx != countSecondary) {
            NebulaChatLogger.logText("Better Together Players: " + idx);
        }
        countSecondary = idx;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final boolean isEnabledAux() {
        return enabledAux;
    }

    @Subscribe
    public final void onStartExtra(ClientTickEvent.Start start) {
        Iterable activeEffects = MinecraftAccessor.getPlayer().getActiveEffects();
        boolean flag = false;
        boolean matched;
        if (((Collection) activeEffects).isEmpty()) {
            matched = false;
        } else {
            Iterator it = activeEffects.iterator();
            matched = false;
            while (it.hasNext()) {
                Object obj = it.next();
                MobEffectInstance mobEffectInstance = (MobEffectInstance) obj;
                if (Objects.equals(mobEffectInstance.getEffect(), MobEffects.MINING_FATIGUE)) {
                    matched = true;
                    break;
                }
            }
        }
        boolean matched2 = matched;
        List secondaryItems = TabListStateTracker.INSTANCE.getSecondaryItems();
        flag = secondaryItems == items && enabledActive == matched2;
        enabledActive = matched2;
        if (matched2 && !flag) {
            items = secondaryItems;
            Iterable iterable = secondaryItems;
            boolean matched3 = false;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                String str = (String) item;
                list.add(StringsKt.trim(NebulaRuntime.parseTextPrimary(str)).toString());
            }
            List list2 = (List) list;
            boolean matched4 = false;
            matched3 = false;
            for (String text : ((Iterable<java.lang.String>)(list2))) {
                if (text.startsWith("Cold: ")) {
                    matched4 = true;
                    Integer parsedInt = StringsKt.toIntOrNull(StringsKt.removePrefix(StringsKt.trim(StringsKt.removeSuffix(StringsKt.removePrefix(text, "Cold: "), "\u2744")).toString(), "-"));
                    this.applyCount(parsedInt != null ? parsedInt : 0);
                } else if (text.startsWith("Nearby Players:")) {
                    matched3 = true;
                    if (text.contains("MAX")) {
                        this.applyCountPrimary(5);
                    } else {
                        Integer parsedInt2 = StringsKt.toIntOrNull(StringsKt.trim(StringsKt.substringAfter(text, "Nearby Players: ", "")).toString());
                        this.applyCountPrimary(parsedInt2 != null ? parsedInt2 : 0);
                    }
                }
            }
            if (!matched4) {
                this.applyCount(0);
            }
            if (!matched3) {
                this.applyCountPrimary(0);
            }
        }
    }


    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        boolean flag;
        label81: {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                Collection activeEffects = player.getActiveEffects();
                if (activeEffects != null) {
                    Iterable iterable = activeEffects;
                    if (((Collection) iterable).isEmpty()) {
                        flag = true;
                    } else {
                        Iterator it = iterable.iterator();
                        flag = true;
                        while (it.hasNext()) {
                            Object obj = it.next();
                            MobEffectInstance mobEffectInstance = (MobEffectInstance) obj;
                            if (Objects.equals(mobEffectInstance.getEffect(), MobEffects.MINING_FATIGUE)) {
                                flag = false;
                                break;
                            }
                        }
                    }
                    break label81;
                }
            }
            flag = false;
        }
        if (!flag && pre.getPacket() instanceof ClientboundBlockUpdatePacket && Objects.equals(((ClientboundBlockUpdatePacket) pre.getPacket()).getBlockState().getBlock(), Blocks.BEDROCK) && !Objects.equals(WorldUtils.getBlockStateOrCached(((ClientboundBlockUpdatePacket) pre.getPacket()).getPos()).getBlock(), Blocks.BEDROCK)) {
            cachePrimary.put(((ClientboundBlockUpdatePacket) pre.getPacket()).getPos(), java.lang.System.currentTimeMillis());
            if (cache.getIfPresent(((ClientboundBlockUpdatePacket) pre.getPacket()).getPos()) != null) {
                long nowMs = java.lang.System.currentTimeMillis();
                Map map = cachePrimary.asMap();
                Map map2 = new LinkedHashMap();
                for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                    if (nowMs - ((Number) entry.getValue()).longValue() <= 8L && WorldUtils.horizontalBlockDistance((BlockPos) entry.getKey(), ((ClientboundBlockUpdatePacket) pre.getPacket()).getPos()) <= 5.0) {
                        map2.put(entry.getKey(), entry.getValue());
                    }
                }
                this.setCountExtra(this.getCount() + map2.keySet().size());
                NebulaChatLogger.logText("Flowstate stacks: " + this.getCount());
            }
        }
    }

    @Subscribe
    public final void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
        if (startAttack.getHitResult() instanceof BlockHitResult && !Objects.equals(WorldUtils.getBlockStateOrCached(((BlockHitResult) startAttack.getHitResult()).getBlockPos()).getBlock(), Blocks.BEDROCK)) {
            cache.put(((BlockHitResult) startAttack.getHitResult()).getBlockPos(), Unit.INSTANCE);
        }
    }

    static {
        INSTANCE = new MiningStatsFetcher();
        cache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
        cachePrimary = Caffeine.newBuilder().expireAfterWrite(2L, TimeUnit.SECONDS).build();
        PATTERN = new Regex("\u00a77Your \u00a7r\u00a7aPickobulus \u00a7r\u00a77destroyed \u00a7r\u00a7e(?<amount>[\\d,.]+) \u00a7r\u00a77blocks!");
        PATTERN_PRIMARY = new Regex("forge by ([\\d.]+)%");
        PATTERN_SECONDARY = new Regex("(^Unknown or incomplete command\\.)|^Unknown command. Type \"/help\" for help.");
        noneOption = MiningStatsFetcher.NoneOption.None;
        enabledFallback = true;
        countAux = 1;
        startedAt = Instant.Companion.getDISTANT_PAST();
        context = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        enabledExtra = false;
    }

    private boolean canHandleNoneOption(MiningStatsFetcher.NoneOption noneOption2) {
        if (!context.hasElapsed(true)) {
            return false;
        } else {
            this.setNoneOption(noneOption2);
            return true;
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String text = receive.getMessage().getString();
        MatchResult match = KotlinStringUtils.regexFind(PATTERN, text);
        if (match != null) {
            MatchGroup matchGroup = RegexExtensionsJDK8Kt.get(match.getGroups(), "amount");
            if (matchGroup == null) {
                return;
            }
            String value = matchGroup.getValue();
            if (value == null) {
                return;
            }
            Integer parsedInt = StringsKt.toIntOrNull(value);
            if (parsedInt == null) {
                return;
            }
            int idx = parsedInt;
            NebulaChatLogger.logText("Pickobulus destroyed " + idx + " blocks");
            this.setCountExtra(this.getCount() + idx);
        }
        MatchResult match2 = KotlinStringUtils.regexFind(PATTERN_SECONDARY, text);
        if (match2 != null && noneOption != MiningStatsFetcher.NoneOption.None) {
            NebulaChatLogger.logText("Unknown command, disabling mining speed fetcher");
            this.setNoneOption(MiningStatsFetcher.NoneOption.None);
            if (task != null) {
                task.run();
            }
            task = null;
            enabled = false;
            new MiningStatsFetcher.MiningStatsEvent.FetchFailed().postEvent();
        }
    }

    private void setNoneOption(MiningStatsFetcher.NoneOption noneOption2) {
        context.reset();
        noneOption = noneOption2;
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        Object obj = null;
        int idx = 0;
        enabledSecondary = true;
        String text = inventoryOpened.getInventory().getText();
        if (Objects.equals(text, "Stats & Equipment")) {
            ScreenSyncTracker.NamedEntry inventory = inventoryOpened.getInventory();
            String[] strs = new String[] { "Miscellaneous Stats" };
            Pair pair = SkyBlockMenuHelper.INSTANCE.resolvePair(inventory, strs);
            if (pair == null) {
                return;
            }
            ItemStack stack = (ItemStack) pair.component2();
            Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                String str = (String) item;
                list.add(NebulaRuntime.parseTextSecondary(str));
            }
            List list2 = (List) list;
            Iterable iterable2 = list2;
            Iterator it = iterable2.iterator();
            obj = null;
            while (it.hasNext()) {
                Object item2 = it.next();
                String text2 = (String) item2;
                if (text2.contains("\ue006 Cold Resistance ")) {
                    obj = item2;
                    break;
                }
            }
            String text3 = (String) obj;
            if ((String) obj == null) {
                distance = 0.0;
                enabledFallback = true;
                NebulaChatLogger.logText("Cold Resistance: " + distance);
                return;
            }
            String text4 = text3;
            Double parsedDouble = StringsKt.toDoubleOrNull(StringsKt.trim(KotlinStdlib.substringAfter(text4, "\ue006 Cold Resistance ", null, 2)).toString());
            distance = parsedDouble != null ? parsedDouble : 0.0;
            NebulaChatLogger.logText("Cold Resistance: " + distance);
            enabledFallback = true;
        } else if (Objects.equals(text, "Your Stats Breakdown")) {
            SkyBlockMenuHelper skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
            ScreenSyncTracker.NamedEntry inventory2 = inventoryOpened.getInventory();
            String[] strs2 = new String[] { "Mining Speed" };
            Pair pair2 = skyBlockMenuHelper.resolvePair(inventory2, strs2);
            if (pair2 == null) {
                return;
            }
            ItemStack stack2 = (ItemStack) pair2.component2();
            Iterable iterable3 = SkyBlockItemUtils.resolveItems(stack2);
            boolean matched;
            if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                matched = false;
            } else {
                Iterator it2 = iterable3.iterator();
                matched = false;
                while (it2.hasNext()) {
                    Object item3 = it2.next();
                    String text5 = (String) item3;
                    if (NebulaRuntime.parseTextSecondary(text5).contains("Flat:")) {
                        matched = true;
                        break;
                    }
                }
            }
            boolean matched2 = matched;
            Double value = this.resolveScoreForItemStack(stack2);
            if (value == null && !matched2) {
                return;
            }
            if (value != null) {
                double value2 = value.doubleValue();
                distancePrimary = value2;
            }
            label87: {
                NebulaChatLogger.logText("Base Mining Speed: " + distancePrimary);
                skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
                inventory2 = inventoryOpened.getInventory();
                String[] strs3 = new String[] { "Mining Spread" };
                Pair pair3 = skyBlockMenuHelper.resolvePair(inventory2, strs3);
                if (pair3 != null) {
                    ItemStack second = (ItemStack) pair3.getSecond();
                    if (second != null) {
                        Double value3 = this.resolveScoreForItemStack(second);
                        if (value3 != null) {
                            idx = (int) value3.doubleValue();
                            break label87;
                        }
                    }
                }
                idx = 0;
            }
            countFallback = idx;
            NebulaChatLogger.logText("Mining Spread: " + this.getCountSecondary());
            enabledFallback = true;
        }
    }

    @Subscribe
    public final void onCountHolderPrimary(PickaxeAbilityEvent.CountHolderPrimary countHolderPrimary) {
        switch(countHolderPrimary.getMiningAbilityKind()) {
            case MiningSpeedBoost:
                enabledAux = false;
                break;
            case SheerForce:
                enabledExtra = false;
        }
    }

    private void applyDistanceFallback(double doubleVal) {
        if (doubleVal != distanceExtra) {
            NebulaChatLogger.logText("Mining Speed in Mineshaft: " + doubleVal);
        }
        distanceExtra = doubleVal;
    }

    public final void applyTaskPrimary(Runnable task2) {
        if (enabled && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            enabled = false;
            this.applyTask(task2, true);
        } else {
            this.applyTask(task2);
        }
    }

    private Double resolveScoreForItemStack(ItemStack stack) {
        Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            String str = (String) item;
            list.add(NebulaRuntime.parseTextSecondary(str));
        }
        iterable = (List) list;
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item2 = it.next();
                String text = (String) item2;
                if (!text.contains("Flat:")) {
                    continue;
                }
                obj = (MatchResult) item2;
                break;
            }
        label37: {
            String text2 = (String) obj;
            if (text2 != null) {
                String text3 = KotlinStdlib.substringAfter(text2, "Flat:", null, 2);
                if (text3 != null) {
                    obj = text3;
                    break label37;
                }
            }
            obj = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
        }
        String text4 = (String) obj;
        obj = KotlinStringUtils.regexFind(new Regex("[\\d,.]+"), text4);
        if (obj != null) {
            String value = ((MatchResult) obj).getValue();
            if (value != null) {
                String text5 = value.replace(",", "");
                if (text5 != null) {
                    return StringsKt.toDoubleOrNull(text5);
                }
            }
        }
        return null;
    }

    private void applyNoneOption(ScreenSyncTracker.NamedEntry namedEntry) {
        Double value = null;
        SkyBlockMenuHelper skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
        String[] strs = new String[] { "Professional" };
        Pair pair = skyBlockMenuHelper.resolvePair(namedEntry, strs);
        if (pair != null) {
            Pair pair2 = pair;
            ItemStack stack = (ItemStack) pair2.component2();
            INSTANCE.applyDistanceSecondary(INSTANCE.resolveDistanceForItemStack(stack, "Gain +", " Mining Speed when mining"));
        }
        skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
        strs = new String[] { "Precision Mining" };
        Pair pair3 = skyBlockMenuHelper.resolvePair(namedEntry, strs);
        if (pair3 != null) {
            Pair pair4 = pair3;
            ItemStack stack2 = (ItemStack) pair4.component2();
            INSTANCE.applyEnabled(INSTANCE.canHandleItemStack(stack2));
        }
        skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
        strs = new String[] { "Mining Speed Boost" };
        Pair pair5 = skyBlockMenuHelper.resolvePair(namedEntry, strs);
        if (pair5 != null) {
            Pair pair6 = pair5;
            ItemStack stack3 = (ItemStack) pair6.component2();
            INSTANCE.applyDistancePrimary((INSTANCE.resolveDistanceForItemStack(stack3, "Grants +", "% \ue015 Mining Speed for") + (double) 100) / 100.0);
        }
        skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
        strs = new String[] { "Strong Arm" };
        Pair pair7 = skyBlockMenuHelper.resolvePair(namedEntry, strs);
        if (pair7 != null) {
            Pair pair8 = pair7;
            ItemStack stack4 = (ItemStack) pair8.component2();
            INSTANCE.applyDistance(INSTANCE.resolveDistanceForItemStack(stack4, "Gain +", " Mining Speed when mining"));
        }
        skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
        strs = new String[] { "Eager Adventurer" };
        Pair pair9 = skyBlockMenuHelper.resolvePair(namedEntry, strs);
        if (pair9 != null) {
            Pair pair10 = pair9;
            ItemStack stack5 = (ItemStack) pair10.component2();
            INSTANCE.applyDistanceFallback(INSTANCE.resolveDistanceForItemStack(stack5, "Grants +", " Mining Speed while in a"));
        }
        skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
        strs = new String[] { "Quick Forge" };
        Pair pair11 = skyBlockMenuHelper.resolvePair(namedEntry, strs);
        if (pair11 != null) {
            ItemStack stack6;
            label57: {
                Pair pair12 = pair11;
                stack6 = (ItemStack) pair12.component2();
                String formatted = KotlinStringUtils.joinToString(SkyBlockItemUtils.resolveItems(stack6), " ", ((kotlin.jvm.functions.Function1) str -> MiningStatsFetcher.resolveTextForLabel((java.lang.String) str)));
                MatchResult match = KotlinStringUtils.regexFind(PATTERN_PRIMARY, formatted);
                if (match != null) {
                    List groups = match.getGroupValues();
                    if (groups != null) {
                        String text = (String) groups.get(1);
                        if (text != null) {
                            value = StringsKt.toDoubleOrNull(text);
                            break label57;
                        }
                    }
                }
                value = null;
            }
            Double value2 = value;
            score = INSTANCE.canHandleItemStack(stack6) ? (value2 != null ? value2 : 0.0) / (double) 100 : 0.0;
        }
    }

    private void applyTask(Runnable task2, boolean flag) {
        task = task2;
        if (noneOption != MiningStatsFetcher.NoneOption.None) {
            if (!flag) {
                enabledPrimary = false;
            }
        } else {
            enabledPrimary = flag;
            count = 0;
            this.setNoneOption(MiningStatsFetcher.NoneOption.OpenStats);
            enabledSecondary = false;
            enabledFallback = false;
            new MiningStatsFetcher.MiningStatsEvent.FetchStarted().postEvent();
        }
    }

    private void updateState() {
        this.setNoneOption(MiningStatsFetcher.NoneOption.None);
        NebulaChatLogger.logText("Checked mining speeds.");
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        if (task != null) {
            task.run();
        }
        task = null;
        enabled = true;
        new MiningStatsFetcher.MiningStatsEvent.FetchCompleted().postEvent();
    }

    private double resolveDistanceForItemStack(ItemStack stack, String str, String str2) {
        boolean flag = false;
        if (!this.canHandleItemStack(stack)) {
            return 0.0;
        } else {
            Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
            Iterator it = iterable.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                Object item;
                label40: {
                    item = it.next();
                    String text = (String) item;
                    if (text.contains("Mining Speed")) {
                        CharSequence text2 = text;
                        if (new Regex("[0-9]").containsMatchIn(text2)) {
                            flag = true;
                            break label40;
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    obj = item;
                    break;
                }
            }
            obj = (String) obj;
            if ((String) obj != null) {
                obj = NebulaRuntime.parseTextSecondary((String) obj);
                if (obj != null) {
                    String text3 = (String) obj;
                    obj = StringsKt.toDoubleOrNull(StringsKt.trim(StringsKt.removeSurrounding(StringsKt.trim(text3).toString(), str, str2)).toString());
                    return obj != null ? ((Number)(obj)).doubleValue() : 0.0;
                }
            }
            return 0.0;
        }
    }

    private void applyEnabled(boolean flag) {
        if (flag != enabledNext) {
            NebulaChatLogger.logText("Precision Mining Enabled: " + flag);
        }
        enabledNext = flag;
    }

    private void setCountExtra(int idx) {
        startedAt = System.INSTANCE.now();
        countExtra = idx;
    }

    @Subscribe
    public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
        enabledSecondary = false;
    }

    public static enum NoneOption {

        None,
        OpenStats,
        ScanStats,
        OpenMiningStats,
        ScanMiningStats,
        OpenHotm,
        ScrollToBottom,
        ScanBottomPage,
        ScrollToTop,
        ScanTopPage;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }


   public abstract static class MiningStatsEvent extends ClientEvent {

      public static final class FetchStarted extends MiningStatsFetcher.MiningStatsEvent {
      }

      public static final class FetchCompleted extends MiningStatsFetcher.MiningStatsEvent {
      }

      public static final class FetchFailed extends MiningStatsFetcher.MiningStatsEvent {
      }
   }
}
