package zip.nebula.client.feature.combat.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.IntRange;
import kotlin.sequences.SequencesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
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
public final class MinosHunterCaptureHandler {

    public static final MinosHunterCaptureHandler INSTANCE = new MinosHunterCaptureHandler();

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);

    public static Integer count;

    public static boolean active;

    public static boolean currentActive;

    public static final LinkedHashSet orderedSet = new LinkedHashSet();

    public static Instant lastTriggeredAt = Instant.Companion.getDISTANT_PAST();

    public final void setLivingEntity(LivingEntity livingEntity) {
        if (this.isHunterCapture()) {
            count = livingEntity.getId();
            active = false;
            currentActive = false;
            NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "Minos Hunter spawned, waiting for 5% HP");
        }
    }

    public final boolean isHunterCapture() {
        if (this.resolveHunterCapture() == null) {
            NebulaChatLogger.processTextSecondary(DianaMacroFeature.INSTANCE.getMacroName(), "You don't have a Pocket Black Hole in the hotbar!");
            return false;
        } else if (this.resolveHuntaxe() == null) {
            NebulaChatLogger.processTextSecondary(DianaMacroFeature.INSTANCE.getMacroName(), "You don't have a Huntaxe in the hotbar!");
            return false;
        } else {
            return true;
        }
    }

    public final void updateHunterCapture() {
        Iterable entries = DianaMacroFeature.INSTANCE.getEntries();
        Iterator it = entries.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
            Object item = it.next();
            LivingEntity livingEntity = (LivingEntity) item;
            if (count != null && livingEntity.getId() == count) {
                obj = item;
                break;
            }
        }
        LivingEntity livingEntity2 = (LivingEntity) obj;
        if (livingEntity2 != null && !livingEntity2.isDeadOrDying()) {
            Integer intVal = this.resolveHunterCapture();
            if (intVal == null) {
                NebulaChatLogger.processTextSecondary(DianaMacroFeature.INSTANCE.getMacroName(), "Unable to find a Pocket Black Hole in the hotbar!");
                count = null;
                DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.COMBAT);
            } else if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == intVal) {
                if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt), TIMEOUT_DURATION) >= 0 && !RotationController.INSTANCE.isRunning()) {
                    Vec3 vec = this.resolvePosition(livingEntity2);
                    if (vec == null) {
                        NebulaChatLogger.processTextPrimary(DianaMacroFeature.INSTANCE.getMacroName(), "Unable to find space to place a Black Hole; using normal combat.");
                        count = null;
                        DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.COMBAT);
                    } else {
                        BlockPos pos = BlockPos.containing(vec.add(0.0, -0.01, 0.0));
                        RotationController.invokeWithDefaults(RotationController.INSTANCE, new BlockAim(pos, vec), new AimSettings(0.3, false, false, null, null, ((Runnable) MinosHunterCaptureHandler::updateHunterCaptureSafe), 26, null), false, 4, null);
                    }
                }
            } else if (DianaMacroFeature.INSTANCE.shouldDianaMacroNow()) {
                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal, false, null, 6, null);
            }
        } else {
            count = null;
            DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.COMBAT);
        }
    }

    public final Integer resolveLivingEntity(LivingEntity livingEntity) {
        if (count != null && livingEntity.getId() == count) {
            Integer intVal = this.resolveHuntaxe();
            if (intVal == null) {
                NebulaChatLogger.processTextSecondary(DianaMacroFeature.INSTANCE.getMacroName(), "Unable to find a Huntaxe in the hotbar; using normal combat.");
                count = null;
                intVal = null;
            }
            return intVal;
        } else {
            return null;
        }
    }

    public final boolean isLivingEntity(LivingEntity livingEntity) {
        if (count == null || livingEntity.getId() != count || livingEntity.getHealth() == 20.0F || active) {
            return false;
        } else if ((double) livingEntity.getHealth() > MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) * 0.05) {
            currentActive = true;
            return false;
        } else {
            return currentActive;
        }
    }

    public final boolean hasLivingEntity(LivingEntity livingEntity) {
        if (count != null && livingEntity.getId() == count && currentActive && livingEntity.getHealth() != 20.0F && !((double) livingEntity.getHealth() > MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) * 0.05) && active) {
            orderedSet.add(Integer.valueOf(livingEntity.getId()));
            count = null;
            active = false;
            NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "Minos Hunter reached 5% HP, continuing to the next burrow");
            return true;
        } else {
            return false;
        }
    }

    public final boolean matchesLivingEntity(LivingEntity livingEntity) {
        return orderedSet.contains(Integer.valueOf(livingEntity.getId()));
    }

    public final boolean shouldHunterCapture() {
        boolean flag = false;
        Iterable iterable = orderedSet;
        Iterator it = iterable.iterator();
        Object level;
        while (true) {
            if (!it.hasNext()) {
                level = null;
                break;
            }
            Object obj;
            label36: {
                obj = it.next();
                int idx = ((Number) obj).intValue();
                level = MinecraftAccessor.getLevel();
                if (level != null) {
                    Entity entity = ((ClientLevel) level).getEntity(idx);
                    if (entity != null) {
                        flag = entity.isAlive();
                        break label36;
                    }
                }
                flag = false;
            }
            if (!flag) {
                level = obj;
                break;
            }
        }
        Object intVal = (level);
        if ((java.lang.Integer)(level) != null) {
            int index = ((Integer) intVal);
            orderedSet.remove(Integer.valueOf(index));
            return true;
        } else {
            return false;
        }
    }

    public final void updateHunterCaptureNow() {
        count = null;
        active = false;
        currentActive = false;
    }

    public final void resetHunterCapture() {
        this.updateHunterCaptureNow();
        orderedSet.clear();
    }

    private Integer resolveHunterCapture() {
        Iterable intRange = new IntRange(0, 8);
        Iterator it = intRange.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                int idx = ((Number) item).intValue();
                if (!SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx)).endsWith("_BLACK_HOLE")) {
                    continue;
                }
                obj = item;
                break;
            }
        return (Integer) obj;
    }

    private Integer resolveHuntaxe() {
        String[] strs = new String[] { "Huntaxe" };
        return SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
    }

    private Vec3 resolvePosition(LivingEntity livingEntity) {
        Object player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            BlockPos pos2 = MobHeadTextureUtil.resolveBlockPosForEntity(player2);
            Iterable entries = DianaMacroFeature.INSTANCE.getEntries();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
            for (Object item : entries) {
                LivingEntity livingEntity2 = (LivingEntity) item;
                list.add(livingEntity2.blockPosition());
            }
            Set set = CollectionsKt.toSet((List) list);
            entries = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(SequencesKt.map(SequencesKt.filter(BlockQueryUtil.boxPositions(pos2.offset(-2, -1, -2), pos2.offset(2, 1, 2)), ((kotlin.jvm.functions.Function1) pos -> MinosHunterCaptureHandler.canBlockPos(pos2, set, (BlockPos) pos))), ((kotlin.jvm.functions.Function1) pos -> MinosHunterCaptureHandler.resolvePositionAlt((BlockPos) pos))), ((kotlin.jvm.functions.Function1) vec -> MinosHunterCaptureHandler.computeLivingEntity(livingEntity, (Vec3) vec))), ((kotlin.jvm.functions.Function1) vec -> MinosHunterCaptureHandler.canLocalPlayer(player2, (Vec3) vec))));
            Iterator it = entries.iterator();
            if (!it.hasNext()) {
                player = null;
            } else {
                Object obj = it.next();
                if (!it.hasNext()) {
                    player = obj;
                } else {
                    Vec3 vec2 = (Vec3) obj;
                    double distance = livingEntity.position().distanceTo(vec2);
                    do {
                        Object item2 = it.next();
                        Vec3 vec3 = (Vec3) item2;
                        double distance2 = livingEntity.position().distanceTo(vec3);
                        if (Double.compare(distance, distance2) > 0) {
                            obj = item2;
                            distance = distance2;
                        }
                    } while (it.hasNext());
                    player = obj;
                }
            }
            return (Vec3)(player);
        }
    }

    public static final void updateHunterCaptureSafe() {
        InputController.INSTANCE.rightClick();
        active = true;
        lastTriggeredAt = System.INSTANCE.now();
        DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.COMBAT);
        DianaMacroFeature.INSTANCE.getCooldownTimer().rewindByDuration(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
    }

    public static final boolean canBlockPos(BlockPos pos, Set set, BlockPos pos2) {
        return WorldUtils.getBlockStateOrCached(pos2).isRedstoneConductor(MinecraftAccessor.getLevel(), pos2) && WorldUtils.getBlockStateOrCached(pos2.above()).getCollisionShape(MinecraftAccessor.getLevel(), pos2.above()).isEmpty() && WorldUtils.getBlockStateOrCached(pos2.above(2)).getCollisionShape(MinecraftAccessor.getLevel(), pos2.above(2)).isEmpty() && !Objects.equals(pos2, pos) && !set.contains(pos2);
    }

    public static final Vec3 resolvePositionAlt(BlockPos pos) {
        return WorldUtils.topCenterOf(pos);
    }

    public static final boolean computeLivingEntity(LivingEntity livingEntity, Vec3 vec) {
        return livingEntity.position().distanceTo(vec) <= 8.0;
    }

    public static final boolean canLocalPlayer(LocalPlayer player, Vec3 vec) {
        HitResult hitResult = RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, player.getEyePosition(), Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null), 3.5, 0.0, null, false, false, null, 248, null);
        return hitResult.getType() == HitResult.Type.BLOCK && Objects.equals(((BlockHitResult) hitResult).getBlockPos(), BlockPos.containing(vec.add(0.0, -0.01, 0.0)));
    }
}
