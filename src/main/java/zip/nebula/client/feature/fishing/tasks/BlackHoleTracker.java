package zip.nebula.client.feature.fishing.tasks;

import java.util.Iterator;
import java.util.Objects;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.CombatWeaponHelper;
import zip.nebula.client.feature.hunting.HuntingShardCatalog;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
public final class BlackHoleTracker {

    public static final BlackHoleTracker INSTANCE = new BlackHoleTracker();



    public final boolean isReadyToCaptureInActiveBlackHole(LivingEntity livingEntity, String str) {
        return this.isMobBelowCaptureThreshold(livingEntity, str) && this.hasActiveBlackHoleNear(livingEntity.position(), 5.0);
    }

    public final boolean isMobBelowCaptureThreshold(LivingEntity livingEntity, String str) {
        return this.isBlackHoleFishingAllowed() && this.isEligibleSeaCreature(livingEntity, str) && (double) this.resolveEffectiveHealth(livingEntity) <= MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) * 0.05;
    }

    public final boolean hasActiveBlackHoleNear(Vec3 vec, double doubleVal) {
        AABB bounds = new AABB(vec.x - doubleVal - (double) 1, vec.y - doubleVal - (double) 1, vec.z - doubleVal - (double) 1, vec.x + doubleVal + (double) 1, vec.y + doubleVal + (double) 1, vec.z + doubleVal + (double) 1);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, BlackHoleTracker.ActiveBlackHoleTypeFilter.INSTANCE), new BlackHoleTracker.ActiveBlackHoleRangeFilter(vec, doubleVal));
        Iterator it = sequence2.iterator();
        boolean matched;
        matched = false;
        while (it.hasNext()) {
                Object obj = it.next();
                ArmorStand armorStand = (ArmorStand) obj;
                if (!NebulaRuntime.parseTextSecondary(armorStand.getName().getString()).startsWith("Black Hole")) {
                    continue;
                }
                matched = true;
                break;
            }
        return matched;
    }

    private boolean isBlackHoleFishingAllowed() {
        return FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.NORMAL) && FishingMacroFeature.INSTANCE.getUseBlackHole() && (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE);
    }

    private boolean hasLootableClickStandNearby() {
        boolean flag = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            Vec3 vec = player.position();
            if (vec != null) {
                Vec3 vec2 = vec;
                double value = 8.0;
                AABB bounds = new AABB(vec2.x - value - (double) 1, vec2.y - value - (double) 1, vec2.z - value - (double) 1, vec2.x + value + (double) 1, vec2.y + value + (double) 1, vec2.z + value + (double) 1);
                Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, BlackHoleTracker.ClickStandTypeFilter.INSTANCE), new BlackHoleTracker.ClickStandRangeFilter(vec2, value));
                Iterator it = sequence2.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    ArmorStand armorStand = (ArmorStand) obj;
                    if (Objects.equals(NebulaRuntime.parseTextSecondary(armorStand.getName().getString()), "CLICK")) {
                        flag = true;
                        break;
                    }
                }
                return flag;
            }
        }
        return false;
    }

    private float resolveEffectiveHealth(LivingEntity livingEntity) {
        return livingEntity.getHealth() == 1024.0F ? (float) MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) : livingEntity.getHealth();
    }

    static {
    }


    public final boolean shouldWeakenForBlackHole(LivingEntity livingEntity, String str) {
        if (this.isBlackHoleFishingAllowed() && this.isEligibleSeaCreature(livingEntity, str)) {
            float amount = this.resolveEffectiveHealth(livingEntity);
            if (amount <= FishingMacroFeature.INSTANCE.getUseAxeOnMobsBelowHp().floatValue() && (double) amount > MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) * 0.05 && MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) > 20.0) {
                return true;
            }
        }
        return false;
    }


    public final boolean shouldRecastBlackHole(Instant instant) {
        return this.isBlackHoleFishingAllowed() && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), instant), DurationKt.toDuration(180, DurationUnit.SECONDS)) > 0 && CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.BLACK_HOLE, false) && !this.hasLootableClickStandNearby() && !hasActiveBlackHoleNearDefault(this, MinecraftAccessor.getPlayer().position(), 0.0, 2, null);
    }

    private boolean isEligibleSeaCreature(LivingEntity livingEntity, String str) {
        String text = str;
        if (str == null) {
            text = StringsKt.trim(NebulaRuntime.parseTextSecondary(livingEntity.getName().getString())).toString();
        }
        String text2 = text;
        return HuntingShardCatalog.INSTANCE.getSHARD_NAMES().contains(text2) && !FishingMacroFeature.INSTANCE.getExcludedBlackHoleMobs().contains(text2);
    }

    public final boolean shouldDeployBlackHoleForMob(LivingEntity livingEntity, String str) {
        return this.isMobBelowCaptureThreshold(livingEntity, str) && CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.BLACK_HOLE, false) && !this.hasLootableClickStandNearby() && !hasActiveBlackHoleNearDefault(this, livingEntity.position(), 0.0, 2, null);
    }

    public static boolean hasActiveBlackHoleNearDefault(BlackHoleTracker blackHoleTracker, Vec3 vec, double doubleVal, int idx, Object obj) {
        if ((idx & 2) != 0) {
            doubleVal = 8.0;
        }
        return blackHoleTracker.hasActiveBlackHoleNear(vec, doubleVal);
    }

    public final boolean isBlackHoleOrLinkedStand(ArmorStand armorStand) {
        if (!NebulaRuntime.parseTextSecondary(armorStand.getName().getString()).startsWith("Black Hole")) {
            Vec3 vec = armorStand.position();
            double value = 3.0;
            AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, BlackHoleTracker.LinkedStandTypeFilter.INSTANCE), new BlackHoleTracker.LinkedStandRangeFilter(vec, value));
            Iterator it = sequence2.iterator();
            boolean matched;
            matched = false;
            while (it.hasNext()) {
                Object obj = it.next();
                ArmorStand armorStand2 = (ArmorStand) obj;
                if (WorldUtils.horizontalDistance(armorStand2.position(), armorStand.position()) < 0.25 && NebulaRuntime.parseTextSecondary(armorStand2.getName().getString()).startsWith("Black Hole")) {
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                return false;
            }
        }
        return true;
    }

    public static final class ClickStandRangeFilter implements Function1 {

        public final Vec3 origin;

        public final double maxDistance;

        public ClickStandRangeFilter(Vec3 origin2, double maxDistance2) {
            this.origin = origin2;
            this.maxDistance = maxDistance2;
        }

        public final Boolean testDistance(Entity entity) {
            return entity.position().distanceTo(this.origin) < this.maxDistance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.testDistance((Entity) obj);
        }
    }

    public static final class LinkedStandTypeFilter implements Function1 {

        public static final BlackHoleTracker.LinkedStandTypeFilter INSTANCE = new BlackHoleTracker.LinkedStandTypeFilter();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }

    public static final class ActiveBlackHoleRangeFilter implements Function1 {

        public final Vec3 origin;

        public final double maxDistance;

        public ActiveBlackHoleRangeFilter(Vec3 origin2, double maxDistance2) {
            this.origin = origin2;
            this.maxDistance = maxDistance2;
        }

        public final Boolean testDistance(Entity entity) {
            return entity.position().distanceTo(this.origin) < this.maxDistance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.testDistance((Entity) obj);
        }
    }

    public static final class ActiveBlackHoleTypeFilter implements Function1 {

        public static final BlackHoleTracker.ActiveBlackHoleTypeFilter INSTANCE = new BlackHoleTracker.ActiveBlackHoleTypeFilter();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }

    public static final class ClickStandTypeFilter implements Function1 {

        public static final BlackHoleTracker.ClickStandTypeFilter INSTANCE = new BlackHoleTracker.ClickStandTypeFilter();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }

    public static final class LinkedStandRangeFilter implements Function1 {

        public final Vec3 origin;

        public final double maxDistance;

        public final Boolean testDistance(Entity entity) {
            return entity.position().distanceTo(this.origin) < this.maxDistance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.testDistance((Entity) obj);
        }

        public LinkedStandRangeFilter(Vec3 origin2, double maxDistance2) {
            this.origin = origin2;
            this.maxDistance = maxDistance2;
        }
    }
}
