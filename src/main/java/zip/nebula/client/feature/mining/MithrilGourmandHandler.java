package zip.nebula.client.feature.mining;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket.Handler;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.BossBarUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSeller;
import zip.nebula.client.feature.mining.block.GourmandEventParser;
import zip.nebula.client.feature.mining.block.GourmandSessionRunner;
import zip.nebula.client.feature.mining.commissions.DwarvenMineLocations;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.BlockTargetFilter;

public final class MithrilGourmandHandler extends SubTaskBase {

    public static final MithrilGourmandHandler INSTANCE = new MithrilGourmandHandler();
    public static final long TIMESTAMP = DurationKt.toDuration(10, DurationUnit.MINUTES);
    public static final long TIMESTAMP_PRIMARY = DurationKt.toDuration(30, DurationUnit.SECONDS);
    public static final Set itemSet = SetsKt.setOf(new String[] {
        "Dwarven Base Camp", "Glacite Tunnels", "Fossil Research Center", "Great Glacite Lake"
    });
    public static final Regex MATCH_PATTERN = new Regex(
        "EVENT MITHRIL GOURMAND ACTIVE IN (.+?) for (\\d{1,2}):([0-5]\\d)", RegexOption.IGNORE_CASE
    );
    public static final Regex MATCH_PATTERN_PRIMARY = new Regex("Don Expresso wants some Tasty Mithril from (?:the )?(.+?)\\.");
    public static final Regex MATCH_PATTERN_SECONDARY = new Regex("MITHRIL GOURMAND (?:ENDED|FAILED|COMPLETED)", RegexOption.IGNORE_CASE);
    public static final List items = CollectionsKt.listOf(new SubTaskBase[] {
        BazaarInstantSeller.INSTANCE, InventoryTaskManager.INSTANCE, AutoDrillRefuelTask.INSTANCE
    });

    public static String label;
    public static boolean enabled;
    public static final CooldownTimer context = new CooldownTimer(TIMESTAMP);
    public static List itemsPrimary;
    public static boolean enabledPrimary;
    public static String labelPrimary;
    public static Vec3 VEC;
    public static ItemStack itemStack;
    public static Settings settings;
    public static TravelOption travelOption;
    public static MiningTargetController contextPrimary;
    public static final VeinClaimCache contextSecondary = new VeinClaimCache(
        state -> matchesBlockState((BlockState) state)
    );
    public static int tickCounter;
    public static boolean ENABLED;
    public static boolean ENABLED_PRIMARY;
    public static boolean enabledSecondary;
    public static RotationHandle contextFallback;
    public static final CooldownTimer contextExtra = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
    public static final CooldownTimer contextAux = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
    public static final Cache cache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
    public static final Cache cachePrimary = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();

    public void setRunningPublic(boolean value) {
        this.setRunning(value);
    }

    public final boolean canHandleMithrilGourmandEntry(MithrilGourmandEntry entry) {
        return GourmandSessionRunner.canStartGourmand(this, entry);
    }

    @Override
    public void stopTask() {
        if (!this.isRunning()) {
            return;
        }
        this.setRunning(false);
        travelOption = null;
        settings = null;
        contextPrimary = null;
        tickCounter = 0;
        ENABLED = false;
        enabledSecondary = false;
        GourmandSessionRunner.stopMovementAndMining();
        cache.invalidateAll();
        cachePrimary.invalidateAll();
        super.stopTask();
    }

    @Override
    public void startTask(Object unit, Object taskSettings) {
        this.executeNativeUnit((Unit) unit, (Settings) taskSettings);
    }

    public void executeNativeUnit(Unit unit, Settings newSettings) {
        GourmandSessionRunner.startSession(this, newSettings);
    }

    @Override
    public List getActiveListeners() {
        return items;
    }

    public final boolean isReadyPrimary() {
        return travelOption == TravelOption.Mine
            && !AutoDrillRefuelTask.INSTANCE.isRunning()
            && !PickaxeAbilityManager.INSTANCE.isStateSecondary()
            && !MiningStatsFetcher.INSTANCE.isEnabledAux();
    }

    public final String getLabel() {
        return travelOption != null ? travelOption.getLabel() : null;
    }

    public static final boolean matchesBlockState(BlockState blockState) {
        if (contextPrimary == null) {
            return false;
        }
        BlockTargetFilter blockSelector = contextPrimary.getBlockSelector();
        return blockSelector != null && blockSelector.matchesBlockState(blockState);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        GourmandEventParser.onReceiveChat(receive);
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        label = null;
        enabled = false;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        GourmandSessionRunner.onClientTick(this);
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        VEC = null;
        itemStack = null;
        ENABLED_PRIMARY = false;
    }

