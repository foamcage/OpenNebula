package zip.nebula.client.feature.slayer;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.ClientWorldEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.rift.navigation.RiftDropSellerTask;
import zip.nebula.client.feature.rift.vampire.VampireSlayerAutoImpelFeature;
import zip.nebula.client.feature.rift.vampire.VampireSlayerFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.area.SkyblockRealm;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.entity.SkullTextureResolver;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.slayer.bloodfiend.BloodfiendIchorTracker;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerHazardDistanceMap;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.hud.BloodEffigyTracker;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
public final class BloodfiendSlayerFeature extends AbstractSlayerMacro {
   public static final BloodfiendSlayerFeature INSTANCE = new BloodfiendSlayerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final Color color = new Color(255, 220, 60, 180);
   public static final Color secondaryColor = new Color(255, 70, 70, 180);
   public static final SettingCategory settingGroup = SlayerModule.INSTANCE
      .getConfigManager()
      .getOrCreateCategory("Bloodfiend Slayer Settings", ((kotlin.jvm.functions.Function0) BloodfiendSlayerFeature::shouldSlayerReady));
   public static final BannerSetting tierUnreliableSetting = FeatureBase.decoratorSettingWithDefaults(
      INSTANCE,
      "Tier V is unreliable",
      "Because of a Hypixel issue, tier V bosses can spawn Ichors that can't be broken. The macro can't clear those, so tier V fights may fail or end in a death. Run tier IV or lower for reliable runs.",
      BannerSetting.BannerLevel.WARNING,
      null,
      ((kotlin.jvm.functions.Function0) BloodfiendSlayerFeature::shouldSlayerReadyAlt),
      null,
      40,
      null
   );
   public static final boolean enabled = true;
   public static final Role requiredRole = Role.Beta;
   public static final SkyblockRealm overworld = SkyblockRealm.RIFT;
   public static final Void empty = null;
   public static final Void secondaryEmpty = null;
   public static final boolean secondaryEnabled = false;
   public static final boolean altEnabled = false;
   public static final AreaRequirement entry = new AreaRequirement("Stillgore Ch\u00e2teau mainland", ((kotlin.jvm.functions.Function0) () -> BloodfiendSlayerFeature.canHandleBloodfiendSlayer((BloodfiendSlayerFeature)(INSTANCE))));
   public static final BloodfiendOublietteTravel bloodfiendOublietteTravel = new BloodfiendOublietteTravel(((kotlin.jvm.functions.Function0) () -> BloodfiendSlayerFeature.canHandleBloodfiendSlayer((BloodfiendSlayerFeature)(INSTANCE))));
   public static final MeleeCombatStrategy jump = new MeleeCombatStrategy(
      new MeleeCombatStrategy.MeleeWeaponSettings(2.0, ((kotlin.jvm.functions.Function0) BloodfiendSlayerFeature::isDisabled), ((kotlin.jvm.functions.Function0) BloodfiendSlayerFeature::isDisabledSecondary))
   );
   public static final RiftDropSellerTask.Settings secondaryEntry = new RiftDropSellerTask.Settings(((kotlin.jvm.functions.Function1) str -> BloodfiendSlayerFeature.resolveText((java.lang.String) str)));
   public static final BloodfiendIchorTracker bloodfiendIchorTracker = new BloodfiendIchorTracker();
   public static final Function1 handler = ((kotlin.jvm.functions.Function1) (_a0) -> ((BloodfiendIchorTracker)(bloodfiendIchorTracker)).resolveLivingEntity(((Vec3) _a0)));
   public static final ArrayList entriesList = new ArrayList(3);
   public static final Comparator comparator;
   public static final ArrayList secondaryEntriesList = new ArrayList(8);
   public static final ArrayList altEntriesList = new ArrayList();
   public static final Direction[] directionArray;
   public static final BlockPos[] blockPosArray = new BlockPos[3];
   public static final double[] amountArray = new double[3];
   public static final MutableBlockPos scratchPos = new MutableBlockPos();
   public static final HashMap entriesMap = new HashMap();
   public static final SlayerHazardDistanceMap slayerHazardDistance = new SlayerHazardDistanceMap(0, 1, null);
   public static RotationHandle altEntry;
   public static Vec3 position;
   public static boolean active;
   public static Vec3 secondaryPosition;
   public static Vec3 altPosition;
   public static Vec3 fallbackPosition;
   public static int count = -1;
   public static final ArrayList fallbackEntriesList = new ArrayList();
   public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
   public static VecPathTarget fallbackEntry;
   public static LivingEntity livingEntity;
   public static int secondaryCount;
   public static boolean secondaryActive;
   public static final HashMap secondaryEntriesMap = new HashMap();
   public static final PathfindingEngine.Settings extraEntry;
   public static AimSettings auxEntry = new AimSettings(0.0, false, false, null, null, null, 63, null);
   public static AimSettings extendedEntry = new AimSettings(auxEntry.getDurationModifier() * 0.25);
   public static FireVeilController.CombatSettings deferredEntry = new FireVeilController.CombatSettings(
      jump,
      false,
      false,
      false,
      false,
      false,
      false,
      new RotationSettings(true),
      new PathfindingEngine.Settings(new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, null, 2031, null)),
      null,
      ((Runnable) BloodfiendSlayerFeature::updateBloodfiendSlayerSecondary),
      null,
      ((Runnable) BloodfiendSlayerFeature::updateBloodfiendSlayerFallback),
      ((Runnable) BloodfiendSlayerFeature::updateBloodfiendSlayerAuxiliary),
      null,
      null,
      null,
      117374,
      null
   );
   public static FireVeilController.CombatSettings pendingEntry = FireVeilController.CombatSettings.copyWithDefaults(
      deferredEntry, null, false, false, false, false, true, false, null, null, null, null, null, null, null, null, null, null, 131039, null
   );

   @Subscribe
   private void onLeave(ClientWorldEvent.Leave leave) {
      leave.cancel();
   }

   public static final Unit resolveText(String str) {
      NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), str);
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      return Unit.INSTANCE;
   }

   public static final Unit resolveFallbackEntry(String str) {
      fallbackEntry = SpatialTargetFactory.fromVec3(MinecraftAccessor.getPlayer().position());
      NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "No safe path away from the void. Waiting for the boss.");
      return Unit.INSTANCE;
   }

   public static final boolean shouldSlayerReady() {
      return INSTANCE.hasRequiredRole();
   }

   private boolean shouldFallbackEntry(VampireSlayerAutoImpelFeature.Snapshot snapshot) {
      if (fallbackEntry == null) {
         return false;
      } else {
         VecPathTarget vecPathTarget = fallbackEntry;
         LivingEntity boss = snapshot.getBoss();
         if (boss == null || !this.canHandleEntry(snapshot, boss) && JumpTrajectorySimulator.INSTANCE.isEntity(boss)) {
            this.updateBloodfiendSlayerExtra();
            this.updateAltEntry();
            InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
            if (MinecraftAccessor.getPlayer().position().distanceToSqr(vecPathTarget.getTargetPosition()) <= 0.04) {
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               InputController.INSTANCE.releaseMovementKeys();
               LivingEntity livingEntity2 = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
               if ((livingEntity2 != null) && (!MobHeadTextureUtil.matchesEntityAlt(livingEntity2))) {
                  SlayerBossEntityTracker.INSTANCE.updateLivingEntity();
               }
            } else {
               PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, vecPathTarget, null, extraEntry, null, 10, null);
            }

            return true;
         } else {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            fallbackEntry = null;
            return false;
         }
      }
   }

   private double findAmount(double doubleVal, double doubleVal2, double doubleVal3) {
      double value = 0.0;

      for (Vec3 vec2 : ((Iterable<Vec3>)(entriesList))) {
         double distSq = vec2.distanceToSqr(doubleVal, doubleVal2, doubleVal3);
         if (distSq <= 16.0) {
            value = Math.max(value, distSq);
         }
      }

      return value;
   }

   private boolean shouldSlayerReadySecondary() {
      if (this.shouldSlayerReadyDeferred()) {
         return true;
      } else {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Select a Rift weapon in the Slayer mob and boss weapon slots.");
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
         return false;
      }
   }

   private void updateBloodfiendSlayer() {
      CombatTarget fb = FireVeilController.INSTANCE.getFB();
      if (fb != null) {
         LivingEntity targetEntity = fb.getTargetEntity();
         if (targetEntity != null) {
            LivingEntity livingEntity2 = targetEntity;
            if (CollectionsKt.contains(VampireSlayerAutoImpelFeature.INSTANCE.getSnapshot().getClotgoyles(), livingEntity2) && !secondaryEntriesMap.containsKey(livingEntity2)) {
               Map map = secondaryEntriesMap;
               CooldownTimer cooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
               map.put(livingEntity2, cooldownTimer);
               NebulaChatLogger.logText(this.getMacroName(), "Can't reach Clotgoyle, ignoring it until it can be hit again");
               return;
            }

            return;
         }
      }
   }

   public static void invokeWithDefaults(BloodfiendSlayerFeature bloodfiendSlayerFeature, LivingEntity livingEntity2, boolean flag, boolean flag2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag2 = flag;
      }

      bloodfiendSlayerFeature.updateLivingEntity(livingEntity2, flag, flag2);
   }

   private void updateSecondaryPosition(VampireSlayerAutoImpelFeature.Snapshot snapshot) {
      Vec3 stonewrathLandingArea = snapshot.getStonewrathLandingArea();
      if (stonewrathLandingArea == null) {
         if ((secondaryPosition == null || MinecraftAccessor.getPlayer().tickCount % 5 == 0) && (this.shouldSlayerReadyExtended() || secondaryPosition == null)) {
            secondaryPosition = this.resolvePosition();
         }
      } else if (altPosition == null) {
         altPosition = stonewrathLandingArea;
         this.updatePosition();
         Vec3 vec2 = MinecraftAccessor.getPlayer().position();
         Vec3 vec3;
         if (this.canHandleAmount(vec2.x, vec2.z, stonewrathLandingArea, 6.0)) {
            vec3 = vec2;
         } else {
            label77: {
               Vec3 entry2 = bloodfiendIchorTracker.getEntry();
               BlockPos pos = this.resolveBlockPos(stonewrathLandingArea, 6.0, entry2);
               if (pos == null) {
                  pos = entry2 != null ? invokeWithDefaultsAlt(this, stonewrathLandingArea, 6.0, null, 4, null) : null;
               }

               BlockPos pos2 = pos;
               if (pos2 != null) {
                  vec3 = WorldUtils.topCenterOf(pos2);
                  if (vec3 != null) {
                     vec3 = MobHeadTextureUtil.transformVec(vec3);
                     break label77;
                  }
               }

               vec3 = null;
            }
         }

         secondaryPosition = vec3;
         if (secondaryPosition == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "No safe path out of Stonewrath.");
         }
      }

      if (secondaryPosition != null) {
         Vec3 vec4 = secondaryPosition;
         INSTANCE.computeDistance(vec4, stonewrathLandingArea == null ? 0.1 : 0.2);
      }
   }

   public static BlockPos invokeWithDefaultsAlt(BloodfiendSlayerFeature bloodfiendSlayerFeature, Vec3 vec2, double doubleVal, Vec3 vec3, int idx, Object obj) {
      if ((idx & 4) != 0) {
         vec3 = null;
      }

      return bloodfiendSlayerFeature.resolveBlockPos(vec2, doubleVal, vec3);
   }

   @Override
   public void onFullPause() {
      VampireSlayerAutoImpelFeature.INSTANCE.updateAutoImpelLocal();
      VampireSlayerFeature.INSTANCE.updateVampireSlayerSafe();
      this.resetSlayerBossState();
      this.clearState();
      super.onFullPause();
   }

   public static final boolean shouldSlayerReadyAlt() {
      return INSTANCE.shouldSlayerReadyFallback();
   }

   @Override
   public MacroTravelTask createReturnRoute() {
      return this.getBloodfiendOublietteTravel();
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return entry;
   }

   @Override
   public boolean isBossInAttackRange() {
      return secondaryEnabled;
   }

   private void clearState() {
      bloodfiendIchorTracker.clearState();
      entriesList.clear();
      secondaryEntriesMap.clear();
   }

   @Override
   public void scanSlayerEntities() {
      if (this.shouldSlayerReadyExtra()) {
         super.scanSlayerEntities();
      }
   }

   @Subscribe
   private void onEntityAttack(PlayerInteractionEvent.EntityAttack entityAttack) {
      this.clearState();
   }

   private Vec3 findSecondaryEntries(Vec3 vec2) {
      secondaryEntriesList.clear();
      int idx = 1;

      for (int i = 1 << entriesList.size(); idx < i; idx++) {
         double value = 0.0;
         double value2 = 0.0;
         double value3 = 0.0;
         int index = 0;
         int index2 = 0;

         for (int j = entriesList.size(); index2 < j; index2++) {
            if ((idx & 1 << index2) != 0) {
               Vec3 vec3 = (Vec3)entriesList.get(index2);
               value += vec3.x;
               value2 += vec3.y;
               value3 += vec3.z;
               index++;
            }
         }

         secondaryEntriesList.add(new Vec3(value / (double)index, value2 / (double)index, value3 / (double)index));
      }

      if (entriesList.size() == 3) {
         Vec3 vec4 = (Vec3)entriesList.get(0);
         Vec3 vec5 = (Vec3)entriesList.get(1);
         Vec3 vec6 = (Vec3)entriesList.get(2);
         double value4 = vec5.x - vec4.x;
         double value5 = vec5.z - vec4.z;
         double value6 = vec6.x - vec4.x;
         double value7 = vec6.z - vec4.z;
         double value8 = 2.0 * (value4 * value7 - value5 * value6);
         if (Math.abs(value8) > 1.0E-6) {
            double value9 = value4 * value4 + value5 * value5;
            double value10 = value6 * value6 + value7 * value7;
            secondaryEntriesList.add(
               new Vec3(
                  vec4.x + (value7 * value9 - value5 * value10) / value8, (vec4.y + vec5.y + vec6.y) / 3.0, vec4.z + (value4 * value10 - value6 * value9) / value8
               )
            );
         }
      }

      altEntriesList.clear();
      MutableBlockPos mutableBlockPos = new MutableBlockPos();
      ClientLevel level = MinecraftAccessor.getLevel();

      for (Vec3 vec7 : ((Iterable<Vec3>)(secondaryEntriesList))) {
         if (this.findCount(vec7.x, vec7.y, vec7.z) != 0) {
            int index3 = (int)Math.floor(vec7.y + 0.5);
            int index4 = (int)Math.floor(vec7.y - 2.0);
            for (; index3 >= index4; index3--) {
                  mutableBlockPos.set((int)Math.floor(vec7.x), index3, (int)Math.floor(vec7.z));
                  VoxelShape collisionShape = level.getBlockState(mutableBlockPos).getCollisionShape(level, mutableBlockPos);
                  if (!collisionShape.isEmpty()) {
                     double value11 = (double)index3 + collisionShape.max(Axis.Y);
                     if (this.findCount(vec7.x, value11, vec7.z) != 0
                        && !this.matchesBlockPos(mutableBlockPos, 1)
                        && level.noCollision(
                           MinecraftAccessor.getPlayer(),
                           new AABB(vec7.x - 0.3, value11 + 0.07, vec7.z - 0.3, vec7.x + 0.3, value11 + 1.8, vec7.z + 0.3)
                        )) {
                        altEntriesList.add(new Vec3(vec7.x, value11, vec7.z));
                     }
                  }

                              }
         }
      }

      List list = altEntriesList;
      Comparator effigyDistanceComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Vec3 cmpVec2 = (Vec3)_cmpB1;
         Comparable cmpComparable = BloodfiendSlayerFeature.resolveCount(BloodfiendSlayerFeature.INSTANCE, cmpVec2.x, cmpVec2.y, cmpVec2.z);
         cmpVec2 = (Vec3)_cmpA1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, BloodfiendSlayerFeature.resolveCount(BloodfiendSlayerFeature.INSTANCE, cmpVec2.x, cmpVec2.y, cmpVec2.z));
      });
      effigyDistanceComparator = new BloodfiendSlayerFeature.SecondaryEntryComparator(effigyDistanceComparator);
      CollectionsKt.sortWith(list, new BloodfiendSlayerFeature.AltEntryComparator(effigyDistanceComparator, vec2));
      Vec3 snappedStartPos = PathGeometryHelper.INSTANCE.getSnappedStartPos();

      for (Vec3 vec8 : ((Iterable<Vec3>)(altEntriesList))) {
         if (vec2.distanceToSqr(vec8) <= 0.01
            || PathfindingEngine.resolveWalkRoute(
                  PathfindingEngine.INSTANCE, snappedStartPos, vec8, DurationKt.toDuration(25, DurationUnit.MILLISECONDS), null, null, false, false, 88, null
               )
               != null) {
            return vec8;
         }
      }

      return null;
   }

   @Override
   public boolean prefersMeleeCombat() {
      return enabled;
   }

   private void updateLivingEntity(LivingEntity livingEntity2, boolean flag, boolean flag2) {
      Entity rootVehicle = livingEntity2.getRootVehicle();
      Vec3 vec2 = rootVehicle instanceof Bat ? rootVehicle.position() : livingEntity2.getEyePosition();
      Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec2, null, 2, null);
      altEntry = RotationController.invokeWithDefaults(
         RotationController.INSTANCE,
         new ViewAim(flag ? new Rotation(rotation.getYaw(), RangesKt.coerceIn(rotation.getPitch(), -10.0F, 10.0F)) : rotation, 1.5F),
         flag2 ? extendedEntry : auxEntry,
         false,
         4,
         null
      );
   }

   private boolean canHandleEntry(VampireSlayerAutoImpelFeature.Snapshot snapshot, LivingEntity livingEntity2) {
      return snapshot.isInSpectral() || snapshot.isInStonewrath() || livingEntity2.getRootVehicle() instanceof Bat;
   }

   public Void getSecondaryEmpty() {
      return secondaryEmpty;
   }

   public static final void updateBloodfiendSlayerSecondary() {
      CombatTarget fb = FireVeilController.INSTANCE.getFB();
      if (fb != null) {
         LivingEntity targetEntity = fb.getTargetEntity();
         if (targetEntity != null) {
            LivingEntity livingEntity2 = targetEntity;
            new PlayerInteractionEvent.FallbackEntityAttack(livingEntity2).postEvent();
            INSTANCE.updateLivingEntitySecondary(livingEntity2);
         }
      }
   }

   public static final boolean isDisabled() {
      return false;
   }

   public static final boolean canHandleBloodfiendSlayer(BloodfiendSlayerFeature bloodfiendSlayerFeature) {
      return bloodfiendSlayerFeature.shouldSlayerReadyAuxiliary();
   }

   public static final Comparable resolveComparable(Vec3 vec2) {
      return vec2.y;
   }

   public BloodfiendOublietteTravel getBloodfiendOublietteTravel() {
      return bloodfiendOublietteTravel;
   }

   @Override
   public CombatPreset getConfiguredReturnRoute() {
      this.getSecondaryEmpty();
      return null;
   }

   @Override
   public double scoreSlayerCandidate(LivingEntity livingEntity2, List list) {
      return SlayerQuestTracker.INSTANCE.getCountSecondary() < 80 ? 0.0 : slayerHazardDistance.resolveAmount(livingEntity2.position());
   }

   private void updateLivingEntity(LivingEntity livingEntity2, FireVeilController.CombatSettings combatSettings) {
      Integer intVal = VampireSlayerFeature.INSTANCE.resolveLivingEntity(livingEntity2);
      int idx = intVal != null ? intVal : SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1;
      if (!HotbarSlotStack.INSTANCE.isCount(idx, "slayer-killingbossweapon")) {
         HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "slayer-killingbossweapon", null, 4, null);
      }

      FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(livingEntity2), combatSettings);
   }

   @Override
   public void onDisable() {
      VampireSlayerAutoImpelFeature.INSTANCE.updateAutoImpelLocal();
      VampireSlayerFeature.INSTANCE.updateVampireSlayerSafe();
      this.resetSlayerBossState();
      this.clearState();
      super.onDisable();
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa6180} ({@code Java_zip_nebula_client_IllIIllIlllllllIlIlIIIIllIlIlIllIlllIIlIlIlIIIIIlllIIIIIlIlIllll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIIllIlllllllIlIlIIIIllIlIlIllIlllIIlIlIlIIIIIlllIIIIIlIlIllll}
    * @jniSymbol {@code IlllllIllllIllIllIllIIIIlIlIIIlIIIIlIlIIIIlIIlllIlllIlIllIIIlIll}
    */
   @Override
   public native boolean shouldTriggerSlayerFailsafe();

   @Override
   public SkyblockRealm getSlayerDimension() {
      return overworld;
   }

   private void updateAltEntry() {
      if (altEntry != null) {
         altEntry.processTarget();
      }

      altEntry = null;
   }

   private void updateBloodfiendSlayerAlt() {
      double value = SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue();
      if (auxEntry.getDurationModifier() != value) {
         auxEntry = new AimSettings(value);
         extendedEntry = new AimSettings(value * 0.25);
         deferredEntry = FireVeilController.CombatSettings.copyWithDefaults(
            deferredEntry,
            null,
            false,
            false,
            false,
            false,
            false,
            false,
            new RotationSettings(value, true),
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            130943,
            null
         );
         pendingEntry = FireVeilController.CombatSettings.copyWithDefaults(
            deferredEntry, null, false, false, false, false, true, false, null, null, null, null, null, null, null, null, null, null, 131039, null
         );
      }
   }

   public static final Unit resolvePosition(Vec3 vec2, String str) {
      if (Objects.equals(position, vec2)) {
         active = true;
         NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "No safe path to Bloodfiend mechanic.");
      }

      return Unit.INSTANCE;
   }

   public static final Comparable resolveComparableSecondary(Vec3 vec2) {
      return vec2.x;
   }

   private LivingEntity resolveSecondaryEntries(VampireSlayerAutoImpelFeature.Snapshot snapshot) {
      secondaryEntriesMap.keySet().retainAll(snapshot.getClotgoyles());
      LivingEntity livingEntity2 = null;
      double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
      boolean flag = false;

      for (RemotePlayer remotePlayer : ((Iterable<RemotePlayer>)(snapshot.getClotgoyles()))) {
         if (this.getEntityScoreCache().getIfPresent(remotePlayer) == null) {
            CooldownTimer cooldownTimer = (CooldownTimer)secondaryEntriesMap.get(remotePlayer);
            if (cooldownTimer != null) {
               if (flag || !CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
                  continue;
               }

               flag = true;
               if (!this.canHandleLivingEntity(remotePlayer)) {
                  cooldownTimer.reset();
                  continue;
               }

               secondaryEntriesMap.remove(remotePlayer);
               NebulaChatLogger.logText(this.getMacroName(), "Clotgoyle is reachable again");
            }

            double distSq = MinecraftAccessor.getPlayer().distanceToSqr(remotePlayer);
            if (distSq < POSITIVE_INFINITY) {
               POSITIVE_INFINITY = distSq;
               livingEntity2 = remotePlayer;
            }
         }
      }

      return livingEntity2;
   }

   public static final int resolveCount(BloodfiendSlayerFeature bloodfiendSlayerFeature, double doubleVal, double doubleVal2, double doubleVal3) {
      return bloodfiendSlayerFeature.findCount(doubleVal, doubleVal2, doubleVal3);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      VampireSlayerAutoImpelFeature.INSTANCE.updateAutoImpelLocal();
      VampireSlayerFeature.INSTANCE.updateVampireSlayerSafe();
      this.clearState();
      this.clearStateSecondary();
      BloodEffigyTracker.INSTANCE.clearState();
   }

   private void updateSecondaryActive(LivingEntity livingEntity2, boolean flag) {
      if (!secondaryActive) {
         secondaryActive = true;
         String macroName2 = this.getMacroName();
         double value = MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity2);
         float health = livingEntity2.getHealth();
         NebulaChatLogger.logText(macroName2, "Boss is at " + health + "/" + value + " health, finishing it before other mechanics");
      }

      bloodfiendIchorTracker.updateEnabled();
      this.updatePosition();
      this.updateAltEntry();
      if (!flag) {
         this.updateLivingEntity(livingEntity2, deferredEntry);
      }
   }

   public static final void updateBloodfiendSlayerFallback() {
      CombatTarget fb = FireVeilController.INSTANCE.getFB();
      if (fb != null) {
         LivingEntity targetEntity = fb.getTargetEntity();
         if (targetEntity != null) {
            LivingEntity livingEntity2 = targetEntity;
            INSTANCE.updateLivingEntity(livingEntity2);
         }
      }

      INSTANCE.updateBloodfiendSlayer();
      livingEntity = null;
      FireVeilController.INSTANCE.stopIfRunning();
   }

   private BlockPos resolveBlockPos(Vec3 vec2, double doubleVal, Vec3 vec3) {
      Vec3 vec4 = vec3;
      if (vec3 == null) {
         vec4 = MinecraftAccessor.getPlayer().position();
      }

      Vec3 vec5 = vec4;
      BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
      KotlinReflectBridge.ArraysKt_fill$default(blockPosArray, null, 0, 0, 6, null);
      KotlinReflectBridge.ArraysKt_fill$default_5(amountArray, Double.POSITIVE_INFINITY, 0, 0, 6, null);
      MutableBlockPos mutableBlockPos = new MutableBlockPos();

      for (int i = -8; i < 9; i++) {
         for (int j = -8; j < 9; j++) {
            double value = (double)(pos.getX() + i) + 0.5;
            double value2 = (double)(pos.getZ() + j) + 0.5;
            if (this.canHandleAmount(value, value2, vec2, doubleVal)) {
               for (int k = -2; k < 3; k++) {
                  mutableBlockPos.set(pos.getX() + i, pos.getY() + k - 1, pos.getZ() + j);
                  double distSq = vec5.distanceToSqr(value, (double)mutableBlockPos.getY() + 1.0, value2);
                  if (!(distSq >= amountArray[2]) && PlayerSpatialUtil.isStandableBlock(mutableBlockPos) && !this.matchesBlockPos(mutableBlockPos, 1)) {
                     for (int m = 0; m < 3; m++) {
                        if (!(distSq >= amountArray[m])) {
                           int idx = 2;
                           int index = m + 1;
                           for (; idx >= index; idx--) {
                                 blockPosArray[idx] = blockPosArray[idx - 1];
                                 amountArray[idx] = amountArray[idx - 1];
                                                            }

                           blockPosArray[m] = mutableBlockPos.immutable();
                           amountArray[m] = distSq;
                           break;
                        }
                     }
                  }
               }
            }
         }
      }

      Vec3 snappedStartPos = PathGeometryHelper.INSTANCE.getSnappedStartPos();
      BlockPos[] posArr = blockPosArray;
      int index2 = 0;

      for (int n = posArr.length; index2 < n; index2++) {
         BlockPos pos2 = posArr[index2];
         if (pos2 == null) {
            break;
         }

         if (PathfindingEngine.resolveWalkRoute(
               PathfindingEngine.INSTANCE,
               snappedStartPos,
               MobHeadTextureUtil.transformVec(WorldUtils.topCenterOf(pos2)),
               DurationKt.toDuration(25, DurationUnit.MILLISECONDS),
               null,
               null,
               false,
               false,
               88,
               null
            )
            != null) {
            return pos2;
         }
      }

      return null;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa6180} ({@code Java_zip_nebula_client_IllIIllIlllllllIlIlIIIIllIlIlIllIlllIIlIlIlIIIIIlllIIIIIlIlIllll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIIllIlllllllIlIlIIIIllIlIlIllIlllIIlIlIlIIIIIlllIIIIIlIlIllll}
    * @jniSymbol {@code llIIIIIlIlIllllIIIIIIIllIIIlllllIIlIlIIIlIIlIIIlIIllIIIlIIIlIlIl}
    */
   @Override
   public native void onReturned();

   private void updateAltEntry(ArmorStand armorStand, boolean flag, boolean flag2) {
      altEntry = RotationController.invokeWithDefaults(
         RotationController.INSTANCE, new PositionAim(VampireSlayerAutoImpelFeature.INSTANCE.collectPosition(armorStand)), auxEntry, false, 4, null
      );
      if (!VampireSlayerAutoImpelFeature.canAutoImpelFeature(VampireSlayerAutoImpelFeature.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), armorStand, 0.0, 4, null)) {
         if (flag2) {
            Vec3 vec2 = this.resolveCount(armorStand);
            if (vec2 != null) {
               Vec3 vec3 = vec2;
               INSTANCE.computeDistance(vec3, 0.2);
            }
         }
      } else {
         if (flag2) {
            this.updatePosition();
         }

         if (!flag) {
            VampireSlayerAutoImpelFeature.INSTANCE.updateAutoImpelDetail();
         }
      }
   }

   private void updateLivingEntity(LivingEntity livingEntity2) {
      VampireSlayerAutoImpelFeature.Snapshot snapshot = VampireSlayerAutoImpelFeature.INSTANCE.getSnapshot();
      if (livingEntity2 == snapshot.getBoss() && !this.canHandleEntry(snapshot, livingEntity2) && JumpTrajectorySimulator.INSTANCE.isTargetEntity(livingEntity2)) {
         Vec3 vec2;
         label25: {
            bloodfiendIchorTracker.updateEnabled();
            this.updateBloodfiendSlayerExtra();
            this.updatePosition();
            VampireSlayerAutoImpelFeature.INSTANCE.updateAutoImpelLocal();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            BlockPos pos = invokeWithDefaultsAlt(this, livingEntity2.position(), 4.0, null, 4, null);
            if (pos != null) {
               vec2 = WorldUtils.topCenterOf(pos);
               if (vec2 != null) {
                  vec2 = MobHeadTextureUtil.transformVec(vec2);
                  if (vec2 != null) {
                     break label25;
                  }
               }
            }

            vec2 = MinecraftAccessor.getPlayer().position();
         }

         fallbackEntry = SpatialTargetFactory.fromVec3(vec2);
      }
   }

   @Override
   public int getSlayerHealSlot(LivingEntity livingEntity2) {
      Integer intVal = VampireSlayerFeature.INSTANCE.resolveLivingEntity(livingEntity2);
      return intVal != null ? intVal : super.getSlayerHealSlot(livingEntity2);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      bloodfiendIchorTracker.processEntry(render3DEvent);
      Vec3 vec2 = altPosition;
      Vec3 vec3 = vec2;
      if (vec2 == null) {
         vec3 = secondaryPosition;
         if (secondaryPosition == null) {
            return;
         }
      }

      Vec3 vec4 = vec3;
      Color color2 = vec2 == null ? color : secondaryColor;
      WorldRender3D.handleWorldRenderAlt(WorldRender3D.INSTANCE, render3DEvent, vec4, this.resolveAmount(6.0), 0.1, color2, false, 0, 32, null);
   }

   private void clearStateSecondary() {
      entriesMap.clear();
      slayerHazardDistance.clearState();
   }

   private boolean canHandleLivingEntity(LivingEntity livingEntity2) {
      double value = SkyBlockItemUtils.resolveEntries(MinecraftAccessor.getPlayer().getInventory().getItem(SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1));
      MeleeCombatStrategy meleeCombatStrategy = jump;
      Vec3 vec2 = meleeCombatStrategy.resolvePosition(livingEntity2, 2.0, value, CombatTargetExtensions.asCombatTarget(livingEntity2));
      if (vec2 == null) {
         return false;
      } else {
         Vec3 vec3 = vec2;
         return PathfindingEngine.resolveWalkRoute(
               PathfindingEngine.INSTANCE,
               PathGeometryHelper.INSTANCE.getSnappedStartPos(),
               vec3,
               DurationKt.toDuration(25, DurationUnit.MILLISECONDS),
               null,
               null,
               false,
               false,
               88,
               null
            )
            != null;
      }
   }

   private void updateBloodfiendSlayerExtra() {
      if (FireVeilController.INSTANCE.isRunning()) {
         FireVeilController.INSTANCE.stopTask();
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }
   }

   private int findCount(double doubleVal, double doubleVal2, double doubleVal3) {
      int idx = 0;

      for (Vec3 vec2 : ((Iterable<Vec3>)(entriesList))) {
         if (vec2.distanceToSqr(doubleVal, doubleVal2, doubleVal3) <= 16.0) {
            idx++;
         }
      }

      return idx;
   }

   public static final void updateBloodfiendSlayerAuxiliary() {
      INSTANCE.updateBloodfiendSlayer();
      CombatTarget fb = FireVeilController.INSTANCE.getFB();
      if (fb != null) {
         LivingEntity targetEntity = fb.getTargetEntity();
         if (targetEntity != null) {
            LivingEntity livingEntity2 = targetEntity;
            INSTANCE.getEntityScoreCache().put(livingEntity2, Unit.INSTANCE);
         }
      }

      livingEntity = null;
      FireVeilController.INSTANCE.stopIfRunning();
   }

   public final boolean isSlayerReady() {
      return MacroLifecycleManager.INSTANCE.getActiveMacro() == this;
   }

   @Override
   public boolean requiresSpecialBossPrep() {
      return altEnabled;
   }

   private boolean shouldSlayerReadyFallback() {
      return SlayerQuestTracker.INSTANCE.getRevenantHorror() != null && SlayerQuestTracker.INSTANCE.getRevenantHorror() != SlayerBossType.RiftstalkerBloodfiend;
   }

   private LivingEntity resolveLivingEntity() {
      if (livingEntity == null) {
         return null;
      } else {
         LivingEntity livingEntity2 = livingEntity;
         if (livingEntity2.isAlive()
            && MobHeadTextureUtil.matchesEntityAlt(livingEntity2)
            && this.getEntityScoreCache().getIfPresent(livingEntity2) == null
            && !(MinecraftAccessor.getPlayer().distanceToSqr(livingEntity2) > 64.0)) {
            return livingEntity2;
         } else {
            livingEntity = null;
            return null;
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return settingGroup;
   }

   @Override
   public Role getRequiredRole() {
      return requiredRole;
   }

   public final boolean isSlayerReadySecondary() {
      return this.isSlayerReady()
         && !this.isPaused()
         && !this.isTravelling()
         && !SlayerMaddoxNavigator.INSTANCE.isRunning()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && MinecraftAccessor.getInstance().gui.overlay() == null;
   }

   @Override
   public void resetSlayerBossState() {
      RiftDropSellerTask.INSTANCE.stopIfRunning();
      BloodEffigyTracker.INSTANCE.updateEntry();
      this.updateAltEntry();
      this.updatePosition();
      this.updateBloodfiendSlayerExtra();
      secondaryPosition = null;
      altPosition = null;
      fallbackPosition = null;
      count = -1;
      fallbackEntriesList.clear();
      if (fallbackEntry != null) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      fallbackEntry = null;
      livingEntity = null;
      secondaryActive = false;
      InputController.INSTANCE.releaseMovementKeys();
      InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
   }

   @Subscribe
   private void onSecondaryVariant(PlayerInteractionEvent.SecondaryVariant secondaryVariant) {
      this.clearState();
   }

   @Override
   public void tickSlayerBossCombat() {
      VampireSlayerAutoImpelFeature.Snapshot snapshot = VampireSlayerAutoImpelFeature.INSTANCE.getSnapshot();
      if (SlayerQuestTracker.INSTANCE.getCount() == 5) {
         LivingEntity boss = snapshot.getBoss();
         if (boss != null) {
            LivingEntity livingEntity2 = boss;
            bloodfiendIchorTracker.setLivingEntity(livingEntity2);
         }
      }

      if (!SlayerMaddoxNavigator.INSTANCE.isRunning()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && MinecraftAccessor.getInstance().gui.overlay() == null) {
         boolean isCurrentActive = VampireSlayerFeature.INSTANCE.isCurrentActive();
         boolean flag = VampireSlayerAutoImpelFeature.INSTANCE.isCachedActive() && !isCurrentActive;
         if (flag) {
            position = null;
            altEntry = null;
            if (!snapshot.isInMania()) {
               return;
            }
         }

         if (flag || isCurrentActive || this.shouldSlayerReadySecondary()) {
            if (flag || !this.shouldFallbackEntry(snapshot)) {
               LivingEntity boss2 = snapshot.getBoss();
               if (boss2 == null) {
                  this.updateBloodfiendSlayerExtra();
                  bloodfiendIchorTracker.updateEnabled();
                  this.updatePosition();
                  this.updateAltEntry();
               } else {
                  this.updateBloodfiendSlayerAlt();
                  boolean isInStonewrath = snapshot.isInStonewrath();
                  boolean matched = snapshot.isInSpectral() || boss2.getRootVehicle() instanceof Bat;
                  if (!isInStonewrath) {
                     if (secondaryPosition != null) {
                        this.updatePosition();
                     }

                     secondaryPosition = null;
                     altPosition = null;
                  }

                  LivingEntity livingEntity3 = this.resolveSecondaryEntries(snapshot);
                  ArmorStand killerSpring = snapshot.getKillerSpring();
                  if (this.canHandleLivingEntity(boss2, snapshot, livingEntity3, matched)) {
                     this.updateSecondaryActive(boss2, isCurrentActive);
                  } else {
                     secondaryActive = false;
                     boolean matched2 = isInStonewrath && snapshot.getStonewrathLandingArea() != null;
                     boolean matched3 = snapshot.isInMania() || matched2;
                     boolean matched4 = SlayerQuestTracker.INSTANCE.getCount() == 5 && bloodfiendIchorTracker.isEntrySecondary();
                     boolean matched5 = !matched4 && livingEntity3 != null;
                     if (snapshot.isInMania() || isInStonewrath || !matched4 && (livingEntity3 != null || killerSpring != null)) {
                        bloodfiendIchorTracker.updateEnabled();
                     }

                     if (snapshot.isInMania()) {
                        FireVeilController.CombatSettings entry2 = FireVeilController.INSTANCE.getEntry();
                        if ((entry2 != null) && (!entry2.isNoWalking())) {
                           this.updateBloodfiendSlayerExtra();
                        }

                        this.updatePosition();
                        VampireSlayerAutoImpelFeature.INSTANCE
                           .canHandlerCallback(!isInStonewrath && SlayerQuestTracker.INSTANCE.getCount() == 5 && bloodfiendIchorTracker.isEntry() ? handler : null);
                        if (flag) {
                           return;
                        }
                     } else if (matched2) {
                        FireVeilController.CombatSettings entry3 = FireVeilController.INSTANCE.getEntry();
                        if ((entry3 != null) && (!entry3.isNoWalking())) {
                           this.updateBloodfiendSlayerExtra();
                        }

                        this.updateSecondaryPosition(snapshot);
                     }

                     if (snapshot.isInMania() && SlayerQuestTracker.INSTANCE.getCount() == 5 && bloodfiendIchorTracker.isEntry()) {
                        FireVeilController.INSTANCE.stopIfRunning();
                        this.updateLivingEntity(boss2, matched, true);
                     } else {
                        boolean matched6 = !snapshot.isInMania() && !isInStonewrath && !matched;
                        if (matched4 && matched6) {
                           FireVeilController.CombatSettings entry4 = FireVeilController.INSTANCE.getEntry();
                           if ((entry4 != null) && (!entry4.isNoWalking())) {
                              this.updateBloodfiendSlayerExtra();
                           }

                           this.updatePosition();
                        }

                        if (SlayerQuestTracker.INSTANCE.getCount() == 5 && (matched4 || livingEntity3 == null && killerSpring == null) && bloodfiendIchorTracker.shouldEntry(boss2, snapshot)) {
                           position = null;
                           LivingEntity livingEntity4;
                           if (matched4) {
                              livingEntity4 = boss2;
                           } else {
                              livingEntity4 = this.resolveLivingEntity();
                              if (livingEntity4 == null) {
                                 livingEntity4 = boss2;
                              }
                           }

                           LivingEntity livingEntity5 = livingEntity4;
                           if (!isCurrentActive) {
                              this.updateAltEntry();
                              FireVeilController.CombatSettings entry5 = FireVeilController.INSTANCE.getEntry();
                              if ((entry5 != null) && (!entry5.isNoWalking())) {
                                 FireVeilController.INSTANCE.stopTask();
                              }

                              this.updateLivingEntity(livingEntity5, pendingEntry);
                           } else {
                              FireVeilController.INSTANCE.stopIfRunning();
                              invokeWithDefaults(this, livingEntity5, false, false, 4, null);
                           }
                        } else if (matched5) {
                           if (!matched3) {
                              this.updatePosition();
                           }

                           this.updateAltEntry();
                           if (altPosition == null) {
                              secondaryPosition = null;
                           }

                           if (isCurrentActive) {
                              FireVeilController.INSTANCE.stopIfRunning();
                           } else {
                              this.updateLivingEntity(livingEntity3, matched3 ? pendingEntry : deferredEntry);
                           }
                        } else if (!matched4 && killerSpring != null) {
                           if (matched3) {
                              FireVeilController.INSTANCE.stopIfRunning();
                           } else {
                              this.updateBloodfiendSlayerExtra();
                           }

                           this.updateAltEntry(killerSpring, isCurrentActive, !matched3);
                        } else if (snapshot.isInMania()) {
                           FireVeilController.INSTANCE.stopIfRunning();
                           this.updateLivingEntity(boss2, matched, true);
                        } else if (isInStonewrath) {
                           if (matched2) {
                              FireVeilController.INSTANCE.stopIfRunning();
                           } else {
                              this.updateBloodfiendSlayerExtra();
                              this.updateSecondaryPosition(snapshot);
                           }

                           this.updateAltPosition(boss2);
                        } else if (matched) {
                           this.updateBloodfiendSlayerExtra();
                           this.updatePosition();
                           invokeWithDefaults(this, boss2, true, false, 4, null);
                        } else {
                           this.updatePosition();
                           this.updateAltEntry();
                           if (!isCurrentActive) {
                              LivingEntity livingEntity6 = this.resolveLivingEntity();
                              if (livingEntity6 == null) {
                                 livingEntity6 = boss2;
                              }

                              this.updateLivingEntity(livingEntity6, deferredEntry);
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         this.updateBloodfiendSlayerExtra();
         bloodfiendIchorTracker.updateEnabled();
         if (fallbackEntry != null) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         }

         this.updatePosition();
         this.updateAltEntry();
      }
   }

   private void updateLivingEntitySecondary(LivingEntity livingEntity2) {
      if (livingEntity2 == livingEntity && this.getCurrentSlayerPhase() == AbstractSlayerMacro.Phase.FightBoss) {
         secondaryCount += -1;
         if (secondaryCount <= 0) {
            NebulaChatLogger.logText(this.getMacroName(), "Hit the attacker back, returning to the boss");
            livingEntity = null;
         }
      }
   }

   public BloodfiendSlayerFeature() {
      super(LivingEntity.class);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(BloodfiendSlayerFeature.class, "tierFiveWarning", "getTierFiveWarning()Lkotlin/Unit;", 0)};
      DELEGATED_PROPERTIES = kPropertys;
      Function1[] callbacks = new Function1[]{((kotlin.jvm.functions.Function1) vec -> BloodfiendSlayerFeature.resolveComparableSecondary((Vec3) vec)), ((kotlin.jvm.functions.Function1) vec -> BloodfiendSlayerFeature.resolveComparable((Vec3) vec)), ((kotlin.jvm.functions.Function1) vec -> BloodfiendSlayerFeature.resolveComparableAlt((Vec3) vec))};
      comparator = ComparisonsKt.compareBy(callbacks);
      Direction[] directions = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
      directionArray = directions;
      PathfindingEngine.SneakPolicy NEVER = PathfindingEngine.SneakPolicy.NEVER;
      WalkSettings walkSettings = new WalkSettings(NEVER, false, true);
      extraEntry = new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> BloodfiendSlayerFeature.resolveFallbackEntry((java.lang.String) str)), 0.2, walkSettings);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfa6180}
    * JNI Export: {@code Java_zip_nebula_client_IllIIllIlllllllIlIlIIIIllIlIlIllIlllIIlIlIlIIIIIlllIIIIIlIlIllll__00024obliqa}
    * Original Class: {@code zip/nebula/client/IllIIllIlllllllIlIlIIIIllIlIlIllIlllIIlIlIlIIIIIlllIIIIIlIlIllll}
    */
   private static native void $obliqa();

   private Vec3 resolveCount(ArmorStand armorStand) {
      boolean flag = count != armorStand.getId();
      if (flag) {
         count = armorStand.getId();
         fallbackPosition = null;
         fallbackEntriesList.clear();
      }

      Vec3 vec2 = fallbackPosition;
      if (vec2 != null
         && (MinecraftAccessor.getPlayer().position().distanceTo(vec2) <= 0.2 || active && Objects.equals(position, vec2))) {
         NebulaChatLogger.logText(this.getMacroName(), "Killer Spring can't be hit or reached from " + vec2 + ", picking another spot");
         fallbackEntriesList.add(vec2);
         fallbackPosition = null;
      }

      if (fallbackPosition == null && (flag || vec2 != null || CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null))) {
         TIMEOUT_DURATION.reset();
         fallbackPosition = this.resolvePosition(armorStand);
         String macroName2 = this.getMacroName();
         Object obj = fallbackPosition;
         if (fallbackPosition == null) {
            obj = "none";
         }

         NebulaChatLogger.logText(macroName2, "Killer Spring stand: " + obj);
         if (fallbackPosition == null && flag) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "No reachable spot with a clear line to the Killer Spring.");
         }
      }

      return fallbackPosition;
   }

   @Override
   public CombatPreset getDefaultSlayerRoute() {
      this.getEmpty();
      return null;
   }

   @Override
   public boolean onDeath() {
      this.getBloodfiendOublietteTravel().updateCooldownTimer();
      return super.onDeath();
   }

   @Override
   public boolean isValidSlayerMob(LivingEntity livingEntity2) {
      if ((double)livingEntity2.distanceTo(MinecraftAccessor.getPlayer()) <= 64.0
         && SkullTextureResolver.INSTANCE.canHandleEntityPrimary(livingEntity2)
         && !SkullTextureResolver.INSTANCE.canHandleEntityFallback(livingEntity2)) {
         Map map = entriesMap;
         Long val = livingEntity2.blockPosition().asLong();
         Object obj = map.get(val);
         Object item;
         if (obj == null) {
            Boolean boolVal = INSTANCE.matchesBlockPos(livingEntity2.blockPosition(), 10);
            map.put(val, boolVal);
            item = boolVal;
         } else {
            item = obj;
         }

         if (!(Boolean)item) {
            return true;
         }
      }

      return false;
   }

   private Vec3 resolvePosition(ArmorStand armorStand) {
      ClientLevel level = MinecraftAccessor.getLevel();
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 vec2 = player.position();
      double eyeHeight = (double)player.getEyeHeight(Pose.STANDING);
      BlockPos pos = armorStand.blockPosition();
      ArrayList list = new ArrayList();

      for (int i = -3; i < 4; i++) {
         for (int j = -3; j < 4; j++) {
            for (int k = -4; k < 3; k++) {
               BlockPos pos2 = pos.offset(i, k, j);
               VoxelShape collisionShape = level.getBlockState(pos2).getCollisionShape(level, pos2);
               if (!collisionShape.isEmpty()) {
                  Vec3 vec3 = new Vec3((double)pos2.getX() + 0.5, (double)pos2.getY() + collisionShape.max(Axis.Y), (double)pos2.getZ() + 0.5);
                  if (!fallbackEntriesList.contains(vec3)
                     && PathGeometryHelper.INSTANCE.hasStandingClearance(vec3)
                     && !this.matchesBlockPos(pos2, 1)
                     && VampireSlayerAutoImpelFeature.INSTANCE.computePosition(vec3.add(0.0, eyeHeight, 0.0), armorStand, 2.5)) {
                     list.add(vec3);
                  }
               }
            }
         }
      }

      List list2 = list;
      int idx = 0;
      if (list2.size() > 1) {
         CollectionsKt.sortWith(list2, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         Vec3 cmpVec2 = (Vec3)_cmpA2;
         Comparable cmpComparable = cmpVec2.distanceToSqr((vec2));
         cmpVec2 = (Vec3)_cmpB2;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpVec2.distanceToSqr((vec2)));
      }));
      }

      Vec3 snappedStartPos = PathGeometryHelper.INSTANCE.getSnappedStartPos();
      idx = 0;

      for (int m = Math.min(list.size(), 4); idx < m; idx++) {
         Vec3 vec4 = (Vec3)list.get(idx);
         if (PathfindingEngine.resolveWalkRoute(
               PathfindingEngine.INSTANCE, snappedStartPos, vec4, DurationKt.toDuration(25, DurationUnit.MILLISECONDS), null, null, false, false, 88, null
            )
            != null) {
            return vec4;
         }
      }

      return null;
   }

   private boolean shouldSlayerReadyExtra() {
      if (SlayerMaddoxNavigator.INSTANCE.isRunning()
         || RiftDropSellerTask.INSTANCE.isRunning()
         || MinecraftAccessor.getInstance().gui.screen() != null
         || MinecraftAccessor.getInstance().gui.overlay() != null) {
         BloodEffigyTracker.INSTANCE.updateEntry();
         this.updateBloodfiendSlayerExtra();
         return false;
      } else if (VampireSlayerFeature.INSTANCE.isCurrentActive() || VampireSlayerAutoImpelFeature.INSTANCE.isCachedActive()) {
         BloodEffigyTracker.INSTANCE.updateEntry();
         return false;
      } else if (!this.shouldSlayerReadySecondary()) {
         return false;
      } else if (SlayerQuestTracker.INSTANCE.getUiState() != SlayerQuestStage.Started || SlayerBossEntityTracker.INSTANCE.getLivingEntity() != null) {
         BloodEffigyTracker.INSTANCE.updateEntry();
         return true;
      } else if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
         this.clearRuntimeState();
         RiftDropSellerTask.INSTANCE.handleResult(Unit.INSTANCE, secondaryEntry);
         return false;
      } else {
         LivingEntity livingEntity2 = this.resolveLivingEntity();
         if (livingEntity2 != null) {
            BloodEffigyTracker.INSTANCE.updateEntry();
            this.setCurrentBossEntity(livingEntity2);
            int slayerHealSlot = this.getSlayerHealSlot(livingEntity2);
            if (!HotbarSlotStack.INSTANCE.isCount(slayerHealSlot, "slayer-killingmobsweapon")) {
               HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, slayerHealSlot, "slayer-killingmobsweapon", null, 4, null);
            }

            this.updateBloodfiendSlayerAlt();
            FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(livingEntity2), deferredEntry);
            return false;
         } else {
            return !BloodEffigyTracker.INSTANCE.isEffigyReady();
         }
      }
   }

   @Override
   public void performSlayerAttack() {
      if (this.shouldSlayerReadyExtra()) {
         super.performSlayerAttack();
      }
   }

   private boolean shouldSlayerReadyAuxiliary() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
         String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
         String[] strs = new String[]{"Stillgore Ch\u00e2teau", "Stillgore Chteau"};
         if (NebulaRuntime.isPayloadAlt(deferred_text, strs) && MinecraftAccessor.getPlayer().position().distanceTo(new Vec3(166.0, 75.0, 84.0)) >= 5.0) {
            return true;
         }
      }

      return false;
   }

   private boolean shouldSlayerReadyExtended() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 vec2 = player.position();
      int count2 = entriesList.size();
      Vec3 orNull = (Vec3)CollectionsKt.getOrNull(entriesList, 0);
      Vec3 orNull2 = (Vec3)CollectionsKt.getOrNull(entriesList, 1);
      Vec3 orNull3 = (Vec3)CollectionsKt.getOrNull(entriesList, 2);
      entriesList.clear();

      for (ArmorStand armorStand : MinecraftAccessor.getLevel().getEntitiesOfClass(ArmorStand.class, player.getBoundingBox().inflate(12.0))) {
         if (SkullTextureResolver.INSTANCE.canHandleEntitySecondary(armorStand)) {
            double value = armorStand.isSmall() ? 0.9875 : (double)armorStand.getType().getDimensions().eyeHeight();
            Vec3 vec3 = armorStand.position().add(0.0, value, 0.0);
            double distSq = vec3.distanceToSqr(vec2);
            if (!(distSq > 144.0)) {
               int idx = 0;

               while (idx < entriesList.size() && ((Vec3)entriesList.get(idx)).distanceToSqr(vec2) <= distSq) {
                  idx++;
               }

               if (idx != 3) {
                  if (entriesList.size() == 3) {
                     entriesList.remove(2);
                  }

                  entriesList.add(idx, vec3);
               }
            }
         }
      }

      CollectionsKt.sortWith(entriesList, comparator);
      return count2 != entriesList.size()
         || !Objects.equals(orNull, CollectionsKt.getOrNull(entriesList, 0))
         || !Objects.equals(orNull2, CollectionsKt.getOrNull(entriesList, 1))
         || !Objects.equals(orNull3, CollectionsKt.getOrNull(entriesList, 2));
   }

   public static final boolean isDisabledSecondary() {
      return false;
   }

   private double resolveAmount(double doubleVal) {
      return doubleVal + 0.3 + 0.2;
   }

   private Vec3 resolvePosition() {
      Vec3 vec2 = MinecraftAccessor.getPlayer().position();
      if (entriesList.isEmpty()) {
         return vec2;
      } else {
         Vec3 vec3 = this.findSecondaryEntries(vec2);
         if (vec3 != null && this.findCount(vec3.x, vec3.y, vec3.z) == entriesList.size()) {
            return vec3;
         } else {
            Vec3 vec4 = vec3;
            if (vec3 == null) {
               vec4 = vec2;
            }

            Vec3 vec5 = vec4;
            double x = vec5.x;
            double y = vec5.y;
            double z = vec5.z;
            int idx = this.findCount(x, y, z);
            double value = this.findAmount(x, y, z);
            double distSq = vec2.distanceToSqr(vec5);
            MutableBlockPos mutableBlockPos = new MutableBlockPos();
            ClientLevel level = MinecraftAccessor.getLevel();

            for (Vec3 vec6 : ((Iterable<Vec3>)(entriesList))) {
               int index = (int)Math.floor(vec6.x);
               int index2 = (int)Math.floor(vec6.y) - 1;
               int index3 = (int)Math.floor(vec6.z);

               for (int i = -4; i < 5; i++) {
                  for (int j = -4; j < 5; j++) {
                     for (int k = -2; k < 3; k++) {
                        mutableBlockPos.set(index + i, index2 + k, index3 + j);
                        BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(mutableBlockPos);
                        VoxelShape collisionShape = blockStateOrCached.getCollisionShape(level, mutableBlockPos);
                        if (!collisionShape.isEmpty()) {
                           double value2 = (double)mutableBlockPos.getX() + 0.5;
                           double value3 = (double)mutableBlockPos.getY() + collisionShape.max(Axis.Y);
                           double value4 = (double)mutableBlockPos.getZ() + 0.5;
                           int index4 = this.findCount(value2, value3, value4);
                           if (index4 >= idx) {
                              double value5 = this.findAmount(value2, value3, value4);
                              if (index4 != idx || !(value5 > value)) {
                                 double distSq2 = vec2.distanceToSqr(value2, value3, value4);
                                 if ((index4 != idx || value5 != value || !(distSq2 >= distSq))
                                    && PlayerSpatialUtil.isStandableBlockState(mutableBlockPos, blockStateOrCached)
                                    && !this.matchesBlockPos(mutableBlockPos, 1)) {
                                    x = value2;
                                    y = value3;
                                    z = value4;
                                    idx = index4;
                                    value = value5;
                                    distSq = distSq2;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            Vec3 vec7 = new Vec3(x, y, z);
            return !Objects.equals(vec7, vec5)
                  && PathfindingEngine.resolveWalkRoute(
                        PathfindingEngine.INSTANCE,
                        PathGeometryHelper.INSTANCE.getSnappedStartPos(),
                        vec7,
                        DurationKt.toDuration(25, DurationUnit.MILLISECONDS),
                        null,
                        null,
                        false,
                        false,
                        88,
                        null
                     )
                     == null
               ? vec5
               : vec7;
         }
      }
   }

   private boolean canHandleAmount(double doubleVal, double doubleVal2, Vec3 vec2, double doubleVal3) {
      double value = doubleVal - vec2.x;
      double value2 = doubleVal2 - vec2.z;
      double value3 = this.resolveAmount(doubleVal3);
      return value * value + value2 * value2 >= value3 * value3;
   }

   public static final Comparable resolveComparableAlt(Vec3 vec2) {
      return vec2.z;
   }

   public static final double resolveAmount(BloodfiendSlayerFeature bloodfiendSlayerFeature, double doubleVal, double doubleVal2, double doubleVal3) {
      return bloodfiendSlayerFeature.findAmount(doubleVal, doubleVal2, doubleVal3);
   }

   private void updatePosition() {
      if (position != null) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      position = null;
      active = false;
   }

   private boolean shouldSlayerReadyDeferred() {
      return VampireSlayerFeature.INSTANCE.canVampireSlayer(SlayerMainFeature.INSTANCE.getKillingMobsWeaponSlot().intValue() - 1)
         && VampireSlayerFeature.INSTANCE.canVampireSlayer(SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1);
   }

   private boolean canHandleLivingEntity(LivingEntity livingEntity2, VampireSlayerAutoImpelFeature.Snapshot snapshot, LivingEntity livingEntity3, boolean flag) {
      if (!snapshot.isInMania() && !snapshot.isInStonewrath() && !flag) {
         return (livingEntity3 != null || snapshot.getKillerSpring() != null || SlayerQuestTracker.INSTANCE.getCount() == 5 && bloodfiendIchorTracker.isEntry()) && ((double)livingEntity2.getHealth() <= MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity2) * 0.25);
      } else {
         return false;
      }
   }

   public Void getEmpty() {
      return empty;
   }

   private boolean shouldSlayerReadyPending() {
      if (!this.shouldSlayerReadyDeferred()) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Select a Rift weapon in the Slayer mob and boss weapon slots.");
         return false;
      } else {
         SkyBlockMenuHelper skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
         String[] strs = new String[]{"Healing Melon"};
         String str;
         if (skyBlockMenuHelper.resolveCountExtra(strs) == null) {
            str = "Healing Melon";
         } else if (VampireSlayerFeature.INSTANCE.getVampireSlayer() == null) {
            str = "Steak Stake";
         } else {
            if (SlayerQuestTracker.INSTANCE.getCount() < 2) {
               return true;
            }

            skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
            strs = new String[]{"HOLY_ICE"};
            if (skyBlockMenuHelper.resolveCount(strs) != null) {
               return true;
            }

            str = "Holy Ice";
         }

         String text = str;
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Missing " + text + " in hotbar.");
         return false;
      }
   }

   private void updateAltPosition(LivingEntity livingEntity2) {
      if (altPosition == null) {
         invokeWithDefaults(this, livingEntity2, true, false, 4, null);
      } else {
         Vec3 vec2 = altPosition;
         RotationTarget rotationTarget = altEntry != null ? altEntry.getClientInterface() : null;
         PositionAim positionAim = rotationTarget instanceof PositionAim ? (PositionAim)rotationTarget : null;
         double value = vec2.y + (double)livingEntity2.getEyeHeight();
         if ((altEntry != null) && (altEntry.isStateSecondary())) {
            boolean flag;
            label80: {
               if (positionAim != null) {
                  Vec3 position2 = positionAim.getPosition();
                  if (position2 != null) {
                     Vec3 vec3 = position2;
                     flag = vec3.x == vec2.x && vec3.y == value && vec3.z == vec2.z;
                     break label80;
                  }
               }

               flag = false;
            }

            if (flag) {
               return;
            }
         }

         altEntry = RotationController.invokeWithDefaults(
            RotationController.INSTANCE, new PositionAim(new Vec3(vec2.x, value, vec2.z)), extendedEntry, false, 4, null
         );
      }
   }

   private boolean matchesBlockPos(BlockPos pos, int idx) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return true;
      } else {
         ClientLevel level2 = level;
         Direction[] directions = directionArray;
         int index = 0;

         for (int i = directions.length; index < i; index++) {
            Direction direction = directions[index];
            int index2 = 1;
            for (; index2 <= idx; index2++) {
                  boolean flag = false;

                  for (int j = 0; -6 < j; j--) {
                     scratchPos.set(pos.getX() + direction.getStepX() * index2, pos.getY() + j, pos.getZ() + direction.getStepZ() * index2);
                     if (!level2.getBlockState(scratchPos).isAir()) {
                        flag = true;
                        break;
                     }
                  }

                  if (!flag) {
                     return true;
                  }

                              }
         }

         return false;
      }
   }

   private void computeDistance(Vec3 vec2, double doubleVal) {
      if (MinecraftAccessor.getPlayer().position().distanceTo(vec2) <= doubleVal) {
         this.updatePosition();
      } else if (!Objects.equals(position, vec2) || !PathfindingEngine.INSTANCE.hasPathfindingEngine() && !active) {
         position = vec2;
         active = false;
         SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec2);
         PathfindingEngine.SneakPolicy NEVER = PathfindingEngine.SneakPolicy.NEVER;
         WalkSettings walkSettings = new WalkSettings(NEVER, false, true);
         PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            null,
            new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> BloodfiendSlayerFeature.resolvePosition(vec2, (java.lang.String) str)), doubleVal, walkSettings),
            null,
            10,
            null
         );
      }
   }

   @Subscribe
   private void onPost(PacketProcessEvent.Post post) {
      Packet packet = post.getPacket();
      if (packet instanceof ClientboundHurtAnimationPacket) {
         ClientboundHurtAnimationPacket clientboundHurtAnimationPacket = (packet instanceof ClientboundHurtAnimationPacket ? (ClientboundHurtAnimationPacket)packet : null);
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (clientboundHurtAnimationPacket.id() == player2.getId()
               && !this.isPaused()
               && player2.isAlive()
               && !SlayerMaddoxNavigator.INSTANCE.isRunning()
               && !RiftDropSellerTask.INSTANCE.isRunning()
               && MinecraftAccessor.getInstance().gui.screen() == null
               && MinecraftAccessor.getInstance().gui.overlay() == null
               && (
                  this.getCurrentSlayerPhase() == AbstractSlayerMacro.Phase.LookingForMobs
                     || this.getCurrentSlayerPhase() == AbstractSlayerMacro.Phase.SpawnBoss
                     || this.getCurrentSlayerPhase() == AbstractSlayerMacro.Phase.FightBoss
               )) {
               ClientLevel level = MinecraftAccessor.getLevel();
               if (level != null) {
                  ClientLevel level2 = level;
                  VampireSlayerAutoImpelFeature.Snapshot snapshot = VampireSlayerAutoImpelFeature.INSTANCE.getSnapshot();
                  CombatTarget fb = FireVeilController.INSTANCE.getFB();
                  CombatTarget combatTarget;
                  if (fb != null) {
                     CombatTarget combatTarget2 = fb;
                     combatTarget = FireVeilController.INSTANCE.isRunning() ? combatTarget2 : null;
                  } else {
                     combatTarget = null;
                  }

                  CombatTarget combatTarget3 = combatTarget;
                  LivingEntity livingEntity2 = null;
                  double value = 16.0;

                  for (LivingEntity livingEntity3 : level2.getEntitiesOfClass(LivingEntity.class, player2.getBoundingBox().inflate(4.0))) {
                     if (livingEntity3.isAlive() && !livingEntity3.isInvisible() && (!(combatTarget3 != null) || (!combatTarget3.matchesEntity(livingEntity3))) && !secondaryEntriesMap.containsKey(livingEntity3)) {
                        double distSq = player2.distanceToSqr(livingEntity3);
                        if (!(distSq > value)
                           && (
                              livingEntity3 == snapshot.getBoss()
                                 || CollectionsKt.contains(snapshot.getClotgoyles(), livingEntity3)
                                 || SkullTextureResolver.INSTANCE.canHandleEntityPrimary(livingEntity3) && !SkullTextureResolver.INSTANCE.canHandleEntityFallback(livingEntity3)
                           )) {
                           Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(player2.getEyePosition(), livingEntity3.getEyePosition());
                           if (!(Math.abs(Rotation.COMPANION.resolveFactorAlt(livingEntity3.yHeadRot - rotation.getYaw())) >= 45.0F)
                              && RaycastUtil.raycastBlockDefault(
                                       RaycastUtil.INSTANCE, player2.getEyePosition(), livingEntity3.getEyePosition(), false, false, false, false, null, 124, null
                                    )
                                    .getType()
                                 == Type.MISS) {
                              value = distSq;
                              livingEntity2 = livingEntity3;
                           }
                        }
                     }
                  }

                  if (livingEntity2 != null) {
                     this.getEntityScoreCache().invalidate(livingEntity2);
                     if (livingEntity2 != livingEntity) {
                        secondaryCount = RangesKt.random(new IntRange(1, 2), Random.Default);
                     }

                     livingEntity = livingEntity2;
                  }
               }
            }
         }
      }
   }





   public static final class SecondaryEntryComparator implements Comparator {
      public final Comparator comparator;

      public SecondaryEntryComparator(Comparator comparator2) {
         this.comparator = comparator2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            Vec3 vec2 = (Vec3)obj;
            Comparable comparable = BloodfiendSlayerFeature.resolveAmount(BloodfiendSlayerFeature.INSTANCE, vec2.x, vec2.y, vec2.z);
            vec2 = (Vec3)obj2;
            Comparable comparable2 = comparable;
            index = ComparisonsKt.compareValues(comparable2, BloodfiendSlayerFeature.resolveAmount(BloodfiendSlayerFeature.INSTANCE, vec2.x, vec2.y, vec2.z));
         }

         return index;
      }
   }

   public static final class AltEntryComparator implements Comparator {
      public final Comparator comparator;
      public final Vec3 position;

      public AltEntryComparator(Comparator comparator2, Vec3 position2) {
         this.comparator = comparator2;
         this.position = position2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            Vec3 vec2 = (Vec3)obj;
            Comparable comparable = this.position.distanceToSqr(vec2);
            vec2 = (Vec3)obj2;
            Comparable comparable2 = comparable;
            index = ComparisonsKt.compareValues(comparable2, this.position.distanceToSqr(vec2));
         }

         return index;
      }
   }

}
