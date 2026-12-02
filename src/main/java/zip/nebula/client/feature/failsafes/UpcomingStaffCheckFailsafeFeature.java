package zip.nebula.client.feature.failsafes;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.entity.Relative;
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
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;

public final class UpcomingStaffCheckFailsafeFeature implements FailsafeDetector, FeatureBase {
    public static final UpcomingStaffCheckFailsafeFeature INSTANCE = new UpcomingStaffCheckFailsafeFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{new PropertyReference1Impl(UpcomingStaffCheckFailsafeFeature.class, "enabled", "getEnabled()Z", 0)};
    public static final String UPCOMING_STAFF_CHECK_LABEL = "Upcoming Staff Check";
    public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(
        FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
    public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));

    @Override
    public String getFailsafeName() {
        return UPCOMING_STAFF_CHECK_LABEL;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return failsafeSetting;
    }

    @Override
    public boolean getEnabled() {
        return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Override
    public void resetDetector() {
    }

    @Override
    public void triggerFailsafe(Object obj) {
    }

    public final boolean isStaffCheckTeleportPacket(ClientboundPlayerPositionPacket clientboundPlayerPositionPacket) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }

        Set<Relative> relatives = clientboundPlayerPositionPacket.relatives();
        double x = relatives.contains(Relative.X)
            ? player.getX() + clientboundPlayerPositionPacket.change().position().x
            : clientboundPlayerPositionPacket.change().position().x;
        double y = relatives.contains(Relative.Y)
            ? player.getY() + clientboundPlayerPositionPacket.change().position().y
            : clientboundPlayerPositionPacket.change().position().y;
        double z = relatives.contains(Relative.Z)
            ? player.getZ() + clientboundPlayerPositionPacket.change().position().z
            : clientboundPlayerPositionPacket.change().position().z;
        Vec3 targetPos = new Vec3(x, y, z);

        float yaw = relatives.contains(Relative.Y_ROT)
            ? player.getYRot() + clientboundPlayerPositionPacket.change().yRot()
            : clientboundPlayerPositionPacket.change().yRot();
        float pitch = relatives.contains(Relative.X_ROT)
            ? player.getXRot() + clientboundPlayerPositionPacket.change().xRot()
            : clientboundPlayerPositionPacket.change().xRot();
        Rotation targetRot = new Rotation(yaw, pitch);

        double targetDistSqr = targetPos.distanceToSqr(Vec3.ZERO);
        double playerDistSqr = player.position().distanceToSqr(Vec3.ZERO);
        if (targetDistSqr < 0.01 && playerDistSqr > 4.0) {
            if (this.getEnabled() && TIMEOUT_DURATION.hasElapsed(true)) {
                Pair[] pairs = new Pair[]{
                    TuplesKt.to("position", targetPos.toString()),
                    TuplesKt.to("rotation", targetRot.toString())
                };
                FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 50, MapsKt.mapOf(pairs));
            }
            return true;
        }

        return false;
    }



















}
