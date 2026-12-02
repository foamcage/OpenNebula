package zip.nebula.client.feature.combat.weapons.melee;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class MeleeHitTracker {

    public static final int COUNT = 8;

    public MeleeHitTracker.Mode nestedState = MeleeHitTracker.Mode.UNKNOWN;
    public int count;
    public int primaryCount;
    public int secondaryCount;
    public float factor = Float.NaN;
    public float primaryFactor = Float.NaN;
    public int alternateCount = Integer.MIN_VALUE;
    public int fallbackCount;
    public int extendedCount;

    public final void processTarget() {
        this.nestedState = MeleeHitTracker.Mode.UNKNOWN;
        this.count = 0;
        this.primaryCount = 0;
        this.secondaryCount = 0;
        this.factor = Float.NaN;
        this.primaryFactor = Float.NaN;
        this.alternateCount = Integer.MIN_VALUE;
        this.fallbackCount = 0;
        this.extendedCount = 0;
    }

    public final void processTargetPrimary() {
        if (this.fallbackCount == 0) {
            this.extendedCount = this.primaryCount;
        }
        this.fallbackCount++;
    }

    public final void processTargetEntity(LivingEntity livingEntity, boolean oneTap) {
        this.primaryCount++;
        float health = livingEntity.getHealth();
        if (health != this.factor) {
            this.fallbackCount = 0;
        }

        if (livingEntity.hurtTime > this.secondaryCount) {
            this.count++;
            this.alternateCount = this.primaryCount;
            this.primaryFactor = Float.isNaN(this.factor) ? health : Math.max(this.factor, health);
        }

        this.secondaryCount = livingEntity.hurtTime;
        this.factor = health;

        if (oneTap) {
            this.nestedState = MeleeHitTracker.Mode.ONE_HIT;
            return;
        }
        if (this.nestedState == MeleeHitTracker.Mode.TANKY || !livingEntity.isAlive()) {
            return;
        }

        String tankyReason = evaluateTankyReason(livingEntity, health);
        if (tankyReason != null) {
            this.nestedState = MeleeHitTracker.Mode.TANKY;
            NebulaChatLogger.logText("Melee Combat", "Profile TANKY (" + tankyReason + ")");
        }
    }

    private String evaluateTankyReason(LivingEntity livingEntity, float health) {
        int ticksSinceHit = this.primaryCount - this.alternateCount;
        double maxHealth = MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity);
        double damageFraction = maxHealth > 0.0 && health > 0.0F
            ? (double) (this.primaryFactor - health) / maxHealth
            : 0.0;

        if (this.count >= 1 && ticksSinceHit == 8 && damageFraction > 0.0 && damageFraction < 0.35) {
            double percent = NebulaRuntime.computeDistance(damageFraction * 100.0, 0);
            return "hit " + this.count + " took " + percent + "%";
        }
        if (this.count >= 2 && ticksSinceHit >= 12) {
            return "alive after " + this.count + " hits";
        }
        if (this.fallbackCount >= 5 && this.primaryCount - this.extendedCount >= 10) {
            return MobHeadTextureUtil.matchesEntity(livingEntity)
                ? "held at 1 HP"
                : this.fallbackCount + " clicks changed no health";
        }
        return null;
    }

    public final MeleeHitTracker.Mode getNestedState() {
        return this.nestedState;
    }

    public enum Mode {
        UNKNOWN,
        ONE_HIT,
        TANKY;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
