package zip.nebula.client.feature.fishing;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Regex;
import kotlin.time.Clock.System;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.fishing.tasks.FishingEntityHelper;
public final class FishingTargetScanner {

    public static final FishingTargetScanner INSTANCE = new FishingTargetScanner();

    public static final Regex MATCH_PATTERN = new Regex("^[0-9]\\.[0-9]$");

    public static final Set itemSet;

    public static Boolean active;

    public static int count;

    public final void setActive(Boolean boolVal) {
        active = boolVal;
    }

    public final boolean isState() {
        Sequence sequence = MobHeadTextureUtil.getSequence();
        sequence = SequencesKt.filter(SequencesKt.filter(sequence, FishingTargetScanner.InternalHolder.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> FishingTargetScanner.isArmorStand((ArmorStand) armorStand)));
        Iterator it = sequence.iterator();
        boolean matched;
        while (true) {
            if (it.hasNext()) {
                Object obj = it.next();
                ArmorStand armorStand2 = (ArmorStand) obj;
                String str = MobHeadTextureUtil.resolveLabelForEntity(armorStand2, null, 1, null);
                if (str == null) {
                    matched = false;
                } else {
                    String text = str;
                    matched = itemSet.contains(text);
                }
                if (!matched) {
                    continue;
                }
                matched = true;
                break;
            }
            matched = false;
            break;
        }
        return matched;
    }

