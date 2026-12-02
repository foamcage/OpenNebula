package zip.nebula.client.config.setting;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.time.DurationUnit;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonObject;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPriorityOrderSetting;

public final class SettingCategory {
    public static final int STABILITY_FLAGS = ConfigManager.STABILITY_FLAGS;

    public final ConfigManager configManager;
    public final String categoryName;
    public final Function0 visibilityCondition;
    public final Set settings;

    public SettingCategory(ConfigManager configManager, String categoryName, Function0 visibilityCondition) {
        this.configManager = configManager;
        this.categoryName = categoryName;
        this.visibilityCondition = visibilityCondition;
        this.settings = new LinkedHashSet();
        this.configManager.getCategories().add(this);
    }

    public SettingCategory(ConfigManager configManager, String categoryName, Function0 visibilityCondition, int mask, DefaultConstructorMarker marker) {
        this(configManager, categoryName, (mask & 4) != 0 ? SettingCategory::defaultNotHidden : visibilityCondition);
    }

    public SettingCategory(ConfigManager configManager, String categoryName) {
        this(configManager, categoryName, null, 4, null);
    }

    private static boolean defaultNotHidden() {
        return false;
    }

    private static String defaultExecuteLabel() {
        return "Execute";
    }

    private static Unit noopCallback(Object ignored) {
        return Unit.INSTANCE;
    }

    public final String getCategoryName() {
        return this.categoryName;
    }

    public final Set getSettings() {
        return this.settings;
    }

    public final boolean isStateFallback() {
        return (Boolean) this.visibilityCondition.invoke();
    }

    public final SettingCategory resolveSettingCategory(String name) {
        return this.configManager.getOrCreateCategory(name, this.visibilityCondition);
    }

    public final Setting resolveSetting(String name) {
        for (Object item : this.settings) {
            Setting setting = (Setting) item;
            if (Objects.equals(setting.getName(), name)) {
                return setting;
            }
        }
        return null;
    }

    public final void deserializeSettingsJson(JsonObject jsonObj) {
        if (jsonObj == null) {
            return;
        }
        for (Object item : this.settings) {
            Setting setting = (Setting) item;
            JsonElement elem = jsonObj.get(setting.getName());
            if (elem == null) {
                continue;
            }
            try {
                setting.decodeFromJson(elem);
            } catch (Throwable t) {
                NebulaClient.LOGGER.warn("Failed to deserialize setting '{}/{}'", this.categoryName, setting.getName(), t);
            }
        }
    }

    public final JsonObject serializeSettingsJson() {
        LinkedHashMap<String, JsonElement> map = new LinkedHashMap<>();
        for (Object item : this.settings) {
            Setting setting = (Setting) item;
            try {
                JsonElement encoded = setting.encodeToJson();
                if (encoded != null) {
                    map.put(setting.getName(), encoded);
                }
            } catch (Throwable t) {
                NebulaClient.LOGGER.warn("Failed to serialize setting '{}/{}'", this.categoryName, setting.getName(), t);
            }
        }
        return new JsonObject(map);
    }

    public final ToggleSetting createEnabled(boolean defaultValue, String name, String description, Function0 hidden, Function1 onChanged) {
        return new ToggleSetting(this, defaultValue, name, description, hidden, onChanged);
    }

    public final TextSetting createText(String defaultValue, String name, String description, int maxLength, Function0 hidden, Function1 onChanged) {
        return new TextSetting(this, defaultValue, name, description, maxLength, hidden, onChanged);
    }

    public final SliderSetting createNumber(
        Number defaultValue, String name, String description, Number min, Number max,
        int decimals, DurationUnit unit, Function0 hidden, Function1 onChanged
    ) {
        return new SliderSetting(this, defaultValue, name, description, min, max, decimals, unit, hidden, onChanged);
    }

    public final RangeSliderSetting createNumberAlt(
        Number defaultMin, Number defaultMax, String name, String description,
        Number min, Number max, int decimals, Function0 hidden, Function1 onChanged
    ) {
        return new RangeSliderSetting(this, defaultMin, defaultMax, name, description, min, max, decimals, hidden, onChanged);
    }

    public final DropdownSetting createNone(int defaultIndex, String name, String description, String[] options, Function0 hidden, Function1 onChanged) {
        return new DropdownSetting(this, defaultIndex, name, description, options, hidden, onChanged);
    }

    public final ActionSetting createActionCallback(
        Function0 action, String name, String description, Function0 buttonText, Function0 hidden, Function1 onChanged
    ) {
        return new ActionSetting(this, action, name, description, buttonText, hidden, onChanged);
    }

    public final KeybindSetting createKey(Key defaultKey, String name, String description, Function1 onTrigger, Function0 hidden, Function1 onChanged) {
        return new KeybindSetting(this, defaultKey, name, description, onTrigger, hidden, onChanged);
    }

