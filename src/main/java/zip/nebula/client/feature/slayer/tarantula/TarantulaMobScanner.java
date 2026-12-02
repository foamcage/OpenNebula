package zip.nebula.client.feature.slayer.tarantula;

import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.slayer.core.TarantulaBoss;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;

public final class TarantulaMobScanner {
    private static final String FLAY_PLAYER_TEXTURE_SUBSTRING =
        "ewogICJ0aW1lc3RhbXAiIDogMTY0MzA0NDQzOTE0MywKICAicHJvZmlsZUlkIiA6ICJmMTYwZTMxMzJjYWM0YjRiOWM5OTk2NDQ1OGIxOWM0ZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJUb255S3VuIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzM3Y2NhNjk2MzI3NjgzZTIzMDllMjBhNWMxNzFlOWFlMDFiYmUzMzA3MDMwOTliNjIxOGJhYjRlMDEyNzdmYjQiCiAgICB9CiAgfQp9";
    public static final Set<String> FLAY_WEAPON_IDS = SetsKt.setOf(new String[]{"FLAMING_FLAY", "SOUL_WHIP"});

    private TarantulaMobScanner() {
    }

    public static boolean isFlayPlayerEntity(LivingEntity entity) {
        if (!(entity instanceof RemotePlayer remotePlayer)) {
            return false;
        }
        PropertyMap properties = remotePlayer.getGameProfile().properties();
        if (properties == null) {
            return false;
        }
        Collection<Property> textures = properties.get("textures");
        if (textures == null) {
            return false;
        }
        Property first = CollectionsKt.firstOrNull(textures);
        String value = first != null ? first.value() : null;
        return value != null && value.contains(FLAY_PLAYER_TEXTURE_SUBSTRING);
    }

    public static Integer findBowSlot() {
        for (int slot = 0; slot < 9; slot++) {
            if (MinecraftAccessor.getPlayer().getInventory().getItem(slot).getItem() instanceof BowItem) {
                return slot;
            }
        }
        return null;
    }

    public static Integer findShortbowSlot() {
        Integer bowSlot = findBowSlot();
        if (bowSlot == null) {
            return null;
        }
        Iterable<?> loreLines = SkyBlockItemUtils.resolveItems(MinecraftAccessor.getPlayer().getInventory().getItem(bowSlot));
        for (Object line : loreLines) {
            if (NebulaRuntime.parseTextSecondary((String) line).contains("Shortbow")) {
                return bowSlot;
            }
        }
        return null;
    }

