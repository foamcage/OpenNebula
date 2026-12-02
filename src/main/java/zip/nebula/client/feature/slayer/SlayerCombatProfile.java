package zip.nebula.client.feature.slayer;

import kotlin.jvm.internal.DefaultConstructorMarker;

public final class SlayerCombatProfile {
    private static final double[] DEFAULT_TIER_THRESHOLDS = new double[]{5.0, 25.0, 100.0, 500.0, 1500.0};
    private static final double[] VAMPIRE_TIER_THRESHOLDS = new double[]{10.0, 25.0, 60.0, 120.0, 150.0};

    public static final Companion COMPANION = new Companion(null);
    public static final SlayerCombatProfile INSTANCE = new SlayerCombatProfile(false, false, false, false, false, false, false, false, null, 511, null);
    public static final SlayerCombatProfile SVEN_PROFILE = new SlayerCombatProfile(false);
    public static final SlayerCombatProfile VAMPIRE_PROFILE = new SlayerCombatProfile(
        false, false, false, false, false, false, false, false, VAMPIRE_TIER_THRESHOLDS
    );

    public final boolean allowMovement;
    public final boolean allowAbilityUse;
    public final boolean allowStrafe;
    public final boolean allowJumpAttack;
    public final boolean allowWeaponSwap;
    public final boolean allowHealing;
    public final boolean allowWaterAvoidance;
    public final boolean allowKiting;
    public final double[] tierThresholds;

    public SlayerCombatProfile() {
        this(false, false, false, false, false, false, false, false, null, 511, null);
    }

    public SlayerCombatProfile(boolean allowWaterAvoidance) {
        this(false, false, false, false, false, false, allowWaterAvoidance, false, null, 447, null);
    }

    public SlayerCombatProfile(
        boolean allowMovement,
        boolean allowAbilityUse,
        boolean allowStrafe,
        boolean allowJumpAttack,
        boolean allowWeaponSwap,
        boolean allowHealing,
        boolean allowWaterAvoidance,
        boolean allowKiting,
        double[] tierThresholds
    ) {
        this.allowMovement = allowMovement;
        this.allowAbilityUse = allowAbilityUse;
        this.allowStrafe = allowStrafe;
        this.allowJumpAttack = allowJumpAttack;
        this.allowWeaponSwap = allowWeaponSwap;
        this.allowHealing = allowHealing;
        this.allowWaterAvoidance = allowWaterAvoidance;
        this.allowKiting = allowKiting;
        this.tierThresholds = tierThresholds;
    }

    public SlayerCombatProfile(
        boolean allowMovement,
        boolean allowAbilityUse,
        boolean allowStrafe,
        boolean allowJumpAttack,
        boolean allowWeaponSwap,
        boolean allowHealing,
        boolean allowWaterAvoidance,
        boolean allowKiting,
        double[] tierThresholds,
        int mask,
        DefaultConstructorMarker defaultMarker
    ) {
        this(
            (mask & 1) != 0 || allowMovement,
            (mask & 2) != 0 || allowAbilityUse,
            (mask & 4) != 0 || allowStrafe,
            (mask & 8) != 0 || allowJumpAttack,
            (mask & 16) != 0 || allowWeaponSwap,
            (mask & 32) != 0 || allowHealing,
            (mask & 64) != 0 || allowWaterAvoidance,
            (mask & 128) != 0 || allowKiting,
            (mask & 256) != 0 ? DEFAULT_TIER_THRESHOLDS.clone() : tierThresholds
        );
    }

    public static SlayerCombatProfile getINSTANCE() {
        return INSTANCE;
    }

    public static SlayerCombatProfile getSVEN_PROFILE() {
        return SVEN_PROFILE;
    }

    public static SlayerCombatProfile getVAMPIRE_PROFILE() {
        return VAMPIRE_PROFILE;
    }

    public boolean isAllowMovement() {
        return this.allowMovement;
    }

    public boolean isAllowAbilityUse() {
        return this.allowAbilityUse;
    }

    public boolean isAllowStrafe() {
        return this.allowStrafe;
    }

    public boolean isAllowJumpAttack() {
        return this.allowJumpAttack;
    }

    public boolean isAllowWeaponSwap() {
        return this.allowWeaponSwap;
    }

    public boolean isAllowHealing() {
        return this.allowHealing;
    }

    public boolean isAllowWaterAvoidance() {
        return this.allowWaterAvoidance;
    }

    public boolean isAllowKiting() {
        return this.allowKiting;
    }

    public double evaluateNativeThreshold(int tier, double baseXp) {
        if (tier < 1 || tier > this.tierThresholds.length) {
            return 0.0D;
        }
        return baseXp * this.tierThresholds[tier - 1];
    }

    public static final class Companion {
        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public SlayerCombatProfile getDefaultProfile() {
            return SlayerCombatProfile.getINSTANCE();
        }

        public SlayerCombatProfile getSvenProfile() {
            return SlayerCombatProfile.getSVEN_PROFILE();
        }

        public SlayerCombatProfile getVampireProfile() {
            return SlayerCombatProfile.getVAMPIRE_PROFILE();
        }
    }
}
