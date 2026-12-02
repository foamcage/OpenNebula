package zip.nebula.client.feature.combat.crimson.reputation;

import zip.nebula.client.util.math.CooldownTimer;

public record LobbyCooldownTimers(CooldownTimer cooldownTimer, CooldownTimer activeCooldownTimer) {
    public LobbyCooldownTimers(long retryDelay, long maxWaitDuration) {
        this(new CooldownTimer(retryDelay), new CooldownTimer(maxWaitDuration));
    }

    public CooldownTimer getCooldownTimer() {
        return this.cooldownTimer;
    }

    public CooldownTimer getActiveCooldownTimer() {
        return this.activeCooldownTimer;
    }
}
