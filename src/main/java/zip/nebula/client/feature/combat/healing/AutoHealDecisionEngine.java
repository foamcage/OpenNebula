package zip.nebula.client.feature.combat.healing;

import java.util.ArrayList;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import zip.nebula.client.feature.slayer.core.HotbarHeal;

public final class AutoHealDecisionEngine {

    public static final AutoHealDecisionEngine INSTANCE = new AutoHealDecisionEngine();

    public final List resolveItems(HealState healState, HealingPolicy healingPolicy) {
        List<HealDecision> decisions = new ArrayList<>();
        HealState currentState = healState;
        while (currentState != null) {
            HealDecision decision = this.resolveFullHealth(currentState, healingPolicy);
            HotbarHeal chosenHeal = decision.getHeal();
            if (chosenHeal == null) {
                break;
            }
            decisions.add(decision);
            currentState = currentState.applyHealAction(chosenHeal);
        }
        return decisions;
    }

    public final HealDecision resolveFullHealth(HealState healState, HealingPolicy healingPolicy) {
        if (healState.getHealth() >= 1.0) {
            return this.createText("full health");
        }
        if (healState.getHeals().isEmpty()) {
            return this.createText("no heal items in the hotbar");
        }

        Double missingHealth = computeMissingHealth(healState);
        if (healState.getHealth() < healingPolicy.getEmergencyBelow()) {
            return resolveEmergencyDecision(healState, missingHealth);
        }
        if (healState.getHealth() >= healingPolicy.getHealBelow()) {
            return this.createText("above thresholds");
        }
        if (healState.isHealing()) {
            return this.createText("heal over time running");
        }
        return resolveCalmDecision(healState, healingPolicy, missingHealth);
    }

    public final String resolveText(HealState healState, List list, HealingPolicy healingPolicy) {
        boolean isEmergency = healState.getHealth() < healingPolicy.getEmergencyBelow();
        String reason = resolveShieldReason(healingPolicy, isEmergency);
        if (reason == null) {
            return null;
        }

        Integer remainingVitality = healState.getVitality();
        for (Object item : list) {
            HotbarHeal heal = (HotbarHeal) item;
            if (remainingVitality != null) {
                remainingVitality = remainingVitality - heal.getCost();
            }
        }

        int reserve = isEmergency ? 0 : this.resolveCount(healState, healingPolicy);
        return this.isCount(50, remainingVitality, reserve) ? reason : null;
    }

    private String resolveShieldReason(HealingPolicy healingPolicy, boolean isEmergency) {
        return switch (healingPolicy.getWitherShield()) {
            case OFF -> null;
            case EMERGENCY -> isEmergency ? "emergency" : null;
            case ALWAYS -> isEmergency ? "emergency" : "always";
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    private Double computeMissingHealth(HealState healState) {
        int maxHealth = healState.getMaxHealth();
        if (maxHealth <= 0) {
            return null;
        }
        return (1.0 - healState.getHealth()) * (double) maxHealth;
    }

    private HealDecision resolveEmergencyDecision(HealState healState, Double missingHealth) {
        List<HotbarHeal> instantHeals = filterAffordableInstantHeals(healState, 0, null);
        HotbarHeal bestInstant = selectEmergencyInstantHeal(instantHeals, missingHealth);
        if (bestInstant != null) {
            return new HealDecision(bestInstant, "emergency");
        }

        HotbarHeal fallbackOverTime = this.resolveTarget(healState, 0);
        if (fallbackOverTime == null) {
            return this.createText("emergency, nothing usable");
        }
        return new HealDecision(fallbackOverTime, "emergency, no instant heal affordable");
    }

    private HotbarHeal selectEmergencyInstantHeal(List<HotbarHeal> instantHeals, Double missingHealth) {
        if (missingHealth != null) {
            HotbarHeal coveringHeal = findSmallestCoveringHeal(instantHeals, missingHealth);
            if (coveringHeal != null) {
                return coveringHeal;
            }
        }
        return findLargestTotalHeal(instantHeals);
    }

    private HealDecision resolveCalmDecision(HealState healState, HealingPolicy healingPolicy, Double missingHealth) {
        int vitalityReserve = this.resolveCount(healState, healingPolicy);
        HotbarHeal overTimeHeal = this.resolveTarget(healState, vitalityReserve);
        if (overTimeHeal != null) {
            return new HealDecision(overTimeHeal, "calm");
        }
        if (missingHealth == null) {
            return this.createText("calm, max health unknown");
        }

        List<HotbarHeal> fittingInstants = filterAffordableInstantHeals(healState, vitalityReserve, missingHealth);
        HotbarHeal bestInstant = findLargestTotalHeal(fittingInstants);
        if (bestInstant == null) {
            return this.createText("calm, nothing fits");
        }
        return new HealDecision(bestInstant, "calm, no wand usable");
    }

    private List<HotbarHeal> filterAffordableInstantHeals(HealState healState, int reserve, Double maxScaledMissing) {
        List<HotbarHeal> matches = new ArrayList<>();
        for (Object item : healState.getHeals()) {
            HotbarHeal heal = (HotbarHeal) item;
            if (!heal.isInstant() || !this.isCount(heal.getCost(), healState.getVitality(), reserve)) {
                continue;
            }
            if (maxScaledMissing != null && (double) heal.getTotal() * 0.8 > maxScaledMissing) {
                continue;
            }
            matches.add(heal);
        }
        return matches;
    }

    private HotbarHeal resolveTarget(HealState healState, int reserve) {
        if (healState.isHealing()) {
            return null;
        }
        List<HotbarHeal> candidates = new ArrayList<>();
        for (Object item : healState.getHeals()) {
            HotbarHeal heal = (HotbarHeal) item;
            if (!heal.isInstant() && this.isCount(heal.getCost(), healState.getVitality(), reserve)) {
                candidates.add(heal);
            }
        }
        return findLargestTotalHeal(candidates);
    }

    private HotbarHeal findSmallestCoveringHeal(List<HotbarHeal> heals, double requiredTotal) {
        HotbarHeal best = null;
        int bestTotal = Integer.MAX_VALUE;
        for (HotbarHeal heal : heals) {
            int total = heal.getTotal();
            if ((double) total >= requiredTotal && total < bestTotal) {
                best = heal;
                bestTotal = total;
            }
        }
        return best;
    }

    private HotbarHeal findLargestTotalHeal(List<HotbarHeal> heals) {
        HotbarHeal best = null;
        int bestTotal = Integer.MIN_VALUE;
        for (HotbarHeal heal : heals) {
            int total = heal.getTotal();
            if (best == null || total > bestTotal) {
                best = heal;
                bestTotal = total;
            }
        }
        return best;
    }

    private int resolveCount(HealState healState, HealingPolicy healingPolicy) {
        int minInstantCost = 0;
        boolean found = false;
        for (Object item : healState.getHeals()) {
            HotbarHeal heal = (HotbarHeal) item;
            if (!heal.isInstant()) {
                continue;
            }
            int cost = heal.getCost();
            if (!found || cost < minInstantCost) {
                minInstantCost = cost;
                found = true;
            }
        }
        return Math.max(healingPolicy.getVitalityReserve(), found ? minInstantCost : 0);
    }

    private boolean isCount(int cost, Integer vitality, int reserve) {
        return vitality == null || vitality - cost >= reserve;
    }

    private HealDecision createText(String reason) {
        return new HealDecision(null, reason);
    }
}
