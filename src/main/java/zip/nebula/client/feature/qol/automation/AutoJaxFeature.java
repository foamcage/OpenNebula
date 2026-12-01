package zip.nebula.client.feature.qol.automation;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.npc.SkyBlockWikiNpcLookup;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
public final class AutoJaxFeature implements FeatureBase {

    public static final AutoJaxFeature INSTANCE = new AutoJaxFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory autoJaxCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Auto Jax", null, 2, null);

    public static final ToggleSetting autoJaxSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Auto Jax", null, null, null, 28, null);

    public static final SliderSetting rotationModifierSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Rotation Modifier", null, 0.0, 1.5, 1, null, null, null, 452, null);

    public static final List items;

    public static boolean active;

    public static int count;

    public static Rotation rotation;

    private Rotation resolveRotation(BlockPos pos) {
        Rotation rotation2 = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, 100.0, null, false, false, false, false, false, false, false, null, 2044, null);
        if (rotation2 == null) {
            return null;
        } else {
            Rotation rotation3 = rotation2;
            double distSq = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer()).distanceToSqr(WorldUtils.centerOf(pos));
            float amount = 0.005F * (float) distSq * 2.0F;
            return rotation3.copy(0.0F, -amount);
        }
    }

    @Subscribe
    private void onTitle(OverlayTitleEvent.Title title) {
        if (this.getAutoJax() && !active && Objects.equals(NebulaRuntime.parseTextSecondary(title.getText().getString()), "GO")) {
            this.updateAutoJaxSecondary();
        }
    }

    private Number getRotationModifier() {
        return (Number) rotationModifierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public static final void updateAutoJax() {
        InputController.INSTANCE.leftClick();
        INSTANCE.updateCount();
    }

    private void updateAutoJaxSecondary() {
        int idx = this.resolveCountSecondary();
        if (idx == -1) {
            NebulaChatLogger.processTextSecondary("Auto Jax", "Unable to find a shortbow!");
        } else {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
            active = true;
            count = 0;
            rotation = null;
            RotationController.INSTANCE.stopTask();
            NebulaChatLogger.processTextAlternate("Auto Jax", "Enabled");
        }
    }

    private boolean getAutoJax() {
        return (Boolean) autoJaxSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Subscribe
    private void onPre(MinecraftTickEvent.Pre pre) {
        if (this.getAutoJax() && active && !RotationController.INSTANCE.isRunning()) {
            BlockPos orNull = (BlockPos) CollectionsKt.getOrNull(items, count);
            if (orNull == null) {
                this.updateActive();
            } else {
                BlockPos pos = orNull;
                Rotation rotation2 = rotation;
                if (rotation == null) {
                    Rotation rotation3 = this.resolveRotation(pos);
                    rotation = rotation3;
                    rotation2 = rotation3;
                    if (rotation3 == null) {
                        return;
                    }
                }
                Rotation rotation4 = rotation2;
                RotationTarget exactAim = new ExactAim(rotation4);
                double value = this.getRotationModifier().doubleValue();
                Runnable task = AutoJaxFeature::updateAutoJax;
                RotationController.invokeWithDefaults(RotationController.INSTANCE, exactAim, new AimSettings(value, true, false, null, null, task, 24, null), false, 4, null);
            }
        }
    }


    private void updateCount() {
        Integer intVal = this.resolveCount();
        if (intVal != null) {
            int idx = intVal;
            count = idx;
            rotation = null;
        } else {
            this.updateActive();
        }
    }


    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (active) {
            this.updateActive();
        }
    }



    private Integer resolveCount() {
        Iterable iterable = CollectionsKt.plus(CollectionsKt.drop(CollectionsKt.getIndices(items), count + 1), CollectionsKt.take(CollectionsKt.getIndices(items), count + 1));
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                int idx = ((Number) item).intValue();
                if (!INSTANCE.matchesBlockPos((BlockPos) items.get(idx))) {
                    continue;
                }
                obj = item;
                break;
            }
        return (Integer) obj;
    }

    private void updateActive() {
        active = false;
        count = 0;
        rotation = null;
        RotationController.INSTANCE.stopTask();
        NebulaChatLogger.processTextSecondary("Auto Jax", "Disabled");
    }


    @Override
    public SettingCategory getSettingCategory() {
        return autoJaxCategory;
    }











    private int resolveCountSecondary() {
        boolean flag = false;
        Iterable intRange = new IntRange(0, 8);
        Iterator it = intRange.iterator();
        Object player;
        while (true) {
            if (!it.hasNext()) {
                player = null;
                break;
            }
            Object obj;
            label59: {
                obj = it.next();
                int idx = ((Number) obj).intValue();
                player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    Inventory inventory = ((LocalPlayer) player).getInventory();
                    if (inventory != null) {
                        ItemStack itemStack = inventory.getItem(idx);
                        if (itemStack != null) {
                            List list = SkyBlockItemUtils.resolveItems(itemStack);
                            if (list != null) {
                                Iterable iterable = list;
                                boolean matched;
                                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                                    matched = false;
                                } else {
                                    Iterator it2 = iterable.iterator();
                                    matched = false;
                                    while (it2.hasNext()) {
                                        Object item = it2.next();
                                        String str = (String) item;
                                        if (NebulaRuntime.parseTextSecondary(str).contains("Shortbow")) {
                                            matched = true;
                                            break;
                                        }
                                    }
                                }
                                flag = matched;
                                break label59;
                            }
                        }
                    }
                }
                flag = false;
            }
            if (flag) {
                player = obj;
                break;
            }
        }
        return (java.lang.Integer)(player) != null ? (java.lang.Integer)(player) : -1;
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        if (this.getAutoJax() && active) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            if (str.startsWith("Cancelled! You cannot leave the pressure plate") || str.contains("You completed Practice Mode")) {
                this.updateActive();
            }
        }
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(AutoJaxFeature.class, "autoJax", "getAutoJax()Z", 0), new PropertyReference1Impl(AutoJaxFeature.class, "rotationModifier", "getRotationModifier()Ljava/lang/Number;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        FeatureBase.decoratorSettingWithDefaults(INSTANCE, "Requires Shortbow", null, null, null, null, null, 62, null);
        BlockPos[] posArr = new BlockPos[] { new BlockPos(-63, 63, -86), new BlockPos(-63, 62, -82), new BlockPos(-63, 61, -78), new BlockPos(-61, 63, -73), new BlockPos(-56, 63, -71), new BlockPos(-55, 61, -71), new BlockPos(-51, 63, -71), new BlockPos(-46, 60, -75), new BlockPos(-47, 64, -78), new BlockPos(-46, 62, -80), new BlockPos(-44, 63, -82), new BlockPos(-44, 62, -87), new BlockPos(-46, 64, -88), new BlockPos(-52, 66, -86) };
        items = CollectionsKt.listOf(posArr);
    }

    private boolean matchesBlockPos(BlockPos pos) {
        BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos);
        return blockStateOrCached.getBlock() instanceof RedstoneLampBlock && !(Boolean) blockStateOrCached.getValue(RedstoneLampBlock.LIT);
    }

}