    public static final class Settings {

        public static final int COUNT = AutoDrillRefuelTask.Settings.COUNT
            | MacroTravelSettings.COUNT
            | BlockMiningController.MiningSettings.COUNT
            | ToggleSetting.STABILITY_FLAGS
            | DropdownSetting.COUNT
            | SettingCategory.STABILITY_FLAGS;

        public final MithrilGourmandEntry config;
        public final int pickaxeSlot;
        public final BlockMiningController.MiningSettings mining;
        public final MacroTravelSettings travelModes;
        public final Ability ability;
        public final Refuel refuel;
        public final Function1 spots;
        public final boolean returnBack;

        public Settings(
            MithrilGourmandEntry config,
            int pickaxeSlot,
            BlockMiningController.MiningSettings mining,
            MacroTravelSettings travelModes,
            Ability ability,
            Refuel refuel,
            Function1 spots,
            boolean returnBack
        ) {
            this.config = config;
            this.pickaxeSlot = pickaxeSlot;
            this.mining = mining;
            this.travelModes = travelModes;
            this.ability = ability;
            this.refuel = refuel;
            this.spots = spots;
            this.returnBack = returnBack;
        }

        public Settings(
            MithrilGourmandEntry config,
            int pickaxeSlot,
            BlockMiningController.MiningSettings mining,
            MacroTravelSettings travelModes,
            Ability ability,
            Refuel refuel,
            Function1 spots,
            boolean returnBack,
            int mask,
            DefaultConstructorMarker marker
        ) {
            this(
                config,
                pickaxeSlot,
                mining,
                travelModes,
                resolveMaskedAbility(ability, mask),
                resolveMaskedRefuel(refuel, mask),
                resolveMaskedSpots(spots, mask),
                (mask & 128) == 0 && returnBack
            );
        }

        private static Ability resolveMaskedAbility(Ability ability, int mask) {
            return (mask & 16) != 0 ? null : ability;
        }

        private static Refuel resolveMaskedRefuel(Refuel refuel, int mask) {
            return (mask & 32) != 0 ? null : refuel;
        }

        private static Function1 resolveMaskedSpots(Function1 spots, int mask) {
            if ((mask & 64) != 0) {
                return zone -> (List) DwarvenMineLocations.getAREA_WAYPOINTS().get((String) zone);
            }
            return spots;
        }

        public Settings(
            MithrilGourmandEntry config,
            int pickaxeSlot,
            BlockMiningController.MiningSettings mining,
            MacroTravelSettings travelModes,
            Ability ability,
            Refuel refuel,
            Function1 spots
        ) {
            this(config, pickaxeSlot, mining, travelModes, ability, refuel, spots, false, 128, null);
        }

        public Settings(
            MithrilGourmandEntry config,
            int pickaxeSlot,
            BlockMiningController.MiningSettings mining,
            MacroTravelSettings travelModes,
            Ability ability,
            Refuel refuel,
            boolean returnBack
        ) {
            this(config, pickaxeSlot, mining, travelModes, ability, refuel, null, returnBack, 64, null);
        }

