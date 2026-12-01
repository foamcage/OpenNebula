package zip.nebula.client.feature.dungeonutils.qol;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class AutoSellFeature implements FeatureBase {

    public static final AutoSellFeature INSTANCE = new AutoSellFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory autoSellCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Auto Sell", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Auto Sell", null, null, null, 28, null);

    public static final ToggleSetting dontSellMasterCpSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Dont sell Skeleton Master Chestplate", "Keeps only chestplates with at least 50% base stat boost and obtained from M7.", null, null, 24, null);

    public static final StringListSetting autoSellItemsSetting = FeatureBase.listSettingWithDefaults(INSTANCE, CollectionsKt.emptyList(), "Auto Sell Custom Items", null, 0, 0, null, null, 124, null);

    public static final Cache entryCache = Caffeine.newBuilder().expireAfterWrite(Duration.ofMillis(300L)).build();

    public static final List items;

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }





    private boolean getDontSellMasterCp() {
        return (Boolean) dontSellMasterCpSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        boolean flag = false;
        if (this.getEnabled() && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            Object containerScreen = screen instanceof ContainerScreen ? screen : null;
            if (screen instanceof ContainerScreen) {
                ContainerScreen containerScreen2 = ((ContainerScreen) containerScreen);
                String str = NebulaRuntime.parseTextSecondary(containerScreen2.getTitle().getString());
                String[] strs = new String[] { "Trades", "Booster Cookie", "Farm Merchant" };
                if (NebulaRuntime.isPayloadAlt(str, strs)) {
                    Iterable autoSellItems = this.getAutoSellItems();
                    Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(autoSellItems, 10));
                    for (Object item : autoSellItems) {
                        String text = (String) item;
                        list.add(StringsKt.trim(text).toString());
                    }
                    Iterable iterable = (List) list;
                    list = new ArrayList();
                    for (Object item2 : iterable) {
                        String text2 = (String) item2;
                        if (text2.length() > 0) {
                            list.add(item2);
                        }
                    }
                    List list2 = (List) list;
                    List list3 = CollectionsKt.plus(list2, items);
                    ChestMenu menu = (ChestMenu) containerScreen2.getMenu();
                    Iterable iterable2 = menu.slots.subList(54, 90);
                    Iterator it = iterable2.iterator();
                    containerScreen = null;
                    while (it.hasNext()) {
                        Object obj;
                        obj = it.next();
                        Slot slot = (Slot) obj;
                        label80: if (entryCache.getIfPresent(slot.index) == null && slot.hasItem()) {
                            String text3 = NebulaRuntime.parseTextSecondary(slot.getItem().getHoverName().getString());
                            if (INSTANCE.getDontSellMasterCp() && StringsKt.contains(text3, "Skeleton Master Chestplate", true)) {
                                CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(slot.getItem());
                                if (compoundTag != null && compoundTag.getIntOr("baseStatBoostPercentage", 0) >= 50 && compoundTag.getIntOr("item_tier", 0) == 10) {
                                    flag = false;
                                    break label80;
                                }
                            }
                            flag = NebulaRuntime.isCharSequenceAlt(text3, list3, true);
                        } else {
                            flag = false;
                        }
                        if (flag) {
                            containerScreen = obj;
                            break;
                        }
                    }
                    Object slot2 = (containerScreen);
                    if ((Slot)(containerScreen) != null) {
                        Slot slot3 = ((Slot) slot2);
                        entryCache.put(slot3.index, Unit.INSTANCE);
                        SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, menu, slot3.index, 0, null, 6, null);
                    }
                }
            }
        }
    }


    @Override
    public SettingCategory getSettingCategory() {
        return autoSellCategory;
    }











    private List getAutoSellItems() {
        return (List) autoSellItemsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(AutoSellFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(AutoSellFeature.class, "dontSellMasterCp", "getDontSellMasterCp()Z", 0), new PropertyReference1Impl(AutoSellFeature.class, "autoSellItems", "getAutoSellItems()Ljava/util/List;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        String[] strs = new String[] { "Enchanted Ice", "Health Potion", "Rotten", "Skeleton Grunt", "Cutlass", "Skeleton Lord", "Skeleton Soldier", "Zombie Soldier", "Zombie Knight", "Zombie Commander", "Zombie Lord", "Skeletor", "Super Heavy", "Heavy", "Sniper Helmet", "Dreadlord", "Earth Shard", "Zombie Commander Whip", "Machine Gun", "Sniper Bow", "Soulstealer Bow", "Silent Death", "Training Weight", "Health Potion VIII", "Health Potion 8", "Beating Heart", "Premium Flesh", "Mimic Fragment", "Enchanted Rotten Flesh", "Sign", "Enchanted Bone", "Defuse Kit", "Optical Lens", "Tripwire Hook", "Button", "Carpet", "Lever", "Diamond Atom", "Health Potion VIII Splash Potion", "Healing Potion 8 Splash Potion", "Healing Potion VIII Splash Potion", "Healing VIII Splash Potion", "Healing 8 Splash Potion", "Ancient Claw", "Karylle's Dairy", "Conjuring", "Candycomb", "Bouncy Helmet", "Bouncy Chestplate", "Bouncy Leggings", "Bouncy Boots", "Earthen Blade", "Skeleton Master" };
        items = CollectionsKt.listOf(strs);
    }

}
