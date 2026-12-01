package zip.nebula.client.feature.debug;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.datafixers.util.Pair;
import java.awt.Color;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ResolvableProfile;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dev.DebugModule;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import net.minecraft.network.syncher.SynchedEntityData;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class PacketLoggerFeature implements FeatureBase {

    public static final PacketLoggerFeature INSTANCE = new PacketLoggerFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory packetLoggerCategory = ConfigManager.getOrCreateCategoryWithDefaults(DebugModule.INSTANCE.getConfigManager(), "Packet Logger", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Packet Logger", null, null, null, 28, null);

    public static final ToggleSetting logSentPacketsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Log Sent Packets", null, null, null, 28, null);

    public static final ToggleSetting logReceivedPacketsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Log Received Packets", null, null, null, 28, null);

    public static final ToggleSetting detailedLoggingSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Detailed Logging", null, null, null, 28, null);

    public static final ToggleSetting timeLoggerSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Log Time (ms)", null, null, null, 28, null);

    public static final ToggleSetting onlyWhileMacroingSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Only While Macroing", null, null, null, 28, null);

    public static final StringListSetting containsFiltersSetting = FeatureBase.listSettingWithDefaults(INSTANCE, CollectionsKt.emptyList(), "Contains Filters", "Only log packets whose class names contain any of these strings (case insensitive). Leave empty to log all packets.", 0, 0, null, null, 120, null);

    public static final StringListSetting startsWithFiltersSetting = FeatureBase.listSettingWithDefaults(INSTANCE, CollectionsKt.emptyList(), "Starts With Filters", "Only log packets whose class names start with any of these strings (case insensitive). Leave empty to log all packets.", 0, 0, null, null, 120, null);

    public static final StringListSetting ignoredContainsFiltersSetting = FeatureBase.listSettingWithDefaults(INSTANCE, CollectionsKt.emptyList(), "Ignored Contains Filters", "Ignore packets whose class names contain any of these strings (case insensitive). This filter is applied after other filters.", 0, 0, null, null, 120, null);

    private boolean canHandleLabel(String str, String str2) {
        String text = str.toLowerCase(Locale.ROOT);
        String text2 = str2.toLowerCase(Locale.ROOT);
        if (!this.getIgnoredContainsFilters().isEmpty()) {
            Iterable ignoredContainsFilters = this.getIgnoredContainsFilters();
            boolean flag;
            if (ignoredContainsFilters instanceof Collection && ((Collection) ignoredContainsFilters).isEmpty()) {
                flag = false;
            } else {
                Iterator it = ignoredContainsFilters.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    String text3 = (String) obj;
                    String text4 = text3.toLowerCase(Locale.ROOT);
                    if (text.contains(text4) || text2.contains(text4)) {
                        flag = true;
                        break;
                    }
                }
            }
            boolean matched = flag;
            if (matched) {
                return false;
            }
        }
        if (this.getContainsFilters().isEmpty() && this.getStartsWithFilters().isEmpty()) {
            return true;
        } else {
            if (!this.getContainsFilters().isEmpty()) {
                Iterable containsFilters = this.getContainsFilters();
                boolean matched2;
                if (containsFilters instanceof Collection && ((Collection) containsFilters).isEmpty()) {
                    matched2 = false;
                } else {
                    Iterator it2 = containsFilters.iterator();
                    matched2 = false;
                    while (it2.hasNext()) {
                        Object item = it2.next();
                        String text5 = (String) item;
                        String text6 = text5.toLowerCase(Locale.ROOT);
                        if (text.contains(text6) || text2.contains(text6)) {
                            matched2 = true;
                            break;
                        }
                    }
                }
                boolean matched3 = matched2;
                if (matched3) {
                    return true;
                }
            }
            if (!this.getStartsWithFilters().isEmpty()) {
                Iterable startsWithFilters = this.getStartsWithFilters();
                boolean matched4;
                if (startsWithFilters instanceof Collection && ((Collection) startsWithFilters).isEmpty()) {
                    matched4 = false;
                } else {
                    Iterator it3 = startsWithFilters.iterator();
                    matched4 = false;
                    while (it3.hasNext()) {
                        Object item2 = it3.next();
                        String text7 = (String) item2;
                        String text8 = text7.toLowerCase(Locale.ROOT);
                        if (text.startsWith(text8) || text2.startsWith(text8)) {
                            matched4 = true;
                            break;
                        }
                    }
                }
                boolean matched5 = matched4;
                if (matched5) {
                    return true;
                }
            }
            return false;
        }
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static final CharSequence resolveTextForPropertyMap(PropertyMap propertyMap, String str) {
        return str + "=" + KotlinStdlib.joinToString(propertyMap.get(str), ", ", "[", "]", 0, null, ((kotlin.jvm.functions.Function1) property -> PacketLoggerFeature.resolveTextForProperty((com.mojang.authlib.properties.Property) property)), 24);
    }

    public static final CharSequence resolveTextForCount(int idx, Entry entry) {
        Object key = entry.getKey();
        Object value = entry.getValue();
        return INSTANCE.resolveNull(key, idx + 1) + ": " + INSTANCE.resolveNull(value, idx + 1);
    }

    private boolean getLogReceivedPackets() {
        return (Boolean) logReceivedPacketsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private String resolveLabelForPropertyMap(PropertyMap propertyMap) {
        return propertyMap.isEmpty() ? "{}" : KotlinStdlib.joinToString(propertyMap.keySet(), ", ", "{", "}", 0, null, ((kotlin.jvm.functions.Function1) str -> PacketLoggerFeature.resolveTextForPropertyMap(propertyMap, (java.lang.String) str)), 24);
    }

    public static final CharSequence resolveTextForCountAlt(int idx, Object obj) {
        return INSTANCE.resolveNull(obj, idx + 1);
    }

    public static final CharSequence resolveTextForCountPrimary(int idx, Object obj) {
        return INSTANCE.resolveNull(obj, idx + 1);
    }


    private void applyPayload(Object obj, String str) {
        String simpleName = obj.getClass().getSimpleName();
        String name = obj.getClass().getName();
        if (this.canHandleLabel(simpleName, name)) {
            String text = this.resolveLabelForPayload(obj, str, this.getDetailedLogging());
            if (this.getTimeLogger()) {
                text = text + " at " + System.currentTimeMillis();
            }
            DebugLogStore.INSTANCE.resetDebug("PacketLogger", text);
        }
    }




    private boolean getOnlyWhileMacroing() {
        return (Boolean) onlyWhileMacroingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private boolean canHandleClassValue(Class classVal) {
        return classVal.getName().startsWith("net.minecraft.") || classVal.getName().startsWith("com.mojang.");
    }

    private String resolveLabelForParticleType(ParticleType particleType) {
        Identifier key = BuiltInRegistries.PARTICLE_TYPE.getKey(particleType);
        Object[] fields = ParticleTypes.class.getFields();
        int idx = 0;
        int length = fields.length;
        Object obj;
        obj = null;
        for (; idx < length; idx++) {
            Object item = fields[idx];
            Field field = (Field) item;
            Object item2;
            try {
                item2 = KotlinResultUtils.of(Objects.equals(field.get(null), particleType));
            } catch (Throwable throwable) {
                item2 = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
            item2 = false;
            if ((Boolean) (KotlinResultUtils.isFailure(item2) ? item2 : item2)) {
                obj = (String) item;
                break;
            }
            }
        Field field2 = (Field) obj;
        if (field2 != null) {
            obj = "ParticleTypes." + field2.getName();
        } else {
            obj = null;
        }
        String str = (String) obj;
        obj = str;
        if (str == null) {
            obj = key != null ? key.toString() : null;
            if (obj == null) {
                obj = particleType.getClass().getSimpleName();
            }
        }
        return ((java.lang.String)(obj));
    }

    private List getContainsFilters() {
        return (List) containsFiltersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    private String resolveLabelForPayload(Object obj, int idx) {
        if (idx < 4 && this.canHandlePayload(obj) && this.canHandleClassValue(obj.getClass())) {
            Map map = new LinkedHashMap();
            for (Class classVal = obj.getClass(); classVal != null && !Objects.equals(classVal, Object.class) && map.size() < 16; classVal = classVal.getSuperclass()) {
                Field[] declaredFields = classVal.getDeclaredFields();
                int index = 0;
                for (int i = declaredFields.length; index < i; index++) {
                    Field field = declaredFields[index];
                    if (!field.isSynthetic() && !Modifier.isStatic(field.getModifiers())) {
                        String name = field.getName();
                        Object item;
                        try {
                            item = this;
                            field.setAccessible(true);
                            item = KotlinResultUtils.of(((PacketLoggerFeature) item).resolveNull(field.get(obj), idx + 1));
                        } catch (Throwable throwable) {
                            item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                        }
                        Throwable ex = KotlinResultUtils.exceptionOrNull(item);
                        Object resultVal;
                        if (ex == null) {
                            resultVal = item;
                        } else {
                            item = ex;
                            resultVal = "<error: " + ((Throwable) item).getMessage() + ">";
                        }
                        map.put(name, resultVal);
                        if (map.size() >= 16) {
                            break;
                        }
                    }
                }
            }
            return map.isEmpty() ? obj.toString() : KotlinStdlib.joinToString(map.entrySet(), ", ", obj.getClass().getSimpleName() + "[", "]", 0, null, ((kotlin.jvm.functions.Function1) entry -> PacketLoggerFeature.resolveTextForEntrySecondary((java.util.Map.Entry) entry)), 24);
        } else {
            return obj.toString();
        }
    }

    private String encodePayload(EntityDataSerializer entityDataSerializer) {
        boolean flag = false;
        Object[] declaredFields = EntityDataSerializers.class.getDeclaredFields();
        int idx = 0;
        int length = declaredFields.length;
        Object obj;
        obj = null;
        for (; idx < length; idx++) {
            Object item;
            label47: {
                item = declaredFields[idx];
                Field field = (Field) item;
                if (Modifier.isStatic(field.getModifiers()) && EntityDataSerializer.class.isAssignableFrom(field.getType())) {
                    Object item2;
                    try {
                        field.setAccessible(true);
                        item2 = KotlinResultUtils.of(Objects.equals(field.get(null), entityDataSerializer));
                    } catch (Throwable throwable) {
                        item2 = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                    }
                    item2 = false;
                    if ((Boolean) (KotlinResultUtils.isFailure(item2) ? item2 : item2)) {
                        flag = true;
                        break label47;
                    }
                }
                flag = false;
            }
            if (flag) {
                obj = item;
                break;
            }
            }
        Field field2 = (Field) obj;
        if (field2 != null) {
            return "EntityDataSerializers." + field2.getName() + "#" + EntityDataSerializers.getSerializedId(entityDataSerializer);
        } else {
            return "EntityDataSerializer#" + EntityDataSerializers.getSerializedId(entityDataSerializer);
        }
    }

    @Subscribe
    private void onReceive(PacketEvent.Receive receive) {
        if (this.getEnabled() && this.getLogReceivedPackets() && (!this.getOnlyWhileMacroing() || MacroLifecycleManager.INSTANCE.getActiveMacro() != null)) {
            this.applyPayload(receive.getPacket(), "RECV");
        }
    }

    private boolean getLogSentPackets() {
        return (Boolean) logSentPacketsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private String computeLabel(DataComponentPatch dataComponentPatch) {
        return dataComponentPatch.isEmpty() ? "{}" : KotlinStdlib.joinToString(dataComponentPatch.entrySet(), ", ", "{", "}", 0, null, ((kotlin.jvm.functions.Function1) entry -> PacketLoggerFeature.resolveTextForEntryPrimary((java.util.Map.Entry) entry)), 24);
    }


    private String computeLabelAlt(DataComponentType dataComponentType) {
        Identifier key = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(dataComponentType);
        if (key != null) {
            String str = key.toString();
            if (str != null) {
                return str;
            }
        }
        return dataComponentType.toString();
    }

    public static String computeLabel(PacketLoggerFeature packetLoggerFeature, Object obj, int idx, int index, Object obj2) {
        if ((index & 2) != 0) {
            idx = 0;
        }
        return packetLoggerFeature.resolveNull(obj, idx);
    }

    private String resolveLabelForPayload(Object obj) {
        String str;
        if (obj instanceof DyedItemColor) {
            String text = "#%06X";
            Object[] objs = new Object[] { ((DyedItemColor) obj).rgb() & 16777215 };
            str = String.format(text, objs);
        } else {
            str = computeLabel(this, obj, 0, 2, null);
        }
        return str;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return packetLoggerCategory;
    }


    private String resolveEmpty(ItemStack stack) {
        if (stack.isEmpty()) {
            return "empty";
        } else {
            String str = this.computeLabel(stack.getComponentsPatch());
            return stack.getCount() + " " + BuiltInRegistries.ITEM.getKey(stack.getItem()) + (Objects.equals(str, "{}") ? "" : " components=" + str);
        }
    }










    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(PacketLoggerFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(PacketLoggerFeature.class, "logSentPackets", "getLogSentPackets()Z", 0), new PropertyReference1Impl(PacketLoggerFeature.class, "logReceivedPackets", "getLogReceivedPackets()Z", 0), new PropertyReference1Impl(PacketLoggerFeature.class, "detailedLogging", "getDetailedLogging()Z", 0), new PropertyReference1Impl(PacketLoggerFeature.class, "timeLogger", "getTimeLogger()Z", 0), new PropertyReference1Impl(PacketLoggerFeature.class, "onlyWhileMacroing", "getOnlyWhileMacroing()Z", 0), new PropertyReference1Impl(PacketLoggerFeature.class, "containsFilters", "getContainsFilters()Ljava/util/List;", 0), new PropertyReference1Impl(PacketLoggerFeature.class, "startsWithFilters", "getStartsWithFilters()Ljava/util/List;", 0), new PropertyReference1Impl(PacketLoggerFeature.class, "ignoredContainsFilters", "getIgnoredContainsFilters()Ljava/util/List;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    private String resolveLabelForProperty(Property property) {
        String str;
        String text;
        String text2;
        label14: {
            text = property.name();
            text2 = property.value();
            str = property.signature();
            if (str != null) {
                String text3 = str;
                String text4 = text2;
                String text5 = text;
                String text6 = ", signature=\"" + text3 + "\"";
                text = text5;
                text2 = text4;
                str = text6;
                if (text6 != null) {
                    break label14;
                }
            }
            str = "";
        }
        String text7 = str;
        String text8 = text2;
        String text9 = text;
        return "Property[name=\"" + text9 + "\", value=\"" + text8 + "\"" + text7 + "]";
    }

    private boolean canHandlePayload(Object obj) {
        return Objects.equals(obj.toString(), obj.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(obj)));
    }

    private String resolveLabelForGameProfile(GameProfile gameProfile) {
        UUID uuid = gameProfile.id();
        String str = this.resolveLabelForPropertyMap(gameProfile.properties());
        String text = gameProfile.name();
        UUID uuid2 = uuid;
        return "GameProfile[id=" + uuid2 + ", name=\"" + text + "\", properties=" + str + "]";
    }

    private String resolveLabelForPayloadPrimary(Object obj) {
        Map map = new LinkedHashMap();
        try {
            Class classVal = obj.getClass();
            for (Class classVal2 = classVal; classVal2 != null && !Objects.equals(classVal2, Object.class); classVal2 = classVal2.getSuperclass()) {
                Field[] declaredFields = classVal2.getDeclaredFields();
                int idx = 0;
                for (int i = declaredFields.length; idx < i; idx++) {
                    Field field = declaredFields[idx];
                    if (!field.isSynthetic() && !Modifier.isStatic(field.getModifiers())) {
                        try {
                            field.setAccessible(true);
                            Object item = field.get(obj);
                            String str = computeLabel(this, item, 0, 2, null);
                            map.put(field.getName(), str);
                        } catch (Exception ex) {
                            map.put(field.getName(), "<error: " + ex.getMessage() + ">");
                        }
                    }
                }
            }
        } catch (Exception ex2) {
            return "{ error: " + ex2.getMessage() + " }";
        }
        return map.isEmpty() ? "{}" : KotlinStdlib.joinToString(map.entrySet(), ", ", "{ ", " }", 0, null, ((kotlin.jvm.functions.Function1) entry -> PacketLoggerFeature.resolveTextForEntry((java.util.Map.Entry) entry)), 24);
    }

    private String resolveNull(Object obj, int idx) {
        return switch ((Object) (obj)) {
         case null -> "null";
         case java.lang.String _ -> "\"" + obj + "\"";
         case SynchedEntityData.DataValue _ -> {
                    int index = ((DataValue) obj).id();
                    String str = this.encodePayload(((DataValue) obj).serializer());
                    String text = this.resolveNull(((DataValue) obj).value(), idx + 1);
                    String text2 = str;
                    int index2 = index;
                    yield "DataValue[id=" + index2 + ", serializer=" + text2 + ", value=" + text + "]";
                }
         case EntityDataSerializer _ -> this.encodePayload((EntityDataSerializer) obj);
         case ItemStack _ -> this.resolveEmpty((ItemStack) obj);
         case DataComponentPatch _ -> this.computeLabel((DataComponentPatch) obj);
         case ResolvableProfile _ -> this.computeLabelExtra((ResolvableProfile) obj);
         case com.mojang.authlib.GameProfile _ -> this.resolveLabelForGameProfile((GameProfile) obj);
         case com.mojang.authlib.properties.PropertyMap _ -> this.resolveLabelForPropertyMap((PropertyMap) obj);
         case com.mojang.authlib.properties.Property _ -> this.resolveLabelForProperty((Property) obj);
         case java.util.Optional _ -> ((Optional) obj).isPresent() ? "Optional[" + this.resolveNull(((Optional) obj).get(), idx + 1) + "]" : "Optional.empty";
         case com.mojang.datafixers.util.Pair _ -> "(" + this.resolveNull(((Pair) obj).getFirst(), idx + 1) + ", " + this.resolveNull(((Pair) obj).getSecond(), idx + 1) + ")";
         case java.util.Collection _ -> ((Collection) obj).isEmpty() ? "[]" : (((Collection) obj).size() > 40 ? "[" + ((Collection) obj).size() + " items]" : KotlinStdlib.joinToString((Iterable) obj, ", ", "[", "]", 0, null, ((kotlin.jvm.functions.Function1) arg -> PacketLoggerFeature.resolveTextForCountPrimary(idx, arg)), 24));
         case java.util.Map _ -> ((Map) obj).isEmpty() ? "{}" : (((Map) obj).size() > 40 ? "{" + ((Map) obj).size() + " entries}" : KotlinStdlib.joinToString(((Map) obj).entrySet(), ", ", "{", "}", 0, null, ((kotlin.jvm.functions.Function1) entry -> PacketLoggerFeature.resolveTextForCount(idx, (java.util.Map.Entry) entry)), 24));
         case Object[] _ -> ((Object[]) obj).length == 0 ? "[]" : (((Object[]) obj).length > 40 ? "[" + ((Object[]) obj).length + " items]" : KotlinReflectBridge.ArraysKt_joinToString$default_2((Object[]) obj, ", ", "[", "]", 0, null, ((kotlin.jvm.functions.Function1) arg -> PacketLoggerFeature.resolveTextForCountAlt(idx, arg)), 24, null));
         case byte[] _ -> "[" + ((byte[]) obj).length + " bytes]";
         case int[] _ -> Arrays.toString((int[]) obj);
         case long[] _ -> Arrays.toString((long[]) obj);
         case float[] _ -> Arrays.toString((float[]) obj);
         case double[] _ -> Arrays.toString((double[]) obj);
         case boolean[] _ -> Arrays.toString((boolean[]) obj);
         default -> this.resolveLabelForPayload(obj, idx);
      };
    }

    public static final CharSequence resolveTextForProperty(Property property) {
        return INSTANCE.resolveLabelForProperty(property);
    }

    public static final CharSequence resolveTextForEntry(Entry entry) {
        String key = (String) entry.getKey();
        String value = (String) entry.getValue();
        return key + "=" + value;
    }

    private boolean getTimeLogger() {
        return (Boolean) timeLoggerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public static final CharSequence resolveTextForEntryPrimary(Entry entry) {
        DataComponentType key = (DataComponentType) entry.getKey();
        Optional value = (Optional) entry.getValue();
        return value.isPresent() ? INSTANCE.computeLabelAlt(key) + "=" + INSTANCE.resolveLabelForPayload(value.get()) : "!" + INSTANCE.computeLabelAlt(key);
    }

    private boolean getDetailedLogging() {
        return (Boolean) detailedLoggingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private List getIgnoredContainsFilters() {
        return (List) ignoredContainsFiltersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public static final CharSequence resolveTextForEntrySecondary(Entry entry) {
        String key = (String) entry.getKey();
        String value = (String) entry.getValue();
        return key + "=" + value;
    }

    public final String resolveLabelForPayload(Object obj, String str, boolean flag) {
        String text = "[" + str + "] " + obj.getClass().getSimpleName();
        if (flag) {
            text = text + " " + this.resolveLabelForPayloadPrimary(obj);
            if (obj instanceof ClientboundLevelParticlesPacket) {
                text = text + " (ParticleType=" + this.resolveLabelForParticleType(((ClientboundLevelParticlesPacket) obj).getParticle().getType()) + ")";
            }
        }
        return text;
    }

    private String computeLabelExtra(ResolvableProfile resolvableProfile) {
        return "ResolvableProfile[profile=" + this.resolveLabelForGameProfile(resolvableProfile.partialProfile()) + ", skinPatch=" + this.resolveNull(resolvableProfile.skinPatch(), 1) + "]";
    }

    @Subscribe
    private void onSend(PacketEvent.Send send) {
        if (this.getEnabled() && this.getLogSentPackets() && (!this.getOnlyWhileMacroing() || MacroLifecycleManager.INSTANCE.getActiveMacro() != null)) {
            this.applyPayload(send.getPacket(), "SEND");
        }
    }


    private List getStartsWithFilters() {
        return (List) startsWithFiltersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }
}
