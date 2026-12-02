package zip.nebula.client.feature.slayer.tarantula;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class TarantulaEggScanner {
    private static final Color EGG_ESP_COLOR = new Color(255, 255, 255);
    private static final Regex EGG_NAME_PATTERN = new Regex("(\\d+)s (\\d+)/(\\d+)");
    private static final String EGG_SKULL_TEXTURE =
        "eyJ0aW1lc3RhbXAiOjE1ODMxMjMyODkwNTMsInByb2ZpbGVJZCI6IjkxZjA0ZmU5MGYzNjQzYjU4ZjIwZTMzNzVmODZkMzllIiwicHJvZmlsZU5hbWUiOiJTdG9ybVN0b3JteSIsInNpZ25hdHVyZVJlcXVpcmVkIjp0cnVlLCJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGNlYjBlZDhmYzIyNzJiM2QzZDgyMDY3NmQ1MmEzOGU3YjJlOGRhOGM2ODdhMjMzZTBkYWJhYTE2YzBlOTZkZiJ9fX0=";

    private final Set<ArmorStand> trackedEggs = new LinkedHashSet<>();
    private final ArrayList<EntitySnapshot> inFlightShots = new ArrayList<>();
    private final HashMap<ArmorStand, Integer> lastSeenEggHp = new HashMap<>();
    private final HashMap<String, HashMap<Integer, Integer>> learnedBowDamageById = new HashMap<>();
    private final CooldownTimer shotRecordCooldown = new CooldownTimer(DurationKt.toDuration(0.5, DurationUnit.SECONDS));

    private int estimatedDamagePerShot = 1;
    private Integer knownMaxEggHp;
    private long lastWebPlacedTick = -1L;
    private long hatchlingPhaseStartTick;
    private boolean hasEnteredHatchlingsOnce;
    private boolean needsShotCooldownRefresh = true;

    public void resetForNewQuest() {
        this.knownMaxEggHp = null;
        this.resetBossState();
    }

    public void resetBossState() {
        this.trackedEggs.clear();
        this.inFlightShots.clear();
        this.lastSeenEggHp.clear();
        this.lastWebPlacedTick = -1L;
        this.hasEnteredHatchlingsOnce = false;
        this.hatchlingPhaseStartTick = 0L;
        this.needsShotCooldownRefresh = true;
    }

    public void completeHatchlingPhase(String macroName) {
        NebulaChatLogger.logText(macroName, "Hatchling phase complete");
        this.trackedEggs.clear();
        this.inFlightShots.clear();
        this.lastSeenEggHp.clear();
        this.lastWebPlacedTick = -1L;
    }

    public void enterHatchlingPhase(String macroName, String reason) {
        NebulaChatLogger.logText(macroName, "Hatchling phase triggered (" + reason + ")");
        this.hasEnteredHatchlingsOnce = true;
        this.hatchlingPhaseStartTick = MinecraftAccessor.getLevel().getGameTime();
        this.needsShotCooldownRefresh = true;
    }

    public boolean hasEnteredHatchlingsOnce() {
        return this.hasEnteredHatchlingsOnce;
    }

    public long getLastWebPlacedTick() {
        return this.lastWebPlacedTick;
    }

    public void setLastWebPlacedTick(long tick) {
        this.lastWebPlacedTick = tick;
    }

    public long getHatchlingPhaseStartTick() {
        return this.hatchlingPhaseStartTick;
    }

    public int getEstimatedDamagePerShot() {
        return this.estimatedDamagePerShot;
    }

    public int getInFlightShotCount() {
        return this.inFlightShots.size();
    }

    public boolean hasTrackedEggs() {
        return !this.trackedEggs.isEmpty();
    }

    public List<ArmorStand> getAliveTrackedEggs() {
        List<ArmorStand> alive = new ArrayList<>();
        for (ArmorStand stand : this.trackedEggs) {
            if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(stand)) {
                alive.add(stand);
            }
        }
        return alive;
    }

    public boolean hasNearbyCobweb(LivingEntity boss) {
        BlockPos center = boss.blockPosition();
        MutableBlockPos cursor = new MutableBlockPos();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (Objects.equals(MinecraftAccessor.getLevel().getBlockState(cursor).getBlock(), Blocks.COBWEB)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean isWebNearBoss(LivingEntity boss, BlockPos webPos) {
        BlockPos bossPos = boss.blockPosition();
        return Math.abs(webPos.getX() - bossPos.getX()) <= 3
            && Math.abs(webPos.getZ() - bossPos.getZ()) <= 3
            && Math.abs(webPos.getY() - bossPos.getY()) <= 1;
    }

    public void scanEggsAboveBoss(LivingEntity boss) {
        int maxTickAge = this.lastWebPlacedTick >= 0L
            ? (int) (MinecraftAccessor.getLevel().getGameTime() - this.lastWebPlacedTick) + 30
            : -1;
        AABB eggSearchBounds = boss.getBoundingBox().move(0.0, 9.0, 0.0).inflate(4.0, 2.0, 4.0);
        Sequence candidates = SequencesKt.filter(
            MobHeadTextureUtil.resolveSequenceForBounds(eggSearchBounds),
            obj -> obj instanceof ArmorStand stand && isEggArmorStand(stand, maxTickAge)
        );

        Map<Pair<Double, Double>, List<ArmorStand>> byColumn = new LinkedHashMap<>();
        for (Object item : KotlinResultUtils.iterable(candidates)) {
            ArmorStand stand = (ArmorStand) item;
            Pair<Double, Double> key = TuplesKt.to(stand.getX(), stand.getZ());
            byColumn.computeIfAbsent(key, ignored -> new ArrayList<>()).add(stand);
        }

        for (List<ArmorStand> column : byColumn.values()) {
            ArmorStand highest = selectHighestStand(column);
            if (highest != null) {
                this.trackedEggs.add(highest);
            }
        }
    }

    private ArmorStand selectHighestStand(List<ArmorStand> stands) {
        Iterator<ArmorStand> iterator = stands.iterator();
        if (!iterator.hasNext()) {
            return null;
        }
        ArmorStand best = iterator.next();
        double bestY = best.getY();
        while (iterator.hasNext()) {
            ArmorStand candidate = iterator.next();
            double candidateY = candidate.getY();
            if (Double.compare(bestY, candidateY) < 0) {
                best = candidate;
                bestY = candidateY;
            }
        }
        return best;
    }

    private static boolean isEggArmorStand(ArmorStand stand, int maxTickAge) {
        return Objects.equals(MobHeadTextureUtil.resolveLabelForEntity(stand, null, 1, null), EGG_SKULL_TEXTURE)
            && !MobHeadTextureUtil.matchesEntityPrimaryAlt(stand)
            && (maxTickAge < 0 || stand.tickCount <= maxTickAge);
    }

    public void updateEggDamageTracking(Integer bowSlot) {
        String bowItemId = bowSlot != null
            ? SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(bowSlot))
            : null;
        Integer learned = resolveLearnedBowDamage(bowItemId);
        this.estimatedDamagePerShot = learned != null ? learned : resolveDefaultBowDamage(bowItemId);

        for (ArmorStand stand : this.trackedEggs) {
            processStandHpUpdate(stand, bowItemId);
        }

        long currentGameTime = MinecraftAccessor.getLevel().getGameTime();
        CollectionsKt.removeAll(this.inFlightShots, snapshot -> currentGameTime - snapshot.timestamp() > 12L);
    }

    private void processStandHpUpdate(ArmorStand stand, String bowItemId) {
        MatchResult match = matchEggStandLabel(stand);
        if (match == null) {
            return;
        }

        Integer parsedMaxHp = StringsKt.toIntOrNull(match.getGroupValues().get(3));
        if (parsedMaxHp != null) {
            this.knownMaxEggHp = parsedMaxHp;
        }

        Integer currentHp = StringsKt.toIntOrNull(match.getGroupValues().get(2));
        if (currentHp == null) {
            return;
        }

        Integer previousHp = this.lastSeenEggHp.put(stand, currentHp);
        if (previousHp == null) {
            return;
        }

        int damageDealt = previousHp - currentHp;
        int inFlightForStand = countInFlightShotsFor(stand);
        if (damageDealt <= 0 || inFlightForStand == 0) {
            return;
        }

        if (bowItemId != null) {
            HashMap<Integer, Integer> damageHistogram = this.learnedBowDamageById.computeIfAbsent(bowItemId, ignored -> new HashMap<>());
            damageHistogram.merge(damageDealt, 1, Integer::sum);
        }

        int consumedShots = RangesKt.coerceIn(damageDealt / this.estimatedDamagePerShot, 1, inFlightForStand);
        removeInFlightShotsFor(stand, consumedShots);
    }

    private int countInFlightShotsFor(ArmorStand stand) {
        int count = 0;
        for (EntitySnapshot snapshot : this.inFlightShots) {
            if (snapshot.armorStand() == stand) {
                count++;
            }
        }
        return count;
    }

    private void removeInFlightShotsFor(ArmorStand stand, int countToRemove) {
        for (int removed = 0; removed < countToRemove; removed++) {
            EntitySnapshot matching = findFirstShotFor(stand);
            if (matching == null) {
                return;
            }
            this.inFlightShots.remove(matching);
        }
    }

    private EntitySnapshot findFirstShotFor(ArmorStand stand) {
        for (EntitySnapshot snapshot : this.inFlightShots) {
            if (snapshot.armorStand() == stand) {
                return snapshot;
            }
        }
        return null;
    }

    private Integer resolveLearnedBowDamage(String bowItemId) {
        if (bowItemId == null) {
            return null;
        }
        HashMap<Integer, Integer> histogram = this.learnedBowDamageById.get(bowItemId);
        if (histogram == null || CollectionsKt.sumOfInt(histogram.values()) < 3) {
            return null;
        }

        Integer modeDamage = null;
        int maxCount = Integer.MIN_VALUE;
        for (Map.Entry<Integer, Integer> entry : histogram.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                modeDamage = entry.getKey();
            }
        }
        return modeDamage;
    }

    private int resolveDefaultBowDamage(String bowItemId) {
        if (Objects.equals(bowItemId, "MOSQUITO_BOW")) {
            return 3;
        }
        if (Objects.equals(bowItemId, "SCORPION_BOW")) {
            return 2;
        }
        return 1;
    }

    public Integer parseCurrentEggHp(ArmorStand stand) {
        MatchResult match = matchEggStandLabel(stand);
        if (match == null) {
            return null;
        }
        return StringsKt.toIntOrNull(match.getGroupValues().get(2));
    }

    private MatchResult matchEggStandLabel(ArmorStand stand) {
        Component customName = stand.getCustomName();
        if (customName == null) {
            return null;
        }
        String rawName = customName.getString();
        if (rawName == null) {
            return null;
        }
        String stripped = NebulaRuntime.parseTextSecondary(rawName);
        return stripped != null ? KotlinStringUtils.regexFind(EGG_NAME_PATTERN, stripped) : null;
    }

    public int computeShotsRemaining(ArmorStand stand) {
        Integer hp = parseCurrentEggHp(stand);
        if (hp == null) {
            hp = this.knownMaxEggHp;
        }
        int totalShotsNeeded = hp != null
            ? (int) Math.ceil((double) hp / (double) this.estimatedDamagePerShot)
            : 1;
        return totalShotsNeeded - countInFlightShotsFor(stand);
    }

    public void refreshShotCooldownIfNeeded(Integer bowSlot) {
        if (!this.needsShotCooldownRefresh) {
            return;
        }
        this.shotRecordCooldown.setBaseDuration(resolveBowShotCooldownDuration(bowSlot));
        this.shotRecordCooldown.shiftMarkForward(
            KotlinReflectBridge.Duration_unaryMinus_UwyO8pc(this.shotRecordCooldown.getBaseDuration())
        );
        this.needsShotCooldownRefresh = false;
    }

    private long resolveBowShotCooldownDuration(Integer bowSlot) {
        if (bowSlot == null) {
            return DurationKt.toDuration(0.5, DurationUnit.SECONDS);
        }

        ItemStack stack = MinecraftAccessor.getPlayer().getInventory().getItem(bowSlot);
        for (Object lineObj : SkyBlockItemUtils.resolveItems(stack)) {
            String stripped = NebulaRuntime.parseTextSecondary((String) lineObj);
            if (stripped != null && stripped.contains("Shot Cooldown:")) {
                String afterLabel = KotlinStdlib.substringAfter(stripped, "Shot Cooldown: ", null, 2);
                String numeric = afterLabel != null ? StringsKt.removeSuffix(afterLabel, "s") : null;
                Double seconds = numeric != null ? StringsKt.toDoubleOrNull(numeric) : null;
                if (seconds != null) {
                    return DurationKt.toDuration(seconds, DurationUnit.SECONDS);
                }
                break;
            }
        }
        return DurationKt.toDuration(0.5, DurationUnit.SECONDS);
    }

    public void recordShotOnEgg(ArmorStand stand) {
        if (this.shotRecordCooldown.hasElapsed(true)) {
            this.inFlightShots.add(new EntitySnapshot(stand, MinecraftAccessor.getLevel().getGameTime()));
        }
    }

    public void renderTrackedEggs(Render3DEvent event) {
        for (ArmorStand stand : this.trackedEggs) {
            if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(stand)) {
                Vec3 eyePos = stand.getEyePosition(event.getTickDelta());
                AABB box = new AABB(
                    eyePos.x - 0.25,
                    eyePos.y - 0.25,
                    eyePos.z - 0.25,
                    eyePos.x + 0.25,
                    eyePos.y + 0.25,
                    eyePos.z + 0.25
                );
                WorldRender3D.handleWorldRender(
                    WorldRender3D.INSTANCE,
                    event,
                    box,
                    ColorUtil.withAlpha(EGG_ESP_COLOR, 160),
                    EGG_ESP_COLOR,
                    0.0,
                    false,
                    false,
                    56,
                    null
                );
            }
        }
    }
}
