package zip.nebula.client.feature.slayer;

import dev.obliqa.ObliqaBootstrapGuard;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.phys.EntityHitResult;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.core.WolfSlayerCaveZones;
import zip.nebula.client.feature.slayer.core.WolfSlayerNavigation;
public final class RevenantSlayerSettingsFeature extends AbstractSlayerMacro implements FeatureBase {
   public static final RevenantSlayerSettingsFeature INSTANCE = new RevenantSlayerSettingsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory revenantSlayerSettingsCategory = ConfigManager.getOrCreateCategoryWithDefaults(SlayerModule.INSTANCE.getConfigManager(), "Revenant Slayer Settings", null, 2, null);
   public static final boolean enabled = true;
   public static final SlayerFootworkController footworkTookThe = new SlayerFootworkController(INSTANCE.getMacroName());
   public static final List items;
   public static final String[] stateTokens;
   public static final DropdownSetting returnRouteSelectorDelegate;
   public static final ToggleSetting dodgeTntSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(),
      false,
      "Dodge TNT",
      "Walks out of the Atoned Horror's TNT circles before the TNT lands, and keeps hitting it on the way (Tier V).",
      ((kotlin.jvm.functions.Function0) RevenantSlayerSettingsFeature::shouldSettingsReadySecondary),
      null,
      16,
      null
   );
   public static final ToggleSetting useSwordOfTheShreddedSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(),
      false,
      "Use Sword of the Shredded",
      "Automatically uses right click of the Sword of the Shredded during boss fight.",
      ((kotlin.jvm.functions.Function0) RevenantSlayerSettingsFeature::shouldSettingsReadyAlt),
      null,
      16,
      null
   );
   public static boolean active;
   public static final InputController.CpsClicker entry = new InputController.CpsClicker(4, 7);
   public static final MeleeCombatStrategy jump = new MeleeCombatStrategy(
      new MeleeCombatStrategy.MeleeWeaponSettings(2.0, ((kotlin.jvm.functions.Function0) RevenantSlayerSettingsFeature::shouldSettingsReady), ((kotlin.jvm.functions.Function0) RevenantSlayerSettingsFeature::isDisabled))
   );
   public static final BowWeaponHandler secondaryEntry = new BowWeaponHandler(
      new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null)
   );
   public static WitherImpactController witherImpactController = new WitherImpactController(null, 0, 3, null);
   public static final List ITEMS = CollectionsKt.listOf(SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-187, 66, -105), 10.0));

   public static final void updateFailedKill() {
      NebulaChatLogger.logText(INSTANCE.getMacroName(), "Failed to kill boss, retrying...");
   }

   @Override
   public List getSecondarySpawnPoints() {
      return ITEMS;
   }

   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      if (receive.getPacket() instanceof ClientboundLevelParticlesPacket) {
         ParticleType type = ((ClientboundLevelParticlesPacket)receive.getPacket()).getParticle().getType();
         boolean flag = Objects.equals(type, ParticleTypes.EXPLOSION) || Objects.equals(type, ParticleTypes.EXPLOSION_EMITTER);
         if (flag) {
            receive.cancel();
         }
      }
   }

   public final SlayerFootworkController getFootworkTookThe() {
      return footworkTookThe;
   }

   @Override
   public List getEventSubscribers() {
      return items;
   }

   @Override
   public void onFullPause() {
      super.onFullPause();
      WolfSlayerNavigation.INSTANCE.updatePosition();
   }

   public final boolean getDodgeTnt() {
      return (Boolean)dodgeTntSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Override
   public boolean isBossInAttackRange() {
      Zombie currentBossEntity = (Zombie)this.getCurrentBossEntity();
      boolean flag;
      if (currentBossEntity != null) {
         Zombie zombie = currentBossEntity;
         float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, zombie.position(), null, 2, null).getYaw();
         flag = !INSTANCE.shouldUseSupportItem(zombie)
            && INSTANCE.isWithinSlayerArena(zombie)
            && JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, yaw, 0.3, false, 0, 0.0, 0, null, 124, null);
      } else {
         flag = false;
      }

      return flag;
   }

   public static final boolean shouldSettingsReady() {
      return INSTANCE.isBossInAttackRange();
   }

   @Override
   public boolean prefersMeleeCombat() {
      return enabled;
   }

   public static final boolean shouldSettingsReadySecondary() {
      return INSTANCE.shouldSettingsReadyFallback();
   }

   @Override
   public CombatPreset getConfiguredReturnRoute() {
      return this.getReturnRouteSelector() == 0 ? null : SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel(stateTokens[this.getReturnRouteSelector()]);
   }

   @Override
   public double scoreSlayerCandidate(LivingEntity livingEntity, List list) {
      return this.resolveAmount((Zombie)livingEntity, list);
   }

   @Override
   public void onDisable() {
      super.onDisable();
      WolfSlayerNavigation.INSTANCE.updatePosition();
   }

   public static final boolean shouldSettingsReadyAlt() {
      return INSTANCE.shouldSettingsReadyFallback();
   }

   public final boolean getUseSwordOfTheShredded() {
      return (Boolean)useSwordOfTheShreddedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfb6750} ({@code Java_zip_nebula_client_lIIlIlIIIlIllllllIIIIlIlIIlIllIIIIIlIIllIIIIllIlIlIIlllIllllIlII__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIIlIlIIIlIllllllIIIIlIlIIlIllIIIIIlIIllIIIIllIlIlIIlllIllllIlII}
    * @jniSymbol {@code IlllllIllllIllIllIllIIIIlIlIIIlIIIIlIlIIIIlIIlllIlllIlIllIIIlIll}
    */
   @Override
   public native boolean shouldTriggerSlayerFailsafe();

   private int getReturnRouteSelector() {
      return ((Number)returnRouteSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   public static final void updateKilledBoss() {
      NebulaChatLogger.logText(INSTANCE.getMacroName(), "Killed boss?");
   }

   public double resolveAmount(Zombie zombie, List list) {
      return 0.0;
   }

   private boolean shouldSettingsReadyFallback() {
      return SlayerQuestTracker.INSTANCE.getRevenantHorror() != null && SlayerQuestTracker.INSTANCE.getRevenantHorror() != SlayerBossType.RevenantHorror;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return revenantSlayerSettingsCategory;
   }

   @Override
   public void resetSlayerBossState() {
      WolfSlayerNavigation.INSTANCE.updatePosition();
   }

   @Override
   public boolean isBossDirectlyAttackable() {
      return !this.isSettingsReady()
         || WolfSlayerCaveZones.INSTANCE.resolveSecondaryItems(MinecraftAccessor.getPlayer().getBoundingBox().inflate(2.0, 0.0, 2.0)) == null;
   }

   @Override
   public void tickSlayerBossCombat() {
      Zombie currentBossEntity = (Zombie)this.getCurrentBossEntity();
      if (currentBossEntity != null) {
         Zombie zombie = currentBossEntity;
         if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(zombie)) {
            boolean flag = this.isSettingsReady() && WolfSlayerNavigation.INSTANCE.canHandleLivingEntity(zombie);
            if (this.getUseSwordOfTheShredded()
               && !ActionLockRegistry.INSTANCE.isAnyLockActive()
               && SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem()).contains("OF_THE_SHREDDED")) {
               EntityHitResult entityHitResult = RaycastUtil.raycastEntityByRotationDefault(
                  RaycastUtil.INSTANCE,
                  MinecraftAccessor.getPlayer().getEyePosition(),
                  Rotation.COMPANION.getRotationSecondary(),
                  5.0,
                  null,
                  8,
                  null
               );
               if (Objects.equals(entityHitResult != null ? entityHitResult.getEntity() : null, zombie)
                  && !MinecraftAccessor.getPlayer().isUsingItem()
                  && entry.tickRightClick()) {
                  NebulaChatLogger.logText(this.getMacroName(), "Using Sword of the Shredded on boss");
               }
            }
            CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(zombie);
            CombatStrategy combatStrategy = switch (SlayerMainFeature.INSTANCE.getKillingBossWeaponType()) {
               case 0 -> (CombatStrategy)jump;
               case 1 -> (CombatStrategy)secondaryEntry;
               case 2 -> (CombatStrategy)witherImpactController;
               default -> throw new IllegalStateException("Invalid weapon type selected");
            };
            boolean fireVeilUsage = SlayerMainFeature.INSTANCE.getFireVeilUsage();
            boolean isBossInAttackRange = this.isBossInAttackRange();
            List secondarySpawnPoints = this.getSecondarySpawnPoints();
            RotationSettings rotationSettings = new RotationSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(), true);
            Runnable task = RevenantSlayerSettingsFeature::updateKilledBoss;
            Runnable task2 = RevenantSlayerSettingsFeature::updateFailedKill;
            FireVeilController.INSTANCE.updateFB(
               combatTarget,
               new FireVeilController.CombatSettings(combatStrategy, false, fireVeilUsage, flag, isBossInAttackRange, rotationSettings, secondarySpawnPoints, task, task2)
            );
         }
      }
   }

   public RevenantSlayerSettingsFeature() {
      super(Zombie.class);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(RevenantSlayerSettingsFeature.class, "returnRouteSelector", "getReturnRouteSelector()I", 0),
         new PropertyReference1Impl(RevenantSlayerSettingsFeature.class, "dodgeTnt", "getDodgeTnt()Z", 0),
         new PropertyReference1Impl(RevenantSlayerSettingsFeature.class, "useSwordOfTheShredded", "getUseSwordOfTheShredded()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      Collection eventSubscribers2 = INSTANCE.getEventSubscribers();
      Object[] objs = new Object[]{WolfSlayerCaveZones.INSTANCE, footworkTookThe};
      items = CollectionsKt.plus(eventSubscribers2, CollectionsKt.listOf(objs));
      String[] strs = new String[]{"Automatic", "Zombie (Graveyard)", "Zombie (Crypts)"};
      stateTokens = strs;
      returnRouteSelectorDelegate = SettingCategory.invokeWithDefaultsExtra(
         INSTANCE.getSettingCategory(),
         0,
         "Return Route",
         "Select the return route for the macro",
         stateTokens,
         ((kotlin.jvm.functions.Function0) RevenantSlayerSettingsFeature::shouldSettingsReadyExtra),
         null,
         32,
         null
      );
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfb6750}
    * JNI Export: {@code Java_zip_nebula_client_lIIlIlIIIlIllllllIIIIlIlIIlIllIIIIIlIIllIIIIllIlIlIIlllIllllIlII__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIIlIlIIIlIllllllIIIIlIlIIlIllIIIIIlIIllIIIIllIlIlIIlllIllllIlII}
    */
   private static native void $obliqa();

   public static final boolean isDisabled() {
      return false;
   }

   @Override
   public CombatPreset getDefaultSlayerRoute() {
      return active ? SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Zombie (Crypts)") : SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel("Zombie (Graveyard)");
   }

   @Override
   public boolean isValidSlayerMob(LivingEntity livingEntity) {
      return this.shouldActive((Zombie)livingEntity);
   }

   public boolean shouldActive(Zombie zombie) {
      boolean flag;
      if ((this.getReturnRouteSelector() != 0 || !active) && this.getReturnRouteSelector() != 2) {
         double value = MobHeadTextureUtil.resolveDistanceForEntityPrimary(zombie);
         flag = ((50.0 <= value) && (value <= 500.0));
      } else {
         flag = MobHeadTextureUtil.resolveDistanceForEntityPrimary(zombie) >= 2000.0 && zombie.getY() <= 62.0;
      }

      return flag;
   }

   public static final boolean shouldSettingsReadyExtra() {
      return INSTANCE.shouldSettingsReadyFallback();
   }

   public final boolean isSettingsReady() {
      return this.getDodgeTnt() && SlayerQuestTracker.INSTANCE.getCount() == 5 && this.getCurrentSlayerPhase() == AbstractSlayerMacro.Phase.FightBoss;
   }
}
