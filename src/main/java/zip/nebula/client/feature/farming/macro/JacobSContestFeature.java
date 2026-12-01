package zip.nebula.client.feature.farming.macro;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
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
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.farming.FarmingModule;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.farming.FarmingRouteStore;
import zip.nebula.client.feature.farming.pest.PestVacuumController;
import zip.nebula.client.feature.farming.route.FarmSetup;
public final class JacobSContestFeature implements FeatureBase {

    public static final JacobSContestFeature INSTANCE = new JacobSContestFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory jacobSContestCategory = ConfigManager.getOrCreateCategoryWithDefaults(FarmingModule.INSTANCE.getConfigManager(), "Jacob's Contest", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Contest Farm Switcher", "Before a contest of a selected crop, cleans Pests and moves to that crop's farm. Moves back once the contest is over.", null, null, 24, null);

    public static final SliderSetting switchBeforeSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 180, "Switch Before Contest", "How long before the contest starts to clean Pests and move to the contest farm", 30, 300, 0, DurationUnit.SECONDS, ((kotlin.jvm.functions.Function0) JacobSContestFeature::isInactive), null, 288, null);

    public static final MultiSelectSetting cropPriorityDelegate;

    public static String label;

    public static boolean enabled;

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        if (label != null && Objects.equals(receive.getMessage().getString(), "[NPC] Jacob: The Farming Contest is over!")) {
            enabled = true;
        }
    }

    public final JacobSContestFeature.FarmSwitch resolveFarmSwitchForFarmSetup(FarmSetup farmSetup) {
        FarmSetup farmSetup2 = null;
        if (!this.getEnabled()) {
            return null;
        } else if (enabled) {
            Iterable items = FarmingRouteStore.INSTANCE.getItems();
            Iterator it = items.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item2 = it.next();
                    FarmSetup farmSetup3 = (FarmSetup) item2;
                    if (!Objects.equals(farmSetup3.getName(), label)) {
                        continue;
                    }
                    obj = item2;
                    break;
                }
            FarmSetup farmSetup4 = (FarmSetup) obj;
            if (farmSetup4 != null && !Objects.equals(farmSetup4.getName(), farmSetup.getName())) {
                return new JacobSContestFeature.FarmSwitch(farmSetup4, false);
            } else {
                label = null;
                enabled = false;
                return null;
            }
        } else {
            Object cooldownDuration = JacobsContestTracker.INSTANCE.getCooldownDuration();
            if (cooldownDuration == null) {
                return null;
            } else {
                long val = KotlinStdlib.durationUnbox(((Duration) cooldownDuration));
                if (KotlinStdlib.durationCompare(val, DurationKt.toDuration(this.getSwitchBefore().intValue(), DurationUnit.SECONDS)) > 0) {
                    return null;
                } else {
                    Set itemSetPrimary = JacobsContestTracker.INSTANCE.getItemSetPrimary();
                    int[] cropPriority = this.getCropPriority();
                    int[] idxs = cropPriority;
                    Collection list = new ArrayList(cropPriority.length);
                    int idx = 0;
                    for (int i = cropPriority.length; idx < i; idx++) {
                        int index = idxs[idx];
                        list.add((SkyblockCropType) SkyblockCropType.getEntries().get(index));
                    }
                    Iterable iterable = (List) list;
                    list = new ArrayList();
                    for (Object item : iterable) {
                        SkyblockCropType skyblockCropType = (SkyblockCropType) item;
                        if (itemSetPrimary.contains(skyblockCropType)) {
                            list.add(item);
                        }
                    }
                    Iterator it2 = ((List) list).iterator();
                    farmSetup2 = null;
                    while (it2.hasNext()) {
                        SkyblockCropType skyblockCropType2 = (SkyblockCropType) it2.next();
                        Iterable items2 = FarmingRouteStore.INSTANCE.getItems();
                        Iterator it3 = items2.iterator();
                        cooldownDuration = null;
                        while (it3.hasNext()) {
                            Object item3 = it3.next();
                            FarmSetup farmSetup5 = (FarmSetup) item3;
                            if (farmSetup5.getFarmType() == skyblockCropType2 && FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(farmSetup5).isState()) {
                                cooldownDuration = item3;
                                break;
                            }
                        }
                        Object farmSetup6 = (cooldownDuration);
                        if (farmSetup6 != null) {
                            farmSetup2 = ((FarmSetup) farmSetup6);
                            break;
                        }
                    }
                    if (farmSetup2 == null) {
                        return null;
                    } else {
                        FarmSetup farmSetup7 = farmSetup2;
                        boolean matched = FarmingMacroFeature.INSTANCE.getHandlePests() && PestVacuumController.INSTANCE.isCount(1);
                        if (Objects.equals(farmSetup7.getName(), farmSetup.getName())) {
                            JacobSContestFeature.FarmSwitch farmSwitch = new JacobSContestFeature.FarmSwitch(farmSetup7, true);
                            return matched ? farmSwitch : null;
                        } else {
                            if (label == null) {
                                label = farmSetup.getName();
                            }
                            return new JacobSContestFeature.FarmSwitch(farmSetup7, matched);
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    private void onStopped(MacroLifecycleEvent.Stopped stopped) {
        if (Objects.equals(stopped.getMacro(), FarmingMacroFeature.INSTANCE)) {
            label = null;
            enabled = false;
        }
    }





    private Number getSwitchBefore() {
        return (Number) switchBeforeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }


    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private int[] getCropPriority() {
        return (int[]) cropPriorityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return jacobSContestCategory;
    }











    public static final boolean isInactive() {
        return !INSTANCE.getEnabled();
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(JacobSContestFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(JacobSContestFeature.class, "switchBefore", "getSwitchBefore()Ljava/lang/Number;", 0), new PropertyReference1Impl(JacobSContestFeature.class, "cropPriority", "getCropPriority()[I", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        FeatureBase featureBase = INSTANCE;
        int[] idxs = new int[0];
        Iterable entries = SkyblockCropType.getEntries();
        String str = "Crops to switch to, highest priority first. Each needs a finished farm.";
        String str2 = "Contest Crops";
        int[] idxs2 = idxs;
        FeatureBase featureBase2 = featureBase;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
        for (Object item : entries) {
            SkyblockCropType skyblockCropType = (SkyblockCropType) item;
            list.add(skyblockCropType.getLabel());
        }
        List list2 = (List) list;
        Collection collection = list2;
        String[] strs = (String[]) collection.toArray(new String[0]);
        Iterable entries2 = SkyblockCropType.getEntries();
        String[] strs2 = strs;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries2, 10));
        for (Object item2 : entries2) {
            SkyblockCropType skyblockCropType2 = (SkyblockCropType) item2;
            list.add(skyblockCropType2.getLabelPrimary());
        }
        List list3 = (List) list;
        cropPriorityDelegate = FeatureBase.prioritySettingWithDefaults(featureBase2, idxs2, str2, str, strs2, list3, ((kotlin.jvm.functions.Function0) JacobSContestFeature::isInactivePrimary), null, 64, null);
    }

    public final String getLabel() {
        boolean flag = false;
        String str;
        if (!this.getEnabled()) {
            str = null;
        } else if (this.getCropPriority().length == 0) {
            str = "Select at least one crop for the Contest Farm Switcher.";
        } else {
            Iterable strippedLines = TabListManager.INSTANCE.getStrippedLines();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(strippedLines, 10));
            for (Object item : strippedLines) {
                String text = (String) item;
                list.add(StringsKt.trim(text).toString());
            }
            List list2 = (List) list;
            Iterable iterable = list2;
            boolean matched;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                matched = true;
            } else {
                Iterator it = iterable.iterator();
                matched = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    String text2 = (String) obj;
                    if (text2.startsWith("Jacob's Contest")) {
                        matched = false;
                        break;
                    }
                }
            }
            label61: {
                if (!matched) {
                    Iterable iterable2 = list2;
                    boolean matched2;
                    if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                        matched2 = true;
                    } else {
                        Iterator it2 = iterable2.iterator();
                        matched2 = true;
                        while (it2.hasNext()) {
                            Object item2 = it2.next();
                            String text3 = (String) item2;
                            if (text3.startsWith("Pests:")) {
                                matched2 = false;
                                break;
                            }
                        }
                    }
                    if (!matched2) {
                        flag = false;
                        break label61;
                    }
                }
                flag = true;
            }
            str = flag ? "Contest Farm Switcher needs the Jacob's Contest and Pests widgets in your tab list (/tab)." : null;
        }
        return str;
    }

    public static final boolean isInactivePrimary() {
        return !INSTANCE.getEnabled();
    }


    public static final class FarmSwitch {

        public final FarmSetup setup;

        public final boolean cleanPests;

        @JvmField
        public static final int COUNT = FarmSetup.COMPOSE_STABILITY;

        public FarmSwitch(FarmSetup setup2, boolean cleanPests2) {
            this.setup = setup2;
            this.cleanPests = cleanPests2;
        }

        public final FarmSetup getSetup() {
            return this.setup;
        }

        public final boolean isCleanPests() {
            return this.cleanPests;
        }

        @Override
        public String toString() {
            return "FarmSwitch(setup=" + this.setup + ", cleanPests=" + this.cleanPests + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.setup.hashCode();
            return idx * 31 + Boolean.hashCode(this.cleanPests);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof JacobSContestFeature.FarmSwitch)) {
                return false;
            } else {
                JacobSContestFeature.FarmSwitch farmSwitch = (JacobSContestFeature.FarmSwitch) other;
                return (Objects.equals(this.setup, farmSwitch.setup)) && (this.cleanPests == farmSwitch.cleanPests);
            }
        }
    }
}
