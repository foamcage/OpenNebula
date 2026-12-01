package zip.nebula.client.feature.dungeonutils.leap;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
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
import zip.nebula.client.event.InventoryEvents.ContainerKeyEvent;
import zip.nebula.client.event.InventoryEvents.ContainerTooltipEvent;
import zip.nebula.client.event.InputEvents.RawKeyEvent;
import zip.nebula.client.event.InputEvents.ScreenMouseClickedEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.event.RenderEvents.ScreenRenderPreEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayerDisplayMode;
public final class SpiritLeapMenuFeature implements FeatureBase {

    public static final SpiritLeapMenuFeature INSTANCE = new SpiritLeapMenuFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory spiritLeapMenuCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Spirit Leap Menu", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Custom Leap Menu", null, null, ((kotlin.jvm.functions.Function1) boolVal -> SpiritLeapMenuFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), 12, null);

    public static final SliderSetting scaleSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Leap Menu Scale", null, 0.5, 2.0, 2, null, ((kotlin.jvm.functions.Function0) SpiritLeapMenuFeature::shouldMenuReadyAlt), null, 324, null);

    public static final DropdownSetting sortingDelegate;

    public static final List items;

    public static final ToggleSetting fillEmptyDelegate;

    public static final ToggleSetting showDoorOpenerDelegate;

    public static final ToggleSetting mapLeapDelegate;

    public static final ToggleSetting mapLeapAfterBloodDelegate;

    public static final SliderSetting mapLeapScaleDelegate;

    public static final ToggleSetting keyboardDelegate;

    public static final DropdownSetting keyModeDelegate;

    public static final List secondaryItems;

    public static final Map entries;

    public static final Set secondaryEntries;

    public static final boolean shouldMenuReady() {
        return !INSTANCE.getEnabled() || !INSTANCE.getMapLeap();
    }

    private boolean getMapLeap() {
        return (Boolean) mapLeapDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    @Subscribe
    private void onScreenRenderPreEvent(ScreenRenderPreEvent screenRenderPreEvent) {
        if (this.isMenuReady() && screenRenderPreEvent.getScreen() == MinecraftAccessor.getInstance().gui.screen()) {
            screenRenderPreEvent.cancel();
            if (this.shouldMenuReadySecondary()) {
                Iterable items2 = this.getItems();
                Collection list = new ArrayList();
                for (Object item : items2) {
                    LeapPlayer leapPlayer = (LeapPlayer) item;
                    String str = leapPlayer != null ? leapPlayer.getName() : null;
                    if (str != null) {
                        String text = str;
                        list.add(text);
                    }
                }
                SpiritLeapOverlay.INSTANCE.updateChestMenu((List) list, screenRenderPreEvent.getMouseX(), screenRenderPreEvent.getMouseY());
            } else {
                SpiritLeapOverlay.INSTANCE.updateChestMenuSecondary(this.getItems(), screenRenderPreEvent.getMouseX(), screenRenderPreEvent.getMouseY());
            }
            SpiritLeapOverlay.INSTANCE.setGuiGraphics(screenRenderPreEvent.getGraphics());
        } else {
            SpiritLeapOverlay.INSTANCE.updateChestMenu();
        }
    }

    private boolean getMapLeapAfterBlood() {
        return (Boolean) mapLeapAfterBloodDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public final boolean isMenuReady() {
        return this.getEnabled() && SpiritLeapFeature.INSTANCE.getSecondaryActive() != null;
    }

    public final boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private void updateEntry(LeapPlayer leapPlayer) {
        if (!SpiritLeapFeature.INSTANCE.isEntry() && leapPlayer != null) {
            if (leapPlayer.isDead()) {
                SpiritLeapFeature.INSTANCE.shouldSpiritLeap("menu", leapPlayer.getName() + " is dead");
            } else if (SpiritLeapFeature.INSTANCE.resolveCount(leapPlayer.getName()) == null) {
                SpiritLeapFeature.INSTANCE.shouldSpiritLeap("menu", leapPlayer.getName() + " is not available in the server menu yet");
            } else {
                SpiritLeapFeature.applyWithDefaults(SpiritLeapFeature.INSTANCE, leapPlayer.getName(), "menu", true, null, 8, null);
            }
        }
    }


    private boolean canHandleHandler(Function1 callback) {
        int idx = 0;
        if (!this.getKeyboard()) {
            return false;
        } else {
            if (this.getKeyMode() == 0) {
                List list = secondaryItems;
                int index = 0;
                Iterator it = list.iterator();
                int index2;
                index2 = -1;
                while (it.hasNext()) {
                    Object obj = it.next();
                    KeybindSetting keybindSetting = (KeybindSetting) obj;
                    if ((Boolean) callback.invoke(keybindSetting.getValue())) {
                        index2 = index;
                        break;
                    }
                    index++;
                }
                int index3 = index2;
                if (index3 < 0) {
                    return false;
                }
                this.updateCount(index3);
            } else {
                Iterable entries2 = entries.entrySet();
                Iterator it2 = entries2.iterator();
                while (true) {
                    Object item2;
                    if (it2.hasNext()) {
                        Object item3 = it2.next();
                        Entry entry = (Entry) item3;
                        if (!(Boolean) callback.invoke(((KeybindSetting) entry.getValue()).getValue())) {
                            continue;
                        }
                        item2 = (Entry) item3;
                    } else {
                        item2 = null;
                    }
                    if (item2 == null) {
                        return false;
                    }
                    String key = (String) ((java.util.Map.Entry)(item2)).getKey();
                    if (key == null) {
                        return false;
                    }
                    String str = key;
                    List list2 = SpiritLeapTargetSelector.invokeWithDefaults(SpiritLeapTargetSelector.INSTANCE, SpiritLeapFeature.INSTANCE.getItemsAlt(), str, false, 4, null);
                    if (list2.size() != 1) {
                        SpiritLeapFeature.INSTANCE.shouldSpiritLeap("class key", str + " matched " + list2.size() + " living teammates");
                    } else {
                        List items2 = this.getItems();
                        int index4 = 0;
                        label73: {
                            for (Object item : items2) {
                                LeapPlayer leapPlayer = (LeapPlayer) item;
                                if (Objects.equals(leapPlayer != null ? leapPlayer.getName() : null, ((LeapPlayer) CollectionsKt.single(list2)).getName())) {
                                    idx = index4;
                                    break label73;
                                }
                                index4++;
                            }
                            idx = -1;
                        }
                        int index5 = idx;
                        if (index5 < 0) {
                            SpiritLeapFeature.INSTANCE.shouldSpiritLeap("class key", ((LeapPlayer) CollectionsKt.single(list2)).getName() + " has no position in your custom order");
                        } else {
                            this.updateCount(index5);
                        }
                    }
                    break;
                }
            }
            return true;
        }
    }

    @Subscribe
    private void onContainerTooltipEvent(ContainerTooltipEvent containerTooltipEvent) {
        if (this.isMenuReady()) {
            containerTooltipEvent.cancel();
        }
    }

    private int getSorting() {
        return ((Number) sortingDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    private boolean shouldMenuReadySecondary() {
        return this.getMapLeap() && DungeonBossPhaseTracker.INSTANCE.isActive() && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() && (!this.getMapLeapAfterBlood() || AutoLeapFeature.INSTANCE.isActive());
    }

    private boolean getFillEmpty() {
        return (Boolean) fillEmptyDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }




    public static final boolean shouldMenuReadyAlt() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldMenuReadyFallback() {
        return !INSTANCE.getEnabled() || !INSTANCE.getKeyboard() || INSTANCE.getKeyMode() != 0;
    }

    public static final boolean shouldMenuReadyExtra() {
        return !INSTANCE.getEnabled() || INSTANCE.getSorting() != DungeonPlayerDisplayMode.CUSTOM.ordinal();
    }

    public static final boolean shouldMenuReadyAuxiliary() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldMenuReadyExtended() {
        return !INSTANCE.getEnabled() || !INSTANCE.getMapLeap();
    }

    public final Number getMapLeapScale() {
        return (Number) mapLeapScaleDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    @Subscribe
    private void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
        SpiritLeapOverlay.INSTANCE.updateChestMenu();
    }

    public static final boolean shouldMenuReadyDeferred() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean canHandleKey(Key key, ScreenMouseClickedEvent screenMouseClickedEvent, Keybind keybind) {
        return keybind.isKey(key, screenMouseClickedEvent.getClick().modifiers());
    }


    private boolean getKeyboard() {
        return (Boolean) keyboardDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public static final boolean shouldMenuReadyPending() {
        return !INSTANCE.getEnabled();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return spiritLeapMenuCategory;
    }











    @Subscribe
    private void onScreenMouseClickedEvent(ScreenMouseClickedEvent screenMouseClickedEvent) {
        if (this.isMenuReady() && screenMouseClickedEvent.getScreen() == MinecraftAccessor.getInstance().gui.screen()) {
            screenMouseClickedEvent.cancel();
            Key orCreate = Type.MOUSE.getOrCreate(screenMouseClickedEvent.getClick().button());
            if (!this.canHandleHandler(((kotlin.jvm.functions.Function1) keybind -> SpiritLeapMenuFeature.canHandleKey(orCreate, screenMouseClickedEvent, (Keybind) keybind)))) {
                if (screenMouseClickedEvent.getClick().button() == 0) {
                    if (!this.shouldMenuReadySecondary()) {
                        this.updateCount(this.resolveCount(screenMouseClickedEvent.getClick().x(), screenMouseClickedEvent.getClick().y()));
                    } else {
                        Object spiritLeapOverlay = SpiritLeapOverlay.INSTANCE;
                        double value = screenMouseClickedEvent.getClick().x();
                        double value2 = screenMouseClickedEvent.getClick().y();
                        Iterable items2 = this.getItems();
                        double value3 = value2;
                        double value4 = value;
                        SpiritLeapOverlay spiritLeapOverlay2 = ((SpiritLeapOverlay) spiritLeapOverlay);
                        Collection list = new ArrayList();
                        for (Object item : items2) {
                            LeapPlayer leapPlayer = (LeapPlayer) item;
                            String str = leapPlayer != null ? leapPlayer.getName() : null;
                            if (str != null) {
                                String text = str;
                                list.add(text);
                            }
                        }
                        List list2 = (List) list;
                        String text2 = spiritLeapOverlay2.resolveRect(value4, value3, list2);
                        if (text2 != null) {
                            String text3 = text2;
                            Iterable items3 = this.getItems();
                            Iterator it = items3.iterator();
                            spiritLeapOverlay = null;
                            while (it.hasNext()) {
                                    Object obj = it.next();
                                    LeapPlayer leapPlayer2 = (LeapPlayer) obj;
                                    if (!Objects.equals(leapPlayer2 != null ? leapPlayer2.getName() : null, text3)) {
                                        continue;
                                    }
                                    spiritLeapOverlay = obj;
                                    break;
                                }
                            this.updateEntry((LeapPlayer)(spiritLeapOverlay));
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        secondaryEntries.clear();
        SpiritLeapOverlay.INSTANCE.updateChestMenu();
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(SpiritLeapMenuFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(SpiritLeapMenuFeature.class, "scale", "getScale()Ljava/lang/Number;", 0), new PropertyReference1Impl(SpiritLeapMenuFeature.class, "sorting", "getSorting()I", 0), new PropertyReference1Impl(SpiritLeapMenuFeature.class, "fillEmpty", "getFillEmpty()Z", 0), new PropertyReference1Impl(SpiritLeapMenuFeature.class, "showDoorOpener", "getShowDoorOpener()Z", 0), new PropertyReference1Impl(SpiritLeapMenuFeature.class, "mapLeap", "getMapLeap()Z", 0), new PropertyReference1Impl(SpiritLeapMenuFeature.class, "mapLeapAfterBlood", "getMapLeapAfterBlood()Z", 0), new PropertyReference1Impl(SpiritLeapMenuFeature.class, "mapLeapScale", "getMapLeapScale()Ljava/lang/Number;", 0), new PropertyReference1Impl(SpiritLeapMenuFeature.class, "keyboard", "getKeyboard()Z", 0), new PropertyReference1Impl(SpiritLeapMenuFeature.class, "keyMode", "getKeyMode()I", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        FeatureBase featureBase = INSTANCE;
        String[] strs = new String[] { "Class", "Name", "Odin", "Custom", "No Sorting" };
        sortingDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Leap Sorting", null, strs, ((kotlin.jvm.functions.Function0) SpiritLeapMenuFeature::shouldMenuReadyAuxiliary), null, 36, null);
        String[] strs2 = new String[] { "Top Left", "Top Right", "Bottom Left", "Bottom Right" };
        Iterable iterable = CollectionsKt.listOf(strs2);
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            String str = (String) item;
            list.add(FeatureBase.textSettingWithDefaults(INSTANCE, "", str + " Player", "Exact name or class. Empty leaves this position unused unless Fill Empty is enabled.", 0, ((kotlin.jvm.functions.Function0) SpiritLeapMenuFeature::shouldMenuReadyNext), null, 40, null));
        }
        items = (List) list;
        fillEmptyDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Fill Empty Leap Positions", null, ((kotlin.jvm.functions.Function0) SpiritLeapMenuFeature::shouldMenuReadyExtra), null, 20, null);
        showDoorOpenerDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Highlight Door Opener", null, ((kotlin.jvm.functions.Function0) SpiritLeapMenuFeature::shouldMenuReadyPrevious), null, 20, null);
        mapLeapDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Map Leap", "Shows the dungeon map instead of the leap menu in clear. Click a teammate on it to leap to them.", ((kotlin.jvm.functions.Function0) SpiritLeapMenuFeature::shouldMenuReadyDeferred), null, 16, null);
        mapLeapAfterBloodDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Map Leap After Blood Only", "Keeps the normal leap menu until Blood opens.", ((kotlin.jvm.functions.Function0) SpiritLeapMenuFeature::shouldMenuReady), null, 16, null);
        mapLeapScaleDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.5, "Map Leap Scale", null, 0.5, 3.0, 1, null, ((kotlin.jvm.functions.Function0) SpiritLeapMenuFeature::shouldMenuReadyExtended), null, 324, null);
        keyboardDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Leap Menu Keys", null, ((kotlin.jvm.functions.Function0) SpiritLeapMenuFeature::shouldMenuReadyPending), null, 20, null);
        featureBase = INSTANCE;
        String[] strs3 = new String[] { "Corners", "Classes" };
        keyModeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Leap Key Mode", null, strs3, ((kotlin.jvm.functions.Function0) SpiritLeapMenuFeature::shouldMenuReadyLatest), null, 36, null);
        String[] strs4 = new String[] { "Top Left", "Top Right", "Bottom Left", "Bottom Right" };
        Iterable iterable2 = CollectionsKt.listOf(strs4);
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
        int idx = 0;
        for (Object item2 : iterable2) {
            int index = idx++;
            if (index < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            String str2 = (String) item2;
            list.add(FeatureBase.keybindSettingWithDefaults(INSTANCE, Type.KEYSYM.getOrCreate(49 + index), str2 + " Key", null, null, ((kotlin.jvm.functions.Function0) SpiritLeapMenuFeature::shouldMenuReadyFallback), null, 44, null));
        }
        secondaryItems = (List) list;
        String[] strs5 = new String[] { "Archer", "Berserk", "Healer", "Mage", "Tank" };
        Iterable iterable3 = CollectionsKt.listOf(strs5);
        LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable3, 10)), 16));
        Map map2 = map;
        for (Object item3 : iterable3) {
            String str3 = (String) item3;
            KeybindSetting keybindSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputConstants.UNKNOWN, str3 + " Key", null, null, ((kotlin.jvm.functions.Function0) SpiritLeapMenuFeature::shouldMenuReadyCached), null, 44, null);
            map2.put(item3, keybindSetting);
        }
        entries = map2;
        secondaryEntries = new LinkedHashSet();
    }

    public static final boolean shouldMenuReadyCached() {
        return !INSTANCE.getEnabled() || !INSTANCE.getKeyboard() || INSTANCE.getKeyMode() != 1;
    }

    public final int resolveCount(double doubleVal, double doubleVal2) {
        return (doubleVal2 >= (double) MinecraftAccessor.getInstance().getWindow().getGuiScaledHeight() / 2.0 ? 2 : 0) + (doubleVal >= (double) MinecraftAccessor.getInstance().getWindow().getGuiScaledWidth() / 2.0 ? 1 : 0);
    }

    public final boolean getShowDoorOpener() {
        return (Boolean) showDoorOpenerDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public static final boolean shouldMenuReadyLatest() {
        return !INSTANCE.getEnabled() || !INSTANCE.getKeyboard();
    }

    private void updateCount(int idx) {
        this.updateEntry((LeapPlayer) CollectionsKt.getOrNull(this.getItems(), idx));
    }

    public static final boolean canHandleKeyAlt(Key key, ContainerKeyEvent containerKeyEvent, Keybind keybind) {
        return keybind.isKey(key, containerKeyEvent.getInput().modifiers());
    }

    public final String resolveText(int idx, LeapPlayer leapPlayer) {
        String str;
        if (!this.getKeyboard()) {
            str = "";
        } else {
            Keybind keybind;
            if (this.getKeyMode() == 0) {
                keybind = (Keybind) ((KeybindSetting) secondaryItems.get(idx)).getValue();
            } else {
                KeybindSetting keybindSetting = (KeybindSetting) entries.get(leapPlayer != null ? leapPlayer.getClassName() : null);
                keybind = keybindSetting != null ? (Keybind) keybindSetting.getValue() : null;
            }
            label42: {
                if (keybind != null) {
                    Keybind keybind2 = keybind;
                    Keybind keybind3 = !keybind2.isState() ? keybind2 : null;
                    if (keybind3 != null) {
                        str = keybind3.getText();
                        break label42;
                    }
                }
                str = null;
            }
            if (str == null) {
                str = "";
            }
        }
        return str;
    }

    public final List getItems() {
        List itemsAlt = SpiritLeapFeature.INSTANCE.getItemsAlt();
        DungeonPlayerDisplayMode dungeonPlayerDisplayMode = (DungeonPlayerDisplayMode) DungeonPlayerDisplayMode.getEntries().get(this.getSorting());
        Iterable iterable = items;
        DungeonPlayerDisplayMode dungeonPlayerDisplayMode2 = dungeonPlayerDisplayMode;
        List list = itemsAlt;
        Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            TextSetting textSetting = (TextSetting) item;
            list2.add((String) textSetting.getValue());
        }
        List list3 = (List) list2;
        return SpiritLeapTargetSelector.INSTANCE.collectItems(list, dungeonPlayerDisplayMode2, list3, this.getFillEmpty());
    }

    public static final boolean shouldMenuReadyPrevious() {
        return !INSTANCE.getEnabled();
    }

    public final Number getScale() {
        return (Number) scaleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public static final Unit resolveEnabled(boolean flag) {
        if (!flag) {
            SpiritLeapOverlay.INSTANCE.updateChestMenu();
        }
        return Unit.INSTANCE;
    }

    @Subscribe
    private void onContainerKeyEvent(ContainerKeyEvent containerKeyEvent) {
        if (this.isMenuReady() && containerKeyEvent.getScreen() == MinecraftAccessor.getInstance().gui.screen()) {
            if (!containerKeyEvent.getInput().isEscape() && !MinecraftAccessor.getInstance().options.keyInventory.matches(containerKeyEvent.getInput())) {
                containerKeyEvent.cancel();
                Key key = InputConstants.getKey(containerKeyEvent.getInput());
                if (!secondaryEntries.contains(key)) {
                    this.canHandleHandler(((kotlin.jvm.functions.Function1) keybind -> SpiritLeapMenuFeature.canHandleKeyAlt(key, containerKeyEvent, (Keybind) keybind)));
                }
            }
        }
    }

    @Subscribe
    private void onRawKeyEvent(RawKeyEvent rawKeyEvent) {
        if (rawKeyEvent.getAction() == 2) {
            secondaryEntries.add(rawKeyEvent.getKey());
        } else {
            secondaryEntries.remove(rawKeyEvent.getKey());
        }
    }

    public static final boolean shouldMenuReadyNext() {
        return !INSTANCE.getEnabled() || INSTANCE.getSorting() != DungeonPlayerDisplayMode.CUSTOM.ordinal();
    }


    private int getKeyMode() {
        return ((Number) keyModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9])).intValue();
    }
}
