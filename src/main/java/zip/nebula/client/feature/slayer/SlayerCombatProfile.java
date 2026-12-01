package zip.nebula.client.feature.slayer;

import dev.obliqa.ObliqaBootstrapGuard;
import kotlin.jvm.internal.DefaultConstructorMarker;

public final class SlayerCombatProfile {
   public static final SlayerCombatProfile.Companion COMPANION = new SlayerCombatProfile.Companion(null);
   public final boolean allowMovement;
   public final boolean allowAbilityUse;
   public final boolean allowStrafe;
   public final boolean allowJumpAttack;
   public final boolean allowWeaponSwap;
   public final boolean allowHealing;
   public final boolean allowWaterAvoidance;
   public final boolean allowKiting;
   public final double[] tierThresholds;
   public static final SlayerCombatProfile INSTANCE = new SlayerCombatProfile(false, false, false, false, false, false, false, false, null, 511, null);
   public static final SlayerCombatProfile SVEN_PROFILE = new SlayerCombatProfile(false);
   public static final SlayerCombatProfile VAMPIRE_PROFILE;

   public final boolean isAllowAbilityUse() {
      return this.allowAbilityUse;
   }

   public final boolean isAllowHealing() {
      return this.allowHealing;
   }

   public static final SlayerCombatProfile getINSTANCE() {
      return INSTANCE;
   }

   public final boolean isAllowWeaponSwap() {
      return this.allowWeaponSwap;
   }

   public SlayerCombatProfile() {
      this(false, false, false, false, false, false, false, false, null, 511, null);
   }

   public SlayerCombatProfile(boolean allowMovement2, boolean allowAbilityUse2, boolean allowStrafe2, boolean allowJumpAttack2, boolean allowWeaponSwap2, boolean allowHealing2, boolean allowWaterAvoidance2, boolean allowKiting2, double[] tierThresholds2) {
      this.allowMovement = allowMovement2;
      this.allowAbilityUse = allowAbilityUse2;
      this.allowStrafe = allowStrafe2;
      this.allowJumpAttack = allowJumpAttack2;
      this.allowWeaponSwap = allowWeaponSwap2;
      this.allowHealing = allowHealing2;
      this.allowWaterAvoidance = allowWaterAvoidance2;
      this.allowKiting = allowKiting2;
      this.tierThresholds = tierThresholds2;
   }

   public SlayerCombatProfile(
      boolean flag,
      boolean flag2,
      boolean flag3,
      boolean flag4,
      boolean flag5,
      boolean flag6,
      boolean flag7,
      boolean flag8,
      double[] doubleVals,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      if ((idx & 2) != 0) {
         flag2 = true;
      }

      if ((idx & 4) != 0) {
         flag3 = true;
      }

      if ((idx & 8) != 0) {
         flag4 = true;
      }

      if ((idx & 16) != 0) {
         flag5 = true;
      }

      if ((idx & 32) != 0) {
         flag6 = true;
      }

      if ((idx & 64) != 0) {
         flag7 = true;
      }

      if ((idx & 128) != 0) {
         flag8 = true;
      }

      if ((idx & 256) != 0) {
         double[] doubleVals2 = new double[]{5.0, 25.0, 100.0, 500.0, 1500.0};
         doubleVals = doubleVals2;
      }

      this(flag, flag2, flag3, flag4, flag5, flag6, flag7, flag8, doubleVals);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      double[] doubleVals = new double[]{10.0, 25.0, 60.0, 120.0, 150.0};
      VAMPIRE_PROFILE = new SlayerCombatProfile(false, false, false, false, false, false, false, false, doubleVals);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf8a1d0}
    * JNI Export: {@code Java_zip_nebula_client_IIIlIlIlIlIIlllllllIIIlIlIIIIIIllIllIlllIIIllIIllllIIllIllIllIll__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIIlIlIlIlIIlllllllIIIlIlIIIIIIllIllIlllIIIllIIllllIIllIllIllIll}
    */
   private static native void $obliqa();

   public final boolean isAllowWaterAvoidance() {
      return this.allowWaterAvoidance;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf8a1d0} ({@code Java_zip_nebula_client_IIIlIlIlIlIIlllllllIIIlIlIIIIIIllIllIlllIIIllIIllllIIllIllIllIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIlIlIlIlIIlllllllIIIlIlIIIIIIllIllIlllIIIllIIllllIIllIllIllIll}
    * @jniSymbol {@code lIIllIllIllIIIIlllIIllIIIlllIIIIIllIIIIIlIIllIlIIllIIIlIIIIlIIII}
    */
   public final native double evaluateNativeThreshold(int idx, double doubleVal);

   public final boolean isAllowJumpAttack() {
      return this.allowJumpAttack;
   }

   public final boolean isAllowMovement() {
      return this.allowMovement;
   }

   public static final SlayerCombatProfile getVAMPIRE_PROFILE() {
      return VAMPIRE_PROFILE;
   }

   public final boolean isAllowKiting() {
      return this.allowKiting;
   }

   public final boolean isAllowStrafe() {
      return this.allowStrafe;
   }

   public static final SlayerCombatProfile getSVEN_PROFILE() {
      return SVEN_PROFILE;
   }

   public static final class Companion {
      public final SlayerCombatProfile getDefaultProfile() {
         return SlayerCombatProfile.getINSTANCE();
      }

      public final SlayerCombatProfile getVampireProfile() {
         return SlayerCombatProfile.getVAMPIRE_PROFILE();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }

      public final SlayerCombatProfile getSvenProfile() {
         return SlayerCombatProfile.getSVEN_PROFILE();
      }
   }

   public SlayerCombatProfile(boolean flag) {
      this(false, false, false, false, false, false, flag, false, (double[]) null, 447, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
