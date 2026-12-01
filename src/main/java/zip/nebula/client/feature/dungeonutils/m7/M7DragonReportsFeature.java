package zip.nebula.client.feature.dungeonutils.m7;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.puzzle.M7DragonDeathTracker;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.dungeonutils.room.DungeonListener;
public final class M7DragonReportsFeature implements FeatureBase {

    public static final M7DragonReportsFeature INSTANCE = new M7DragonReportsFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory m7DragonReportsCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "M7 Dragon Reports", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Dragon Reports", null, null, null, 28, null);

    public static final ToggleSetting reportHitsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Observed Hit Report", "Sound-based estimates: total, skip window, first second, and time to five hits.", ((kotlin.jvm.functions.Function0) M7DragonReportsFeature::shouldReportsReadyAlt), null, 16, null);

    public static final ToggleSetting reportSpraySetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Observed Spray Report", null, ((kotlin.jvm.functions.Function0) M7DragonReportsFeature::shouldReportsReadySecondary), null, 20, null);

    public static final ToggleSetting reportLifetimeSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Dragon Lifetime Report", null, ((kotlin.jvm.functions.Function0) M7DragonReportsFeature::shouldReportsReady), null, 20, null);

    public static final Set trackedSet = new LinkedHashSet();

    public static final boolean shouldReportsReady() {
        return !INSTANCE.getEnabled();
    }

    private boolean getReportLifetime() {
        return (Boolean) reportLifetimeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }


    public static final boolean shouldReportsReadySecondary() {
        return !INSTANCE.getEnabled();
    }




    public static final boolean shouldReportsReadyAlt() {
        return !INSTANCE.getEnabled();
    }

    public final void updateDragonReports() {
        int idx = 0;
        String str = null;
        List list = null;
        if (this.getEnabled() && DungeonListener.INSTANCE.isListenerReadySecondary()) {
            M7DragonDeathTracker health = DungeonListener.INSTANCE.getHealth();
            Iterable values = health.getOrderedMap().values();
            for (Object item : values) {
                M7DragonAttempt m7DragonAttempt = (M7DragonAttempt) item;
                Long spawnTick = m7DragonAttempt.getSpawnTick();
                if (spawnTick != null) {
                    long val = spawnTick.longValue();
                    long val2 = DungeonListener.INSTANCE.getTimestampSecondary() - val;
                    if (!m7DragonAttempt.isReported() && (val2 >= 90L || m7DragonAttempt.getState() == M7DragonLifecycleState.DEAD)) {
                        m7DragonAttempt.setReported(true);
                        if (INSTANCE.getReportHits() && (m7DragonAttempt.getColor() == M7DragonSplitsFeature.INSTANCE.getRed() || !m7DragonAttempt.getHitTickOffsets().isEmpty())) {
                            Iterable hitTickOffsets = m7DragonAttempt.getHitTickOffsets();
                            int index;
                            if (hitTickOffsets instanceof Collection && ((Collection) hitTickOffsets).isEmpty()) {
                                index = 0;
                            } else {
                                int index2 = 0;
                                for (Object item2 : hitTickOffsets) {
                                    long val3 = ((Number) item2).longValue();
                                    if (val3 < 20L) {
                                        if (++index2 < 0) {
                                            CollectionsKt.throwCountOverflow();
                                        }
                                    }
                                }
                                index = index2;
                            }
                            int index3 = index;
                            Iterable hitTickOffsets2 = m7DragonAttempt.getHitTickOffsets();
                            int index4;
                            if (hitTickOffsets2 instanceof Collection && ((Collection) hitTickOffsets2).isEmpty()) {
                                index4 = 0;
                            } else {
                                int index5 = 0;
                                for (Object item3 : hitTickOffsets2) {
                                    long val4 = ((Number) item3).longValue();
                                    if (val4 <= (long) m7DragonAttempt.getColor().getCountFallback()) {
                                        if (++index5 < 0) {
                                            CollectionsKt.throwCountOverflow();
                                        }
                                    }
                                }
                                index4 = index5;
                            }
                            label146: {
                                idx = index4;
                                spawnTick = (Long) CollectionsKt.getOrNull(m7DragonAttempt.getHitTickOffsets(), 4);
                                if (spawnTick != null) {
                                    long val5 = spawnTick.longValue();
                                    str = val5 + "t";
                                    if (val5 + "t" != null) {
                                        break label146;
                                    }
                                }
                                str = "not reached";
                            }
                            String text = str;
                            String labelSecondary = m7DragonAttempt.getColor().getLabelSecondary();
                            String label = m7DragonAttempt.getColor().getLabel();
                            int count = m7DragonAttempt.getHitTickOffsets().size();
                            Long val6 = (Long) CollectionsKt.lastOrNull(m7DragonAttempt.getHitTickOffsets());
                            long val7 = val6 != null ? val6 : 0L;
                            int index6 = count;
                            String text2 = label;
                            NebulaChatLogger.processTextSecondary(labelSecondary + text2 + " \u00a77observed hits: \u00a7f" + index6 + " \u00a77(last " + val7 + "t), stack \u00a7f" + index3 + "\u00a77, skip \u00a7f" + idx + "\u00a77, five hits \u00a7f" + text);
                        }
                    }
                    if (m7DragonAttempt.getState() == M7DragonLifecycleState.DEAD && trackedSet.add(TuplesKt.to(m7DragonAttempt.getColor(), m7DragonAttempt.getAttemptNumber()))) {
                        List list2 = new ArrayList();
                        if (INSTANCE.getReportLifetime()) {
                            String text3 = "alive %.2fs";
                            Object[] objs = new Object[1];
                            Long deathTick = m7DragonAttempt.getDeathTick();
                            objs[0] = (double) ((deathTick != null ? deathTick : DungeonListener.INSTANCE.getTimestampSecondary()) - m7DragonAttempt.getSpawnTick()) / 20.0;
                            list2.add(String.format(text3, objs));
                        }
                        if (INSTANCE.getReportSpray()) {
                            String text4;
                            label178: {
                                list = list2;
                                Long iceSprayTick = m7DragonAttempt.getIceSprayTick();
                                if (iceSprayTick != null) {
                                    val = iceSprayTick.longValue();
                                    text4 = "sprayed at " + (val - m7DragonAttempt.getSpawnTick()) + "t";
                                    list = list2;
                                    if (text4 != null) {
                                        break label178;
                                    }
                                }
                                text4 = "no spray seen";
                            }
                            list.add(text4);
                        }
                        if (!list2.isEmpty()) {
                            NebulaChatLogger.processTextSecondary(m7DragonAttempt.getColor().getLabelSecondary() + m7DragonAttempt.getColor().getLabel() + " \u00a77" + KotlinStringUtils.joinToString(list2, " | "));
                        }
                    }
                }
            }
        }
    }


    @Override
    public SettingCategory getSettingCategory() {
        return m7DragonReportsCategory;
    }











    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        if (this.getEnabled() && DungeonListener.INSTANCE.isHealth()) {
            this.updateDragonReports();
        }
    }

    public final void clearState() {
        trackedSet.clear();
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(M7DragonReportsFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(M7DragonReportsFeature.class, "reportHits", "getReportHits()Z", 0), new PropertyReference1Impl(M7DragonReportsFeature.class, "reportSpray", "getReportSpray()Z", 0), new PropertyReference1Impl(M7DragonReportsFeature.class, "reportLifetime", "getReportLifetime()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.clearState();
    }

    private boolean getReportHits() {
        return (Boolean) reportHitsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean getReportSpray() {
        return (Boolean) reportSpraySetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

}