    public static Integer findFlaySlot() {
        for (int slot = 0; slot < 9; slot++) {
            String itemId = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(slot));
            if (FLAY_WEAPON_IDS.contains(itemId)) {
                return slot;
            }
        }
        return null;
    }

    public static Integer findGiantsSwordSlot() {
        for (int slot = 0; slot < 9; slot++) {
            String itemId = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(slot));
            if (Objects.equals(itemId, "GIANTS_SWORD")) {
                return slot;
            }
        }
        return null;
    }

    public static boolean hasLineOfSight(LivingEntity target) {
        return RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE,
            MinecraftAccessor.getPlayer().getEyePosition(),
            target.getEyePosition(),
            false,
            false,
            false,
            false,
            null,
            124,
            null
        ).getType() == Type.MISS;
    }

    public static boolean isAliveVisibleBat(Bat bat) {
        return bat.isAlive() && !bat.isInvisible();
    }

    public static LivingEntity findClosestMagmaCube(double maxDistance, LivingEntity currentBoss) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        double pad = maxDistance + 1.0;
        AABB searchBounds = new AABB(
            playerPos.x - pad,
            playerPos.y - pad,
            playerPos.z - pad,
            playerPos.x + pad,
            playerPos.y + pad,
            playerPos.z + pad
        );
        Sequence candidates = SequencesKt.filter(
            MobHeadTextureUtil.resolveSequenceForBounds(searchBounds),
            obj -> obj instanceof MagmaCube cube
                && cube.position().distanceTo(playerPos) < maxDistance
                && !MobHeadTextureUtil.matchesEntityPrimaryAlt(cube)
                && !Objects.equals(cube, currentBoss)
        );
        return findClosestToPlayer(candidates);
    }

    public static LivingEntity findClosestSpider(LivingEntity currentBoss) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        double maxDistance = 10.0;
        double pad = maxDistance + 1.0;
        AABB searchBounds = new AABB(
            playerPos.x - pad,
            playerPos.y - pad,
            playerPos.z - pad,
            playerPos.x + pad,
            playerPos.y + pad,
            playerPos.z + pad
        );
        Sequence candidates = SequencesKt.filter(
            MobHeadTextureUtil.resolveSequenceForBounds(searchBounds),
            obj -> obj instanceof Spider spider
                && spider.position().distanceTo(playerPos) < maxDistance
                && !MobHeadTextureUtil.matchesEntityPrimaryAlt(spider)
                && !Objects.equals(spider, currentBoss)
                && !TarantulaBoss.INSTANCE.isBossEntity(spider)
        );
        return findClosestToPlayer(candidates);
    }

    private static LivingEntity findClosestToPlayer(Sequence sequence) {
        Iterator iterator = sequence.iterator();
        if (!iterator.hasNext()) {
            return null;
        }
        LivingEntity closest = (LivingEntity) iterator.next();
        float closestDist = closest.distanceTo(MinecraftAccessor.getPlayer());
        while (iterator.hasNext()) {
            LivingEntity candidate = (LivingEntity) iterator.next();
            float dist = candidate.distanceTo(MinecraftAccessor.getPlayer());
            if (Float.compare(closestDist, dist) > 0) {
                closest = candidate;
                closestDist = dist;
            }
        }
        return closest;
    }

    public static Bat findClosestBatByAim(LivingEntity boss) {
        AABB bounds = boss.getBoundingBox().inflate(10.0, 10.0, 10.0);
        Sequence bats = SequencesKt.filter(
            MobHeadTextureUtil.resolveSequenceForBounds(bounds),
            obj -> obj instanceof Bat bat && isAliveVisibleBat(bat)
        );

        Iterator iterator = bats.iterator();
        if (!iterator.hasNext()) {
            return null;
        }

        Bat best = (Bat) iterator.next();
        float bestAimDist = computeAimDistanceTo(best.position());
        while (iterator.hasNext()) {
            Bat candidate = (Bat) iterator.next();
            float aimDist = computeAimDistanceTo(candidate.position());
            if (Float.compare(bestAimDist, aimDist) > 0) {
                best = candidate;
                bestAimDist = aimDist;
            }
        }
        return best;
    }

    private static float computeAimDistanceTo(Vec3 pos) {
        return Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, pos, null, 2, null)
            .computeDistance(Rotation.COMPANION.getRotationSecondary());
    }

    public static List<Bat> findAliveBatsNearBoss(LivingEntity boss) {
        AABB bounds = boss.getBoundingBox().inflate(10.0, 10.0, 10.0);
        Sequence bats = SequencesKt.filter(
            MobHeadTextureUtil.resolveSequenceForBounds(bounds),
            obj -> obj instanceof Bat bat && isAliveVisibleBat(bat)
        );
        return SequencesKt.toList(bats);
    }

    public static boolean isValidSlayerMob(LivingEntity candidate, SpatialRegion excludedRegion, int questTier) {
        if (candidate instanceof Spider spider) {
            if (excludedRegion.containsPoint(spider.position()) || spider.isPassenger()) {
                return false;
            }
            return Math.abs(spider.getY() - MinecraftAccessor.getPlayer().getY()) < 7.0 || hasLineOfSight(spider);
        }
        if (candidate instanceof Skeleton skeleton) {
            return questTier == 5 && TarantulaBoss.INSTANCE.isMinibossEntity(skeleton);
        }
        return false;
    }
}