        public final MithrilGourmandEntry getConfig() { return this.config; }
        public final int getPickaxeSlot() { return this.pickaxeSlot; }
        public final BlockMiningController.MiningSettings getMining() { return this.mining; }
        public final MacroTravelSettings getTravelModes() { return this.travelModes; }
        public final Ability getAbility() { return this.ability; }
        public final Refuel getRefuel() { return this.refuel; }
        public final Function1 getSpots() { return this.spots; }
        public final boolean isReturnBack() { return this.returnBack; }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Settings that)) {
                return false;
            }
            return this.pickaxeSlot == that.pickaxeSlot
                && this.returnBack == that.returnBack
                && Objects.equals(this.config, that.config)
                && Objects.equals(this.mining, that.mining)
                && Objects.equals(this.travelModes, that.travelModes)
                && Objects.equals(this.ability, that.ability)
                && Objects.equals(this.refuel, that.refuel)
                && Objects.equals(this.spots, that.spots);
        }

        @Override
        public int hashCode() {
            int result = this.config.hashCode();
            result = result * 31 + Integer.hashCode(this.pickaxeSlot);
            result = result * 31 + this.mining.hashCode();
            result = result * 31 + this.travelModes.hashCode();
            result = result * 31 + (this.ability == null ? 0 : this.ability.hashCode());
            result = result * 31 + (this.refuel == null ? 0 : this.refuel.hashCode());
            result = result * 31 + this.spots.hashCode();
            return result * 31 + Boolean.hashCode(this.returnBack);
        }

        @Override
        public String toString() {
            return "Settings(config=" + this.config
                + ", pickaxeSlot=" + this.pickaxeSlot
                + ", mining=" + this.mining
                + ", travelModes=" + this.travelModes
                + ", ability=" + this.ability
                + ", refuel=" + this.refuel
                + ", spots=" + this.spots
                + ", returnBack=" + this.returnBack + ")";
        }
    }

    public static final class Refuel {

        @JvmField
        public static final int COUNT = AutoDrillRefuelTask.Settings.COUNT;

        public final int threshold;
        public final AutoDrillRefuelTask.Settings settings;

        public Refuel(int threshold, AutoDrillRefuelTask.Settings settings) {
            this.threshold = threshold;
            this.settings = settings;
        }

        public final int getThreshold() { return this.threshold; }
        public final AutoDrillRefuelTask.Settings getSettings() { return this.settings; }

        @Override
        public boolean equals(Object other) {
            return this == other
                || (other instanceof Refuel that
                    && this.threshold == that.threshold
                    && Objects.equals(this.settings, that.settings));
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(this.threshold) * 31 + this.settings.hashCode();
        }

        @Override
        public String toString() {
            return "Refuel(threshold=" + this.threshold + ", settings=" + this.settings + ")";
        }
    }

    public static final class Ability {

        public final boolean blueCheese;
        public final int minPickobulusBlocks;
        public final double minManaPercent;

        public Ability(boolean blueCheese, int minPickobulusBlocks, double minManaPercent) {
            this.blueCheese = blueCheese;
            this.minPickobulusBlocks = minPickobulusBlocks;
            this.minManaPercent = minManaPercent;
        }

        public Ability(boolean blueCheese, int minPickobulusBlocks, double minManaPercent, int mask, DefaultConstructorMarker marker) {
            this(blueCheese, minPickobulusBlocks, (mask & 4) != 0 ? 0.9 : minManaPercent);
        }

        public Ability(boolean blueCheese, int minPickobulusBlocks) {
            this(blueCheese, minPickobulusBlocks, 0.0, 4, null);
        }

        public final boolean isBlueCheese() { return this.blueCheese; }
        public final int getMinPickobulusBlocks() { return this.minPickobulusBlocks; }
        public final double getMinManaPercent() { return this.minManaPercent; }

        @Override
        public boolean equals(Object other) {
            return this == other
                || (other instanceof Ability that
                    && this.blueCheese == that.blueCheese
                    && this.minPickobulusBlocks == that.minPickobulusBlocks
                    && Double.compare(this.minManaPercent, that.minManaPercent) == 0);
        }

        @Override
        public int hashCode() {
            int result = Boolean.hashCode(this.blueCheese);
            result = result * 31 + Integer.hashCode(this.minPickobulusBlocks);
            return result * 31 + Double.hashCode(this.minManaPercent);
        }

        @Override
        public String toString() {
            return "Ability(blueCheese=" + this.blueCheese
                + ", minPickobulusBlocks=" + this.minPickobulusBlocks
                + ", minManaPercent=" + this.minManaPercent + ")";
        }
    }

    public static final class MithrilGourmandEntry {

        public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
            new PropertyReference1Impl(MithrilGourmandEntry.class, "participate", "getParticipate()Z", 0),
            new PropertyReference1Impl(MithrilGourmandEntry.class, "turnInTime", "getTurnInTime()I", 0),
            new PropertyReference1Impl(MithrilGourmandEntry.class, "sellInventory", "getSellInventory()Z", 0)
        };

        public static final int COUNT = ToggleSetting.STABILITY_FLAGS
            | DropdownSetting.COUNT
            | SettingCategory.STABILITY_FLAGS;

        public final SettingCategory mithrilGourmand;
        public final Function0 function;
        public final ToggleSetting participateDelegate;
        public final DropdownSetting turnInTimeDelegate;
        public final ToggleSetting sellInventoryDelegate;

        public MithrilGourmandEntry(FeatureBase featureBase, Function0 hiddenCondition) {
            this.mithrilGourmand = featureBase.getSettingCategory().resolveSettingCategory("Mithril Gourmand");
            this.function = () -> featureBase.hasRequiredRole() || (Boolean) hiddenCondition.invoke();
            this.participateDelegate = SettingCategory.invokeWithDefaults(
                this.mithrilGourmand,
                false,
                "Participate in Mithril Gourmand",
                "Leave to mine the event zone and turn in Tasty Mithril to Don Expresso",
                this.function,
                null,
                16,
                null
            );
            Function0 subSettingHidden = () -> (Boolean) this.function.invoke() || !this.isReady();
            this.turnInTimeDelegate = SettingCategory.invokeWithDefaultsExtra(
                this.mithrilGourmand,
                0,
                "Turn In Time",
                "When to turn in the Tasty Mithril",
                new String[] { "1 minute", "20 seconds" },
                subSettingHidden,
                null,
                32,
                null
            );
            this.sellInventoryDelegate = SettingCategory.invokeWithDefaults(
                this.mithrilGourmand,
                false,
                "Sell Inventory",
                "Once at the event zone, sell the inventory on the Bazaar to make room for Tasty Mithril. Requires the Cookie Buff.",
                subSettingHidden,
                null,
                16,
                null
            );
        }

        public MithrilGourmandEntry(FeatureBase featureBase, Function0 hiddenCondition, int mask, DefaultConstructorMarker marker) {
            this(featureBase, (mask & 2) != 0 ? () -> false : hiddenCondition);
        }

        public MithrilGourmandEntry(FeatureBase featureBase) {
            this(featureBase, null, 2, null);
        }

        public final long getTimestamp() {
            return this.getTurnInTime() == 1
                ? DurationKt.toDuration(20, DurationUnit.SECONDS)
                : DurationKt.toDuration(1, DurationUnit.MINUTES);
        }

        public final boolean getSellInventory() {
            return (Boolean) this.sellInventoryDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
        }

        private boolean getParticipate() {
            return (Boolean) this.participateDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
        }

        private int getTurnInTime() {
            return ((Number) this.turnInTimeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
        }

        public final boolean isReady() {
            return this.getParticipate() && !(Boolean) this.function.invoke();
        }
    }

    public enum TravelOption {
        Travel("Traveling to the event"),
        Sell("Selling inventory"),
        Mine("Mining Tasty Mithril"),
        TurnIn("Turning in Tasty Mithril"),
        Restore("Restoring hotbar"),
        Return("Returning");

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
        public final String label;

        TravelOption(String label) {
            this.label = label;
        }

        public final String getLabel() {
            return this.label;
        }
    }

    public static final class GourmandProgressTracker {

        public static final GourmandProgressTracker INSTANCE = new GourmandProgressTracker();
        public static final Map lookupMap = new LinkedHashMap();
        public static final Holder holder = new Holder();

        private void putAndPublish(UUID uuid, Bar bar) {
            lookupMap.put(uuid, bar);
            new BossBarUpdateEvent(uuid, bar.getName(), bar.getProgress()).postEvent();
        }

        public final List getItems() {
            Collection<Component> names = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(lookupMap.values(), 10));
            for (Object item : lookupMap.values()) {
                names.add(((Bar) item).getName());
            }
            return (List) names;
        }

        @Subscribe
        public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
            lookupMap.clear();
        }

        @Subscribe
        public final void onPost(PacketProcessEvent.Post post) {
            if (post.getPacket() instanceof ClientboundBossEventPacket bossPacket) {
                bossPacket.dispatch(holder);
            }
        }

        public static final Map getLookupMap() {
            return lookupMap;
        }

        public record Bar(Component name, float progress) {

            public Component getName() {
                return this.name;
            }

            public float getProgress() {
                return this.progress;
            }

            public Bar withProgress(float updatedProgress) {
                return new Bar(this.name, updatedProgress);
            }

            public Bar withName(Component updatedName) {
                return new Bar(updatedName, this.progress);
            }
        }

        public static final class Holder implements Handler {

            @Override
            public void updateProgress(UUID uuid, float progress) {
                Bar existing = (Bar) lookupMap.get(uuid);
                if (existing != null) {
                    INSTANCE.putAndPublish(uuid, existing.withProgress(progress));
                }
            }

            @Override
            public void updateName(UUID uuid, Component name) {
                Bar existing = (Bar) lookupMap.get(uuid);
                if (existing != null) {
                    INSTANCE.putAndPublish(uuid, existing.withName(name));
                }
            }

            @Override
            public void remove(UUID uuid) {
                lookupMap.remove(uuid);
            }

            @Override
            public void add(
                UUID uuid,
                Component name,
                float progress,
                BossBarColor color,
                BossBarOverlay overlay,
                boolean darkenScreen,
                boolean playBossMusic,
                boolean createWorldFog
            ) {
                INSTANCE.putAndPublish(uuid, new Bar(name, progress));
            }
        }
    }
}
