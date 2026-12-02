package zip.nebula.client.feature.mining.hotm.ui;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.text.StringsKt;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.hotm.HotmPresetPlanType;
import zip.nebula.client.feature.mining.hotm.HotmSavedPlan;

public final class HotmPlannerConfigHelper {
    private HotmPlannerConfigHelper() {
    }

    public static HotmPlannerConfig resetActivePresetOverride(HotmPlannerConfig config) {
        if (config.preset == HotmPresetPlanType.CUSTOM) {
            return config;
        }
        Map updatedOverrides = MapsKt.minus(config.presetOverrides, config.preset);
        return HotmPlannerConfig.copyWithDefaults(config, 0, null, null, updatedOverrides, null, null, 55, null);
    }

    public static HotmPlannerConfig deleteSelectedCustomPlan(HotmPlannerConfig config) {
        HotmSavedPlan selected = findSelectedCustomPlan(config);
        if (selected == null) {
            return config;
        }
        List<HotmSavedPlan> remaining = new ArrayList<>();
        for (Object item : config.customPlans) {
            HotmSavedPlan candidate = (HotmSavedPlan) item;
            if (!Objects.equals(candidate.getId(), selected.getId())) {
                remaining.add(candidate);
            }
        }
        if (remaining.isEmpty()) {
            return HotmPlannerConfig.copyWithDefaults(
                config,
                0,
                HotmPresetPlanType.DWARVEN_COMMISSIONS,
                null,
                null,
                CollectionsKt.emptyList(),
                null,
                13,
                null
            );
        }
        String nextSelectedId = ((HotmSavedPlan) CollectionsKt.first(remaining)).getId();
        return HotmPlannerConfig.copyWithDefaults(config, 0, null, null, null, remaining, nextSelectedId, 15, null);
    }

    public static String resolveDisplayName(HotmPlannerConfig config) {
        if (config.preset != HotmPresetPlanType.CUSTOM) {
            return config.preset.getLabel();
        }
        HotmSavedPlan selected = findSelectedCustomPlan(config);
        if (selected != null && selected.getName() != null) {
            return selected.getName();
        }
        return "Custom Plan";
    }

    public static HotmPlan resolveActivePlan(HotmPlannerConfig config) {
        if (config.preset == HotmPresetPlanType.CUSTOM) {
            HotmSavedPlan selected = findSelectedCustomPlan(config);
            if (selected != null && selected.getPlan() != null) {
                return selected.getPlan();
            }
            return new HotmPlan(0, null, null, null, null, null, 63, null);
        }
        HotmPlan override = (HotmPlan) config.presetOverrides.get(config.preset);
        return override != null ? override : config.preset.getHotmPlan();
    }