    public final BannerSetting createTextAlt(
        String title, String description, BannerSetting.BannerLevel level, Unit value, Function0 hidden, Function1 onChanged
    ) {
        return new BannerSetting(this, title, description, level, value, hidden, onChanged);
    }

    public final ColorSetting createFailedToDecodeColor(Color defaultColor, String name, String description, Function0 hidden, Function1 onChanged) {
        return new ColorSetting(this, defaultColor, name, description, hidden, onChanged);
    }

    public final MultiSelectSetting createInt(
        int[] defaultSelected, String name, String description, String[] options, List tooltips, Function0 hidden, Function1 onChanged
    ) {
        return new MultiSelectSetting(this, defaultSelected, name, description, options, tooltips, hidden, onChanged);
    }

    public final OrderableMultiSelectSetting createIntPrimary(
        int[] defaultSelected, String name, String description, String[] options, List tooltips, Function0 hidden, Function1 onChanged
    ) {
        return new OrderableMultiSelectSetting(this, defaultSelected, name, description, options, tooltips, hidden, onChanged);
    }

    public final GridIntArraySetting createInt(
        int[] defaultValues, String name, String description, String[] labels,
        int rows, int cols, Set disabledIndices, int maxState, Function0 hidden, Function1 onChanged
    ) {
        return new GridIntArraySetting(this, defaultValues, name, description, labels, rows, cols, disabledIndices, maxState, hidden, onChanged);
    }

    public final StringListSetting createItems(
        List defaultItems, String name, String description, int maxItems, int maxItemLength, Function0 hidden, Function1 onChanged
    ) {
        return new StringListSetting(this, defaultItems, name, description, maxItems, maxItemLength, hidden, onChanged);
    }

    public final MineshaftPriorityOrderSetting createItems(
        List defaultOrder, String name, String description, String[] labels,
        int minCount, int maxCount, int step, String suffix, Function0 hidden, Function1 onChanged
    ) {
        return new MineshaftPriorityOrderSetting(this, defaultOrder, name, description, labels, minCount, maxCount, step, suffix, hidden, onChanged);
    }

    public final RouteOptionSetting createRouteSetting(
        NamedSettingOption defaultValue, String name, String description, KClass optionClass,
        boolean allowNone, Function0 hidden, Function1 onChanged
    ) {
        return new RouteOptionSetting(
            this, defaultValue, name, description,
            Reflection.getOrCreateKotlinClass(NamedSettingOption.class),
            optionClass, allowNone, hidden, onChanged
        );
    }

    public final RouteOptionSetting createRouteSetting(
        NamedSettingOption defaultValue, String name, String description, KClass optionClass, Function0 hidden, Function1 onChanged
    ) {
        return new RouteOptionSetting(this, defaultValue, name, description, optionClass, hidden, onChanged);
    }

    public final CustomPlanSetting createCustomPlan(
        HotmPlannerConfig defaultPlan, String name, String description, Function0 hidden, Function1 onChanged
    ) {
        return new CustomPlanSetting(this, defaultPlan, name, description, hidden, onChanged);
    }

    public final ItemFilterSetting createTarget(
        ForgeSetup defaultSetup, String name, String description, Function0 hidden, Function1 onChanged
    ) {
        return new ItemFilterSetting(this, defaultSetup, name, description, hidden, onChanged);
    }