    public final Vec3 computeFishingCastPoint(BlockPos pos, BlockPos pos2, boolean flag) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        }
        BlockPos playerPos = MobHeadTextureUtil.resolveBlockPosForEntity(player);
        int pondSelection = FishingMacroFeature.INSTANCE.getPondSelection();
        Vec3 refVec;
        if (pondSelection == 2) {
            refVec = FishingMacroFeature.INSTANCE.getTargetPosition();
        } else if (pondSelection == 0 && pos2 != null && !Objects.equals(pos2, playerPos)) {
            refVec = WorldUtils.centerOf(pos2);
        } else {
            refVec = null;
        }
        int pondSelectionYaw = FishingMacroFeature.INSTANCE.getPondSelection();
        float baseYaw;
        if (pondSelectionYaw == 2) {
            baseYaw = refVec != null ? Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, refVec, null, 2, null).getYaw() : player.getYRot();
        } else if (pondSelectionYaw == 1) {
            Rotation rot = FishingMacroFeature.INSTANCE.getRotation();
            baseYaw = rot != null ? rot.getYaw() : player.getYRot();
        } else if (pondSelectionYaw == 0 && refVec != null) {
            baseYaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, refVec, null, 2, null).getYaw();
        } else {
            baseYaw = player.getYRot();
        }
        List candidates = new ArrayList();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    candidates.add(playerPos.offset(dx, dy, dz));
                }
            }
        }
        List walkable = new ArrayList();
        for (Object item : candidates) {
            BlockPos bp = (BlockPos) item;
            BlockState below = WorldUtils.getBlockStateOrCached(bp);
            BlockPos above1Pos = bp.above();
            BlockPos above2Pos = bp.above(2);
            BlockState above1 = WorldUtils.getBlockStateOrCached(above1Pos);
            BlockState above2 = WorldUtils.getBlockStateOrCached(above2Pos);
            if (!below.isRedstoneConductor(MinecraftAccessor.getLevel(), bp)
                || above1.isRedstoneConductor(MinecraftAccessor.getLevel(), above1Pos)
                || above2.isRedstoneConductor(MinecraftAccessor.getLevel(), above2Pos)) {
                continue;
            }
            if (Objects.equals(bp, pos) || Objects.equals(bp, playerPos)) {
                continue;
            }
            if (!flag && (!above1.getFluidState().isEmpty() || !above2.getFluidState().isEmpty())) {
                continue;
            }
            if (refVec != null && pos != null && INSTANCE.isBlockPos(bp, pos, refVec)) {
                continue;
            }
            Vec3 center = WorldUtils.centerOf(bp);
            double r = 5.0;
            AABB playerBounds = new AABB(center.x - r - 1.0, center.y - r - 1.0, center.z - r - 1.0, center.x + r + 1.0, center.y + r + 1.0, center.z + r + 1.0);
            Sequence nearbySeq = SequencesKt.filter(
                SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(playerBounds), FishingTargetScanner.DirectHolder.INSTANCE),
                new FishingTargetScanner.AlternatePositionEntry(center, r)
            );
            boolean hasNearbyRealPlayer = false;
            Iterator nearbyIt = nearbySeq.iterator();
            while (nearbyIt.hasNext()) {
                RemotePlayer rp = (RemotePlayer) nearbyIt.next();
                if (MobHeadTextureUtil.matchesPlayerPrimary(rp) && !HypixelMobTracker.isTrackableMobDefault(HypixelMobTracker.INSTANCE, rp, null, 1, null)) {
                    hasNearbyRealPlayer = true;
                    break;
                }
            }
            if (!hasNearbyRealPlayer) {
                walkable.add(bp);
            }
        }
        List visible = new ArrayList();
        for (Object item : walkable) {
            BlockPos bp = (BlockPos) item;
            Vec3 target = new Vec3((double) bp.getX() + 0.5, (double) bp.getY() + 1.0, (double) bp.getZ() + 0.5);
            Rotation rot = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, target, null, 2, null);
            HitResult hit = RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, player.getEyePosition(), rot, 3.5, 0.0, null, false, false, null, 248, null);
            if (hit.getType() != HitResult.Type.BLOCK) {
                visible.add(bp);
            }
        }
        List yawFiltered = new ArrayList();
        for (Object item : visible) {
            BlockPos bp = (BlockPos) item;
            float rotYaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.topCenterOf(bp), null, 2, null).getYaw();
            float yawDiff = Math.abs(Rotation.COMPANION.resolveFactorAlt(rotYaw - baseYaw));
            if (45.0F <= yawDiff && yawDiff <= 135.0F) {
                yawFiltered.add(bp);
            }
        }
        Iterator bestIt = yawFiltered.iterator();
        if (!bestIt.hasNext()) {
            return null;
        }
        BlockPos bestBp = (BlockPos) bestIt.next();
        if (bestIt.hasNext()) {
            float bestYaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.topCenterOf(bestBp), null, 2, null).getYaw();
            float bestScore = (90.0F - Math.abs(Math.abs(Rotation.COMPANION.resolveFactorAlt(bestYaw - baseYaw)) - 90.0F))
                + (refVec != null ? (float) WorldUtils.horizontalDistance(WorldUtils.centerOf(bestBp), refVec) : 0.0F);
            do {
                BlockPos nextBp = (BlockPos) bestIt.next();
                float nextYaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.topCenterOf(nextBp), null, 2, null).getYaw();
                float nextScore = (90.0F - Math.abs(Math.abs(Rotation.COMPANION.resolveFactorAlt(nextYaw - baseYaw)) - 90.0F))
                    + (refVec != null ? (float) WorldUtils.horizontalDistance(WorldUtils.centerOf(nextBp), refVec) : 0.0F);
                if (Float.compare(bestScore, nextScore) < 0) {
                    bestBp = nextBp;
                    bestScore = nextScore;
                }
            } while (bestIt.hasNext());
        }
        return WorldUtils.topCenterOf(bestBp);
    }

    private boolean isBlockPos(BlockPos pos, BlockPos pos2, Vec3 vec) {
        double value = vec.x - (double) pos2.getX() - 0.5;
        double value2 = vec.z - (double) pos2.getZ() - 0.5;
        double value3 = value * value + value2 * value2;
        if (value3 == 0.0) {
            return false;
        } else {
            double value4 = ((double) (pos.getX() - pos2.getX()) * value + (double) (pos.getZ() - pos2.getZ()) * value2) / value3;
            double value5 = RangesKt.coerceIn(value4, 0.0, 1.0);
            double value6 = (double) pos2.getX() + 0.5 + value5 * value;
            double value7 = (double) pos2.getZ() + 0.5 + value5 * value2;
            double value8 = Math.sqrt(Math.pow((double) pos.getX() + 0.5 - value6, 2.0) + Math.pow((double) pos.getZ() + 0.5 - value7, 2.0));
            return value8 < 1.5;
        }
    }

    public static void setCount(int idx) {
        count = idx;
    }

    public final boolean isStatePrimary() {
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        double value = 25.0;
        AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, FishingTargetScanner.SecondaryHolder.INSTANCE), new FishingTargetScanner.SecondaryPositionEntry(vec, value));
        Iterator it = sequence2.iterator();
        boolean matched;
        matched = false;
        while (it.hasNext()) {
                Object obj = it.next();
                ArmorStand armorStand = (ArmorStand) obj;
                String str = FishingTargetScanner.FishingTargetMatcher.resolveText(armorStand, "head");
                if (!(str != null) || (!str.endsWith("UMBERELLA"))) {
                    continue;
                }
                matched = true;
                break;
            }
        return matched;
    }

    public final boolean isStateSecondary() {
        boolean flag = false;
        Object obj = null;
        boolean matched = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean matched2;
        if (player != null && player.fishing != null) {
            FishingHook fishing = player.fishing;
            AABB bounds = fishing.getBoundingBox().inflate(4.0, 0.5, 4.0);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(sequence, FishingTargetScanner.ExtendedHolder.INSTANCE);
            Iterator it = sequence2.iterator();
            flag = false;
            while (it.hasNext()) {
                label60: {
                    label77: {
                        Object item = it.next();
                        ArmorStand armorStand = (ArmorStand) item;
                        if (armorStand.hasCustomName()) {
                            Component customName = armorStand.getCustomName();
                            if (Objects.equals(customName != null ? customName.getString() : null, "?")) {
                                break label77;
                            }
                            String str;
                            label56: {
                                obj = MATCH_PATTERN;
                                Component customName2 = armorStand.getCustomName();
                                if (customName2 != null) {
                                    str = customName2.getString();
                                    if (str != null) {
                                        break label56;
                                    }
                                }
                                str = "";
                            }
                            if (((Regex) obj).matches(str)) {
                                break label77;
                            }
                        }
                        matched = false;
                        break label60;
                    }
                    matched = true;
                }
                if (matched) {
                    flag = true;
                    break;
                }
            }
            matched2 = flag;
        } else {
            matched2 = false;
        }
        return matched2;
    }

    public static final boolean isArmorStand(ArmorStand armorStand) {
        return WorldUtils.horizontalDistance(armorStand.position(), MinecraftAccessor.getPlayer().position()) < 40.0;
    }

    public final boolean isStateAlternate() {
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        double value = 15.0;
        AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, FishingTargetScanner.AlternateHolder.INSTANCE), new FishingTargetScanner.PositionEntry(vec, value));
        Iterator it = sequence2.iterator();
        boolean matched;
        matched = false;
        while (it.hasNext()) {
                Object obj = it.next();
                ArmorStand armorStand = (ArmorStand) obj;
                if (!armorStand.getName().getString().contains("Totem of Corruption")) {
                    continue;
                }
                matched = true;
                break;
            }
        return matched;
    }

    public final boolean isStateFallback() {
        boolean flag = false;
        boolean matched = false;
        boolean matched2 = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            if (player2.fishing == null) {
                return false;
            } else {
                FishingHook fishing = player2.fishing;
                if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.TROPHY) && KotlinStdlib.durationInWholeSeconds(KotlinStdlib.instantMinus(System.INSTANCE.now(), FishingMacroFeature.INSTANCE.getActiveLastTriggeredAt())) < FishingMacroFeature.INSTANCE.getTrophyMinimumWaitTime().longValue()) {
                    return false;
                } else {
                    AABB boundingBox = fishing.getBoundingBox();
                    if (!this.isStateInternal()) {
                        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(boundingBox);
                        Sequence sequence2 = SequencesKt.filter(sequence, FishingTargetScanner.FallbackHolder.INSTANCE);
                        Iterator it = sequence2.iterator();
                        flag = false;
                        while (it.hasNext()) {
                            Object obj = it.next();
                            LivingEntity livingEntity = (LivingEntity) obj;
                            if (!(livingEntity instanceof Strider) && (SeaCreatureCombatManager.canSeaCreatureCombatManager(SeaCreatureCombatManager.INSTANCE, livingEntity, null, false, 6, null) || livingEntity instanceof Squid)) {
                                flag = true;
                                break;
                            }
                        }
                        if (flag) {
                            FishingMacroFeature.INSTANCE.setText("Found valid target hooked");
                            return true;
                        }
                    }
                    AABB bounds = boundingBox.inflate(1.2, 1.0, 1.2);
                    Sequence sequence3 = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                    Sequence sequence4 = SequencesKt.filter(sequence3, FishingTargetScanner.PrimaryHolder.INSTANCE);
                    Iterator it2 = sequence4.iterator();
                    matched = false;
                    while (it2.hasNext()) {
                        label63: {
                            Object item = it2.next();
                            ArmorStand armorStand = (ArmorStand) item;
                            if (armorStand.hasCustomName()) {
                                Component customName = armorStand.getCustomName();
                                if (Objects.equals(customName != null ? customName.getString() : null, "!!!")) {
                                    matched2 = true;
                                    break label63;
                                }
                            }
                            matched2 = false;
                        }
                        if (matched2) {
                            matched = true;
                            break;
                        }
                    }
                    return matched;
                }
            }
        }
    }


    static {
        setCount(49);
        String[] strs = new String[] { "ewogICJ0aW1lc3RhbXAiIDogMTY2MjY4Mjg0NTU4NiwKICAicHJvZmlsZUlkIiA6ICIwODFiZTAxZmZlMmU0ODMyODI3MDIwMjBlNmI1M2ExNyIsCiAgInByb2ZpbGVOYW1lIiA6ICJMeXJpY1BsYXRlMjUyNDIiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjJlMmJmNmMxZWMzMzAyNDc5MjdiYTYzNDc5ZTU4NzJhYzY2YjA2OTAzYzg2YzgyYjUyZGFjOWYxYzk3MTQ1OCIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9", "ewogICJ0aW1lc3RhbXAiIDogMTcxOTg1MDQzMTY4MywKICAicHJvZmlsZUlkIiA6ICJmODg2ZDI3YjhjNzU0NjAyODYyYTM1M2NlYmYwZTgwZiIsCiAgInByb2ZpbGVOYW1lIiA6ICJOb2JpbkdaIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzlkMmJmOTg2NDcyMGQ4N2ZkMDZiODRlZmE4MGI3OTVjNDhlZDUzOWIxNjUyM2MzYjFmMTk5MGI0MGMwMDNmNmIiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==", "ewogICJ0aW1lc3RhbXAiIDogMTY2MjY4Mjc3NjUxNiwKICAicHJvZmlsZUlkIiA6ICI4YjgyM2E1YmU0Njk0YjhiOTE0NmE5MWRhMjk4ZTViNSIsCiAgInByb2ZpbGVOYW1lIiA6ICJTZXBoaXRpcyIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9jMDA2MmNjOThlYmRhNzJhNmE0Yjg5NzgzYWRjZWYyODE1YjQ4M2EwMWQ3M2VhODdiM2RmNzYwNzJhODlkMTNiIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=" };
        itemSet = SetsKt.setOf(strs);
    }

