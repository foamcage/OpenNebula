package zip.nebula.client.feature.hunting;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.human.IdleLookHandle;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
public final class AutoLassoFeature implements FeatureBase {

    public static final AutoLassoFeature INSTANCE = new AutoLassoFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory helpersCategory = ConfigManager.getOrCreateCategoryWithDefaults(HuntingModule.INSTANCE.getConfigManager(), "Helpers", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Auto Lasso", null, null, null, 28, null);

    public static ArmorStand armorStand;

    public static ArmorStand activeArmorStand;

    public static int counter;

    public static RotationHandle rotationHandle;

    public static IdleLookHandle component;

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        armorStand = null;
        activeArmorStand = null;
        this.updateAutoLasso();
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        if (!MacroLifecycleManager.INSTANCE.hasState()) {
            if (this.getEnabled()) {
                boolean flag;
                label31: {
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    if (player != null) {
                        ItemStack mainHandItem = player.getMainHandItem();
                        if (mainHandItem != null) {
                            String str = SkyBlockItemUtils.resolveText(mainHandItem);
                            if (str != null) {
                                flag = str.endsWith("_LASSO");
                                break label31;
                            }
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    this.updateAutoLassoNow();
                    return;
                }
            }
            this.updateAutoLasso();
        }
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }





    public final boolean canArmorStand(ArmorStand armorStand2) {
        boolean flag = false;
        if (armorStand2.isAlive() && !armorStand2.isRemoved()) {
            Entity firstPassenger = armorStand2.getFirstPassenger();
            Bat bat = firstPassenger instanceof Bat ? (Bat) firstPassenger : null;
            boolean matched;
            if (!(firstPassenger instanceof Bat)) {
                matched = false;
            } else {
                label62: {
                    Bat bat2 = bat;
                    if (bat2.isAlive() && !bat2.isRemoved()) {
                        Entity leashHolder = bat2.getLeashHolder();
                        boolean matched2;
                        if (leashHolder != null) {
                            Entity entity = leashHolder;
                            matched2 = entity == MinecraftAccessor.getPlayer();
                        } else {
                            matched2 = false;
                        }
                        if (matched2) {
                            flag = true;
                            break label62;
                        }
                    }
                    flag = false;
                }
                matched = flag;
            }
            if (matched && (double) MinecraftAccessor.getPlayer().distanceTo(armorStand2) < 50.0) {
                return true;
            }
        }
        return false;
    }

    public final ArmorStand getArmorStand() {
        return armorStand;
    }


    @Override
    public SettingCategory getSettingCategory() {
        return helpersCategory;
    }


    private void updateAutoLasso() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
        if (component != null) {
            IdleLookHandle idleLookHandle = component;
            RotationController.INSTANCE.applyTarget(idleLookHandle);
        }
        component = null;
    }

    public final void updateAutoLassoNow() {
        if ((armorStand != null) && (!armorStand.isRemoved())) {
            this.updateAutoLasso();
        } else {
            ArmorStand armorStandAlt = this.getArmorStandAlt();
            if (armorStandAlt == null) {
                this.updateAutoLasso();
            } else {
                ArmorStand armorStand2 = armorStandAlt;
                Sequence sequence = MobHeadTextureUtil.getSequence();
                sequence = SequencesKt.filter(sequence, AutoLassoFeature.ActiveArmorStandFilter.INSTANCE);
                Iterator it = sequence.iterator();
                armorStandAlt = null;
                while (it.hasNext()) {
                    Object obj = it.next();
                    ArmorStand armorStand3 = (ArmorStand) obj;
                    if (armorStand3.isAlive() && !armorStand3.isRemoved() && Objects.equals(StringsKt.trim(NebulaRuntime.parseTextSecondary(armorStand3.getName().getString())).toString(), "REEL") && armorStand3.distanceToSqr(armorStand2) < 4.0) {
                        armorStandAlt = (ArmorStand) obj;
                        break;
                    }
                }
                ArmorStand armorStand4 = armorStandAlt;
                if (armorStand4 != null) {
                    if (armorStand4 != activeArmorStand) {
                        activeArmorStand = armorStand4;
                        counter = Random.Default.nextInt(4, 8);
                    }
                    counter += -1;
                    if (counter <= 0) {
                        INSTANCE.updateAutoLasso();
                        InputController.INSTANCE.rightClick();
                        armorStand = armorStand4;
                    }
                } else {
                    Vec3 vec = armorStand2.position().add(0.0, -0.5, 0.0);
                    PositionAim positionAim = new PositionAim(vec, MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) * 0.07);
                    if (((rotationHandle != null) && (rotationHandle.isStateSecondary())) || !positionAim.isAimWithinTolerance(MinecraftAccessor.getPlayer().getEyePosition(), Rotation.COMPANION.getRotationSecondary())) {
                        rotationHandle = RotationController.INSTANCE.computeRotationHandle(positionAim, new AimSettings(1.0, false, false, null, null, ((Runnable) AutoLassoFeature::updateAutoLassoSafe), 26, null), (!(rotationHandle != null) || (!rotationHandle.isStateSecondary())));
                    }
                }
            }
        }
    }










    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(AutoLassoFeature.class, "enabled", "getEnabled()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    public static final void updateAutoLassoSafe() {
        component = RotationController.invokeWithDefaults(RotationController.INSTANCE, 2.0F, 0.5, 0.0, null, 0.0, 28, null);
    }