    public static HotmPlannerConfig renameSelectedCustomPlan(HotmPlannerConfig config, String rawName) {
        HotmSavedPlan selected = findSelectedCustomPlan(config);
        if (selected == null) {
            return config;
        }
        String trimmed = StringsKt.trim(rawName).toString();
        if (trimmed.isEmpty()) {
            return config;
        }
        List<HotmSavedPlan> updated = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(config.customPlans, 10));
        for (Object item : config.customPlans) {
            HotmSavedPlan candidate = (HotmSavedPlan) item;
            HotmSavedPlan next = Objects.equals(candidate.getId(), selected.getId())
                ? HotmSavedPlan.copyWithDefaults(candidate, null, trimmed, null, 5, null)
                : candidate;
            updated.add(next);
        }
        return HotmPlannerConfig.copyWithDefaults(config, 0, null, null, null, updated, null, 47, null);
    }

    public static HotmPlannerConfig normalize(HotmPlannerConfig config) {
        List sourcePlans = resolveSourceCustomPlans(config);
        List<HotmSavedPlan> normalizedPlans = normalizeSavedPlans(sourcePlans);
        String selectedId = resolveSelectedPlanId(normalizedPlans, config.selectedCustomPlanId);
        HotmPresetPlanType activePreset = resolveNormalizedPreset(config.preset, normalizedPlans);
        Map cleanedOverrides = cleanPresetOverrides(config.presetOverrides);
        HotmSavedPlan selectedPlan = findPlanById(normalizedPlans, selectedId);
        HotmPlan resolvedCustomPlan = resolveFallbackCustomPlan(selectedPlan, config.customPlan);
        return config.copy(2, activePreset, resolvedCustomPlan, cleanedOverrides, normalizedPlans, selectedId);
    }

    public static HotmPlannerConfig createCustomPlan(HotmPlannerConfig config, String rawName, HotmPlan plan) {
        String nextId = nextAvailableCustomId(config.customPlans);
        ensureNextCustomNameAvailable(config.customPlans);
        String resolvedName = resolveCreatedPlanName(rawName, nextId);
        HotmSavedPlan created = new HotmSavedPlan(nextId, resolvedName, plan);
        List updatedPlans = CollectionsKt.plus(config.customPlans, created);
        return HotmPlannerConfig.copyWithDefaults(
            config,
            0,
            HotmPresetPlanType.CUSTOM,
            null,
            null,
            updatedPlans,
            nextId,
            13,
            null
        );
    }

    public static HotmSavedPlan findSelectedCustomPlan(HotmPlannerConfig config) {
        HotmSavedPlan matched = findPlanById(config.customPlans, config.selectedCustomPlanId);
        if (matched != null) {
            return matched;
        }
        return (HotmSavedPlan) CollectionsKt.firstOrNull(config.customPlans);
    }

    public static HotmPlannerConfig updateActivePlan(HotmPlannerConfig config, HotmPlan updatedPlan) {
        if (config.preset != HotmPresetPlanType.CUSTOM) {
            Map updatedOverrides = Objects.equals(updatedPlan, config.preset.getHotmPlan())
                ? MapsKt.minus(config.presetOverrides, config.preset)
                : MapsKt.plus(config.presetOverrides, TuplesKt.to(config.preset, updatedPlan));
            return HotmPlannerConfig.copyWithDefaults(config, 0, null, null, updatedOverrides, null, null, 55, null);
        }
        HotmSavedPlan selected = findSelectedCustomPlan(config);
        if (selected == null) {
            return config;
        }
        List<HotmSavedPlan> updatedPlans = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(config.customPlans, 10));
        for (Object item : config.customPlans) {
            HotmSavedPlan candidate = (HotmSavedPlan) item;
            HotmSavedPlan next = Objects.equals(candidate.getId(), selected.getId())
                ? HotmSavedPlan.copyWithDefaults(candidate, null, null, updatedPlan, 3, null)
                : candidate;
            updatedPlans.add(next);
        }
        return HotmPlannerConfig.copyWithDefaults(config, 0, null, null, null, updatedPlans, null, 47, null);
    }

    private static List resolveSourceCustomPlans(HotmPlannerConfig config) {
        if (config.version < 2 && config.customPlans.isEmpty()) {
            return CollectionsKt.listOf(new HotmSavedPlan("custom-1", "Custom Plan", config.customPlan.getHotmPlan()));
        }
        return config.customPlans;
    }

    private static List<HotmSavedPlan> normalizeSavedPlans(List sourcePlans) {
        Set<String> seenIds = new LinkedHashSet<>();
        List<HotmSavedPlan> normalized = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(sourcePlans, 10));
        int index = 0;
        for (Object item : sourcePlans) {
            if (index < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            HotmSavedPlan plan = (HotmSavedPlan) item;
            String uniqueId = allocateUniqueId(seenIds, plan.getId(), index);
            String cleanName = normalizePlanName(plan.getName(), index);
            normalized.add(plan.copy(uniqueId, cleanName, plan.getPlan().getHotmPlan()));
            index++;
        }
        return normalized;
    }

    private static String allocateUniqueId(Set<String> seenIds, String rawId, int index) {
        String trimmed = StringsKt.trim(rawId).toString();
        if (!trimmed.isEmpty() && seenIds.add(trimmed)) {
            return trimmed;
        }
        int candidateIndex = index + 1;
        while (true) {
            String candidate = HotmPlannerConfig.resolveCustomSecondary(candidateIndex);
            if (seenIds.add(candidate)) {
                return candidate;
            }
            candidateIndex = HotmPlannerConfig.resolveCount(candidateIndex);
        }
    }

    private static String normalizePlanName(String rawName, int index) {
        String trimmed = StringsKt.take(StringsKt.trim(rawName).toString(), 40);
        if (trimmed.isEmpty()) {
            return "Custom Plan " + (index + 1);
        }
        return trimmed;
    }

    private static String resolveSelectedPlanId(List<HotmSavedPlan> plans, String requestedId) {
        if (requestedId != null && findPlanById(plans, requestedId) != null) {
            return requestedId;
        }
        HotmSavedPlan first = (HotmSavedPlan) CollectionsKt.firstOrNull(plans);
        return first != null ? first.getId() : null;
    }

    private static HotmPresetPlanType resolveNormalizedPreset(HotmPresetPlanType preset, List<HotmSavedPlan> plans) {
        if (preset == HotmPresetPlanType.CUSTOM && plans.isEmpty()) {
            return HotmPresetPlanType.DWARVEN_COMMISSIONS;
        }
        return preset;
    }

    @SuppressWarnings("unchecked")
    private static Map cleanPresetOverrides(Map rawOverrides) {
        List<Pair<HotmPresetPlanType, HotmPlan>> retained = new ArrayList<>();
        Iterable<Entry> entries = (Iterable<Entry>) rawOverrides.entrySet();
        for (Entry entry : entries) {
            HotmPresetPlanType key = (HotmPresetPlanType) entry.getKey();
            HotmPlan value = (HotmPlan) entry.getValue();
            if (key == HotmPresetPlanType.CUSTOM) {
                continue;
            }
            HotmPlan sanitized = value.getHotmPlan();
            if (!Objects.equals(sanitized, key.getHotmPlan())) {
                retained.add(TuplesKt.to(key, sanitized));
            }
        }
        return MapsKt.toMap(retained);
    }

    private static HotmSavedPlan findPlanById(List plans, String targetId) {
        for (Object item : plans) {
            HotmSavedPlan plan = (HotmSavedPlan) item;
            if (Objects.equals(plan.getId(), targetId)) {
                return plan;
            }
        }
        return null;
    }

    private static HotmPlan resolveFallbackCustomPlan(HotmSavedPlan selectedPlan, HotmPlan defaultCustomPlan) {
        if (selectedPlan != null && selectedPlan.getPlan() != null) {
            return selectedPlan.getPlan();
        }
        return defaultCustomPlan.getHotmPlan();
    }

    private static String nextAvailableCustomId(List customPlans) {
        int index = 1;
        while (true) {
            String candidate = HotmPlannerConfig.resolveCustom(index);
            if (findPlanById(customPlans, candidate) == null) {
                return candidate;
            }
            index = HotmPlannerConfig.resolveCountAlt(index);
        }
    }

    private static String ensureNextCustomNameAvailable(List customPlans) {
        int index = 1;
        while (true) {
            String candidate = HotmPlannerConfig.resolveCustomPlan(index);
            if (!containsPlanName(customPlans, candidate)) {
                return candidate;
            }
            index = HotmPlannerConfig.resolveCountSecondary(index);
        }
    }

    private static boolean containsPlanName(List customPlans, String targetName) {
        for (Object item : customPlans) {
            HotmSavedPlan plan = (HotmSavedPlan) item;
            if (Objects.equals(plan.getName(), targetName)) {
                return true;
            }
        }
        return false;
    }

    private static String resolveCreatedPlanName(String rawName, String fallbackName) {
        if (rawName == null) {
            return fallbackName;
        }
        String trimmed = StringsKt.trim(rawName).toString();
        return trimmed.isEmpty() ? fallbackName : trimmed;
    }
}