public final void processTarget() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (player2.onGround()) {
                BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntity(player2);
                FishingMacroFeature.INSTANCE.setFallDownPosX((double) pos.getX() + 0.5);
                FishingMacroFeature.INSTANCE.setFallDownPosY((double) pos.getY());
                FishingMacroFeature.INSTANCE.setFallDownPosZ((double) pos.getZ() + 0.5);
                NebulaChatLogger.processText(FishingMacroFeature.INSTANCE.getMacroName(), "Fall down position set to &e" + pos);
            } else {
                NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "You must be on the ground to set the fall down position!");
            }
        }
    }

    public final boolean isStateExtended() {
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        double value = 15.0;
        AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, FishingTargetScanner.Holder.INSTANCE), new FishingTargetScanner.PrimaryPositionEntry(vec, value));
        Iterator it = sequence2.iterator();
        boolean matched;
        matched = false;
        while (it.hasNext()) {
                Object obj = it.next();
                ArmorStand armorStand = (ArmorStand) obj;
                String str = FishingTargetScanner.FishingTargetMatcher.resolveText(armorStand, "head");
                if (!(str != null) || (!str.endsWith("_POWER_ORB"))) {
                    continue;
                }
                matched = true;
                break;
            }
        return matched;
    }

    public final boolean hasState() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null && player.fishing != null) {
            FishingHook fishing = player.fishing;
            long val = FishingMacroFeature.INSTANCE.getAntiStuckDelay().longValue() * 1000L + (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.TROPHY) ? FishingMacroFeature.INSTANCE.getTrophyMinimumWaitTime().longValue() * 1000L : 0L);
            long val2 = KotlinStdlib.durationInWholeMillis(KotlinStdlib.instantMinus(System.INSTANCE.now(), FishingMacroFeature.INSTANCE.getActiveLastTriggeredAt()));
            return (val2 > val && !FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.TROPHY)) || (!fishing.isInLiquid() && fishing.onGround() && !FishingEntityHelper.INSTANCE.isMovingFasterThan(fishing, 0.05));
        } else {
            return false;
        }
    }


    public final boolean isStateInternal() {
        boolean flag = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            boolean matched;
            if (active != null) {
                matched = active;
            } else {
                EquipmentSlot[] equipmentSlots = new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
                EquipmentSlot[] equipmentSlots2 = equipmentSlots;
                int idx = 0;
                int length = equipmentSlots.length;
                flag = true;
                for (; idx < length; idx++) {
                    EquipmentSlot equipmentSlot = equipmentSlots2[idx];
                    Iterable iterable = SkyBlockItemUtils.resolveItems(player2.getItemBySlot(equipmentSlot));
                    boolean matched2;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        matched2 = false;
                    } else {
                        Iterator it = iterable.iterator();
                        matched2 = false;
                        while (it.hasNext()) {
                            Object obj = it.next();
                            String str = (String) obj;
                            if (NebulaRuntime.parseTextSecondary(str).contains("immune to you and")) {
                                matched2 = true;
                                break;
                            }
                        }
                    }
                    if (!matched2) {
                        flag = false;
                        break;
                    }
                    }
                boolean matched3 = flag;
                active = matched3;
                matched = matched3;
            }
            return matched;
        }
    }

    public static final class Holder implements Function1 {

        public static final FishingTargetScanner.Holder INSTANCE = new FishingTargetScanner.Holder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class PositionEntry implements Function1 {

        public final Vec3 position;

        public final double distance;

        public PositionEntry(Vec3 position2, double distance2) {
            this.position = position2;
            this.distance = distance2;
        }

        public final Boolean resolveActive(Entity entity) {
            return entity.position().distanceTo(this.position) < this.distance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive((Entity) obj);
        }
    }

    public static final class PrimaryPositionEntry implements Function1 {

        public final Vec3 position;

        public final double distance;

        public PrimaryPositionEntry(Vec3 position2, double distance2) {
            this.position = position2;
            this.distance = distance2;
        }

        public final Boolean resolveActive(Entity entity) {
            return entity.position().distanceTo(this.position) < this.distance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive((Entity) obj);
        }
    }

    public static final class SecondaryPositionEntry implements Function1 {

        public final Vec3 position;

        public final double distance;

        public SecondaryPositionEntry(Vec3 position2, double distance2) {
            this.position = position2;
            this.distance = distance2;
        }

        public final Boolean resolveActive(Entity entity) {
            return entity.position().distanceTo(this.position) < this.distance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive((Entity) obj);
        }
    }

    public static final class PrimaryHolder implements Function1 {

        public static final FishingTargetScanner.PrimaryHolder INSTANCE = new FishingTargetScanner.PrimaryHolder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class SecondaryHolder implements Function1 {

        public static final FishingTargetScanner.SecondaryHolder INSTANCE = new FishingTargetScanner.SecondaryHolder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class AlternateHolder implements Function1 {

        public static final FishingTargetScanner.AlternateHolder INSTANCE = new FishingTargetScanner.AlternateHolder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class AlternatePositionEntry implements Function1 {

        public final Vec3 position;

        public final double distance;

        public AlternatePositionEntry(Vec3 position2, double distance2) {
            this.position = position2;
            this.distance = distance2;
        }

        public final Boolean resolveActive(Entity entity) {
            return entity.position().distanceTo(this.position) < this.distance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive((Entity) obj);
        }
    }

    public static final class FallbackHolder implements Function1 {

        public static final FishingTargetScanner.FallbackHolder INSTANCE = new FishingTargetScanner.FallbackHolder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class ExtendedHolder implements Function1 {

        public static final FishingTargetScanner.ExtendedHolder INSTANCE = new FishingTargetScanner.ExtendedHolder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class InternalHolder implements Function1 {

        public static final FishingTargetScanner.InternalHolder INSTANCE = new FishingTargetScanner.InternalHolder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class DirectHolder implements Function1 {

        public static final FishingTargetScanner.DirectHolder INSTANCE = new FishingTargetScanner.DirectHolder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof RemotePlayer;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

   public final static class FishingTargetMatcher {
      private static final String resolveHead(ArmorStand armorStand, String str) {
         ItemStack stack = Objects.equals(str, "head") ? armorStand.getItemBySlot(EquipmentSlot.HEAD) : null;
         if (stack == null) {
            return null;
         } else {
            ItemStack stack2 = stack;
            return stack2.isEmpty() ? null : SkyBlockItemUtils.resolveText(stack2);
         }
      }

      public static final String resolveText(ArmorStand armorStand, String str) {
         return resolveHead(armorStand, str);
      }
   }
}