    public final ArmorStand getArmorStandAlt() {
        Sequence sequence = MobHeadTextureUtil.getSequence();
        List list = SequencesKt.toList(SequencesKt.filter(sequence, AutoLassoFeature.ArmorStandFilter.INSTANCE));
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            ArmorStand armorStand2 = (ArmorStand) item;
            if (this.canArmorStand(armorStand2)) {
                list2.add(item);
            }
        }
        iterable = (List) list2;
        Iterator it = iterable.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item3 = it.next();
            if (!it.hasNext()) {
                obj = (ArmorStand) item3;
            } else {
                ArmorStand armorStand3 = (ArmorStand) item3;
                double distSq = armorStand3.distanceToSqr(MinecraftAccessor.getPlayer());
                do {
                    Object item4 = it.next();
                    ArmorStand armorStand4 = (ArmorStand) item4;
                    double distSq2 = armorStand4.distanceToSqr(MinecraftAccessor.getPlayer());
                    if (Double.compare(distSq, distSq2) > 0) {
                        item3 = item4;
                        distSq = distSq2;
                    }
                } while (it.hasNext());
                obj = (ArmorStand) item3;
            }
        }
        if (obj != null) {
            Entity firstPassenger = ((ArmorStand) obj).getFirstPassenger();
            if (firstPassenger != null) {
                Entity entity = firstPassenger;
                Iterable iterable2 = list;
                Collection list3 = new ArrayList();
                for (Object item2 : iterable2) {
                    ArmorStand armorStand5 = (ArmorStand) item2;
                    if (INSTANCE.canArmorStand(armorStand5, entity)) {
                        list3.add(item2);
                    }
                }
                Iterable iterable3 = (List) list3;
                Iterator it2 = iterable3.iterator();
                if (!it2.hasNext()) {
                    obj = null;
                } else {
                    Object item5 = it2.next();
                    if (!it2.hasNext()) {
                        obj = (ArmorStand) item5;
                    } else {
                        ArmorStand armorStand6 = (ArmorStand) item5;
                        double distSq3 = armorStand6.distanceToSqr(entity);
                        do {
                            Object item6 = it2.next();
                            ArmorStand armorStand7 = (ArmorStand) item6;
                            double distSq4 = armorStand7.distanceToSqr(entity);
                            if (Double.compare(distSq3, distSq4) > 0) {
                                item5 = item6;
                                distSq3 = distSq4;
                            }
                        } while (it2.hasNext());
                        obj = (ArmorStand) item5;
                    }
                }
                return ((ArmorStand)(obj));
            }
        }
        return null;
    }

    private boolean canArmorStand(ArmorStand armorStand2, Entity entity) {
        boolean flag = false;
        if (armorStand2.isAlive() && !armorStand2.isRemoved() && armorStand2.isMarker() && armorStand2.isCustomNameVisible()) {
            Component customName = armorStand2.getCustomName();
            boolean matched;
            if (customName != null) {
                label82: {
                    label102: {
                        Component component2 = customName;
                        if (component2.getString().length() > 0 && StringsKt.isBlank(component2.getString())) {
                            if (component2.getStyle().isStrikethrough()) {
                                break label102;
                            }
                            Iterable siblings = component2.getSiblings();
                            boolean matched2;
                            if (siblings instanceof Collection && ((Collection) siblings).isEmpty()) {
                                matched2 = false;
                            } else {
                                Iterator it = siblings.iterator();
                                matched2 = false;
                                while (it.hasNext()) {
                                    Object obj = it.next();
                                    Component component3 = (Component) obj;
                                    if (component3.getStyle().isStrikethrough()) {
                                        matched2 = true;
                                        break;
                                    }
                                }
                            }
                            if (matched2) {
                                break label102;
                            }
                        }
                        flag = false;
                        break label82;
                    }
                    flag = true;
                }
                matched = flag;
            } else {
                matched = false;
            }
            if (matched && armorStand2.distanceToSqr(entity) < 9.0) {
                return true;
            }
        }
        return false;
    }


    public static final class ArmorStandFilter implements Function1 {

        public static final AutoLassoFeature.ArmorStandFilter INSTANCE = new AutoLassoFeature.ArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }

    public static final class ActiveArmorStandFilter implements Function1 {

        public static final AutoLassoFeature.ActiveArmorStandFilter INSTANCE = new AutoLassoFeature.ActiveArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }
}