    public static ToggleSetting invokeWithDefaults(
        SettingCategory category, boolean defaultValue, String name, String description,
        Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 8) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 16) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createEnabled(defaultValue, name, description, hidden, onChanged);
    }

    public static TextSetting invokeWithDefaults(
        SettingCategory category, String defaultValue, String name, String description,
        int maxLength, Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 8) != 0) {
            maxLength = 128;
        }
        if ((mask & 16) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 32) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createText(defaultValue, name, description, maxLength, hidden, onChanged);
    }

    public static SliderSetting invokeWithDefaults(
        SettingCategory category, Number defaultValue, String name, String description,
        Number min, Number max, int decimals, DurationUnit unit,
        Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 8) != 0) {
            min = 0;
        }
        if ((mask & 16) != 0) {
            max = 100;
        }
        if ((mask & 32) != 0) {
            decimals = 0;
        }
        if ((mask & 64) != 0) {
            unit = null;
        }
        if ((mask & 128) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 256) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createNumber(defaultValue, name, description, min, max, decimals, unit, hidden, onChanged);
    }

    public static StringListSetting invokeWithDefaults(
        SettingCategory category, List defaultItems, String name, String description,
        int maxItems, int maxItemLength, Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 8) != 0) {
            maxItems = 64;
        }
        if ((mask & 16) != 0) {
            maxItemLength = 128;
        }
        if ((mask & 32) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 64) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createItems(defaultItems, name, description, maxItems, maxItemLength, hidden, onChanged);
    }

    public static MineshaftPriorityOrderSetting invokeWithDefaults(
        SettingCategory category, List defaultOrder, String name, String description, String[] labels,
        int minCount, int maxCount, int step, String suffix, Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 128) != 0) {
            suffix = null;
        }
        if ((mask & 256) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 512) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createItems(defaultOrder, name, description, labels, minCount, maxCount, step, suffix, hidden, onChanged);
    }

    public static ActionSetting invokeWithDefaultsAlt(
        SettingCategory category, Function0 action, String name, String description,
        Function0 buttonText, Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 8) != 0) {
            buttonText = SettingCategory::defaultExecuteLabel;
        }
        if ((mask & 16) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 32) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createActionCallback(action, name, description, buttonText, hidden, onChanged);
    }

    public static RangeSliderSetting invokeWithDefaultsAlt(
        SettingCategory category, Number defaultMin, Number defaultMax, String name, String description,
        Number min, Number max, int decimals, Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 8) != 0) {
            description = null;
        }
        if ((mask & 16) != 0) {
            min = 0;
        }
        if ((mask & 32) != 0) {
            max = 100;
        }
        if ((mask & 64) != 0) {
            decimals = 0;
        }
        if ((mask & 128) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 256) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createNumberAlt(defaultMin, defaultMax, name, description, min, max, decimals, hidden, onChanged);
    }

    public static CustomPlanSetting invokeWithDefaultsAlt(
        SettingCategory category, HotmPlannerConfig defaultPlan, String name, String description,
        Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 8) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 16) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createCustomPlan(defaultPlan, name, description, hidden, onChanged);
    }

    public static GridIntArraySetting invokeWithDefaultsAlt(
        SettingCategory category, int[] defaultValues, String name, String description, String[] labels,
        int rows, int cols, Set disabledIndices, int maxState, Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 64) != 0) {
            disabledIndices = SetsKt.emptySet();
        }
        if ((mask & 128) != 0) {
            maxState = 1;
        }
        if ((mask & 256) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 512) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createInt(defaultValues, name, description, labels, rows, cols, disabledIndices, maxState, hidden, onChanged);
    }

    public static OrderableMultiSelectSetting invokeWithDefaultsAlt(
        SettingCategory category, int[] defaultSelected, String name, String description, String[] options,
        List tooltips, Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 16) != 0) {
            tooltips = CollectionsKt.emptyList();
        }
        if ((mask & 32) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 64) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createIntPrimary(defaultSelected, name, description, options, tooltips, hidden, onChanged);
    }

    public static BannerSetting invokeWithDefaultsEntry(
        SettingCategory category, String title, String description, BannerSetting.BannerLevel level,
        Unit value, Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 2) != 0) {
            description = null;
        }
        if ((mask & 4) != 0) {
            level = BannerSetting.BannerLevel.INFO;
        }
        if ((mask & 8) != 0) {
            value = Unit.INSTANCE;
        }
        if ((mask & 16) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 32) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createTextAlt(title, description, level, value, hidden, onChanged);
    }

    public static DropdownSetting invokeWithDefaultsExtra(
        SettingCategory category, int defaultIndex, String name, String description, String[] options,
        Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 16) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 32) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createNone(defaultIndex, name, description, options, hidden, onChanged);
    }

    public static ColorSetting invokeWithDefaultsExtra(
        SettingCategory category, Color defaultColor, String name, String description,
        Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 8) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 16) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createFailedToDecodeColor(defaultColor, name, description, hidden, onChanged);
    }

    public static RouteOptionSetting invokeWithDefaultsExtra(
        SettingCategory category, NamedSettingOption defaultValue, String name, String description,
        KClass optionClass, boolean allowNone, Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 1) != 0) {
            defaultValue = null;
        }
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 32) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 64) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createRouteSetting(defaultValue, name, description, optionClass, allowNone, hidden, onChanged);
    }

    public static KeybindSetting invokeWithDefaultsItem(
        SettingCategory category, Key defaultKey, String name, String description,
        Function1 onTrigger, Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 8) != 0) {
            onTrigger = null;
        }
        if ((mask & 16) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 32) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createKey(defaultKey, name, description, onTrigger, hidden, onChanged);
    }

    public static RouteOptionSetting invokeWithDefaultsSecondary(
        SettingCategory category, NamedSettingOption defaultValue, String name, String description,
        KClass optionClass, Function0 hidden, Function1 onChanged, int mask, Object marker
    ) {
        if ((mask & 1) != 0) {
            defaultValue = null;
        }
        if ((mask & 4) != 0) {
            description = null;
        }
        if ((mask & 16) != 0) {
            hidden = SettingCategory::defaultNotHidden;
        }
        if ((mask & 32) != 0) {
            onChanged = SettingCategory::noopCallback;
        }
        return category.createRouteSetting(defaultValue, name, description, optionClass, hidden, onChanged);
    }
}
