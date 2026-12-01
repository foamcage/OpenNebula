package zip.nebula.client.feature.slayer;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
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
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.slayer.core.RevenantBoss;
import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
public final class SvenSlayerSettingsFeature extends AbstractSlayerMacro implements FeatureBase {
   public static final SvenSlayerSettingsFeature INSTANCE = new SvenSlayerSettingsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory svenSlayerSettingsCategory = ConfigManager.getOrCreateCategoryWithDefaults(SlayerModule.INSTANCE.getConfigManager(), "Sven Slayer Settings", null, 2, null);
   public static final boolean enabled = true;
   public static final String[] stateTokens;
   public static final DropdownSetting returnRouteSelectorDelegate;
   public static final ToggleSetting killPuppiesSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(),
      false,
      "Kill Puppies",
      "Whether to kill the puppies in the boss fight. Not recommended as it slows down killing boss.",
      ((kotlin.jvm.functions.Function0) SvenSlayerSettingsFeature::shouldSettingsReadySecondary),
      null,
      16,
      null
   );
   public static CombatPreset entry;
   public static Wolf wolf;
   public static final List items;
   public static List entriesList = CollectionsKt.emptyList();
   public static final List secondaryItems;
   public static final MeleeCombatStrategy jump = new MeleeCombatStrategy(
      new MeleeCombatStrategy.MeleeWeaponSettings(2.0, ((kotlin.jvm.functions.Function0) SvenSlayerSettingsFeature::isDisabled))
   );
   public static final BowWeaponHandler secondaryEntry = new BowWeaponHandler(
      new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null)
   );
   public static WitherImpactController witherImpactController = new WitherImpactController(null, 0, 3, null);

   private boolean getKillPuppies() {
      return (Boolean)killPuppiesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Override
   public List getSecondarySpawnPoints() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB ? secondaryItems : CollectionsKt.emptyList();
   }

   @Override
   public List getPrimarySpawnPoints() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB ? items : CollectionsKt.emptyList();
   }

   @Override
   public boolean isBossInAttackRange() {
      Wolf currentBossEntity = (Wolf)this.getCurrentBossEntity();
      if (currentBossEntity == null) {
         return false;
      } else {
         Wolf wolf2 = currentBossEntity;
         float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, wolf2.position(), null, 2, null).getYaw();
         return (this.getCurrentSlayerPhase() == AbstractSlayerMacro.Phase.FightBoss || RevenantBoss.INSTANCE.isMinibossEntity(wolf2))
            && this.isWithinSlayerArena(wolf2)
            && JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, yaw, 0.3, false, 0, 0.0, 0, null, 124, null);
      }
   }

   public static final boolean isDisabled() {
      return false;
   }

   public static final void updateSlayerSettings() {
      FireVeilController.INSTANCE.stopTask();
      NebulaChatLogger.logText(INSTANCE.getMacroName(), "Failed to kill boss, retrying...");
   }

   @Override
   public boolean prefersMeleeCombat() {
      return enabled;
   }

   @Override
   public CombatPreset getConfiguredReturnRoute() {
      return this.getReturnRouteSelector() == 0 ? null : SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel(stateTokens[this.getReturnRouteSelector()]);
   }

   @Override
   public double scoreSlayerCandidate(LivingEntity livingEntity, List list) {
      return this.resolveAmount((Wolf)livingEntity, list);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf8c4c0} ({@code Java_zip_nebula_client_IIIlllIIlIIIlIlIIIlllIIIIllllIIlIllIIlIlIllIIlIllIIIlllllIIIIIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIlllIIlIIIlIlIIIlllIIIIllllIIlIllIIlIlIllIIlIllIIIlllllIIIIIll}
    * @jniSymbol {@code IlllllIllllIllIllIllIIIIlIlIIIlIIIIlIlIIIIlIIlllIlllIlIllIIIlIll}
    */
   @Override
   public native boolean shouldTriggerSlayerFailsafe();

   public static final void updateWolf(Wolf wolf2) {
      if (!wolf2.isBaby() && wolf == null) {
         FireVeilController.INSTANCE.stopTask();
         NebulaChatLogger.logText(INSTANCE.getMacroName(), "Killed boss?");
      } else {
         wolf = null;
      }
   }

   public static final boolean canHandleWolf(Wolf wolf2, Wolf wolf3) {
      return !Objects.equals(wolf3, wolf2) && wolf3.isBaby() && !MobHeadTextureUtil.matchesEntityPrimaryAlt(wolf3);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return svenSlayerSettingsCategory;
   }

   public static final boolean canHandleWolf(Wolf wolf2) {
      EntityHitResult entityHitResult = RaycastUtil.raycastEntityDefault(
         RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), wolf2.getEyePosition(), null, 4, null
      );
      return Objects.equals(entityHitResult != null ? entityHitResult.getEntity() : null, wolf2);
   }

   @Override
   public void resetSlayerBossState() {
      wolf = null;
   }

   @Override
   public boolean isBossDirectlyAttackable() {
      ArmorStand secondaryArmorStand = SlayerBossEntityTracker.INSTANCE.getSecondaryArmorStand();
      if (secondaryArmorStand != null) {
         Component customName = secondaryArmorStand.getCustomName();
         if (customName != null) {
            String text = customName.getString();
            if (text != null) {
               String str = text;
               return !str.contains("Calling the pups!")
                  && !str.contains("Protected");
            }
         }
      }

      return true;
   }

   @Override
   public void tickSlayerBossCombat() {
      Wolf currentBossEntity = (Wolf)this.getCurrentBossEntity();
      if (currentBossEntity != null) {
         Wolf wolf2 = currentBossEntity;
         if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(wolf2)) {
            if (!this.getKillPuppies()) {
               wolf = null;
               currentBossEntity = wolf2;
            } else {
               Wolf wolf3 = wolf;
               if (wolf3 != null && !MobHeadTextureUtil.matchesEntityPrimaryAlt(wolf3)) {
                  if (!JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, wolf3, false, false, false, null, 30, null)) {
                     wolf = null;
                     return;
                  }

                  currentBossEntity = wolf3;
               } else {
                  AABB bounds = wolf2.getBoundingBox().inflate(4.0);
                  Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                  Sequence sequence2 = SequencesKt.filter(
                     SequencesKt.filter(sequence, SvenSlayerSettingsFeature.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) wolf -> SvenSlayerSettingsFeature.canHandleWolf(wolf2, (Wolf) wolf))
                  );
                  Sequence sequence3 = SequencesKt.filter(sequence2, ((kotlin.jvm.functions.Function1) wolf -> SvenSlayerSettingsFeature.canHandleWolf((Wolf) wolf)));
                  Iterator it = sequence3.iterator();
                  if (!it.hasNext()) {
                     currentBossEntity = null;
                  } else {
                     Object obj = it.next();
                     if (!it.hasNext()) {
                        currentBossEntity = (Wolf)obj;
                     } else {
                        Wolf wolf4 = (Wolf)obj;
                        float amount = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, wolf4.getEyePosition(), null, 2, null)
                           .computeDistance(Rotation.COMPANION.getRotationSecondary());

                        do {
                           Object item = it.next();
                           Wolf wolf5 = (Wolf)item;
                           float amount2 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, wolf5.getEyePosition(), null, 2, null)
                              .computeDistance(Rotation.COMPANION.getRotationSecondary());
                           if (Float.compare(amount, amount2) < 0) {
                              obj = item;
                              amount = amount2;
                           }
                        } while (it.hasNext());

                        currentBossEntity = (Wolf)obj;
                     }
                  }

                  Wolf wolf6 = currentBossEntity;
                  wolf = wolf6;
                  currentBossEntity = wolf6;
                  if (wolf6 == null) {
                     currentBossEntity = wolf2;
                  }
               }
            }

            Wolf wolf7 = currentBossEntity;
            boolean isBossInAttackRange = this.isBossInAttackRange();

            CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(wolf7);
            CombatStrategy combatStrategy = switch (SlayerMainFeature.INSTANCE.getKillingBossWeaponType()) {
               case 0 -> (CombatStrategy)jump;
               case 1 -> (CombatStrategy)secondaryEntry;
               case 2 -> (CombatStrategy)witherImpactController;
               default -> throw new IllegalStateException("Invalid weapon type selected");
            };
            boolean fireVeilUsage = SlayerMainFeature.INSTANCE.getFireVeilUsage();
            List secondarySpawnPoints = this.getSecondarySpawnPoints();
            RotationSettings rotationSettings = new RotationSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(), true);
            PathfindingEngine.Settings settings = new PathfindingEngine.Settings(new WalkSettings(
                  null, false, isBossInAttackRange ? PathfindingEngine.SneakPolicy.ALWAYS : PathfindingEngine.SneakPolicy.DYNAMIC, false, false, false, null, null, false, 0.0, null, 2043, null
               ));
            Runnable task = () -> SvenSlayerSettingsFeature.updateWolf(wolf7);
            Runnable task2 = SvenSlayerSettingsFeature::updateSlayerSettings;
            FireVeilController.INSTANCE.updateFB(
               combatTarget,
               new FireVeilController.CombatSettings(combatStrategy, false, fireVeilUsage, isBossInAttackRange, rotationSettings, settings, secondarySpawnPoints, task, task2)
            );
         }
      }
   }

   private boolean shouldSettingsReady() {
      return SlayerQuestTracker.INSTANCE.getRevenantHorror() != null && SlayerQuestTracker.INSTANCE.getRevenantHorror() != SlayerBossType.SvenPackmaster;
   }

   public static final boolean shouldSettingsReadySecondary() {
      return INSTANCE.shouldSettingsReady();
   }

   public SvenSlayerSettingsFeature() {
      super(Wolf.class);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(SvenSlayerSettingsFeature.class, "returnRouteSelector", "getReturnRouteSelector()I", 0),
         new PropertyReference1Impl(SvenSlayerSettingsFeature.class, "killPuppies", "getKillPuppies()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      String[] strs = new String[]{"Automatic", "Wolf (Ruins)", "Wolf (Dark Oak)", "Wolf (Savanna)", "Wolf (Jungle)"};
      stateTokens = strs;
      returnRouteSelectorDelegate = SettingCategory.invokeWithDefaultsExtra(
         INSTANCE.getSettingCategory(), 0, "Return Route", "Select the return route for the macro", stateTokens, ((kotlin.jvm.functions.Function0) SvenSlayerSettingsFeature::shouldSettingsReadyAlt), null, 32, null
      );
      SpatialRegion[] spatialRegions = new SpatialRegion[]{
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-205, 90, 43), 15.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-227, 88, 28), 15.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-242, 88, 37), 15.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-275, 89, 73), 15.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-259, 89, 43), 10.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-270, 89, 50), 10.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-253, 88, 125), 15.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-234, 91, 125), 15.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-245, 93, 114), 4.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-206, 89, 114), 20.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-180, 81, 119), 40.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-171, 80, 64), 40.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-204, 89, 81), 4.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-245, 99, 85), 2.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-251, 97, 86), 2.0),
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-247, 108, 85), 2.0),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-266, 110, 125), new BlockPos(-200, 56, 154))
      };
      items = CollectionsKt.listOf(spatialRegions);
      SpatialRegion[] spatialRegions2 = new SpatialRegion[]{
         SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-244, 99, 84), 4.0),
         SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-266, 110, 125), new BlockPos(-200, 56, 154))
      };
      secondaryItems = CollectionsKt.listOf(spatialRegions2);
   }

   public double resolveAmount(Wolf wolf2, List list) {
      return -MobHeadTextureUtil.resolveDistanceForEntity(wolf2) / 5000.0;
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf8c4c0}
    * JNI Export: {@code Java_zip_nebula_client_IIIlllIIlIIIlIlIIIlllIIIIllllIIlIllIIlIlIllIIlIllIIIlllllIIIIIll__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIIlllIIlIIIlIlIIIlllIIIIllllIIlIllIIlIlIllIIlIllIIIlllllIIIIIll}
    */
   private static native void $obliqa();

   @Override
   public CombatPreset getDefaultSlayerRoute() {
      return entry;
   }

   public static final boolean shouldSettingsReadyAlt() {
      return INSTANCE.shouldSettingsReady();
   }

   private int getReturnRouteSelector() {
      return ((Number)returnRouteSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   @Override
   public boolean isValidSlayerMob(LivingEntity livingEntity) {
      return this.canHandleWolfSecondary((Wolf)livingEntity);
   }

   private boolean registerPosition(Vec3 vec2) {
      return RaycastUtil.raycastCombinedDefault(RaycastUtil.INSTANCE, vec2, vec2.add(0.0, -8.0, 0.0), 0.0, 0.0, null, false, false, null, 252, null)
            .getType()
         == Type.MISS;
   }

   public boolean canHandleWolfSecondary(Wolf wolf2) {
      if (!wolf2.isBaby()
         && !this.registerPosition(wolf2.position())
         && !this.registerPosition(PlayerSpatialUtil.offsetLeftDefault(wolf2.position(), 0.0, 1, null))
         && !this.registerPosition(PlayerSpatialUtil.offsetForwardDefault(wolf2.position(), 0.0, 1, null))
         && !this.registerPosition(PlayerSpatialUtil.offsetRightDefault(wolf2.position(), 0.0, 1, null))
         && !this.registerPosition(PlayerSpatialUtil.offsetBackwardDefault(wolf2.position(), 0.0, 1, null))
         && !(wolf2.getY() > 110.0)) {
         boolean flag;
         label60: {
            CombatPreset combatPreset = this.resolveActiveSlayerRoute();
            if (combatPreset != null) {
               Predicate additionalFilter = combatPreset.getAdditionalFilter();
               if (additionalFilter != null) {
                  flag = !additionalFilter.test(wolf2);
                  break label60;
               }
            }

            flag = false;
         }

         if (flag) {
            return false;
         } else {
            if (!(Math.abs(wolf2.getY() - MinecraftAccessor.getPlayer().getY()) < 16.0)) {
               EntityHitResult entityHitResult = RaycastUtil.raycastEntityDefault(
                  RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), wolf2.getEyePosition(), null, 4, null
               );
               if (!Objects.equals(entityHitResult != null ? entityHitResult.getEntity() : null, wolf2)) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public static final class ActionCallback implements Function1 {
      public static final SvenSlayerSettingsFeature.ActionCallback INSTANCE = new SvenSlayerSettingsFeature.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof Wolf;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }
}
