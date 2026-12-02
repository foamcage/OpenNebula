package zip.nebula.client.module.general;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.economy.tracker.ChocolateEggsEspFeature;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;

public final class ChocolateFactoryModule extends FeatureModule {
    public static final ChocolateFactoryModule INSTANCE = new ChocolateFactoryModule();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(ChocolateFactoryModule.class, "autoUpgrade", "getAutoUpgrade()Z", 0),
        new PropertyReference1Impl(ChocolateFactoryModule.class, "autoTower", "getAutoTower()Z", 0),
        new PropertyReference1Impl(ChocolateFactoryModule.class, "autoClickBunnies", "getAutoClickBunnies()Z", 0)
    };
    public static final String RABBIT_LABEL = "rabbit";
    public static final long timestamp = ColorKt.Color(0xFFC08457L);
    public static final SettingCategory generalCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getConfigManager(),
        "General",
        null,
        2,
        null
    );
    public static final ToggleSetting autoUpgradeSetting = SettingCategory.invokeWithDefaults(
        generalCategory, false, "Auto Upgrade Rabbits", null, null, null, 28, null
    );
    public static final ToggleSetting autoTowerSetting = SettingCategory.invokeWithDefaults(
        generalCategory, false, "Auto Activate Time Tower", null, null, null, 28, null
    );
    public static final ToggleSetting autoClickBunniesSetting = SettingCategory.invokeWithDefaults(
        generalCategory, false, "Auto Click Bonus Bunnies", null, null, null, 28, null
    );

    public static List items;
    public static final ArrayDeque pendingQueue = new ArrayDeque();
    public static final ArrayDeque secondaryPendingQueue = new ArrayDeque();
    public static int count = -1;
    public static Double amount;
    public static long secondaryTimestamp;
    public static int secondaryCount = -1;
    private static volatile boolean listsInitialized;

    public ChocolateFactoryModule() {
        super("General", "Chocolate Factory", "Optimal rabbit upgrades, Time Tower and bonus bunny clicking, and Hoppity egg ESP.");
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String getIconName() {
        return RABBIT_LABEL;
    }

    @Override
    public Color getAccentColor() {
        return ComposeGraphics.colorBox(this.getTimestamp());
    }

    @Override
    public List getEventListeners() {
        ensureListsInitialized();
        return items;
    }

    private static synchronized void ensureListsInitialized() {
        if (listsInitialized) {
            return;
        }
        items = CollectionsKt.listOf(new Object[]{INSTANCE, ChocolateEggsEspFeature.INSTANCE});
        listsInitialized = true;
    }

    boolean isAutoUpgradeEnabled() {
        return (Boolean) autoUpgradeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    boolean isAutoTowerEnabled() {
        return (Boolean) autoTowerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    boolean isAutoClickBunniesEnabled() {
        return (Boolean) autoClickBunniesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        ChocolateFactoryHandler.onChatReceive(receive);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        ChocolateFactoryHandler.onClientTick(this);
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        ChocolateFactoryHandler.onPacketPost(post);
    }

    public static final class StateSnapshot {
        public final double amount;
        public final int count;
        public final long timestamp;

        public StateSnapshot(double amount, int count, long timestamp) {
            this.amount = amount;
            this.count = count;
            this.timestamp = timestamp;
        }

        public final double getAmount() {
            return this.amount;
        }

        public final int getCount() {
            return this.count;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }
    }

    public static final class SecondaryStateSnapshot {
        public final int count;
        public final double amount;
        public final boolean enabled;
        public final long timestamp;
        public boolean secondaryEnabled;

        public SecondaryStateSnapshot(int count, double amount, boolean enabled, long timestamp) {
            this.count = count;
            this.amount = amount;
            this.enabled = enabled;
            this.timestamp = timestamp;
        }

        public final int getCount() {
            return this.count;
        }

        public final double getAmount() {
            return this.amount;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final boolean isSecondaryEnabled() {
            return this.secondaryEnabled;
        }

        public final void setSecondaryEnabled(boolean secondaryEnabled) {
            this.secondaryEnabled = secondaryEnabled;
        }
    }
}
