package zip.nebula.client.feature.failsafes;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class MassTeleportFailsafeFeature implements FailsafeDetector, FeatureBase {
    public static final MassTeleportFailsafeFeature INSTANCE = new MassTeleportFailsafeFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{new PropertyReference1Impl(MassTeleportFailsafeFeature.class, "enabled", "getEnabled()Z", 0)};
    public static final String FAILSAFE_NAME = "Mass Teleport";
    public static final SettingCategory SETTING_CATEGORY = ConfigManager.getOrCreateCategoryWithDefaults(
        FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Mass Teleport Failsafe", null, null, null, 28, null);
    public static final FailsafeTriggerDelay DETECTION_TRACKER = new FailsafeTriggerDelay(null, 1, null);
    public static final CooldownTimer TRIGGER_COOLDOWN;
    public static final Cache TELEPORT_CLUSTER_CACHE = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();

    @Override
    public String getFailsafeName() {
        return FAILSAFE_NAME;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return SETTING_CATEGORY;
    }

    @Override
    public boolean getEnabled() {
        return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Override
    public void resetDetector() {
        DETECTION_TRACKER.cancel();
        TELEPORT_CLUSTER_CACHE.invalidateAll();
    }

    @Override
    public void triggerFailsafe(Object obj) {
    }

    public final void recordNearbyTeleport(Instant instant, Vec3 vec, double doubleVal) {
        Iterable entries = TELEPORT_CLUSTER_CACHE.asMap().entrySet();
        Iterator it = entries.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                Entry entry = (Entry)item;
                Comparable key = (Instant)entry.getKey();

                do {
                    Object item2 = it.next();
                    Entry entry2 = (Entry)item2;
                    Comparable key2 = (Instant)entry2.getKey();
                    if (key.compareTo(key2) < 0) {
                        item = item2;
                        key = key2;
                    }
                } while (it.hasNext());

                obj = item;
            }
        }

        Entry entry3 = (Entry)obj;
        if (entry3 == null
            || KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, (Instant)entry3.getKey()), DurationKt.toDuration(111, DurationUnit.MILLISECONDS))
                > 0
            || Math.abs(((Number)((Pair)entry3.getValue()).getSecond()).doubleValue() - doubleVal) > 1.0) {
            TELEPORT_CLUSTER_CACHE.put(instant, new Pair(vec, doubleVal));
        }
    }

    public final boolean hasRecentNearbyTeleport(Vec3 vec) {
        Iterable values = TELEPORT_CLUSTER_CACHE.asMap().values();
        boolean flag;
        if (values instanceof Collection && ((Collection)values).isEmpty()) {
            flag = false;
        } else {
            for (Object item : values) {
                Pair pair = (Pair)item;
                if (((Vec3)pair.getFirst()).distanceTo(vec) < 0.01) {
                    return true;
                }
            }

            flag = false;
        }

        return flag;
    }

    public final boolean evaluateMassTeleport(int idx, Rotation rotation, Pair pair, Set set) {
        if (TELEPORT_CLUSTER_CACHE.estimatedSize() < 3L) {
            return false;
        }

        int clusterCount = 0;
        double totalDelta = 0.0;
        for (Object item : TELEPORT_CLUSTER_CACHE.asMap().values()) {
            Pair entry = (Pair)item;
            double delta = ((Number)entry.getSecond()).doubleValue();
            totalDelta += Math.abs(delta);
            clusterCount++;
        }

        if (clusterCount < 3) {
            return false;
        }

        if (TRIGGER_COOLDOWN.hasElapsed(true)) {
            Pair[] pairs = new Pair[]{
                TuplesKt.to("type", "mass_teleport"),
                TuplesKt.to("count", Integer.valueOf(clusterCount)),
                TuplesKt.to("totalDistance", Double.valueOf(totalDelta)),
                TuplesKt.to("rotation", rotation.toString()),
                TuplesKt.to("teleportCheck", String.valueOf(pair)),
                TuplesKt.to("flags", set.toString())
            };
            Map map = MapsKt.mapOf(pairs);
            FailsafeTriggerDelay.scheduleDefault(
                DETECTION_TRACKER,
                idx,
                0L,
                () -> MassTeleportFailsafeFeature.triggerMassTeleportFailsafe(map),
                2,
                null
            );
        }

        return true;
    }



















    private static final Unit triggerMassTeleportFailsafe(Map map) {
        if (INSTANCE.getEnabled()) {
            FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(INSTANCE, 60, map);
            return Unit.INSTANCE;
        } else {
            MinecraftAccessor.getInstance().options.keyUp.setDown(false);
            MinecraftAccessor.getInstance().options.keyLeft.setDown(false);
            MinecraftAccessor.getInstance().options.keyRight.setDown(false);
            MinecraftAccessor.getInstance().options.keyShift.setDown(false);
            MinecraftAccessor.getInstance().options.keySprint.setDown(false);
            if (!MinecraftAccessor.getInstance().options.keyJump.isDown()) {
                InputController.INSTANCE.clickKey(MinecraftAccessor.getInstance().options.keyJump);
            }

            if (!MinecraftAccessor.getInstance().options.keyDown.isDown()) {
                InputController.INSTANCE.clickKey(MinecraftAccessor.getInstance().options.keyDown);
            }

            NebulaChatLogger.processTextSecondary("Mass teleport failsafe is disabled in the config, trying to unstuck instead...");
            return Unit.INSTANCE;
        }
    }

    static {
CooldownTimer cooldownTimer = new CooldownTimer(DurationKt.toDuration(30, DurationUnit.SECONDS));
        cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
        TRIGGER_COOLDOWN = cooldownTimer;
    }

}
