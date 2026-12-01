package zip.nebula.client.feature.fishing.tasks;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
public final class FishingEntityHelper {

    public static final FishingEntityHelper INSTANCE = new FishingEntityHelper();

    public static final Set FLYING_ENTITY_CLASSES;

    public final boolean isGoldenFishStand(ArmorStand armorStand) {
        return Objects.equals(MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null), "ewogICJ0aW1lc3RhbXAiIDogMTY0MzgzMTA2MDE5OCwKICAicHJvZmlsZUlkIiA6ICJiN2ZkYmU2N2NkMDA0NjgzYjlmYTllM2UxNzczODI1NCIsCiAgInByb2ZpbGVOYW1lIiA6ICJDVUNGTDE0IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzEyMGNmM2MwYTQwZmM2N2UwZTVmZTBjNDZiMGFlNDA5YWM3MTAzMGE3NjU2ZGExN2IxMWVkMDAxNjQ1ODg4ZmUiCiAgICB9CiAgfQp9");
    }

    public final ArmorStand findNearestGoldenFishStand() {
        Object player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            if (!WorldUtils.getBlockStateOrCached(BlockPos.containing(player2.getEyePosition())).getFluidState().isEmpty()) {
                return null;
            } else {
                Vec3 vec = player2.position();
                double value = 16.0;
                AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
                Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, FishingEntityHelper.GoldenFishTypeFilter.INSTANCE), new FishingEntityHelper.GoldenFishRangeFilter(vec, value)), ((kotlin.jvm.functions.Function1) armorStand -> FishingEntityHelper.matchesGoldenFishPredicate((ArmorStand) armorStand)));
                Iterator it = sequence2.iterator();
                if (!it.hasNext()) {
                    player = null;
                } else {
                    Object obj = it.next();
                    if (!it.hasNext()) {
                        player = obj;
                    } else {
                        ArmorStand armorStand2 = (ArmorStand) obj;
                        double horizDist = WorldUtils.horizontalDistance(armorStand2.position(), player2.position());
                        do {
                            Object item = it.next();
                            ArmorStand armorStand3 = (ArmorStand) item;
                            double horizDist2 = WorldUtils.horizontalDistance(armorStand3.position(), player2.position());
                            if (Double.compare(horizDist, horizDist2) > 0) {
                                obj = item;
                                horizDist = horizDist2;
                            }
                        } while (it.hasNext());
                        player = obj;
                    }
                }
                return (ArmorStand)(player);
            }
        }
    }

    public final boolean isBobberOnGoldenFish() {
        boolean flag = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null && player.fishing != null) {
            FishingHook fishing = player.fishing;
            AABB boundingBox = fishing.getBoundingBox();
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(boundingBox);
            Sequence sequence2 = SequencesKt.filter(sequence, FishingEntityHelper.HookOverlapTypeFilter.INSTANCE);
            Iterator it = sequence2.iterator();
            flag = false;
            while (it.hasNext()) {
                    Object obj = it.next();
                    ArmorStand armorStand = (ArmorStand) obj;
                    if (!INSTANCE.isGoldenFishStand(armorStand)) {
                        continue;
                    }
                    flag = true;
                    break;
                }
            return flag;
        } else {
            return false;
        }
    }

    public final boolean isMovingFasterThan(Entity entity, double doubleVal) {
        return entity.getDeltaMovement().lengthSqr() > doubleVal * doubleVal;
    }

    public final boolean isSuffocatingInBlocks(Entity entity, double doubleVal) {
        AABB boundingBox = entity.getBoundingBox();
        double value = (boundingBox.maxX - boundingBox.minX) * (boundingBox.maxY - boundingBox.minY) * (boundingBox.maxZ - boundingBox.minZ);
        if (value <= 0.0) {
            return false;
        } else {
            int idx = Mth.floor(boundingBox.minX);
            int index = Mth.floor(boundingBox.maxX);
            for (; idx <= index; idx++) {
                    int index2 = Mth.floor(boundingBox.minY);
                    int index3 = Mth.floor(boundingBox.maxY);
                    for (; index2 <= index3; index2++) {
                            int index4 = Mth.floor(boundingBox.minZ);
                            int index5 = Mth.floor(boundingBox.maxZ);
                            for (; index4 <= index5; index4++) {
                                    BlockPos pos = new BlockPos(idx, index2, index4);
                                    VoxelShape collisionShape = entity.level().getBlockState(pos).getCollisionShape(entity.level(), pos);
                                    if (!collisionShape.isEmpty()) {
                                        for (AABB toAabb : collisionShape.toAabbs()) {
                                            AABB bounds = toAabb.move(pos);
                                            double value2 = Math.max(0.0, Math.min(bounds.maxX, boundingBox.maxX) - Math.max(bounds.minX, boundingBox.minX));
                                            double value3 = Math.max(0.0, Math.min(bounds.maxY, boundingBox.maxY) - Math.max(bounds.minY, boundingBox.minY));
                                            double value4 = Math.max(0.0, Math.min(bounds.maxZ, boundingBox.maxZ) - Math.max(bounds.minZ, boundingBox.minZ));
                                            if (value2 * value3 * value4 / value >= doubleVal) {
                                                return true;
                                            }
                                        }
                                    }
                            }
                    }
            }
            return false;
        }
    }

    public static boolean isSuffocatingInBlocksDefault(FishingEntityHelper fishingEntityHelper, Entity entity, double doubleVal, int idx, Object obj) {
        if ((idx & 2) != 0) {
            doubleVal = 0.9;
        }
        return fishingEntityHelper.isSuffocatingInBlocks(entity, doubleVal);
    }

    public final boolean isAboveLava(LivingEntity livingEntity) {
        for (int i = 1; -11 < i; i--) {
            BlockState blockState = livingEntity.level().getBlockState(BlockPos.containing(livingEntity.getX(), livingEntity.getY() + (double) i, livingEntity.getZ()));
            if (!blockState.getFluidState().isEmpty() && blockState.getFluidState().is(FluidTags.LAVA)) {
                return true;
            }
            if (!blockState.isAir()) {
                return false;
            }
        }
        return false;
    }

    public final Vec3 predictGoldenFishAimPoint(ArmorStand armorStand) {
        Vec3 position = new Rotation(armorStand.getYRot(), armorStand.getXRot()).getPosition();
        double value = FishingMacroFeature.INSTANCE.getGoldenFishPredictionDistance().doubleValue();
        return armorStand.position().add(position.x * value, 1.725, position.z * value);
    }

    public final boolean isAirborneNonFlying(LivingEntity livingEntity) {
        Object obj = null;
        obj = livingEntity;
        byte sizeDp = 4;
        int idx = 0;
        for (; idx < sizeDp; idx++) {
            if (((Entity) obj).onGround() || ((Entity) obj).isInLiquid() || ((Entity) obj).isNoGravity()) {
                return false;
            }
            Iterable iterable = FLYING_ENTITY_CLASSES;
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = false;
            } else {
                Iterator it = iterable.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object item = it.next();
                    Class classVal = (Class) item;
                    if (classVal.isInstance(obj)) {
                        flag = true;
                        break;
                    }
                }
            }
            if (flag) {
                return false;
            }
            Entity vehicle = ((Entity) obj).getVehicle();
            if (vehicle == null) {
                return true;
            }
            obj = vehicle;
        }
        return true;
    }

    public static final boolean matchesGoldenFishPredicate(ArmorStand armorStand) {
        return INSTANCE.isGoldenFishStand(armorStand);
    }

    static {
        Class[] classVals = new Class[] { Bat.class, Bee.class, Blaze.class, Ghast.class, Phantom.class, Vex.class, Allay.class, Breeze.class, WitherBoss.class };
        FLYING_ENTITY_CLASSES = SetsKt.setOf(classVals);
    }

    public static final class GoldenFishTypeFilter implements Function1 {

        public static final FishingEntityHelper.GoldenFishTypeFilter INSTANCE = new FishingEntityHelper.GoldenFishTypeFilter();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }

    public static final class GoldenFishRangeFilter implements Function1 {

        public final Vec3 origin;

        public final double maxDistance;

        public GoldenFishRangeFilter(Vec3 origin2, double maxDistance2) {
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

    public static final class HookOverlapTypeFilter implements Function1 {

        public static final FishingEntityHelper.HookOverlapTypeFilter INSTANCE = new FishingEntityHelper.HookOverlapTypeFilter();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }
}
