package zip.nebula.client.feature.miningqol.core;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.SetsKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.core.MiningPositionHelper;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftEntityMatcher;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobType;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class CorpseEquipmentClassifier {

    public static final CorpseEquipmentClassifier INSTANCE = new CorpseEquipmentClassifier();

    private static final Set<String> MAGE_WEAPON_ITEMS = SetsKt.setOf("stick", "fire_charge");
    private static final double MAX_MOB_SCAN_DISTANCE = 64.0;
    private static final double MELEE_HURT_RADIUS = 4.0;
    private static final long PROJECTILE_SPAWN_WINDOW_TICKS = 40L;

    private CorpseEquipmentClassifier() {
    }

    public MineshaftMobType classifyMob(String entityKind, String mainHandId, String headItemId, String customMobName) {
        if (Objects.equals(entityKind, "wolf")) {
            return MineshaftMobType.MUTT;
        }
        if (Objects.equals(entityKind, "player") && StringsKt.equals(headItemId, "GLACITE_HELMET", true)) {
            return classifyGlacitePlayerWeapon(mainHandId);
        }
        if (Objects.equals(entityKind, "player") && mainHandId.isEmpty() && headItemId.isEmpty()) {
            if (customMobName != null && parseMobTypeFromName(customMobName) != MineshaftMobType.LITTLEFOOT) {
                return null;
            }
            return MineshaftMobType.LITTLEFOOT;
        }
        return customMobName != null ? parseMobTypeFromName(customMobName) : null;
    }

    private static MineshaftMobType classifyGlacitePlayerWeapon(String mainHandId) {
        String normalized = mainHandId.toLowerCase(Locale.ROOT);
        if (Objects.equals(normalized, "bow")) {
            return MineshaftMobType.BOWMAN;
        }
        if (Objects.equals(normalized, "diamond_pickaxe")) {
            return MineshaftMobType.CAVER;
        }
        if (MAGE_WEAPON_ITEMS.contains(normalized)) {
            return MineshaftMobType.MAGE;
        }
        return MineshaftMobType.UNKNOWN;
    }

    public MineshaftMobType parseMobTypeFromName(String rawMobName) {
        String trimmedName = StringsKt.trim(rawMobName).toString();
        for (Object rawEntry : MineshaftMobType.getEntries()) {
            MineshaftMobType mobType = (MineshaftMobType) rawEntry;
            if (mobType != MineshaftMobType.UNKNOWN && StringsKt.equals(mobType.getLabel(), trimmedName, true)) {
                return mobType;
            }
        }
        return null;
    }

    static boolean isConfirmedMobClassification(MineshaftMobType mobType, String customMobName) {
        return mobType != MineshaftMobType.UNKNOWN && (mobType != MineshaftMobType.LITTLEFOOT || customMobName != null);
    }

    static void scanNearbyMobs(Map<Integer, MineshaftEntityMatcher> trackedMobs) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Sequence<?> entities = SequencesKt.filter(
            MobHeadTextureUtil.getSequence(),
            obj -> obj instanceof LivingEntity living && isCandidateMineshaftMob(player, living)
        );
        for (Object rawEntity : KotlinResultUtils.iterable(entities)) {
            LivingEntity entity = (LivingEntity) rawEntity;
            String entityKind = resolveEntityKind(entity);
            if (entityKind == null) {
                continue;
            }
            updateOrRegisterCandidateMob(trackedMobs, entity, entityKind);
        }
    }

    private static boolean isCandidateMineshaftMob(LocalPlayer player, LivingEntity entity) {
        if (entity instanceof ArmorStand || entity == player) {
            return false;
        }
        if (entity instanceof Player otherPlayer && MobHeadTextureUtil.matchesPlayerPrimary(otherPlayer)) {
            return false;
        }
        return (double) entity.distanceTo(player) <= MAX_MOB_SCAN_DISTANCE;
    }

    private static String resolveEntityKind(LivingEntity entity) {
        if (entity instanceof Wolf) {
            return "wolf";
        }
        if (entity instanceof Player) {
            return "player";
        }
        return null;
    }

    private static void updateOrRegisterCandidateMob(
        Map<Integer, MineshaftEntityMatcher> trackedMobs,
        LivingEntity entity,
        String entityKind
    ) {
        MineshaftEntityMatcher existing = trackedMobs.get(entity.getId());
        if (existing != null && (existing.isSecondaryEnabled() || existing.isAuxEnabled())) {
            return;
        }
        String customMobName = HypixelMobTracker.INSTANCE.getMobName(entity);
        String mainHandId = resolveItemIdentifier(entity.getItemBySlot(EquipmentSlot.MAINHAND));
        String headItemId = resolveItemIdentifier(entity.getItemBySlot(EquipmentSlot.HEAD));
        MineshaftMobType classified = INSTANCE.classifyMob(entityKind, mainHandId, headItemId, customMobName);
        if (existing == null) {
            if (classified != null) {
                MineshaftEntityMatcher matcher = new MineshaftEntityMatcher(
                    entity.getId(),
                    classified,
                    MineshaftVectorUtil.toPointDto(entity.position())
                );
                matcher.setAuxEnabled(isConfirmedMobClassification(classified, customMobName));
                trackedMobs.put(entity.getId(), matcher);
            }
            return;
        }
        if (classified == null) {
            MineshaftMobType nameFallback = customMobName != null ? INSTANCE.parseMobTypeFromName(customMobName) : null;
            if (nameFallback == null) {
                trackedMobs.remove(entity.getId());
            }
            return;
        }
        existing.setBowman(classified);
        existing.setAuxEnabled(isConfirmedMobClassification(classified, customMobName));
    }

    static String resolveItemIdentifier(ItemStack stack) {
        if (stack.isEmpty()) {
            return "";
        }
        String skyblockId = SkyBlockItemUtils.resolveText(stack);
        if (!skyblockId.isEmpty()) {
            return skyblockId;
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
    }

    static void refreshTrackedMobStates(MineshaftCorpseDetector detector, Map<Integer, MineshaftEntityMatcher> trackedMobs) {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        for (MineshaftEntityMatcher matcher : trackedMobs.values()) {
            LivingEntity entity = detector.resolveEntityForCount(matcher.getCount());
            if (entity == null) {
                matcher.setEnabled(false);
                matcher.setAmount(Double.MAX_VALUE);
                matcher.setExtraEnabled(false);
                continue;
            }
            updateLiveMobState(matcher, entity, eyePos);
        }
    }

    private static void updateLiveMobState(MineshaftEntityMatcher matcher, LivingEntity entity, Vec3 eyePos) {
        matcher.setEnabled(true);
        AABB box = entity.getBoundingBox();
        matcher.setEntry(MineshaftVectorUtil.toPointDto(entity.position()));
        matcher.setAmount(MiningPositionHelper.distanceToBox(box, eyePos));
        if (!matcher.isSecondaryEnabled() && entity.getHealth() <= 0.0F) {
            matcher.setSecondaryEnabled(true);
            double distRounded = NebulaRuntime.computeDistance(matcher.getAmount(), 1);
            NebulaChatLogger.logText("Mineshaft", "Mob killed: " + matcher.getBowmanAlt() + " at " + distRounded);
        }
        boolean overhealed = !matcher.isSecondaryEnabled()
            && matcher.getBowman() != MineshaftMobType.LITTLEFOOT
            && entity.getHealth() > entity.getMaxHealth();
        matcher.setAltEnabled(overhealed);
        double sightRange = matcher.getBowman() == MineshaftMobType.MAGE ? 10.0 : 3.0;
        boolean visibleInRange = !matcher.isSecondaryEnabled()
            && matcher.getAmount() <= sightRange
            && AimPointSampler.findBestVisiblePointDefault(
                box,
                eyePos,
                sightRange,
                box.getCenter().subtract(eyePos).normalize(),
                null,
                null,
                48,
                null
            ) != null;
        matcher.setExtraEnabled(visibleInRange);
    }

    static void recordPlayerHurtAttacker(Map<Integer, MineshaftEntityMatcher> trackedMobs, long currentTick) {
        MineshaftCorpseDetector.tickCounterPrimary++;
        MineshaftEntityMatcher attacker = findClosestNearbyAttacker(trackedMobs);
        if (attacker == null) {
            attacker = findMostRecentProjectileShooter(trackedMobs, currentTick);
        }
        if (attacker != null) {
            MineshaftCorpseDetector.tickCounterSecondary++;
            MineshaftCorpseDetector.elapsedMsPrimary = currentTick;
            MineshaftCorpseDetector.index = attacker.getCount();
        }
    }

    private static MineshaftEntityMatcher findClosestNearbyAttacker(Map<Integer, MineshaftEntityMatcher> trackedMobs) {
        MineshaftEntityMatcher best = null;
        double bestDistance = Double.MAX_VALUE;
        for (MineshaftEntityMatcher matcher : trackedMobs.values()) {
            if (!matcher.isEnabled() || matcher.isSecondaryEnabled() || matcher.getAmount() > MELEE_HURT_RADIUS) {
                continue;
            }
            if (matcher.getAmount() < bestDistance) {
                bestDistance = matcher.getAmount();
                best = matcher;
            }
        }
        return best;
    }

    private static MineshaftEntityMatcher findMostRecentProjectileShooter(
        Map<Integer, MineshaftEntityMatcher> trackedMobs,
        long currentTick
    ) {
        MineshaftEntityMatcher best = null;
        long latestTick = Long.MIN_VALUE;
        for (MineshaftEntityMatcher matcher : trackedMobs.values()) {
            Long shotTick = matcher.getTimestamp();
            if (shotTick == null || currentTick - shotTick > PROJECTILE_SPAWN_WINDOW_TICKS) {
                continue;
            }
            if (shotTick > latestTick) {
                latestTick = shotTick;
                best = matcher;
            }
        }
        return best;
    }

    static void markNearestLittlefootTriggered(Map<Integer, MineshaftEntityMatcher> trackedMobs) {
        MineshaftEntityMatcher closest = null;
        double bestDist = Double.MAX_VALUE;
        for (MineshaftEntityMatcher matcher : trackedMobs.values()) {
            if (matcher.getBowman() == MineshaftMobType.LITTLEFOOT && matcher.isEnabled() && !matcher.isSecondaryEnabled()) {
                if (matcher.getAmount() < bestDist) {
                    bestDist = matcher.getAmount();
                    closest = matcher;
                }
            }
        }
        if (closest != null) {
            closest.setFallbackEnabled(true);
        }
    }
}
