package zip.nebula.client.feature.combat.diana;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.DianaMacroFeature;
public final class DianaPowerOrbManager {

    public static final DianaPowerOrbManager INSTANCE = new DianaPowerOrbManager();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final ToggleSetting enabledSetting = SettingCategory.invokeWithDefaults(DianaMacroFeature.INSTANCE.getSettingCategory(), false, "Place Power Orb", null, null, null, 28, null);

    public static final OrderableMultiSelectSetting selectedMobsSetting = SettingCategory.invokeWithDefaultsAlt(DianaMacroFeature.INSTANCE.getSettingCategory(), new int[0], "Power Orb Mobs", null, DianaMacroFeature.INSTANCE.getTEXT_ARRAY(), CollectionsKt.listOf(new IconSource("diana")), ((kotlin.jvm.functions.Function0) DianaPowerOrbManager::shouldPowerOrb), null, 68, null);

    public static boolean active;

    public static Instant lastTriggeredAt = Instant.Companion.getDISTANT_PAST();

    public static final boolean shouldPowerOrb() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean canBlockPos(BlockPos pos, Set set, BlockPos pos2) {
        return WorldUtils.getBlockStateOrCached(pos2).isRedstoneConductor(MinecraftAccessor.getLevel(), pos2) && WorldUtils.getBlockStateOrCached(pos2.above()).getCollisionShape(MinecraftAccessor.getLevel(), pos2.above()).isEmpty() && WorldUtils.getBlockStateOrCached(pos2.above(2)).getCollisionShape(MinecraftAccessor.getLevel(), pos2.above(2)).isEmpty() && !Objects.equals(pos2, pos) && !set.contains(pos2);
    }

    public final void updatePowerOrb() {
        active = false;
    }

    public final void updatePowerOrbNow() {
        if (!RotationController.INSTANCE.isRunning()) {
            String[] strs = new String[] { "Power Orb" };
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
            if (intVal == null) {
                active = false;
                DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.COMBAT);
            } else if (DianaMacroFeature.INSTANCE.shouldDianaMacroNow()) {
                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal, false, null, 6, null);
                Vec3 vec = this.resolvePosition();
                if (vec == null) {
                    lastTriggeredAt = System.INSTANCE.now();
                    active = false;
                    DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.COMBAT);
                } else {
                    BlockPos pos = BlockPos.containing(vec.add(0.0, -0.01, 0.0));
                    RotationController.invokeWithDefaults(RotationController.INSTANCE, new BlockAim(pos, vec), new AimSettings(0.3, false, false, null, null, ((Runnable) DianaPowerOrbManager::updatePowerOrbSafe), 26, null), false, 4, null);
                }
            }
        }
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(DianaPowerOrbManager.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(DianaPowerOrbManager.class, "selectedMobs", "getSelectedMobs()[I", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private int[] getSelectedMobs() {
        return (int[]) selectedMobsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final void setYouDug(String str) {
        if (this.getEnabled() && str.contains("You dug out")) {
            String[] text_array = DianaMacroFeature.INSTANCE.getTEXT_ARRAY();
            int idx = 0;
            int length = text_array.length;
            int index;
            index = -1;
            for (; idx < length; idx++) {
                String text = text_array[idx];
                if (str.contains(text)) {
                    index = idx;
                    break;
                }
                }
            int index2 = index;
            if (index2 != -1 && ArraysKt.contains(this.getSelectedMobs(), index2)) {
                active = true;
                NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), DianaMacroFeature.INSTANCE.getTEXT_ARRAY()[index2] + " spawned, placing Power Orb");
            }
        }
    }

    private Vec3 resolvePosition() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = player;
            BlockPos pos2 = MobHeadTextureUtil.resolveBlockPosForEntity(player2);
            Iterable entries = DianaMacroFeature.INSTANCE.getEntries();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
            for (Object item : entries) {
                LivingEntity livingEntity = (LivingEntity) item;
                list.add(livingEntity.blockPosition());
            }
            Set set = CollectionsKt.toSet((List) list);
            BlockPos pos3 = (BlockPos) CollectionsKt.randomOrNull(SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(BlockQueryUtil.boxPositions(pos2.offset(-2, -1, -2), pos2.offset(2, 1, 2)), ((kotlin.jvm.functions.Function1) pos -> DianaPowerOrbManager.canBlockPos(pos2, set, (BlockPos) pos))), ((kotlin.jvm.functions.Function1) pos -> DianaPowerOrbManager.canLocalPlayer(player2, (BlockPos) pos)))), Random.Default);
            return pos3 != null ? WorldUtils.topCenterOf(pos3) : null;
        }
    }

    public static final void updatePowerOrbSafe() {
        InputController.INSTANCE.rightClick();
        lastTriggeredAt = System.INSTANCE.now();
        active = false;
        DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.COMBAT);
    }

    public final boolean shouldPowerOrbNow() {
        boolean flag = false;
        if (!active) {
            return false;
        } else {
            if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt), DurationKt.toDuration(10, DurationUnit.SECONDS)) > 0) {
                String[] strs = new String[] { "Power Orb" };
                if (SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs) != null) {
                    Vec3 vec = MinecraftAccessor.getPlayer().position();
                    double value = 15.0;
                    AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
                    Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                    Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, DianaPowerOrbManager.ActiveArmorStandFilter.INSTANCE), new DianaPowerOrbManager.ArmorStandFilter(vec, value));
                    Iterator it = sequence2.iterator();
                    flag = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        ArmorStand armorStand = (ArmorStand) obj;
                        if (JumpTrajectorySimulator.INSTANCE.hasArmorStand(armorStand)) {
                            flag = true;
                            break;
                        }
                    }
                    if (!flag) {
                        return true;
                    }
                }
            }
            active = false;
            return false;
        }
    }

    public static final boolean canLocalPlayer(LocalPlayer player, BlockPos pos) {
        Vec3 vec = new Vec3((double) pos.getX() + 0.5, (double) pos.getY() + 1.0, (double) pos.getZ() + 0.5);
        HitResult hitResult = RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, player.getEyePosition(), Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null), 3.5, 0.0, null, false, false, null, 248, null);
        return hitResult.getType() == HitResult.Type.BLOCK && Objects.equals(((BlockHitResult) hitResult).getBlockPos(), pos);
    }

    public static final class ArmorStandFilter implements Function1 {

        public final Vec3 targetPosition;

        public final double threshold;

        public ArmorStandFilter(Vec3 targetPosition2, double threshold2) {
            this.targetPosition = targetPosition2;
            this.threshold = threshold2;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }

    public static final class ActiveArmorStandFilter implements Function1 {

        public static final DianaPowerOrbManager.ActiveArmorStandFilter INSTANCE = new DianaPowerOrbManager.ActiveArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }
}
