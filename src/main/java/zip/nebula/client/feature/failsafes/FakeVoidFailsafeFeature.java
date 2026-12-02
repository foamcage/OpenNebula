package zip.nebula.client.feature.failsafes;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.reflect.KClass;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
import zip.nebula.client.feature.mining.DwarvenCommissionsMacroFeature;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class FakeVoidFailsafeFeature implements FailsafeDetector, FeatureBase {
    public static final FakeVoidFailsafeFeature INSTANCE = new FakeVoidFailsafeFeature();
    public static List items;
    public static boolean active;
    public static final String FAKE_VOID_LABEL = "Fake Void";
    public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(
        FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
    );
    public static final boolean enabled = true;
    public static final Set entries;
    public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));
    public static final CooldownTimer ALT_TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));

    private boolean shouldItems() {
        List secondaryItems = TabListStateTracker.INSTANCE.getSecondaryItems();
        if (items != secondaryItems) {
            items = secondaryItems;
            Iterable iterable = secondaryItems;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                flag = false;
            } else {
                Iterator it = iterable.iterator();

                flag = false;
                while (it.hasNext()) {

                    Object obj = it.next();
                    String str = (String)obj;
                    CharSequence text = str;
                    String[] strs = new String[]{"Cold: -99", "Cold: -100"};
                    if (NebulaRuntime.valueWithDefaults(text, strs, false, 2, null)) {
                        flag = true;
                        break;
                    }
                }
            }

            active = flag;
        }

        return active;
    }

    @Override
    public String getFailsafeName() {
        return FAKE_VOID_LABEL;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return failsafeSetting;
    }

    @Override
    public boolean getEnabled() {
        return enabled;
    }

    @Override
    public void resetDetector() {
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        ALT_TIMEOUT_DURATION.reset();
    }

    @Override
    public void triggerFailsafe(Object obj) {
        FailsafeGeneralFeature.applyWithDefaults(FailsafeGeneralFeature.INSTANCE, this, 70, null, 4, null);
    }

    public final boolean isFakeVoidPosition(Vec3 vec) {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro == null) {
            return false;
        }

        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }

        if (player.getMaxHealth() <= 20.0F) {
            return false;
        }

        if (!entries.contains(activeMacro) || !this.getEnabled()) {
            return false;
        }

        if (!CooldownTimer.hasElapsedWithDefaults(ALT_TIMEOUT_DURATION, false, 1, null)) {
            return false;
        }

        if (this.shouldItems()) {
            return true;
        }

        if (KotlinStdlib.durationCompare(
                KotlinStdlib.instantMinus(System.INSTANCE.now(), DeathFailsafe.instant),
                DurationKt.toDuration(5, DurationUnit.SECONDS)
            )
            < 0) {
            return true;
        }

        if (player.getY() < 0.0 || vec.y - player.getY() > 20.0) {
            if (TIMEOUT_DURATION.hasElapsed(true)) {
                this.triggerFailsafe(vec);
            }
            return true;
        }

        return false;
    }



















    static {
        Object[] objs = new Object[]{DwarvenCommissionsMacroFeature.INSTANCE, MiningMacroFeature.INSTANCE};
        entries = SetsKt.setOf(objs);
    }

}
