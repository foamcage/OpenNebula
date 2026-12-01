package zip.nebula.client.feature.farming.pest;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.feature.hunting.AutoLassoFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;

import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.PestMacroFeature;
public final class LassoPestsFeature implements FeatureBase {

    public static final LassoPestsFeature INSTANCE = new LassoPestsFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory settingCategory = PestMacroFeature.INSTANCE.getSettingCategory();

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Lasso Pests", null, null, null, 28, null);

    public static final SliderSetting timeoutSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 8, "Lasso Timeout", "How long a pest in range can dodge the lasso before the vacuum is used on it", 3, 60, 0, DurationUnit.SECONDS, ((kotlin.jvm.functions.Function0) LassoPestsFeature::isState), null, 256, null);

    public static final CooldownTimer timeoutDuration = new CooldownTimer(DurationKt.toDuration(600, DurationUnit.MILLISECONDS));

    public static ArmorStand armorStand;

    public static RotationHandle rotationHandle;

    public static final Set itemSet;

    public static final ArrayDeque pendingQueue = new ArrayDeque();

    public static int count = -1;

    private Vec3 resolvePosition(Entity entity, Vec3 vec, Vec3 vec2) {
        BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec2, vec2.add(0.0, -40.0, 0.0), false, false, false, false, null, 124, null);
        return blockHitResult.getType() != Type.BLOCK ? vec2 : new Vec3(vec2.x, blockHitResult.getLocation().y + (vec.y - entity.getY()), vec2.z);
    }

    public final boolean hasState() {
        return (rotationHandle != null) && (rotationHandle.isStateSecondary());
    }

    public final boolean isPosition(Vec3 vec, Vec3 vec2) {
        Vec3 vec3 = vec2.subtract(vec);
        Vec3 vec4 = vec.add(vec3.scale(RangesKt.coerceAtLeast(vec3.length() - 0.7, 0.0) / RangesKt.coerceAtLeast(vec3.length(), 1.0E-6)));
        return RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, vec4, true, false, false, false, null, 120, null).getType() == Type.MISS;
    }


    private void resetState() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    public final String getText() {
        if (!this.getEnabled()) {
            return null;
        } else {
            Integer lasso = this.getLASSO();
            if (lasso != null) {
                int idx = lasso;
                return SkyBlockItemUtils.resolveItems(MinecraftAccessor.getPlayer().getInventory().getItem(idx)).contains("Part of a Toolkit") ? "You must disable Shift + Right-Click ability from your lasso by removing it from the Hunting Toolkit! Skyblock Menu -> Storage -> Toolkits" : null;
            } else {
                return "Put your lasso in the hotbar for Lasso Pests.";
            }
        }
    }




    public static final boolean isState() {
        return !INSTANCE.getEnabled();
    }

    private Vec3 computePosition(Entity entity, Vec3 vec, PestType pestType) {
        double value = (double) 5 + Math.rint(MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) * 0.5);
        return !itemSet.contains(pestType) ? vec.add(invokeWithDefaults(this, 0, 1, null).scale(value)) : this.resolvePosition(entity, vec, vec.add(this.computePosition(4).scale(value)));
    }

    public static Vec3 invokeWithDefaults(LassoPestsFeature lassoPestsFeature, int idx, int index, Object obj) {
        if ((index & 1) != 0) {
            idx = 10;
        }
        return lassoPestsFeature.computePosition(idx);
    }

    public final boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }


    public final Integer getLASSO() {
        String[] strs = new String[] { "_LASSO" };
        return SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return settingCategory;
    }











    public final boolean isPosition(Vec3 vec) {
        Sequence sequence = MobHeadTextureUtil.getSequence();
        sequence = SequencesKt.filter(sequence, LassoPestsFeature.Holder.INSTANCE);
        Iterator it = sequence.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                ArmorStand armorStand2 = (ArmorStand) item;
                if (!AutoLassoFeature.INSTANCE.canArmorStand(armorStand2)) {
                    continue;
                }
                obj = item;
                break;
            }
        obj = (ArmorStand) obj;
        if ((ArmorStand) obj == null) {
            return false;
        } else {
            ArmorStand armorStand3 = (ArmorStand) obj;
            if (AutoLassoFeature.INSTANCE.getArmorStandAlt() != null) {
                return false;
            } else if (armorStand3 == armorStand) {
                return true;
            } else {
                Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
                double value = armorStand3.position().subtract(armorStand3.getPosition(0.0F)).dot(armorStand3.position().subtract(eyePosition).normalize());
                if (value < 0.2) {
                    return false;
                } else {
                    Vec3 vec2 = armorStand3.position().add(0.0, 2.6, 0.0).subtract(eyePosition);
                    Vec3 vec3 = vec.subtract(eyePosition);
                    if (vec2.length() < vec3.length() + 1.5 && vec2.horizontalDistance() < vec3.horizontalDistance() + 1.5) {
                        return false;
                    } else {
                        String str = "%.1f";
                        Object[] objs = new Object[] { armorStand3.distanceTo(MinecraftAccessor.getPlayer()) };
                        NebulaChatLogger.logText("Pest Macro", "Lasso missed, retracting it from " + String.format(str, objs) + " blocks away");
                        InputController.INSTANCE.rightClick();
                        armorStand = armorStand3;
                        timeoutDuration.rewindByDuration(KotlinStdlib.durationZero());
                        return true;
                    }
                }
            }
        }
    }

    public final void resetEntity(Entity entity) {
        if (entity.getId() != count) {
            count = entity.getId();
            pendingQueue.clear();
        }
        pendingQueue.addLast(entity.position());
        while (pendingQueue.size() > 21) {
            pendingQueue.removeFirst();
        }
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(LassoPestsFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(LassoPestsFeature.class, "timeout", "getTimeout()Ljava/lang/Number;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        PestType[] pestTypes = new PestType[] { PestType.Cricket, PestType.Locust, PestType.PrayingMantis };
        itemSet = SetsKt.setOf(pestTypes);
    }

    private Vec3 computePosition(int idx) {
        if (pendingQueue.size() < 2) {
            return Vec3.ZERO;
        } else {
            int index = Math.min(idx, pendingQueue.size() - 1);
            return ((Vec3) pendingQueue.last()).subtract((Vec3) pendingQueue.get(pendingQueue.size() - 1 - index)).scale(1.0 / (double) index);
        }
    }

    public final boolean isEntity(Entity entity, Vec3 vec, PestType pestType, boolean flag) {
        RotationTarget rotationTarget = null;
        if (MinecraftAccessor.getInstance().gui.overlay() == null && MinecraftAccessor.getInstance().gui.screen() == null) {
            boolean matched = itemSet.contains(pestType);
            Vec3 vec2 = this.computePosition(entity, vec, pestType);
            Vec3 vec3 = INSTANCE.isPosition(MinecraftAccessor.getPlayer().getEyePosition(), vec2) ? vec2 : null;
            if (vec3 == null) {
                vec3 = vec;
            }
            Vec3 vec4 = vec3;
            if (CooldownTimer.hasElapsedWithDefaults(timeoutDuration, false, 1, null) && this.isPositionPrimary(vec4)) {
                label111: {
                    if (rotationHandle != null) {
                        RotationHandle rotationHandle2 = rotationHandle;
                        RotationHandle rotationHandle3 = rotationHandle2.isStateSecondary() ? rotationHandle2 : null;
                        if (rotationHandle3 != null) {
                            rotationTarget = rotationHandle3.getClientInterface();
                            break label111;
                        }
                    }
                    rotationTarget = null;
                }
                RotationTarget rotationTarget2 = rotationTarget;
                Vec3 vec5 = rotationTarget2 instanceof PositionAim ? (rotationTarget2 instanceof PositionAim ? (PositionAim) rotationTarget2 : null).getPosition() : null;
                if (vec5 == null || vec5.distanceTo(vec4) > 0.6) {
                    rotationHandle = RotationController.INSTANCE.computeRotationHandle(new PositionAim(vec4, 0.6), new AimSettings(0.7), flag || vec5 == null);
                }
                LocalPlayer player = MinecraftAccessor.getPlayer();
                Rotation rotationAlt = Rotation.COMPANION.getRotationAlt();
                if (rotationAlt.computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec4, null, 2, null)) > 8.0F) {
                    return false;
                } else {
                    double value = this.resolveDistance(matched ? 4 : 20);
                    float amount = new Rotation(player.yRotO, player.xRotO).computeDistance(new Rotation(player.getYRot(), player.getXRot()));
                    if (!(amount > (value > 0.15 ? 6.0F : 1.5F)) && !(value > 0.5) && (!matched || !(Math.abs(this.computePosition(1).y) > 0.1))) {
                        InputController.INSTANCE.rightClick();
                        timeoutDuration.reset();
                        this.resetState();
                        return true;
                    } else {
                        return false;
                    }
                }
            } else {
                this.resetState();
                return false;
            }
        } else {
            return false;
        }
    }

    public final boolean isPositionPrimary(Vec3 vec) {
        return MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) < 10.0 && this.isPosition(MinecraftAccessor.getPlayer().getEyePosition(), vec);
    }

    public final void processTarget() {
        timeoutDuration.rewindByDuration(KotlinStdlib.durationZero());
        armorStand = null;
        pendingQueue.clear();
        count = -1;
    }

    public final Vec3 resolvePositionAlt(Entity entity, Vec3 vec, PestType pestType) {
        Vec3 vec2 = invokeWithDefaults(this, 0, 1, null).multiply(1.0, 0.0, 1.0).scale(20.0);
        Vec3 vec3 = vec.add(vec2.length() > 15.0 ? vec2.normalize().scale(15.0) : vec2);
        return itemSet.contains(pestType) ? this.resolvePosition(entity, vec, vec3) : vec3;
    }

    public final Number getTimeout() {
        return (Number) timeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private double resolveDistance(int idx) {
        double value;
        if (pendingQueue.size() < 2) {
            value = 0.0;
        } else {
            Iterable iterable = CollectionsKt.takeLast(pendingQueue, idx + 1);
            Iterator it = iterable.iterator();
            List list;
            if (!it.hasNext()) {
                list = CollectionsKt.emptyList();
            } else {
                List list2 = new ArrayList();
                Object obj = it.next();
                while (it.hasNext()) {
                    Object item = it.next();
                    Vec3 vec = (Vec3) item;
                    Vec3 vec2 = (Vec3) obj;
                    list2.add(vec2.distanceTo(vec));
                    obj = item;
                }
                list = list2;
            }
            value = CollectionsKt.averageOfDouble(list);
        }
        return value;
    }

    public final boolean isStatePrimary() {
        Sequence sequence = MobHeadTextureUtil.getSequence();
        sequence = SequencesKt.filter(sequence, LassoPestsFeature.PrimaryHolder.INSTANCE);
        Iterator it = sequence.iterator();
        boolean flag;
        flag = false;
        while (it.hasNext()) {
                Object obj = it.next();
                ArmorStand armorStand2 = (ArmorStand) obj;
                if (!AutoLassoFeature.INSTANCE.canArmorStand(armorStand2)) {
                    continue;
                }
                flag = true;
                break;
            }
        return flag;
    }


    public static final class Holder implements Function1 {

        public static final LassoPestsFeature.Holder INSTANCE = new LassoPestsFeature.Holder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class PrimaryHolder implements Function1 {

        public static final LassoPestsFeature.PrimaryHolder INSTANCE = new LassoPestsFeature.PrimaryHolder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }
}
